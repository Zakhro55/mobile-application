# Lab 8 — Architecting a Compose UI: answers

## Task 2 — remember vs rememberSaveable
- With `remember` the typed name disappeared after rotation (greeting became "Hello, !"), because the Activity is recreated and the composition starts from scratch.
- With `rememberSaveable` the name stayed: the value is saved in the Bundle and restored.

## Task 3 — State hoisting
- `NameField` is stateless (value down, `onNameChange` up); `NameScreen` is stateful and owns the state. The app behaves as before, including rotation.

## Task 4 — Only what they need
- Observed in Logcat (filter `Recompose`, 5 taps on "Add view", "Views: 5"): `Header(news)` logged **6** times (1 initial + 5 taps), `Header(title, subtitle)` logged **1** time (skipped on every tap).
- Better design: `Header(title, subtitle)`. It receives only what it shows, so Compose skips it when only `views` changes.
- Group parameters into a class when they always belong together as one concept (e.g. a UI state or an address) or when the parameter list becomes too long.

## Task 5 — Sealed interface vs enum
- The cases carry different data (`Error.message`, `SignedIn.email`); an enum cannot do this. `when` is checked for all cases by the compiler.

## Task 6 — Private mutable `_uiState`, public read-only `uiState`
- The state can be changed in only one place, the ViewModel (state encapsulation). The UI can only read it.

## Task 7 — Stateless SignInScreen (on device)
- `kotlin123`: the button became disabled, a spinner showed for about 1.5 s, then "Welcome, <email>".
- Wrong password: spinner, then the form came back.

## Task 8 — The Snackbar bug
- Observed: wrong password showed "Wrong email or password"; after it disappeared, rotating the emulator showed the same Snackbar again.
- After rotation the same Snackbar appeared again. The ViewModel survived the rotation and still held the `Error` state, and the recreated composition ran the `LaunchedEffect` again.

## Task 9 — Consumed event
- "The Snackbar was shown" is an event: the UI calls `onErrorShown()`, the ViewModel resets `Error` to `SignedOut`, so the message is shown exactly once.
- Observed on device:
  1. Wrong password: the Snackbar appeared once; after it disappeared, rotating showed nothing.
  2. Correct password: "Welcome" appeared and was still there after rotation.
  3. Two quick taps on "Sign in": only one request started (checked with a temporary log).
  4. Typed email + rotation: the email stayed in the field.

## Task 10 — Read-only Set and copy()
- The UI must never change state directly. Immutable values (read-only `Set`, new object with `copy`) cannot be changed from two places at once, so there are no concurrency problems and Compose sees every change as a new value.

## Task 13 — Genre chips (on device)
- "Rock" left only Iron Caravan, Qora Tun, Steel Orchard; tapping "Rock" again brought back all 12.
- Liked Nilufar Skye and Amir Neon, switched to Rock and back: both hearts were still filled, because likes live in the state, not in the cards.

## Task 14 — Bottom bar (on device)
- With 2 likes the ring showed 2/3 and Continue was disabled; at 3 likes the ring was full and Continue became enabled.
- After rotation all 3 likes were kept (the ViewModel survives a configuration change).
- Continue and Later write `Continue clicked` / `Later clicked` to Logcat (tag `TastePicker`).

## Task 14 — Recomposition after one more like (Layout Inspector)
- Not measured yet (Layout Inspector runs only inside Android Studio). Expected: the liked `ArtistCard`, `TastePickerBottomBar` (count and ring) and `TastePickerScreen` recompose; the other cards and `GenreChips` are skipped because their inputs did not change.

## Task 15 — Unit tests
- 4 tests in `app/src/test/java/uz/ttpu/composearchlab/TastePickerViewModelTest.kt`: all green.
- Red run: changing `>=` to `>` in `canContinue` made `continue_is_enabled_only_after_three_likes` fail; reverted, all 4 green again.
