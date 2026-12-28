package edu.yeditepe.sevenstars.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import edu.yeditepe.sevenstars.domain.model.AppError
import edu.yeditepe.sevenstars.domain.model.AppResult
import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.Department
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.Offering
import edu.yeditepe.sevenstars.domain.repository.CourseFilter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Repository'yi bellekte çalışan gerçek Room ve sahte sunucu kaynağıyla dener. */
@RunWith(AndroidJUnit4::class)
class CatalogRepositoryImplTest {

    /** Sunucuyu taklit eder: sıradaki yanıtı dışarıdan ayarlanır. */
    private class FakeRemote(var response: AppResult<CatalogSnapshot>) : CatalogRemoteSource {
        var calls = 0
        override suspend fun fetchCatalog(): AppResult<CatalogSnapshot> {
            calls++
            return response
        }
    }

    private lateinit var db: SevenStarsDatabase
    private lateinit var remote: FakeRemote
    private lateinit var repository: CatalogRepositoryImpl

    private val department = Department("isl", "İşletme Lisans Programı", "İşletme Fakültesi")
    private val instructor = Instructor("gul-bakan", "Gül BAKAN", departmentIds = listOf("isl"))

    private fun course(id: String, code: String, name: String, open: Boolean = true) = Course(
        id = id, code = code, nameTr = name, nameEn = null, credits = 3, ects = 5,
        departmentId = "isl", faculty = department.faculty, openThisTerm = open,
    )

    private fun snapshot(vararg courses: Course) = CatalogSnapshot(
        departments = listOf(department),
        courses = courses.toList(),
        instructors = listOf(instructor),
        offerings = courses.map { Offering(it.id, instructor.id, listOf("2026 Güz"), isCurrentTerm = true) },
    )

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), SevenStarsDatabase::class.java)
            .build()
        remote = FakeRemote(AppResult.Success(snapshot(course("isl-101", "ISL 101", "İşletmeye Giriş"))))
        repository = CatalogRepositoryImpl(db.catalogDao(), remote)
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun courseIds(filter: CourseFilter = CourseFilter()): List<String> = runBlocking {
        repository.observeCourses(filter).first().map { it.id }
    }

    @Test
    fun cacheIsEmptyBeforeFirstRefresh() {
        assertEquals(emptyList<String>(), courseIds())
    }

    @Test
    fun refreshFillsTheCacheAndEveryObserverSeesIt() = runBlocking {
        assertEquals(AppResult.Success(Unit), repository.refresh())

        assertEquals(listOf("isl-101"), courseIds())
        assertEquals("ISL 101", repository.observeCourse("isl-101").first()?.code)
        assertEquals("Gül BAKAN", repository.observeInstructor("gul-bakan").first()?.name)
        assertEquals(listOf("isl"), repository.observeDepartments().first().map { it.id })
        assertEquals(listOf("gul-bakan"), repository.observeOfferingsForCourse("isl-101").first().map { it.instructorId })
        assertEquals(listOf("isl-101"), repository.observePopularCourses(5).first().map { it.id })
        assertEquals(listOf("gul-bakan"), repository.observeTopInstructors(5).first().map { it.id })
    }

    @Test
    fun searchTextIsNormalizedBeforeQuerying() = runBlocking {
        repository.refresh()
        assertEquals(listOf("isl-101"), courseIds(CourseFilter(query = "İŞLETMEYE")))
        assertEquals(listOf("isl-101"), courseIds(CourseFilter(query = "GÜL bakan")))
        assertEquals(emptyList<String>(), courseIds(CourseFilter(query = "hukuk")))
    }

    @Test
    fun serverErrorKeepsTheOldCacheAndReturnsTheError() = runBlocking {
        repository.refresh()
        remote.response = AppResult.Failure(AppError.NETWORK)

        assertEquals(AppResult.Failure(AppError.NETWORK), repository.refresh())
        assertEquals(listOf("isl-101"), courseIds())
    }

    @Test
    fun emptyCatalogFromServerDoesNotWipeTheCache() = runBlocking {
        repository.refresh()
        remote.response = AppResult.Success(CatalogSnapshot(emptyList(), emptyList(), emptyList(), emptyList()))

        assertEquals(AppResult.Failure(AppError.NOT_FOUND), repository.refresh())
        assertEquals(listOf("isl-101"), courseIds())
    }

    @Test
    fun secondRefreshReplacesTheCatalog() = runBlocking {
        repository.refresh()
        remote.response = AppResult.Success(snapshot(course("isl-202", "ISL 202", "Pazarlama")))

        assertTrue(repository.refresh() is AppResult.Success)
        assertEquals(listOf("isl-202"), courseIds())
        assertEquals(2, remote.calls)
    }
}
