# Varanasi Traffic Alert (com.varanasi.traffic)

Native Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **MVVM**, **osmdroid (OpenStreetMap)**, **Firebase Firestore**, **Firebase Auth**, and **Firebase Cloud Messaging (FCM)**.

- **Minimum SDK**: API 26 (Android 8.0 Oreo)
- **Target SDK**: API 35 (Latest stable)
- **Languages**: English (`values/strings.xml`) + Hindi (`values-hi/strings.xml`)
- **Live Feeds Notice**: OpenStreetMap road tiles work out of the box. Google Maps / Mappls live traffic overlays and official Varanasi Traffic Police / Varanasi Police APIs are **not** active until you add your API keys and official feed URLs in `local.properties`.

---

## 1. Prerequisites
- Android Studio Ladybug (2024.2+) or newer
- JDK 17
- Android SDK 35 & Build Tools 35.0.0
- A Firebase project with **Firestore**, **Authentication (Google Sign-In)**, and **Cloud Messaging** enabled

## 2. Configure API Keys & Firebase (Secure Setup)
1. Copy `local.properties.example` to `local.properties` (already gitignored).
2. Add your keys (never commit `local.properties`):
   ```properties
   sdk.dir=/path/to/Android/Sdk
   MAPS_API_KEY=YOUR_GOOGLE_MAPS_KEY
   MAPPLS_REST_KEY=YOUR_MAPPLS_KEY
   POLICE_FEED_BASE_URL=https://official-endpoint-when-authorized.example/
   ```
3. In Firebase Console, register Android app package **`com.varanasi.traffic`** (with your debug/release SHA-1 & SHA-256 fingerprints).
4. Download **`google-services.json`** and place it in `app/google-services.json`.
5. Deploy `firestore.rules` from the project root to your Firebase Firestore database.

## 3. Build Debug APK
Open the folder in Android Studio and select **Build > Build Bundle(s) / APK(s) > Build APK(s)**, or run:
```bash
./gradlew assembleDebug
```
Output:
`app/build/outputs/apk/debug/app-debug.apk`

## 4. Build Signed Release APK
1. Generate a release keystore (store safely outside Git):
   ```bash
   keytool -genkeypair -v -keystore varanasi-release.jks \
     -keyalg RSA -keysize 2048 -validity 10000 -alias varanasi_traffic
   ```
2. Add signing credentials to `local.properties`:
   ```properties
   RELEASE_STORE_FILE=../varanasi-release.jks
   RELEASE_STORE_PASSWORD=your_store_password
   RELEASE_KEY_ALIAS=varanasi_traffic
   RELEASE_KEY_PASSWORD=your_key_password
   ```
3. Run:
   ```bash
   ./gradlew assembleRelease
   ```
Output:
`app/build/outputs/apk/release/app-release.apk`

## 5. Install on an Android Device
- Via USB debugging:
  ```bash
  adb install -r app/build/outputs/apk/debug/app-debug.apk
  ```
- Or copy the APK onto the phone, enable **Install unknown apps** for your file manager, and tap the APK.

## 6. Push Notifications (FCM Backend Trigger)
The app subscribes/unsubscribes users to topics:
- `alerts_accident`
- `alerts_jam`
- `alerts_diversion`
- `alerts_closure`
- `alerts_heavy`

Deploy a Firebase Cloud Function (Admin SDK) that triggers on `/notificationLogs/{logId}` creation and calls `admin.messaging().send({ topic: data.topic, notification: { title: data.titleEn, body: data.bodyEn } })` to deliver verified push alerts.

## 7. Backend / Official Feed Integration
Update `TrafficRepository.kt` once you hold authorization for:
- **Varanasi Traffic Police / Varanasi Police feed**: parse official JSON into `VerificationStatus.VERIFIED` entries with `dataSource`.
- **Google Maps / Mappls Traffic**: add the respective SDK dependency with the key injected via `BuildConfig` from `local.properties`.
