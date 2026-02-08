# NoGo Dating App

A modern Tinder-like dating application built with the latest Android technologies.

## Features

- **Location-based matching** - Find people near you using GPS location
- **Swipeable card interface** - Swipe right to like, left to pass, up for super like
- **Real-time messaging** - Chat with your matches
- **Modern UI** - Built with Jetpack Compose and Material Design 3
- **Offline support** - Local database with Room
- **Clean Architecture** - MVVM pattern with Repository and UseCase layers

## Tech Stack

- **Kotlin** - 100% Kotlin
- **Jetpack Compose** - Modern declarative UI
- **Hilt** - Dependency injection
- **Room** - Local database
- **Retrofit** - Network requests
- **Navigation Compose** - Type-safe navigation
- **Coil** - Image loading
- **DataStore** - Modern data storage
- **Location Services** - Google Play Services Location
- **Moshi** - JSON parsing
- **Coroutines & Flow** - Reactive programming

## Architecture

The app follows Clean Architecture principles:

```
presentation/ (UI Layer)
├── components/     # Reusable UI components
├── swipe/         # Main swipe screen
├── matches/       # Matches screen
├── chat/          # Chat screen
└── profile/       # Profile screen

data/ (Data Layer)
├── api/           # Network layer
├── database/      # Local storage
├── repository/    # Data repositories
├── model/         # Data models
└── location/      # Location services

di/ (Dependency Injection)
├── DatabaseModule.kt
└── NetworkModule.kt
```

## Getting Started

1. Clone the repository
2. Open in Android Studio
3. Sync Gradle
4. Add your API keys if needed
5. Run on device or emulator

## Permissions Required

- `ACCESS_FINE_LOCATION` - For location-based matching
- `ACCESS_COARSE_LOCATION` - Fallback location
- `INTERNET` - Network requests
- `CAMERA` (optional) - Photo capture
- `READ_EXTERNAL_STORAGE` (optional) - Photo selection

## API

The app is designed to work with a RESTful backend API. Mock data is used for demonstration when API is not available.

## Screenshots

(Screenshots would go here in a real project)

## Contributing

1. Fork the project
2. Create your feature branch
3. Commit your changes
4. Push to the branch
5. Open a Pull Request

## License

This project is for educational purposes.
