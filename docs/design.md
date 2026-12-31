# Design

Figma file: none. This document is the specification.

## Idea: the signboard
A Vietnamese street is read by its painted signs, lantern colours and tiled floors. The app borrows that: each city has a colour and a shape, each category carries its Vietnamese word in large letters, and anything meant for a local is shown like a sign. It teaches the traveller the words on the street, needs no photos and costs a few kilobytes.

Principles: one thumb (main actions in the lower half), answers before chrome, offline is normal and never an error page, delight comes from colour, shape and motion, not from extra steps.

## Platform
- Material 3 Expressive from `androidx.compose.material3` **1.5.0 (stable)**, which Compose BOM 2026.11.01 already resolves. No version change and no alpha ([release notes](https://developer.android.com/jetpack/androidx/releases/compose-material3), checked 2026-12-22, and the annotations in the resolved AAR).
- Stable, no opt-in: `MaterialExpressiveTheme`, `MotionScheme.expressive()`, emphasized type styles, `HorizontalFloatingToolbar`, `ButtonGroup`, `ToggleButton`, `SegmentedListItem`, `LargeFlexibleTopAppBar`, wavy progress.
- Experimental (`ExperimentalMaterial3ExpressiveApi`): `LoadingIndicator`, `MaterialShapes` and `toShape`. Use them, with the opt-in in one file (`design/Expressive.kt`), so an API change touches one place. Fallback: `CircularWavyProgressIndicator` and `RoundedCornerShape`.
- Material's `ModalBottomSheet` needs a second experimental opt-in (`ExperimentalMaterial3Api`), so the currency sheet is a stable `Dialog` anchored at the bottom, with a Close button and no drag.
- No new dependency, font or icon library. `graphics-shapes` comes with material3. The few icons (back, phrases, rate, phone, swap, close, search, flip, delete, offline) are hand-written vector drawables.

## Colour
Dynamic colour is **off**: the city's colour says where you are, contrast stays known and screenshots stay stable. Light and dark follow the system.

City themes change the primary and primary-container roles. A city names one with `"theme"` in `city.json` (content, so a new city needs no code); none or unknown means `jade`, which also colours screens that have no city.

| Theme | City, shape | Light: primary, on, container, on | Dark: primary, on, container, on |
|---|---|---|---|
| `jade` | Hanoi, `Flower` (lotus) | 00695C, FFFFFF, 9EF2DF, 00201B | 82D5C3, 003730, 005046, 9EF2DF |
| `vermilion` | Ho Chi Minh City, `VerySunny` | A8371F, FFFFFF, FFDAD3, 3E0500 | FFB4A4, 640F00, 872008, FFDAD3 |
| `sea` | Ha Long, Da Nang, `ClamShell` | 00639A, FFFFFF, CEE5FF, 001D32 | 96CCFF, 003353, 004A76, CEE5FF |
| `lantern` | Hoi An, `Oval` | 7C5800, FFFFFF, FFDEA6, 271900 | F7BD48, 412D00, 5E4200, FFDEA6 |

Shared neutrals, light / dark: surface FFF8F4 / 17130F, onSurface 1F1B17 / ECE0D9, onSurfaceVariant 4F4539 / D3C4B4, surfaceContainer F7ECE2 / 241F1A, outline 817567 / 9C8F80. Secondary and tertiary follow primary-container and onSurfaceVariant; error roles keep Material's defaults. Every role that a component reads is set, so no baseline purple remains. Text pairs above are at least 6:1.

The window background in `values` and `values-night` is the surface colour, so start-up does not flash.

## Type
The system font (Vietnamese needs complete diacritics), Material's scale, and the emphasized styles set explicitly to heavier weights in `AppTheme`.

| Use | Style | Weight |
|---|---|---|
| City name on Home | `displaySmallEmphasized` | 800 |
| Converted amount | `displayLargeEmphasized`, shrinks to fit one line, never below 32 sp | 800 |
| Signboard word, show card | tile: `headlineMediumEmphasized`; card: auto size 32 to 96 sp | 800 |
| Screen and place names | `headlineMediumEmphasized` | 700 |
| Tile and row names, buttons | `titleMediumEmphasized`, `labelLargeEmphasized` | 700 |
| Body, sources | `bodyLarge`, `bodySmall` | 400 |

Line height is at least 1.3 times the size wherever Vietnamese appears, so stacked marks are not cut.

## Shape and motion
- Corners: tiles and cards 28 dp, inputs and rows 16 dp, segmented rows 4 dp inside and 20 dp at the group's ends, buttons fully round.
- Morphing comes from the components (`ToggleButton`, button press shapes). One custom morph: the swap button turns from the city shape to a circle and rotates 180 degrees.
- `MotionScheme.expressive()` for everything: spatial specs for size, position and shape, effects specs for colour and alpha. No hand-picked durations.
- A tapped tile grows into the next screen's top bar, and a row's picture into the place's header (`SharedTransitionLayout` with Navigation 3's animated content scope). Back and predictive back reverse it.
- Haptic tick on keypad keys, swap and city change.
- Reduce motion: when the animator duration scale is 0, changes are instant: no rotation, rolling digits, shared transition or looping indicator. Compose honours the scale for its animations (assumption, check on the phone); anything custom reads it.

## Shared components
- **Tile art**, the placeholder wherever a photo is missing: a container-colour field with one large city shape in primary at 24% alpha, anchored top end and cut by the edge; rotation and offset come from a hash of the id, so each item looks different and never changes. Category tiles add the signboard word bottom start. It is decorative. A photo, when there is one, replaces it.
- **Signboard words**, `"localName"` per category in `city.json`, marked `vi-VN`: historical "Di tích", worship "Chùa · Đền", markets "Chợ · Ẩm thực", medical "Y tế", stays "Chỗ ở". A native speaker checks them (product risk). No word: shape only.
- **Show card** (full screen, to hold up to someone): surface inverted for glare, the Vietnamese centred and as large as fits, English small below, maximum window brightness and screen kept on while open. "Turn to face them" rotates the content 180 degrees. Close button bottom centre; Back closes. Enters with a spatial spring from the tapped row.
- **Top bar**: `LargeFlexibleTopAppBar` with an icon Back button, title and subtitle, collapsing on scroll. Replaces the text "Back".

## Flows
```mermaid
flowchart LR
  Home --> Category --> Place
  Home --> Phrases --> Show[Show card]
  Home --> Currency
  Home --> Numbers[Key numbers]
  Home --> About
  Place --> Maps[maps app]
  Place -. when it has a local name or address .-> Show
  Numbers --> Dialler
```

## Screens
Common: edge to edge; content scrolls under the bars; the window resizes for the keyboard (`adjustResize`, `imePadding`); nothing needs a network unless said; no clipping at 200% text; targets at least 48 dp; meaning never by colour alone. Loading: `ContainedLoadingIndicator` with "Loading" read aloud.

### Home
```
[City name, large]                (About)
(Hanoi) (Ho Chi Minh City) (Da Nang) (Hoi An)
+-------------------------------+
| shape            Di tích      |   first category, full width
| Historical places             |
+---------------+---------------+
| Chùa · Đền    | Chợ · Ẩm thực |
+---------------+---------------+
| Y tế          | Chỗ ở         |
+---------------+---------------+
      [ Rate | SOS ]  (Phrases)      floating toolbar
```
- City switcher: `ToggleButton`s in a `FlowRow`, one tap; absent with one city. The choice is saved on the phone and restored on the next start. Switching cross-fades the colour scheme and tiles.
- `HorizontalFloatingToolbar`, bottom centre: "Currency" and "Key numbers" with icon and label, "Phrases" as its floating action button. At font scale 1.5 and above, icons only, labels kept for TalkBack and long press. The grid's bottom padding clears the toolbar. A tool that is not built is not shown; Itinerary and Nearby join the toolbar when built.
- One column of tiles at font scale 1.3 and above. Empty category: no tile.
- States: loading; guide; broken city: a tile-art panel with "This city's guide could not be opened." and the other cities as buttons, the toolbar still works.
- TalkBack: city name is a heading; switcher announces selected; a tile reads "Historical places, button" then the Vietnamese word; order is city, switcher, tiles, toolbar.

### Place list
Top bar: category name, subtitle "<city> · <n> places". `SegmentedListItem` rows: a 72 dp tile art or photo in the city shape, name, two lines of the description.
- TalkBack: one button per row, name then description.

### Place
Header of tile art (160 dp) or photo (220 dp) with its credit, then name, about, address in a card (selectable), "Source: <site name>" as a link to the full address and "Checked 2 Dec 2026" in the phone's date style. A full-width "Open in maps" button stays at the bottom, in thumb reach.
- "Show to a driver" opens the show card with the local name and address. It appears only when the place has `"localName"` or an address; the English name alone would not help a driver.
- No maps app: snackbar "No maps app found. Address copied."
- TalkBack: the name is the heading; a photo is described by the place name; tile art is silent; the link reads "Source, <site>, opens in browser".

### Key numbers
One large card per number, at least 88 dp: name, digits in `displaySmall`, phone icon. Emergency numbers (police, fire, ambulance) use the error-container roles and come first, from the data's order.
- A tap opens the dialler; the app never calls. No dialler: "This device cannot make calls."
- TalkBack: "Police, 113, open dialler", digits one by one.

### Currency
```
 250,000 VND            amount, grouped as typed
      (swap)
    810 INR             hero result, "Rate of 22 Dec 2026"
 [20k] [50k] [100k] [500k]        common notes
 [1][2][3]
 [4][5][6]
 [7][8][9]
 [000][0][⌫]   and "." for the other currency
 Rates by Exchange Rate API
```
- The keypad is custom because VND amounts need a "000" key within thumb reach; the system keyboard has none. Physical keyboards type into the same amount. Holding delete clears.
- The second currency is a button opening a bottom sheet with search; INR, USD and EUR on top; the choice is remembered.
- Result digits roll on change; swapping rotates the swap button and the two rows trade places. Note chips enter that amount.
- States: fresh; refreshing with a rate (thin wavy progress, result stays); stale or offline: a tonal strip with an icon, "Offline. Rate of <date>." and "Try again"; no rate and offline: "Connect once to get today's rate." with "Try again", no result, keypad disabled; empty amount: "0" placeholder, no result.
- At 200% text or a short window the screen scrolls and the note chips wrap; the result stays above the keypad.
- TalkBack: result and date read as one, announced politely 1 second after typing stops; keys read "1", "three zeros", "delete"; the swap button reads "Swap currencies"; the amount reads with its currency.

### Phrases
A search field, then `SegmentedListItem` rows under headings Greetings, Food, Shopping, Getting around, Help: Vietnamese large, "Say it like", English. A tap opens the show card. The whole bundled phrasebook is listed with no typing. Under the list, the helper card "What do I say?" for anything else.
- No match while searching: "No phrase for that yet." with the groups.
- Helper states: checking, ready, can download, downloading (wavy progress), unavailable. With no model it says so in one line and answers from the phrasebook. Its answer is a row like the others, marked with its source.
- Free translation (later, #14): before the model is downloaded, "Download Vietnamese (about 30 MB)"; offline without it, "Connect once to download."
- TalkBack: Vietnamese text is marked `vi-VN`; headings are headings; a row reads English first, then Vietnamese, "show full screen"; a new answer is announced.
- Gap for content: Help has no phrases yet (help, hospital, "take me to this address").

### Itinerary (not built)
Days in date order, entries as segmented rows (time, title, note, optional place); "Add" is the toolbar's floating button; delete asks first. Empty: "No plans yet." with "Add the first one". Save fails: "Could not save. Try again.", the form keeps the text. Entries never leave the phone. Day headings are headings, fields have visible labels, errors are announced.

### Nearby (not built)
The city's places by distance with "Open in maps". Location only on "Sort by distance", after a sheet: "Your location is used to sort places by distance. It stays on this phone." with "Continue" and "Not now"; coarse only. Denied: usual order with the button; denied for good: opens system settings; no fix: "Could not find your location." with "Try again".

### About
Reached from the top of Home. Segmented groups: version, privacy, rates, sources (one linked row per site, not every address), licences. Section names are headings; links read their destination.

## Trip edition
Screens for F7 to F9. The idea is a travel journal that fills itself: each day is a page, each thing done gets a stamp. Colour, shape, type, motion and the show card are the ones above; no new library, font or icon set.

### Navigation
- With a plan, the start screen is **Today**. Without one it is Home, unchanged, and no Today entry is shown.
- Today's top bar has "All places" (Home) and "Checklists". Home has a "Checklists" button after the section buttons. Home gains up to four section buttons above the tiles, wrapping at large text: **Eat**, **Shoot**, **Trending**, **Know**, each for the chosen city, hidden when the city has no entry of that kind.
- The floating toolbar is unchanged. Back from any section returns to where it was opened.

```mermaid
flowchart LR
  Today --> Place
  Today --> Eat & Shoot & Know
  Today --> Home --> Eat & Shoot & Trending & Know
  Today --> Checklists
  Home --> Checklists
  Eat --> Show[Show card]
  Shoot --> Place
```

### Today
The sample below uses a made-up plan.
```
<- Day 2
Wed 14 Apr · Da Nang
( 1 )(*2*)( 3 )( 4 )                  day strip
| 1  Train to Da Nang                  stops, a timeline
| 2  Cham Museum                    >  numbers in the city shape
[ Wear and pack ]  poncho · grippy shoes
[ Eat today ]      mi Quang, banh xeo      See all >
[ Capture ]        2 of 7  ~~~~~~----      See all >
[ Watch out ]      sea is rough in winter
```
- The screen takes the day's city theme.
- **Day strip:** `ToggleButton`s, today marked with a dot and the word "Today" for TalkBack; any day can be opened. The strip wraps, so no day is off screen.
- **Stops:** the plan's order. A stop with a place opens it; plain text (a flight) does not. A check marks it done, with a haptic tick; done stops are struck through.
- **Wear and pack:** the day's own line from the plan, then the city's `pack` tips. Items are not ticked here.
- **Eat today:** the plan's note of meals already covered ("Breakfast and lunch are covered"), then up to three dishes of the day's cities.
- **Capture:** shots of the day's places, with a wavy progress bar of those ticked; up to three shown.
- **Watch out:** `scam`, `dress`, `safety` and `hours` tips of the day's places and cities, place ones first, at most four, then "See all".
- A card with nothing to show is absent, never empty.

| State | What shows |
|---|---|
| Before the first day | "<n> days to go" and the day strip to preview any day |
| During | As above; the app opens on the phone's current date |
| After the last day | "Trip done", the count of shots captured, "All places" |
| No plan | The app opens on Home; About loads a plan file (at most 64 KB) or removes it. A file that is not a plan keeps the plan already there |
| Plan unreadable | Home, with a snackbar "Your day plan could not be read." |
| A stop names a missing place | The stop shows its id as text; the rest works |

TalkBack: the strip announces "Day 2" or "Day 2, today" and whether it is selected; each card title is a heading; a stop's check reads "Stop 2 of 4, Cham Museum" and its checked state.

### Eat
Top bar "Eat in <city>". A search field, then `SegmentedListItem` rows: English name, Vietnamese name marked `vi-VN`, then the price (too long for the end of a row). A row expands in place: about, **In it** (`contains`), **Order** (`order`), source and date, and "Show to the waiter", which opens the show card with the Vietnamese name.
- Above the list, filter chips "No meat" and "No fish sauce" appear only once every dish in the city says so in data; until then **In it** is the answer and nothing is filtered, so no dish is wrongly called safe.
- Empty search: "No dish for that."

### Shoot
Top bar "Capture <city>", subtitle "<done> of <total>". A staggered grid (one column at font scale 1.3 and above) of tile-art cards: shot title, place name, a light label ("Sunset", "Night"). A tap opens a bottom-anchored dialog: **The shot**, **Light**, **Framing**, **Rules**, source and date, "Open the place", and **Got it**.
- "Got it" stamps the card: a `MaterialShapes` seal with a check springs on. With animations removed it simply appears. "Undo" in the dialog removes it.
- Filter: "All", "To do", "Done". "To do" empty: "Everything here is captured."

### Trending
Cards, one per entry: name, about, **Seen:** where, date checked, "Source" link. A line at the top: "What people were sharing when this was checked. It changes fast."

### Know
Tips of the city grouped by kind under headings, in this order: safety, scams, money, transport, dress, etiquette, prices, hours, what to pack, tricks. Chips jump to a group. Each tip shows its source and date on expand.

### Place
Under the address card, only when the data has them: **Good to know** (the place's tips) and **Capture here** (its shots, with the same stamp). "Open in maps" stays at the bottom.

### Checklists
Opened from Today's top bar (checklist icon, spoken "Checklists") and from Home's section buttons; it is about the trip, so it does not change with the city and uses `jade`. Back returns to where it was opened.
```
<- Checklists
(ring)  12 of 30 done
Documents
| [ ] Passport                         |
|     Valid 6 months past entry, ...   |
| [x] Travel insurance                 |
Money / Phone / Clothes / Creator kit
Mine
| [ ] Lucky hat                    (x) |
Where the notes come from
Source: <site> · Checked <date>
                          [ + Add item ]
```
- **Progress** counts every row, own items included: a `CircularWavyProgressIndicator` (flat with animations removed) beside "<done> of <total> done". All ticked: the ring is replaced by the seal with a check, which springs in once; with animations removed it simply appears.
- **Rows** are segmented, checkbox first, the text, and a note line under it when the data has one. The whole row ticks, with a haptic tick. Own rows end with a delete button.
- **Add item** is the floating button. It opens a dialog with one labelled field, "Add" (off while the field is blank) and "Cancel"; the keyboard's Done also adds. The item goes to "Mine", which is absent until it has one. At most 100 characters.
- **Delete** removes the item and its tick at once; the snackbar "Removed <text>" has "Undo", which puts it back where it was, ticked if it was. The offer survives rotation; leaving the screen or deleting another item ends it.
- **Sources:** a note that states a fact has a source and date in the data; each source is listed once under the groups as a link.
- **States:** loading; the lists; nothing needs a network. Saving fails: "Could not save. Try again.", the tick stays as it was and the dialog keeps the typed text.
- **Large text and short windows:** one scrolling column; the last source can be scrolled clear of the floating button.
- TalkBack: the title and group names are headings; a row is one checkbox, "Passport, not checked", followed by its note; the delete button reads "Delete <text>"; the progress is one node, "12 of 30 done"; the ring and seal are silent.

### What the screens need
For the architect; names are a proposal.

| Data | Fields | Where |
|---|---|---|
| Day plan (private, never committed) | start date; per day: city ids, stops (place id or text), a pack line, a meals line | the phone |
| Checklists | group, item id, text, optional note with its source and date | `assets`, public |
| Ticks | ids of stops done, shots captured, items checked; own items | DataStore on the phone |

The date comes from the phone's clock in its own time zone; tests pass it in.

## App icon
An adaptive icon with a monochrome layer: the lotus shape on jade. The system splash shows it.

## Acceptance, every changed screen
- Screenshot references: light, dark, 200% text, one short window; Home also in all four city themes. The owner sees them before they are committed.
- On the phone: TalkBack order and labels as above, "Remove animations" on, airplane mode, one-handed reach of every main action.
- A price converted and a phrase on screen in at most 3 taps from Home, plus typing.

## Build order
1. Theme: `MaterialExpressiveTheme`, city palettes, type, shapes, window background, keyboard resize.
2. Home: tile art, signboard words, city switcher with saved choice, floating toolbar.
3. Phrases list and the show card.
4. Currency: keypad, hero result, note chips, offline strip, currency sheet.
5. Place list and place, with readable sources and dates and "Show to a driver".
6. Key numbers and About.
7. Shared transitions, swap morph, rolling digits, haptics, reduce-motion check.
8. App icon and splash.

## Assumptions and open questions
- Signboard words and every phrase need a native speaker's check.
- "Show to a driver" needs Vietnamese names or addresses in the city data (#12); today's data has none.
- Not tried with users. The test is the owner using it on the phone before departure.
