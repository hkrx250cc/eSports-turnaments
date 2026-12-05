# eSports Tournament — Project Structure, Firebase Backend & APK Build Guide

## 1. Project Folder Structure
- `app/src/main/java/com/example/`
  - `MainActivity.kt` — Edge-to-edge host, animated 3D splash, Credential Manager Google Sign-In gating, 5-tab navigation (`Home`, `Tournaments`, `Wallet`, `Rewards`, `Profile`), Join Success celebration modal & Super Admin Panel route
  - `auth/AuthHelper.kt` — Jetpack Credential Manager (`GetSignInWithGoogleOption` & `GetGoogleIdOption`) + Firebase Auth lifecycle (Super Admin email verification)
  - `data/model/EsportsModels.kt` — `@Keep` / `@IgnoreExtraProperties` Firestore models across all 14 collections including `MatchResult` (`/results/{resultId}`)
  - `data/integration/ResultIntegrationEngine.kt` — Automatic Kill Count & Match Result Integration module, reward preview calculator (`CS Body Shots`: ₹10/kill + ₹20 win bonus), and automatic Leaderboard aggregator (never auto-credits coins)
  - `data/repository/EsportsRepository.kt` — Player profile, tournaments, atomic join transactions, fallback result submission (`PENDING_APPROVAL`), wallet requests, referrals & fair-play reporting
  - `data/repository/AdminRepository.kt` — Server-verified Admin CRUD, Room ID/Password & tournament update notifications, Live Result Dashboard approval/rejection (transactional HKR FF Coins crediting), kill/winner verification, payment/withdrawal/referral approvals & APK Storage upload
  - `fcm/EsportsMessagingService.kt` — Firebase Cloud Messaging service & notification channels
  - `ui/theme/` — Black & Gold + Crimson Red M3 theme (`Color.kt`, `Type.kt`, `Theme.kt`) with bundled `Rajdhani`, `Plus Jakarta Sans`, and `JetBrains Mono` fonts
  - `ui/components/` — `EsportsComponents.kt` (`HkrGoldCoin3D`, `GamingSticker`, animated splash, cards, buttons) & `JoinSuccessDialog.kt` (spring-bouncing HKR coin confirmation dialog)
  - `ui/screens/` — `AuthScreen.kt`, `HomeScreen.kt`, `TournamentsScreen.kt` (includes Automatic Leaderboard & Result History), `WalletScreen.kt` (HKR FF Coins), `RewardsScreen.kt`, `ProfileScreen.kt` (Account Verification + Vibration/Sound switches), `AdminPanelScreen.kt`, `AdminResultsDashboardTab.kt` (Live Result Dashboard), `AdminPanelExtras.kt`, `NotificationsDialog.kt`
  - `util/` — `ApkDownloader.kt`, `FirestoreErrorHandler.kt`, `HapticsAndSoundManager.kt` (`VIBRATE` hardware feedback + synthesized PCM gaming audio effects), `UserPreferencesManager.kt` (DataStore toggles for Vibration & Sound Effects)
- `app/src/main/AndroidManifest.xml` — Permissions (`INTERNET`, `POST_NOTIFICATIONS`, `VIBRATE`, `ACCESS_NETWORK_STATE`), FCM service, `FileProvider` for official APK updates
- `firestore.rules` & `firebase-blueprint.json` — Zero-trust Firestore security rules (strict Admin-only credit gating on `/results`) and schema blueprint
- `storage.rules` — Firebase Storage rules for official APK releases
- `functions/index.js` — Firebase Cloud Functions for automatic FCM match/room update alerts (`onTournamentRoomUpdated`), HMAC-verified game-data result webhook (`ingestMatchResultWebhook` -> `PENDING_APPROVAL`), and HMAC-verified payment webhook (`handlePaymentWebhook`)

## 2. Firebase Console Setup & Secrets (FCM, Storage, Cloud Functions)
Firestore & Google Sign-In Authentication are pre-provisioned in `app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml` (database `ai-studio-android-esportst-e38a83c4-6b70-448a-9c3c-00af29442c43`, project `gen-lang-client-0933234126`).

To activate production Cloud Functions, Firebase Storage APK uploads, game-data webhook ingestion, and gateway payments:
1. Open the Firebase Console for project `gen-lang-client-0933234126`.
2. Enable **Firebase Storage** and deploy `storage.rules`:
   `firebase deploy --only storage`
3. Set Cloud Function secrets (never commit keys to the Android APK):
   - Authorized game-data telemetry webhook secret:
     `firebase functions:secrets:set GAME_DATA_WEBHOOK_SECRET`
   - Payment gateway webhook secret (before turning on `paidContestsEnabled`):
     `firebase functions:secrets:set PAYMENT_WEBHOOK_SECRET`
4. Deploy **Firestore Rules** and **Cloud Functions**:
   `firebase deploy --only firestore:rules`
   `cd functions && npm install && cd .. && firebase deploy --only functions`
5. Ensure **Cloud Messaging (FCM)** is enabled in Firebase Console -> Project Settings -> Cloud Messaging.

## 3. Debug APK Build Instructions
```bash
gradle :app:assembleDebug
```
Output APK: `app/build/outputs/apk/debug/app-debug.apk`

## 4. Release APK Build & Signing Instructions
1. Generate an upload keystore (if you do not already have one):
   ```bash
   keytool -genkey -v -keystore my-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
   ```
2. Export signing environment variables (never commit passwords or keystores to git):
   ```bash
   export KEYSTORE_PATH="/path/to/my-upload-key.jks"
   export STORE_PASSWORD="your_keystore_password"
   export KEY_PASSWORD="your_key_password"
   ```
3. Register the release keystore's SHA-1 and SHA-256 fingerprints in Firebase Console -> Project Settings -> Android App (`com.aistudio.esportstournament.kzxqpm`) so Google Sign-In works on release builds.
4. Build the signed Release APK or Play App Bundle:
   ```bash
   gradle :app:assembleRelease
   # Or for Google Play AAB:
   gradle :app:bundleRelease
   ```
Output Release APK: `app/build/outputs/apk/release/app-release.apk`

## 5. APK Installation Instructions (Android Mobile Devices)
1. **Via USB / ADB** (Developer Options -> USB Debugging enabled on Android phone):
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   # Or for release APK:
   adb install -r app/build/outputs/apk/release/app-release.apk
   ```
2. **Direct On-Device Install**:
   - Transfer the `.apk` file (or download from the in-app **Official Android APK** section once published in Firebase Storage by Super Admin `puranrawat77907@gmail.com`).
   - Tap the `.apk` in your phone's **Files / Downloads** app and allow **Install unknown apps** when prompted by Android.
