package edu.yeditepe.sevenstars.domain.model

/** Ders değerlendirmesindeki 5 kriter (Değerlendir formu). Her biri 1–7 arası puanlanır. */
enum class CourseCriterion {
    SATISFACTION, // Memnuniyet
    DIFFICULTY,   // Zorluk: 1 = çok kolay, 7 = çok zor
    WORKLOAD,     // İş yükü: 1 = çok az, 7 = çok fazla
    TEACHING,     // Anlatım
    GRADING,      // Notlandırma
}

/**
 * Hoca sayfasındaki 5 kriter.
 * ACCESSIBILITY (Ulaşılabilirlik) Değerlendir formunda yok; kaynağı açık soru, şimdilik boş kalabilir.
 */
enum class InstructorCriterion {
    TEACHING,
    GRADING,
    ACCESSIBILITY,
    DIFFICULTY,
    WORKLOAD,
}

/** Değerlendirmede işaretlenen ders yapısı etiketleri. */
enum class CourseStructureTag {
    PROJECT,             // Proje
    MIDTERM,             // Vize
    FINAL,               // Final
    ATTENDANCE_REQUIRED, // Devam zorunlu
    QUIZ,                // Quiz
}
