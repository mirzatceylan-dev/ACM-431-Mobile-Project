package edu.yeditepe.sevenstars.ui.search

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.Department
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.RatingSummary
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Ara ekranının görünümünü ve dokunmalarını ViewModel'siz, hazır bir durumla dener. */
class SearchContentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun text(@StringRes id: Int, vararg args: Any): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id, *args)

    private val departments = listOf(
        Department("bm", "Bilgisayar Mühendisliği Lisans Programı", "Mühendislik ve Doğa Bilimleri Fakültesi"),
        Department("vcd", "Görsel İletişim Tasarımı Lisans Programı", "İletişim Fakültesi"),
    )
    private val instructors = listOf(
        Instructor("can-aksoy", "Can Aksoy", departmentIds = listOf("bm")),
        Instructor("gul-bakan", "Gül Bakan", departmentIds = listOf("vcd")),
    )

    private fun course(id: String, code: String, name: String, overall: Double, count: Int) = Course(
        id = id, code = code, nameTr = name, nameEn = null, credits = 3, ects = 6, departmentId = "bm",
        faculty = "Mühendislik ve Doğa Bilimleri Fakültesi", openThisTerm = true, isElective = true,
        rating = RatingSummary(overall, count),
    )

    private val state = SearchUiState(
        filters = SearchFilters(query = "mobil"),
        results = listOf(
            course("cse-344", "CSE 344", "Mobil Cihaz Uygulama Geliştirme", 5.6, 86),
            course("cse-476", "CSE 476", "Mobil ve Kablosuz Ağlar", 4.9, 31),
        ),
        departments = departments,
        instructors = instructors,
    )

    private var query: String? = null
    private var cleared = 0
    private var openTermToggles = 0
    private var minRatingToggles = 0
    private var openedCourse: String? = null
    private var department: String? = "henüz seçilmedi"
    private var instructor: String? = "henüz seçilmedi"
    private var faculty: String? = "henüz seçilmedi"

    private fun show(ui: SearchUiState) {
        composeRule.setContent {
            SevenStarsTheme {
                SearchContent(
                    uiState = ui,
                    onQueryChange = { query = it },
                    onClearQuery = { cleared++ },
                    onToggleOpenThisTerm = { openTermToggles++ },
                    onToggleMinRating = { minRatingToggles++ },
                    onDepartmentSelect = { department = it },
                    onFacultySelect = { faculty = it },
                    onInstructorSelect = { instructor = it },
                    onCourseClick = { openedCourse = it },
                )
            }
        }
    }

    @Test
    fun showsTitleChipsResultCountAndCourses() {
        show(state)
        composeRule.onNodeWithText(text(R.string.search_title)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.search_filter_open_term)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.search_filter_department)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.search_filter_instructor)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.search_filter_faculty)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.search_filter_min_rating)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.search_result_count, 2)).assertIsDisplayed()
        composeRule.onNodeWithText("Mobil Cihaz Uygulama Geliştirme").assertIsDisplayed()
        composeRule.onNodeWithText("Mobil ve Kablosuz Ağlar").assertIsDisplayed()
    }

    @Test
    fun typingReportsTheNewText() {
        show(state.copy(filters = SearchFilters()))
        composeRule.onNode(hasSetTextAction()).performTextInput("ma")
        assertEquals("ma", query)
    }

    @Test
    fun hintIsShownOnlyWhileTheFieldIsEmpty() {
        show(state.copy(filters = SearchFilters()))
        composeRule.onNodeWithText(text(R.string.search_hint)).assertIsDisplayed()
    }

    @Test
    fun clearButtonAppearsWithTextAndClears() {
        show(state)
        composeRule.onNodeWithContentDescription(text(R.string.search_clear)).performClick()
        assertEquals(1, cleared)
    }

    @Test
    fun clearButtonIsHiddenWhenFieldIsEmpty() {
        show(state.copy(filters = SearchFilters()))
        composeRule.onAllNodesWithText(text(R.string.search_clear)).assertCountEquals(0)
    }

    @Test
    fun toggleChipsReportTheirTaps() {
        show(state)
        composeRule.onNodeWithText(text(R.string.search_filter_open_term)).performClick()
        composeRule.onNodeWithText(text(R.string.search_filter_min_rating)).performClick()
        assertEquals(1, openTermToggles)
        assertEquals(1, minRatingToggles)
    }

    @Test
    fun tappingACourseReportsItsId() {
        show(state)
        composeRule.onNodeWithText("Mobil ve Kablosuz Ağlar").performClick()
        assertEquals("cse-476", openedCourse)
    }

    @Test
    fun departmentChipOpensPickerAndSelectionIsReported() {
        show(state)
        composeRule.onNodeWithText(text(R.string.search_filter_department)).performClick()
        composeRule.onNodeWithText(text(R.string.search_picker_department)).assertIsDisplayed()
        composeRule.onNodeWithText("Bilgisayar Müh.").performClick()
        assertEquals("bm", department)
        // seçimden sonra pencere kapanır
        composeRule.onAllNodesWithText(text(R.string.search_picker_department)).assertCountEquals(0)
    }

    @Test
    fun pickerAllOptionClearsTheFilter() {
        show(state.copy(filters = SearchFilters(departmentId = "bm")))
        composeRule.onNodeWithText("Bilgisayar Müh.").performClick() // seçili bölümün çipi pencereyi açar
        composeRule.onNodeWithText(text(R.string.search_picker_all)).performClick()
        assertEquals(null, department)
    }

    @Test
    fun instructorAndFacultyPickersListTheirOptions() {
        show(state)
        composeRule.onNodeWithText(text(R.string.search_filter_instructor)).performClick()
        composeRule.onNodeWithText("Gül Bakan").performClick()
        assertEquals("gul-bakan", instructor)

        composeRule.onNodeWithText(text(R.string.search_filter_faculty)).performClick()
        composeRule.onNodeWithText("İletişim").performClick()
        assertEquals("İletişim Fakültesi", faculty)
    }

    @Test
    fun selectedFiltersShowTheirValueOnTheChip() {
        show(
            state.copy(
                filters = SearchFilters(departmentId = "vcd", instructorId = "can-aksoy", faculty = "İletişim Fakültesi"),
            ),
        )
        composeRule.onNodeWithText("Görsel İletişim Tasarımı").assertIsDisplayed()
        composeRule.onNodeWithText("Can Aksoy").assertIsDisplayed()
        composeRule.onNodeWithText("İletişim").assertIsDisplayed()
    }

    @Test
    fun noMatchesShowsTheNoResultsMessageWhenFiltersAreActive() {
        show(state.copy(results = emptyList()))
        composeRule.onNodeWithText(text(R.string.search_no_results)).assertIsDisplayed()
    }

    @Test
    fun emptyCatalogWithoutFiltersShowsNoCoursesMessage() {
        show(SearchUiState(results = emptyList()))
        composeRule.onNodeWithText(text(R.string.search_no_courses)).assertIsDisplayed()
    }
}
