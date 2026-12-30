# GymLog (IT321 Term Project)

## Run
1. Unzip, then in Android Studio: File > Open > select the GymLog folder.
2. Wait for Gradle sync (needs internet the first time).
3. Press Run on an emulator or phone (Android 7.0+). Create an account first.

## Where each requirement is
| Requirement | Where |
|---|---|
| Splash + 5 or more screens, unique backgrounds | 8 Activities, res/drawable/bg_*.xml |
| 3+ text fields / 2 text fields | SignUpActivity / LoginActivity |
| Validation, Toast/Snackbar | Utils.kt |
| RecyclerView add, update, delete | WorkoutActivity, SetAdapter (tap a row to edit) |
| SharedPreferences | Storage.kt |
| Calculations | BmiActivity, Workout.volume() |
| Conditions | BMI category, progress messages |
| Images and audio | PhotosActivity, TimerActivity |
| Custom dialogs | WorkoutActivity, PhotosActivity |
| Countdown timer | TimerActivity |
