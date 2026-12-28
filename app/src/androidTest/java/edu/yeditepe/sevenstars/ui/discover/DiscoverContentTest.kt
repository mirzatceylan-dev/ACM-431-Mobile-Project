package edu.yeditepe.sevenstars.ui.discover

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.domain.model.AppError
import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.Department
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.RatingSummary
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Keşfet ekranının durumlarını ve dokunmalarını ViewModel'siz, hazır bir durumla dener. */
class DiscoverContentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun text(@StringRes id: Int, vararg args: Any): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id, *args)

    private val departments = listOf(
        Department("bm", "Bilgisayar Mühendisliği Lisans Programı", "Mühendislik"),
        Department("vcd", "Görsel İletişim Tasarımı Lisans Programı", "İletişim"),
    )

    private val content = DiscoverUiState(
        isRefreshing = false,
        hasCatalog = true,
        greetingName = "Deniz",
        departments = departments,
        popularCourses = listOf(
            Course(
                id = "cse-344", code = "CSE 344", nameTr = "Mobil Cihaz Uygulama Geliştirme", nameEn = null,
                credits = 3, ects = 6, departmentId = "bm", faculty = "Mühendislik", openThisTerm = true,
                rating = RatingSummary(overall = 5.6, count = 86),
            ),
        ),
        topInstructors = listOf(
            Instructor("merve-caskurlu", "Merve Caşkurlu", departmentIds = listOf("vcd"),
                rating = RatingSummary(6.1, 40)),
        ),
    )

    private var searchClicks = 0
    private var retries = 0
    private var openedCourse: String? = null
    private var openedInstructor: String? = null
    private var selectedDepartment: String? = "henüz seçilmedi"

    private fun show(state: DiscoverUiState, seeAll: Boolean = false) {
        composeRule.setContent {
            SevenStarsTheme {
                DiscoverContent(
                    uiState = state,
                    onSearchClick = { searchClicks++ },
                    onDepartmentSelect = { selectedDepartment = it },
                    onCourseClick = { openedCourse = it },
                    onInstructorClick = { openedInstructor = it },
                    onRetry = { retries++ },
                    onSeeAllCoursesClick = if (seeAll) ({}) else null,
                    onSeeAllInstructorsClick = if (seeAll) ({}) else null,
                )
            }
        }
    }

    @Test
    fun showsGreetingTitleSectionsCoursesAndInstructors() {
        show(content)
        composeRule.onNodeWithText(text(R.string.discover_greeting_named, "Deniz")).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.discover_title)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.discover_popular_courses)).assertIsDisplayed()
        composeRule.onNodeWithText("Mobil Cihaz Uygulama Geliştirme").assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.discover_top_instructors)).assertIsDisplayed()
        composeRule.onNodeWithText("Merve Caşkurlu").assertIsDisplayed()
        // "Görsel İletişim Tasarımı" iki yerde görünür: bölüm çipi ve hoca satırının alt yazısı
        composeRule.onAllNodesWithText("Görsel İletişim Tasarımı").assertCountEquals(2)
    }

    @Test
    fun greetingWithoutNameIsJustMerhaba() {
        show(content.copy(greetingName = null))
        composeRule.onNodeWithText(text(R.string.discover_greeting)).assertIsDisplayed()
    }

    @Test
    fun tappingSearchBoxOpensSearch() {
        show(content)
        composeRule.onNodeWithText(text(R.string.discover_search_hint)).performClick()
        assertEquals(1, searchClicks)
    }

    @Test
    fun tappingCourseAndInstructorReportsTheirIds() {
        show(content)
        composeRule.onNodeWithText("Mobil Cihaz Uygulama Geliştirme").performClick()
        composeRule.onNodeWithText("Merve Caşkurlu").performClick()
        assertEquals("cse-344", openedCourse)
        assertEquals("merve-caskurlu", openedInstructor)
    }

    @Test
    fun departmentChipsReportTheirSelection() {
        show(content)
        composeRule.onNodeWithText("Bilgisayar Müh.").performClick()
        assertEquals("bm", selectedDepartment)
        composeRule.onNodeWithText(text(R.string.discover_department_all)).performClick()
        assertEquals(null, selectedDepartment)
    }

    @Test
    fun seeAllLinksAreHiddenUntilTheirScreensExist() {
        show(content, seeAll = false)
        // "Tümü" yazısı yalnızca bölüm çipinde kalır (1 tane); iki "Tümü" bağlantısı görünmez.
        composeRule.onAllNodesWithText(text(R.string.discover_see_all)).assertCountEquals(1)
    }

    @Test
    fun seeAllLinksAppearWhenProvided() {
        show(content, seeAll = true)
        // Bölüm çipi + iki bağlantı
        composeRule.onAllNodesWithText(text(R.string.discover_see_all)).assertCountEquals(3)
    }

    @Test
    fun emptyDepartmentShowsHintInsteadOfCards() {
        show(content.copy(selectedDepartmentId = "vcd", popularCourses = emptyList(), topInstructors = emptyList()))
        composeRule.onAllNodesWithText(text(R.string.discover_section_empty)).assertCountEquals(2)
    }

    @Test
    fun showsLoadingWhileFirstRefreshRuns() {
        show(DiscoverUiState())
        composeRule.onNodeWithContentDescription(text(R.string.common_loading)).assertIsDisplayed()
    }

    @Test
    fun showsNetworkErrorWithRetry() {
        show(DiscoverUiState(isRefreshing = false, error = AppError.NETWORK))
        composeRule.onNodeWithText(text(R.string.discover_error_network)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.common_retry)).performClick()
        assertEquals(1, retries)
    }

    @Test
    fun showsGenericErrorForOtherErrors() {
        show(DiscoverUiState(isRefreshing = false, error = AppError.UNKNOWN))
        composeRule.onNodeWithText(text(R.string.discover_error_generic)).assertIsDisplayed()
    }

    @Test
    fun showsEmptyMessageWhenServerHasNoCourses() {
        show(DiscoverUiState(isRefreshing = false, error = AppError.NOT_FOUND))
        composeRule.onNodeWithText(text(R.string.discover_empty)).assertIsDisplayed()
    }

    @Test
    fun cachedCatalogStaysVisibleEvenIfRefreshFailed() {
        show(content.copy(error = AppError.NETWORK))
        composeRule.onNodeWithText("Mobil Cihaz Uygulama Geliştirme").assertIsDisplayed()
    }
}
