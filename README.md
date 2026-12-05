# 🌦️ WeatherApp (Jetpack Compose + Hilt)

A modern Android weather application built with **Kotlin**, **Jetpack Compose**, and **Dagger Hilt**. It integrates the **OpenWeatherMap API** to display real-time weather conditions, a 5-day forecast, and a dynamic UI gradient that adapts to current weather conditions.

---

## 🏗️ App Architecture

This project follows **Google's Official App Architecture** combined with **Clean Architecture principles** and **MVVM (Model-View-ViewModel)** with Unidirectional Data Flow (UDF):

```text
┌───────────────────────────────────────────────────────────────┐
│                         UI Layer                              │
│  WeatherScreen (Compose) ◄──── StateFlow ──── WeatherViewModel│
└───────────────────────────────────────────────────────────────┘
                               │
                               ▼ Calls Interface
┌─────────────────────────────────────────────────────────────┐
│                       Domain Layer                          │
│     WeatherRepository (Interface) & Clean Domain Models     │
└─────────────────────────────────────────────────────────────┘
                               ▲
                               │ Implements & Maps DTOs
┌─────────────────────────────────────────────────────────────┐
│                        Data Layer                           │
│  WeatherRepositoryImpl ────► WeatherApiService (Retrofit)   │
└─────────────────────────────────────────────────────────────┘
```

### Key Architectural Highlights
* **Unidirectional Data Flow (UDF):** Events flow down from the UI to the `WeatherViewModel`, while immutable UI states (`Loading`, `Success`, `Error`) flow up via Kotlin `StateFlow`.
* **Separation of Concerns:** Network DTOs (`WeatherResponseDto`) are isolated in the `data` layer and mapped into clean UI-ready models (`WeatherInfo`) before reaching the UI.
* **Dependency Inversion:** `WeatherViewModel` depends on the `WeatherRepository` interface rather than a concrete implementation, making it easy to swap real network calls with fake repositories during unit testing.
* **Dependency Injection:** **Dagger Hilt** manages singleton instances of `OkHttpClient`, `Retrofit`, and `WeatherRepository` across the application lifecycle.

---

## 📂 Project Structure

```text
app/src/main/java/com/example/weatherapp/
│
├── data/
│   ├── remote/
│   │   ├── WeatherApiService.kt     # Retrofit HTTP endpoint definitions
│   │   └── WeatherResponseDto.kt    # Raw JSON response models
│   └── repository/
│       └── WeatherRepositoryImpl.kt # Fetches remote data & maps DTOs to Domain models
│
├── di/
│   └── AppModule.kt                 # Hilt modules (@Provides for Retrofit, @Binds for Repository)
│
├── domain/
│   ├── model/
│   │   └── WeatherInfo.kt           # Clean, UI-ready data classes & condition enums
│   └── repository/
│       └── WeatherRepository.kt     # Repository contract/interface
│
├── ui/
│   ├── screens/
│   │   └── WeatherScreen.kt                # Jetpack Compose UI & state rendering
│   ├── theme/
│   │   └── WeatherDynamicBackground.kt     # Color gradient mappings per weather condition
│   └── WeatherViewModel.kt                 # State holder managing Coroutines & StateFlow
│
├── MainActivity.kt                  # Single-activity entry point (@AndroidEntryPoint)
└── WeatherApplication.kt            # Application class initializing Hilt (@HiltAndroidApp)
```

---

## 🛠️ Tech Stack
* **Language:** Kotlin 2.2+
* **UI Toolkit:** Jetpack Compose (Material 3)
* **Architecture:** MVVM + Clean Architecture + UDF
* **Dependency Injection:** Dagger Hilt (with KSP)
* **Asynchronous Work:** Kotlin Coroutines & StateFlow
* **Networking:** Retrofit 2, OkHttp Logging Interceptor, Gson
* **Image Loading:** Coil Compose

---

## 🚀 Setup Instructions
1. Obtain an API key from [OpenWeatherMap](https://openweathermap.org).
2. Open `di/AppModule.kt` and replace `"YOUR_OPENWEATHERMAP_API_KEY"` with your active API key.
3. Sync Gradle and run the app on an Android device or emulator (API 26+).