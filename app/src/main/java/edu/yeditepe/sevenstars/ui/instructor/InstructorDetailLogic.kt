package edu.yeditepe.sevenstars.ui.instructor

import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.Department
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.Offering
import edu.yeditepe.sevenstars.domain.model.Review
import edu.yeditepe.sevenstars.ui.course.departmentHeaderLabel
import edu.yeditepe.sevenstars.ui.course.latestTerm

// Hoca detay ekranının ekrandan bağımsız küçük kuralları. Saf fonksiyonlardır, birim testle denenir.

/** "Son yorumlar" bölümünde en çok bu kadar yorum gösterilir (tamamı "Tümü" listesinde, görev 44). */
internal const val RECENT_REVIEW_LIMIT = 3

/** Hocanın verdiği bir ders ve bu ikilinin (ders + hoca) puanı ("Verdiği dersler" kartı). */
data class InstructorCourse(val course: Course, val offering: Offering)

/** Bir yorum ve hangi derse yazıldığı (yorum başlığında "2025 Güz · CSE 344"). */
data class InstructorReview(val review: Review, val courseCode: String?)

/**
 * Hocanın derslerini sıralar: bu dönem verdikleri önce, sonra en yeni dönemi olanlar, eşitlikte ders koduna göre.
 * Katalogda bulunamayan dersin satırı atlanır.
 */
internal fun buildInstructorCourses(offerings: List<Offering>, courses: List<Course>): List<InstructorCourse> {
    val byId = courses.associateBy { it.id }
    return offerings
        .mapNotNull { offering -> byId[offering.courseId]?.let { InstructorCourse(it, offering) } }
        .sortedWith(
            compareByDescending<InstructorCourse> { it.offering.isCurrentTerm }
                .thenByDescending { latestTerm(it.offering) }
                .thenBy { it.course.code },
        )
}

/** Yorumların ilk [limit] tanesini (gelen sıra korunur) ders koduyla birlikte döner; ders bulunamazsa kod null. */
internal fun buildInstructorReviews(
    reviews: List<Review>,
    courses: List<Course>,
    limit: Int = RECENT_REVIEW_LIMIT,
): List<InstructorReview> {
    val codes = courses.associate { it.id to it.code }
    return reviews.take(limit).map { InstructorReview(it, codes[it.courseId]) }
}

/** Başlıktaki ad: unvan biliniyorsa "Doç. Dr. Can Aksoy", bilinmiyorsa yalnızca ad. */
internal fun instructorDisplayName(instructor: Instructor): String =
    listOfNotNull(instructor.title, instructor.name).joinToString(" ")

/** Başlıktaki alt yazı: hocanın ders verdiği bölümler, virgülle; hiçbiri bilinmiyorsa null. */
internal fun instructorDepartmentsLabel(departmentIds: List<String>, departments: List<Department>): String? {
    val byId = departments.associateBy { it.id }
    return departmentIds
        .mapNotNull { byId[it]?.let { department -> departmentHeaderLabel(department.name) } }
        .distinct()
        .joinToString(", ")
        .ifEmpty { null }
}
