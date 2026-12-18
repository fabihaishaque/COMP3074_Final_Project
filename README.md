# What's For Dinner?

COMP3074 — Mobile Application Development I  
Team P55

A standalone Android restaurant guide that stores restaurants, ratings, tags, photos, and locations.

## Technology

Kotlin, Jetpack Compose, Room (SQLite), ViewModel, DAO, local photo files, Google Maps Compose and Android intents.

## Running

1. Open the repository in Android Studio and sync Gradle.
2. Use a compatible Android emulator with Google APIs or a device (API 26 or higher).
3. Enable Maps SDK for Android in a Google Cloud project and create a restricted Android API key.
4. Add MAPS_API_KEY=YOUR_KEY into the project's local.properties file.
5. Build and run. The key is excluded from Git. Without a key the map screen provides labeled manual coordinate entry and external Google Maps access rather than a working embedded map.

## Functionality

- Splash screen and About screen
- Add, view, edit and delete restaurant information
- Search by name or tag
- One-to-five-star ratings
- Structured address and comma-separated phone numbers and tags
- Add, display and remove locally stored restaurant photos
- Persistent Room database
- Google map marker, pin selection and directions
- Email sharing from the restaurant Details screen

## References

- COMP3074 Weeks 1–5 lecture material: activities, intents, resources, Compose, Android storage and maps.
- COMP3074 Android Room Database Lab: entities, DAO, Room database, ViewModel, Flow and coroutines.
- Google for Developers: Maps SDK for Android, Maps Compose and Maps URLs.
- Android Developers: Activity Result API and file storage.
- OpenAI ChatGPT: assistance adapting implementation to the design and course examples.

The maps requirement depends on a valid Maps SDK for Android key, network access and Google Play services. Email sharing requires an email client. 
