# Stock Platform - Android Application

A comprehensive Android stock trading platform built with Kotlin and Jetpack Compose, featuring real-time stock data, watchlists, and interactive charts.

## 📱 Features

### Core Features
- **Explore Screen**: Top Gainers, Losers, and Most Active stocks with grid card layout
- **Watchlist Management**: Create, manage, and track multiple watchlists
- **Product Details**: Detailed stock information with interactive line charts
- **Stock Search**: Real-time stock symbol search functionality
- **View All**: Paginated view for exploring all stocks in specific categories

### Technical Features
- **Offline Support**: Local caching with Room database
- **Network Optimization**: Smart caching with expiration policies
- **Error Handling**: Comprehensive error states and network connectivity checks
- **Modern UI**: Material Design 3 with Jetpack Compose
- **Dependency Injection**: Hilt for clean architecture
- **Charts**: Interactive stock price charts using Vico library

## 🏗️ Architecture

The application follows **Clean Architecture** principles with MVVM pattern:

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

## 📋 Requirements Met

### Assignment Requirements ✅
- [x] **Kotlin Implementation**: Entire app built with Kotlin
- [x] **Two Main Tabs**: Stocks (Explore) and Watchlist sections
- [x] **Explore Screen**: Top Gainers/Losers with grid card layout
- [x] **Watchlist Screen**: Multiple watchlists with empty state handling
- [x] **Product Screen**: Stock details with line charts and watchlist management
- [x] **Add to Watchlist Popup**: Create new or select existing watchlists
- [x] **View All Screen**: Paginated stock listings
- [x] **API Integration**: Alpha Vantage API with proper error handling
- [x] **Caching**: Room database with expiration policies
- [x] **Dependency Injection**: Hilt implementation
- [x] **Loading/Error States**: Comprehensive state management
- [x] **Clean Architecture**: Well-defined folder structure

### Brownie Points ✅
- [x] **Modern UI**: Material Design 3 with custom theming
- [x] **Network Optimization**: Intelligent caching and lazy loading
- [x] **Additional Features**: Stock search, multiple time ranges for charts

### API Key Management
The API key is securely stored in local.properties and accessed through BuildConfig:
   ```bash
   ALPHA_VANTAGE_API_KEY=your_api_key_here
   ```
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
   - Open the project in Android Studio
   - Replace the API key in `local.properties`:
     
   ```kotlin
   ALPHA_VANTAGE_API_KEY=your_api_key_here
   ```

4. **Build and Run**
   - Sync project with Gradle files
   - Run the app on an emulator or physical device

### API Rate Limits
- **Free Tier**: 25 requests per day, 5 requests per minute
- **Paid Tiers**: Higher limits available
- The app implements intelligent caching to minimize API calls

## 📱 App Videos

### 🌐 Online Mode (API Call)
In this mode, the app fetches **real-time stock data** from the API and updates the UI dynamically.

 
📂 [View on Google Drive](https://drive.google.com/file/d/1oenuxlp_48kSc9QScpjRQ62EI8MLlQIT/view?usp=drive_link)
▶️ [Watch Full Demo (MP4)](videos/online_mode_api_call.mp4) 


### 📦 Offline Mode (Cache)
In this mode, the app loads **cached data** when the network is unavailable, ensuring seamless usability.

 
📂 [View on Google Drive](https://drive.google.com/file/d/13zc4C13YZLPdWq1ldZoPoOJb1HRzv3iK/view?usp=drive_link)
▶️ [Watch Full Demo (MP4)](videos/offline_mode_cache.mp4) 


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

## 📱 App Screenshots

### 🏠 Home/Explore Screen
The main dashboard displaying top gainers, losers, and most active stocks with beautiful card layouts.

<table align="center">
  <tr>
    <td align="center" style="padding:5px;">
      <img src="images/explore_light_1.jpg" width="300" alt="Explore Screen Light Theme"/><br/>
      <sub>Explore Screen (Light Theme)</sub>
    </td>
    <td align="center" style="padding:5px;">
      <img src="images/explore_dark_1.jpg" width="300" alt="Explore Screen Dark Theme"/><br/>
      <sub>Explore Screen (Dark Theme)</sub>
    </td>
  </tr>
</table>




### 📈 Top Gainers
Grid view of best performing stocks with percentage changes and interactive navigation.

<table align="center">
  <tr>
    <td align="center" style="padding:5px;">
      <img src="images/gaineres_light_1.jpg" width="300" alt="Explore Screen Light Theme"/><br/>
      <div style="font-size:14px; font-weight:500;">Explore Screen (Light Theme)</div>
    </td>
    <td align="center" style="padding:5px;">
      <img src="images/gainers_dark_1.jpg" width="300" alt="Explore Screen Dark Theme"/><br/>
      <div style="font-size:14px; font-weight:500;">Explore Screen (Dark Theme)</div>
    </td>
  </tr>
</table>



### 📉 Top Losers
Clean display of worst performing stocks with clear visual indicators.

<table align="center">
  <tr>
    <td align="center" style="padding:5px;">
      <img src="images/losers_light_1.jpg" width="300" alt="Top Losers Light Theme"/><br/>
      <div style="font-size:14px; font-weight:500;">Top Losers (Light Theme)</div>
    </td>
    <td align="center" style="padding:5px;">
      <img src="images/losers_dark_1.jpg" width="300" alt="Top Losers Dark Theme"/><br/>
      <div style="font-size:14px; font-weight:500;">Top Losers (Dark Theme)</div>
    </td>
  </tr>
</table>


### 🔥 Most Active Stocks
Showcase of most traded stocks with volume information and modern UI design.

<table align="center">
  <tr>
    <td align="center" style="padding:5px;">
      <img src="images/active_light_1.jpg" width="300" alt="Most Active Light Theme"/><br/>
      <div style="font-size:14px; font-weight:500;">Most Active (Light Theme)</div>
    </td>
    <td align="center" style="padding:5px;">
      <img src="images/active_stock_1.jpg" width="300" alt="Most Active Stocks"/><br/>
      <div style="font-size:14px; font-weight:500;">Most Active (Dark Theme)</div>
    </td>
  </tr>
</table>


### 📊 Stock Details & Charts
Comprehensive stock information with interactive charts and watchlist management.

<table align="center">
  <tr>
    <td align="center" style="padding:5px;">
      <img src="images/stock_light_1.jpg" width="300" alt="Stock Details Light Theme"/><br/>
      <div style="font-size:14px; font-weight:500;">Stock Details (Light Theme)</div>
    </td>
    <td align="center" style="padding:5px;">
      <img src="images/stock_dark_1.jpg" width="300" alt="Stock Details Dark Theme"/><br/>
      <div style="font-size:14px; font-weight:500;">Stock Details (Dark Theme)</div>
    </td>
  </tr>
</table>

<table align="center">
  <tr>
    <td align="center" style="padding:5px;">
      <img src="images/stock_light_2.jpg" width="300" alt="Stock Charts Light Theme"/><br/>
      <div style="font-size:14px; font-weight:500;">Stock Charts (Light Theme)</div>
    </td>
    <td align="center" style="padding:5px;">
      <img src="images/stock_dark_2.jpg" width="300" alt="Stock Charts Dark Theme"/><br/>
      <div style="font-size:14px; font-weight:500;">Stock Charts (Dark Theme)</div>
    </td>
  </tr>
</table>


### 📋 Watchlist Management
Create and manage multiple watchlists with intuitive UI and seamless stock addition.

<table align="center">
  <tr>
    <td align="center" style="padding:5px;">
      <img src="images/watchlists_light.jpg" width="300" alt="Watchlists Light Theme"/><br/>
      <div style="font-size:14px; font-weight:500;">Watchlists (Light Theme)</div>
    </td>
    <td align="center" style="padding:5px;">
      <img src="images/watchlists_dark.jpg" width="300" alt="Watchlists Dark Theme"/><br/>
      <div style="font-size:14px; font-weight:500;">Watchlists (Dark Theme)</div>
    </td>
  </tr>
</table>

<table align="center">
  <tr>
    <td align="center" style="padding:5px;">
      <img src="images/watchlist_light.jpg" width="300" alt="Watchlist Detail Light Theme"/><br/>
      <div style="font-size:14px; font-weight:500;">Watchlist Detail (Light Theme)</div>
    </td>
    <td align="center" style="padding:5px;">
      <img src="images/watchlist_dark.jpg" width="300" alt="Watchlist Detail Dark Theme"/><br/>
      <div style="font-size:14px; font-weight:500;">Watchlist Detail (Dark Theme)</div>
    </td>
  </tr>
</table>


### ➕ Add to Watchlist Dialog
Smart dialog for adding stocks to existing watchlists or creating new ones.

<table align="center">
  <tr>
    <td align="center" style="padding:5px;">
      <img src="images/watchlist_dialog_light_1.jpg" width="300" alt="Add to Watchlist Light Theme"/><br/>
      <div style="font-size:14px; font-weight:500;">Add to Watchlist (Light Theme)</div>
    </td>
    <td align="center" style="padding:5px;">
      <img src="images/watchlist_dialog_dark.jpg" width="300" alt="Add to Watchlist Dark Theme"/><br/>
      <div style="font-size:14px; font-weight:500;">Add to Watchlist (Dark Theme)</div>
    </td>
  </tr>
</table>

<table align="center">
  <tr>
    <td align="center" style="padding:5px;">
      <img src="images/watchlist_dialog_light_2.jpg" width="300" alt="Watchlist Dialog Options"/><br/>
      <div style="font-size:14px; font-weight:500;">Watchlist Dialog Options</div>
    </td>
  </tr>
</table>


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

## 👥 Contributing

This is an assignment project. For educational purposes, feel free to:
1. Fork the repository
2. Create feature branches
3. Submit pull requests with improvements

## 📞 Support

For questions or issues:
- Create an issue in the repository
- Review the code documentation
- Check the Alpha Vantage API documentation

---

**Built with ❤️ using Kotlin and Jetpack Compose**
