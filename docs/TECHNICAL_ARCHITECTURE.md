# Technical Architecture Documentation

## 🏗️ Architecture Overview

The Stock Platform follows **Clean Architecture** principles with **MVVM (Model-View-ViewModel)** pattern, ensuring separation of concerns, testability, and maintainability.

## 📐 Architecture Layers

### 1. Presentation Layer (UI)
```
ui/
├── screens/           # Compose screens and ViewModels
│   ├── home/         # Main dashboard with top gainers/losers
│   ├── product/      # Stock details with charts
│   ├── watchlist/    # Watchlist management
│   ├── search/       # Stock search functionality
│   ├── viewall/      # Paginated stock listings
│   └── components/   # Reusable UI components
├── navigation/       # Navigation setup
└── theme/           # App theming and styling
```

**Technologies**: Jetpack Compose, Navigation Compose, Material Design 3

### 2. Domain Layer
```
domain/
├── model/           # Domain models (Stock, Watchlist, etc.)
├── repository/      # Repository interfaces
└── usecase/         # Business logic use cases (if implemented)
```

**Responsibilities**: Business logic, domain models, repository contracts

### 3. Data Layer
```
data/
├── local/           # Local data sources
│   ├── database/    # Room database setup
│   ├── dao/         # Data Access Objects
│   └── entity/      # Room entities
├── remote/          # Remote data sources
│   └── ApiService   # Retrofit API interface
├── repository/      # Repository implementations
└── model/           # DTOs and API response models
```

**Technologies**: Room, Retrofit, OkHttp, Gson

### 4. Dependency Injection
```
di/
├── DatabaseModule   # Database dependencies
├── NetworkModule    # Network dependencies
├── RepositoryModule # Repository bindings
└── SystemServiceModule # System services
```

**Technology**: Hilt (Dagger)

## 🔄 Data Flow

### 1. Typical Data Flow
```
UI Screen → ViewModel → Repository → API Service → Remote API
                    ↓
                Database ← DAO ← Entity
```

### 2. Offline-First Strategy
```
Repository checks:
1. Network available? → Fetch from API → Cache in DB → Return data
2. Network unavailable? → Return cached data from DB
3. API error? → Fallback to cached data
```

## 🗄️ Database Architecture

### Room Database Schema
```kotlin
@Database(
    entities = [
        StockEntity::class,
        WatchlistEntity::class,
        WatchlistStockCrossRef::class,
        CompanyOverviewEntity::class,
        TimeSeriesEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class StockDatabase : RoomDatabase()
```

### Entity Relationships
```
WatchlistEntity (1) ←→ (N) WatchlistStockCrossRef (N) ←→ (1) StockEntity
CompanyOverviewEntity (1) ←→ (1) StockEntity
TimeSeriesEntity (N) ←→ (1) StockEntity
```

### Key DAOs
- **StockDao**: CRUD operations for stocks with type filtering
- **WatchlistDao**: Watchlist management with cross-reference handling
- **CompanyOverviewDao**: Company fundamental data caching
- **TimeSeriesDao**: Chart data caching with time range support

## 🌐 Network Architecture

### Retrofit Configuration
```kotlin
interface ApiService {
    @GET("query")
    suspend fun getTopGainersLosers(@Query("apikey") apiKey: String): TopGainersLosersResponse
    
    @GET("query") 
    suspend fun searchStocks(@Query("keywords") keywords: String, @Query("apikey") apiKey: String): StockSearchResponse
    
    @GET("query")
    suspend fun getCompanyOverview(@Query("symbol") symbol: String, @Query("apikey") apiKey: String): CompanyOverviewResponse
    
    @GET("query")
    suspend fun getTimeSeries(@Query("function") function: String, @Query("symbol") symbol: String, @Query("apikey") apiKey: String, @Query("interval") interval: String? = null): TimeSeriesResponse
}
```

### Network Error Handling
```kotlin
sealed class Resource<T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error<T>(val message: String) : Resource<T>()
    data class Loading<T>(val data: T? = null) : Resource<T>()
}
```

## 🎨 UI Architecture

### Compose Screen Structure
```kotlin
@Composable
fun ProductScreen(
    symbol: String,
    navController: NavController,
    viewModel: ProductViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(symbol) {
        viewModel.loadStockData(symbol)
    }
    
    when (uiState) {
        is ProductUiState.Loading -> LoadingState()
        is ProductUiState.Success -> SuccessContent(uiState.data)
        is ProductUiState.Error -> ErrorState(uiState.message)
    }
}
```

### ViewModel Pattern
```kotlin
@HiltViewModel
class ProductViewModel @Inject constructor(
    private val repository: StockRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ProductUiState.Loading)
    val uiState: StateFlow<ProductUiState> = _uiState.asStateFlow()
    
    fun loadStockData(symbol: String) {
        viewModelScope.launch {
            _uiState.value = ProductUiState.Loading
            
            try {
                val companyOverview = repository.getCompanyOverview(symbol)
                val timeSeries = repository.getTimeSeries(symbol, TimeRange.ONE_DAY)
                
                _uiState.value = ProductUiState.Success(
                    companyOverview = companyOverview,
                    timeSeries = timeSeries
                )
            } catch (e: Exception) {
                _uiState.value = ProductUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}
```

## 🔧 Dependency Injection Architecture

### Hilt Modules

#### 1. Database Module
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideStockDatabase(@ApplicationContext context: Context): StockDatabase {
        return Room.databaseBuilder(
            context,
            StockDatabase::class.java,
            "stock_database"
        ).build()
    }
    
    @Provides
    fun provideStockDao(database: StockDatabase): StockDao = database.stockDao()
    
    @Provides
    fun provideWatchlistDao(database: StockDatabase): WatchlistDao = database.watchlistDao()
}
```

#### 2. Network Module
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    
    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://www.alphavantage.co/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService = retrofit.create(ApiService::class.java)
}
```

#### 3. Repository Module
```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    
    @Binds
    abstract fun bindStockRepository(
        stockRepositoryImpl: StockRepositoryImpl
    ): StockRepository
}
```

## 📱 Navigation Architecture

### Navigation Graph
```kotlin
@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "main"
    ) {
        composable("main") {
            HomeScreen(navController = navController)
        }
        
        composable(
            route = "product/{symbol}",
            arguments = listOf(navArgument("symbol") { type = NavType.StringType })
        ) { backStackEntry ->
            val symbol = backStackEntry.arguments?.getString("symbol") ?: ""
            ProductScreen(symbol = symbol, navController = navController)
        }
        
        composable(
            route = "viewAll/{section}",
            arguments = listOf(navArgument("section") { type = NavType.StringType })
        ) { backStackEntry ->
            val section = backStackEntry.arguments?.getString("section") ?: ""
            ViewAllScreen(section = section, navController = navController)
        }
        
        composable("watchlist/{watchlistId}") { backStackEntry ->
            val watchlistId = backStackEntry.arguments?.getString("watchlistId")?.toLongOrNull() ?: 0L
            WatchlistDetailScreen(watchlistId = watchlistId, navController = navController)
        }
        
        composable("search") {
            SearchScreen(navController = navController)
        }
    }
}
```

## 🎯 State Management

### UI State Pattern
```kotlin
sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(
        val topGainers: List<Stock>,
        val topLosers: List<Stock>,
        val mostActive: List<Stock>
    ) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}
```

### Flow-based Data Streams
```kotlin
class HomeViewModel @Inject constructor(
    private val repository: StockRepository
) : ViewModel() {
    
    val topGainers: StateFlow<List<Stock>> = repository.getTopGainers()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}
```

## 🔄 Reactive Programming

### Kotlin Coroutines & Flow
```kotlin
// Repository layer - reactive data streams
override fun getTopGainers(): Flow<List<Stock>> {
    return stockDao.getStocksByType("gainer").map { entities ->
        entities.map { it.toStock() }
    }
}

// ViewModel layer - state management
private val _refreshing = MutableStateFlow(false)
val refreshing: StateFlow<Boolean> = _refreshing.asStateFlow()

fun refreshData() {
    viewModelScope.launch {
        _refreshing.value = true
        try {
            repository.refreshTopGainersLosers()
        } catch (e: Exception) {
            // Handle error
        } finally {
            _refreshing.value = false
        }
    }
}
```

## 🧪 Testing Architecture

### Test Structure
```
test/
├── unit/
│   ├── repository/    # Repository unit tests
│   ├── viewmodel/     # ViewModel unit tests
│   └── util/          # Utility function tests
└── androidTest/
    ├── database/      # Room database tests
    ├── ui/            # Compose UI tests
    └── integration/   # Integration tests
```

### Testing Dependencies
```kotlin
// Unit testing
testImplementation("junit:junit:4.13.2")
testImplementation("org.mockito:mockito-core:4.6.1")
testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.6.4")

// Android testing
androidTestImplementation("androidx.test.ext:junit:1.1.5")
androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
androidTestImplementation("androidx.compose.ui:ui-test-junit4:$compose_version")
```

## 🚀 Performance Optimizations

### 1. Database Optimizations
```kotlin
@Entity(
    tableName = "stocks",
    indices = [
        Index(value = ["symbol"], unique = true),
        Index(value = ["type"])
    ]
)
data class StockEntity(...)
```

### 2. Network Optimizations
- Request caching with 5-minute expiration
- Offline-first data strategy
- Intelligent network availability checking

### 3. UI Optimizations
- Lazy loading with LazyColumn/LazyGrid
- Proper Compose key usage for list items
- State hoisting for reusable components

## 🔒 Security Considerations

### 1. API Security
```kotlin
// API key should be moved to BuildConfig or secure storage
private val apiKey = BuildConfig.ALPHA_VANTAGE_API_KEY
```

### 2. Network Security
```xml
<!-- Network security config -->
<application
    android:networkSecurityConfig="@xml/network_security_config">
```

### 3. Data Validation
```kotlin
fun String.toDoubleOrZero(): Double = this.toDoubleOrNull() ?: 0.0
fun String.toLongOrZero(): Long = this.toLongOrNull() ?: 0L
```

## 📊 Monitoring & Logging

### Timber Integration
```kotlin
@HiltAndroidApp
class StockPlatformApp : Application() {
    override fun onCreate() {
        super.onCreate()
        
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }
}
```

### Performance Monitoring
```kotlin
// Track API response times
val startTime = System.currentTimeMillis()
val response = apiService.getData()
val duration = System.currentTimeMillis() - startTime
Timber.tag("Performance").d("API call took ${duration}ms")
```

## 🔧 Build Configuration

### Gradle Configuration
```kotlin
android {
    compileSdk = 35
    
    defaultConfig {
        minSdk = 24
        targetSdk = 35
        
        buildConfigField("String", "ALPHA_VANTAGE_API_KEY", "\"${project.findProperty("ALPHA_VANTAGE_API_KEY") ?: ""}\"")
    }
    
    buildFeatures {
        compose = true
        buildConfig = true
    }
    
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.15"
    }
}
```

This architecture provides a scalable, maintainable, and testable foundation for the Stock Platform application, following Android development best practices and modern architectural patterns.
