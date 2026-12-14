# Product

## Vision
A pocket travel companion for one city or country at a time: what to see, how to get around, currency conversion, quick translations and an itinerary. The first edition is Vietnam and replaces Gwalior. Success: it is usable on a phone for a real trip by early January 2027, and it can later take more cities as content, without new code.

## Scope
Decided by the owner on 2026-12-14.

**Phase 1, bring the app to 2026 standards:** refactor, fix, upgrade and update everything, and remove what is not needed, including the 2018 structural mistakes. No new feature starts before the app is stable on current tools.

**Phase 2, the Vietnam edition:** currency conversion, quick translations, city information, getting around and an itinerary, keeping the look and flow of the app: categories, then a list, then a place. Then more cities.

The app ships on Google Play.

## Requirements
| ID | Requirement | Permission; if denied or unavailable |
|---|---|---|
| F1 | City guide: categories, a list per category, a place's detail | none; works offline |
| F2 | Currency conversion with the date of the rate shown | network for new rates; offline uses the last ones |
| F3 | Quick translations | network only to fetch language data; saved phrases work offline |
| F4 | Getting around: places open in the maps app; nearby places | location, only for "nearby"; without it the list still works |
| F5 | Itinerary by day, kept on the phone | none; works offline |
| F6 | Key numbers open the dialler | none |
| R1 | Current target SDK, privacy policy, data safety form, a disclosure before any permission | |
| R2 | Text, photos and code shipped are ones we may distribute, with their notices | |
| R3 | A new city is added as content, not code | |

An itinerary is personal data: it is entered on the phone and never committed to this repository.

## Open questions
- Which cities, and their order.
- Is Hindi still wanted beside English?
- A new app name and package name, if the old app was never published.

## Research
The first audit of the old app, from reading the code, is on [ai-factory#114](https://github.com/tutushubham/ai-factory/issues/114).
