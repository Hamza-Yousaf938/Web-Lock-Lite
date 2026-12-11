# WebLock Lite

**Course:** Mobile Application Development  
**Assignment:** Assignment 2  
**Platform:** Android

## Project Description

WebLock Lite is an Android application designed to help university students manage distracting websites and improve their study focus.

The application allows users to maintain a list of websites, organize them by category, add personal notes, manage their blocking status, and view usage statistics through a simple and user-friendly interface.

The application is developed using Kotlin and Jetpack Compose. It uses SharedPreferences with JSON to store website data locally, allowing changes to remain saved even after the application is closed or restarted.

## Team Members

- **Hamza Yousaf** — B24F0406SE002
- **Ali Abdullah** — B24F1406SE042

## Implemented Features

- **Home Screen:** View and manage the saved website list.
- **Add Website:** Add websites with a domain, category, note, and active status.
- **Edit Website:** Update existing website information.
- **Delete Website:** Remove websites from the list.
- **Search:** Search for websites by their domain name.
- **Website Details:** View individual website information.
- **Categories:** Organize websites into Social, Video, Games, and News.
- **Blocking Status:** Enable or disable the overall blocking setting and manage individual website status.
- **Statistics:** View website-related usage statistics and blocked attempts.
- **Settings:** Manage application settings and available data options.
- **Local Data Persistence:** Save website information and settings using SharedPreferences and JSON.

## Screenshots

The application screenshots are included in the project lab report.

## Technology Stack

- **Programming Language:** Kotlin
- **UI Framework:** Jetpack Compose
- **Navigation:** Navigation Compose
- **Local Storage:** Android SharedPreferences
- **Data Format:** JSON
- **Development Environment:** Android Studio
- **Version Control:** Git and GitHub

## Project Setup

### Prerequisites

- Android Studio
- Android SDK
- Android Emulator or a compatible Android device
- Internet connection for the initial Gradle dependency setup

### Installation Steps

1. Clone the repository:

   ```bash
   git clone https://github.com/Hamza-Yousaf938/Web-Lock-Lite.git
   ```

2. Open the project in Android Studio.

3. Wait for Gradle synchronization to complete.

4. Start an Android Emulator or connect a compatible Android device.

5. Build and install the application:

   ```bash
   ./gradlew installDebug
   ```

6. Run WebLock Lite on your device or emulator.

## Data Storage

WebLock Lite uses Android SharedPreferences to store application data locally.

Website records are serialized into JSON and saved on the device. The application restores the saved information when it starts again.

Stored information includes:

- Website domains and categories
- Personal notes
- Website active status
- Added dates and statistics
- Overall blocking setting

The application uses local storage and does not require a user account or cloud database.

## Project Structure

```text
Web-Lock-Lite/
│
├── app/
│   └── src/
│       └── main/
│           ├── java/com/example/weblocklite/
│           │   ├── data/
│           │   │   ├── Site.kt
│           │   │   └── SiteStore.kt
│           │   │
│           │   ├── navigation/
│           │   │   ├── Routes.kt
│           │   │   └── AppNavigation.kt
│           │   │
│           │   ├── ui/
│           │   │   ├── components/
│           │   │   ├── screens/
│           │   │   └── theme/
│           │   │
│           │   └── MainActivity.kt
│           │
│           └── res/
│
├── docs/
│   └── Lab Report and Project Documentation
│
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Future Improvements

- Implement actual website-blocking enforcement.
- Integrate Android VpnService for network-level website blocking.
- Add scheduling options for website restrictions.
- Improve statistics with real-time usage tracking.
- Add backup and restore functionality.

## Repository

GitHub: https://github.com/Hamza-Yousaf938/Web-Lock-Lite

**Note:** This project is developed as part of the Mobile Application Development coursework at Pak-Austria Fachhochschule Institute of Applied Sciences and Technology (PAF-IAST).
