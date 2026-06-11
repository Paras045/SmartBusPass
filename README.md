# SmartBusPass 🚌

SmartBusPass is a modern, secure, and user-friendly Android application designed to digitize public transit ticketing and pass management. The application caters to two key user roles: **Passengers** (who can purchase, manage, and display QR-based bus passes) and **Conductors** (who scan and validate the passes in real-time).

---

## 🚀 Features

### For Passengers
- **Onboarding Experience:** Interactive walkthrough screens introducing key features.
- **Secure Authentication:** User registration and login powered by Firebase Auth.
- **Pass Management:**
  - Purchase various types of passes (daily, weekly, monthly, student, etc.).
  - View pass details, validity, and status (Active, Pending, Expired).
- **Dynamic QR Code Generation:** Secure, locally generated QR codes representing the bus pass details for offline/online scanning.
- **Live Route Tracking:** View active bus routes, stops, and track bus progress.
- **Real-time Notifications:** Instant alerts for pass approvals, route changes, or general updates using Firebase Cloud Messaging (FCM).
- **User Profile Management:** Easily view and update profile details.

### For Conductors
- **Conductor Authentication:** Dedicated secure login portal for bus conductors.
- **Custom QR Code Scanner:** Built-in scanner to scan passenger bus passes quickly.
- **Real-Time Validation:** Instantly checks Firebase backend to verify pass validity, passenger identity, and expiration date.
- **Conductor Dashboard:** Overview of validation history and active scanner controls.

---

## 🛠️ Tech Stack & Architecture

- **Platform:** Android (Java)
- **Minimum SDK:** API 21+ (Android 5.0 Lollipop)
- **Target SDK:** API 34+ (Android 14)
- **Database & Backend:** Firebase Firestore (Real-time Database)
- **Authentication:** Firebase Authentication
- **Push Notifications:** Firebase Cloud Messaging (FCM)
- **QR Code Scanning/Generation:** ZXing (Zebra Crossing) Library
- **UI Design System:** Material Design 3, custom XML layouts, Vector graphics, animations (fade-in, slide-in/out).

---

## ⚙️ Setup & Installation

To run this project locally in Android Studio:

### Prerequisites
1. **Android Studio** (Koala or newer recommended)
2. **Java Development Kit (JDK 17)**
3. **A Firebase Project** (to hook up Authentication, Firestore, and Cloud Messaging)

### Installation Steps
1. **Clone the repository:**
   ```bash
   git clone https://github.com/Paras045/SmartBusPass.git
   cd SmartBusPass
   ```

2. **Add Firebase configuration:**
   - Go to the [Firebase Console](https://console.firebase.google.com/).
   - Create a new project and add an Android app with the package name `com.smartbuspass.app`.
   - Download the `google-services.json` file.
   - Place the `google-services.json` file inside the `app/` directory of the project.

3. **Open project in Android Studio:**
   - Launch Android Studio, select **Open**, and navigate to the cloned `SmartBusPass` directory.
   - Let Gradle sync and download all dependencies.

4. **Run the app:**
   - Connect an Android device or start an emulator.
   - Click the **Run** button (green play icon) in the Android Studio toolbar.

---

## 📂 Project Structure

```text
SmartBusPass
├── app
│   ├── src
│   │   └── main
│   │       ├── java/com/smartbuspass/app
│   │       │   ├── auth/            # Sign In / Sign Up Activities
│   │       │   ├── conductor/       # Conductor dashboard, scanner logic
│   │       │   ├── home/            # Home screen, route trackers, maps
│   │       │   ├── model/           # Data models (User, BusPass, Route, etc.)
│   │       │   ├── notifications/   # FCM Service & Fragment
│   │       │   ├── passes/          # Pass Purchase & QR display Activities
│   │       │   ├── profile/         # Profile Fragment & details
│   │       │   └── utils/           # QR Generator, Prefs, Helpers
│   │       └── res                  # Layouts, XML designs, Themes
│   └── build.gradle                 # App-level dependencies
├── build.gradle                     # Project-level build configuration
└── settings.gradle                  # Project modules configuration
```

---

## 🛡️ License

This project is licensed under the MIT License - see the LICENSE file for details.
