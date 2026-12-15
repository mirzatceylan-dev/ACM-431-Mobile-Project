package edu.yeditepe.sevenstars.domain.model

/** Kayıt kuralları. Aynı kurallar Firestore güvenlik kurallarında da uygulanır. */
object EmailRules {
    const val STUDENT_DOMAIN = "@std.yeditepe.edu.tr"
    const val MIN_PASSWORD_LENGTH = 8

    /** Mail adresini karşılaştırma için normalleştirir (boşluk, büyük harf). */
    fun normalize(email: String): String = email.trim().lowercase()

    fun isStudentEmail(email: String): Boolean {
        val normalized = normalize(email)
        if (!normalized.endsWith(STUDENT_DOMAIN)) return false
        val localPart = normalized.removeSuffix(STUDENT_DOMAIN)
        return localPart.isNotEmpty() && !localPart.contains('@') && !localPart.contains(' ')
    }

    fun isValidPassword(password: String): Boolean = password.length >= MIN_PASSWORD_LENGTH
}

/** Değerlendirme kuralları (Değerlendir formu ve güvenlik kuralları ile aynı). */
object ReviewRules {
    const val MIN_SCORE = 1
    const val MAX_SCORE = 7
    const val MAX_COMMENT_LENGTH = 1000

    /** 5 kriterin hepsi 1–7 arasında puanlanmış ve yorum sınırı aşılmamış mı. */
    fun isComplete(draft: ReviewDraft): Boolean =
        CourseCriterion.entries.all { draft.scores[it] in MIN_SCORE..MAX_SCORE } &&
            draft.scores.keys.size == CourseCriterion.entries.size &&
            (draft.comment?.length ?: 0) <= MAX_COMMENT_LENGTH &&
            draft.term.isNotBlank() &&
            draft.instructorId.isNotBlank()
}
