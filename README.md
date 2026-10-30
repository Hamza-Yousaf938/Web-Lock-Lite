# WebLock Lite

**Course:** Mobile Application Development (Assignment 1)

**Member:** Hamza Yousaf - ID: B24F0406SE002
**Member:** Ali Abdullah - ID: B24F1406SE042

## Project description

WebLock Lite is a simple Android app for university students who lose study time to distracting websites. The student keeps a list of websites to block, and the app blocks them on the phone. All data stays on the device and the app works offline.

This is a smaller version of my earlier WebLock project. It keeps only the Android website blocking idea.

## Planned features

**Must**
- Add, view, edit and delete blocked websites (domain, category, note)
- Check that a domain is valid and not already in the list
- Search the list by domain name
- Main blocking switch (on / off)
- Block active websites using the Android VpnService

**Should**
- Filter by category and status, sort by name or date added
- Turn blocking on or off for one site
- Count blocked attempts and show them on a Statistics screen

**Could**
- User accounts / login, cloud backup, time schedules, import / export, dark mode

## Tech stack

- Kotlin with Jetpack Compose (native Android)
- Room (SQLite) for local storage
- Android VpnService (the one device integration)
- Android Studio, Android Emulator / own phone, Git and GitHub

## Setup instructions

1. Install [Android Studio](https://developer.android.com/studio).
2. Clone this repository: `git clone https://github.com/Hamza-Yousaf938/Web-Lock-Lite.git`
3. Open the project folder in Android Studio and wait for Gradle sync to finish.
4. Create an emulator (or connect an Android phone with USB debugging on).
5. Click **Run** to start the app.

## Folders

- `app/` - Android app source code
- `docs/` - report, flow diagram and wireframes
