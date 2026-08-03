package vk.tech.task.di.modules

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import vk.tech.task.data.favorites.FavoriteDao
import vk.tech.task.data.favorites.FavoritesDatabase
import javax.inject.Singleton

@Module
class FavoritesModule(private val context: Context) {

    companion object {
        private const val DATABASE_NAME = "favorites.db"
    }

    @Provides
    @Singleton
    fun provideFavoritesDatabase(): FavoritesDatabase =
        Room.databaseBuilder(context, FavoritesDatabase::class.java, DATABASE_NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    @Singleton
    fun provideFavoriteDao(database: FavoritesDatabase): FavoriteDao = database.favoriteDao()
}