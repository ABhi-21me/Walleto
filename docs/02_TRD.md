# Walleto — Technical Requirements Document (TRD)

## 1. Stack (locked)
- **Language**: Kotlin
- **UI**: Jetpack Compose (native Android, no cross-platform layer)
- **Build**: Gradle (standard Android Gradle Plugin, wrapper generated via Android Studio's built-in tool — AI Studio exports are missing `gradle/wrapper/`, must be regenerated, not hand-authored)
- **Local storage**: Room (current schema at v2 — treat as carried-forward, not rewritten, unless a specific migration is scoped below)
- **AI APIs**: Groq (llama-3.1-8b-instant class model) for chat + category prediction; Gemini as secondary/fallback
- **On-device OCR**: ML Kit Text Recognition (on-device, no cloud round-trip) for screenshot-based transaction capture — required for privacy (see Security doc) and offline reliability

## 2. Carried-forward vs rewritten
Explicitly scope every build task into one of these buckets before writing code:

| Layer | Status | Notes |
|---|---|---|
| Room entities (`UserProfile`, `SavingsGoal`, transaction entity, category constants) | **Carry forward** | Proven, bug-fixed. Do not regenerate from scratch. |
| `WalletoRepository.kt`, `WalletoViewModel.kt` | **Carry forward, extend** | Add new methods for OCR-parsed transactions and category auto-prediction; don't replace existing logic. |
| Groq/Gemini chat integration + markdown-stripping fix | **Carry forward** | This was a previously-fixed critical bug (raw markdown crashing the chat parser). Do not reintroduce. |
| UI layer (all Composable screens) | **Rewrite** | Full re-theme + responsive layout pass + new screens per PRD. |
| Navigation / `MainWorkspaceContainer` | **Rewrite** | Bottom nav is **confirmed 5-tab**: Home, Transactions, Statistics, Wally AI, Profile — black rounded pill, identical across all screens (R-3). Goals is not a nav tab, it lives inside Home. |
| Onboarding flow (screens 1–6) | **New build** | Did not exist in this form previously; build per PRD §3. |
| OCR-based screenshot capture | **New build** | New feature — see §5. |
| Category auto-prediction | **New build** | New feature — see §6. |

## 3. Responsive layout mandate (hard requirement)
No screen may use fixed pixel (`dp`) positioning that assumes a specific screen size. Concretely:
- Use `Modifier.fillMaxWidth()`, `weight()`, and `Arrangement`/`Alignment` — never hardcoded `offset()` for layout-critical positioning.
- Use `WindowInsets` (`safeDrawing`, `navigationBars`, `statusBars`) so content never sits under the system status bar, nav bar, or camera cutouts. No screen should require a manually hardcoded top/bottom padding value guessed for one device.
- Test layout logic conceptually against: small phone (~360dp width), tall phone (~412dp width, 20:9), tablet (~600dp+ width). Use `BoxWithConstraints` or window-size-class patterns where a layout genuinely needs to branch (e.g. single-column on phone, two-column on tablet) rather than assuming one fixed layout scales.
- Bottom pill nav bar and any floating action elements must be anchored via `Scaffold` slots or `Box` + `Alignment`, not absolute coordinates — so they reposition correctly with different nav-bar heights (gesture nav vs 3-button nav) across devices.
- Text must use `sp` (scalable) units, never fixed `dp`, so it respects system font-size settings without breaking layout (test wrapping behavior, don't assume single-line fits).

State explicitly to the coding agent: **"no static/fixed elements — every screen self-adjusts to the host device's screen size and system bar insets."**

## 4. Data model additions
Extend existing Room schema (bump DB version, `fallbackToDestructiveMigration()` acceptable during active dev per existing project convention):
- Transaction entity: add `captureMethod` (enum: `MANUAL`, `SCREENSHOT_OCR`), `isAutoPredicted` (Boolean), `ocrConfidence` (Float, nullable)
- No new entity needed for category prediction — reuses existing `WalletoConstants.CATEGORIES`

## 5. Screenshot OCR pipeline
1. User provides screenshot (share-intent target or in-app picker)
2. ML Kit Text Recognition extracts raw text on-device
3. Parse extracted text for amount (currency pattern matching), merchant/payee name, timestamp — build a small deterministic parser first (regex-based for common UPI app confirmation layouts: GPay, PhonePe, Paytm), fall back to Groq for freeform text extraction only if deterministic parsing fails
4. Populate the manual-fill form pre-filled with extracted values — **user always sees and can edit before saving**, OCR is a pre-fill convenience, never a silent auto-save
5. If OCR confidence is low or fields can't be parsed, fall back cleanly to the manual entry form with no fields pre-filled — never show a broken/partial parse as if it were confident data

## 6. Category auto-prediction logic
1. On transaction save (from either payment flow or Add flow), send `{merchantName, amount, timeOfDay, userCategoryHistoryForThisMerchant}` to Groq
2. Prompt Groq to return a single category from the fixed `WalletoConstants.CATEGORIES` list (10 entries) plus a confidence score — **constrain the model to only return values from this list**, do not let it invent new categories
3. If confidence ≥ threshold (suggest 0.7, tune empirically): save with `isAutoPredicted = true`, no user interruption
4. If confidence < threshold: save with a placeholder category and surface an optional, non-blocking inline prompt (dismissible) asking the user to confirm — same UX pattern as the People→Gift/Udhaar intent-framing already in use
5. Every user correction should be logged (merchant → chosen category) to improve future predictions for that merchant — simple local lookup table in Room, no need for a learning model

## 7. Report export
- Excel export: use a lightweight on-device XLSX writer (e.g. Apache POI Android port, or a minimal custom writer if POI proves too heavy for APK size — evaluate both, prefer whichever keeps APK size reasonable)
- CSV export: trivial local file write, no library dependency needed
- Both exports triggered via Android's `Intent.ACTION_SEND` / Storage Access Framework — never silently write to public storage without the system file picker

## 8. Known bug patterns to guard against (do not reintroduce)
- Fake default Wally Score (e.g. always showing 75 with zero real transactions)
- Fabricated multi-month trend data seeded from random values when real history doesn't exist yet
- Randomized month-over-month delta strings not backed by real computation
- Raw Groq markdown (backticks, etc.) rendered directly in chat bubbles without stripping — crashes the chat parser
- Hardcoded API keys committed to `BuildConfigHelper.kt` or any source file — must come from local secure config (`local.properties` / Gradle secrets, not committed)

## 9. Build tooling note
AI Studio's "Build Android App" export omits `gradle/wrapper/` directory and `gradlew`/`gradlew.bat`. After any fresh scaffold or major regeneration, regenerate the wrapper via Android Studio (`Tools > ... > Gradle Wrapper` or `gradle wrapper` task) — do not hand-copy wrapper files from another project.
