# La Biblioteca — Android Client

Native Android client for **La Biblioteca**, a solo TTRPG journal game. It is a
thin, online-only client: all game logic, persistence, and oracle resolution
live in the Symfony backend (`../oracles-api/`). The client mirrors the exact
flow of the Vue web frontend (`../thelibrary/`).

This is its own git repository (sibling to `oracles-api/` and `thelibrary/`),
gitignored by the workspace root.

## Tech stack
- Kotlin + Jetpack Compose (Material 3, dark theme)
- MVVM + Repository
- Hilt (DI), Retrofit + OkHttp, kotlinx.serialization
- EncryptedSharedPreferences (JWT storage), Navigation Compose
- minSdk 26 · targetSdk/compileSdk 34 · JDK 17

## First-time setup
This repo ships the Gradle build files and `gradle-wrapper.properties`, but **not**
the `gradle-wrapper.jar` binary. Generate the wrapper once:

- Open the `android/` folder in **Android Studio** (Ladybug 2024.2+) and let it
  sync — it creates the wrapper automatically, **or**
- If you have a local Gradle ≥ 8.7: `gradle wrapper --gradle-version 8.9`

Then a debug build/install:
```bash
./gradlew assembleDebug      # build the APK
./gradlew installDebug       # install on a running emulator/device
```

## Pointing the app at the backend
`BuildConfig.API_BASE_URL` is set per build type in `app/build.gradle.kts`:

| Target | URL | Notes |
|--------|-----|-------|
| Emulator (debug) | `http://10.0.2.2:8080` | `10.0.2.2` is the host loopback from the Android emulator. Start the stack with `docker compose up -d` in the workspace root. |
| Physical device (debug) | `http://<your-LAN-ip>:8080` or an ngrok/cloudflared HTTPS tunnel | Update the `debug` `API_BASE_URL`. Cleartext HTTP is permitted only for `10.0.2.2`/`localhost` (see `res/xml/network_security_config.xml`); for LAN HTTP add your host there, or prefer a tunnel. |
| Release | `https://…` placeholder | Set the real HTTPS URL before any release build. |

## Testing — parity with backend & frontend
The test strategy (see `docs/parity-map.md`) translates the backend Behat specs
and frontend Playwright specs into three layers:

```bash
./gradlew testDebugUnitTest        # Layer 1 (API contract) + Layer 2 (Robolectric) — the primary parity gate
./gradlew connectedDebugAndroidTest -Pe2e=true   # Layer 3 — live E2E smoke against a running backend (optional; needs emulator + docker)
```

- **Layer 1** — repository/interceptor tests over MockWebServer using fixtures in
  `app/src/test/resources/fixtures/`. These assert the same rules the Behat
  features pin. **Re-capture the fixtures from the live backend periodically**
  (e.g. `curl http://localhost:8080/api/...`) to catch contract drift.
- **Layer 2** — Robolectric/Compose UI-flow tests that mirror each Playwright
  spec one-to-one.
- **Layer 3** — a single live smoke test against `http://10.0.2.2:8080`.

## Project structure
```
app/src/main/java/com/biblioteca/android/
  data/        api (Retrofit + DTOs + mappers), auth (token storage/interceptor/refresh), repository, holders
  domain/model game models + enums (GamePhase mirrors the backend)
  ui/          auth, home, game/{prologue,chapter,epilogue,completed}, navigation, theme, components
  di/          Hilt modules
```
