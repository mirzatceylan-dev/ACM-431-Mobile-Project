package edu.yeditepe.sevenstars.domain.model

/**
 * Bir ders, hoca ya da ders–hoca ikilisi için hesaplanmış puan özeti.
 *
 * @param overall Genel puan (1.0–7.0); hiç değerlendirme yoksa null.
 * @param count Değerlendirme sayısı.
 * @param criteria Kriter bazında ortalamalar; hesaplanamayan kriter haritada yer almaz.
 */
data class RatingSummary<C : Enum<C>>(
    val overall: Double?,
    val count: Int,
    val criteria: Map<C, Double> = emptyMap(),
) {
    val hasRatings: Boolean get() = count > 0

    companion object {
        fun <C : Enum<C>> empty(): RatingSummary<C> = RatingSummary(overall = null, count = 0)
    }
}
