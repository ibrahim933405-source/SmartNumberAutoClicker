# Smart Number Auto Clicker — Android starter

This is an Android Studio / GitHub Actions starter project.

## Current status
- Basic settings screen scaffold.
- Independent Number Detection, Fast Click and Slow Click switches (UI state only).
- Editable number ranges and associated point IDs.
- GitHub Actions workflow to compile a debug APK.

## Important
This starter is **not yet a functioning screen-reading auto-clicker**. Screen capture (MediaProjection), OCR (for example ML Kit Text Recognition), floating point placement, and accessibility gesture dispatch still need implementation and device testing. The current switches do not capture the screen or click other apps.

Android requires the user to approve screen capture, and accessibility-based interaction must be explicitly enabled by the user. The app cannot guarantee it will never be stopped by Android or the phone manufacturer's battery manager.

## Build on GitHub
1. Create a new repository on GitHub.
2. Upload the contents of this folder to the repository root (not the ZIP file itself).
3. Open **Actions** and run **Build Android APK** (or push to `main`).
4. Open the completed workflow run and download the `SmartNumberAutoClicker-debug` artifact.
5. Extract the downloaded artifact and install the APK on your Android phone. You may need to allow installation from that source.

For local development, open this folder in Android Studio and let Gradle sync.
