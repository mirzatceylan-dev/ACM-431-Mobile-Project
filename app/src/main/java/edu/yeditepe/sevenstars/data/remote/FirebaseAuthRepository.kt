package edu.yeditepe.sevenstars.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import edu.yeditepe.sevenstars.domain.model.AppError
import edu.yeditepe.sevenstars.domain.model.AppResult
import edu.yeditepe.sevenstars.domain.model.AuthUser
import edu.yeditepe.sevenstars.domain.model.EmailRules
import edu.yeditepe.sevenstars.domain.repository.AuthRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Firebase Authentication ile kayıt, giriş, e-posta doğrulama ve şifre sıfırlama (görev 12, 13).
 *
 * Güvenlik notları:
 * - Öğrenci maili kontrolü burada yapılır ama tek savunma bu değildir; Firestore kuralları da
 *   `email_verified` ve `@std.yeditepe.edu.tr` şartını sunucuda tekrar kontrol eder.
 * - Profil belgesi (users/{uid}) yalnızca mail doğrulandıktan sonra oluşturulur.
 * - Şifre sıfırlamada mailin kayıtlı olup olmadığı kullanıcıya söylenmez (hesap tahmini engellenir).
 */
@Singleton
class FirebaseAuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) : AuthRepository {

    override val currentUser: Flow<AuthUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.toAuthUser()) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }.distinctUntilChanged()

    override suspend fun signUp(
        displayName: String,
        email: String,
        password: String,
    ): AppResult<AuthUser> {
        val normalizedEmail = EmailRules.normalize(email)
        if (!EmailRules.isStudentEmail(normalizedEmail)) return AppResult.Failure(AppError.NOT_STUDENT_EMAIL)
        if (!EmailRules.isValidPassword(password)) return AppResult.Failure(AppError.WEAK_PASSWORD)

        return firebaseCall {
            val user = auth.createUserWithEmailAndPassword(normalizedEmail, password).await().user
                ?: error("Kayıt sonrası kullanıcı boş döndü")
            val profileUpdate = UserProfileChangeRequest.Builder()
                .setDisplayName(displayName.trim())
                .build()
            user.updateProfile(profileUpdate).await()
            user.sendEmailVerification().await()
            user.toAuthUser()
        }
    }

    override suspend fun signIn(email: String, password: String): AppResult<AuthUser> {
        val normalizedEmail = EmailRules.normalize(email)
        if (!EmailRules.isStudentEmail(normalizedEmail)) return AppResult.Failure(AppError.NOT_STUDENT_EMAIL)

        val result = firebaseCall {
            val user = auth.signInWithEmailAndPassword(normalizedEmail, password).await().user
                ?: error("Giriş sonrası kullanıcı boş döndü")
            user.reload().await()
            user
        }
        val user = when (result) {
            is AppResult.Failure -> return result
            is AppResult.Success -> result.data
        }
        // Oturum açık kalır; arayüz "Tekrar gönder" ve "Doğruladım" butonlarını kullanabilir.
        if (!user.isEmailVerified) return AppResult.Failure(AppError.EMAIL_NOT_VERIFIED)

        return firebaseCall {
            ensureProfile(user)
            user.toAuthUser()
        }
    }

    override suspend fun resendVerificationEmail(): AppResult<Unit> {
        val user = auth.currentUser ?: return AppResult.Failure(AppError.INVALID_CREDENTIALS)
        return firebaseCall { user.sendEmailVerification().await() }
    }

    override suspend fun refreshVerificationStatus(): AppResult<Boolean> {
        val user = auth.currentUser ?: return AppResult.Failure(AppError.INVALID_CREDENTIALS)
        return firebaseCall {
            user.reload().await()
            val verified = auth.currentUser?.isEmailVerified == true
            if (verified) {
                // Kimlik jetonu yenilenmezse Firestore kuralları email_verified'ı hâlâ false görür.
                user.getIdToken(true).await()
                ensureProfile(user)
            }
            verified
        }
    }

    override suspend fun sendPasswordReset(email: String): AppResult<Unit> {
        val normalizedEmail = EmailRules.normalize(email)
        if (!EmailRules.isStudentEmail(normalizedEmail)) return AppResult.Failure(AppError.NOT_STUDENT_EMAIL)
        return when (val result = firebaseCall { auth.sendPasswordResetEmail(normalizedEmail).await() }) {
            is AppResult.Success -> result
            // Kayıtlı olmayan mail için de başarılı dönülür: kimin üye olduğu dışarıdan öğrenilemez.
            is AppResult.Failure ->
                if (result.error == AppError.INVALID_CREDENTIALS) AppResult.Success(Unit) else result
        }
    }

    override suspend fun signOut() {
        auth.signOut()
    }

    /** users/{uid} profil belgesi yoksa oluşturur. Ad ve mail yalnızca sahibine görünür (kurallar). */
    private suspend fun ensureProfile(user: FirebaseUser) {
        val doc = firestore.collection(USERS).document(user.uid)
        if (doc.get().await().exists()) return
        doc.set(
            mapOf(
                "displayName" to (user.displayName ?: ""),
                "email" to (user.email ?: ""),
                "reviewCount" to 0,
                "helpfulReceived" to 0,
                "favoriteCount" to 0,
                "createdAt" to FieldValue.serverTimestamp(),
            ),
        ).await()
    }

    private fun FirebaseUser.toAuthUser() = AuthUser(
        uid = uid,
        email = email.orEmpty(),
        isEmailVerified = isEmailVerified,
    )

    private companion object {
        const val USERS = "users"
    }
}
