# Travel Companion

A pocket travel companion: what to see in a city, currency conversion, quick translations and an itinerary. The first edition is for Vietnam. It started as Gwalior Jharokha, a 2018 guide to Gwalior, whose code is in the git history.

## Build and test
```
./gradlew build
```
Needs JDK 21 and the Android SDK (`ANDROID_HOME` set). `build` runs lint, ktlint and `checkTrackedFiles`, which fails on the usual names and patterns of keys, passwords, build output and IDE state in tracked files. `./gradlew test` runs the unit tests. With a phone connected, `./gradlew connectedDebugAndroidTest` runs the screen test.

## Project
Board: https://github.com/users/tutushubham/projects/2
Issues: https://github.com/tutushubham/Android-Zaika-e-Gwalior/issues

| File | Content |
|---|---|
| `docs/product.md` | Vision, scope, requirements |
| `docs/architecture.md` | Structure, modules, tech stack |
| `docs/design.md` | Design language, flows, screens |

Status: phase 1. The new Kotlin and Compose base is in place with one screen; the guide is not rebuilt yet.

## Licence
This is free software; you can redistribute it and/or modify it under the terms of the Apache License, Version 2.0. You may obtain a copy of the License at

http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the specific language governing permissions and limitations under the License.
