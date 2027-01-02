package edu.yeditepe.sevenstars.ui.course

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasNoClickAction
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
import edu.yeditepe.sevenstars.domain.model.CourseStructureTag
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.Offering
import edu.yeditepe.sevenstars.domain.model.RatingSummary
import edu.yeditepe.sevenstars.domain.model.Review
import edu.yeditepe.sevenstars.domain.model.ReviewStatus
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Ders detay ekranının (yeni Figma tasarımı) durumlarını ve dokunmalarını ViewModel'siz dener. */
class CourseDetailContentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun text(@StringRes id: Int, vararg args: Any): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id, *args)

    private val course = Course(
        id = "cse-344", code = "CSE 344", nameTr = "Mobil Cihaz Uygulama Geliştirme", nameEn = null,
        credits = 3, ects = 6, departmentId = "bm", faculty = "Mühendislik", openThisTerm = true, isElective = true,
        rating = RatingSummary(
            overall = 5.6, count = 86,
            criteria = mapOf(
                CourseCriterion.SATISFACTION to 5.6, CourseCriterion.DIFFICULTY to 4.2,
                CourseCriterion.WORKLOAD to 4.8, CourseCriterion.TEACHING to 5.9, CourseCriterion.GRADING to 5.3,
            ),
        ),
        structureTags = setOf(CourseStructureTag.PROJECT, CourseStructureTag.MIDTERM, CourseStructureTag.QUIZ),
    )

    private val ayse = Instructor("ayse-yilmaz", "Ayşe Yılmaz", departmentIds = listOf("bm"))

    private fun review(id: String, helpful: Int = 24, mine: Boolean = false) = Review(
        id = id, courseId = "cse-344", instructorId = "ayse-yilmaz", term = "2025 Güz",
        scores = CourseCriterion.entries.associateWith { 6 }, tags = emptySet(),
        comment = "Proje ağırlıklı bir ders $id.", helpfulCount = helpful, status = ReviewStatus.PUBLISHED,
        createdAtMillis = 0L, updatedAtMillis = null, isMine = mine,
    )

    private val state = CourseDetailUiState(
        isLoading = false,
        course = course,
        departmentName = "Bilgisayar Mühendisliği Lisans Programı",
        instructors = listOf(
            CourseInstructor(
                ayse,
                Offering("cse-344", "ayse-yilmaz", listOf("2025 Bahar", "2025 Güz"), true, RatingSummary(5.9, 52)),
            ),
        ),
        reviews = listOf(CourseReview(review("r1"), "Ayşe Yılmaz")),
    )

    private var backs = 0
    private var rates = 0
    private var openedInstructor: String? = null
    private var helpfulReview: String? = null
    private var seeAll = 0

    private fun show(ui: CourseDetailUiState, withSeeAll: Boolean = false) {
        composeRule.setContent {
            SevenStarsTheme {
                CourseDetailContent(
                    uiState = ui,
                    onBack = { backs++ },
                    onRateClick = { rates++ },
                    onInstructorClick = { openedInstructor = it },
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
    fun showsHeaderWithCodeNameAndMeta() {
        show(state)
        composeRule.onNodeWithText("CSE 344").assertIsDisplayed()
        composeRule.onNodeWithText("Mobil Cihaz Uygulama Geliştirme").assertIsDisplayed()
        composeRule.onNodeWithText("Bilgisayar Mühendisliği · 6 AKTS · Seçmeli").assertIsDisplayed()
    }

    @Test
    fun rateButtonIsPinnedAtTheBottomAndReportsItsTap() {
        show(state)
        // Kaydırmadan görünür: sayfanın altında sabit
        composeRule.onNodeWithText(text(R.string.course_rate_button)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.course_rate_button)).performClick()
        assertEquals(1, rates)
    }

    @Test
    fun buttonBecomesEditWhenTheUserAlreadyReviewed() {
        show(state.copy(reviews = listOf(CourseReview(review("mine", helpful = 0, mine = true), null))))
        composeRule.onNodeWithText(text(R.string.course_edit_review)).assertIsDisplayed()
        composeRule.onAllNodesWithText(text(R.string.course_rate_button)).assertCountEquals(0)
        composeRule.onNodeWithText(text(R.string.course_edit_review)).performClick()
        assertEquals(1, rates)
    }

    @Test
    fun showsRatingCardAndCriteriaUnderTheirTitles() {
        show(state)
        composeRule.onNodeWithText("86 değerlendirme").assertIsDisplayed()
        scrollTo(text(R.string.course_criteria_title))
        composeRule.onNodeWithText(text(R.string.course_criteria_title)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.criterion_satisfaction)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.criterion_grading)).assertIsDisplayed()
    }

    @Test
    fun showsOnlyTheMajorityTagsUnderTheirTitle() {
        show(state)
        scrollTo(text(R.string.course_structure_title))
        composeRule.onNodeWithText(text(R.string.course_structure_title)).assertIsDisplayed()
        composeRule.onNodeWithText("Proje").assertIsDisplayed()
        composeRule.onNodeWithText("Vize").assertIsDisplayed()
        composeRule.onNodeWithText("Quiz").assertIsDisplayed()
        composeRule.onAllNodesWithText("Final").assertCountEquals(0)
    }

    @Test
    fun showsInstructorsUnderTheirTitleWithLastTermAndReviewCount() {
        show(state)
        scrollTo(text(R.string.course_instructors_title))
        composeRule.onNodeWithText(text(R.string.course_instructors_title)).assertIsDisplayed()
        composeRule.onNodeWithText("Ayşe Yılmaz").assertIsDisplayed()
        composeRule.onNodeWithText("Son: 2025 Güz · 52 değerlendirme").assertIsDisplayed()
    }

    @Test
    fun reviewsSectionShowsTheTotalCountAndCardParts() {
        show(state)
        for (expected in listOf(
            text(R.string.course_reviews_title_count, 1),
            "2025 Güz · Ayşe Yılmaz",
            "Proje ağırlıklı bir ders r1.",
            text(R.string.review_helpful, 24),
            text(R.string.review_report),
        )) {
            scrollTo(expected)
            composeRule.onNodeWithText(expected).assertIsDisplayed()
        }
    }

    @Test
    fun ownReviewIsLabelledAndHasNoReportNorHelpfulTap() {
        val mine = CourseReview(review("mine", helpful = 0, mine = true), null)
        show(state.copy(reviews = listOf(mine, CourseReview(review("r1"), "Ayşe Yılmaz"))))
        scrollTo("2025 Güz · Senin yorumun")
        composeRule.onNodeWithText("2025 Güz · Senin yorumun").assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.review_helpful, 0)).assertHasNoClickAction()
        // "Bildir" yalnızca diğer kişinin yorumunda var
        scrollTo(text(R.string.review_report))
        composeRule.onAllNodesWithText(text(R.string.review_report)).assertCountEquals(1)
    }

    @Test
    fun onlyThreeReviewsAreShownButTheTitleCountsAll() {
        val many = (1..5).map { CourseReview(review("r$it"), "Ayşe Yılmaz") }
        show(state.copy(reviews = many))
        scrollTo(text(R.string.course_reviews_title_count, 5))
        composeRule.onNodeWithText(text(R.string.course_reviews_title_count, 5)).assertIsDisplayed()
        scrollTo("Proje ağırlıklı bir ders r3.")
        composeRule.onNodeWithText("Proje ağırlıklı bir ders r3.").assertIsDisplayed()
        composeRule.onAllNodesWithText("Proje ağırlıklı bir ders r4.").assertCountEquals(0)
    }

    @Test
    fun backButtonReportsItsTap() {
        show(state)
        composeRule.onNodeWithContentDescription(text(R.string.nav_back)).performClick()
        assertEquals(1, backs)
    }

    @Test
    fun tappingAnInstructorReportsItsId() {
        show(state)
        scrollTo("Ayşe Yılmaz")
        composeRule.onNodeWithText("Ayşe Yılmaz").performClick()
        assertEquals("ayse-yilmaz", openedInstructor)
    }

    @Test
    fun tappingHelpfulReportsTheReviewId() {
        show(state)
        scrollTo(text(R.string.review_helpful, 24))
        composeRule.onNodeWithText(text(R.string.review_helpful, 24)).performClick()
        assertEquals("r1", helpfulReview)
    }

    @Test
    fun seeAllLinkIsHiddenUntilItsScreenExists() {
        show(state, withSeeAll = false)
        scrollTo(text(R.string.course_reviews_title_count, 1))
        composeRule.onAllNodesWithText(text(R.string.course_see_all)).assertCountEquals(0)
    }

    @Test
    fun seeAllLinkAppearsAndReportsItsTap() {
        show(state, withSeeAll = true)
        scrollTo(text(R.string.course_see_all))
        composeRule.onNodeWithText(text(R.string.course_see_all)).performClick()
        assertEquals(1, seeAll)
    }

    @Test
    fun courseWithoutTagsInstructorsOrRatingsStillRenders() {
        val bare = course.copy(structureTags = emptySet(), rating = RatingSummary.empty(), isElective = null)
        show(state.copy(course = bare, instructors = emptyList(), reviews = emptyList()))
        composeRule.onNodeWithText("Bilgisayar Mühendisliği · 6 AKTS").assertIsDisplayed()
        scrollTo(text(R.string.course_reviews_empty))
        composeRule.onNodeWithText(text(R.string.course_reviews_empty)).assertIsDisplayed()
        composeRule.onAllNodesWithText(text(R.string.course_structure_title)).assertCountEquals(0)
        composeRule.onAllNodesWithText(text(R.string.course_instructors_title)).assertCountEquals(0)
    }

    @Test
    fun failedReviewsShowAMessageButKeepTheCourse() {
        show(state.copy(reviews = null, reviewsFailed = true))
        scrollTo(text(R.string.course_reviews_failed))
        composeRule.onNodeWithText(text(R.string.course_reviews_failed)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.course_rate_button)).assertIsDisplayed()
    }

    @Test
    fun showsLoadingWithABackButtonAndNoRateBar() {
        show(CourseDetailUiState())
        composeRule.onNodeWithContentDescription(text(R.string.common_loading)).assertIsDisplayed()
        composeRule.onAllNodesWithText(text(R.string.course_rate_button)).assertCountEquals(0)
        composeRule.onNodeWithContentDescription(text(R.string.nav_back)).performClick()
        assertEquals(1, backs)
    }

    @Test
    fun showsNotFoundWithABackButtonAndNoRateBar() {
        show(CourseDetailUiState(isLoading = false, course = null))
        composeRule.onNodeWithText(text(R.string.course_not_found)).assertIsDisplayed()
        composeRule.onAllNodesWithText(text(R.string.course_rate_button)).assertCountEquals(0)
        composeRule.onNodeWithContentDescription(text(R.string.nav_back)).performClick()
        assertEquals(1, backs)
    }
}
