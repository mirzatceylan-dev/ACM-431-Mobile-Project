package edu.yeditepe.sevenstars.domain.model

/** Bölüm. Kimlik yeditepeders.com'daki slug'dır, ör. "bilgisayar-muhendisligi-lisans-programi". */
data class Department(
    val id: String,
    val name: String,
    val faculty: String,
)

/**
 * Ders. Kimlik yeditepeders.com'daki küçük harfli slug'dır, ör. "cse-344" (kod: "CSE 344").
 *
 * @param isElective Seçmeli/zorunlu bilgisi siteden gelmiyor; bilinmiyorsa null.
 * @param structureTags Değerlendirmelerde çoğunluğun işaretlediği ders yapısı etiketleri.
 */
data class Course(
    val id: String,
    val code: String,
    val nameTr: String,
    val nameEn: String?,
    val credits: Int?,
    val ects: Int?,
    val departmentId: String,
    val faculty: String,
    val openThisTerm: Boolean,
    val isElective: Boolean? = null,
    val rating: RatingSummary<CourseCriterion> = RatingSummary.empty(),
    val structureTags: Set<CourseStructureTag> = emptySet(),
)

/**
 * Hoca. Kimlik adın normalleştirilmiş halidir, ör. "ahmet-cagri-yilmaz".
 *
 * @param title Unvan (Dr., Doç. Dr.) siteden gelmiyor; bilinmiyorsa null.
 * @param departmentIds Hocanın ders verdiği bölümlerden türetilir.
 */
data class Instructor(
    val id: String,
    val name: String,
    val title: String? = null,
    val departmentIds: List<String> = emptyList(),
    val rating: RatingSummary<InstructorCriterion> = RatingSummary.empty(),
)

/**
 * Bir hocanın bir dersi verdiği dönemler ve bu ikilinin (ders + hoca) puanı.
 * Firestore'da her ders–hoca ikilisi için tek belge vardır; dönemler [terms] dizisindedir.
 */
data class Offering(
    val courseId: String,
    val instructorId: String,
    val terms: List<String>,
    val isCurrentTerm: Boolean,
    val rating: RatingSummary<CourseCriterion> = RatingSummary.empty(),
) {
    /** "Son: 2025 Güz" gösterimi için en yeni dönem. */
    val latestTerm: String? get() = terms.maxByOrNull { Term.parse(it) ?: Term(0, Term.Season.SPRING) }
}
