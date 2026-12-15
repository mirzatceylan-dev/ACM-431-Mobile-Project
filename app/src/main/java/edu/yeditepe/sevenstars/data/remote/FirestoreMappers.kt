package edu.yeditepe.sevenstars.data.remote

import com.google.firebase.firestore.DocumentSnapshot
import edu.yeditepe.sevenstars.domain.model.CourseCriterion
import edu.yeditepe.sevenstars.domain.model.CourseStructureTag
import edu.yeditepe.sevenstars.domain.model.InstructorCriterion
import edu.yeditepe.sevenstars.domain.model.RatingSummary
import edu.yeditepe.sevenstars.domain.model.Review
import edu.yeditepe.sevenstars.domain.model.ReviewStatus

private val ESTIMATE = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

/**
 * `rating` alanını ({count, sums}) kriter ortalamalarına çevirir.
 * Genel puan, kriter ortalamalarının ortalamasıdır. Ders ve ders–hoca belgeleri için kullanılır.
 */
fun Map<*, *>?.toCourseRating(): RatingSummary<CourseCriterion> {
    val count = (this?.get(FirestoreSchema.COUNT) as? Number)?.toInt() ?: 0
    if (this == null || count <= 0) return RatingSummary.empty()
    val sums = this[FirestoreSchema.SUMS] as? Map<*, *> ?: emptyMap<String, Any>()
    val criteria = CourseCriterion.entries.associateWith { c ->
        ((sums[c.name] as? Number)?.toDouble() ?: 0.0) / count
    }
    return RatingSummary(overall = criteria.values.average(), count = count, criteria = criteria)
}

/**
 * Hoca belgesindeki `rating` alanını hoca kriterlerine çevirir. Değerlendir formunda olmadığı için
 * Ulaşılabilirlik (ACCESSIBILITY) hesaplanmaz; açık soru (docs/ARCHITECTURE.md).
 */
fun Map<*, *>?.toInstructorRating(): RatingSummary<InstructorCriterion> {
    val course = toCourseRating()
    if (!course.hasRatings) return RatingSummary.empty()
    val mapping = mapOf(
        InstructorCriterion.TEACHING to CourseCriterion.TEACHING,
        InstructorCriterion.GRADING to CourseCriterion.GRADING,
        InstructorCriterion.DIFFICULTY to CourseCriterion.DIFFICULTY,
        InstructorCriterion.WORKLOAD to CourseCriterion.WORKLOAD,
    )
    val criteria = mapping.mapNotNull { (ic, cc) -> course.criteria[cc]?.let { ic to it } }.toMap()
    return RatingSummary(overall = course.overall, count = course.count, criteria = criteria)
}

/** Ders belgesindeki `tagCounts` alanından, değerlendirenlerin yarısından fazlasının seçtiği etiketler. */
fun DocumentSnapshot.majorityTags(): Set<CourseStructureTag> {
    val count = ((get(FirestoreSchema.RATING) as? Map<*, *>)?.get(FirestoreSchema.COUNT) as? Number)?.toInt() ?: 0
    if (count == 0) return emptySet()
    val tagCounts = get(FirestoreSchema.TAG_COUNTS) as? Map<*, *> ?: return emptySet()
    return CourseStructureTag.entries.filter { tag ->
        ((tagCounts[tag.name] as? Number)?.toInt() ?: 0) * 2 > count
    }.toSet()
}

/** reviews/{id} belgesini [Review] modeline çevirir; bozuk belgede null döner. */
internal fun DocumentSnapshot.toReview(isMine: Boolean, isHelpfulByMe: Boolean): Review? {
    val scoresRaw = get(FirestoreSchema.SCORES) as? Map<*, *> ?: return null
    val scores = CourseCriterion.entries.mapNotNull { c ->
        (scoresRaw[c.name] as? Number)?.toInt()?.let { c to it }
    }.toMap()
    if (scores.size != CourseCriterion.entries.size) return null
    val tags = (get(FirestoreSchema.TAGS) as? List<*>).orEmpty()
        .mapNotNull { name -> CourseStructureTag.entries.firstOrNull { it.name == name } }
        .toSet()
    val status = ReviewStatus.entries.firstOrNull { it.name == getString(FirestoreSchema.STATUS) }
        ?: return null
    return Review(
        id = id,
        courseId = getString(FirestoreSchema.COURSE_ID) ?: return null,
        instructorId = getString(FirestoreSchema.INSTRUCTOR_ID) ?: return null,
        term = getString(FirestoreSchema.TERM).orEmpty(),
        scores = scores,
        tags = tags,
        comment = getString(FirestoreSchema.COMMENT),
        helpfulCount = getLong(FirestoreSchema.HELPFUL_COUNT)?.toInt() ?: 0,
        status = status,
        createdAtMillis = getTimestamp(FirestoreSchema.CREATED_AT, ESTIMATE)?.toDate()?.time ?: 0L,
        updatedAtMillis = getTimestamp(FirestoreSchema.UPDATED_AT, ESTIMATE)?.toDate()?.time,
        isMine = isMine,
        isHelpfulByMe = isHelpfulByMe,
    )
}
