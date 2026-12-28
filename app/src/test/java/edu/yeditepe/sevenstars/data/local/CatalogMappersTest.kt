package edu.yeditepe.sevenstars.data.local

import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.CourseCriterion
import edu.yeditepe.sevenstars.domain.model.CourseStructureTag
import edu.yeditepe.sevenstars.domain.model.Department
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.InstructorCriterion
import edu.yeditepe.sevenstars.domain.model.Offering
import edu.yeditepe.sevenstars.domain.model.RatingSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogMappersTest {

    private val ratedCourse = Course(
        id = "cse-344",
        code = "CSE 344",
        nameTr = "Mobil Cihaz Uygulama Geliştirme",
        nameEn = "Mobile Application Development",
        credits = 3,
        ects = 6,
        departmentId = "bilgisayar-muhendisligi",
        faculty = "Mühendislik ve Doğa Bilimleri Fakültesi",
        openThisTerm = true,
        isElective = true,
        rating = RatingSummary(
            overall = 5.6,
            count = 86,
            criteria = mapOf(CourseCriterion.SATISFACTION to 5.6, CourseCriterion.DIFFICULTY to 4.2),
        ),
        structureTags = setOf(CourseStructureTag.PROJECT, CourseStructureTag.QUIZ),
    )

    @Test
    fun `course survives a round trip through the entity`() {
        assertEquals(ratedCourse, ratedCourse.toEntity().toDomain())
    }

    @Test
    fun `course without ratings or optional fields survives a round trip`() {
        val bare = Course(
            id = "vcd-111", code = "VCD 111", nameTr = "Tasarım", nameEn = null, credits = null, ects = null,
            departmentId = "vcd", faculty = "İletişim Fakültesi", openThisTerm = false,
        )
        assertEquals(bare, bare.toEntity().toDomain())
    }

    @Test
    fun `course search key contains code with and without space and both names`() {
        val key = ratedCourse.toEntity().searchKey
        assertTrue(key.contains("cse 344"))
        assertTrue(key.contains("cse344"))
        assertTrue(key.contains("gelistirme"))
        assertTrue(key.contains("mobile application"))
    }

    @Test
    fun `instructor survives a round trip and search key is folded`() {
        val instructor = Instructor(
            id = "berc-deruni",
            name = "Berç DERUNİ",
            departmentIds = listOf("bilisim", "yazilim"),
            rating = RatingSummary(5.9, 12, mapOf(InstructorCriterion.TEACHING to 6.2)),
        )
        val entity = instructor.toEntity()
        assertEquals("berc deruni", entity.searchKey)
        assertEquals(instructor, entity.toDomain())
    }

    @Test
    fun `offering keeps its terms in order`() {
        val offering = Offering("cse-114", "ali-veli", listOf("2025 Bahar", "2025 Güz", "2026 Güz"), true)
        assertEquals(offering, offering.toEntity().toDomain())
    }

    @Test
    fun `department survives a round trip`() {
        val department = Department("bm", "Bilgisayar Mühendisliği", "Mühendislik")
        assertEquals(department, department.toEntity().toDomain())
    }

    @Test
    fun `broken criteria text is skipped instead of crashing`() {
        val decoded = "SATISFACTION=5.5;UNKNOWN=3.0;DIFFICULTY=abc;bozuk;GRADING=4.0"
            .decodeCriteria<CourseCriterion>()
        assertEquals(mapOf(CourseCriterion.SATISFACTION to 5.5, CourseCriterion.GRADING to 4.0), decoded)
    }

    @Test
    fun `empty criteria text gives an empty map`() {
        assertTrue("".decodeCriteria<CourseCriterion>().isEmpty())
    }
}
