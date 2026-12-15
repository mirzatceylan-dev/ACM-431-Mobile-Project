package edu.yeditepe.sevenstars.domain.model

/**
 * Yayınlanmış bir değerlendirme. Anonimlik gereği yazarın kimliği bu modelde yoktur;
 * yalnızca [isMine] ile kullanıcının kendi değerlendirmesi olup olmadığı bilinir.
 */
data class Review(
    val id: String,
    val courseId: String,
    val instructorId: String,
    val term: String,
    val scores: Map<CourseCriterion, Int>,
    val tags: Set<CourseStructureTag>,
    val comment: String?,
    val helpfulCount: Int,
    val status: ReviewStatus,
    val createdAtMillis: Long,
    val updatedAtMillis: Long?,
    val isMine: Boolean = false,
    val isHelpfulByMe: Boolean = false,
) {
    /** Kriter puanlarının ortalaması (genel puan). */
    val overall: Double get() = scores.values.average()
}

enum class ReviewStatus {
    PUBLISHED, // Yayında
    REPORTED,  // Raporlandı, inceleme bekliyor (gizli)
    REMOVED,   // Moderasyonla kaldırıldı
}

/** Kullanıcının Değerlendir formunda doldurduğu, henüz gönderilmemiş değerlendirme. */
data class ReviewDraft(
    val courseId: String,
    val instructorId: String,
    val term: String,
    val scores: Map<CourseCriterion, Int>,
    val tags: Set<CourseStructureTag> = emptySet(),
    val comment: String? = null,
)

/** Yorum bildirme nedenleri. */
enum class ReportReason {
    OFFENSIVE,    // Hakaret / küfür
    PERSONAL,     // Kişiyi hedef alıyor
    SPAM,         // Alakasız / spam
    MISLEADING,   // Yanıltıcı
    OTHER,
}
