package edu.yeditepe.sevenstars.data.remote

/**
 * Firestore koleksiyon ve alan adları. firestore.rules ve docs/ARCHITECTURE.md ile aynı olmalı.
 */
internal object FirestoreSchema {
    const val DEPARTMENTS = "departments"
    const val COURSES = "courses"
    const val INSTRUCTORS = "instructors"
    const val OFFERINGS = "offerings"
    const val REVIEWS = "reviews"
    const val HELPFUL_VOTES = "helpfulVotes"
    const val REPORTS = "reports"
    const val USERS = "users"
    const val MY_REVIEWS = "myReviews"
    const val FAVORITES = "favorites"

    // reviews
    const val COURSE_ID = "courseId"
    const val INSTRUCTOR_ID = "instructorId"
    const val TERM = "term"
    const val SCORES = "scores"
    const val TAGS = "tags"
    const val COMMENT = "comment"
    const val HELPFUL_COUNT = "helpfulCount"
    const val REPORT_COUNT = "reportCount"
    const val STATUS = "status"
    const val CREATED_AT = "createdAt"
    const val UPDATED_AT = "updatedAt"

    // ders / hoca / ders–hoca özet alanları
    const val RATING = "rating"
    const val COUNT = "count"
    const val SUMS = "sums"
    const val TAG_COUNTS = "tagCounts"
    const val LAST_REVIEW_ID = "lastReviewId"

    // users
    const val DISPLAY_NAME = "displayName"
    const val EMAIL = "email"
    const val LAST_REVIEW_AT = "lastReviewAt"
    const val REVIEW_ID = "reviewId"

    // favorites / reports
    const val TYPE = "type"
    const val TARGET_ID = "targetId"
    const val ADDED_AT = "addedAt"
    const val REASON = "reason"
    const val NOTE = "note"

    /** Bu kadar bildirim alan yorum, yönetici bakana kadar listelerde gösterilmez (görev 25). */
    const val REPORT_HIDE_THRESHOLD = 3L

    /** İki değerlendirme arasında beklenmesi gereken süre (görev 27); kurallardaki süreyle aynı. */
    const val REVIEW_COOLDOWN_MILLIS = 30_000L

    fun offeringId(courseId: String, instructorId: String) = "${courseId}__$instructorId"
    fun favoriteId(type: String, targetId: String) = "${type}__$targetId"
    fun reportId(reviewId: String, uid: String) = "${reviewId}__$uid"
}
