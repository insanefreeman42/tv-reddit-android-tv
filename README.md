# TV Reddit

Native Android TV Reddit browser for an internal beta. The app is guest-first and read-only: public feeds work as the default experience, while Reddit OAuth unlocks personal subscription rows when a client ID is configured.

## Requirements

- JDK 17
- Android SDK with API 36 and Build Tools 36.0.0
- Generated Gradle wrapper (`gradlew.bat`, Gradle 9.4.1)
- A Reddit installed-app client ID

Create `gradle.properties` values locally or pass them with `-P`:

```properties
redditClientId=YOUR_REDDIT_INSTALLED_APP_CLIENT_ID
redditContact=u/YOUR_REDDIT_USERNAME
```

Use redirect URI:

```text
com.tvreddit.app://oauth2redirect
```

## Build

```powershell
.\gradlew testDebugUnitTest
.\gradlew assembleDebug
```

Run `.\gradlew connectedDebugAndroidTest` when an Android TV emulator or device is connected.

## Sideload

The debug APK is built at:

```text
app\build\outputs\apk\debug\app-debug.apk
```

For network debugging on Android TV:

```powershell
adb connect TV_IP_ADDRESS:5555
adb install -r .\app\build\outputs\apk\debug\app-debug.apk
```

Without `redditClientId`, the app shows demo content so the TV UI can still be exercised.
