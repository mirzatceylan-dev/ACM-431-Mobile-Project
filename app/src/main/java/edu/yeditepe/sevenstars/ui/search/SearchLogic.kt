package edu.yeditepe.sevenstars.ui.search

import edu.yeditepe.sevenstars.domain.repository.CourseFilter

/** "Puan 5+" çipi açıkken genel puanı bu değerin altında olan dersler listelenmez. */
internal const val MIN_RATING_FILTER = 5.0

/**
 * Ara ekranındaki arama metni ve filtreler. Boş (`""`, `false`, `null`) olan filtre uygulanmaz.
 *
 * @param minRatingOn "Puan 5+" çipi açık mı.
 */
data class SearchFilters(
    val query: String = "",
    val openThisTermOnly: Boolean = false,
    val departmentId: String? = null,
    val faculty: String? = null,
    val instructorId: String? = null,
    val minRatingOn: Boolean = false,
) {
    /** Arama metni ya da herhangi bir filtre var mı (sonuç yokken doğru mesajı seçmek için). */
    val hasActiveFilters: Boolean
        get() = query.isNotBlank() || openThisTermOnly || departmentId != null ||
            faculty != null || instructorId != null || minRatingOn

    /** Repository'nin anladığı filtreye çevirir. Arama metnini repository sadeleştirir. */
    fun toCourseFilter() = CourseFilter(
        query = query.trim(),
        openThisTermOnly = openThisTermOnly,
        departmentId = departmentId,
        faculty = faculty,
        instructorId = instructorId,
        minRating = if (minRatingOn) MIN_RATING_FILTER else null,
    )
}

/** Fakülte çipinin yazısı: "Mühendislik ve Doğa Bilimleri Fakültesi" -> "Mühendislik ve Doğa Bilimleri". */
internal fun facultyChipLabel(faculty: String): String = faculty.removeSuffix(" Fakültesi").trim()
