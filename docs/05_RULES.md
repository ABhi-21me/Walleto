# Walleto — Rules (single source of truth)

Every other document in this set (PRD, TRD, Master Spec, Phases) should **reference** these rules by ID, not restate them. Full design tokens live in `WALLETO_MASTER_BUILD_SPEC.md` — this file is behavioral/product rules only.

## R-1 — No fake data, ever
Score, trends, deltas, category breakdowns, and any displayed statistic must be computed from real stored data. No default/placeholder value presented as if it were real. Empty states must say so honestly.

## R-2 — Category selection never blocks a transaction
AI predicts category from merchant + amount + user history. Transaction saves immediately with `isAutoPredicted = true`. Category shown as an editable chip post-save. Manual selection only surfaces as an optional, dismissible prompt when AI confidence is low. Full logic: `02_TRD.md` §6.

## R-3 — Bottom nav is identical across all five screens
Home, Transactions, Statistics, Wally AI, Profile — same 5 icons, same order, same active-state styling, on every screen with no exceptions. Goals is **not** a nav tab — it lives inside the Home screen.

## R-4 — Brand color vs alert color are visually distinct
Brand color is **forest green `#0F5E3E`** (corrected — prior coral gradient value is retired, superseded by the confirmed rebuild palette). Used for buttons, progress fill, active nav, links. Alert/error red (`#D32F2F`, flat, no gradient) is reserved strictly for budget-exceeded, failed-transaction, and destructive-confirm states. Never use brand green to signal a warning or error.

## R-5 — Fully responsive, no fixed/static positioning
Every screen must self-adjust across small phones, tall phones, tablets, and foldables. Use `fillMaxWidth()` / `weight()` / `Arrangement`, never hardcoded `offset()` for layout-critical positioning. Respect `WindowInsets`. Full mandate: `02_TRD.md` §3.

## R-6 — Motion is mandatory, not optional
Ripple/press feedback on every tappable element. Animated screen transitions. Animated value changes via `animateFloatAsState`/`animateDpAsState`, never instant snaps. Animated list-item entry via `AnimatedVisibility`.

## R-7 — Design restraint (this is a professional app, not a demo)
One visual effect per element. Mascot/decorative elements appear only where specified (sticker mascot = onboarding/settings/about; glowing orb = Wally AI chat avatar only — see Master Spec §1). One consistent spacing scale and corner-radius value used everywhere.

## R-8 — Security & data handling baseline
Local-only storage (Room, encrypted at rest). No hardcoded API keys. On-device OCR only (ML Kit). Minimal permissions. Full detail: `04_SECURITY_ACCESS.md`.

## R-9 — Carry-forward vs rewrite boundary
Room entities, `WalletoRepository.kt`, `WalletoViewModel.kt`, and the Groq/Gemini chat integration (including the markdown-stripping fix) are proven and must not be regenerated from scratch. UI layer, navigation visuals, and onboarding are in scope for full rewrite. Full table: `02_TRD.md` §2.

## R-10 — Chart type
Statistics chart is a **vertical bar chart with gradient fill** (dark-to-light green per bar). *(Corrected — this rule previously mandated a line chart; the confirmed reference screens use bar charts, and that's final.)*

## R-11 — Language: English UI, Hinglish only inside AI chat
**Retired and replaced.** All static UI copy — labels, headers, buttons, category names, onboarding text — is plain English. Hinglish/sarcastic "roast" tone exists **only** inside live conversation with Wally in the AI chat screen, generated per-message from real data (never pre-written). Brand taglines ("Paisa samjho, zindagi badlo") are a fixed exception as brand identity, not general UI copy.

## R-12 — The AI companion is named "Wally," fixed
Every reference to the in-app AI assistant — code, UI copy, comments, screen titles — uses "Wally" exactly. *(Corrected — this was formerly "Guru" during the Paisa Guru era; the app has since been renamed to Walleto and the companion to Wally. Any lingering "Guru"/"Paisa Guru" reference anywhere in code, strings, or screens — including the About screen — is a bug to fix during rebuild, not an intentional exception.)*

## R-13 — No bundled API key; user supplies their own (BYOK)
App does not ship with a hardcoded Groq/Gemini/OpenAI/Anthropic key. Settings → AI Preferences → API Key Settings has 4 fields: Gemini, OpenAI, Anthropic, Other AI — each masked, stored via EncryptedSharedPreferences/Keystore, with an eye-toggle to reveal. AI-dependent features show a friendly prompt to add a key if none is set, rather than failing silently.

## R-14 — Onboarding sequence is fixed at 3 screens (new)
Startup/Get Started → Name → Budget → Home. No occupation screen, no separate currency screen exist in the confirmed design. If occupation-based category tailoring is still wanted, it must be scoped as a new, explicitly approved addition — not assumed back into the flow.
