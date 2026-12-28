package edu.yeditepe.sevenstars.data.local

import edu.yeditepe.sevenstars.domain.model.AppError
import edu.yeditepe.sevenstars.domain.model.AppResult
import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.Department
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.Offering
import edu.yeditepe.sevenstars.domain.repository.CatalogRepository
import edu.yeditepe.sevenstars.domain.repository.CourseFilter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

/**
 * Katalog (bölüm, ders, hoca) için tek doğruluk kaynağı Room önbelleğidir: ekranlar yalnızca oradan okur,
 * böylece liste internetsiz de görünür. [refresh] sunucudaki güncel kataloğu çekip önbelleği değiştirir.
 */
@Singleton
class CatalogRepositoryImpl @Inject constructor(
    private val dao: CatalogDao,
    private val remote: CatalogRemoteSource,
) : CatalogRepository {

    override fun observeDepartments(): Flow<List<Department>> =
        dao.observeDepartments().map { list -> list.map { it.toDomain() } }

    override fun observeCourses(filter: CourseFilter): Flow<List<Course>> =
        dao.observeCourses(
            query = normalizeForSearch(filter.query),
            openOnly = filter.openThisTermOnly,
            departmentId = filter.departmentId,
            faculty = filter.faculty,
            instructorId = filter.instructorId,
            minRating = filter.minRating,
        ).map { list -> list.map { it.toDomain() } }

    override fun observeCourse(courseId: String): Flow<Course?> =
        dao.observeCourse(courseId).map { it?.toDomain() }

    override fun observeInstructor(instructorId: String): Flow<Instructor?> =
        dao.observeInstructor(instructorId).map { it?.toDomain() }

    override fun observeOfferingsForCourse(courseId: String): Flow<List<Offering>> =
        dao.observeOfferingsForCourse(courseId).map { list -> list.map { it.toDomain() } }

    override fun observeOfferingsForInstructor(instructorId: String): Flow<List<Offering>> =
        dao.observeOfferingsForInstructor(instructorId).map { list -> list.map { it.toDomain() } }

    override fun observePopularCourses(limit: Int): Flow<List<Course>> =
        dao.observePopularCourses(limit).map { list -> list.map { it.toDomain() } }

    override fun observeTopInstructors(limit: Int): Flow<List<Instructor>> =
        dao.observeTopInstructors(limit).map { list -> list.map { it.toDomain() } }

    /**
     * Sunucudaki kataloğu çekip önbelleği değiştirir. Sunucu hata verirse ya da hiç ders döndürmezse
     * (veri henüz yüklenmemiş) eski önbellek silinmez, hata döner.
     */
    override suspend fun refresh(): AppResult<Unit> {
        val catalog = when (val result = remote.fetchCatalog()) {
            is AppResult.Failure -> return result
            is AppResult.Success -> result.data
        }
        if (catalog.courses.isEmpty()) return AppResult.Failure(AppError.NOT_FOUND)
        return try {
            dao.replaceAll(
                departments = catalog.departments.map { it.toEntity() },
                courses = catalog.courses.map { it.toEntity() },
                instructors = catalog.instructors.map { it.toEntity() },
                offerings = catalog.offerings.map { it.toEntity() },
            )
            AppResult.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppResult.Failure(AppError.UNKNOWN)
        }
    }
}
