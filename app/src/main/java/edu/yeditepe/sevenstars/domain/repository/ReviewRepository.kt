package edu.yeditepe.sevenstars.domain.repository

import edu.yeditepe.sevenstars.domain.model.AppResult
import edu.yeditepe.sevenstars.domain.model.ReportReason
import edu.yeditepe.sevenstars.domain.model.Review
import edu.yeditepe.sevenstars.domain.model.ReviewDraft
import kotlinx.coroutines.flow.Flow

enum class ReviewSort { NEWEST, MOST_HELPFUL }

/** Değerlendirmeler, faydalı oy ve bildirim. Uygulaması: data/remote (Kişi 1). */
interface ReviewRepository {

    fun observeCourseReviews(courseId: String, sort: ReviewSort = ReviewSort.NEWEST): Flow<List<Review>>

    fun observeInstructorReviews(instructorId: String, sort: ReviewSort = ReviewSort.NEWEST): Flow<List<Review>>

    /** Profil > Değerlendirmelerim. */
    fun observeMyReviews(): Flow<List<Review>>

    /** Aynı ders–hoca ikilisi için ikinci değerlendirme [edu.yeditepe.sevenstars.domain.model.AppError.ALREADY_REVIEWED] döner. */
    suspend fun submitReview(draft: ReviewDraft): AppResult<String>

    suspend fun updateReview(reviewId: String, draft: ReviewDraft): AppResult<Unit>

    suspend fun deleteReview(reviewId: String): AppResult<Unit>

    /** Faydalı oyu açar/kapatır (yorum başına kişi başı tek oy). Yeni durumu döner. */
    suspend fun toggleHelpful(reviewId: String): AppResult<Boolean>

    suspend fun reportReview(reviewId: String, reason: ReportReason, note: String? = null): AppResult<Unit>
}
