package edu.yeditepe.sevenstars.ui.discover

import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.Instructor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DiscoverLogicTest {

    private fun course(id: String, departmentId: String) = Course(
        id = id, code = id.uppercase(), nameTr = id, nameEn = null, credits = null, ects = null,
        departmentId = departmentId, faculty = "F", openThisTerm = true,
    )

    private fun instructor(id: String, vararg departmentIds: String) =
        Instructor(id = id, name = id, departmentIds = departmentIds.toList())

    @Test
    fun `no department selected keeps all courses in order`() {
        val courses = listOf(course("a", "bm"), course("b", "vcd"), course("c", "bm"))
        assertEquals(listOf("a", "b", "c"), selectPopularCourses(courses, departmentId = null).map { it.id })
    }

    @Test
    fun `selected department keeps only its courses in order`() {
        val courses = listOf(course("a", "bm"), course("b", "vcd"), course("c", "bm"))
        assertEquals(listOf("a", "c"), selectPopularCourses(courses, departmentId = "bm").map { it.id })
    }

    @Test
    fun `course list is cut at the limit`() {
        val courses = (1..15).map { course("c$it", "bm") }
        assertEquals(10, selectPopularCourses(courses, departmentId = null).size)
        assertEquals(3, selectPopularCourses(courses, departmentId = null, limit = 3).size)
    }

    @Test
    fun `instructor in several departments appears under each of them`() {
        val instructors = listOf(instructor("x", "bm", "vcd"), instructor("y", "vcd"), instructor("z", "bm"))
        assertEquals(listOf("x", "z"), selectTopInstructors(instructors, "bm").map { it.id })
        assertEquals(listOf("x", "y"), selectTopInstructors(instructors, "vcd").map { it.id })
        assertEquals(listOf("x", "y", "z"), selectTopInstructors(instructors, null).map { it.id })
    }

    @Test
    fun `first name is the first word of the display name`() {
        assertEquals("Deniz", firstName("Deniz Yılmaz"))
        assertEquals("Deniz", firstName("  Deniz   Yılmaz "))
        assertEquals("Deniz", firstName("Deniz"))
    }

    @Test
    fun `first name is null when there is no usable name`() {
        assertNull(firstName(null))
        assertNull(firstName("   "))
    }

    @Test
    fun `department chip label drops the program suffix and shortens engineering`() {
        assertEquals("Bilgisayar Müh.", departmentChipLabel("Bilgisayar Mühendisliği Lisans Programı"))
        assertEquals("Görsel İletişim Tasarımı", departmentChipLabel("Görsel İletişim Tasarımı Lisans Programı"))
        assertEquals("Yazılım Geliştirme", departmentChipLabel("Yazılım Geliştirme"))
    }

    @Test
    fun `initials are the first letters of the words with Turkish capitals`() {
        assertEquals("BD", initialsOf("Berç DERUNİ"))
        assertEquals("ŞB", initialsOf("şebnem baydere"))
        assertEquals("İK", initialsOf("ismail kaya"))
    }

    @Test
    fun `initials use at most three words`() {
        assertEquals("RMO", initialsOf("Recep Mahmut Oktay"))
        assertEquals("MUA", initialsOf("Melis ULUSOY AYAN"))
        assertEquals("ABC", initialsOf("Ali Bekir Cemal Dursun"))
    }

    @Test
    fun `initials skip titles that end with a dot`() {
        assertEquals("CA", initialsOf("Doç. Dr. Can Aksoy"))
    }

    @Test
    fun `initials of a single word or empty name`() {
        assertEquals("Ü", initialsOf("Ümit"))
        assertEquals("", initialsOf("  "))
    }
}
