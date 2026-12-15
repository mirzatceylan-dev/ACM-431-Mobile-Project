package edu.yeditepe.sevenstars.domain.model

/** Repository işlemlerinin sonucu. Ekranlar hata türüne göre kullanıcıya mesaj gösterir. */
sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
}

/** Kullanıcıya gösterilecek hata türleri. Mesaj metinleri arayüz tarafında strings_*.xml'den gelir. */
enum class AppError {
    NETWORK,              // İnternet yok / zaman aşımı
    NOT_STUDENT_EMAIL,    // @std.yeditepe.edu.tr değil
    WEAK_PASSWORD,        // Şifre kurala uymuyor
    EMAIL_IN_USE,         // Bu mail ile kayıt var
    INVALID_CREDENTIALS,  // Mail veya şifre hatalı
    EMAIL_NOT_VERIFIED,   // Doğrulanmamış mail ile giriş
    PERMISSION_DENIED,    // Güvenlik kuralı reddetti
    ALREADY_REVIEWED,     // Bu ders–hoca için zaten değerlendirme var
    INVALID_REVIEW,       // Eksik / kurala uymayan değerlendirme
    RATE_LIMITED,         // Günlük sınır aşıldı
    NOT_FOUND,
    UNKNOWN,
}

inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Success -> AppResult.Success(transform(data))
    is AppResult.Failure -> this
}
