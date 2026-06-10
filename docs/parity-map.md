# Parity Map — Android ↔ Backend (Behat) ↔ Frontend (Playwright)

The Android client must behave exactly like the Vue frontend and conform to the
backend contract. Since Behat/Playwright cannot run against Android directly,
their intent is translated into three layers of Android tests. This table makes
the mapping auditable — when a Behat feature or Playwright spec changes, update
the corresponding Android test.

## Layer 1 — API contract (mirror Behat)
MockWebServer + fixtures in `app/src/test/resources/fixtures/`.

| Backend Behat feature | Rule pinned | Android test |
|---|---|---|
| `authentication.feature` | login persists tokens; register-without-token (anti-enumeration) = failure; 401 → single-flight refresh + retry; refresh failure → logout; server message surfaced | `data/AuthContractTest` |
| `game-lifecycle.feature` | create starts in prologue + persists current game id; player sessions list with phase/completion | `data/GameContractTest` |
| `session-resume.feature` | fetching a mid-game session resolves its `current_phase` | `data/GameContractTest`, `ui/navigation/PhaseRouterTest` |
| `chapters.feature` | roll decoupled from advance; attribute reuse ban; weak-hit → support; book traits | `data/ChapterContractTest` |
| `epilogue.feature` | action roll decoupled; single-use support (`support_used`); advance steps; final completes | `data/EpilogueContractTest` |
| full play-through | phase sequence prologue → chapters → epilogue → completed | `data/FullGameFlowTest` |

## Layer 2 — UI flow (mirror Playwright)
Robolectric + Compose UI tests. Playwright URL/phase assertions become
nav-destination/phase assertions; CSS selectors become `Modifier.testTag`
matchers (tags centralized in `ui/TestTags`).

| Frontend Playwright spec | Android test (Layer 2) | Status |
|---|---|---|
| `auth.spec.js` (register → New Game enabled; logout → guest) | `AuthFlowTest` | Scaffolded — exercises `AuthScreen` + Home gate via constructed ViewModels; pending in this milestone |
| `full-game-flow.spec.js` | `FullGameFlowTest` (repository-level today) + UI version | Repository-level done; full Compose UI version pending |
| `game-lifecycle.spec.js` (created game listed in My Sessions) | `SessionListTest` | Covered at data level by `GameContractTest`; UI version pending |
| `session-resume.spec.js` (reload → current phase) | `SessionResumeTest` | Covered by `PhaseRouterTest` + `GameContractTest`; UI version pending |

> Layer-2 status note: the deterministic data/router tests above already assert
> the same flow facts the Playwright specs check. The full Compose-driven UI
> versions are the next step (they need the Hilt+Robolectric Compose harness
> validated on a machine with the Android SDK).

## Layer 3 — live E2E smoke (optional)
Single `@LargeTest` in `app/src/androidTest`, run with `-Pe2e=true` against a
live backend at `http://10.0.2.2:8080`. Walks the full flow end-to-end to catch
real contract drift. Excluded from the default fast suite.

## Fixtures
Authored from the controller serialization contract. **Re-capture from the live
backend periodically** (`curl` the endpoints) so Layer-1 tests detect drift.
