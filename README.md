# Weather

A small Android weather app. Search for a city, save it, and see current conditions, the next 24 hours and a 7-day forecast. Forecasts are cached locally, so saved cities still work offline, and a background job keeps them fresh.

Weather data comes from [Open-Meteo](https://open-meteo.com/), which needs no API key, so the project builds and runs as is.

| Saved cities | Search | Forecast | Dark theme | Demo |
|---|---|---|---|---|
| <img src="docs/screenshots/cities.png" width="150" alt="List of saved cities with their current temperature"> | <img src="docs/screenshots/search.png" width="150" alt="Search results in a dropdown under the search bar"> | <img src="docs/screenshots/forecast.png" width="150" alt="Forecast with current conditions, hourly and daily forecast"> | <img src="docs/screenshots/forecast-dark.png" width="150" alt="Forecast in the dark theme"> | <img src="docs/screenshots/demo.gif" width="150" alt="Searching for a city, opening its forecast and swiping it away"> |

## Building

Open the project in Android Studio Rabbit (2026.2.3) or newer, or run:

```
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

The build uses AGP 9.5, which older Android Studio versions can't sync. It needs JDK 17+ (the one bundled with Android Studio works) and Android SDK Platform 37.2, because Compose requires the 37.1 platform release or newer.

## Modern Android

- **Build:** AGP 9.5 with its built-in Kotlin support, Kotlin 2.4, KSP for Hilt and Room, a Gradle version catalog, configuration cache and build cache. `compileSdk` 37.2, `targetSdk` 37, R8 with resource shrinking for release.
- **UI:** Jetpack Compose with Material 3 1.5: `AppBarWithSearch` with the Material 3 Expressive docked search dropdown, `TextFieldState` input, pull to refresh and swipe to dismiss. Dynamic color, edge-to-edge, a themed launcher icon, and a custom shimmer built on `Modifier.Node`. Every component has a Compose preview with sample data.
- **Navigation:** Navigation 3 with type-safe, serializable keys and ViewModels scoped to back stack entries.
- **Dependency injection:** Hilt everywhere, including assisted injection to pass the city id into `ForecastViewModel` and Hilt workers.
- **Data:** Room with exported schemas, an auto-migration, `@Upsert` and Flow queries. Retrofit 3 and OkHttp 5 with kotlinx.serialization.
- **Async:** Coroutines and Flow throughout, collected with `collectAsStateWithLifecycle`, and `LifecycleStartEffect` for refreshing when a screen is shown.
- **Background work:** WorkManager periodic sync with a network constraint, initialized on demand with Hilt's worker factory.
- **Time:** `java.time` with an injected `Clock`, and `kotlin.time.TimeSource` for measuring durations. Tests use a fixed `Clock` and a `TestTimeSource` they move forward by hand.
- **Testing:** JUnit, MockK, Turbine and kotlinx-coroutines-test, covering the use cases, ViewModels, repositories and the network interceptor.

## Architecture

Single module, split into packages by layer:

```
ui/       Compose screens, ViewModels, theme
domain/   models, repository interfaces, use cases (no Android dependencies)
data/     repository implementations, remote (Retrofit) and local (Room) data sources
sync/     WorkManager job that keeps the cached forecasts fresh
di/       Hilt modules
```

The flow is `Screen -> ViewModel -> UseCase -> Repository -> DataSource`. The domain layer sees one repository per concern, `CityRepository` and `ForecastRepository`, and doesn't know where the data comes from. Their implementations in `data/repository` sit on top of a remote data source (`DefaultCityRemoteDataSource`, `DefaultForecastRemoteDataSource`) and a local one (`DefaultCityLocalDataSource`, `DefaultForecastLocalDataSource`).

Forecasts are offline-first. The repository always reads from Room, and `refreshForecast` is the only call that goes to the network: it fetches and replaces the cached forecast. Business rules stay in use cases:

- `RefreshForecastUseCase` decides when to refresh, skipping the request when the cached forecast is less than 15 minutes old.
- `ObserveForecastUseCase` reads the forecast from Room and drops hours and days that are already in the past. "Now" is computed in the city's time zone, not the device's.
- Screens only observe Room, so data appears instantly from cache and updates when a refresh lands.
- `ObserveStaleForecastsUseCase` flags forecasts that haven't been updated for over an hour, and the screens show how old they are. It checks again every minute, because a forecast goes stale without anything in the cache changing.

Forecasts are refreshed in two places:

- `ForecastSyncWorker` runs every 15 minutes when there's a network connection and refreshes every saved city, whether the app is open or not. It's scheduled on app start as unique periodic work, with `UPDATE` so relaunching the app doesn't push the next run back.
- Screens refresh stale forecasts when they start, because WorkManager can delay the job, for example in Doze.

## Analytics

A fake analytics layer that stores events in the `analytics_events` table instead of sending them anywhere. Events are a sealed `AnalyticsEvent` type, so each one carries typed fields rather than a name and a map of strings:

- `ScreenView` every time a screen is shown, including when navigating back to it.
- `TimeToInteractive` from opening a screen until its content is on screen: the saved cities loaded, or a forecast shown.
- `ApiResponse` with the endpoint, status code and duration of every API call, recorded by an OkHttp interceptor. A failed call has no status code.
- `CityClick` for saved cities and search results.

Tracking is fire and forget. `AnalyticsRepository` writes on an application-scoped coroutine and drops an event rather than crashing if the write fails. A real implementation would add a remote data source that uploads events in batches. The table can be browsed in Android Studio's Database Inspector, for example:

```sql
SELECT endpoint, COUNT(*), AVG(durationMs) FROM analytics_events WHERE type = 'API_RESPONSE' AND statusCode IS NOT NULL GROUP BY endpoint
```

## Decisions and trade-offs

- **Open-Meteo.** No API key means the project runs right after cloning. Its free tier is for non-commercial use only, so a production release would need the paid plan, called through a backend.
- **Single module.** Packages by layer keep things simple at this size. With more features or more people working on it, the next step would be `core` and `feature` modules.
- **A use case for every rule, even thin ones.** `SaveCityUseCase` only delegates, but ViewModels then depend on use cases alone, and logic added later doesn't touch them.
- **Room as the single source of truth.** Screens never wait for the network. They show what's cached, and refreshes write to Room, which updates the screens.
- **Picking a search result saves the city.** Forecasts are cached against saved cities, so opening one from search adds it to the list. Swipe a card to remove it.
- **Background sync every 15 minutes.** That's the shortest interval WorkManager allows, picked to show the mechanism. The worker forces the refresh because runs land right around the 15 minute cache age. A real release would sync less often.
- **A custom shimmer instead of a library.** Accompanist's placeholder library is deprecated, and a small `Modifier.Node` that fades the placeholders does the job without a dependency.
- **Material Symbols as vector drawables.** Only the icons the app uses, instead of the large `material-icons-extended` artifact.
- **MockK and Turbine.** MockK handles suspend functions naturally, and Turbine keeps Flow assertions short and readable.

### Minimum SDK

`minSdk` is 26 (Android 8.0) and `targetSdk` is 37. API 26 and newer covers about 99% of active Android devices, according to the API distribution data in Android Studio (checked in December 2026).

Why 26:

- `java.time` is part of the platform from API 26. The app relies on it for all time handling (`Instant`, `LocalDateTime`, `ZoneId` and an injected `Clock`), from the Room converters to the time zone math in the use cases, so it doesn't need core library desugaring.
- Adaptive icons arrived in API 26, so the launcher icon is a single vector drawable with no PNG fallbacks.
- Going lower wouldn't be worth it: everything below API 26 adds up to about 1% of devices, all running versions that stopped getting updates years ago. Going higher would lose real users: API 28 and newer is about 97%, API 29 and newer about 94%.
