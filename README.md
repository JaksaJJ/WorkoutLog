# WorkoutLog

An Android workout tracker built with **Jetpack Compose**, **Navigation** and **Room**. Start a session, log sets while you train, and see how you progress compared to last week.

Built as a learning project to practice modern Android development with a clean Application → Repository → ViewModel architecture.

## Download

Grab the latest APK from the [Releases](../../releases/latest) page and install it on your Android phone (Android 7.0+).

> Android may ask you to allow installation from unknown sources, and Google Play Protect may show a warning because the app is not distributed through the Play Store.

## Features

- **Live workout logging**: start a session, pick an exercise, add sets (reps x weight)
- **Exercise search**: type to get matching suggestions, or add your own custom exercises (stored in the database)
- **"Last time" card**: shows your sets for the same exercise from the past 7 days, with a progress indicator (up/down) compared to your previous best weight
- **Workout history**: list of saved workouts with a detail screen that groups sets by exercise
- **Discard workout**: leave an in-progress session without saving it
- **Rest timer**: a 2-minute countdown starts after each set (foreground service) and notifies you when the break is over
- **Profile**: height, weight, age, sex and favorite exercises with your max weight
- **Dark theme** with violet and acid-green accents

## Screenshots

<!-- Add screenshots here, e.g. ![Workouts](screenshots/workouts.png) -->

## Tech stack

| Area | Technology |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Navigation | Navigation Compose (type-safe routes with `@Serializable`) |
| Persistence | Room (entities, relations, migrations, DB seeding), KSP |
| Architecture | Application → Repository → ViewModel (with `ViewModelProvider.Factory`), Kotlin Coroutines and Flow |
| Background work | Foreground service (`LifecycleService`, `shortService`) with notifications |

## Project structure

```
app/src/main/java/com/example/workoutlog/
├── Database/              Room entities, DAO and AppDatabase (+ migration 1 -> 2)
├── ui/
│   ├── navigation/        WorkoutLogApp: Scaffold, bottom bar and NavHost
│   ├── workouts/          Workout list, workout detail, add workout
│   ├── active/            Live workout screen, exercise search, add-exercise dialog
│   ├── profile/           Profile and favorite exercises
│   ├── components/        Shared composables and helpers
│   └── theme/             Colors, typography, dark theme
├── Destinations.kt        Navigation destinations
├── MainActivity.kt        Entry point
├── RestTimerService.kt    Rest timer foreground service
├── WorkoutApplication.kt
├── WorkoutRepository.kt
└── WorkoutViewModel.kt
```

## Build from source

Requirements: Android Studio with a recent Android SDK (the project currently targets API 37).

```bash
git clone https://github.com/JaksaJJ/WorkoutLog.git
cd WorkoutLog
./gradlew assembleDebug
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`. You can also open the project in Android Studio and press Run.

## Known limitations

- The id of the active workout is kept in memory, so an unfinished session is lost if the app process is killed
- Weights are stored as integers (kg)
- Exercises cannot be deleted yet

## License

No license has been chosen yet.
