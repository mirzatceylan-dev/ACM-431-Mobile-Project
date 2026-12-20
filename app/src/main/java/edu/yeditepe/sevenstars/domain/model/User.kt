package edu.yeditepe.sevenstars.domain.model

/** Oturum açmış kullanıcının kimlik bilgisi (Firebase Auth). */
data class AuthUser(
    val uid: String,
    val email: String,
    val isEmailVerified: Boolean,
)

/** Profil ekranında görünen bilgiler. Ad ve mail yalnızca kullanıcının kendisine gösterilir. */
data class UserProfile(
    val uid: String,
    val displayName: String,
    val email: String,
    val reviewCount: Int = 0,
    val helpfulReceived: Int = 0,
    val favoriteCount: Int = 0,
)

enum class FavoriteType { COURSE, INSTRUCTOR }

data class Favorite(
    val type: FavoriteType,
    val targetId: String,
    val addedAtMillis: Long,
)
