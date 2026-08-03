package vk.tech.task.data.favorites

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import vk.tech.task.domain.repo.FavoritesRepo
import javax.inject.Inject

class FavoritesRepositoryImp @Inject constructor(
    private val dao: FavoriteDao
) : FavoritesRepo {

    override fun observeFavoriteIds(): Flow<Set<Long>> =
        dao.observeFavoriteIds().map { it.toSet() }

    override suspend fun toggleFavorite(productId: Long) = withContext(Dispatchers.IO) {
        if (dao.isFavorite(productId)) {
            dao.deleteByProductId(productId)
        } else {
            dao.insert(FavoriteEntity(productId = productId))
        }
    }
}