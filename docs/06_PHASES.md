# Walleto — Build Phases (Antigravity execution order)

How to use this file: paste **one phase at a time** into Antigravity, in order. Each phase prompt below is self-contained but assumes Antigravity has read access to `WALLETO_MASTER_BUILD_SPEC.md` and `08_RULES.md` in the repo — paste those two files in full at the start of your Antigravity session once, then run phases sequentially.

Do not paste all phases in one giant prompt — this was already identified as a failure mode (inconsistent output across a single long generation).

---

## Phase 0 — Rename & carry-forward audit
Prompt:
> Rename the project from "Paisa Guru" to "Walleto" across all Kotlin files, string resources, package-level constants, and the app label. Rename every reference to the AI companion from "Guru" to "Wally". Rename `PaisaRepository.kt` → `WalletoRepository.kt`, `PaisaViewModel.kt` → `WalletoViewModel.kt`, `PaisaConstants.kt` → `WalletoConstants.kt` — update all call sites accordingly. Do not touch business logic, Room schema, or the Groq/Gemini integration in this pass — this is a rename-only pass. Confirm no remaining "Paisa" or "Guru" string appears anywhere in the codebase, including string resources and comments.

## Phase 1 — Design tokens & theme
Prompt:
> Using WALLETO_MASTER_BUILD_SPEC.md §1 (Design tokens), implement the Compose theme: background #F3F3F3, surface #F8F8F8, primary forest green #0F5E3E, primary-gradient-end #012B1C, contrast black #000000, text-primary #0A0A0A, text-secondary #6B7280. Typography: Poppins for headings, Inter for body/numbers. Corner radius scale: large rounded cards (~20-24dp), pill-shaped buttons/nav. Remove any remaining violet/#8B5CF6 or coral/#FF5A52 references from the old theme — they are fully retired.

## Phase 2 — Bottom navigation
Prompt:
> Build the bottom navigation per WALLETO_MASTER_BUILD_SPEC.md §2: black rounded pill, 5 tabs (Home, Transactions, Statistics, Wally AI, Profile), identical on every screen, anchored via Scaffold slots respecting WindowInsets (R-5). Active tab = filled green icon, inactive = white/grey outline. No 6th "Goals" tab.

## Phase 3 — Home screen
Prompt:
> Build the Home screen exactly per WALLETO_MASTER_BUILD_SPEC.md §6.2. Real data only (R-1) — Monthly Overview amount, Spent/Remaining, and progress bar percentages must come from actual Room data, not placeholders. If no transactions exist yet, show an honest empty/zero state, not a fake number.

## Phase 4 — Pay / Add / Add Goal flows
Prompt:
> Build the Pay flow (UPI app picker → external handoff → return capture screen with screenshot-OCR or manual-fill options) and the Add flow (same two capture options, for missed/cash transactions), per PRD §3 and TRD §5-6. Category auto-prediction never blocks save (R-2) — save immediately with isAutoPredicted flag, surface category as an editable chip. Build the Add Goal flow tying into the existing SavingsGoal entity.

## Phase 5 — Statistics screen
Prompt:
> Build the Statistics screen per WALLETO_MASTER_BUILD_SPEC.md §6.4: Week/Month/Year segmented control, horizontal category summary card carousel, "Spending Trend" vertical bar chart with gradient-fill bars (R-10 — bar chart, not line), "On Repeat" recurring bills list, export icon (Excel/CSV via Storage Access Framework, never silent write). All chart data from real transactions only.

## Phase 6 — Transaction History screen
Prompt:
> Build the Transaction History screen: full chronological list, most recent first, GPay-style pattern. Fix the known date-grouping bug — date headers (Today/Yesterday/specific date) must group transactions by their actual stored timestamp, recompute on every load, no hardcoded or stale index-based grouping.

## Phase 7 — Wally AI screen
Prompt:
> Build the Wally AI screen per WALLETO_MASTER_BUILD_SPEC.md §6.6: empty state with glowing gradient orb avatar (green-blue gradient sphere, ^^ eyes — distinct from the sticker mascot used elsewhere), greeting, two action cards (Chat with Wally / Talk with Wally), 4 quick-action chips. Chat state collapses the orb and shows a message input pill. Strip markdown from Groq/Gemini responses before rendering (carried-forward fix, R-9 — do not reintroduce the raw-markdown crash bug). Sarcastic/roast tone is generated live from real spending data in this screen only (R-11) — never pre-written elsewhere in the app.

## Phase 8 — Onboarding flow
Prompt:
> Build the 3-screen onboarding sequence per WALLETO_MASTER_BUILD_SPEC.md §6.1: Startup/Get Started → Name ("What should Wally call you?") → Budget ("What's your monthly budget?", ₹ input, default 0) → lands on Home. Returning users skip straight to Home. No occupation or currency screen — do not add one unless explicitly asked.

## Phase 9 — Settings hub + sub-screens
Prompt:
> Build the Settings hub per WALLETO_MASTER_BUILD_SPEC.md §6.7, and its sub-screens: Profile, AI Preferences → API Key Settings (§6.8 — 4 masked fields: Gemini, OpenAI, Anthropic, Other AI, with eye-toggle, EncryptedSharedPreferences/Keystore storage, R-13), Language, Budget & Currency, Categories Settings (§6.9 — English labels, 10 default categories, add/edit/delete), Notifications, Security, About Walleto (§6.10 — must say "Walleto" not "Paisa Guru" anywhere), Help & Support.

## Phase 10 — Login/Signup scaffolds
Prompt:
> Build Login/Signup screens as UI-only scaffolds (per R-8/Security doc §7 — local profile only, no real auth backend exists). No networked account creation logic — this is visual only for now, wire to local Room profile creation.

## Phase 11 — Responsive + motion QA pass
Prompt:
> Audit every screen built in Phases 1-10 against R-5 (responsive: no fixed offsets, WindowInsets respected, test conceptually against 360dp/412dp/600dp+ widths) and R-6 (motion: ripple on every tappable element, animated transitions, animateFloatAsState/animateDpAsState for value changes, AnimatedVisibility for list entries — no instant snaps anywhere). Fix any violations found.
