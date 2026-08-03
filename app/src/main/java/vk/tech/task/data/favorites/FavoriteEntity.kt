package vk.tech.task.data.favorites

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_products")
data class FavoriteEntity(
    @PrimaryKey
    @ColumnInfo(name = "product_id")
    val productId: Long,
)