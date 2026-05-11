# Jeeva-Bindu

[![Kotlin](https://img.shields.io/badge/Kotlin-1.9+-blue.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Compose-2024.04-green.svg)](https://developer.android.com/jetpack/compose)
[![Firebase](https://img.shields.io/badge/Firebase-Auth%20%26%20Firestore-orange.svg)](https://firebase.google.com)

> **Every drop counts.**

Jeeva-Bindu is a community-driven blood donation rapid response network. This Android application is a faithful port of the original React web app, designed to connect blood donors with those in urgent need of life-saving blood in real-time.

## 🚀 Features

- **Google Sign-In:** Quick and secure onboarding for donors and seekers.
- **Real-time Updates:** Powered by Firebase Firestore for instant notifications of blood requirements.
- **Map Integration:** Visualize donation requests and donor locations using Google Maps.
- **Modern UI:** Built entirely with Jetpack Compose following Material 3 guidelines and custom branding.
- **Responsive Design:** Optimized for a smooth experience across various Android screen sizes.

## 🛠 Tech Stack

- **Language:** [Kotlin](https://kotlinlang.org/)
- **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose)
- **Backend:** [Firebase](https://firebase.google.com/) (Authentication & Cloud Firestore)
- **Maps:** [Google Maps SDK for Android](https://developers.google.com/maps/documentation/android-sdk/overview)

## 📋 Setup & Installation

### Prerequisites
- Android Studio.
- A Firebase project.
- A Google Cloud project with Maps SDK for Android enabled.

### 1. Clone the repository
```bash
git clone https://github.com/yourusername/jeeva-bindu-android.git
cd jeeva-bindu-android
```

### 2. Firebase Configuration
1.  Go to the [Firebase Console](https://console.firebase.google.com/).
2.  Add a new Android app to your project with package name `com.jeevabindu.app`.
3.  Download the `google-services.json` file and place it in the `app/` directory.

### 3. Secrets Configuration
Create a `secrets.properties` file in the root directory to store your sensitive information (this file is ignored by Git):

```properties
RELEASE_STORE_PASSWORD=your_keystore_password
RELEASE_KEY_ALIAS=your_key_alias
RELEASE_KEY_PASSWORD=your_key_password
```

### 4. API Keys
Ensure you have your Google Maps API key added to your project. Usually, this is added in the `local.properties` file:
```properties
MAPS_API_KEY=your_google_maps_api_key
```

## 🚀 Usage

1.  **Launch:** Open the project in Android Studio and run it on an emulator or physical device.
2.  **Onboarding:** On the landing screen, tap **"Continue with Google"** to sign in.
3.  **Find/Donate:** Once logged in, you can view active blood requests on the map or post a new request if you are in need.

## 🔒 Security
- **No Hardcoded Secrets:** Signing configurations and API keys are managed through `secrets.properties` and `local.properties`.
- **Firebase Rules:** Ensure your Firestore security rules are configured to only allow authenticated users to read/write data.

## 🤝 Contributing
Contributions are welcome! Please feel free to submit a Pull Request.