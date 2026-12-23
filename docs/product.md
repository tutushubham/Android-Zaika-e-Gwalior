# Product

## Vision
A pocket travel companion for one city or country at a time: what to see, how to get around, currency conversion, quick translations and an itinerary. The first edition is Vietnam and replaces Gwalior. Success: it is usable on a phone for a real trip by early January 2027, and it can later take more cities as content, without new code.

## Scope
Decided by the owner on 2026-12-14.

The Vietnam edition covers Hanoi, Ho Chi Minh City, Da Nang and Hoi An, in that order.

**Phase 1, bring the app to 2026 standards:** refactor, fix, upgrade and update everything, and remove what is not needed, including the 2018 structural mistakes. No new feature starts before the app is stable on current tools.

**Phase 2, the Vietnam edition:** currency conversion, quick translations, city information, getting around and an itinerary, keeping the look and flow of the app: categories, then a list, then a place. Then more cities.

The app ships on Google Play.

## Trip edition
Decided by the owner on 2026-12-24. The first edition is the only app a first-time visitor needs on the trip: a content creator, traveller and foodie who wants to miss nothing. Cities: Hanoi, Ha Long, Ho Chi Minh City, Da Nang (with Ba Na Hills) and Hoi An. The owner handles bookings and travel arrangements; the app does not. It should also stand out on Google Play, with Material 3 Expressive used fully.

- **Today:** during a trip, the first screen shows the day's places in order, what to wear and pack, what to eat there, what to capture and what to watch out for.
- **Eat:** dishes and places per city, with what is in them (including meat and fish sauce), usual price and how to order.
- **Shoot:** photo spots and reel ideas per place: the shot, best light, how to frame it, filming rules. Ticked off as captured.
- **Trending:** places and experiences people are sharing now, each with where that was seen and the date checked.
- **Know:** per place and city, dress code, price, hours, scams, etiquette and travel tricks.
- **Before you go:** a checklist with ticks kept on the phone.

## Requirements
| ID | Requirement | Permission; if denied or unavailable |
|---|---|---|
| F1 | City guide: categories, a list per category, a place's detail | none; works offline |
| F2 | Currency conversion with the date of the rate shown | network for new rates; offline uses the last ones |
| F3 | Quick translations | network only to fetch language data; saved phrases work offline |
| F4 | Getting around: places open in the maps app; nearby places | location, only for "nearby"; without it the list still works |
| F5 | Itinerary by day, kept on the phone | none; works offline |
| F6 | Key numbers open the dialler | none |
| F7 | Today: the day's places, packing, food, shots and warnings, from a plan file on the phone | none; works offline; without a plan the city guide is the first screen |
| F8 | Eat, Shoot, Trending and Know content per city and place, as data with source and date | none; works offline |
| F9 | Checklists (before the trip, shots captured) | none; works offline |
| R1 | Current target SDK, privacy policy, data safety form, a disclosure before any permission | |
| R2 | Text, photos and code shipped are ones we may distribute, with their notices | |
| R3 | A new city is added as content, not code | |

An itinerary is personal data: it is entered on the phone and never committed to this repository.

## Users
The owner and their travel companions, on their first trip to Vietnam: standing in a street, one-handed, often on a weak or no connection, not reading Vietnamese. Later, any traveller from Google Play.

## Smallest useful version
What must work on the trip, in the order it is built:
1. The city guide for the four cities (F1) with key numbers (F6), fully offline.
2. Currency conversion, VND against the home currency, with the last rate kept (F2).
3. Short phrases to show a local, from a bundled phrasebook (F3). The phrase helper in the app is the start of this.

The trip edition (F7 to F9) follows these three. Itinerary editing (F5) comes next and nearby places (F4) after it: a notes app and the maps app cover both on a first trip. Opening a place in the maps app is part of F1. Play release (R1) does not block the trip: it can be side-loaded.

## Success measures
Checked on the test phone before departure and by the owner after the trip. The app collects no analytics.
- In airplane mode after install, every guide page, key number, the last currency rate and the phrasebook open.
- A price is converted, and a phrase is on screen, in at most 3 taps from the first screen, plus typing.
- The app cold starts in under 2 seconds on the test phone.
- Adding a second sample city changes data files only (R3).
- After the trip the owner says it was used and lists what was missing.

## The old app
| Old feature | Outcome | Reason |
|---|---|---|
| Splash screen (fixed 4 s) | Removed | It only delays; the system splash is enough |
| Language choice screen, Hindi and English | Replaced | English content; a translated app would follow the system language. Hindi is an open question |
| Historical places | Kept | A category of the city guide (F1) |
| Places of worship | Kept | A category of the city guide |
| Hotels | Replaced | A "places to stay" category only if the content card finds sources we may ship; prices go stale |
| Medical facilities | Kept | Hospitals and pharmacies as a category; useful in an emergency |
| Nearby places | Replaced | Nearby places from the city data (F4) |
| Key numbers | Kept | F6 |
| Toilets list and map | Removed | Depended on a Gwalior list and a Places API key; toilets can return as a category if there is data |
| Nearest facilities (hand-off to maps and dialler) | Kept | The hand-off is how F4 and F6 work |
| About, with personal phone numbers | Replaced | About with licences and sources (R2), no personal numbers |
| Card slider look (category, list, place) | Kept | The flow is kept, redrawn (`design.md`); the old slider code is not |

## Risks
| Risk | Effect | Answer |
|---|---|---|
| About two weeks to the trip | Not everything in phase 2 is ready | Build in the order above; anything unfinished drops from the end |
| Text and photos we may not ship | Play rejection or takedown (R2) | Only sources with a recorded licence; a place may ship without a photo |
| Facts and Vietnamese phrases are wrong | A bad experience in the street | Record source and date; a native speaker checks the phrases |
| Stale currency rate | Wrong price judgement | Always show the rate's date |
| On-device model absent on the phone | No generated phrases | The bundled phrasebook is the base, not the model |

## Open questions
- Which home currency to convert from. Assumed INR, with others selectable.
- Is Hindi still wanted beside English? Assumed no for the first edition.
- A new app name and package name, if the old app was never published.

## Research
The first audit of the old app, from reading the code, is on [ai-factory#114](https://github.com/tutushubham/ai-factory/issues/114).
