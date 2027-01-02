package edu.yeditepe.sevenstars.ui.course

import edu.yeditepe.sevenstars.domain.model.CourseCriterion
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.Offering
import edu.yeditepe.sevenstars.domain.model.RatingSummary
import edu.yeditepe.sevenstars.domain.model.Review
import edu.yeditepe.sevenstars.domain.model.ReviewStatus
import edu.yeditepe.sevenstars.domain.model.Term
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CourseDetailLogicTest {

    private val ali = Instructor("ali", "Ali Veli")
    private val ayse = Instructor("ayse", "Ayşe Yılmaz")
    private val can = Instructor("can", "Can Aksoy")
    private val instructors = listOf(ali, ayse, can)

    private fun offering(
        instructorId: String,
        terms: List<String>,
        current: Boolean = false,
        ratingCount: Int = 0,
    ) = Offering("cse-344", instructorId, terms, current, RatingSummary(null, ratingCount))

    private fun review(id: String, instructorId: String, mine: Boolean = false) = Review(
        id = id, courseId = "cse-344", instructorId = instructorId, term = "2025 Güz",
        scores = CourseCriterion.entries.associateWith { 5 }, tags = emptySet(), comment = null,
        helpfulCount = 0, status = ReviewStatus.PUBLISHED, createdAtMillis = 0L, updatedAtMillis = null,
        isMine = mine,
    )

    private fun ids(list: List<CourseInstructor>) = list.map { it.instructor.id }

    @Test
    fun `instructors teaching this term come first`() {
        val offerings = listOf(
            offering("ali", listOf("2026 Güz"), current = false),
            offering("ayse", listOf("2024 Güz"), current = true),
        )
        assertEquals(listOf("ayse", "ali"), ids(buildCourseInstructors(offerings, instructors)))
    }

    @Test
    fun `then the most recent term wins`() {
        val offerings = listOf(
            offering("ali", listOf("2024 Güz")),
            offering("ayse", listOf("2025 Bahar", "2025 Güz")),
            offering("can", listOf("2025 Bahar")),
        )
        assertEquals(listOf("ayse", "can", "ali"), ids(buildCourseInstructors(offerings, instructors)))
    }

    @Test
    fun `then the most reviewed, then name`() {
        val offerings = listOf(
            offering("can", listOf("2025 Güz"), ratingCount = 5),
            offering("ayse", listOf("2025 Güz"), ratingCount = 40),
            offering("ali", listOf("2025 Güz"), ratingCount = 5),
        )
        assertEquals(listOf("ayse", "ali", "can"), ids(buildCourseInstructors(offerings, instructors)))
    }

    @Test
    fun `offering without a known instructor is dropped`() {
        val offerings = listOf(offering("ali", listOf("2025 Güz")), offering("yok", listOf("2025 Güz")))
        assertEquals(listOf("ali"), ids(buildCourseInstructors(offerings, instructors)))
    }

    @Test
    fun `offerings with unparseable terms still sort without crashing`() {
        val offerings = listOf(offering("ali", listOf("bozuk")), offering("ayse", listOf("2025 Güz")))
        assertEquals(listOf("ayse", "ali"), ids(buildCourseInstructors(offerings, instructors)))
    }

    @Test
    fun `latest term picks the newest and ignores garbage`() {
        assertEquals(Term.parse("2026 Güz"), latestTerm(offering("ali", listOf("2025 Güz", "2026 Güz", "x"))))
        assertEquals(Term.parse("2025 Güz"), latestTerm(offering("ali", listOf("2025 Bahar", "2025 Güz"))))
        assertNull(latestTerm(offering("ali", emptyList())))
        assertNull(latestTerm(offering("ali", listOf("bozuk"))))
    }

    @Test
    fun `reviews get the instructor name and keep their order`() {
        val reviews = listOf(review("r1", "ayse"), review("r2", "ali"), review("r3", "yok"))
        val result = buildCourseReviews(reviews, instructors)
        assertEquals(listOf("r1", "r2", "r3"), result.map { it.review.id })
        assertEquals(listOf("Ayşe Yılmaz", "Ali Veli", null), result.map { it.instructorName })
    }

    @Test
    fun `the user's own review goes first and the others keep their order`() {
        val reviews = listOf(review("r1", "ali"), review("r2", "ayse"), review("mine", "can", mine = true), review("r3", "ali"))
        assertEquals(listOf("mine", "r1", "r2", "r3"), buildCourseReviews(reviews, instructors).map { it.review.id })
    }

    @Test
    fun `without an own review the order is unchanged`() {
        val reviews = listOf(review("r1", "ali"), review("r2", "ayse"))
        assertEquals(listOf("r1", "r2"), buildCourseReviews(reviews, instructors).map { it.review.id })
    }

    @Test
    fun `department header label drops the program suffix`() {
        assertEquals("Bilgisayar Mühendisliği", departmentHeaderLabel("Bilgisayar Mühendisliği Lisans Programı"))
        assertEquals("Yazılım Geliştirme", departmentHeaderLabel("Yazılım Geliştirme"))
    }
}
