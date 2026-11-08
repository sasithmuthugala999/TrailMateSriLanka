# CW1 requirement mapping

| Coursework requirement | Implementation location |
|---|---|
| Kotlin + Jetpack Compose | `MainActivity.kt`, Compose dependencies in `app/build.gradle.kts` |
| Responsive UI and navigation | Compose `LazyColumn`, `LazyRow`, bottom navigation, `AnimatedContent` transitions |
| Room persistence and CRUD | `data/local/Entities.kt`, `TrailMateDao.kt`, `TrailMateDatabase.kt`, `data/repository/TrailMateRepository.kt` |
| Offline access | Trips/journal/favourites are stored in Room; no network needed to read local records |
| Camera | `ActivityResultContracts.TakePicturePreview` in `MainActivity.kt`; bitmap saved in app-private files |
| GPS + permissions | `location/LocationHelper.kt`, runtime permission launchers in `MainActivity.kt` |
| Remote API + JSON | `data/remote/WeatherApi.kt` uses Retrofit/Gson with Open-Meteo JSON |
| Coroutines | Suspend API calls and `viewModelScope.launch` in `TrailMateViewModel` |
| Validation and UI states | Trip/journal forms, weather loading/error/retry, empty states |
| Testing | `TripValidationTest.kt` (run locally; results not pre-verified) |

## Architecture overview

Compose screens → `TrailMateViewModel` → `TrailMateRepository` → Room DAO/database for persistent data. Weather requests flow from the ViewModel through the repository to Retrofit/Open-Meteo. `LocationHelper` obtains device coordinates only after permission is granted.

## Database relationships

The current schema has three independent tables (`trips`, `journal_entries`, `favourites`). There is not yet a normalized trip-to-itinerary relationship; adding an `itinerary_items` entity with a foreign key to `trips.id` is a recommended extension if the assessment requires multi-stop itineraries.

## UI/UX enhancement checklist
- [x] Looping muted Sri Lanka landscape hero video with image fallback and cinematic text overlay.
- [x] Photo-led animated splash screen and travel tagline.
- [x] GPS-based nearest curated destinations with approximate distances.
- [x] Google Maps handoff for a wider nearby-place search.
- [x] Device-local sign-up/sign-in/sign-out; salted PBKDF2 password hashing.
- [ ] Run Gradle sync/build and test video playback on the target emulator/device.
- [ ] Test GPS permission grant/deny, Maps availability, sign-up/sign-in and sign-out on the target device.
- [ ] If cloud authentication is required by the lecturer, configure Firebase Authentication and replace local auth.


## Final UI/UX reliability pass

- [x] Animated forest/tree silhouette and drifting leaf details on splash and authentication screens.
- [x] Login fields use explicit readable text, label, cursor, border and background colors.
- [x] Video hero has loading status, retry control and photo fallback when streaming fails.
- [x] GPS request has a last-known-location fallback and explains when device location is unavailable.
- [x] Live weather condition, temperature, humidity and wind are shown after GPS succeeds; retry is available.
- [ ] Run Gradle sync/build and test live GPS, video playback and weather on a real device/emulator with internet.
