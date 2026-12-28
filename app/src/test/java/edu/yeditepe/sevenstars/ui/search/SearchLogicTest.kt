package edu.yeditepe.sevenstars.ui.search

import edu.yeditepe.sevenstars.domain.repository.CourseFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchLogicTest {

    @Test
    fun `default filters change nothing and are not active`() {
        val filters = SearchFilters()
        assertFalse(filters.hasActiveFilters)
        assertEquals(CourseFilter(), filters.toCourseFilter())
    }

    @Test
    fun `min rating chip becomes five and above`() {
        assertEquals(5.0, SearchFilters(minRatingOn = true).toCourseFilter().minRating!!, 0.0)
        assertNull(SearchFilters(minRatingOn = false).toCourseFilter().minRating)
    }

    @Test
    fun `every filter is carried to the repository filter`() {
        val filter = SearchFilters(
            query = "mobil",
            openThisTermOnly = true,
            departmentId = "bm",
            faculty = "Mühendislik ve Doğa Bilimleri Fakültesi",
            instructorId = "can-aksoy",
            minRatingOn = true,
        ).toCourseFilter()

        assertEquals(
            CourseFilter(
                query = "mobil",
                openThisTermOnly = true,
                departmentId = "bm",
                faculty = "Mühendislik ve Doğa Bilimleri Fakültesi",
                instructorId = "can-aksoy",
                minRating = 5.0,
            ),
            filter,
        )
    }

    @Test
    fun `query is trimmed`() {
        assertEquals("mobil", SearchFilters(query = "  mobil ").toCourseFilter().query)
    }

    @Test
    fun `any single filter makes the filters active`() {
        assertTrue(SearchFilters(query = "a").hasActiveFilters)
        assertTrue(SearchFilters(openThisTermOnly = true).hasActiveFilters)
        assertTrue(SearchFilters(departmentId = "bm").hasActiveFilters)
        assertTrue(SearchFilters(faculty = "F").hasActiveFilters)
        assertTrue(SearchFilters(instructorId = "x").hasActiveFilters)
        assertTrue(SearchFilters(minRatingOn = true).hasActiveFilters)
    }

    @Test
    fun `blank query alone is not an active filter`() {
        assertFalse(SearchFilters(query = "   ").hasActiveFilters)
    }

    @Test
    fun `faculty chip label drops the Fakultesi suffix`() {
        assertEquals("Mühendislik ve Doğa Bilimleri", facultyChipLabel("Mühendislik ve Doğa Bilimleri Fakültesi"))
        assertEquals("İletişim", facultyChipLabel("İletişim Fakültesi"))
        assertEquals("Meslek Yüksekokulu", facultyChipLabel("Meslek Yüksekokulu"))
    }
}
