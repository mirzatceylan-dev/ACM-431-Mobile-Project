package edu.yeditepe.sevenstars.ui.discover

import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.Instructor
import java.util.Locale

// Keşfet ekranının ekrandan bağımsız küçük kuralları. Saf fonksiyonlardır, birim testle denenir.

/** Popüler dersler ve en yüksek puanlı hocalar listelerinde en çok bu kadar öğe gösterilir. */
internal const val DISCOVER_SECTION_SIZE = 10

private val TURKISH = Locale.forLanguageTag("tr-TR")
private val WHITESPACE = Regex("\\s+")

/** Seçili bölümün derslerini (bölüm seçili değilse hepsini) sırayı bozmadan [limit] kadar alır. */
internal fun selectPopularCourses(
    courses: List<Course>,
    departmentId: String?,
    limit: Int = DISCOVER_SECTION_SIZE,
): List<Course> = courses
    .filter { departmentId == null || it.departmentId == departmentId }
    .take(limit)

/** Seçili bölümde ders veren hocaları (bölüm seçili değilse hepsini) sırayı bozmadan [limit] kadar alır. */
internal fun selectTopInstructors(
    instructors: List<Instructor>,
    departmentId: String?,
    limit: Int = DISCOVER_SECTION_SIZE,
): List<Instructor> = instructors
    .filter { departmentId == null || departmentId in it.departmentIds }
    .take(limit)

/** "Deniz Yılmaz" -> "Deniz". Ad yoksa ya da boşsa null. */
internal fun firstName(displayName: String?): String? =
    displayName?.trim()?.split(WHITESPACE)?.firstOrNull()?.takeIf { it.isNotEmpty() }

/**
 * Bölüm çipinin yazısı: "Bilgisayar Mühendisliği Lisans Programı" -> "Bilgisayar Müh."
 * (Figma çiplerindeki kısaltma). Ad yalnızca ekranda kısalır, veride değişmez.
 */
internal fun departmentChipLabel(name: String): String =
    name.removeSuffix(" Lisans Programı").replace("Mühendisliği", "Müh.").trim()

/**
 * Hoca avatarındaki baş harfler: ilk ve son kelimenin baş harfi ("Berç DERUNİ" -> "BD").
 * "Dr." gibi nokta ile biten unvanlar sayılmaz.
 */
internal fun initialsOf(name: String): String {
    val words = name.trim().split(WHITESPACE).filter { it.isNotEmpty() && !it.endsWith(".") }
    val letters = when (words.size) {
        0 -> ""
        1 -> words.first().take(1)
        else -> words.first().take(1) + words.last().take(1)
    }
    return letters.uppercase(TURKISH)
}
