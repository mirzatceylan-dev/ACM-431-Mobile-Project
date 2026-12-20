package edu.yeditepe.sevenstars.domain.repository

import edu.yeditepe.sevenstars.domain.model.AppResult
import edu.yeditepe.sevenstars.domain.model.AuthUser
import kotlinx.coroutines.flow.Flow

/** Kayıt, giriş, e-posta doğrulama ve şifre sıfırlama. Uygulaması: data/remote (Kişi 1). */
interface AuthRepository {

    /** Oturumdaki kullanıcı; çıkış yapılınca null yayar. */
    val currentUser: Flow<AuthUser?>

    /** Yalnızca @std.yeditepe.edu.tr maili kabul edilir; kayıttan sonra doğrulama maili gönderilir. */
    suspend fun signUp(displayName: String, email: String, password: String): AppResult<AuthUser>

    /** Doğrulanmamış mail ile giriş [edu.yeditepe.sevenstars.domain.model.AppError.EMAIL_NOT_VERIFIED] döner. */
    suspend fun signIn(email: String, password: String): AppResult<AuthUser>

    suspend fun resendVerificationEmail(): AppResult<Unit>

    /** "Doğruladım, devam et" butonu: kullanıcıyı sunucudan yeniler, doğrulandıysa true döner. */
    suspend fun refreshVerificationStatus(): AppResult<Boolean>

    suspend fun sendPasswordReset(email: String): AppResult<Unit>

    suspend fun signOut()
}
