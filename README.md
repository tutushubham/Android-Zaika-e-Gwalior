# Travel Companion

A pocket travel companion: what to see in a city, currency conversion, quick translations and an itinerary. The first edition is for Vietnam. It started as Gwalior Jharokha, a 2018 guide to Gwalior, whose code is in the git history.

## Build and test
```
./gradlew build
```
Needs JDK 21 and the Android SDK (`ANDROID_HOME` set). `build` runs the unit tests, lint, ktlint and `checkTrackedFiles`, which fails when a key, a password, build output or IDE state is tracked. With a phone connected, `./gradlew connectedDebugAndroidTest` runs the screen test.

## Project
Board: https://github.com/users/tutushubham/projects/2
Issues: https://github.com/tutushubham/Android-Zaika-e-Gwalior/issues

| File | Content |
|---|---|
| `docs/product.md` | Vision, scope, requirements |
| `docs/architecture.md` | Structure, modules, tech stack |
| `docs/design.md` | Design language, flows, screens |

Status: phase 1. The new Kotlin and Compose base is in place with one screen; the guide is not rebuilt yet.
