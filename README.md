# Crypto Viewer

Crypto Viewer is a modern, native Android application designed to track real-time cryptocurrency data. Built with the latest Android development practices, this app provides a seamless and reactive user experience for monitoring the crypto market.

## Demo / Media

|                      Home Screen                      |                        Coin Details                        |                  Search Functionality                   |
|:-----------------------------------------------------:|:----------------------------------------------------------:|:-------------------------------------------------------:|
| ![Home Screen](.github/assets/CryptoViewerHome.gif) | ![Details Screen](.github/assets/CryptoViewerDetail.gif) | ![Search Flow](.github/assets/CryptoViewerSearch.gif) |


## Key Features

- **Live Market Data:** View top cryptocurrencies ranked by market cap with real-time price updates.
- **Advanced Search:** Quickly find any coin by name or symbol using the integrated search engine.
- **Detailed Analytics:** In-depth view for each coin, including price charts (Sparklines), market statistics, and descriptions.
- **Modern UI/UX:** Fully responsive design built with Material Design 3, featuring a native light/dark theme that respects system settings.
- **Seamless Data Loading:** Implementation of "Pull-to-Refresh" and shimmer loading states for a polished feel.

## Tech Stack & Architecture

This project follows the **Clean Architecture** principles and the **MVVM (Model-View-ViewModel)** design pattern to ensure a scalable, maintainable, and testable codebase.

- **Language:** [Kotlin](https://kotlinlang.org/) - 100% Type-safe and modern.
- **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose) with **Material Design 3**.
    - **State Hoisting:** Implemented to cleanly separate UI logic from business logic, enabling easy previewing and testing.
- **Asynchronous Streams:** 
    - **Coroutines:** For non-blocking background operations.
    - **StateFlow:** Reactive state management using `collectAsState` to keep the UI in sync with the data layer.
- **Networking:** [Retrofit 2](https://square.github.io/retrofit/) & [OkHttp](https://square.github.io/okhttp/) for robust API consumption and logging.
- **Image Loading:** [Coil](https://coil-kt.github.io/coil/) for efficient, lifecycle-aware image fetching.
- **Navigation:** [Jetpack Navigation Compose](https://developer.android.com/jetpack/compose/navigation) for type-safe screen transitions.
- **Build System:** Gradle (Kotlin DSL) with centralized dependency management.

## API Integration & Security

The app consumes the **CoinGecko API** to fetch market data. 

### Security Best Practices:
To prevent sensitive information from being exposed in public version control, this project uses a secure API key injection strategy:
1. **Local Storage:** API keys are stored in a non-tracked `local.properties` file.
2. **Build Injection:** The key is read during the Gradle build process and injected into the app via `BuildConfig`.
3. **Code Safety:** No hardcoded keys exist in the source code, ensuring the repository remains safe for public viewing.

## How to Run the Project

Follow these steps to get the project running on your local machine:

1. **Clone the repository:**
   ```bash
   git clone https://github.com/DangHoangThanh/CryptoViewer.git
   ```

2. **Get a CoinGecko API Key:**
   - Sign up for a free demo account at [CoinGecko Developer Dashboard](https://www.coingecko.com/en/api).
   - Generate your Demo API Key.

3. **Configure your API Key:**
   - Open the project in Android Studio.
   - Locate (or create) the `local.properties` file in the root directory.
   - Add the following line, replacing `YOUR_API_KEY` with your actual key:
     ```properties
     COINGECKO_API_KEY="YOUR_API_KEY"
     ```

4. **Build & Run:**
   - Sync the project with Gradle files.
   - Select your emulator or physical device.
   - Click **Run**.

---

*Developed with care as a portfolio project to demonstrate modern Android development expertise.*
