package edu.yeditepe.sevenstars.domain.repository

import edu.yeditepe.sevenstars.domain.model.AppResult
import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.Department
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.Offering
import kotlinx.coroutines.flow.Flow

/** Ara ekranındaki filtreler. Boş bırakılan filtre uygulanmaz. */
data class CourseFilter(
    val query: String = "",
    val openThisTermOnly: Boolean = false,
    val departmentId: String? = null,
    val faculty: String? = null,
    val instructorId: String? = null,
    val minRating: Double? = null, // "Puan 5+" için 5.0
)

/**
 * Ders, hoca ve bölüm verisi (salt okunur; veriyi Kişi 2'nin scripti yazar).
 * Uygulaması Firestore + Room önbellek birleşimidir (data/remote + data/local).
 */
interface CatalogRepository {

    fun observeDepartments(): Flow<List<Department>>

    fun observeCourses(filter: CourseFilter = CourseFilter()): Flow<List<Course>>

    fun observeCourse(courseId: String): Flow<Course?>

    fun observeInstructor(instructorId: String): Flow<Instructor?>

    /** Ders detayındaki "Bu dersi verenler" ve Değerlendir'deki hoca seçimi için. */
    fun observeOfferingsForCourse(courseId: String): Flow<List<Offering>>

    /** Hoca detayındaki "Verdiği dersler" için. */
    fun observeOfferingsForInstructor(instructorId: String): Flow<List<Offering>>

    /** Keşfet: en çok değerlendirilen dersler. */
    fun observePopularCourses(limit: Int = 10): Flow<List<Course>>

    /** Keşfet: en yüksek puanlı hocalar. */
    fun observeTopInstructors(limit: Int = 10): Flow<List<Instructor>>

    /** Önbelleği sunucudan tazeler (çekerek yenileme). */
    suspend fun refresh(): AppResult<Unit>
}
