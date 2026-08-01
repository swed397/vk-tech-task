# Архитектура проекта

Документ описывает фактическую архитектуру приложения `vk-tech-task` по состоянию исходного кода на момент анализа. Содержание строго ограничено тем, что подтверждается кодом; там, где что-то нельзя определить из репозитория, это указано явно.

## Общая архитектура

Приложение построено по принципам **Clean Architecture** в рамках одного Gradle-модуля `app`, с разделением на три слоя — `data`, `domain`, `ui` — и вспомогательные пакеты `di` (Dependency Injection) и `util`. На уровне отдельного экрана применяется паттерн **MVI** (Model-View-Intent):

- **State** — неизменяемое состояние экрана, представленное `sealed interface` (`ListScreenUiState`, `DetailsScreenUiState`) с вариантами `Loading` / `Content` / `Error`.
- **Event** — события от UI к ViewModel (`ListUiEvent`, `DetailsScreenUiEvent`), обрабатываемые через единый метод `obtainEvent(event)`.
- **Action** — одноразовые эффекты от ViewModel к UI, например навигация (`ListScreenUiAction.Navigate`), передаваемые через `SharedFlow`.

Состояние хранится в `MutableStateFlow` внутри `ViewModel` и передаётся в Compose через `collectAsState()`. UI полностью декларативен (Jetpack Compose), состояние — источник истины для отрисовки экрана.

## Список модулей

Проект состоит из **единственного Gradle-модуля** — `app` (см. `settings.gradle.kts`: `include(":app")`). Многомодульного разделения (например, отдельных модулей `core`, `network`, `feature-*`) в репозитории нет.

## Архитектурные слои

| Слой | Пакет | Ответственность |
|---|---|---|
| `ui` | `vk.tech.task.ui` | Compose-экраны, ViewModel'и, UI-состояния/события/actions, навигация, тема |
| `domain` | `vk.tech.task.domain` | Доменные модели, интерфейс репозитория, use case'ы, мапперы DTO → модель |
| `data` | `vk.tech.task.data` | Реализация репозитория, Retrofit API, сетевые DTO |
| `di` | `vk.tech.task.di` | Dagger 2 компонент и модули, фабрика ViewModel для Compose |
| `util` | `vk.tech.task.util` | Общие вспомогательные функции (обработка ошибок корутин) |

## Основные пакеты

```
vk.tech.task
├── App.kt                                  Application, создаёт DaggerAppComponent
├── data.network
│   ├── ProductApi.kt                       Retrofit-интерфейс API
│   ├── NetworkRepositoryImp.kt             Реализация NetworkRepo
│   └── model.ProductsRs.kt                 DTO: ProductsRs, ProductInfoRs, CategoryRs
├── domain
│   ├── mapper.ProductMapper.kt             ProductInfoRs.toModel()
│   ├── model.ProductModel.kt               Доменная модель товара
│   ├── repo.NetworkRepo.kt                 Интерфейс репозитория
│   └── usecase
│       ├── AddNewPageUsecase.kt            Догрузка страницы (пагинация)
│       ├── SearchByQueryUsecase.kt         Поиск по запросу
│       └── SelectCategoryUsecase.kt        Выбор/снятие фильтра по категории
├── di
│   ├── ViewModelFactory.kt                 injectedViewModel() — Compose-обвязка над ViewModelProvider.Factory
│   ├── components.AppComponent.kt          @Singleton Dagger-компонент
│   └── modules
│       ├── NetworkModule.kt                Retrofit, OkHttp, ProductApi
│       └── NetworkRepoModule.kt            @Binds NetworkRepositoryImp -> NetworkRepo
├── ui
│   ├── MainActivity.kt                     Точка входа, NavHost (Compose Navigation)
│   ├── nav.Routes.kt                       enum Routes { LIST, DETAILS }
│   ├── theme                               Color.kt, Theme.kt, Type.kt, ErrorScreen.kt
│   ├── list                                Экран списка: Holder, ViewModel, UiState/UiEvent/UiAction, UiMapper, UiModel'и
│   │   └── components                      ChipsPicker, ProductsList, ProductListItem, SearchText
│   └── details                             Экран деталей: Holder, ViewModel, UiState, UiEvent
│       └── components                      BackNav, ImageViewer, ProductDetail
└── util.Utils.kt                           runSuspendCatching — обёртка над runCatching для корутин
```

## Зависимости между слоями

Направление зависимостей строго однонаправленное: **`ui` → `domain` → `data`**.

- `ui` импортирует типы из `domain` (`ProductModel`, `NetworkRepo`, use case'ы) и `di`. Прямых импортов из `data` в `ui` не обнаружено — исключение: use case'ы принимают `NetworkRepo` (интерфейс из `domain`) в качестве параметра, а не конкретную реализацию.
- `domain` не зависит от `ui` и не зависит от `data` напрямую в бизнес-логике: `domain.mapper.ProductMapper` — единственное место в `domain`, импортирующее тип из `data` (`ProductInfoRs`) для преобразования DTO в модель. Интерфейс `NetworkRepo` объявлен в `domain`, а его реализация (`NetworkRepositoryImp`) находится в `data` и связывается через Dagger (`@Binds` в `NetworkRepoModule`) — то есть `domain` не знает о конкретной реализации, только об абстракции.
- `data` зависит от `domain` (реализует интерфейс `NetworkRepo`, использует `ProductMapper` и `ProductModel`), но не зависит от `ui`.
- `di` связывает все слои: предоставляет сетевые зависимости (`data`), биндит репозиторий (`data` → `domain`) и создаёт фабрики ViewModel (`ui`).

Обратных зависимостей (`data` → `ui`, `domain` → `ui`) в коде не обнаружено.

```mermaid
graph TD
    subgraph UI["ui"]
        MainActivity
        ListScreenHolder
        DetailsScreenHolder
        ListScreenViewModel
        DetailsViewModel
    end

    subgraph Domain["domain"]
        NetworkRepoIface["NetworkRepo (interface)"]
        UseCases["AddNewPageUsecase / SearchByQueryUsecase / SelectCategoryUsecase"]
        ProductModel
        ProductMapper["ProductMapper (toModel)"]
    end

    subgraph Data["data"]
        NetworkRepositoryImp
        ProductApi
        ProductsRs["ProductsRs / ProductInfoRs / CategoryRs"]
    end

    UI --> Domain
    Domain --> Data
    NetworkRepositoryImp -.implements.-> NetworkRepoIface
    ProductMapper -.maps.-> ProductsRs
```

## Навигация

Навигация реализована через **Navigation Compose** (`androidx.navigation:navigation-compose`), настроена в `MainActivity.kt`:

- `NavHost` со стартовым экраном `Routes.LIST`.
- Маршруты определены в `enum class Routes { LIST, DETAILS }` (`ui/nav/Routes.kt`).
- Экран деталей объявлен с маршрутом `"${Routes.DETAILS.name}?productId={productId}"` и обязательным аргументом `productId` (тип определяется как `Int` через `defaultValue = 0`, приводится к `Long` при извлечении).
- Переход инициируется из `ListScreenViewModel.navigateToProductDetails(productId)`, который эмитит `ListScreenUiAction.Navigate(route = "DETAILS?productId=$productId")` в `SharedFlow`; `ListScreenHolder` подписывается на этот `Flow` через `LaunchedEffect` + `flowWithLifecycle` и вызывает `navController.navigate(route)`.
- Возврат назад — через колбэк `onNavigateBack = navController::popBackStack`, передаваемый в `DetailsScreenHolder` и вызываемый компонентом `BackNav`.

```mermaid
graph LR
    LIST["Routes.LIST<br/>(ListScreenHolder)"] -- "ListUiEvent.NavigateToProductDetails(productId)<br/>→ ListScreenUiAction.Navigate" --> DETAILS["Routes.DETAILS?productId={id}<br/>(DetailsScreenHolder)"]
    DETAILS -- "onNavigateBack()<br/>→ navController.popBackStack()" --> LIST
```

## Dependency Injection

Используется **Dagger 2** (версия 2.48.1, без Hilt), с обработкой аннотаций через `kotlin-kapt`.

- **`AppComponent`** (`di/components/AppComponent.kt`) — единственный `@Singleton`-компонент приложения, собирается модулями `NetworkModule` и `NetworkRepoModule`. Создаётся один раз в `App.onCreate()` (`DaggerAppComponent.builder().build()`) и хранится в `App.appComponent`.
- Компонент предоставляет только фабрики ViewModel: `listViewModelFactory: ListScreenViewModel.Factory` и `detailsViewModelFactory: DetailsViewModel.Factory` — оба объявлены как `@AssistedFactory` (Dagger Assisted Injection), так как `DetailsViewModel` требует рантайм-параметр `productId` (`@Assisted`).
- **`NetworkModule`** — предоставляет `Retrofit`, `OkHttpClient` (таймаут подключения 10 секунд, `retryOnConnectionFailure(false)`, логирующий сетевой интерсептор), `HttpLoggingInterceptor` (уровень `BODY`) и `ProductApi`.
- **`NetworkRepoModule`** — через `@Binds` связывает интерфейс `NetworkRepo` с реализацией `NetworkRepositoryImp`.
- ViewModel в Compose создаются не через стандартный `hiltViewModel()`/`viewModel()` с DI-интеграцией, а через собственную обёртку **`injectedViewModel`** (`di/ViewModelFactory.kt`) — inline-composable-функция, оборачивающая переданный лямбда-конструктор в `ViewModelProvider.Factory`. Экраны (`ListScreenHolder`, `DetailsScreenHolder`) достают `AppComponent` из `(LocalContext.current.applicationContext as App).appComponent` и вызывают соответствующую `*.Factory.create(...)`.

```mermaid
graph TD
    App["App (Application)"] -->|builds| AppComponent
    AppComponent -->|modules| NetworkModule
    AppComponent -->|modules| NetworkRepoModule

    NetworkModule --> OkHttpClient
    NetworkModule --> Retrofit
    NetworkModule --> ProductApi
    NetworkModule --> HttpLoggingInterceptor

    NetworkRepoModule -- "@Binds" --> NetworkRepositoryImp
    NetworkRepositoryImp -.implements.-> NetworkRepo["NetworkRepo (interface)"]

    AppComponent --> ListFactory["ListScreenViewModel.Factory (@AssistedFactory)"]
    AppComponent --> DetailsFactory["DetailsViewModel.Factory (@AssistedFactory)"]

    ListFactory --> ListScreenViewModel
    DetailsFactory --> DetailsViewModel

    ListScreenViewModel --> NetworkRepo
    DetailsViewModel --> NetworkRepo
    NetworkRepositoryImp --> ProductApi
```

## Сеть

- **Retrofit 2.9.0** + **converter-gson** + **OkHttp 4.12.0** (`di/modules/NetworkModule.kt`).
- Базовый URL: `https://dummyjson.com/` (константа `NetworkModule.BASE_URL`).
- Эндпоинты (`data/network/ProductApi.kt`):
  - `GET products` — список товаров, параметры `skip`/`limit` (по умолчанию `limit=20`).
  - `GET products/search` — поиск, параметры `skip`, `limit`, `q`.
  - `GET products/categories` — список категорий (`CategoryRs`: `slug`, `name`, `url`).
  - `GET products/category/{category}` — товары по категории, параметры `skip`/`limit`.
- Отдельного эндпоинта "товар по id" в `ProductApi` нет. `NetworkRepositoryImp.getProductById(productId)` получает страницу товаров, начиная со `skip = productId - 1` (если `productId != 0`), и находит нужный товар через `first { it.id == productId }` — то есть детали товара запрашиваются через тот же постраничный эндпоинт `products`, а не отдельный `GET products/{id}`.
- DTO (`data/network/model/ProductsRs.kt`) — `ProductsRs` (обёртка с `products`, `total`, `skip`, `limit`), `ProductInfoRs` (все поля, кроме `imagesList`, — nullable, с `@SerializedName`), `CategoryRs`.
- Маппинг DTO → доменная модель — `ProductInfoRs.toModel()` (`domain/mapper/ProductMapper.kt`), с дефолтными значениями для `null`-полей (пустая строка/0.0/-1); если `imagesList` отсутствует, используется список из одного `imgUrl`.
- Обработка сетевых ошибок — на уровне бизнес-логики через `util.runSuspendCatching` (см. «Основные потоки данных»): любое исключение (кроме `CancellationException`, которое пробрасывается дальше) логируется через `Log.println` и переводит экран в состояние `Error`. Специфичной обработки HTTP-кодов ошибок (4xx/5xx) или retry-логики (кроме уже отключённого `retryOnConnectionFailure(false)` для сбоев соединения) в коде не обнаружено.

## Локальное хранение данных

**В коде проекта локальное хранение или кэширование данных не реализовано.** Поиск по исходному коду не выявил использования Room, DataStore, SharedPreferences, файлового кэша или SQLite. Все данные (список товаров, категории, детали товара) запрашиваются из сети при каждом обращении; при повторном открытии экрана данные загружаются заново. Это соответствует условиям исходного технического задания, зафиксированного в предыдущей версии `README.md` («кэширование не требуется»).

## Основные потоки данных

Все сценарии реализованы через единый паттерн: ViewModel вызывает use case или метод `NetworkRepo` внутри `viewModelScope.launch`, оборачивая вызов в `util.runSuspendCatching(action, onSuccess, onError)`; при успехе — обновляется `MutableStateFlow` состояния, при ошибке — состояние переводится в `Error`.

**1. Первичная загрузка списка** (`ListScreenViewModel.init()` → `init()`):
`ListScreenHolder` создаёт `ListScreenViewModel` → блок `init { init() }` вызывает `networkRepo.getAllProductsPaging()` и `networkRepo.getCategories()` параллельно (как пара результатов) → результат маппится через `ListUiMapper` в `List<ProductPreviewUiModel>` → состояние переходит в `ListScreenUiState.Content`.

**2. Пагинация** (`ListUiEvent.AddPageInData` → `addNewPage()` → `AddNewPageUsecase`):
При приближении к концу списка (`ProductsList`, срабатывает за 3 элемента до конца через `snapshotFlow` по `LazyListState`) эмитится событие `AddPageInData` → `AddNewPageUsecase` вызывает `repo.getNewPage(skipValue = items.size, query)` (с учётом текущего поискового запроса и категории) → новые элементы добавляются к существующему списку (`currentState.items + uiMapper(data)`).

**3. Поиск по запросу** (`ListUiEvent.SearchByQuery` → `searchByQuery()` → `SearchByQueryUsecase`):
Ввод текста в `SearchText` → `SearchByQueryUsecase` вызывает `repo.getProductsPagingBySearchQuery(query)` (если запрос не пуст) либо `repo.getAllProductsPaging()` (если запрос пуст), затем локально фильтрует результат по `selectedCategory`, если категория выбрана.

**4. Фильтрация по категории** (`ListUiEvent.SelectCategory` → `selectCategory()` → `SelectCategoryUsecase`):
Выбор чипа категории (`ChipsPicker`) → `SelectCategoryUsecase` переключает состояние `selected` у соответствующего чипа (сбрасывая остальные), вызывает `repo.getProductsByCategory(category)` при активном фильтре либо `repo.getAllProductsPaging()` при снятии фильтра.

**5. Переход к деталям товара** (`ListUiEvent.NavigateToProductDetails` → навигация → `DetailsViewModel.init(productId)`):
Клик по элементу списка (`ProductsList` → `onClickItemEvent`) → `ListScreenViewModel` эмитит `ListScreenUiAction.Navigate` → `ListScreenHolder` вызывает `navController.navigate(...)` → создаётся `DetailsScreenHolder`/`DetailsViewModel` с параметром `productId` → `networkRepo.getProductById(productId)` (см. раздел «Сеть» про особенность реализации) → состояние `DetailsScreenUiState.Content`.

```mermaid
sequenceDiagram
    participant Holder as ListScreenHolder
    participant VM as ListScreenViewModel
    participant Repo as NetworkRepo (NetworkRepositoryImp)
    participant Api as ProductApi (Retrofit)
    participant UiMapper as ListUiMapper

    Holder->>VM: создание ViewModel → init()
    VM->>Repo: getAllProductsPaging()
    Repo->>Api: GET products?skip=0&limit=20
    Api-->>Repo: ProductsRs
    Repo->>Repo: products.map { it.toModel() }
    Repo-->>VM: List<ProductModel>
    VM->>Repo: getCategories()
    Repo->>Api: GET products/categories
    Api-->>Repo: List<CategoryRs>
    Repo-->>VM: List<String>
    VM->>UiMapper: uiMapper(products)
    UiMapper-->>VM: List<ProductPreviewUiModel>
    VM-->>Holder: state = ListScreenUiState.Content(items, categoriesChips)
```

**6. Внутриэкранное действие без запроса к сети** (`DetailsScreenUiEvent.ShowNewImage`):
Переключение просматриваемого изображения в галерее (`ImageViewer`) обрабатывается локально в `DetailsViewModel.showNewItem(itemIndex)` — изменяет только `showImageItem` в текущем `Content`-состоянии, без обращения к `NetworkRepo`.