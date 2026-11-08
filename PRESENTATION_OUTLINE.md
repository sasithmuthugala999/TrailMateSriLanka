# TrailMate Sri Lanka — CW1 presentation / viva outline

## 1. Problem and target users
Travel planning is scattered across notes, maps and photos. TrailMate gives Sri Lankan travellers one place to discover destinations, save trip details and record memories, including when offline.

## 2. Main user journey
Discover a destination → save it as a favourite → create a trip with dates and budget → capture a journal memory → optionally attach GPS → check live weather when connected.

## 3. Architecture
- UI: Kotlin Jetpack Compose screens and reusable cards/forms.
- State: `TrailMateViewModel`, `StateFlow`, `viewModelScope`.
- Local persistence: Room database, DAO, repository.
- Remote data: Retrofit + Gson + Open-Meteo JSON forecast endpoint.
- Hardware: Android system camera capture contract and Google fused location provider.

## 4. Data model
- `TripEntity`: id, title, destination, start/end dates, budget, notes, createdAt.
- `JournalEntity`: id, title, note, photo path, optional latitude/longitude, createdAt.
- `FavouriteEntity`: destination ID/name and savedAt.

## 5. Coursework evidence to demonstrate
- UI/UX: dark forest-green header, cream content surfaces, animated splash, screen transitions, responsive lazy layouts, empty/loading/error states.
- Room: create a trip, edit it, delete it, restart the app and show persisted data.
- Offline: turn off internet and open saved trips/journal.
- Camera: grant permission and capture a journal photo.
- GPS: grant location permission and request current coordinates.
- API/JSON/coroutines: fetch current weather, explain Retrofit suspend API and ViewModel coroutine.
- Validation: try blank trip title or invalid budget and show field validation.

## 6. Limitations and honest scope
The current implementation stores personal trip/journal data locally and does not implement account login, cloud sync, or multi-stop itinerary items. Weather is the live remote API integration; destination catalogue content is local. Mention these as scope limitations and possible future improvements rather than claiming they are already implemented.

## 7. Likely viva questions
1. Why Jetpack Compose instead of XML layouts?
2. What are Entity, DAO, Room Database and Repository responsibilities?
3. How does Flow update the UI after a database change?
4. Why use Kotlin Coroutines for the API call?
5. How does the app behave if the internet is unavailable?
6. What happens when camera/location permission is denied?
7. Where is the journal image stored and why is app-private storage used?
8. How would you add a one-to-many relationship between trips and itinerary stops?
9. What tests have you run? Answer with the actual local test results only.

## Updated UI/UX demonstration
1. Show the photo-led splash with the tagline “Find your path. Feel the island.”
2. Create a device-local account, sign out, then sign back in to demonstrate authentication flow.
3. Show the muted looping Sri Lankan landscape video hero and explain the fallback photo for network/video failures.
4. Grant location permission and show the three closest curated destinations with approximate distances; use the Google Maps handoff for broader nearby search.
5. Explain the distinction: local account authentication is implemented for the coursework demo; it does not provide cloud accounts or password recovery.
