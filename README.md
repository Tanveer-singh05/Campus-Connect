# Campus Connect

An Android college event management app built with **Java** and **Firebase**, featuring role-based access for **Admins**, **Students**, and **Guests**.

## Features

- **Role-Based Access & User Management:** Firebase Authentication, user registration, profile editing, account recovery, CCID verification dialog, and admin controls to approve and manage users.
- **Event Discovery & Registration:** Live event feed, detailed event pages with full-size image viewing, personal **My Events** tracking, and participant lists.
- **Event Submission & Approval Workflow:** Submit new events, review pending requests in the admin panel, manage live events, and resolve scheduling conflicts.
- **Feedback & Push Notifications:** In-app feedback collection (Realtime Database), push notifications via Firebase Cloud Messaging (`MyFirebaseService`), and backend logic powered by Firebase Cloud Functions.

## Tech Stack

- **Mobile:** Android (Java, XML layouts, Gradle Kotlin DSL)
- **Backend & Database:** Firebase Authentication, Cloud Firestore, Firebase Realtime Database, Cloud Functions (JavaScript)
- **Notifications & Networking:** Firebase Cloud Messaging (FCM), Volley

## Getting Started

1. Clone this repository:
   ```bash
   git clone https://github.com/Tanveer-singh05/Campus-Connect.git
   ```
2. Open the project in **Android Studio**.
3. Create a Firebase project, enable **Authentication**, **Cloud Firestore**, **Realtime Database**, and **Cloud Messaging**.
4. Download your `google-services.json` and place it inside the `app/` directory.
5. Sync Gradle and run the app on an emulator or Android device.
