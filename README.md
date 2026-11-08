# TrailMate Sri Lanka — Android coursework project

A Kotlin + Jetpack Compose travel companion prepared for the NIBM Mobile Application Development CW1 requirements.

## Current feature set

- Premium forest-green / cream travel UI, custom launcher icon, cinematic pinned YouTube background on Discover, animated tree/leaf overlay, destination cards, animated screen transitions and bottom navigation.
- Discover and Explore screens with destination details and favourites.
- Room database with entities and DAO operations for trips, journal entries and favourites.
- Trip create/read/update/delete, including required-field and budget validation.
- Travel journal with camera capture, image saved to app-private storage, notes and optional GPS coordinates.
- Runtime camera and location permissions; denial messages do not block the rest of the app.
- Live weather JSON fetched from the public Open-Meteo API through Retrofit/coroutines for either the current GPS location or a selected destination.
- Offline viewing of locally saved trips and journal entries.
- Loading, error, empty states and retry action for weather.
- Basic unit tests for trip form validation.

## Open in Android Studio

1. Install Android Studio and a JDK 17-compatible Android Studio version.
2. Extract this ZIP.
3. In Android Studio choose **Open**, then select the `TrailMateSriLanka` folder (the one containing `settings.gradle.kts`).
4. Allow Gradle sync. Use Android SDK Platform 35 and install the SDK components Android Studio requests.
5. Run on an emulator or Android device. For camera and GPS testing, a physical device or emulator with configured camera/location works best.

## Build and test

From the project root, after Android SDK and Gradle dependencies are available:

```bash
gradle assembleDebug
gradle testDebugUnitTest
```

If your Android Studio installation uses the Gradle wrapper, use `./gradlew` (macOS/Linux) or `gradlew.bat` (Windows) after generating/adding a wrapper for the installed Gradle version. This source bundle does not include a wrapper JAR.

## Remote API

Weather uses Open-Meteo's public forecast endpoint (`https://api.open-meteo.com/v1/forecast`). No API key is embedded. Current-location weather uses GPS coordinates only after the user chooses a location-dependent action and grants permission. Destination weather uses the selected destination’s curated coordinates and does not need GPS permission. Network failure displays an error and retry action.

## Data design

- `trips`: trip title, destination, dates, budget, notes and created timestamp.
- `journal_entries`: title, note, app-private photo path, optional latitude/longitude and timestamp.
- `favourites`: destination ID/name and saved timestamp.

The Room database is local-first. Saved trips/journal entries can be read without an internet connection. The current version does not upload or sync personal entries to a cloud backend.

## Important limitations to address before final submission

- The destination imagery uses remote Unsplash image URLs; remote images need internet. Replace with properly licensed bundled assets if the submission must display imagery offline.
- The destination catalogue is a curated local list; only weather is live remote JSON data.
- The camera uses Android's system camera capture contract and stores the returned captured bitmap in app-private files.
- GPS is attached to a journal entry when the location is successfully obtained; the user can still use most screens without granting location.
- This is a coursework source implementation, not a published production service. Run a complete Gradle build and device test in Android Studio before submission. Do not claim tests passed until they have run on your machine.
- Before final submission, consider adding a dedicated itinerary-item table with trip foreign key, automated Room instrumentation tests, UI tests, and an optional authenticated backend if your lecturer expects remote persistence for user data.

## Coursework demonstration flow

1. Show Discover and open a destination card.
2. Save a destination to favourites.
3. Create a trip with dates and budget; edit it and delete it to demonstrate CRUD.
4. Turn off internet and show that saved trips and journal entries remain accessible.
5. Open Journal, capture a camera photo, add a title/note and attach GPS if permission is granted.
6. Open Explore, allow location, and fetch live weather; demonstrate the loading/error/retry state if network is unavailable.
7. Explain Room entities/DAO, Retrofit JSON model, coroutines, runtime permissions and validation.

## Package

`com.trailmate.srilanka`

## Enhanced experience (v1.1)

- The Discover feed uses the supplied YouTube video (`IPpiw_LWDBA`) as a pinned muted background behind the scrolling content, rather than inside a card. A Sri Lanka landscape photo remains underneath as a fallback.
- The app icon is a custom adaptive TrailMate compass/star mark. Splash/login and the Discover background use animated forest silhouettes and drifting leaf particles; screen navigation uses animated transitions.
- Destination detail can request live weather for that destination’s own latitude/longitude. The result includes the selected place name, so checking Ella weather does not silently use the emulator’s current location.
- Login/register fields use readable dark text on light fields.
- Authentication remains device-local for this coursework version. It is not a production cloud identity service.

## Latest visual and weather updates

- The Discover screen uses the supplied YouTube video (`IPpiw_LWDBA`) as a pinned, muted background behind the scrolling feed (not as a destination card). Android WebView embeds the YouTube player because Media3 ExoPlayer does not play YouTube watch URLs directly. The video requires internet and the video owner must allow embedding; autoplay can still be restricted by YouTube/device policy. A Sri Lanka landscape photo remains behind the player as a visual fallback.
- The Discover home has a dark cinematic gradient, animated forest/leaf overlay, animated screen transitions, and a custom adaptive TrailMate launcher icon.
- Destination detail now requests weather using that destination's own latitude/longitude (e.g., Ella or Mirissa), rather than always requesting the emulator's current location. The returned weather text names the destination.
- Current weather is fetched from the Open-Meteo API. Network access is required for live results. Location permission is only needed for the current-location weather and nearby places; checking weather for a curated destination does not require GPS permission.

## Emulator test notes

1. Start an emulator with Google APIs, connect the emulator to the internet, and open Chrome inside it to confirm connectivity.
2. To test current location, open Device Manager → emulator menu → Extended controls → Location and set a simulated point, then grant TrailMate location permission.
3. To test destination weather, open any destination and tap **Check live weather for [destination]**. This should request weather for the destination's curated coordinates, independent of the emulator GPS point.
4. The YouTube background is muted to support autoplay. If YouTube blocks playback or the selected video disallows embedding, the landscape image underneath remains visible; check that the video is embeddable and that the emulator has internet access.

A full Android Gradle build and emulator runtime test have not been run in this environment; verify these on Android Studio before treating this ZIP as release-ready.


## Latest visual and reminder improvements (v1.2.0)

- The cinematic YouTube embed is now confined to the top hero area; it scrolls away with the hero instead of remaining behind lower text and destination cards. The embed requests muted autoplay, no controls, and looping. YouTube can still prevent playback if the clip disallows embedding or the emulator/network blocks it; a successful Android runtime playback test has not been performed in this environment.
- Home-feed sections reveal with fade/slide/expand motion as they enter the feed. The forest canopy and floating leaf motion remain part of the hero treatment.
- Weather cards animate according to the selected place's live condition (rain streaks, sun rays, or wind lines). The displayed condition and measurements still come from the Open-Meteo API response for the selected destination coordinates or the current GPS coordinates.
- The launcher icon is a custom TrailMate mountain/trail mark and the launcher label is `TrailMate`.
- Saving a future trip schedules a WorkManager reminder for 9:00 AM on the day before the trip. Android 13+ requires notification permission; reminders may not appear if permission is denied, notifications are disabled, or the device restricts background work. Trip dates must be entered as `YYYY-MM-DD`.

## Build verification

This package was checked for archive integrity and XML well-formedness. A full Android Gradle build and emulator playback/notification test could not be run in the packaging environment because Gradle/Android SDK tooling was unavailable. Run Gradle Sync and test the YouTube embed, weather API, and notification permission flow on your configured emulator before treating it as release-ready.


## TrailMate Toolkit (expanded features)

The Toolkit tab adds: 
- Live currency conversion to LKR using the public ExchangeRate-API endpoint (indicative rates; online required).
- Online English-to-Sinhala / English-to-Tamil phrase translation through MyMemory (machine translation can be imperfect).
- Group-expense splitting with a shareable summary.
- Destination sunrise/sunset, daily maximum UV index, and US/European AQI from Open-Meteo forecast and air-quality endpoints.
- Sri Lanka transport guidance, destination food/stay planning tips, and accessibility/safety checklists. These are general guides, not verified live listings.
- Progress achievements based on locally saved trips, journal entries and favourites.
- Shareable trip passes with a generated QR code; the QR contains trip text only and is not a booking, tracking or secure ticket.

Internet access is required for live exchange rates, translation, and environmental data. If a request fails, the app displays an error instead of inventing live values. QR generation works locally.
