# vk-tech-task

## Назначение проекта

Android-приложение для просмотра каталога товаров с использованием публичного API [dummyjson.com](https://dummyjson.com/products). Приложение реализует:

- постраничную загрузку списка товаров (по 20 штук за запрос, через параметры `skip`/`limit` — см. `app/src/main/java/vk/tech/task/data/network/ProductApi.kt`);
- отображение карточки товара в списке (название, категория, изображение — см. `ProductPreviewUiModel.kt`);
- переход на экран деталей товара с полной информацией (описание, цена, скидка, рейтинг, бренд, категория, галерея изображений — см. `ui/details/`);
- поиск товаров по текстовому запросу через бэкенд-эндпоинт `products/search`;
- фильтрацию списка по категории через эндпоинты `products/categories` и `products/category/{category}`.

Все данные загружаются из сети при каждом запуске; локальное хранение или кэширование данных в коде не реализовано (подробнее — в `ARCHITECTURE.md`, раздел «Локальное хранение данных»).

## Стек технологий

На основе зависимостей `app/build.gradle.kts`:

- **Kotlin** — язык разработки (`org.jetbrains.kotlin.android` 1.9.0).
- **Jetpack Compose** — декларативный UI (`compose-bom` 2023.08.00, `ui`, `ui-graphics`, `ui-tooling-preview`, `material3`), `kotlinCompilerExtensionVersion` 1.5.1.
- **Coroutines / Flow** — асинхронность и реактивные состояния (`StateFlow`/`SharedFlow` в ViewModel'ях, отдельная зависимость `kotlinx-coroutines` в файле не указана явно — предоставляется транзитивно через `lifecycle-viewmodel-compose`).
- **Retrofit 2.9.0** + **converter-gson** — HTTP-клиент и десериализация JSON.
- **OkHttp 4.12.0** + **logging-interceptor** — сетевой стек и логирование запросов.
- **Dagger 2 (2.48.1)** — dependency injection (без Hilt), `kotlin-kapt` для генерации кода.
- **Navigation Compose 2.7.7** — навигация между экранами.
- **Coil (coil-compose) 2.2.2** — загрузка изображений.
- **AndroidX**: `core-ktx` 1.12.0, `lifecycle-runtime-ktx` 2.7.0, `lifecycle-viewmodel-compose` 2.7.0, `activity-compose` 1.8.2.
- **Тестирование**: JUnit 4.13.2, `androidx.test.ext:junit` 1.1.5, Espresso 3.5.1, `ui-test-junit4`, `ui-tooling`/`ui-test-manifest` (debug-зависимости).

Архитектурный подход — Clean Architecture (слои `data`/`domain`/`ui`) с паттерном MVI на уровне ViewModel. Подробности — в `ARCHITECTURE.md`.

## Требования для запуска

- **Android Studio** (для комфортной разработки; не является строгим требованием для одной лишь сборки через Gradle).
- **Android SDK**: `compileSdk` и `targetSdk` = 34, `minSdk` = 24 (см. `app/build.gradle.kts`). Соответствующая платформа SDK 34 должна быть установлена.
- **Устройство или эмулятор** с Android API 24+.
- **JDK**: в проекте задана только `sourceCompatibility`/`targetCompatibility` = `JavaVersion.VERSION_1_8` и `kotlinOptions.jvmTarget = "1.8"`; конкретная версия JDK для тулчейна сборки (например, JDK 17 для AGP 8.2) в конфигурации проекта не указана — определяется окружением/настройками Android Studio. Однозначно определить требуемую версию JDK из кода репозитория невозможно.
- **Gradle**: устанавливать отдельно не требуется — используется Gradle Wrapper, версия зафиксирована в `gradle/wrapper/gradle-wrapper.properties` (Gradle 8.2), плагин `com.android.application` версии 8.2.2.
- **Интернет-соединение** — обязательно для работы приложения (используется разрешение `android.permission.INTERNET`, локального режима без сети нет).

## Команды сборки

Через Gradle Wrapper из корня репозитория:

```bash
# Сборка debug-APK
./gradlew assembleDebug

# Сборка release-APK
./gradlew assembleRelease

# Установка debug-сборки на подключённое устройство/эмулятор
./gradlew installDebug

# Запуск unit-тестов (app/src/test)
./gradlew test

# Запуск инструментальных тестов (app/src/androidTest, требуется подключённое устройство/эмулятор)
./gradlew connectedAndroidTest

# Полная сборка модуля со всеми проверками
./gradlew build
```

Отдельного CI/CD-пайплайна (GitHub Actions, GitLab CI и т.п.) в репозитории не обнаружено.

## Структура проекта

Проект состоит из единственного Gradle-модуля `app` (см. `settings.gradle.kts`). Пакет `vk.tech.task`:

```
app/src/main/java/vk/tech/task/
├── App.kt                     # Application-класс, инициализация Dagger-компонента
├── data/
│   └── network/                # Реализация репозитория и работа с Retrofit API
├── domain/
│   ├── mapper/                 # Маппинг сетевых DTO в доменные модели
│   ├── model/                  # Доменные модели (ProductModel)
│   ├── repo/                   # Интерфейс репозитория (NetworkRepo)
│   └── usecase/                # Use case'ы (пагинация, поиск, выбор категории)
├── di/
│   ├── components/              # Dagger-компонент приложения
│   └── modules/                 # Dagger-модули (сеть, репозиторий)
├── ui/
│   ├── MainActivity.kt          # Точка входа, хост навигации Compose
│   ├── nav/                     # Маршруты экранов
│   ├── theme/                   # Material 3 тема, общие компоненты (ErrorScreen)
│   ├── list/                    # Экран списка товаров (Holder/ViewModel/State/Events + components)
│   └── details/                 # Экран деталей товара (Holder/ViewModel/State/Events + components)
└── util/                        # Вспомогательные функции (обработка ошибок корутин)
```

Подробное описание слоёв, пакетов, DI, навигации и потоков данных — в `ARCHITECTURE.md`.