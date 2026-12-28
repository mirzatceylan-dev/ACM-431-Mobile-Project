package edu.yeditepe.sevenstars.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.Department
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.Offering
import edu.yeditepe.sevenstars.domain.model.RatingSummary
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Katalog sorgularını bellekte çalışan gerçek bir Room veritabanıyla dener (emülatör/cihaz gerekir). */
@RunWith(AndroidJUnit4::class)
class CatalogDaoTest {

    private lateinit var db: SevenStarsDatabase
    private val dao get() = db.catalogDao()

    private val departments = listOf(
        Department("isl", "İşletme Lisans Programı", "İşletme Fakültesi"),
        Department("bm", "Bilgisayar Mühendisliği Lisans Programı", "Mühendislik ve Doğa Bilimleri Fakültesi"),
    )

    private val courses = listOf(
        course("cse-344", "CSE 344", "Mobil Cihaz Uygulama Geliştirme", "bm", open = true, overall = 5.6, count = 86),
        course("cse-211", "CSE 211", "Veri Yapıları", "bm", open = true, overall = 4.2, count = 31),
        course("cse-499", "CSE 499", "Bitirme Projesi", "bm", open = false, overall = null, count = 0),
        course("isl-101", "ISL 101", "İşletmeye Giriş", "isl", open = true, overall = 6.1, count = 142),
    )

    private val instructors = listOf(
        Instructor("berc-deruni", "Berç DERUNİ", departmentIds = listOf("bm")),
        Instructor("gul-bakan", "Gül BAKAN", departmentIds = listOf("isl"),
            rating = RatingSummary(overall = 6.0, count = 10)),
    )

    private val offerings = listOf(
        Offering("cse-344", "berc-deruni", listOf("2025 Güz", "2026 Güz"), isCurrentTerm = true),
        Offering("cse-211", "berc-deruni", listOf("2024 Güz"), isCurrentTerm = false),
        Offering("isl-101", "gul-bakan", listOf("2026 Güz"), isCurrentTerm = true),
    )

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), SevenStarsDatabase::class.java)
            .build()
        runBlocking { fill() }
    }

    @After
    fun tearDown() {
        db.close()
    }

    private suspend fun fill() = dao.replaceAll(
        departments.map { it.toEntity() },
        courses.map { it.toEntity() },
        instructors.map { it.toEntity() },
        offerings.map { it.toEntity() },
    )

    private fun search(
        text: String = "",
        openOnly: Boolean = false,
        departmentId: String? = null,
        faculty: String? = null,
        instructorId: String? = null,
        minRating: Double? = null,
    ): List<String> = runBlocking {
        dao.observeCourses(normalizeForSearch(text), openOnly, departmentId, faculty, instructorId, minRating)
            .first().map { it.id }
    }

    @Test
    fun noFiltersReturnsAllCoursesSortedByCode() {
        assertEquals(listOf("cse-211", "cse-344", "cse-499", "isl-101"), search())
    }

    @Test
    fun searchByCodeWithOrWithoutSpace() {
        assertEquals(listOf("cse-344"), search("cse 344"))
        assertEquals(listOf("cse-344"), search("CSE344"))
    }

    @Test
    fun searchIgnoresTurkishLettersAndCase() {
        assertEquals(listOf("isl-101"), search("isletmeye"))
        assertEquals(listOf("isl-101"), search("İŞLETMEYE GİRİŞ"))
        assertEquals(listOf("cse-344"), search("gelistirme"))
    }

    @Test
    fun searchFindsCoursesByInstructorName() {
        assertEquals(listOf("cse-211", "cse-344"), search("berc"))
        assertEquals(listOf("isl-101"), search("GÜL bakan"))
    }

    @Test
    fun openOnlyHidesClosedCourses() {
        assertEquals(listOf("cse-211", "cse-344", "isl-101"), search(openOnly = true))
    }

    @Test
    fun departmentAndFacultyFilters() {
        assertEquals(listOf("isl-101"), search(departmentId = "isl"))
        assertEquals(listOf("cse-211", "cse-344", "cse-499"), search(faculty = "Mühendislik ve Doğa Bilimleri Fakültesi"))
    }

    @Test
    fun instructorFilterListsOnlyTheirCourses() {
        assertEquals(listOf("cse-211", "cse-344"), search(instructorId = "berc-deruni"))
    }

    @Test
    fun minRatingKeepsFiveAndAboveAndDropsUnrated() {
        assertEquals(listOf("cse-344", "isl-101"), search(minRating = 5.0))
    }

    @Test
    fun filtersCombine() {
        assertEquals(listOf("cse-344"), search(text = "mobil", openOnly = true, departmentId = "bm", minRating = 5.0))
        assertEquals(emptyList<String>(), search(text = "mobil", departmentId = "isl"))
    }

    @Test
    fun popularCoursesAreOrderedByReviewCount() = runBlocking {
        val ids = dao.observePopularCourses(3).first().map { it.id }
        assertEquals(listOf("isl-101", "cse-344", "cse-211"), ids)
    }

    @Test
    fun topInstructorsPutRatedOnesFirst() = runBlocking {
        val ids = dao.observeTopInstructors(10).first().map { it.id }
        assertEquals(listOf("gul-bakan", "berc-deruni"), ids)
    }

    @Test
    fun offeringsForCourseAndForInstructor() = runBlocking {
        assertEquals(listOf("berc-deruni"), dao.observeOfferingsForCourse("cse-344").first().map { it.instructorId })
        assertEquals(listOf("cse-344", "cse-211"), dao.observeOfferingsForInstructor("berc-deruni").first().map { it.courseId })
    }

    @Test
    fun singleCourseAndInstructorLookup() = runBlocking {
        assertEquals("CSE 344", dao.observeCourse("cse-344").first()?.code)
        assertNull(dao.observeCourse("yok").first())
        assertEquals("Gül BAKAN", dao.observeInstructor("gul-bakan").first()?.name)
    }

    @Test
    fun replaceAllRemovesWhatTheServerNoLongerHas() = runBlocking {
        dao.replaceAll(
            departments = departments.map { it.toEntity() },
            courses = courses.take(1).map { it.toEntity() },
            instructors = emptyList(),
            offerings = emptyList(),
        )
        assertEquals(listOf("cse-344"), search())
        assertEquals(emptyList<String>(), dao.observeTopInstructors(10).first().map { it.id })
    }

    private fun course(
        id: String, code: String, name: String, departmentId: String,
        open: Boolean, overall: Double?, count: Int,
    ) = Course(
        id = id, code = code, nameTr = name, nameEn = null, credits = 3, ects = 5,
        departmentId = departmentId,
        faculty = departments.first { it.id == departmentId }.faculty,
        openThisTerm = open,
        rating = RatingSummary(overall, count),
    )
}
