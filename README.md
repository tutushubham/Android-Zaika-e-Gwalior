# Travel Companion

A pocket travel companion: what to see in a city, currency conversion, quick translations and an itinerary. The first edition is for Vietnam. It started as Gwalior Jharokha, a 2018 guide to Gwalior, whose code is in the git history.

## Build and test
```
./gradlew build
```
Needs JDK 21 and the Android SDK (`ANDROID_HOME` set). `build` runs lint, ktlint and `checkTrackedFiles`, which fails on the usual names and patterns of keys, passwords, build output and IDE state in tracked files. `./gradlew test` runs the unit tests. `build` also compares screenshots with the images in `app/src/screenshotTestDefaultDebug/reference`; after an intended visual change run `./gradlew :app:updateDebugScreenshotTestDefaultTestSuite`, and commit new images only after the owner has seen them.

Before a pull request is merged, run the CI steps locally from the factory repo: `powershell -ExecutionPolicy Bypass -File ci/run.ps1 -Repo Android-Zaika-e-Gwalior -Ref <branch>`. With a phone connected, `./gradlew connectedDebugAndroidTest` runs the screen test.

## Project
Board: https://github.com/users/tutushubham/projects/2
Issues: https://github.com/tutushubham/Android-Zaika-e-Gwalior/issues

| File | Content |
|---|---|
| `docs/product.md` | Vision, scope, requirements |
| `docs/architecture.md` | Structure, modules, tech stack |
| `docs/design.md` | Design language, flows, screens |

Status: phase 1. The guide (categories, places, key numbers, city picker), the currency converter, the phrase helper, the before-you-go checklists and About work from bundled data for Hanoi, Ha Long, Ho Chi Minh City, Da Nang and Hoi An. The itinerary and nearby places are not built.

## Licence
This is free software; you can redistribute it and/or modify it under the terms of the Apache License, Version 2.0. You may obtain a copy of the License at

http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the specific language governing permissions and limitations under the License.
