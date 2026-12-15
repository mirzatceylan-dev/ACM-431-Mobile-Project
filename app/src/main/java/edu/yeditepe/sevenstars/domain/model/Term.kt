package edu.yeditepe.sevenstars.domain.model

/** Akademik dönem, ör. "2025 Güz". Veride metin olarak tutulur, sıralama için bu sınıf kullanılır. */
data class Term(val year: Int, val season: Season) : Comparable<Term> {

    enum class Season(val label: String) { SPRING("Bahar"), SUMMER("Yaz"), FALL("Güz") }

    /** Firestore ve yeditepeders.com verisindeki biçim: "2025 Güz". */
    val label: String get() = "$year ${season.label}"

    override fun compareTo(other: Term): Int =
        compareValuesBy(this, other, Term::year, Term::season)

    companion object {
        /** "2025 Güz" biçimindeki metni çözer; tanınmayan biçimde null döner. */
        fun parse(text: String): Term? {
            val parts = text.trim().split(Regex("\\s+"))
            if (parts.size != 2) return null
            val year = parts[0].toIntOrNull() ?: return null
            val season = Season.entries.firstOrNull { it.label.equals(parts[1], ignoreCase = true) }
                ?: return null
            return Term(year, season)
        }
    }
}
