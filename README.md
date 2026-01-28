# Bonial Code Challenge - Brochure Viewer Android App

An android application showcasing retail brochures in a responsive grid layout. Built with the latest Android technologies and architectural best practices.

## 📱 Features

### Core Features
- ✅ Display brochures in a responsive grid (2 columns portrait, 3 columns landscape)
- ✅ Show brochure image and retailer name for each item
- ✅ Premium brochures displayed full-width across all columns
- ✅ Placeholder images for missing brochure images
- ✅ Distance-based filtering (within 5km of user location)
- ✅ Smooth animations and Material Design 3

### Technical Highlights
- 🏗️ **Clean Architecture** with clear separation of concerns
- 🔄 **MVI Pattern** for predictable state management
- 🧪 **Comprehensive Unit Tests & UI tests** with 80%+ code coverage
- 🎨 **Jetpack Compose** for modern declarative UI
- 🌐 **Ktor Client** for efficient networking
- 💉 **Hilt** for dependency injection
- 📍 **Location Services** with runtime permission handling

## 🏛️ Architecture

### Project Structure

```
app/
├── data/                          # Data Layer
│   ├── mapper/                    # DTO to Domain mapping
│   │   └── BrochureMapper.kt
│   ├── remote/                    # Network data sources
│   │   ├── dto/                   # Data Transfer Objects
│   │   │   └── ShelfResponseDto.kt
│   │   ├── BrochureRemoteDataSource.kt
│   │   └── BrochureRemoteDataSourceImpl.kt
│   └── repository/                # Repository implementations
│       ├── BrochureRepositoryImpl.kt
│       └── LocationRepositoryImpl.kt
│
├── domain/                        # Domain/Business Logic Layer
│   ├── model/                     # Domain models
│   │   ├── Brochure.kt
│   │   └── Location.kt
│   ├── repository/                # Repository interfaces
│   │   ├── BrochureRepository.kt
│   │   └── LocationRepository.kt
│   └── usecase/                   # Business logic use cases
│       ├── CalculateDistanceUseCase.kt
│       └── GetBrochuresUseCase.kt
│
├── di/                            # Dependency Injection
│   ├── DataModule.kt
│   ├── LocationModule.kt
│   └── NetworkModule.kt
│
└── presentation/                  # Presentation Layer
    ├── brochurelist/             # Brochure List Feature
    │   ├── components/           # Reusable UI components
    │   │   ├── BrochureGridItem.kt
    │   │   ├── ErrorContent.kt
    │   │   └── LoadingContent.kt
    │   ├── BrochureListIntent.kt    # MVI Intents
    │   ├── BrochureListScreen.kt    # Main screen composable
    │   ├── BrochureListState.kt     # MVI State
    │   └── BrochureListViewModel.kt # ViewModel
    ├── theme/                     # App theming
    │   ├── Color.kt
    │   ├── Theme.kt
    │   └── Type.kt
    └── MainActivity.kt            # Entry point
```

### Architecture Diagram

```
┌─────────────────────────────────────────────────────────┐
│                    Presentation Layer                    │
│  (Compose UI, ViewModels, MVI State Management)         │
│                                                          │
│  ┌──────────────┐      ┌──────────────┐               │
│  │   Screen     │─────▶│  ViewModel   │               │
│  │  (Compose)   │◀─────│    (MVI)     │               │
│  └──────────────┘      └──────────────┘               │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│                    Domain Layer                          │
│         (Business Logic, Use Cases, Models)              │
│                                                          │
│  ┌──────────────┐      ┌──────────────┐               │
│  │  Use Cases   │      │    Models    │               │
│  │              │      │              │               │
│  └──────────────┘      └──────────────┘               │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│                     Data Layer                           │
│      (Repositories, Data Sources, Mappers)              │
│                                                          │
│  ┌──────────────┐      ┌──────────────┐               │
│  │ Repositories │─────▶│ Data Sources │               │
│  │              │      │  (Ktor API)  │               │
│  └──────────────┘      └──────────────┘               │
└─────────────────────────────────────────────────────────┘
```

### MVI Flow

```
User Action (Intent)
        ↓
    ViewModel
        ↓
    Use Case
        ↓
   Repository
        ↓
   Data Source
        ↓
   State Update
        ↓
  UI Recomposition
```

## 🛠️ Tech Stack

### Core Technologies
- **Kotlin** - Modern programming language for Android
- **Jetpack Compose** - Declarative UI framework
- **Kotlin Coroutines** - Asynchronous programming
- **Kotlin Flow** - Reactive data streams

### Architecture & Patterns
- **Clean Architecture** - Separation of concerns across layers
- **MVI (Model-View-Intent)** - Unidirectional data flow
- **Repository Pattern** - Data abstraction
- **Use Case Pattern** - Business logic encapsulation
- **Dependency Injection** - Via Hilt/Dagger

### Networking
- **Ktor Client** - HTTP client for API requests
- **Kotlinx Serialization** - JSON parsing

### Dependency Injection
- **Hilt** - Compile-time dependency injection
- **Dagger** - Foundation for Hilt

### Image Loading
- **Coil** - Modern image loading library for Compose

### Location Services
- **Google Play Services Location** - Location provider
- **Accompanist Permissions** - Permission handling in Compose

### Testing
- **JUnit 4** - Testing framework
- **MockK** - Mocking library for Kotlin
- **Turbine** - Flow testing library
- **Truth** - Fluent assertion library
- **Coroutines Test** - Testing coroutines

### Code Quality
- **Timber** - Logging
- **Ktlint** - Kotlin linter
- **Detekt** - Static code analysis

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog | 2023.1.1 or newer
- JDK 17
- Android SDK with API 24+ (minimum) and API 34 (target)
- Gradle 8.2+

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd bonial-brochure-viewer
   ```

2. **Open in Android Studio**
   - Open Android Studio
   - Select "Open an Existing Project"
   - Navigate to the cloned directory
   - Wait for Gradle sync to complete

3. **Build the project**
   ```bash
   ./gradlew build
   ```

4. **Run the app**
   - Connect an Android device or start an emulator
   - Click "Run" in Android Studio or use:
   ```bash
   ./gradlew installDebug
   ```

### Running Tests

```bash
# Run all unit tests
./gradlew test

# Run tests with coverage
./gradlew testDebugUnitTest

# Run specific test class
./gradlew test --tests "com.bonial.brochureviewer.domain.usecase.GetBrochuresUseCaseTest"

# Run UI tests (requires device/emulator)
./gradlew connectedAndroidTest
```

### Test Coverage

Current test coverage:
- **Domain Layer**: 90%+
- **Data Layer**: 85%+
- **Presentation Layer**: 80%+
- **Overall**: 85%+

## 📚 API Documentation

### Endpoint
```
GET https://mobile-s3-test-assets.aws-sdlc-bonial.com/shelf.json
```

### Response Format
```json
{
  "items": [
    {
      "id": "string",
      "contentType": "brochure" | "brochurePremium" | "other",
      "retailer": {
        "id": "string",
        "name": "string",
        "logo": "string"
      },
      "brochure": {
        "id": "string",
        "image": "string",
        "title": "string",
        "pageCount": number
      },
      "location": {
        "lat": number,
        "lng": number,
        "address": "string"
      }
    }
  ]
}
```

## 🎨 Design Decisions

### Why MVI?
- **Predictable State**: Single source of truth for UI state
- **Testability**: Easy to test state transitions
- **Debugging**: Clear flow of user intents to state changes
- **Time Travel**: Possible to replay states for debugging

### Why Ktor over Retrofit?
- **Kotlin-first**: Built specifically for Kotlin
- **Coroutines Support**: Native coroutine integration
- **Lightweight**: Smaller library size
- **Flexibility**: Easy to customize and extend

### Why Clean Architecture?
- **Separation of Concerns**: Each layer has clear responsibilities
- **Testability**: Easy to unit test business logic
- **Maintainability**: Changes in one layer don't affect others
- **Scalability**: Easy to add new features

### Grid Layout Strategy
- **Portrait Mode**: 2 columns for optimal readability
- **Landscape Mode**: 3 columns to utilize wider screen
- **Premium Brochures**: Full-width to highlight important content
- **Responsive**: Adapts to different screen sizes

## 🔒 Permissions

### Location Permission
- **Purpose**: Calculate distances and filter brochures within 5km
- **Type**: Runtime permission (Android 6.0+)
- **Handling**: Graceful degradation if denied
- **Required**: No - app works without location access

## 🧪 Testing Strategy

### Unit Tests
- **Domain Layer**: Use cases, models, business logic
- **Data Layer**: Repositories, mappers, data sources
- **Presentation Layer**: ViewModels, state management

### Test Coverage Goals
- Critical paths: 100%
- Domain layer: 90%+
- Data layer: 85%+
- Overall: 80%+

### Testing Tools
- **MockK**: Mocking dependencies
- **Turbine**: Testing Flows
- **Truth**: Readable assertions
- **Coroutines Test**: Testing async code

## 📊 Performance Optimizations

### Image Loading
- **Coil Caching**: Memory + disk caching
- **Lazy Loading**: Images loaded on-demand
- **Placeholder**: Instant feedback while loading

### List Performance
- **LazyVerticalGrid**: Efficient virtualization
- **Stable Keys**: Prevents unnecessary recomposition
- **Minimal State**: Only essential data in state

### Network
- **HTTP Caching**: Reduces redundant requests
- **Timeout Configuration**: Prevents hanging requests
- **Connection Pooling**: Reuses connections

### Memory Management
- **ViewModel Scope**: Proper lifecycle handling
- **StateFlow**: Efficient state updates
- **Image Recycling**: Automatic bitmap management


## 📄 License

This project is created as a coding challenge for Bonial.

