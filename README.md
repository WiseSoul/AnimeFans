# AnimeFans

## Overview

`AnimeFans` is a JetpackCompose Android application that reads anime data from the AniList GraphQL API and presents two main user flows:

- a discovery-focused home screen with featured sections
- a details screen for a selected title

The challenge also references the AniList web experience and schema explorer:

- AniList web reference: [AniList Search](https://anilist.co/search/anime?format=MOVIE&sort=SCORE_DESC)
- GraphQL schema explorer: [Apollo Sandbox](https://studio.apollographql.com/sandbox/explorer?endpoint=https://graphql.anilist.co)
- Figma design: [Movie Mobile App UI Design](https://www.figma.com/design/cLub3jrsAqCdQzURbFvcsc/Movie-Mobile-App-UI-Design-(Community)?node-id=0-1&p=f&t=ckDwQJvKEEXuYxju-0)

## Architecture Overview

The app follows a layered MVVM structure inside a single Android app module.

- `MainActivity` is the Android entry point and hosts the root router.
- `AppRouter` owns the `NavController` and delegates navigation actions through `AppRouterViewModel`.
- `AppNavHost` composes feature-level navigation graphs instead of wiring screens directly in the activity.
- Screen-level ViewModels expose immutable UI state plus one-off events.
- `AnimeCatalogRepositoryImpl` mediates between the presentation layer and the remote data source.
- `AnimeFansRemoteDataSource` executes Apollo GraphQL queries and maps typed GraphQL responses into stable domain models.

This keeps navigation, presentation, domain contracts, and remote data access clearly separated even though the project is intentionally kept as a single-module app.

## Package Responsibilities

### `presentation`

- Compose screens, widgets, previews, and ViewModels
- Feature navigation graph functions such as `homeNavigationGraph` and `detailsNavigationGraph`
- UI contracts (`UiState` and one-off event types)

### `navigation`

- Route definitions
- Navigation actions executed by the router instead of calling `NavController` directly from screens

### `root`

- Root routing layer
- `AppRouter` and `AppRouterViewModel`

### `domain`

- Domain models such as `AnimeSummary`, `AnimeDetails`, `HomeSection`, `Character`, and `Genre`
- `Resource` result wrapper
- Repository contract

### `data`

- Repository implementation
- Remote data source
- Backend failure modeling
- GraphQL response to domain mapping logic

### `di`

- Koin annotation-based providers
- Apollo, OkHttp, string catalogs, and app-level dependency wiring

### `ui`

- Theme, colors, typography, and reusable resource helpers

## Navigation Approach

The app navigation was shaped to follow the same kind of separation used in the referenced `itslearning-main-app` structure:

- `AppRouter` is the root composition entry
- `AppNavHost` owns the top-level `NavHost`
- feature destinations are registered through `...NavigationGraph` functions
- screens emit `onNavigationEvent(NavigationAction)` instead of working with `NavController` directly

This keeps navigation decisions centralized and makes the screen layer easier to test and reason about.

## GraphQL Integration Approach

Apollo Kotlin is used as the GraphQL client.

The integration works like this:

1. The AniList schema is downloaded into `app/src/main/graphql/schema.graphqls` through Apollo introspection.
2. App-owned GraphQL operations are written in `.graphql` files under `app/src/main/graphql/com/example/animefans`.
3. Apollo generates strongly typed Kotlin query models from the schema plus those operations.
4. `AnimeFansRemoteDataSource` executes the generated queries through `ApolloClient`.
5. Successful payloads are mapped into domain models before they reach the UI.

This means the UI never depends on generated GraphQL models directly. If the schema changes, most of the impact is contained to the Apollo-generated types and the remote mapping layer.

## Single Source Of Truth

Within the current project scope, the repository is the single source of truth for fetched anime data.

The flow looks like this:

1. A screen emits a user intent.
2. The ViewModel calls the repository.
3. The repository delegates to the remote data source.
4. Remote data is mapped into domain models.
5. The ViewModel publishes the latest `uiState`.
6. Compose renders from that state.

This is a lightweight SSOT built around repository-owned domain results rather than a local database cache.

## Tech Stack

- Kotlin
- Jetpack Compose
- Material 3
- Apollo Kotlin
- OkHttp
- Coroutines
- Koin with annotations
- Coil

## Testing Strategy

### Unit tests

The JVM unit tests currently cover:

- `HomeViewModel` state transitions and one-off events
- `DetailsViewModel` state transitions and one-off events
- repository error mapping behavior

The unit tests use `mockk`, `turbine`, and a controllable `MainDispatcherRule`.

### UI tests

The Compose instrumentation tests currently verify screen content through `testTag` assertions on the content composables:

- [HomeScreenTest.kt]
- [DetailsScreenTest.kt]

These tests stay intentionally small and focus on the rendered screen states instead of broader integration behavior.

## Trade-offs

- The app uses a single Android module instead of splitting the project into multiple Gradle modules.
- The repository returns mapped domain models directly rather than exposing a local cache-backed reactive source.
- Snackbar-only placeholder actions are kept for features that are outside the challenge scope.
- Some UI parity work was matched against the reference implementation and challenge materials, but true pixel-perfect validation against live Figma inspect values would still require direct design-spec verification.

## Future Improvements

- Add a persistent local cache for stronger offline support
- Expand instrumentation coverage beyond tag-based screen rendering
- Add CI execution for unit tests and instrumentation tests
- Polish remaining spacing/typography details with direct Figma inspect measurements
- Implement currently mocked or placeholder actions such as favorites or trailer playback if future scope requires them
