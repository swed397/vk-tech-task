## 1. Верификация фактов по исходному коду

- [x] 1.1 Свериться с `build.gradle.kts` (app и root), `settings.gradle.kts`, `gradle/wrapper/gradle-wrapper.properties` на предмет: имя проекта, applicationId, minSdk/targetSdk/compileSdk, versionName, зависимости, версия Gradle wrapper.
- [x] 1.2 Свериться с `AndroidManifest.xml` на предмет разрешений (`INTERNET`), точки входа (`MainActivity`), класса `Application`.
- [x] 1.3 Повторно подтвердить отсутствие в коде локального хранения данных (Room/DataStore/SharedPreferences/SQLite) и отсутствие CI-конфигурации (`.github/workflows`, `.gitlab-ci.yml` и т.п.).

## 2. README.md

- [x] 2.1 Написать раздел «Назначение проекта» на основе фактической функциональности (список/поиск/категории/детали товара, источник данных — dummyjson.com API).
- [x] 2.2 Написать раздел «Стек технологий» на основе зависимостей из `app/build.gradle.kts`.
- [x] 2.3 Написать раздел «Требования для запуска» (JDK, Android SDK, версии из `build.gradle.kts`/`gradle-wrapper.properties`).
- [x] 2.4 Написать раздел «Команды сборки» (Gradle-задачи: сборка debug/release APK, запуск unit- и instrumented-тестов) на основе стандартных задач Android Gradle Plugin, применимых к текущей конфигурации модуля `app`.
- [x] 2.5 Написать раздел «Структура проекта» с кратким деревом пакетов (`data`, `domain`, `ui`, `di`, `util`).
- [x] 2.6 Заменить текущее содержимое `README.md` (описание тестового задания) новым текстом.

## 3. ARCHITECTURE.md

- [x] 3.1 Написать раздел «Общая архитектура» (Clean Architecture в рамках одного Gradle-модуля `app`, слои data/domain/ui, паттерн MVI на уровне ViewModel).
- [x] 3.2 Написать раздел «Модули» — явно указать, что проект состоит из единственного Gradle-модуля `app` (см. `settings.gradle.kts`).
- [x] 3.3 Написать раздел «Архитектурные слои» с описанием ответственности `data`, `domain`, `ui`, `di`, `util`.
- [x] 3.4 Написать раздел «Основные пакеты» с перечислением пакетов и их содержимого (по данным дерева каталогов `app/src/main/java/vk/tech/task`).
- [x] 3.5 Написать раздел «Зависимости между слоями» (ui → domain → data, направление импортов, отсутствие обратных зависимостей).
- [x] 3.6 Написать раздел «Навигация» на основе `MainActivity.kt` и `ui/nav/Routes.kt` (Navigation Compose, маршруты LIST/DETAILS, передача `productId`).
- [x] 3.7 Написать раздел «Dependency Injection» на основе `di/components/AppComponent.kt`, `di/modules/NetworkModule.kt`, `di/modules/NetworkRepoModule.kt`, `di/ViewModelFactory.kt` (Dagger 2, `@Singleton`-компонент, `@AssistedInject`-фабрики ViewModel).
- [x] 3.8 Написать раздел «Сеть» на основе `ProductApi.kt`, `NetworkRepositoryImp.kt`, `NetworkModule.kt` (Retrofit + OkHttp + Gson, базовый URL, эндпоинты, логирующий интерсептор).
- [x] 3.9 Написать раздел «Локальное хранение данных» — явно зафиксировать, что локальное хранение/кэширование в коде не реализовано (нет Room/DataStore/SharedPreferences/файлового кэша).
- [x] 3.10 Написать раздел «Основные потоки данных» для сценариев: первичная загрузка списка, пагинация, поиск по запросу, фильтрация по категории, переход к деталям товара — со ссылками на конкретные классы (`ListScreenViewModel`, use-case'ы, `NetworkRepo`, мапперы).
- [x] 3.11 Добавить Mermaid-диаграмму слоёв (`graph`) с основными пакетами внутри каждого слоя.
- [x] 3.12 Добавить Mermaid-диаграмму DI-графа (`graph`): `AppComponent`, модули, потребители (`ListScreenViewModel`, `DetailsViewModel`).
- [x] 3.13 Добавить Mermaid sequence-диаграмму потока загрузки списка товаров (`ListScreenHolder` → ViewModel → `NetworkRepo` → `ProductApi` → маппинг → состояние UI).
- [x] 3.14 Добавить Mermaid-диаграмму навигационного графа экранов (LIST ↔ DETAILS).
- [x] 3.15 Создать файл `ARCHITECTURE.md` в корне репозитория с собранными разделами и диаграммами.

## 4. Финальная проверка

- [x] 4.1 Перечитать `README.md` и `ARCHITECTURE.md` и свериться построчно с исходным кодом на предмет неточностей или устаревших фактов.
- [x] 4.2 Убедиться, что все места, где факт невозможно определить из кода, явно помечены как таковые (без домыслов).
- [x] 4.3 Убедиться, что исходный код приложения (`app/src/...`) не был изменён в рамках этой задачи.
- [x] 4.4 Проверить синтаксис всех Mermaid-диаграмм визуальным разбором (корректность стрелок, узлов, ключевых слов `graph`/`sequenceDiagram`).