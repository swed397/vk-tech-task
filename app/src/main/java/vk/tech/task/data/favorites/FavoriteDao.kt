package vk.tech.task.data.favorites

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Query("SELECT product_id FROM favorite_products")
    fun observeFavoriteIds(): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FavoriteEntity)

    @Query("DELETE FROM favorite_products WHERE product_id = :productId")
    suspend fun deleteByProductId(productId: Long)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_products WHERE product_id = :productId)")
    suspend fun isFavorite(productId: Long): Boolean
}