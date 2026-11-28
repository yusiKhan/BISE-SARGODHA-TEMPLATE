# BISE Sargodha Connect (Android)

Native Kotlin + Jetpack Compose + Material 3 Android application for the **Board of Intermediate and Secondary Education (BISE), Sargodha, Punjab, Pakistan**.

## Implemented Features
- **Home Screen**: Branded header, scrolling announcement ticker, welcome banner, 3 core service cards (Online Results, Online Services, Document Verification), Chairman message, Press Releases, Notice Board, E-Services directory, Educational Links (OCAS, PEEF, IBCC, Punjab & Federal Boards), and official social/contact channels.
- **Online Results Module**: Exam level selector (SSC Part-I/II, HSSC Part-I/II), Annual / Second Annual session, Year selector, Roll Number / Student Name / Gazette lookup connected directly to `https://results.bisesargodha.edu.pk/` without fabricating results.
- **Online Services Directory (A–K)**: Complete categorized directory covering Registration, Online Admissions, Roll Number Slips, Result Cards, Rechecking, Verification, Migration & NOC, Certificates, Student Information Corrections, Conduct & Marking, and Other Services.
- **Document Verification Dashboard**: Abroad / IBCC, Personal Within Pakistan, and Departmental / Students verification guides with official validity restrictions, required documents, and direct portal integration (`https://forms.bisesargodha.edu.pk/`).
- **Application Tracking**: Form/Application number reference manager (Room + optional Firestore sync), official status guide, and live official portal launcher.
- **Notices & Download Center**: Live public portal sync (`https://www.bisesargodha.edu.pk/`), offline Room caching, category & year filters, bookmarks, direct HTTPS PDF download, FileProvider PDF opening & Android Sharesheet sharing.
- **Optional User Account & Preferences**: Google Sign-In via Jetpack Credential Manager + Cloud Firestore (`users/{uid}`) for optional profile/bookmarks sync, plus DataStore preferences (dark theme, language, notification categories).
- **Support & Legal**: Contact Us (Dialer, Email, Maps), searchable 10-category FAQs, Privacy Policy, Terms & Conditions, and About screen.
- **Optional Rewarded Ad**: Integrated Google Mobile Ads SDK (`com.google.android.gms:play-services-ads`) in the **More** tab using rewarded ad unit `ca-app-pub-1551769103103459/7723891315` to unlock an Exam Day Checklist without gating any official board portal.

## Official Portal Integrations & Console Setup Notes
- **AdMob App ID**: `app/src/main/res/values/strings.xml` sets `admob_rewarded_ad_unit_id` to `ca-app-pub-1551769103103459/7723891315` and uses Google's sample `admob_app_id` (`ca-app-pub-3940256099942544~3347511713`) so the SDK initializes safely during testing. Replace `admob_app_id` with your matching AdMob App ID (`ca-app-pub-1551769103103459~...`) before Play Store publication.
- **Official Results, Forms & Live Statuses**: BISE Sargodha does not expose public REST/JSON APIs for private student records or form submissions; those workflows connect securely via HTTPS WebView/Browser to `www.bisesargodha.edu.pk`, `results.bisesargodha.edu.pk`, and `forms.bisesargodha.edu.pk`.
- **Firebase Cloud Messaging (Push Notifications)**: Cloud Firestore and Google Sign-In are provisioned in `app/google-services.json`. To enable live server-triggered FCM push notifications from an official board backend, enable **Cloud Messaging** in your Firebase Console and add `firebase-messaging` + a `FirebaseMessagingService` wired to your board's authorized topic publisher.
- **Package ID for Play Store**: Currently configured as `com.aistudio.bisesargodha.kmpqzx` in `app/build.gradle.kts` (`namespace = "com.example"`). Before official Play Store publication, update `applicationId` to `pk.edu.bisesargodha.connect` and register the release keystore SHA-1/SHA-256 in Firebase Console.

## Build Instructions

### Debug APK
```bash
gradle :app:assembleDebug
```
Output APK: `app/build/outputs/apk/debug/app-debug.apk`

### Unit & Robolectric Tests
```bash
gradle :app:testDebugUnitTest
```

### Release APK / App Bundle (AAB)
1. Configure signing environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) for your upload keystore (`upload` alias).
2. Build Release AAB (for Google Play):
```bash
gradle :app:bundleRelease
```
3. Build Release APK:
```bash
gradle :app:assembleRelease
```
