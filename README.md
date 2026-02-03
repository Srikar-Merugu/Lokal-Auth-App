# LOKAL Auth App

A simple, production-quality Android application demonstrating Email + OTP authentication using local logic, Jetpack Compose, and Clean Architecture principles.

## Features
- **Email Entry**: Validate and accept email.
- **Email OTP**: Sends **REAL** emails using Gmail SMTP (JavaMail).
- **OTP Logic**:
    - Generates 6-digit numeric OTP.
    - 60-second expiry.
    - Max 3 attempts per OTP.
    - Auto-invalidation on new generation.
- **Session Management**: Live timer showing session duration.
- **Analytics**: Integration with Timber for logging key events (OTP Generation, Success, Failure, Logout).

## Tech Stack
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose (Material3)
- **Architecture**: MVVM with Unidirectional Data Flow (UDF)
- **State Management**: `StateFlow` and Sealed UI States
- **Logging**: Timber

## Project Structure
- `ui/`: Compose screens (`LoginScreen`, `OtpScreen`, `SessionScreen`).
- `viewmodel/`: `AuthViewModel` and `AuthUiState`.
- `data/`: `OtpManager` (Simulated Backend/Repo) and `OtpData` model.
- `analytics/`: `AnalyticsLogger` wrapper around Timber.

## Key Implementation Details

### OTP Logic & Data Structures
- **Storage**: `MutableMap<String, OtpData>` in `OtpManager`. The key is the user's email.
- **OtpData**: Stores the OTP string, `expiryTime` (millis), and `attempts` count.
- **Validation**:
    1. Check if OTP exists for email.
    2. Check if `System.currentTimeMillis() > expiryTime`.
    3. Check if `attempts >= 3`.
    4. Verify OTP string match.

### Architecture Decisions
- **ViewModel**: The `AuthViewModel` holds a `_uiState` (`StateFlow<AuthUiState>`). It exposes this state to the UI.
- **UiState**: A sealed interface representing finite states: `LoggedOut`, `OtpSent`, `LoggedIn`. This ensures the UI is always in a valid configuration.
- **Navigation**: Controlled by the `MainActivity` observing `uiState`. When the state changes (e.g., to `LoggedIn`), the UI navigates to the Session screen.

### Analytics (Timber)
Timber is used for its lightweight and extensible API. `AnalyticsLogger` wraps Timber calls to decouple the specific logging library from business logic, making it easier to swap out later (e.g., for Firebase Analytics).

## How to Run
1. Open the project in Android Studio.
2. Sync Gradle dependencies (see `dependencies.gradle.kts` for required libs).
3. Run on an Emulator or Device.
4. **Configure Credentials**:
   - The file `Credentials.kt` is ignored by Git for security.
   - Locate `app/src/main/java/com/lokal/authapp/utils/Credentials.sample.kt`.
   - **Rename** it to `Credentials.kt`.
   - Open it and add your **Gmail Address** and **App Password**.
5. **Run the App**:
   - Enter an email address.
   - Check your inbox for the OTP!
   - (For debugging, the OTP is also logged to Logcat).

