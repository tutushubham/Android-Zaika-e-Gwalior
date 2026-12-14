# Product

## Vision
Gwalior Jharokha is a city guide for people visiting Gwalior, in Hindi and English. Success: it is published on Google Play and every feature works on a current Android phone.

## Scope
Decided by the owner on 2026-12-14: keep all features and ship on Google Play. The existing Java app, its structure and its package name `com.iiitm.android.gwalior_tourism` are kept. New features are out of scope.

## Requirements
| ID | Requirement | Permission; if denied or unavailable |
|---|---|---|
| F1 | Splash, then a choice of Hindi or English; every screen follows it | none |
| F2 | Historical places, worship places, hotels, medical places and nearby places, each with a list and a detail screen | none |
| F3 | Key numbers open the dialler | none |
| F4 | Public toilets list and a map of nearby ones | location; the list still works and the map says why it has no position. Offline: a message, not a crash |
| F5 | Nearest facilities (police, ATM, fuel and so on) open in the maps app or dialler | none |
| F6 | About screen | none |
| R1 | Meets Google Play policy: current target SDK, privacy policy, data safety form, location disclosure | |
| R2 | Text, photos and code shipped are ones we may distribute, with the notices their licences ask for | |

## Open questions
- Was the app ever published, and where is its signing key?
- May the other contributors' work, the photos and the descriptions be shipped?

## Research
The first audit, from reading the code, is on [ai-factory#114](https://github.com/tutushubham/ai-factory/issues/114).
