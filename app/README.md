# Stocks/ETFs Broking Platform – Android App

## Table of Contents
1. [Project Overview](#project-overview)
2. [Technical Features](#technical-features)
2. [Architecture & Folder Structure](#architecture--folder-structure)
3. [Screens & Features](#screens--features)
4. [API Integration](#api-integration)
5. [State Handling](#state-handling)
6. [Caching](#caching)
7. [Dependency Injection](#dependency-injection)
8. [UI & Design](#ui--design)
9. [Libraries & Tools](#libraries--tools)
10. [How to Run](#how-to-run)
11. [Deliverables](#deliverables)

---

## Project Overview
This Android application is a stocks/ETFs broking platform that allows users to explore market data, track top gainers/losers, and manage personalized watchlists. Built with Kotlin and following modern Android development practices, the app provides a clean, intuitive interface for stock market enthusiasts.

**Main Features:**
- Explore Screen: Displays Top Gainers and Losers sections with stock cards
- Watchlist Screen: Create, view, and manage multiple stock watchlists
- Product Screen: View detailed stock information with price graphs
- View All Screen: Paginated list of stocks.
- Search Functionality: Find stocks by symbol or name
- API caching and offline handling.
- Dependency Injection with Hilt.

**Technical Features:**
- MVVM Architecture with Clean Architecture principles
- Dependency Injection using Hilt
- Caching with expiration for API responses
- Error handling with loading/empty states
- Dark/Light theme support
---


## Architecture
- **Design Pattern**
  The application follows the MVVM (Model-View-ViewModel) pattern with the following components:
  1. Data Layer:
     - Repository pattern for data access
     - Local data source using Room database
     - Remote data source using Retrofit for API calls
  2. Domain Layer:
    - Use cases for business logic
    - Model classes for entities
  3. Presentation Layer:
    - ViewModels for UI logic
    - Composables for UI rendering
    - Navigation with Jetpack Navigation Component

**Package Structure:**
```
├── data/
│   ├── local/          # Room database, DAOs, entities
│   ├── remote/         # API services and DTOs
│   ├── repository/     # Repository implementations
│   └── model/          # Data models and responses
├── domain/
│   ├── model/          # Domain models
│   └── repository/     # Repository interfaces
├── ui/
│   ├── screens/        # Compose screens and ViewModels
│   ├── components/     # Reusable UI components
│   ├── navigation/     # Navigation setup
│   └── theme/          # App theming
└── di/                 # Dependency injection modules
```

## 🛠️ Tech Stack

### Core Technologies
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM + Clean Architecture
- **Dependency Injection**: Hilt

### Libraries & Dependencies
- **Networking**: Retrofit + OkHttp
- **Database**: Room
- **Charts**: Vico (Compose charts)
- **Image Loading**: Coil
- **Navigation**: Navigation Compose
- **Async**: Kotlin Coroutines + Flow
- **JSON**: Gson
- **Logging**: Timber

### API Integration
- **Data Source**: Alpha Vantage API
- **Endpoints Used**:
  - Top Gainers/Losers (`TOP_GAINERS_LOSERS`)
  - Company Overview (`OVERVIEW`)
  - Symbol Search (`SYMBOL_SEARCH`)
  - Time Series Data (`TIME_SERIES_INTRADAY`, `TIME_SERIES_DAILY`, `TIME_SERIES_WEEKLY`)

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog | 2023.1.1 or later
- Android SDK 24 (minimum) to 35 (target)
- Kotlin 1.9.25 or later

### Installation

1. **Clone the repository**
   ```bash
   git clone <your-repo-url>
   cd stockproject
   ```

2. **Open in Android Studio**
  - Open Android Studio
  - Select "Open an existing project"
  - Navigate to the project directory

3. **API Key Setup**
  - Get your free API key from [Alpha Vantage](https://www.alphavantage.co/support/#api-key)
  - Replace the API key in `StockRepositoryImpl.kt`:
   ```kotlin
   private val apiKey = "YOUR_API_KEY_HERE"
   ```

4. **Build and Run**
  - Sync project with Gradle files
  - Run the app on an emulator or physical device

### API Rate Limits
- **Free Tier**: 25 requests per day, 5 requests per minute
- **Paid Tiers**: Higher limits available
- The app implements intelligent caching to minimize API calls

## 📱 App Screens

### 1. Home/Explore Screen
- **Top Gainers**: Grid of best performing stocks
- **Top Losers**: Grid of worst performing stocks
- **Most Active**: Grid of most traded stocks
- **Navigation**: Tap cards to view details, "View All" for complete lists

### 2. Watchlist Screen
- **Multiple Watchlists**: Create and manage different watchlists
- **Empty State**: Helpful message when no watchlists exist
- **Stock Management**: Add/remove stocks from watchlists

### 3. Product Detail Screen
- **Company Information**: Name, sector, industry, market cap
- **Interactive Charts**: Multiple time ranges (1D, 1W, 1M, 3M, 6M, 1Y)
- **Watchlist Integration**: Add/remove from watchlists with visual feedback
- **Real-time Data**: Current price and change indicators

### 4. Search Screen
- **Symbol Search**: Real-time stock symbol lookup
- **Search Results**: Detailed stock information with navigation to details

### 5. View All Screen
- **Paginated Lists**: Efficient loading of large stock lists
- **Category Filtering**: View all gainers, losers, or active stocks
- **Performance Optimized**: Lazy loading implementation

## 🗄️ Database Schema

### Tables
- **stocks**: Stock information with type categorization
- **watchlists**: User-created watchlist names and metadata
- **watchlist_stock_cross_ref**: Many-to-many relationship between watchlists and stocks
- **company_overview**: Cached company fundamental data
- **time_series**: Cached chart data with time range categorization

## 🔧 Configuration

### Build Configuration
- **Compile SDK**: 35
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 35
- **Java Version**: 11

### Proguard
- Configured for release builds
- Preserves API model classes and Room entities

## 🧪 Testing

### Test Structure
- **Unit Tests**: Repository and ViewModel testing
- **Instrumentation Tests**: Database and UI testing
- **Test Coverage**: Core business logic and data layer

### Running Tests
```bash
# Unit tests
./gradlew test

# Instrumentation tests
./gradlew connectedAndroidTest
```

## 🚀 Deployment

### Debug Build
```bash
./gradlew assembleDebug
```

### Release Build
```bash
./gradlew assembleRelease
```

### APK Location
- Debug: `app/build/outputs/apk/debug/`
- Release: `app/build/outputs/apk/release/`

## 📊 Performance Optimizations

### Network Optimization
- **Request Caching**: 5-minute cache duration for API responses
- **Offline Support**: Local database fallback when network unavailable
- **Request Batching**: Efficient API usage within rate limits

### UI Optimization
- **Lazy Loading**: Efficient list rendering with LazyColumn/LazyGrid
- **Image Caching**: Coil for efficient image loading and caching
- **State Management**: Proper Compose state handling for smooth UI

### Memory Management
- **Database Optimization**: Indexed queries and efficient data models
- **Resource Management**: Proper lifecycle-aware components
- **Memory Leaks**: Hilt dependency injection prevents common leaks

## 🔒 Security

### API Security
- API keys should be stored securely (consider using BuildConfig or secure storage)
- Network traffic uses HTTPS
- Input validation for all user inputs

### Data Privacy
- Local data storage only
- No personal information collection
- Transparent data usage

## 🐛 Known Issues & Limitations

### API Limitations
- Free tier has strict rate limits (25 requests/day)
- Some endpoints may have delayed data
- Weekend/holiday data may be limited

### App Limitations
- Requires internet connection for initial data load
- Chart data limited by API availability
- No real-time streaming (polling-based updates)

## 🔄 Future Enhancements

### Planned Features
- **Dark/Light Theme Toggle**: Dynamic theme switching
- **Push Notifications**: Price alerts and watchlist updates
- **Portfolio Tracking**: Investment portfolio management
- **Advanced Charts**: Technical indicators and analysis tools
- **Social Features**: Share watchlists and insights

### Technical Improvements
- **Real-time Data**: WebSocket integration for live updates
- **Advanced Caching**: More sophisticated cache invalidation
- **Offline Mode**: Enhanced offline functionality
- **Performance**: Further optimization for large datasets

## 📄 License

This project is created for educational purposes as part of an Android SDE Intern assignment.


**Built with ❤️ using Kotlin and Jetpack Compose**
