package edu.yeditepe.sevenstars.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

class SearchTextTest {

    @Test
    fun `Turkish letters are folded to ASCII and lowercased`() {
        assertEquals("isletme", normalizeForSearch("İşletme"))
        assertEquals("bilgisayar muhendisligi", normalizeForSearch("BİLGİSAYAR MÜHENDİSLİĞİ"))
        assertEquals("cagri seker", normalizeForSearch("Çağrı Şeker"))
    }

    @Test
    fun `dotless i and capital I both become i`() {
        assertEquals("dionysis", normalizeForSearch("Dıonysıs"))
        assertEquals("ilhan", normalizeForSearch("Ilhan"))
        assertEquals("ilhan", normalizeForSearch("İlhan"))
    }

    @Test
    fun `extra whitespace is collapsed and trimmed`() {
        assertEquals("cse 344", normalizeForSearch("  CSE   344 "))
    }

    @Test
    fun `text that is already plain stays the same`() {
        assertEquals("mobile app", normalizeForSearch("mobile app"))
    }

    @Test
    fun `empty text stays empty`() {
        assertEquals("", normalizeForSearch("   "))
    }
}
