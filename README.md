# Noted Concert Reviewer

Noted is a Kotlin Android app for discovering concerts, rating shows, and keeping a personal concert history. It was built as a CMSC436 final project. Signed-in users share a concert catalog and can read each other's reviews.

## How to use Noted

1. **Create an account.** Register with a username, email, and password, or sign in with an existing account. The app opens Discovery when you're signed in.
2. **Find a concert.** On Discovery, search by artist, venue, or location. Filter for all, past, or upcoming concerts, and sort by date or community rating. Today's concerts appear in the upcoming filter.
3. **Open a concert.** The details screen shows the artist, venue, location, date, community reviews, and average rating. It also displays a venue marker when coordinates are available.
4. **Add or review a concert.** If the concert is missing, enter the artist, venue, and location, then choose a date on the calendar. Saving adds it to the shared catalog and opens the review form. You can also open the form from an existing concert. Select 1–5 stars and optionally write a comment. The app checks for an existing review from your account before saving.
5. **See your history.** Profile lists the concerts you've reviewed and shows your reviewed concert count and average rating given. Open Settings from Profile to change the theme, choose a default sort, or sign out.

## How it works

The `:app` module uses Kotlin activities and XML layouts. Activities handle navigation and input, while model classes handle Firebase requests and local preferences. Discovery and concert details refresh their data when you return from adding a concert or submitting a review.

| Component | What it does |
| --- | --- |
| Firebase Authentication and `AuthModel` | Handle email/password registration, sign-in, and sign-out. On registration, the app uses the Firebase Auth UID as the key for the user's profile. |
| `ConcertModel` and `ReviewModel` | Read and write concert and review records in Firebase Realtime Database. Discovery searches and filters the loaded concerts on the device and sorts by date or the mean of each concert's review ratings. |
| `ProfileActivity` | Loads reviews for the signed-in UID and matches them to concerts by concert ID. Rating-based sorts use your own ratings in Profile and community averages in Discovery. |
| `PreferencesModel` and `MainApp` | Store the theme and default sort on the device with `SharedPreferences`. `MainApp` applies the theme at startup. |
| Google Maps and Android `Geocoder` | Show the venue using stored coordinates when present. Concerts added through the form start without coordinates, so the details screen tries to look up the venue name and location on Android 13 (API 33) or later when geocoding is available. |

### Firebase data

| Realtime Database path | Fields |
| --- | --- |
| `users/{uid}` | `uid`, `username`, `email` |
| `concerts/{concertId}` | `concertId`, `artist`, `venue`, `location`, `latitude`, `longitude`, `date` |
| `reviews/{reviewId}` | `reviewId`, `concertId`, `userId`, `rating`, `comment` |

Firebase generates the concert and review IDs. A review links the concert to the author's Firebase UID. Concert dates are stored as `YYYY-MM-DD` strings. Firebase Authentication manages passwords separately from the Realtime Database.

## Run locally

1. Open the folder containing this README and `settings.gradle.kts` in Android Studio and sync Gradle. The project compiles and targets Android API 37, supports devices starting at API 24, and specifies JDK 25 for the Gradle daemon.
2. For your own backend, register an Android app with package name `com.example.finalproj` in Firebase. Enable **Email/Password** in Firebase Authentication, create a **Realtime Database**, and place your Firebase configuration at `app/google-services.json` in your local checkout. Configure database rules so signed-in users can browse concerts and reviews, read reviewer usernames, and perform the writes needed for registration, adding concerts, and submitting their own reviews. The app queries reviews by `userId` and `concertId`, which can be indexed under `reviews`.
3. For venue maps, enable **Maps SDK for Android** in Google Cloud. Add a key authorized for the Android app to `local.properties` next to `settings.gradle.kts`.

   ```properties
   MAPS_API_KEY=your_maps_api_key
   ```

4. Choose the `app` run configuration and start it on an Android device or emulator with Google Play services and an internet connection. Use API 33 or later to try venue lookup on a concert you add through the form.

To build the debug APK from the project root, run `./gradlew :app:assembleDebug` on macOS or Linux, or `.\gradlew.bat :app:assembleDebug` in Windows PowerShell.

## Project layout

| Path | Contents |
| --- | --- |
| [`app/src/main/java/com/example/finalproj/`](app/src/main/java/com/example/finalproj/) | Kotlin activities, Firebase models, and concert, review, and user classes |
| [`app/src/main/res/layout/`](app/src/main/res/layout/) | XML layouts for screens and list rows |
| [`app/src/main/AndroidManifest.xml`](app/src/main/AndroidManifest.xml) | Activity declarations, the login entry point, and Google Maps metadata |
| [`app/build.gradle.kts`](app/build.gradle.kts) | App dependencies, Android SDK configuration, and Maps key injection |