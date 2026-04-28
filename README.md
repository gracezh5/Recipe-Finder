# Recipe Finder App

An Android application built with Jetpack Compose that helps users find recipes based on the ingredients they have on hand, share their dishes, and save their favorite recipes.

## Features

- **Ingredient-Based Search**: Input the ingredients you have and get recipe suggestions. Includes an autocomplete feature powered by TheMealDB.
- **Recipe Details**: View full recipes including instructions, ingredients, and images.
- **Social Feed**: A community platform to create and view posts. Share your cooking journey with other users.
- **Camera Integration**: Take photos of your meals directly within the app to attach to your social posts using CameraX.
- **Favorites**: Save your preferred recipes to a personalized favorites list for easy access later.
- **User Authentication**: Secure login and account creation using Firebase Authentication and Google Sign-In.
- **Cloud Persistence**: Recipes and posts are persisted using Firebase Firestore.

## Tech Stack

- **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) with Material Design 3.
- **Language**: [Kotlin](https://kotlinlang.org/).
- **Navigation**: [Jetpack Compose Navigation](https://developer.android.com/jetpack/compose/navigation).
- **Asynchronous Programming**: [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) & Flow.
- **Backend/Database**: 
    - [Firebase Authentication](https://firebase.google.com/docs/auth)
    - [Firebase Firestore](https://firebase.google.com/docs/firestore)
- **Image Loading**: [Coil](https://coil-kt.github.io/coil/compose/).
- **Hardware Interaction**: [CameraX](https://developer.android.com/training/camerax) for capturing photos.
- **Architecture**: MVVM (Model-View-ViewModel) with a focus on Unidirectional Data Flow.
- **External API**: [TheMealDB](https://www.themealdb.com/api.php) for ingredient suggestions and recipe data.

## Build Instructions

### Building from Source
1.  **Firebase Configuration**: The `google-services.json` file has been omitted from the repository for security. Please place this file in the `app/` directory before building.
2.  **API Keys**: The app uses TheMealDB public developer key (`1`), which is already configured in the code.
3.  **Google Sign-In**: Note that Google Sign-In requires the SHA-1 fingerprint of the build machine's debug keystore to be registered in Firebase.
