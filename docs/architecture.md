# Architecture

## Shape today
One Gradle module, `app`, in Java. Screens are Activities under `com.iiitm.android.gwalior_tourism`; `cardslidertry` holds the card slider and six category screens that are near-copies. Content is hard-coded in the Java sources.

Stack as found: AGP 3.1.3, Gradle 4.4, `compileSdk` and `targetSdk` 27, `minSdk` 20, Android support libraries, Glide 3.7, Play services 15.0.1, `jcenter()`. No real tests.

## Target
Kotlin and Compose on the factory's Android template and shared libraries, one screen per kind of page, city content as data, local storage on the phone. The architecture card settles the modules, libraries and versions.

## Decisions
- Rebuild the screens in this repository instead of refactoring the Java line by line: the content and most screens are being replaced.
- Keep the flow of the old app: categories, list, place.

## Verification
Each card names its checks; screens are checked on the test phone.
