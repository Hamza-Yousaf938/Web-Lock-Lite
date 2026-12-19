# WebLock Lite

**Course:** Mobile Application Development  
**Assignment:** Assignment 3  
**Platform:** Android

## Project Description

WebLock Lite is an Android application designed to help university students manage distracting websites and improve their study focus.

The application allows users to maintain a list of websites, organize them by category, add personal notes, manage blocking status, and monitor blocked attempts through statistics.

The application is developed using Kotlin and Jetpack Compose. Assignment 3 introduces SQLite-based local database storage and Android VPN Service integration for DNS-based website blocking.

## Team Members

- **Hamza Yousaf** — B24F0406SE002
- **Ali Abdullah** — B24F1406SE042

## Implemented Features

- **Home Screen:** View and manage saved websites.
- **Add Website:** Add domains with categories, notes, and active status.
- **Edit Website:** Update existing website information.
- **Delete Website:** Remove individual websites with confirmation.
- **Search:** Search saved websites by domain.
- **Filter and Sort:** Organize the website list using available filtering and sorting options.
- **Website Details:** View individual website information.
- **Categories:** Organize websites into Social, Video, Games, and News.
- **Input Validation:** Validate website domains and prevent invalid or duplicate entries.
- **Blocking Status:** Enable or disable overall website blocking and manage individual website status.
- **DNS-Based Website Blocking:** Use Android VpnService to intercept DNS requests and block configured active domains.
- **Statistics:** Track blocked website attempts.
- **Settings:** Manage blocking settings and application data.
- **Local Database:** Store website records and related information using SQLite.

## Technology Stack

- **Programming Language:** Kotlin
- **UI Framework:** Jetpack Compose
- **Navigation:** Navigation Compose
- **Database:** SQLite
- **Database Access:** SQLiteOpenHelper
- **Data Layer:** SiteRepository and SiteStore
- **Device Integration:** Android VpnService
- **DNS Handling:** DNS packet interception and forwarding
- **Development Environment:** Android Studio
- **Version Control:** Git and GitHub

## Website Blocking Implementation

WebLock Lite uses Android's VpnService API to implement DNS-based website blocking.

When website blocking is enabled:

1. The application establishes a local VPN interface.
2. DNS requests are intercepted through the VPN interface.
3. Requested domains are checked against active websites stored in the local database.
4. If a domain matches an active blocked website, the application returns a blocked DNS response.
5. Other DNS requests are forwarded to an upstream DNS server.
6. Blocked attempts are recorded for statistics.

Website matching supports exact domains and their subdomains. Categories are used for organization and do not determine whether a website is blocked.

**Technical limitation:** The implementation focuses on IPv4 UDP DNS traffic on port 53. It does not inspect HTTPS content or guarantee blocking when applications use DNS-over-HTTPS, alternative DNS mechanisms, or existing cached connections.

## Data Storage

WebLock Lite uses SQLite for persistent local storage.

The database layer is implemented through `SiteDatabase.kt` and `SiteRepository.kt`, while `SiteStore.kt` manages application-level website data and blocking state.

Stored information includes:

- Website domains and categories
- Personal notes
- Website active status
- Website records and related metadata
- Blocked-attempt history
- Application blocking state

Data remains available after closing and reopening the application.

The application does not require a user account or cloud database.

## Project Setup

### Prerequisites

- Android Studio
- Android SDK
- Android Emulator or compatible Android device
- Internet connection for initial Gradle dependency setup

### Installation Steps

1. Clone the repository:

   ```bash
   git clone https://github.com/Hamza-Yousaf938/Web-Lock-Lite.git
   ```

2. Open the project in Android Studio.

3. Wait for Gradle synchronization to complete.

4. Connect an Android device or start an emulator.

5. Build the application:

   ```bash
   ./gradlew assembleDebug
   ```

6. Install the application:

   ```bash
   ./gradlew installDebug
   ```

7. Open WebLock Lite and grant the VPN permission when prompted to enable website blocking.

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
│           │   │   ├── SiteStore.kt
│           │   │   ├── SiteDatabase.kt
│           │   │   └── SiteRepository.kt
│           │   │
│           │   ├── vpn/
│           │   │   ├── BlockVpnService.kt
│           │   │   └── BlockingController.kt
│           │   │
│           │   ├── navigation/
│           │   ├── ui/
│           │   │   ├── components/
│           │   │   ├── screens/
│           │   │   └── theme/
│           │   │
│           │   └── MainActivity.kt
│           │
│           └── AndroidManifest.xml
│
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Repository

GitHub: https://github.com/Hamza-Yousaf938/Web-Lock-Lite

**Note:** This project is developed as part of the Mobile Application Development coursework at Pak-Austria Fachhochschule Institute of Applied Sciences and Technology (PAF-IAST).
