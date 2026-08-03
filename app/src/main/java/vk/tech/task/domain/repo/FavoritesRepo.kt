package vk.tech.task.domain.repo

import kotlinx.coroutines.flow.Flow

interface FavoritesRepo {

    fun observeFavoriteIds(): Flow<Set<Long>>

    suspend fun toggleFavorite(productId: Long)
}