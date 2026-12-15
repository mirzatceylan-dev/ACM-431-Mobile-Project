package edu.yeditepe.sevenstars.domain

import edu.yeditepe.sevenstars.domain.model.CourseCriterion
import edu.yeditepe.sevenstars.domain.model.EmailRules
import edu.yeditepe.sevenstars.domain.model.ReviewDraft
import edu.yeditepe.sevenstars.domain.model.ReviewRules
import edu.yeditepe.sevenstars.domain.model.Term
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainRulesTest {

    @Test
    fun studentEmail_acceptsOnlyStudentDomain() {
        assertTrue(EmailRules.isStudentEmail("ad.soyad@std.yeditepe.edu.tr"))
        assertTrue(EmailRules.isStudentEmail("  Ad.Soyad@STD.Yeditepe.edu.tr "))
        assertFalse(EmailRules.isStudentEmail("ad.soyad@yeditepe.edu.tr"))
        assertFalse(EmailRules.isStudentEmail("@std.yeditepe.edu.tr"))
        assertFalse(EmailRules.isStudentEmail("x@gmail.com@std.yeditepe.edu.tr"))
        assertFalse(EmailRules.isStudentEmail("ad@std.yeditepe.edu.tr.evil.com"))
    }

    @Test
    fun password_requiresEightCharacters() {
        assertFalse(EmailRules.isValidPassword("1234567"))
        assertTrue(EmailRules.isValidPassword("12345678"))
    }

    @Test
    fun reviewDraft_completeOnlyWithAllFiveScoresInRange() {
        val full = CourseCriterion.entries.associateWith { 5 }
        val draft = ReviewDraft("cse-344", "ayse-yilmaz", "2025 Güz", full)
        assertTrue(ReviewRules.isComplete(draft))
        assertFalse(ReviewRules.isComplete(draft.copy(scores = full - CourseCriterion.GRADING)))
        assertFalse(ReviewRules.isComplete(draft.copy(scores = full + (CourseCriterion.GRADING to 8))))
        assertFalse(ReviewRules.isComplete(draft.copy(comment = "a".repeat(1001))))
    }

    @Test
    fun term_parsesAndSorts() {
        assertEquals(Term(2025, Term.Season.FALL), Term.parse("2025 Güz"))
        assertNull(Term.parse("Güz 2025"))
        val sorted = listOf("2025 Güz", "2024 Güz", "2025 Bahar").mapNotNull(Term::parse).sorted()
        assertEquals(listOf("2024 Güz", "2025 Bahar", "2025 Güz"), sorted.map { it.label })
    }
}
