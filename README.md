# 🛒 NukkadKart — Hyperlocal City Commerce App

**NukkadKart** is a modern, production-focused Android application built with **Kotlin** and **Jetpack Compose** that connects local neighborhood stores (Kirana, Medical Stores, and Readymade Garments) with nearby customers—featuring a real-time **₹150 Free Delivery** threshold engine and offline-resilient architecture.

---

## 🧠 Architectural Decisions & Engineering Highlights

This project follows **Clean Architecture** principles (`presentation`, `domain`, `data`, `core`) combined with a **Hybrid MVVM + MVI** pattern:

* **Unidirectional Data Flow (UDF):** Screen state is encapsulated in a single immutable `UiState` exposed via `StateFlow` and collected lifecycle-safely using `collectAsStateWithLifecycle()`. One-time UI side effects (Toasts/Navigation) are handled via `SharedFlow` (`replay = 0`) to survive configuration changes safely without duplicate triggers.
* **Compose Recomposition Optimization:**
  * Domain models (`Shop`, `Product`, `CartItem`) are annotated with `@Immutable` to help the Compose compiler skip unnecessary recompositions.
  * `LazyColumn` and `LazyRow` utilize stable `key` and `contentType` parameters to optimize slot reuse during cart quantity updates.
* **Asynchronous Data Layer:** Uses Kotlin Coroutines (`viewModelScope`) with `kotlinx-coroutines-play-services` (`.await()`) to transform Firebase Firestore asynchronous tasks into clean, sequential suspending calls with graceful offline fallback.
* **Gradle Build Performance:** Configured with `org.gradle.caching=true`, `org.gradle.parallel=true`, `org.gradle.configuration-cache=true`, and `android.nonTransitiveRClass=true` to minimize incremental build times.

---

## 📂 Package Structure

```text
com.nukkadkart.app
├── core/
│   ├── network/        # Connectivity monitoring (BroadcastReceiver + Flow)
│   ├── service/        # Foreground Services & Notification Channels
│   └── utils/          # App-wide constants & business thresholds (₹150 rule)
├── data/
│   ├── local/          # Room Database, Entities, DAOs & Schema Migrations
│   ├── remote/         # Firebase Firestore & Auth data sources
│   └── repository/     # Repository pattern implementations
├── domain/
│   ├── model/          # Immutable business models (Shop, Product, CartItem)
│   └── repository/     # Domain repository contracts
└── presentation/
    ├── navigation/     # Compose NavHost, NavController & Type-Safe Routes
    ├── home/           # Catalog UI, Category Filters, ViewModel & MVI UiState
    ├── shop/           # Store detail & product catalog views
    ├── cart/           # Dynamic cart calculation & free-delivery engine
    └── tracking/       # Live rider location tracking UI
```

---

## 🛠 Tech Stack

| Category | Technology |
| :--- | :--- |
| **Language** | Kotlin |
| **UI Toolkit** | Jetpack Compose, Material 3 |
| **Architecture** | Clean Architecture + Hybrid MVVM / MVI |
| **Async & Reactive** | Kotlin Coroutines, `StateFlow`, `SharedFlow` |
| **Image Loading** | Coil (`AsyncImage` with memory & disk caching) |
| **Backend & Cloud** | Firebase Firestore, Firebase Auth |
| **Build System** | Gradle Kotlin DSL, Version Catalog (`libs.versions.toml`) |

---

## 🚀 Upcoming Engineering Milestones
- [ ] **Authentication & Navigation:** Firebase Phone OTP Login + Type-Safe Compose Navigation (`@Serializable` routes).
- [ ] **Offline-First Persistence:** Room Database integration for persistent cart & order history with explicit `Migration(1, 2)`.
- [ ] **Real-Time Rider Tracking:** `ForegroundService` (`foregroundServiceType="location"`), `FusedLocationProviderClient`, and `NotificationChannel` updates.
- [ ] **Network Resilience:** Dynamic `BroadcastReceiver` wrapped in `callbackFlow` for real-time offline banners.

---

## ⚙️ How to Build & Run
1. Clone the repository:
   ```bash
   git clone https://github.com
   ```
2. Open the project in **Android Studio (Ladybug / Meerkat or newer)**.
3. Add your `google-services.json` file inside the `app/` directory from your Firebase Console.
4. Sync Gradle and run on an Android device/emulator (`minSdk 24`).
