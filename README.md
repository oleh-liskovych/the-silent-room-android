# The Silent Room - Android

Native Android app for The Silent Room messaging application, built with Kotlin and Jetpack Compose.

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Architecture**: MVVM with ViewModels
- **DI**: Koin 4.0.0
- **Networking**: Ktor Client 3.0.3
- **Navigation**: Jetpack Navigation Compose
- **Image Loading**: Coil
- **Biometric**: AndroidX Biometric

## Project Structure

```
app/src/main/java/com/silentroom/android/
├── di/            # Koin dependency injection
├── navigation/    # Navigation graph
└── ui/
    ├── theme/     # Material 3 theme (dark/light)
    ├── auth/      # Sign In / Sign Up screens
    ├── chat/      # Chat list and detail screens
    ├── contacts/  # Contacts and invitations
    └── profile/   # User profile screen
```

## Building

```bash
./gradlew assembleDebug
```

## Dependencies

This app will integrate with the [KMP SDK](https://github.com/oleh-liskovych/the-silent-room-sdk) for shared business logic.
