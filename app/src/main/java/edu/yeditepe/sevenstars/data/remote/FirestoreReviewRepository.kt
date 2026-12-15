package edu.yeditepe.sevenstars.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.WriteBatch
import edu.yeditepe.sevenstars.data.remote.FirestoreSchema as S
import edu.yeditepe.sevenstars.domain.model.AppError
import edu.yeditepe.sevenstars.domain.model.AppResult
import edu.yeditepe.sevenstars.domain.model.CourseCriterion
import edu.yeditepe.sevenstars.domain.model.CourseStructureTag
import edu.yeditepe.sevenstars.domain.model.ReportReason
import edu.yeditepe.sevenstars.domain.model.Review
import edu.yeditepe.sevenstars.domain.model.ReviewDraft
import edu.yeditepe.sevenstars.domain.model.ReviewRules
import edu.yeditepe.sevenstars.domain.model.ReviewStatus
import edu.yeditepe.sevenstars.domain.repository.ReviewRepository
import edu.yeditepe.sevenstars.domain.repository.ReviewSort
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Değerlendirme kaydı, ortalamalar, faydalı oy ve bildirim (görev 11, 25, 27, 30).
 *
 * Ortalamalar Cloud Function yerine uygulama içinden güncellenir (ekip kararı, Blaze planı yok):
 * her yazma tek bir WriteBatch'tir; değerlendirme ile ders, hoca ve ders–hoca özetleri birlikte
 * değişir. Sayaçlar FieldValue.increment ile artırılır, böylece aynı anda yazan iki kullanıcı
 * birbirinin sonucunu ezmez. firestore.rules her artışın değerlendirmedeki puanlarla birebir
 * tuttuğunu sunucuda doğrular; elle oynanmış bir istek reddedilir.
 */
@Singleton
class FirestoreReviewRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore,
) : ReviewRepository {

    private val reviews get() = db.collection(S.REVIEWS)

    // --- Okuma ----------------------------------------------------------------

    override fun observeCourseReviews(courseId: String, sort: ReviewSort): Flow<List<Review>> =
        observePublished(S.COURSE_ID, courseId, sort)

    override fun observeInstructorReviews(instructorId: String, sort: ReviewSort): Flow<List<Review>> =
        observePublished(S.INSTRUCTOR_ID, instructorId, sort)

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observePublished(field: String, value: String, sort: ReviewSort): Flow<List<Review>> {
        // Yalnızca eşitlik filtreleri: Firestore'da ek bileşik dizin gerektirmez. Sıralama cihazda yapılır.
        val query = reviews.whereEqualTo(field, value).whereEqualTo(S.STATUS, ReviewStatus.PUBLISHED.name)
        return combine(query.asFlow(), myReviewIds()) { docs, mine -> docs to mine }
            .mapLatest { (docs, mine) ->
                val uid = auth.currentUser?.uid
                docs.filter { (it.getLong(S.REPORT_COUNT) ?: 0L) < S.REPORT_HIDE_THRESHOLD }
                    .mapNotNull { doc ->
                        doc.toReview(
                            isMine = doc.id in mine,
                            isHelpfulByMe = uid != null && hasVoted(doc.id, uid),
                        )
                    }
                    .sortedWith(sort.comparator())
            }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeMyReviews(): Flow<List<Review>> {
        val uid = auth.currentUser?.uid ?: return flowOf(emptyList())
        return myReviewsRef(uid).asFlow().mapLatest { links ->
            links.mapNotNull { link ->
                val reviewId = link.getString(S.REVIEW_ID) ?: return@mapNotNull null
                reviews.document(reviewId).get().await().toReview(isMine = true, isHelpfulByMe = false)
            }.sortedByDescending { it.createdAtMillis }
        }
    }

    private fun myReviewIds(): Flow<Set<String>> {
        val uid = auth.currentUser?.uid ?: return flowOf(emptySet())
        return myReviewsRef(uid).asFlow().map { links -> links.mapNotNull { it.getString(S.REVIEW_ID) }.toSet() }
    }

    private suspend fun hasVoted(reviewId: String, uid: String): Boolean =
        runCatching {
            reviews.document(reviewId).collection(S.HELPFUL_VOTES).document(uid).get().await().exists()
        }.getOrDefault(false)

    // --- Yazma: değerlendirme -------------------------------------------------

    override suspend fun submitReview(draft: ReviewDraft): AppResult<String> {
        if (!ReviewRules.isComplete(draft)) return AppResult.Failure(AppError.INVALID_REVIEW)
        val uid = auth.currentUser?.uid ?: return AppResult.Failure(AppError.INVALID_CREDENTIALS)
        val offeringId = S.offeringId(draft.courseId, draft.instructorId)
        val myLink = myReviewsRef(uid).document(offeringId)
        val userRef = db.collection(S.USERS).document(uid)

        // Kurallar da kontrol ediyor; burada önceden bakmak kullanıcıya doğru hata mesajını gösterir.
        val precheck = firebaseCall {
            when {
                myLink.get().await().exists() -> AppError.ALREADY_REVIEWED
                isInCooldown(userRef.get().await()) -> AppError.RATE_LIMITED
                else -> null
            }
        }
        when (precheck) {
            is AppResult.Failure -> return precheck
            is AppResult.Success -> precheck.data?.let { return AppResult.Failure(it) }
        }

        val reviewRef = reviews.document()
        return firebaseCall {
            val batch = db.batch()
            batch.set(
                reviewRef,
                mapOf(
                    S.COURSE_ID to draft.courseId,
                    S.INSTRUCTOR_ID to draft.instructorId,
                    S.TERM to draft.term,
                    S.SCORES to draft.scores.mapKeys { it.key.name },
                    S.TAGS to draft.tags.map { it.name }.sorted(),
                    S.COMMENT to draft.comment?.trim()?.takeIf { it.isNotEmpty() },
                    S.HELPFUL_COUNT to 0,
                    S.REPORT_COUNT to 0,
                    S.STATUS to ReviewStatus.PUBLISHED.name,
                    S.CREATED_AT to FieldValue.serverTimestamp(),
                ),
            )
            batch.set(
                myLink,
                mapOf(S.REVIEW_ID to reviewRef.id, S.CREATED_AT to FieldValue.serverTimestamp()),
            )
            batch.update(userRef, S.LAST_REVIEW_AT, FieldValue.serverTimestamp())
            batch.updateSummaries(
                reviewId = reviewRef.id,
                courseId = draft.courseId,
                instructorId = draft.instructorId,
                countDelta = 1,
                scoreDelta = draft.scores,
                tagDelta = draft.tags.associateWith { 1 },
            )
            batch.commit().await()
            reviewRef.id
        }
    }

    override suspend fun updateReview(reviewId: String, draft: ReviewDraft): AppResult<Unit> {
        if (!ReviewRules.isComplete(draft)) return AppResult.Failure(AppError.INVALID_REVIEW)
        val reviewRef = reviews.document(reviewId)
        val old = when (val result = firebaseCall { reviewRef.get().await() }) {
            is AppResult.Failure -> return result
            is AppResult.Success -> result.data.toReview(isMine = true, isHelpfulByMe = false)
                ?: return AppResult.Failure(AppError.NOT_FOUND)
        }
        // Değerlendirmenin dersi ve hocası değiştirilemez; değiştirmek için silip yeniden yazılır.
        if (old.courseId != draft.courseId || old.instructorId != draft.instructorId) {
            return AppResult.Failure(AppError.INVALID_REVIEW)
        }
        return firebaseCall {
            val batch = db.batch()
            batch.update(
                reviewRef,
                mapOf(
                    S.TERM to draft.term,
                    S.SCORES to draft.scores.mapKeys { it.key.name },
                    S.TAGS to draft.tags.map { it.name }.sorted(),
                    S.COMMENT to draft.comment?.trim()?.takeIf { it.isNotEmpty() },
                    S.UPDATED_AT to FieldValue.serverTimestamp(),
                ),
            )
            batch.updateSummaries(
                reviewId = reviewId,
                courseId = old.courseId,
                instructorId = old.instructorId,
                countDelta = 0,
                scoreDelta = CourseCriterion.entries.associateWith { (draft.scores[it] ?: 0) - (old.scores[it] ?: 0) },
                tagDelta = CourseStructureTag.entries.associateWith {
                    (if (it in draft.tags) 1 else 0) - (if (it in old.tags) 1 else 0)
                },
            )
            batch.commit().await()
        }
    }

    override suspend fun deleteReview(reviewId: String): AppResult<Unit> {
        val uid = auth.currentUser?.uid ?: return AppResult.Failure(AppError.INVALID_CREDENTIALS)
        val reviewRef = reviews.document(reviewId)
        val old = when (val result = firebaseCall { reviewRef.get().await() }) {
            is AppResult.Failure -> return result
            is AppResult.Success -> result.data.toReview(isMine = true, isHelpfulByMe = false)
                ?: return AppResult.Failure(AppError.NOT_FOUND)
        }
        return firebaseCall {
            val batch = db.batch()
            batch.delete(reviewRef)
            batch.delete(myReviewsRef(uid).document(S.offeringId(old.courseId, old.instructorId)))
            batch.updateSummaries(
                reviewId = reviewId,
                courseId = old.courseId,
                instructorId = old.instructorId,
                countDelta = -1,
                scoreDelta = old.scores.mapValues { -it.value },
                tagDelta = old.tags.associateWith { -1 },
            )
            batch.commit().await()
        }
    }

    /**
     * Ders, hoca ve ders–hoca belgelerindeki özetleri günceller. Kurallar, bu güncellemenin
     * [reviewId] değerlendirmesinin önceki ve sonraki hali arasındaki farka eşit olduğunu doğrular.
     */
    private fun WriteBatch.updateSummaries(
        reviewId: String,
        courseId: String,
        instructorId: String,
        countDelta: Int,
        scoreDelta: Map<CourseCriterion, Int>,
        tagDelta: Map<CourseStructureTag, Int>,
    ) {
        val rating = buildMap<String, Any> {
            put("${S.RATING}.${S.COUNT}", FieldValue.increment(countDelta.toLong()))
            CourseCriterion.entries.forEach { c ->
                put("${S.RATING}.${S.SUMS}.${c.name}", FieldValue.increment((scoreDelta[c] ?: 0).toLong()))
            }
            put(S.LAST_REVIEW_ID, reviewId)
            put(S.UPDATED_AT, FieldValue.serverTimestamp())
        }
        val courseFields = rating + CourseStructureTag.entries.associate { t ->
            "${S.TAG_COUNTS}.${t.name}" to FieldValue.increment((tagDelta[t] ?: 0).toLong())
        }
        update(db.collection(S.COURSES).document(courseId), courseFields)
        update(db.collection(S.INSTRUCTORS).document(instructorId), rating)
        update(db.collection(S.OFFERINGS).document(S.offeringId(courseId, instructorId)), rating)
    }

    // --- Faydalı oy ve bildirim -----------------------------------------------

    override suspend fun toggleHelpful(reviewId: String): AppResult<Boolean> {
        val uid = auth.currentUser?.uid ?: return AppResult.Failure(AppError.INVALID_CREDENTIALS)
        val reviewRef = reviews.document(reviewId)
        val voteRef = reviewRef.collection(S.HELPFUL_VOTES).document(uid)
        return firebaseCall {
            val hadVote = voteRef.get().await().exists()
            val batch = db.batch()
            if (hadVote) {
                batch.delete(voteRef)
                batch.update(reviewRef, S.HELPFUL_COUNT, FieldValue.increment(-1))
            } else {
                batch.set(voteRef, mapOf(S.CREATED_AT to FieldValue.serverTimestamp()))
                batch.update(reviewRef, S.HELPFUL_COUNT, FieldValue.increment(1))
            }
            batch.commit().await()
            !hadVote
        }
    }

    override suspend fun reportReview(reviewId: String, reason: ReportReason, note: String?): AppResult<Unit> {
        val uid = auth.currentUser?.uid ?: return AppResult.Failure(AppError.INVALID_CREDENTIALS)
        val reportRef = db.collection(S.REPORTS).document(S.reportId(reviewId, uid))
        return firebaseCall {
            // Aynı kişi aynı yorumu ikinci kez bildirirse sessizce başarılı sayılır.
            if (reportRef.get().await().exists()) return@firebaseCall
            val batch = db.batch()
            batch.set(
                reportRef,
                mapOf(
                    S.REVIEW_ID to reviewId,
                    S.REASON to reason.name,
                    S.NOTE to note?.trim()?.take(MAX_NOTE_LENGTH)?.takeIf { it.isNotEmpty() },
                    S.CREATED_AT to FieldValue.serverTimestamp(),
                ),
            )
            batch.update(reviews.document(reviewId), S.REPORT_COUNT, FieldValue.increment(1))
            batch.commit().await()
        }
    }

    // --- Yardımcılar ------------------------------------------------------------

    private fun myReviewsRef(uid: String) =
        db.collection(S.USERS).document(uid).collection(S.MY_REVIEWS)

    private fun isInCooldown(user: DocumentSnapshot): Boolean {
        val last = user.getTimestamp(S.LAST_REVIEW_AT)?.toDate()?.time ?: return false
        return System.currentTimeMillis() - last < S.REVIEW_COOLDOWN_MILLIS
    }

    private fun ReviewSort.comparator(): Comparator<Review> = when (this) {
        ReviewSort.NEWEST -> compareByDescending { it.createdAtMillis }
        ReviewSort.MOST_HELPFUL -> compareByDescending<Review> { it.helpfulCount }.thenByDescending { it.createdAtMillis }
    }

    private companion object {
        const val MAX_NOTE_LENGTH = 500
    }
}
