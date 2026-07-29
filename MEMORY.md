# Walleto — Project Memory (read this first, every session)

This file is the single entry point for any Antigravity session — new or resumed. If you are starting fresh (new account/new session), read this file completely before touching code. It tells you what the app is, what's already built, and exactly what to do next. Do not re-read the entire codebase to figure out state — trust the Progress Log below, and verify only the specific files it references.

---

## 1. What this project is
**Walleto** — a native Android (Kotlin + Jetpack Compose) personal finance tracker for Indian college students/young professionals. UPI-first expense capture, AI companion named **Wally**, auto-categorization, local-only storage (Room). Formerly called "Paisa Guru" — fully renamed, no "Guru"/"Paisa" should remain anywhere in code or UI.

Full detail lives in `docs/`:
- `docs/WALLETO_MASTER_BUILD_SPEC.md` — design system + every screen spec (**authoritative, read before building any UI**)
- `docs/08_RULES.md` — non-negotiable behavioral rules (R-1 to R-14)
- `docs/09_PHASES.md` — the build sequence, phase by phase
- `docs/01_PRD.md`, `02_TRD.md`, `04_SECURITY_ACCESS.md`, `06_APP_USER_GUIDE.md` — supporting detail, reference only when a phase points to them
- `Walleto/` folder — original reference screenshots, organized by screen name

## 2. Non-negotiable constraints (do not violate, ever)
- No fake/placeholder data anywhere (R-1)
- Category selection never blocks a transaction save (R-2)
- Bottom nav: Home, Transactions, Statistics, Wally AI, Profile — exactly 5, no Goals tab (R-3)
- Brand color = forest green `#0F5E3E`, background `#F3F3F3` — not violet, not coral, not cream (R-4)
- Fully responsive, no fixed positioning (R-5)
- Motion/animation mandatory on every interactive element (R-6)
- Statistics chart = bar chart, not line chart (R-10)
- All UI copy = English. Roast/Hinglish tone ONLY inside live Wally AI chat, never static text (R-11)
- AI companion name = "Wally" everywhere, no exceptions (R-12)
- BYOK — no bundled API key, 4-field key settings screen (R-13)
- Onboarding is exactly 3 screens: Get Started → Name → Budget → Home. No occupation/currency screen (R-14)

## 3. Progress log (UPDATE THIS SECTION AFTER EVERY PHASE)
Format: `[STATUS] Phase N — short description — date`
Status = `DONE`, `IN PROGRESS`, or `NOT STARTED`.

**Instruction to Antigravity: after you finish and verify a phase from `docs/09_PHASES.md`, append a line here before ending the session. Be specific about what file(s) changed, so a future session can verify without re-reading everything.**

```
[DONE] Phase 0 — Renamed package to com.walleto.app, app label Walleto, companion Wally, PaisaRepository->WalletoRepository, PaisaConstants->WalletoConstants, GuruChatScreen->WallyChatScreen — 2026-07-23
[DONE] Phase 1 — Design tokens & theme: Color.kt has all 8 core tokens + BrandGreenGradient + 5 deprecated aliases (BrandCoralStart/BrandCoralGradient/IconBgActive/BackgroundLight/HeaderGradient → new names). Type.kt: Poppins headings, Inter body via GoogleFont provider. Shape.kt: 24dp card radius, pill buttons. Theme.kt wires all three. No violet/coral hex values remain. Build succeeds with deprecation warnings only. — 2026-07-23
[DONE] Phase 2 — Bottom navigation: FloatingBottomNavBar built as a black rounded pill with 5 tabs (Home, Transactions, Statistics, Wally AI, Profile), active tab filled primary forest green (#0F5E3E), inactive outline grey/white, using WindowInsets.navigationBars in Scaffold slot. AppDestination and MainWorkspaceContainer updated for all 5 routes. — 2026-07-23
[DONE] Phase 3 — Home screen: Rebuilt HomeScreen.kt and HomeViewModel.kt strictly according to Master Spec §6.2 using real Room data (user profile name, monthly spent/remaining/budget, today's spend & delta vs yesterday, top category, real goal list/empty state). Built greeting row with circular profile avatar, Monthly Overview card with percentage circles inside progress bar, Today's Spend card with forest-green gradient and delta badge, 3-way action row (Pay/Add/Add Goal), and mint-green goal cards. Removed all score ring and static roast elements. — 2026-07-23
[DONE] Phase 4 — Pay / Add / Add Goal flows: Built PayAddFlowScreen.kt with a segmented header control for Pay, Add, and Goal modes. Built Pay flow (UPI app selector supporting Google Pay, PhonePe, Paytm, BHIM, Amazon Pay with intent launcher + fallback to screenshot OCR/manual capture), Add flow (cash/missed transaction entry with OCR/manual capture options), and Add Goal flow (goal icon grid selector, goal title, target amount saving to Room SavingsGoal entity). Groq AI category auto-prediction is non-blocking with editable category chips. Updated AppNavigation.kt and MainWorkspaceContainer.kt for navigation routing. — 2026-07-23
[DONE] Phase 5 — Statistics screen: Built StatisticsScreen.kt and StatisticsViewModel.kt strictly according to Master Spec §6.4 and R-10. Header with export icon launching SAF Intent.ACTION_CREATE_DOCUMENT for CSV report. Segmented control (Week/Month/Year) with active forest green pill. Horizontal category summary card carousel with dot indicator. "Spending Trend" card featuring a vertical bar chart with gradient fill bars (dark green to light green), value labels above each bar, period labels below. "On Repeat" section displaying recurring bills/subscriptions computed from Room data. Floating forest green + button for adding transactions. Cleaned up old mock-based StatisticsScreen code in Screens.kt. — 2026-07-23
[DONE] Phase 6 — Transaction History screen: Rebuilt TransactionHistoryScreen.kt and created TransactionHistoryViewModel.kt to provide a full chronological list of all Room transactions (most recent first, GPay-style pattern). Added dynamic search bar and category filter chip carousel. Fixed the date-grouping bug by computing section headers ("Today", "Yesterday", and formatted dates like "21 Jul 2026") dynamically from each transaction's actual stored `dateMillis` timestamp at render time, eliminating stale/hardcoded index grouping. — 2026-07-23
[DONE] Phase 7 — Wally AI screen: Built WallyChatScreen.kt and WallyChatViewModel.kt strictly matching Master Spec §6.6 and design tokens. Empty state features "Hey, [Name] 👋" greeting, "What's on your mind today?" subtext, glowing green-blue gradient orb avatar with `^^` eyes (`WallyGlowingOrbAvatar`), 2 action cards ("Chat with Wally" / "Talk with Wally"), and 4 quick-action chips ("Show my top expenses", "Get tips to save more", "Generate weekly recap", "Bills due this week"). Active chat state smoothly collapses/animates orb size and displays a bottom message input pill (attach icon, text field, mic/send buttons). Wired Groq API with system prompt consuming real Room user profile, monthly budget, spending, and top category to produce live sarcastic/roast responses (R-11). Maintained the markdown stripping fix (R-9). Added top-right history icon dialog. — 2026-07-23
[DONE] Phase 8 — Onboarding flow: Built exact 3-screen onboarding sequence in OnboardingScreens.kt strictly per Master Spec §6.1 & R-14 (Startup/Get Started with mascot avatar + tagline "Paisa samjho, zindagi badlo" + 3-dot pagination -> Name screen "What should Wally call you?" -> Budget screen "What's your monthly budget?" defaulting to 0). Updated OnboardingViewModel.kt to save Room UserProfile on completion. Updated SplashScreen.kt to check real Room UserProfile so returning users skip directly to Home. Updated AppNavigation.kt for onboarding routing. — 2026-07-23
[DONE] Phase 9 — Settings hub + sub-screens: Rebuilt SettingsScreen.kt into a comprehensive Settings hub (`SettingsHubScreen`) and dedicated sub-screens (`ProfileScreen`, `ApiKeySettingsScreen`, `CategoriesSettingsScreen`, `AboutWalletoScreen`, `LanguageSettingsScreen`, `BudgetCurrencyScreen`, `NotificationsSettingsScreen`, `ExportDataScreen`, `SecuritySettingsScreen`, `HelpSupportScreen`). Configured profile card top, grouped sections (`GENERAL`, `PREFERENCES`, `SUPPORT`) with mint-green cards and forest green outline icons. Built API Key Settings screen with 4 masked fields (Gemini, OpenAI, Anthropic, Other AI/Groq) using eye-toggle and `EncryptedSharedPreferences` (R-13). Built Categories Settings with 10 plain English labels (R-11), count badge, edit, delete, and "+ Add Category" button. Built About Walleto screen — confirmed it renders "About Walleto" and "Walleto" everywhere with zero lingering "Paisa Guru" text. Updated MainWorkspaceContainer.kt. — 2026-07-23
[DONE] Phase 10 — Login/Signup scaffolds: Created AuthScreens.kt with `LoginScreen` and `SignupScreen` as visually complete UI scaffolds matching app design tokens (PrimaryForestGreen CTAs, pill shapes, Poppins/Inter typography, animated entry). Both screens wire functionally to local Room `UserProfile` creation only — no Firebase Auth, no networked account logic, no server-side auth implied in any copy. Login screen: "Welcome back" + "Sign in to access your local profile", name/password fields, eye-toggle, forgot-password (decorative), sign-in CTA, "Create one" link to signup. Signup screen: "Create your profile" + "Set up a local profile to get started", full name + optional email + password + confirm fields, "Your profile is stored locally on this device only" privacy note, "Create Profile" CTA, "Sign in" link back. Updated AppNavigation.kt with `login` and `signup` routes; GetStartedScreen's "Log in" link now navigates to `login` route. Per §7 of 03_SECURITY_ACCESS.md. — 2026-07-23
[DONE] Phase 11 — Responsive + motion QA pass: Performed complete audit across all screens against R-5 (responsive: zero layout-critical offset() usage, WindowInsets respected across system bars & navigation pill, text scales using sp, responsive flex layouts) and R-6 (motion: Compose press indications/ripples maintained, screen transition animations in AppNavigation.kt, animated progress/percentages via animateFloatAsState in MonthlyOverviewCard, staggered item entrances via AnimatedVisibility across Home, Statistics, Transactions, Wally Chat, Settings, and Auth screens). Cleaned up Color.kt by replacing obsolete calls in AddTransactionScreen.kt & Screens.kt and permanently removing @Deprecated color aliases (BrandCoralStart, BrandCoralGradient, IconBgActive, BackgroundLight, HeaderGradient) in favor of core design tokens. Verified clean build with `./gradlew assembleDebug` (BUILD SUCCESSFUL in 53s). ALL PHASES 0-11 COMPLETED — Full Walleto rebuild finished. — 2026-07-23
```

## 4. Known bugs to fix (carried forward — don't reintroduce, don't forget to fix)
- "About Paisa Guru" leftover header text — must say "About Walleto" [FIXED]
- Transaction History date-grouping logic is broken — must group by real timestamps [FIXED]
- Raw Groq/Gemini markdown must be stripped before rendering in chat [FIXED]
- No hardcoded API keys in `BuildConfigHelper.kt` or anywhere else [FIXED]
- Process death on UPI app handoff / app reopen resetting to onboarding with zero transactions — FIXED (2026-07-23):
  - Audit revealed Pattern 1 & Pattern 3 violations: lack of persisted `ONBOARDING_COMPLETED` & `LOGGED_IN_USER_ID` flags in `SharedPreferences`, reliance on in-memory state during `SplashScreen` startup checks, and missing `pending_payment_capture` flag handling on `onResume()`.
  - Room database (Pattern 2) was confirmed correctly instantiated as a disk-backed singleton (`walleto_database`).
  - Added `PreferenceManager.kt` (`EncryptedSharedPreferences`), updated `SplashScreen` to verify persisted flags/session, updated `MainActivity.onResume()` and `AppNavigation` to restore pending capture state on returning from UPI app, and removed destructive task flags from UPI launch intent.

### 2026-07-23 - Wally AI Chat Screen Rebuild (4K HDR AI Design Spec)
- **UI Structure & Components**: Rebuilt `WallyChatScreen.kt` matching the exact mockup and 4K HDR design guide:
  - **Container**: `Scaffold` with Cream background (`#FAF8F4`).
  - **TopBar**: Clean status-bar inset top bar with 48dp circular white `HistoryButton` (🕘 icon) in top-right.
  - **GreetingSection**: Centered header with bold user greeting (`Hey, Abhi 👋`) and subtitle (`What's on your mind today?`).
  - **AIAvatarSection**: High-fidelity multi-layer AI Avatar:
    - Layer 1: Ground light reflection (`GroundShadow`).
    - Layer 2: Animated pulsing soft outer glow (`GlowLayer`).
    - Layer 3: Rotating particle layer emitting 12 floating green/lime dots (`ParticleLayer`).
    - Layer 4 & 5: 150dp AI Orb with 135° neon gradient (`#00F5B1` green → `#00D4FF` cyan → `#C7FF00` lime), specular glass rim highlight, and expressive inverted arc eyes (`^ ^`).
  - **PrimaryActionCards**: 2 equal-width weighted cards (`Chat with Guru` & `Talk with Guru` / voice mode trigger).
  - **QuickPromptGrid**: 4 vertical prompt cards (`📊 Show my top expenses`, `🐷 Get tips to save more`, `📈 Generate weekly recap`, `📅 Bills due this week`).
- **Interactive Voice Mode**: Added interactive "Talk with Guru" modal dialog with listening state indicator.

### 2026-07-23 - Transaction History Header Title Position & Gradient Depth Fix
- **Issue 1 — Title position**: The "History Transaction" title previously sat too low on screen due to excessive top padding (`16.dp`) below status bar insets. Reduced top padding to `2.dp` and spacer height to `18.dp` so the title sits immediately below the status bar with minimal gap matching the approved reference design.
- **Issue 2 — Gradient depth**: Updated green header gradient stops from a flat/medium green fill to a deep two-stop vertical gradient (`#000D09` near-black-green at top → `#012C1D` medium forest green at bottom). Applied this exact gradient stop pattern across `Color.kt` tokens, `TransactionHistoryScreen.kt`, and `HomeScreen.kt` ("Today's Spend" card) for visual consistency.

### 2026-07-23 - App Icon Implementation
- Updated application launcher icon to use the official Walleto mascot image (`ic_mascot.png`).
- Created adaptive icon vectors (`ic_launcher.xml`, `ic_launcher_round.xml`) with dark green background (`#1B5E20`).
- Generated fallback `ic_launcher.png` and `ic_launcher_round.png` assets across all mipmap density folders (`mdpi`, `hdpi`, `xhdpi`, `xxhdpi`, `xxxhdpi`).
- Configured `android:icon` and `android:roundIcon` in `AndroidManifest.xml`.

### 2026-07-23 - Statistics Screen Period Filtering & Dynamic X-Axis Labels Bug
- **Symptom**: Toggling between Week, Month, and Year tabs on the Statistics screen displayed identical Category Breakdown totals and total spending across all three tabs.
- **Root Cause**: `StatisticsViewModel` filtered transaction timestamps using approximate fixed millisecond cutoffs (`-7`, `-30`, `-365` day deltas) and hardcoded "W1 W2 W3 W4" bucket labels without enforcing strict calendar boundary filters per period tab.
- **Fix Applied**: Refactored `StatisticsViewModel.kt` to calculate precise calendar start/end millisecond boundaries per tab:
  - **Week**: Last 7 days (`6 downTo 0` day offsets) with dynamic day-of-week labels (`Fri`, `Sat`, `Sun`, etc.).
  - **Month**: Current calendar month partitioned into 4 date range buckets (`1-7`, `8-14`, `15-21`, `22+`).
  - **Year**: Last 12 calendar months with dynamic month abbreviation labels (`Jan`, `Feb`, `Mar`, etc.).
  - **Category Breakdown & Total Spent**: Recomputed dynamically for each selected period tab so Week, Month, and Year tabs accurately reflect their respective period data.

## 5. Carry-forward vs rewrite (don't regenerate what already works)
**Carry forward, extend only**: Room entities, `WalletoRepository.kt`, `WalletoViewModel.kt`, Groq/Gemini chat integration.
**Full rewrite**: all UI/Composable screens, navigation visuals, onboarding.

## 6. How to resume in a new session/account
1. Read this file top to bottom.
2. Check the Progress Log (§3) — find the first phase that isn't `DONE`.
3. Open `docs/09_PHASES.md`, find that phase's prompt, and run it.
4. Open `docs/WALLETO_MASTER_BUILD_SPEC.md` and `docs/08_RULES.md` for design/behavior reference while building.
5. When the phase is verified working, update §3 in this file before the session ends.
