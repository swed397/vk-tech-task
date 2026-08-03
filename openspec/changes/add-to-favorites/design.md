## Context

Проект — одномодульное Android-приложение (`app`) на Kotlin с Jetpack Compose, построенное по Clean Architecture (`data` / `domain` / `ui` / `di` / `util`) и MVI на уровне экранов (State/Event/Action, `MutableStateFlow` + `MutableSharedFlow`). DI — Dagger 2 (не Hilt), один `@Singleton`-компонент `AppComponent` (`di/components/AppComponent.kt`). Данные о товарах приходят только по сети через Retrofit (`data/network/ProductApi.kt`, `NetworkRepositoryImp.kt`) и маппятся в `domain/model/ProductModel.kt`, а на UI — в `ui/list/ProductPreviewUiModel.kt` и `ui/details/DetailsScreenUiState.kt`. Локального хранилища в проекте сейчас нет вовсе — см. `proposal.md - Why`. Требования к поведению — в `specs/favorites/spec.md`.

## Goals / Non-Goals

**Goals:**
- Ввести первое в проекте локальное хранилище (для идентификаторов избранных товаров), согласующееся с существующей Clean Architecture (отдельный `data`-источник + репозиторий, скрытый за доменным интерфейсом).
- Дать списку товаров и экрану деталей единый источник истины о состоянии избранного, обновляющийся реактивно (через `Flow`), без ручного рефреша экрана.
- Минимально задеть существующий сетевой путь получения товаров — избранное подмешивается как отдельный слой поверх уже существующих UI-моделей.

**Non-Goals:**
- Синхронизация избранного с сервером/бэкендом — по требованиям это чисто локальное состояние.
- Отдельный экран «Избранное» со списком только избранных товаров — не запрошено в требованиях, добавляется только состояние и переключение в существующих экранах.
- Миграция/версионирование локальной схемы хранения — для одной таблицы идентификаторов это не требуется на старте.

## Decisions

### Способ локального хранения: Room, а не DataStore
Выбор — Room (`androidx.room`) с одной таблицей `favorite_products(product_id INTEGER PRIMARY KEY)`.
- **Почему не DataStore**: избранное — это по сути множество/набор записей переменного размера (id товаров), а не единичный объект настроек; Room с DAO и `Flow<List<Long>>` даёт реактивный запрос "изменилось ли множество избранного" без ручной сериализации набора в Preferences/Proto DataStore.
- **Почему не просто SharedPreferences со Set<String>**: тот же аргумент — нет нативной реактивности (`Flow`), пришлось бы городить собственный `Flow`/`Listener` поверх `SharedPreferences.OnSharedPreferenceChangeListener`.
- Альтернатива (отклонена): хранить весь `ProductModel` локально, чтобы избранное работало офлайн. Отклонено как избыточное — требования говорят только про состояние "избранное/не избранное", а не про офлайн-доступ к самим товарам; храним только `product_id`.

### Место в архитектуре: новый доменный репозиторий `FavoritesRepo`
- `domain/repo/FavoritesRepo.kt` — интерфейс с методами `observeFavoriteIds(): Flow<Set<Long>>`, `toggleFavorite(productId: Long)` (или отдельные `addFavorite`/`removeFavorite`).
- `data/favorites/FavoritesRepositoryImp.kt` — реализация поверх Room DAO (`data/favorites/FavoriteDao.kt`, `data/favorites/FavoriteEntity.kt`, `data/favorites/FavoritesDatabase.kt`).
- Соответствует существующему паттерну `NetworkRepo` / `NetworkRepositoryImp`, поэтому не вводит новый архитектурный стиль.

### Объединение сетевых данных и избранного: комбинирование в UI-мапперах, а не в `NetworkRepo`
- `NetworkRepo`/`NetworkRepositoryImp` не меняются — они остаются источником только сетевых данных о товарах.
- В `ListScreenViewModel` и `DetailsViewModel` состояние избранного (`FavoritesRepo.observeFavoriteIds()`) комбинируется (`combine`) с потоком товаров, а `ListUiMapper`/маппер деталей проставляет флаг `isFavorite` в `ProductPreviewUiModel` и `DetailsScreenUiState` на основе текущего множества избранных id.
- **Альтернатива (отклонена)**: добавить `isFavorite` прямо в `ProductModel`, дергая `FavoritesRepo` внутри `NetworkRepositoryImp`. Отклонено — смешивает сетевой репозиторий с локальным хранилищем и нарушает единственную ответственность `NetworkRepo`.

### DI: новый Dagger-модуль без изменения структуры `AppComponent`
- `di/modules/FavoritesModule.kt` предоставляет `FavoritesDatabase` (через `Room.databaseBuilder(context, ...)`) и `FavoriteDao`.
- `di/modules/FavoritesRepoModule.kt` — `@Binds FavoritesRepositoryImp -> FavoritesRepo`, по аналогии с `NetworkRepoModule`.
- Оба модуля подключаются в `AppComponent` рядом с существующими `NetworkModule`/`NetworkRepoModule`.

### UI: переключение избранного как новое MVI-событие в списке и деталях
- `ListUiEvent` получает новый вариант, например `ToggleFavorite(productId: Long)`; `ListScreenViewModel` обрабатывает его вызовом `FavoritesRepo.toggleFavorite`.
- `DetailsViewModel` получает аналогичный обработчик для своего экрана.
- `ProductPreviewUiModel` и `DetailsScreenUiState` получают поле `isFavorite: Boolean`; `ProductListItem`/`ProductsList` и соответствующий компоузабл на экране деталей получают нажимаемую иконку избранного, вызывающую событие.

## Risks / Trade-offs

- [Риск] Первое локальное хранилище в проекте — нет готовых конвенций (миграции Room, тестовые fake-репозитории) → Смягчение: держать схему предельно простой (одна таблица, один столбец), задать `fallbackToDestructiveMigration()` до появления реальной необходимости в миграциях.
- [Риск] Рассинхронизация состояния между списком и экраном деталей, если оба экрана держат собственную локальную копию признака избранного → Смягчение: оба экрана подписываются на один и тот же `Flow` из `FavoritesRepo.observeFavoriteIds()`, никакого дублирующего локального состояния не заводится.
- [Риск] Блокирующий доступ к базе на главном потоке при первом обращении → Смягчение: все операции DAO — `suspend`/`Flow`, выполняются на `Dispatchers.IO` по аналогии с существующими сетевыми вызовами.

## Open Questions

- Нужна ли отдельная кнопка/иконка избранного в самом верхнем уровне карточки товара в списке (поверх изображения) или рядом с названием — вопрос чисто визуального размещения, не влияет на спецификацию поведения и может быть решён на этапе реализации/ревью дизайна.