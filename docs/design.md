# Design

Figma file: none.

## Design language
Image-led category cards and a card view per place, as in the old app, redrawn in Material 3.

## Flows
Categories, list, place. Currency, translation, getting around and itinerary are reached from the first screen.

## Screens
Common to every screen: a top bar with the screen name and Back; content scrolls; nothing needs a network unless said so; text follows the system size up to 200% without clipping; touch targets are at least 48 dp; light and dark follow the system. While data loads, a progress indicator with the label "Loading".

### Home
The city name, a grid of category cards (image with the name below), then tool rows: Currency, Phrases, Itinerary, Nearby. Key numbers and About are in the top bar. The city name opens a city picker only when there is more than one city. A tool that is not built yet is not shown.
- Broken city data: "This city's guide could not be opened." with the other cities, if any.
- Accessibility: the city name is a heading; each card reads as one button with the category name; the image is decorative.

### Place list
Image-led rows: photo, name, one line of the description.
- No photo: a plain placeholder, same size.
- Empty category: the category is not shown on Home.
- Accessibility: each row is one button, read as name then description; the photo is decorative.

### Place
Photo with its credit, name, about, address, "Open in maps", "Source: …, checked <date>".
- No maps app: "No maps app found. Address copied." and the address is copied.
- Accessibility: name is a heading; the photo's description is the place name; the address can be selected and copied.

### Key numbers
A list of name and number. A tap opens the dialler with the number filled in; the app never calls.
- No dialler: "This device cannot make calls." The number stays visible.
- Accessibility: each row reads "Police, 113, open dialler"; digits are read one by one.

### Currency
Amount field, "VND → INR" with a swap button, the result in large text, "Rate of <date>", the link "Rates by Exchange Rate API". The second currency is chosen from a list and remembered.
- Fresh: rate under 2 days old.
- Stale or offline: the result stays; "Offline. Rate of <date>." and "Try again".
- No rate yet and offline: "Connect once to get today's rate." with "Try again"; no result.
- Empty amount: no result. Text that is not a number cannot be typed.
- Accessibility: the result is announced when it changes; the swap button reads "Swap currencies"; the date is part of the result's description.

### Phrases
Search field, phrases grouped by moment (food, getting around, shopping, help). Each shows Vietnamese in large text, how to say it, and the English. A tap shows one phrase full screen, to hold up to a local. The on-device helper sits above the list when the model is there.
- No match: "No phrase for that yet." with the groups.
- Model absent: the helper is not shown; the list works.
- Free translation (later, #14): before the model is downloaded, "Download Vietnamese (about 30 MB)"; offline without it, "Connect once to download."
- Accessibility: Vietnamese text is marked as Vietnamese so a screen reader pronounces it; the full-screen view closes with Back.

### Itinerary
Days in date order, each with its entries (time, title, note, optional place from the guide). "Add" opens a form; a tap edits; delete asks first.
- Empty: "No plans yet." with "Add the first one".
- Save fails: "Could not save. Try again." and the form keeps the text.
- Entries stay on the phone and are never sent anywhere.
- Accessibility: day headings are headings; every field has a visible label; errors are announced.

### Nearby
The city's places sorted by distance, each with the distance, and "Open in maps". Location is asked only on the button "Sort by distance", after a sheet: "Your location is used to sort places by distance. It stays on this phone." with "Continue" and "Not now". Coarse location only.
- Not asked or denied: the list in its usual order with the button.
- Denied for good: the button opens the app's system settings.
- Location off or no fix: "Could not find your location." with "Try again".
- Accessibility: the distance is read as part of the row; the sheet moves focus to its text.

### About
Version, licences, text and photo sources, the rate provider, and that nothing typed leaves the phone.
- Accessibility: section names are headings; links read their destination.
