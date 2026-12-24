package edu.yeditepe.sevenstars.ui.auth

import androidx.annotation.StringRes
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.domain.model.AppError

/** Form alanlarının altında gösterilen hata türleri. */
enum class AuthFieldError(@StringRes val messageRes: Int) {
    REQUIRED(R.string.auth_error_required),
    NOT_STUDENT_EMAIL(R.string.auth_error_not_student_email),
    WEAK_PASSWORD(R.string.auth_error_weak_password),
    EMAIL_IN_USE(R.string.auth_error_email_in_use),
    PASSWORD_MISMATCH(R.string.auth_error_password_mismatch),
}

/** Alanla ilgisi olmayan hataların snackbar metni. */
@StringRes
internal fun AppError.toAuthMessageRes(): Int = when (this) {
    AppError.INVALID_CREDENTIALS -> R.string.auth_error_invalid_credentials
    AppError.NETWORK -> R.string.auth_error_network
    AppError.RATE_LIMITED -> R.string.auth_error_rate_limited
    AppError.NOT_STUDENT_EMAIL -> R.string.auth_error_not_student_email
    AppError.WEAK_PASSWORD -> R.string.auth_error_weak_password
    AppError.EMAIL_IN_USE -> R.string.auth_error_email_in_use
    else -> R.string.auth_error_unknown
}
