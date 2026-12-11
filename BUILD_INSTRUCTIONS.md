# CVora – Build & Download APK / AAB Instructions

## Option 1: Direct from Google AI Studio
1. Open the **Settings / Menu** in Google AI Studio.
2. Use the built-in **Generate APK / AAB** or **Export as ZIP** option.
   > **Note:** Cloud container instances reset temporary binary outputs after periods of inactivity, so use **Generate APK / AAB** in AI Studio or Option 2 below if `APK_DOWNLOAD/` is not preserved in your exported ZIP.

## Option 2: Automated Build via GitHub Actions (Recommended for Guaranteed APK & AAB Downloads)
1. Push this project to a GitHub repository (using AI Studio's **Push to GitHub** or by uploading the downloaded Project ZIP).
2. Open your repository on GitHub and click the **Actions** tab.
3. Select **Build CVora Android APK and AAB** and click **Run workflow**.
4. Once finished (~2–3 minutes), scroll to **Artifacts** at the bottom of the workflow run to download:
   - **`CVora-debug-apk`** (`app-debug.apk` — installable on Android 7.0+ phones)
   - **`CVora-debug-aab`** (`app-debug.aab` — Android App Bundle)

## Option 3: Local Build with Android Studio / Terminal
```bash
./gradlew assembleDebug bundleDebug
```
Outputs are generated at:
- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/bundle/debug/app-debug.aab`
