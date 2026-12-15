package edu.yeditepe.sevenstars.data.remote

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException
import edu.yeditepe.sevenstars.domain.model.AppError
import edu.yeditepe.sevenstars.domain.model.AppResult
import kotlin.coroutines.cancellation.CancellationException

/** Firebase istisnalarını arayüzün anlayacağı [AppError] türlerine çevirir. */
internal fun Throwable.toAppError(): AppError = when (this) {
    is FirebaseNetworkException -> AppError.NETWORK
    is FirebaseTooManyRequestsException -> AppError.RATE_LIMITED
    // WeakPassword, InvalidCredentials'ın alt sınıfı olduğu için önce kontrol edilir.
    is FirebaseAuthWeakPasswordException -> AppError.WEAK_PASSWORD
    is FirebaseAuthUserCollisionException -> AppError.EMAIL_IN_USE
    is FirebaseAuthInvalidUserException -> AppError.INVALID_CREDENTIALS
    is FirebaseAuthInvalidCredentialsException -> AppError.INVALID_CREDENTIALS
    is FirebaseFirestoreException -> when (code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED -> AppError.PERMISSION_DENIED
        FirebaseFirestoreException.Code.NOT_FOUND -> AppError.NOT_FOUND
        FirebaseFirestoreException.Code.UNAVAILABLE,
        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> AppError.NETWORK
        else -> AppError.UNKNOWN
    }
    else -> AppError.UNKNOWN
}

/**
 * Bir Firebase çağrısını çalıştırır; hatayı fırlatmak yerine [AppResult.Failure] döner.
 * Coroutine iptali (CancellationException) yutulmaz, aynen fırlatılır.
 */
internal suspend inline fun <T> firebaseCall(crossinline block: suspend () -> T): AppResult<T> =
    try {
        AppResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        AppResult.Failure(e.toAppError())
    }
