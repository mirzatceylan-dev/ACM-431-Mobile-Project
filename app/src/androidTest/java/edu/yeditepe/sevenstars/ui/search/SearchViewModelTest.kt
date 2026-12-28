package edu.yeditepe.sevenstars.ui.search

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import edu.yeditepe.sevenstars.data.local.CatalogRemoteSource
import edu.yeditepe.sevenstars.data.local.CatalogRepositoryImpl
import edu.yeditepe.sevenstars.data.local.CatalogSnapshot
import edu.yeditepe.sevenstars.data.local.SevenStarsDatabase
import edu.yeditepe.sevenstars.domain.model.AppResult
import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.Department
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.Offering
import edu.yeditepe.sevenstars.domain.model.RatingSummary
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Ara'nın ViewModel'ini gerçek Room + gerçek repository ile dener: yazı yazılınca ve filtre açılınca
 * sonuç listesi gerçekten daralıyor mu? (Emülatör/cihaz gerekir.)
 */
@RunWith(AndroidJUnit4::class)
class SearchViewModelTest {

    private lateinit var db: SevenStarsDatabase
    private lateinit var viewModel: SearchViewModel

    private val departments = listOf(
        Department("bm", "Bilgisayar Mühendisliği Lisans Programı", "Mühendislik ve Doğa Bilimleri Fakültesi"),
        Department("isl", "İşletme Lisans Programı", "İşletme Fakültesi"),
    )

    private fun course(id: String, code: String, name: String, dep: String, open: Boolean, overall: Double?, count: Int) =
        Course(
            id = id, code = code, nameTr = name, nameEn = null, credits = 3, ects = 6, departmentId = dep,
            faculty = departments.first { it.id == dep }.faculty, openThisTerm = open,
            rating = RatingSummary(overall, count),
        )

    private val courses = listOf(
        course("cse-344", "CSE 344", "Mobil Cihaz Uygulama Geliştirme", "bm", open = true, overall = 5.6, count = 86),
        course("cse-211", "CSE 211", "Veri Yapıları", "bm", open = false, overall = 4.2, count = 31),
        course("isl-101", "ISL 101", "İşletmeye Giriş", "isl", open = true, overall = 6.1, count = 142),
    )
    private val instructors = listOf(
        Instructor("can-aksoy", "Can Aksoy", departmentIds = listOf("bm")),
        Instructor("gul-bakan", "Gül Bakan", departmentIds = listOf("isl")),
    )
    private val offerings = listOf(
        Offering("cse-344", "can-aksoy", listOf("2026 Güz"), true),
        Offering("cse-211", "can-aksoy", listOf("2024 Güz"), false),
        Offering("isl-101", "gul-bakan", listOf("2026 Güz"), true),
    )

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), SevenStarsDatabase::class.java)
            .build()
        val remote = object : CatalogRemoteSource {
            override suspend fun fetchCatalog(): AppResult<CatalogSnapshot> =
                AppResult.Success(CatalogSnapshot(departments, courses, instructors, offerings))
        }
        val repository = CatalogRepositoryImpl(db.catalogDao(), remote)
        runBlocking { repository.refresh() }
        viewModel = SearchViewModel(repository)
    }

    @After
    fun tearDown() {
        db.close()
    }

    /** Sonuç listesi beklenen kimliklere ulaşana kadar (en çok 5 sn) bekler ve kimlikleri döner. */
    private fun awaitResultIds(expected: List<String>): List<String> = runBlocking {
        withTimeout(5_000) {
            viewModel.uiState.first { state -> state.results?.map { it.id } == expected }
        }.results!!.map { it.id }
    }

    @Test
    fun startsWithAllCoursesAndFillsThePickerData() {
        assertEquals(listOf("cse-211", "cse-344", "isl-101"), awaitResultIds(listOf("cse-211", "cse-344", "isl-101")))
        val state = viewModel.uiState.value
        assertEquals(2, state.departments.size)
        assertEquals(listOf("Can Aksoy", "Gül Bakan"), state.instructors.map { it.name })
        assertEquals(listOf("İşletme Fakültesi", "Mühendislik ve Doğa Bilimleri Fakültesi"), state.faculties)
    }

    @Test
    fun typingNarrowsResultsAndClearingRestoresThem() {
        viewModel.onQueryChange("MOBİL")
        assertEquals(listOf("cse-344"), awaitResultIds(listOf("cse-344")))

        viewModel.onClearQuery()
        awaitResultIds(listOf("cse-211", "cse-344", "isl-101"))
    }

    @Test
    fun searchByInstructorNameFindsTheirCourses() {
        // "gül" tek başına "Uygulama" kelimesinin içinde de geçer ("uy-gul-ama"), bu yüzden ad soyad aranır
        viewModel.onQueryChange("gül bakan")
        awaitResultIds(listOf("isl-101"))
    }

    @Test
    fun openThisTermAndMinRatingChipsFilter() {
        viewModel.onToggleOpenThisTerm()
        awaitResultIds(listOf("cse-344", "isl-101"))

        viewModel.onToggleMinRating()
        awaitResultIds(listOf("cse-344", "isl-101"))

        viewModel.onToggleOpenThisTerm()
        viewModel.onToggleMinRating()
        awaitResultIds(listOf("cse-211", "cse-344", "isl-101"))
    }

    @Test
    fun departmentFacultyAndInstructorPickersFilter() {
        viewModel.onDepartmentSelect("isl")
        awaitResultIds(listOf("isl-101"))
        viewModel.onDepartmentSelect(null)

        viewModel.onFacultySelect("Mühendislik ve Doğa Bilimleri Fakültesi")
        awaitResultIds(listOf("cse-211", "cse-344"))
        viewModel.onFacultySelect(null)

        viewModel.onInstructorSelect("gul-bakan")
        awaitResultIds(listOf("isl-101"))
    }

    @Test
    fun filtersCombineAndNoMatchGivesAnEmptyListNotNull() {
        viewModel.onDepartmentSelect("isl")
        viewModel.onToggleMinRating()
        viewModel.onQueryChange("veri")
        awaitResultIds(emptyList())
        assertEquals(true, viewModel.uiState.value.filters.hasActiveFilters)
    }
}
