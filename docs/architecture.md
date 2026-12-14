# Architecture

## Shape
One Gradle module, `app`, in Java. Screens are Activities under `com.iiitm.android.gwalior_tourism`; `cardslidertry` holds the card slider and its five category screens plus the Hindi one. Content is hard-coded in the Java sources. No factory registry modules are used.

## Decisions
- Keep Java, the single module and the package name: the goal is to finish the app, and Play ties an app to its package name.

## Tech stack
As found, and too old for Play: AGP 3.1.3, Gradle 4.4, `compileSdk` and `targetSdk` 27, `minSdk` 20, Android support libraries, Glide 3.7, Play services maps and location 15.0.1, `jcenter()`.

## Verification
No real tests exist. The build has not been run on a current toolchain. Each card names its checks; screens are checked on the test phone.
