# Architecture

## Shape today
One Gradle module, `app`, in Kotlin and Compose, from the factory's Android template: one Activity and a placeholder home screen. The 2018 Java app is in git history.

Stack: AGP 9.5.3, Kotlin 2.4.21, Gradle 9.9.2, Compose BOM 2026.11.01, `compileSdk` 37.2, `targetSdk` 36, `minSdk` 26, JDK 21. `applicationId` stays `com.iiitm.android.gwalior_tourism`; the code namespace is `app.travelcompanion`. The app uses no key yet; one that is added comes from an untracked local file. Passwords and network settings stay out of the repository, and `checkTrackedFiles` fails the build if one is tracked.

## Target
Kotlin and Compose on the factory's Android template and shared libraries, one screen per kind of page, city content as data, local storage on the phone. The architecture card settles the modules, libraries and versions.

## Decisions
- Screens are rebuilt in this repository, not refactored from the Java line by line: the content and most screens are being replaced.
- `minSdk` 26, as in the factory template.
- Keep the flow of the old app: categories, list, place.
- Quick translations (F3) start with a phrase helper: Gemini Nano through the ML Kit GenAI Prompt API answers on the phone when the model is there, and a built-in phrasebook answers on every other phone. What is typed never leaves the phone, and no key is needed.

## Verification
Each card names its checks; screens are checked on the test phone.
