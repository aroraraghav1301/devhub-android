# DevHub Developer Platform (Android + Firebase)

An official-themed (**Dark Blue**, **Yellow/Gold**, and **Cream/White**) Android developer platform built with **Kotlin**, **Jetpack Compose**, **Firebase Authentication**, and **Cloud Firestore**.

## Features

- **Authentication & Guest Mode**
  - **Sign Up Panel**: Email/Password + **Sign up with Google** + **Continue as Guest** (Firebase Anonymous Auth).
  - **Sign In Panel**: Email/Password + **Sign in with Google** + **Continue as Guest**.
  - **Guest Upgrade**: Guests can link their session with Google or Email/Password in **Profile** without losing their submitted requests or posts.
- **Developer Tools Catalog + Built-in Utilities**
  - Browse official & community-contributed developer tools with search and category filters.
  - Run **6 built-in offline utilities** directly inside the app: JSON Studio, JWT Inspector, Base64 & SHA-256 Lab, UUID Generator, Regex Lab, and Theme & Hex Inspector.
- **Submit Tool Requests (with Creator Attribution)**
  - Users and guests can submit requests to add their developer tool, including the **Creator Name** (*who created this tool*), URLs, category, and description, and track approval status (`pending` / `approved` / `rejected`).
- **Admin Console**
  - Platform admins (`raghavarora1301@gmail.com` verified or `users/{uid}.role == "admin"`) can add official developer tools, approve/reject user tool requests (which automatically publishes approved tools with creator credit), publish blog posts, and seed starter data.
- **Community, Official Blog, and Q & A**
  - **Community**: Topic-filtered posts, upvotes, and live comments.
  - **Blog**: Official announcements, releases, and tutorials with likes and comments.
  - **Q & A**: Technical questions, answers, upvotes, and **Accepted Solution** marking.

## Firebase Project

- **Project ID**: `devhub-platform-261210`
- **Android App Package**: `com.devhub.platform`
- **Config file**: `app/google-services.json` (already provisioned and placed in `app/`)
- **Security Rules & Indexes**: `firestore.rules` and `firestore.indexes.json` (deployed to `(default)` Firestore database)

## Opening & Running in Android Studio

1. Open `C:\Users\fcani\.gemini\antigravity\scratch\devhub-android` in **Android Studio**.
2. Wait for Gradle Sync to download dependencies (requires JDK 17+ and Android SDK 36).
3. **Important for Google Sign-In on Debug Builds**: Run `./gradlew signingReport` (or Gradle `signingReport` task in Android Studio) to copy your debug SHA-1 fingerprint, then add it in **Firebase Console → Project Settings → Your Apps (`com.devhub.platform`) → Add fingerprint**.
4. Run on an Android Emulator or physical Android device (API 24+).
