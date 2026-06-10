# Android Client — La Biblioteca

## Project Context
Native Android client for "La Biblioteca", a solo TTRPG journal game. Part of the
`biblioteca` workspace; own git repo (sibling to `../oracles-api/` and
`../thelibrary/`). Thin, online-only client — all game logic lives in the backend.
Mirrors the exact flow of the Vue frontend.

## Tech Stack
- Kotlin, Jetpack Compose (Material 3, dark-only for MVP)
- MVVM + Repository; Hilt for DI
- Retrofit 2 + OkHttp 4 + kotlinx.serialization
- EncryptedSharedPreferences for JWT; Navigation Compose
- minSdk 26 / target+compileSdk 34 / JDK 17

## Architecture
- Composables observe `StateFlow` from `@HiltViewModel` ViewModels → call repositories → Retrofit.
- One source of truth for the active game: `GameStateHolder` (the Pinia-store equivalent). Every API call returning fresh game state pushes it there.
- Navigation is driven **only** by the API's `current_phase` (`PhaseRouter`). `GamePhase` mirrors `oracles-api/src/Enum/GamePhase.php` — never infer phase client-side.
- Auth: `AuthInterceptor` adds the bearer; `TokenAuthenticator` does single-flight refresh on 401 and logs out on failure (flips `AuthStateHolder`). A bare `TokenRefresher` avoids the client↔authenticator cycle.

## Key Conventions
- All code (classes, variables, comments, string-resource keys) MUST be in English.
- Domain names align with the backend: `GameSession`, `GamePhase`, `Body`/`Mind`/`Social` (never `Partida`/`Fase`/`Cuerpo`).
- User-facing strings live in `res/values/strings.xml` (English-only; structure kept ready for localization).
- The client NEVER persists game state beyond the in-progress game id (`CurrentGameStore`) for cold-start resume; everything else flows through the API.
- Roll and advance are **decoupled** for both chapters and epilogue actions, exactly as the backend models them.

## Testing — the parity contract
Behaviour must match the backend (Behat) and frontend (Playwright). See
`docs/parity-map.md` for the feature/spec → test-class mapping. Three layers:
1. **Layer 1** API-contract tests over MockWebServer (`src/test`, fixtures in `src/test/resources/fixtures/`).
2. **Layer 2** Robolectric/Compose UI-flow tests mirroring each Playwright spec.
3. **Layer 3** one live E2E smoke (`src/androidTest`, `-Pe2e=true`).

```bash
./gradlew testDebugUnitTest     # primary parity gate (Layers 1 + 2)
./gradlew assembleDebug
```
When game logic or flow changes, update the matching Android test AND keep it
consistent with the Behat/Playwright contract.

## Documentation Update (before committing)
- New/changed API consumed? → update the DTO/`GameApi` and the affected Layer-1 fixture + test.
- New screen/flow? → add/adjust the Layer-2 test and the `docs/parity-map.md` row.
- Setup/run/network change? → update `README.md`.
