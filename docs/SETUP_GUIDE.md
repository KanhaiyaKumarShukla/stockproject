# Setup and Installation Guide

## 🚀 Quick Start

### Prerequisites
- **Android Studio**: Hedgehog | 2023.1.1 or later
- **JDK**: 11 or higher
- **Android SDK**: API 24 (minimum) to API 35 (target)
- **Kotlin**: 1.9.25 or later

## 📥 Installation Steps

### 1. Clone the Repository
```bash
git clone <your-repository-url>
cd stockproject
```

### 2. Open in Android Studio
1. Launch Android Studio
2. Select "Open an existing project"
3. Navigate to the `stockproject` directory
4. Click "OK" to open the project

### 3. API Key Configuration

#### Get Alpha Vantage API Key
1. Visit [Alpha Vantage](https://www.alphavantage.co/support/#api-key)
2. Sign up for a free account
3. Copy your API key

#### Configure API Key
**Option 1: Direct Configuration (Quick Setup)**
```kotlin
// File: app/src/main/java/com/example/stockplatform/data/repository/StockRepositoryImpl.kt
// Line 54: Replace the API key
private val apiKey = "YOUR_API_KEY_HERE"
```

**Option 2: Secure Configuration (Recommended)**
1. Create `gradle.properties` in project root (if not exists)
2. Add your API key:
```properties
ALPHA_VANTAGE_API_KEY=YOUR_API_KEY_HERE
```
3. Update `build.gradle.kts`:
```kotlin
android {
    defaultConfig {
        buildConfigField("String", "ALPHA_VANTAGE_API_KEY", "\"${project.findProperty("ALPHA_VANTAGE_API_KEY") ?: ""}\"")
    }
    buildFeatures {
        buildConfig = true
    }
}
```
4. Use in code:
```kotlin
private val apiKey = BuildConfig.ALPHA_VANTAGE_API_KEY
```

### 4. Sync and Build
1. Click "Sync Project with Gradle Files" in Android Studio
2. Wait for sync to complete
3. Build the project: `Build > Make Project`

### 5. Run the Application
1. Connect an Android device or start an emulator
2. Click the "Run" button or press `Shift + F10`
3. Select your target device
4. Wait for the app to install and launch

## 🔧 Development Setup

### IDE Configuration

#### Android Studio Settings
1. **Kotlin Plugin**: Ensure latest Kotlin plugin is installed
2. **Compose Plugin**: Enable Jetpack Compose support
3. **Code Style**: Import Android code style settings

#### Recommended Plugins
- **Hilt Navigation Compose**: For dependency injection
- **Room**: Database inspection tools
- **Network Inspector**: For API debugging

### Build Variants
```kotlin
// Debug build (default)
./gradlew assembleDebug

// Release build
./gradlew assembleRelease
```

### Environment Variables
```bash
# Set JAVA_HOME (if needed)
export JAVA_HOME=/path/to/java11

# Set ANDROID_HOME
export ANDROID_HOME=/path/to/android/sdk
```

## 🧪 Testing Setup

### Run Unit Tests
```bash
./gradlew test
```

### Run Instrumentation Tests
```bash
./gradlew connectedAndroidTest
```

### Test Coverage
```bash
./gradlew jacocoTestReport
```

## 📱 Device Requirements

### Minimum Requirements
- **Android Version**: 7.0 (API 24)
- **RAM**: 2GB minimum, 4GB recommended
- **Storage**: 100MB free space
- **Network**: Internet connection required for initial data load

### Recommended Specifications
- **Android Version**: 10.0 (API 29) or higher
- **RAM**: 4GB or more
- **Storage**: 500MB free space
- **Network**: Wi-Fi or 4G/5G connection

## 🔍 Troubleshooting

### Common Issues

#### 1. Gradle Sync Failed
**Problem**: Gradle sync fails with dependency resolution errors
**Solution**:
```bash
# Clean and rebuild
./gradlew clean
./gradlew build

# Clear Gradle cache
rm -rf ~/.gradle/caches/
```

#### 2. API Key Issues
**Problem**: API calls return 401 Unauthorized
**Solutions**:
- Verify API key is correctly set
- Check API key has not expired
- Ensure no extra spaces in API key string

#### 3. Database Issues
**Problem**: Room database crashes or migration errors
**Solution**:
```bash
# Clear app data
adb shell pm clear com.example.stockplatform

# Or uninstall and reinstall
adb uninstall com.example.stockplatform
```

#### 4. Network Issues
**Problem**: API calls fail with network errors
**Solutions**:
- Check internet connection
- Verify Alpha Vantage API is accessible
- Check if behind corporate firewall

#### 5. Compose Issues
**Problem**: UI rendering issues or compilation errors
**Solution**:
```bash
# Invalidate caches and restart
# In Android Studio: File > Invalidate Caches and Restart
```

### Debug Configuration

#### Enable Logging
```kotlin
// In StockPlatformApp.kt
if (BuildConfig.DEBUG) {
    Timber.plant(Timber.DebugTree())
}
```

#### Network Debugging
```kotlin
// Add to NetworkModule.kt
@Provides
@Singleton
fun provideOkHttpClient(): OkHttpClient {
    return OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) 
                HttpLoggingInterceptor.Level.BODY 
            else 
                HttpLoggingInterceptor.Level.NONE
        })
        .build()
}
```

## 🏗️ Project Structure

### Key Directories
```
stockproject/
├── app/
│   ├── src/main/java/com/example/stockplatform/
│   │   ├── data/           # Data layer
│   │   ├── domain/         # Domain layer  
│   │   ├── ui/             # UI layer
│   │   ├── di/             # Dependency injection
│   │   └── utils/          # Utility classes
│   ├── src/main/res/       # Resources
│   └── build.gradle.kts    # App-level build config
├── docs/                   # Documentation
├── build.gradle.kts        # Project-level build config
└── gradle.properties       # Gradle properties
```

### Important Files
- `MainActivity.kt`: Entry point
- `StockPlatformApp.kt`: Application class with Hilt
- `NavGraph.kt`: Navigation configuration
- `StockRepositoryImpl.kt`: Main data repository
- `build.gradle.kts`: Dependencies and build configuration

## 🔐 Security Setup

### API Key Security
```kotlin
// DON'T: Hardcode in source code
private val apiKey = "B2DEOYJ68VWNBEK6"

// DO: Use BuildConfig or secure storage
private val apiKey = BuildConfig.ALPHA_VANTAGE_API_KEY
```

### ProGuard Configuration
```proguard
# Add to proguard-rules.pro
-keep class com.example.stockplatform.data.model.** { *; }
-keep class com.example.stockplatform.data.local.entity.** { *; }
```

## 📊 Performance Optimization

### Build Performance
```kotlin
// In gradle.properties
org.gradle.jvmargs=-Xmx4g -XX:MaxPermSize=512m -XX:+HeapDumpOnOutOfMemoryError -Dfile.encoding=UTF-8
org.gradle.parallel=true
org.gradle.caching=true
org.gradle.configureondemand=true
```

### Runtime Performance
- Enable R8 code shrinking for release builds
- Use appropriate image sizes and formats
- Implement proper list recycling with LazyColumn

## 🚀 Deployment

### Debug APK
```bash
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

### Release APK
```bash
./gradlew assembleRelease
# Output: app/build/outputs/apk/release/app-release.apk
```

### Signing Configuration
```kotlin
// In app/build.gradle.kts
android {
    signingConfigs {
        create("release") {
            keyAlias = "your-key-alias"
            keyPassword = "your-key-password"
            storeFile = file("path/to/keystore.jks")
            storePassword = "your-store-password"
        }
    }
    
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
        }
    }
}
```

## 📋 Verification Checklist

### Before First Run
- [ ] Android Studio installed and updated
- [ ] Project synced successfully
- [ ] API key configured
- [ ] Device/emulator ready
- [ ] Internet connection available

### After Setup
- [ ] App launches without crashes
- [ ] Home screen loads with stock data
- [ ] Navigation between screens works
- [ ] Search functionality works
- [ ] Watchlist creation works
- [ ] Charts display correctly

## 🆘 Getting Help

### Resources
- **Android Documentation**: [developer.android.com](https://developer.android.com)
- **Jetpack Compose**: [developer.android.com/jetpack/compose](https://developer.android.com/jetpack/compose)
- **Alpha Vantage API**: [alphavantage.co/documentation](https://www.alphavantage.co/documentation/)
- **Hilt Documentation**: [dagger.dev/hilt](https://dagger.dev/hilt/)

### Support Channels
- Check existing GitHub issues
- Review API documentation
- Android Studio built-in help and tutorials
- Stack Overflow for specific technical questions

## 🔄 Updates and Maintenance

### Keeping Dependencies Updated
```bash
# Check for dependency updates
./gradlew dependencyUpdates

# Update Gradle wrapper
./gradlew wrapper --gradle-version=8.4
```

### Regular Maintenance
- Update API keys before expiration
- Monitor API usage and limits
- Update dependencies quarterly
- Test on latest Android versions
- Review and update ProGuard rules

This setup guide should get you up and running with the Stock Platform application quickly and efficiently.
