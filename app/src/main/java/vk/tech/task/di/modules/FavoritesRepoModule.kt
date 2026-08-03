package vk.tech.task.di.modules

import dagger.Binds
import dagger.Module
import vk.tech.task.data.favorites.FavoritesRepositoryImp
import vk.tech.task.domain.repo.FavoritesRepo
import javax.inject.Singleton

@Module
interface FavoritesRepoModule {

    @Binds
    @Singleton
    fun bindFavoritesModule(favoritesRepositoryImp: FavoritesRepositoryImp): FavoritesRepo
}