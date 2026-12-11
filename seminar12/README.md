# Seminar 12 - Side-effects

Project: **SideEffectsLab** (Kotlin, Jetpack Compose, Material 3).
Package: `uz.ttpu.sideeffectslab`. Every task is a separate screen, opened from the menu.

## Which effect API I chose and why

| Task | Screen | API | Why |
|---|---|---|---|
| 1 | Splash screen | `LaunchedEffect(true)` + `rememberUpdatedState` | The wait must run once for the life of the screen. The parent sends a new `onTimeout` every 500 ms, so the effect reads the latest lambda through `rememberUpdatedState` instead of restarting. |
| 2 | Snackbar button | `rememberCoroutineScope` | The snackbar starts because the user tapped, and `onClick` is not composable, so `LaunchedEffect` can not be used there. The scope is cancelled when the screen leaves. |
| 3 | Lifecycle logger | `DisposableEffect(lifecycleOwner)` | The observer has to be added and later removed. `onDispose` removes it, and `lifecycleOwner` is the key. |
| 4 | SideEffect and analytics | `SideEffect` | `Analytics` is an object that Compose does not manage. `SideEffect` gives it the current `userType` only after a committed recomposition. |
| 5 | Scroll | `derivedStateOf` and `snapshotFlow` (in `LaunchedEffect`) | The button only needs to know if the index is greater than 0, so `derivedStateOf` cuts recompositions. `snapshotFlow` turns the index into a Flow to send one analytics event per crossing. |
| 6 | produceState (bonus) | `produceState` | Turns the suspend `FakeImageRepository.load(url)` into Compose State with Loading, Success and Error. |

## Structure

```
SideEffectsLab/app/src/main/java/uz/ttpu/sideeffectslab/
  MainActivity.kt        menu and simple navigation
  common/                Screen list, title bar, counter label
  task1/ ... task6/      one package per task
  theory/PartAAnswers.kt corrected code from Part A (compiled, not used by the screens)
SideEffectsLab/app/src/test/.../models/LectureModelsTest.kt
                         the lecture models from Part A, run as unit tests
logcat/                  Logcat excerpts from the emulator and the model output
```

## How to run

Open the `SideEffectsLab` folder in Android Studio, wait for Gradle sync and run the `app` configuration on an emulator (API 24 or newer). The unit tests run with right click on `app/src/test` and Run Tests, or `gradlew testDebugUnitTest`.
