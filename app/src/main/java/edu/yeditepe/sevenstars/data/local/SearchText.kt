package edu.yeditepe.sevenstars.data.local

import java.text.Normalizer
import java.util.Locale

private val TURKISH_FOLD = mapOf(
    'ı' to 'i', 'İ' to 'i', 'I' to 'i',
    'ş' to 's', 'Ş' to 's',
    'ğ' to 'g', 'Ğ' to 'g',
    'ü' to 'u', 'Ü' to 'u',
    'ö' to 'o', 'Ö' to 'o',
    'ç' to 'c', 'Ç' to 'c',
)
private val COMBINING_MARKS = Regex("\\p{M}+")
private val WHITESPACE = Regex("\\s+")

/**
 * Arama için metni sadeleştirir: küçük harf, Türkçe harfler ASCII karşılığıyla ("İşletme" -> "isletme"),
 * fazla boşluklar tek boşluk. SQLite'ın LIKE'ı yalnızca ASCII harflerde büyük/küçük harf duyarsız olduğu için
 * hem saklanan arama anahtarı hem kullanıcının yazdığı metin bu fonksiyondan geçirilir.
 */
internal fun normalizeForSearch(text: String): String {
    val folded = text.map { TURKISH_FOLD[it] ?: it }.joinToString("")
    val withoutMarks = COMBINING_MARKS.replace(Normalizer.normalize(folded, Normalizer.Form.NFD), "")
    return WHITESPACE.replace(withoutMarks.lowercase(Locale.ROOT), " ").trim()
}
