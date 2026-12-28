package edu.yeditepe.sevenstars.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/**
 * Katalog tablolarına erişim. Okuma işlemleri [Flow] döner: tablo değişince ekran kendiliğinden güncellenir.
 * Yazma işlemleri `suspend` fonksiyondur.
 */
@Dao
abstract class CatalogDao {

    @Query("SELECT * FROM departments ORDER BY name")
    abstract fun observeDepartments(): Flow<List<DepartmentEntity>>

    /**
     * Ara ekranı. Boş bırakılan filtre (boş metin, `false`, `null`) uygulanmaz.
     *
     * @param query [normalizeForSearch] ile sadeleştirilmiş arama metni; ders kodu, ders adı ya da
     * dersi veren hocanın adında geçer.
     * @param instructorId Yalnızca bu hocanın verdiği dersler.
     * @param minRating Genel puanı bu değerden düşük olmayan dersler ("Puan 5+" için 5.0).
     */
    @Query(
        """
        SELECT * FROM courses
        WHERE (:query = ''
               OR instr(searchKey, :query) > 0
               OR id IN (SELECT o.courseId FROM offerings o
                         JOIN instructors i ON i.id = o.instructorId
                         WHERE instr(i.searchKey, :query) > 0))
          AND (:openOnly = 0 OR openThisTerm = 1)
          AND (:departmentId IS NULL OR departmentId = :departmentId)
          AND (:faculty IS NULL OR faculty = :faculty)
          AND (:instructorId IS NULL OR id IN (SELECT courseId FROM offerings WHERE instructorId = :instructorId))
          AND (:minRating IS NULL OR ratingOverall >= :minRating)
        ORDER BY code
        """
    )
    abstract fun observeCourses(
        query: String,
        openOnly: Boolean,
        departmentId: String?,
        faculty: String?,
        instructorId: String?,
        minRating: Double?,
    ): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE id = :courseId")
    abstract fun observeCourse(courseId: String): Flow<CourseEntity?>

    @Query("SELECT * FROM instructors WHERE id = :instructorId")
    abstract fun observeInstructor(instructorId: String): Flow<InstructorEntity?>

    /** Dersi verenler: bu dönem verenler önce. */
    @Query("SELECT * FROM offerings WHERE courseId = :courseId ORDER BY isCurrentTerm DESC, instructorId")
    abstract fun observeOfferingsForCourse(courseId: String): Flow<List<OfferingEntity>>

    /** Hocanın verdiği dersler: bu dönem verdikleri önce. */
    @Query("SELECT * FROM offerings WHERE instructorId = :instructorId ORDER BY isCurrentTerm DESC, courseId")
    abstract fun observeOfferingsForInstructor(instructorId: String): Flow<List<OfferingEntity>>

    /** En çok değerlendirilen dersler; hiç değerlendirme yokken bu dönem açık olanlar öne gelir. */
    @Query("SELECT * FROM courses ORDER BY ratingCount DESC, openThisTerm DESC, code LIMIT :limit")
    abstract fun observePopularCourses(limit: Int): Flow<List<CourseEntity>>

    /** En yüksek puanlı hocalar; puanı olmayanlar (null) listenin sonuna düşer. */
    @Query("SELECT * FROM instructors ORDER BY ratingOverall DESC, ratingCount DESC, name LIMIT :limit")
    abstract fun observeTopInstructors(limit: Int): Flow<List<InstructorEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertDepartments(items: List<DepartmentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertCourses(items: List<CourseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertInstructors(items: List<InstructorEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertOfferings(items: List<OfferingEntity>)

    @Query("DELETE FROM departments")
    abstract suspend fun clearDepartments()

    @Query("DELETE FROM courses")
    abstract suspend fun clearCourses()

    @Query("DELETE FROM instructors")
    abstract suspend fun clearInstructors()

    @Query("DELETE FROM offerings")
    abstract suspend fun clearOfferings()

    /**
     * Önbelleği sunucudan gelen güncel katalogla değiştirir. Tek işlemde (transaction) yapıldığı için
     * ekranlar yarım bir liste görmez; yeni yılda kalkan dersler de önbellekten temizlenir.
     */
    @Transaction
    open suspend fun replaceAll(
        departments: List<DepartmentEntity>,
        courses: List<CourseEntity>,
        instructors: List<InstructorEntity>,
        offerings: List<OfferingEntity>,
    ) {
        clearDepartments()
        clearCourses()
        clearInstructors()
        clearOfferings()
        insertDepartments(departments)
        insertCourses(courses)
        insertInstructors(instructors)
        insertOfferings(offerings)
    }
}
