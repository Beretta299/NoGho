# Hilt Dependency Injection Setup

## Overview

The app uses Hilt with KSP (Kotlin Symbol Processing) for dependency injection. The aggregating task is disabled to avoid version conflicts.

## Key Components

### 1. Application Class (`NoGoApplication.kt`)
```kotlin
@HiltAndroidApp
class NoGoApplication : Application()
```
- Annotated with `@HiltAndroidApp` to trigger Hilt's code generation
- Automatically generates the Application Component
- Registered in AndroidManifest.xml

### 2. Dependency Injection Modules

#### AppModule (`di/AppModule.kt`)
- Provides application Context
- Installed in SingletonComponent

#### DatabaseModule (`di/DatabaseModule.kt`)
- Provides Room database
- Provides DataStore for preferences
- Provides DAOs (UserDao, MatchDao, MessageDao)

#### NetworkModule (`di/NetworkModule.kt`)
- Provides Retrofit instance
- Provides API service
- Provides OkHttp client with logging
- Provides Moshi for JSON parsing

#### LocationModule (`di/LocationModule.kt`)
- Provides LocationService with application Context

### 3. Repositories (Auto-injected)

All repositories use `@Inject` constructor annotation:
- `UserRepository` - manages user data
- `MatchRepository` - manages matches and messages

### 4. ViewModels (Auto-injected)

All ViewModels are annotated with `@HiltViewModel`:
- `SwipeViewModel`
- `MatchesViewModel`
- `ChatViewModel`

## Build Configuration

### build.gradle.kts (app level)
```kotlin
plugins {
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

hilt {
    enableAggregatingTask = false  // Disable to avoid version conflicts
}

dependencies {
    implementation(libs.hilt.android)
    implementation(libs.androidx.hilt.navigation.compose)
    ksp(libs.hilt.compiler)  // Use KSP, not KAPT
}
```

### libs.versions.toml
```toml
[versions]
hiltAndroid = "2.51.1"
ksp = "2.0.21-1.0.28"

[libraries]
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hiltAndroid" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-compiler", version.ref = "hiltAndroid" }

[plugins]
hilt-android = { id = "com.google.dagger.hilt.android", version.ref = "hiltAndroid" }
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
```

## Why `enableAggregatingTask = false`?

When using KSP with Hilt, the aggregating task can cause:
- `NoSuchMethodError` from JavaPoet version conflicts
- Build failures with `hiltAggregateDepsDebug` task
- Incompatibility between Hilt Gradle plugin and Hilt library

Disabling it allows Hilt to work directly with KSP-generated code without the intermediate aggregation step.

## How Context is Provided

1. **@HiltAndroidApp** on Application class makes it available
2. **@ApplicationContext** qualifier in module providers
3. **AppModule** explicitly provides Context from Application
4. All classes can inject Context using `@ApplicationContext`

Example:
```kotlin
class LocationService @Inject constructor(
    @ApplicationContext private val context: Context
)
```

## Troubleshooting

If you see "Hilt aggregation" errors:
1. Ensure `enableAggregatingTask = false` is in build.gradle.kts
2. Use KSP (not KAPT) for Hilt compiler
3. Clean and rebuild: `./gradlew clean build`
4. Invalidate caches in Android Studio

## Build Commands

```bash
# Clean build
./gradlew clean assembleDebug

# With stacktrace for errors
./gradlew assembleDebug --stacktrace

# Stop daemon and rebuild
./gradlew --stop && ./gradlew assembleDebug
```

## Success Indicators

When properly configured, you should see:
- ✅ No hiltAggregateDeps errors
- ✅ Hilt components generated in build folder
- ✅ @Inject constructors working
- ✅ ViewModels injected with hiltViewModel()
- ✅ Context available throughout app

