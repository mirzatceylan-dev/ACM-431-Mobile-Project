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
 * Hoca avatarındaki baş harfler: unvan olmayan kelimelerin baş harfi, en çok 3
 * ("Berç DERUNİ" -> "BD", "Recep Mahmut Oktay" -> "RMO"). "Dr." gibi nokta ile biten unvanlar sayılmaz.
 */
internal fun initialsOf(name: String): String {
    val words = name.trim().split(WHITESPACE).filter { it.isNotEmpty() && !it.endsWith(".") }
    return words.take(MAX_INITIALS).joinToString("") { it.take(1) }.uppercase(TURKISH)
}

private const val MAX_INITIALS = 3
