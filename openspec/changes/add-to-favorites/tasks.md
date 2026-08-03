## 1. Локальное хранилище (Room)

- [x] 1.1 Добавить зависимости Room (`androidx.room:room-runtime`, `room-ktx`, `kapt androidx.room:room-compiler`) в `app/build.gradle.kts`
- [x] 1.2 Создать `data/favorites/FavoriteEntity.kt` с таблицей `favorite_products(product_id: Long)` (primary key)
- [x] 1.3 Создать `data/favorites/FavoriteDao.kt` с методами: `observeFavoriteIds(): Flow<List<Long>>`, `insert(entity: FavoriteEntity)`, `deleteByProductId(productId: Long)`
- [x] 1.4 Создать `data/favorites/FavoritesDatabase.kt` (`RoomDatabase` с `FavoriteDao`, `fallbackToDestructiveMigration()`)

## 2. Доменный слой избранного

- [x] 2.1 Создать `domain/repo/FavoritesRepo.kt` с методами `observeFavoriteIds(): Flow<Set<Long>>` и `toggleFavorite(productId: Long)`
- [x] 2.2 Создать `data/favorites/FavoritesRepositoryImp.kt`, реализующий `FavoritesRepo` поверх `FavoriteDao` (операции на `Dispatchers.IO`)

## 3. DI (Dagger)

- [x] 3.1 Создать `di/modules/FavoritesModule.kt`, предоставляющий `FavoritesDatabase` (через `Room.databaseBuilder`) и `FavoriteDao`
- [x] 3.2 Создать `di/modules/FavoritesRepoModule.kt` с `@Binds FavoritesRepositoryImp -> FavoritesRepo`
- [x] 3.3 Подключить оба модуля в `di/components/AppComponent.kt`

## 4. Экран списка товаров

- [x] 4.1 Добавить поле `isFavorite: Boolean` в `ui/list/ProductPreviewUiModel.kt`
- [x] 4.2 Добавить вариант события `ToggleFavorite(productId: Long)` в `ui/list/ListUiEvent.kt`
- [x] 4.3 В `ui/list/ListScreenViewModel.kt` подписаться на `FavoritesRepo.observeFavoriteIds()`, скомбинировать (`combine`) с потоком товаров и обрабатывать `ToggleFavorite` вызовом `FavoritesRepo.toggleFavorite`
- [x] 4.4 Обновить `ui/list/ListUiMapper.kt`, чтобы проставлять `isFavorite` в `ProductPreviewUiModel` на основе текущего множества избранных id
- [x] 4.5 Добавить нажимаемую иконку избранного в `ui/list/components/ProductListItem.kt`, отражающую `isFavorite` и отправляющую `ToggleFavorite`

## 5. Экран деталей товара

- [x] 5.1 Добавить поле `isFavorite: Boolean` в `ui/details/DetailsScreenUiState.kt`
- [x] 5.2 В `ui/details/DetailsViewModel.kt` подписаться на `FavoritesRepo.observeFavoriteIds()` для текущего товара и добавить обработчик переключения избранного, вызывающий `FavoritesRepo.toggleFavorite`
- [x] 5.3 Добавить на экран деталей элемент управления избранным (иконка/кнопка), отражающий `isFavorite` и вызывающий переключение
