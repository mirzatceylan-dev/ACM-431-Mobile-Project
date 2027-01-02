package edu.yeditepe.sevenstars.ui.instructor

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.platform.app.InstrumentationRegistry
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.CourseCriterion
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.InstructorCriterion
import edu.yeditepe.sevenstars.domain.model.Offering
import edu.yeditepe.sevenstars.domain.model.RatingSummary
import edu.yeditepe.sevenstars.domain.model.Review
import edu.yeditepe.sevenstars.domain.model.ReviewStatus
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Hoca detay ekranının durumlarını ve dokunmalarını ViewModel'siz, hazır bir durumla dener. */
class InstructorDetailContentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun text(@StringRes id: Int, vararg args: Any): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id, *args)

    private val course = Course(
        id = "cse-344", code = "CSE 344", nameTr = "Mobil Cihaz Uygulama Geliştirme", nameEn = null,
        credits = 3, ects = 6, departmentId = "bm", faculty = "Mühendislik", openThisTerm = true,
    )

    private val instructor = Instructor(
        id = "ayse-yilmaz", name = "Ayşe Yılmaz", title = "Dr.", departmentIds = listOf("bm"),
        rating = RatingSummary(
            overall = 5.9, count = 52,
            criteria = mapOf(
                InstructorCriterion.TEACHING to 6.2, InstructorCriterion.GRADING to 5.8,
                InstructorCriterion.DIFFICULTY to 4.1, InstructorCriterion.WORKLOAD to 4.9,
            ),
        ),
    )

    private fun review(id: String) = Review(
        id = id, courseId = "cse-344", instructorId = "ayse-yilmaz", term = "2025 Güz",
        scores = CourseCriterion.entries.associateWith { 6 }, tags = emptySet(),
        comment = "Konuyu örneklerle anlatıyor $id.", helpfulCount = 15, status = ReviewStatus.PUBLISHED,
        createdAtMillis = 0L, updatedAtMillis = null,
    )

    private val state = InstructorDetailUiState(
        isLoading = false,
        instructor = instructor,
        departmentsLabel = "Bilgisayar Mühendisliği",
        courses = listOf(
            InstructorCourse(
                course,
                Offering("cse-344", "ayse-yilmaz", listOf("2025 Bahar", "2025 Güz"), true, RatingSummary(5.9, 34)),
            ),
        ),
        reviews = listOf(InstructorReview(review("r1"), "CSE 344")),
    )

    private var backs = 0
    private var openedCourse: String? = null
    private var helpfulReview: String? = null
    private var seeAll = 0

    private fun show(ui: InstructorDetailUiState, withSeeAll: Boolean = false) {
        composeRule.setContent {
            SevenStarsTheme {
                InstructorDetailContent(
                    uiState = ui,
                    onBack = { backs++ },
                    onCourseClick = { openedCourse = it },
                    onHelpfulClick = { helpfulReview = it },
                    onSeeAllReviewsClick = if (withSeeAll) ({ seeAll++ }) else null,
                )
            }
        }
    }

    private fun scrollTo(value: String) {
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(value))
    }

    @Test
    fun showsHeaderWithInitialsNameAndDepartment() {
        show(state)
        composeRule.onNodeWithText("AY").assertIsDisplayed()
        composeRule.onNodeWithText("Dr. Ayşe Yılmaz").assertIsDisplayed()
        composeRule.onNodeWithText("Bilgisayar Mühendisliği").assertIsDisplayed()
    }

    @Test
    fun showsRatingCardAndAllFiveCriteriaIncludingAccessibility() {
        show(state)
        composeRule.onNodeWithText("52 değerlendirme").assertIsDisplayed()
        scrollTo(text(R.string.instructor_criteria_title))
        composeRule.onNodeWithText(text(R.string.instructor_criteria_title)).assertIsDisplayed()
        for (label in listOf(
            R.string.criterion_teaching, R.string.criterion_grading, R.string.criterion_accessibility,
            R.string.criterion_difficulty, R.string.criterion_workload,
        )) {
            composeRule.onNodeWithText(text(label)).assertIsDisplayed()
        }
    }

    @Test
    fun showsTheCoursesTheInstructorTeaches() {
        show(state)
        scrollTo("CSE 344")
        composeRule.onNodeWithText(text(R.string.instructor_courses_title)).assertIsDisplayed()
        composeRule.onNodeWithText("CSE 344").assertIsDisplayed()
        composeRule.onNodeWithText("Mobil Cihaz Uygulama Geliştirme").assertIsDisplayed()
        composeRule.onNodeWithText("Son: 2025 Güz").assertIsDisplayed()
        composeRule.onNodeWithText("5,9 · 34 değerlendirme").assertIsDisplayed()
    }

    @Test
    fun showsRecentReviewsWithTermAndCourseCodeInTheTitle() {
        show(state)
        for (expected in listOf(
            text(R.string.instructor_reviews_title),
            "2025 Güz · CSE 344",
            "Konuyu örneklerle anlatıyor r1.",
            text(R.string.review_helpful, 15),
            text(R.string.review_report),
        )) {
            scrollTo(expected)
            composeRule.onNodeWithText(expected).assertIsDisplayed()
        }
    }

    @Test
    fun backButtonReportsItsTap() {
        show(state)
        composeRule.onNodeWithContentDescription(text(R.string.nav_back)).performClick()
        assertEquals(1, backs)
    }

    @Test
    fun tappingACourseReportsItsId() {
        show(state)
        scrollTo("Mobil Cihaz Uygulama Geliştirme")
        composeRule.onNodeWithText("Mobil Cihaz Uygulama Geliştirme").performClick()
        assertEquals("cse-344", openedCourse)
    }

    @Test
    fun tappingHelpfulReportsTheReviewId() {
        show(state)
        scrollTo(text(R.string.review_helpful, 15))
        composeRule.onNodeWithText(text(R.string.review_helpful, 15)).performClick()
        assertEquals("r1", helpfulReview)
    }

    @Test
    fun seeAllLinkIsHiddenUntilItsScreenExists() {
        show(state, withSeeAll = false)
        scrollTo(text(R.string.instructor_reviews_title))
        composeRule.onAllNodesWithText(text(R.string.instructor_see_all)).assertCountEquals(0)
    }

    @Test
    fun seeAllLinkAppearsAndReportsItsTap() {
        show(state, withSeeAll = true)
        scrollTo(text(R.string.instructor_see_all))
        composeRule.onNodeWithText(text(R.string.instructor_see_all)).performClick()
        assertEquals(1, seeAll)
    }

    @Test
    fun instructorWithoutCoursesOrReviewsShowsFriendlyMessages() {
        show(state.copy(courses = emptyList(), reviews = emptyList()))
        scrollTo(text(R.string.instructor_courses_empty))
        composeRule.onNodeWithText(text(R.string.instructor_courses_empty)).assertIsDisplayed()
        scrollTo(text(R.string.instructor_reviews_empty))
        composeRule.onNodeWithText(text(R.string.instructor_reviews_empty)).assertIsDisplayed()
    }

    @Test
    fun failedReviewsShowAMessageButKeepTheInstructor() {
        show(state.copy(reviews = null, reviewsFailed = true))
        composeRule.onNodeWithText("Dr. Ayşe Yılmaz").assertIsDisplayed()
        scrollTo(text(R.string.instructor_reviews_failed))
        composeRule.onNodeWithText(text(R.string.instructor_reviews_failed)).assertIsDisplayed()
    }

    @Test
    fun instructorWithoutRatingsOrDepartmentStillRenders() {
        val bare = instructor.copy(title = null, rating = RatingSummary.empty())
        show(state.copy(instructor = bare, departmentsLabel = null))
        composeRule.onNodeWithText("Ayşe Yılmaz").assertIsDisplayed()
        composeRule.onNodeWithText("0 değerlendirme").assertIsDisplayed()
    }

    @Test
    fun showsLoadingWithABackButton() {
        show(InstructorDetailUiState())
        composeRule.onNodeWithContentDescription(text(R.string.common_loading)).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(text(R.string.nav_back)).performClick()
        assertEquals(1, backs)
    }

    @Test
    fun showsNotFoundWithABackButton() {
        show(InstructorDetailUiState(isLoading = false, instructor = null))
        composeRule.onNodeWithText(text(R.string.instructor_not_found)).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(text(R.string.nav_back)).performClick()
        assertEquals(1, backs)
    }
}
