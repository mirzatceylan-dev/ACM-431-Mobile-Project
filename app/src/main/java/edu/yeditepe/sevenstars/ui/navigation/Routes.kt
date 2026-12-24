package edu.yeditepe.sevenstars.ui.navigation

/**
 * Uygulamadaki tüm rotalar. Yeni ekran için rota Kişi 3'ten istenir.
 */
object Routes {
    // Açılış ve giriş akışı (alt menüsüz)
    const val SPLASH = "splash"
    const val AUTH = "auth"
    const val VERIFY_EMAIL = "verify_email"
    const val FORGOT_PASSWORD = "forgot_password"

    // Alt menüdeki ana sekmeler
    const val DISCOVER = "discover"
    const val SEARCH = "search"
    const val FAVORITES = "favorites"
    const val PROFILE = "profile"

    // Argümanlı rotalar
    const val ARG_COURSE_ID = "courseId"
    const val ARG_INSTRUCTOR_ID = "instructorId"

    const val COURSE_DETAIL = "course/{$ARG_COURSE_ID}"
    const val INSTRUCTOR_DETAIL = "instructor/{$ARG_INSTRUCTOR_ID}"
    const val RATE = "rate/{$ARG_COURSE_ID}"

    fun courseDetail(courseId: String) = "course/$courseId"
    fun instructorDetail(instructorId: String) = "instructor/$instructorId"
    fun rate(courseId: String) = "rate/$courseId"
}
