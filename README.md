# Jan Sahayak – Civic Issue Reporter

An Android app to report local civic issues like potholes, illegal parking, garbage dumps, and vandalism. Built for a college project to explore how mobile tech can help citizens engage with their local government.

## What it does

You open the app, take a photo of a civic issue nearby, and it auto-detects the problem category using an on-device AI model. Then you hit submit. That's it. The whole process takes under a minute.

Reports are saved locally even without internet and synced to the backend when you're back online.

## Categories the AI can detect

- Domestic Trash / Illegal Dumping
- Infrastructure Damage (Concrete)
- Illegal Parking
- Damaged Road Signs
- Potholes
- Vandalism / Graffiti

## Tech used

- Kotlin + Jetpack Compose
- CameraX for camera
- Google Fused Location Provider for GPS
- ML Kit with a custom TFLite model for image classification
- Room Database for offline storage
- WorkManager for background sync
- Firebase (Auth, Firestore, Cloud Storage)

## Architecture

MVVM with Clean Architecture. Three layers — data, domain, and presentation — kept separate so it stays maintainable.

## Setup

1. Clone the repo
2. Open in Android Studio
3. Add your `google-services.json` from Firebase Console into the `app/` folder
4. Place the `civic_action_model.tflite` file into `app/src/main/assets/`
5. Run on a device or emulator

## Notes

The AI model (`civic_action_model.tflite`) is not included in this repo due to file size. It was trained on a custom dataset of Indian civic issues.
