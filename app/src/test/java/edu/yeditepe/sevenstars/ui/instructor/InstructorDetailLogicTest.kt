package edu.yeditepe.sevenstars.ui.instructor

import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.CourseCriterion
import edu.yeditepe.sevenstars.domain.model.Department
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.Offering
import edu.yeditepe.sevenstars.domain.model.RatingSummary
import edu.yeditepe.sevenstars.domain.model.Review
import edu.yeditepe.sevenstars.domain.model.ReviewStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InstructorDetailLogicTest {

    private fun course(id: String, code: String) = Course(
        id = id, code = code, nameTr = id, nameEn = null, credits = null, ects = null,
        departmentId = "bm", faculty = "F", openThisTerm = true,
    )

    private val courses = listOf(course("cse-344", "CSE 344"), course("cse-211", "CSE 211"), course("vcd-111", "VCD 111"))

    private fun offering(courseId: String, terms: List<String>, current: Boolean = false) =
        Offering(courseId, "ayse", terms, current, RatingSummary(null, 0))

    private fun ids(list: List<InstructorCourse>) = list.map { it.course.id }

    private fun review(id: String, courseId: String) = Review(
        id = id, courseId = courseId, instructorId = "ayse", term = "2025 Güz",
        scores = CourseCriterion.entries.associateWith { 5 }, tags = emptySet(), comment = null,
        helpfulCount = 0, status = ReviewStatus.PUBLISHED, createdAtMillis = 0L, updatedAtMillis = null,
    )

    @Test
    fun `courses taught this term come first`() {
        val offerings = listOf(
            offering("cse-211", listOf("2026 Güz"), current = false),
            offering("cse-344", listOf("2024 Güz"), current = true),
        )
        assertEquals(listOf("cse-344", "cse-211"), ids(buildInstructorCourses(offerings, courses)))
    }

    @Test
    fun `then the most recent term, then the course code`() {
        val offerings = listOf(
            offering("vcd-111", listOf("2024 Güz")),
            offering("cse-344", listOf("2025 Bahar", "2025 Güz")),
            offering("cse-211", listOf("2025 Güz")),
        )
        assertEquals(listOf("cse-211", "cse-344", "vcd-111"), ids(buildInstructorCourses(offerings, courses)))
    }

    @Test
    fun `offering whose course is not in the catalog is dropped`() {
        val offerings = listOf(offering("cse-344", listOf("2025 Güz")), offering("yok-000", listOf("2025 Güz")))
        assertEquals(listOf("cse-344"), ids(buildInstructorCourses(offerings, courses)))
    }

    @Test
    fun `unparseable terms do not crash the sorting`() {
        val offerings = listOf(offering("cse-211", listOf("bozuk")), offering("cse-344", listOf("2025 Güz")))
        assertEquals(listOf("cse-344", "cse-211"), ids(buildInstructorCourses(offerings, courses)))
    }

    @Test
    fun `recent reviews are cut at the limit and keep their order`() {
        val reviews = (1..5).map { review("r$it", "cse-344") }
        assertEquals(listOf("r1", "r2", "r3"), buildInstructorReviews(reviews, courses).map { it.review.id })
        assertEquals(listOf("r1"), buildInstructorReviews(reviews, courses, limit = 1).map { it.review.id })
    }

    @Test
    fun `reviews carry the course code and null for an unknown course`() {
        val result = buildInstructorReviews(listOf(review("r1", "cse-344"), review("r2", "yok-000")), courses)
        assertEquals(listOf("CSE 344", null), result.map { it.courseCode })
    }

    @Test
    fun `display name adds the title only when known`() {
        assertEquals("Dr. Ayşe Yılmaz", instructorDisplayName(Instructor("a", "Ayşe Yılmaz", title = "Dr.")))
        assertEquals("Doç. Dr. Can Aksoy", instructorDisplayName(Instructor("c", "Can Aksoy", title = "Doç. Dr.")))
        assertEquals("Berç DERUNİ", instructorDisplayName(Instructor("b", "Berç DERUNİ")))
    }

    @Test
    fun `departments label joins known departments in the instructor's order`() {
        val departments = listOf(
            Department("bm", "Bilgisayar Mühendisliği Lisans Programı", "F"),
            Department("vcd", "Görsel İletişim Tasarımı Lisans Programı", "F"),
        )
        assertEquals(
            "Görsel İletişim Tasarımı, Bilgisayar Mühendisliği",
            instructorDepartmentsLabel(listOf("vcd", "bm"), departments),
        )
    }

    @Test
    fun `departments label skips unknown ids and is null when nothing is known`() {
        val departments = listOf(Department("bm", "Bilgisayar Mühendisliği Lisans Programı", "F"))
        assertEquals("Bilgisayar Mühendisliği", instructorDepartmentsLabel(listOf("yok", "bm", "bm"), departments))
        assertNull(instructorDepartmentsLabel(listOf("yok"), departments))
        assertNull(instructorDepartmentsLabel(emptyList(), departments))
    }
}
