# Login Customization

Customized Material login screen with entrance animations, input validation, password visibility toggle, a loading indicator and feedback messages. Includes the existing flow from Login to the BMI calculator and About screen, with English, Vietnamese and French resources.

This is a UI demonstration: any non-empty username and password simulate a successful login. No authentication server is connected. Sign-up and password recovery show placeholder messages; Remember Me is a UI control without persistence.

## Build and run

Open this branch in Android Studio, install Android SDK 37, sync Gradle and run the app module. Minimum Android version: Android 8.0 (API 26). The launcher opens LoginActivity.

Windows: ./gradlew.bat :app:assembleDebug

macOS/Linux: ./gradlew :app:assembleDebug

Debug APK: app/build/outputs/apk/debug/app-debug.apk