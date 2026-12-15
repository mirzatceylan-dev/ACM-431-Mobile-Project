package edu.yeditepe.sevenstars.domain.repository

import edu.yeditepe.sevenstars.domain.model.AppResult
import edu.yeditepe.sevenstars.domain.model.Favorite
import edu.yeditepe.sevenstars.domain.model.FavoriteType
import edu.yeditepe.sevenstars.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

/** Profil ve favoriler. Uygulaması: data/remote (Kişi 1). */
interface UserRepository {

    fun observeProfile(): Flow<UserProfile?>

    fun observeFavorites(type: FavoriteType? = null): Flow<List<Favorite>>

    fun observeIsFavorite(type: FavoriteType, targetId: String): Flow<Boolean>

    /** Favoriye ekler ya da çıkarır; yeni durumu döner. */
    suspend fun toggleFavorite(type: FavoriteType, targetId: String): AppResult<Boolean>
}
