package edu.yeditepe.sevenstars.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import edu.yeditepe.sevenstars.data.remote.FirestoreSchema as S
import edu.yeditepe.sevenstars.domain.model.AppError
import edu.yeditepe.sevenstars.domain.model.AppResult
import edu.yeditepe.sevenstars.domain.model.Favorite
import edu.yeditepe.sevenstars.domain.model.FavoriteType
import edu.yeditepe.sevenstars.domain.model.UserProfile
import edu.yeditepe.sevenstars.domain.repository.ReviewRepository
import edu.yeditepe.sevenstars.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Profil ve favoriler. Profildeki sayılar (değerlendirme, aldığı faydalı oy, favori) belgede
 * tutulmaz, her seferinde hesaplanır; böylece kullanıcı kendi sayaçlarını elle değiştiremez.
 */
@Singleton
class FirestoreUserRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore,
    private val reviewRepository: ReviewRepository,
) : UserRepository {

    override fun observeProfile(): Flow<UserProfile?> {
        val user = auth.currentUser ?: return flowOf(null)
        val profileDoc = db.collection(S.USERS).document(user.uid).asFlow()
        return combine(profileDoc, reviewRepository.observeMyReviews(), observeFavorites()) { doc, mine, favorites ->
            if (doc == null || !doc.exists()) return@combine null
            UserProfile(
                uid = user.uid,
                displayName = doc.getString(S.DISPLAY_NAME).orEmpty(),
                email = doc.getString(S.EMAIL).orEmpty(),
                reviewCount = mine.size,
                helpfulReceived = mine.sumOf { it.helpfulCount },
                favoriteCount = favorites.size,
            )
        }
    }

    override fun observeFavorites(type: FavoriteType?): Flow<List<Favorite>> {
        val uid = auth.currentUser?.uid ?: return flowOf(emptyList())
        return favoritesRef(uid).asFlow().map { docs ->
            docs.mapNotNull { doc ->
                val favoriteType = FavoriteType.entries.firstOrNull { it.name == doc.getString(S.TYPE) }
                    ?: return@mapNotNull null
                Favorite(
                    type = favoriteType,
                    targetId = doc.getString(S.TARGET_ID) ?: return@mapNotNull null,
                    addedAtMillis = doc.getTimestamp(S.ADDED_AT)?.toDate()?.time ?: 0L,
                )
            }
                .filter { type == null || it.type == type }
                .sortedByDescending { it.addedAtMillis }
        }
    }

    override fun observeIsFavorite(type: FavoriteType, targetId: String): Flow<Boolean> {
        val uid = auth.currentUser?.uid ?: return flowOf(false)
        return favoritesRef(uid).document(S.favoriteId(type.name, targetId)).asFlow()
            .map { it?.exists() == true }
    }

    override suspend fun toggleFavorite(type: FavoriteType, targetId: String): AppResult<Boolean> {
        val uid = auth.currentUser?.uid ?: return AppResult.Failure(AppError.INVALID_CREDENTIALS)
        val ref = favoritesRef(uid).document(S.favoriteId(type.name, targetId))
        return firebaseCall {
            if (ref.get().await().exists()) {
                ref.delete().await()
                false
            } else {
                ref.set(
                    mapOf(
                        S.TYPE to type.name,
                        S.TARGET_ID to targetId,
                        S.ADDED_AT to FieldValue.serverTimestamp(),
                    ),
                ).await()
                true
            }
        }
    }

    private fun favoritesRef(uid: String) =
        db.collection(S.USERS).document(uid).collection(S.FAVORITES)
}
