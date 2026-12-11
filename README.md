# NIFT Prep Blocker (Android Studio Project)

## How to Build the APK (3 Steps)
1. Install **Android Studio** on Windows, Mac, or Linux.
2. Open this folder (`nift_android_app`) in Android Studio and wait for Gradle sync to finish.
3. Click **Build -> Build Bundle(s) / APK(s) -> Build APK(s)**. Your installable `app-debug.apk` will appear in `app/build/outputs/apk/debug/`.

## How the ReGain-Style Blocker Works
- When you tap **Start** on any task in the app, `StudyBlockerAccessibilityService.isFocusLockActive` turns ON.
- If you open any app other than **NIFT Prep Blocker**, **Google Chrome** (`com.android.chrome`), or **YouTube** (`com.google.android.youtube`), Android immediately redirects you back to your study timer.
- When you tap **Stop** and confirm **Agree (Mark Done)**, Focus Lock turns OFF.

## Optional: Google Sheets Auto-Sync
To sync your completed tasks to a shared Google Sheet, create a Google Sheet -> Extensions -> Apps Script -> Deploy as Web App, and post task updates from `index.html` using `fetch()`.
