# WALLETO — Master Build Spec (single source of truth)
Version: 2.0 — supersedes all prior UI design prompt files. Every screen Antigravity builds must match this document. If a phase prompt and this document conflict, this document wins.

Source of truth for all tokens below: `home screen.png` (the locked reference image), sampled directly at the pixel level. Do not eyeball colors from other reference images — normalize every other screen to these values.

---

## 1. Design tokens (locked)

### Colors
| Token | Hex | Usage |
|---|---|---|
| `background` | `#F3F3F3` | App background — light neutral off-white/grey. **Not cream, not pure white.** |
| `surface` | `#F8F8F8` | Cards, elevated containers |
| `surface-tint-green` | `#DCE9DE` | Soft mint-green tinted cards (goal list items, category chips) |
| `primary` (forest green) | `#0F5E3E` | Buttons, active states, links, icons, progress fill, brand |
| `primary-gradient-end` | `#012B1C` | Bottom of green gradient cards (e.g. "Today's Spend" card) |
| `contrast-black` | `#000000` | Bottom nav pill, progress ring secondary segment, high-contrast text |
| `text-primary` | `#0A0A0A` | Headings, primary text |
| `text-secondary` | `#6B7280` | Subtext, labels, timestamps |
| Semantic (category colors) | varies (coral/blue/purple/orange/etc.) | **Only** for user-facing category icons/customization — never for core brand elements |

Rule: brand forest green and semantic category colors must never be confused. Green = the app's own actions (Pay, Add, primary CTA, active nav). Semantic colors = user-customizable category tags only.

### Typography
- Rounded, geometric sans-serif (visually consistent with Poppins / Manrope / Inter — use **Poppins** as the confirmed family for headings, **Inter** for body/numbers, to get both the rounded display warmth and clean numeric legibility seen across screens).
- Headings: bold/extrabold, tight tracking
- Numbers (amounts): bold, often the largest element on screen — amounts are always the visual hierarchy anchor
- Body/labels: regular–medium weight

### Shape & spacing
- Corner radius: consistently large/rounded on cards (~20–24dp), fully pill-shaped on buttons and nav
- One consistent spacing scale — no per-screen improvisation (carried from R-7)
- Cards use soft, minimal shadow — no stacked shadow+glow+border on one element

### Mascot
- Sticker-badge bearded "Wally" figure — illustrated, badge/sticker style with white outline, **never** an abstract orb or robot for the mascot itself
- Exception: the **AI chat orb** (glowing green-blue gradient sphere with simple ^^ eyes) is Wally's *in-chat avatar/visual identity* — this is intentionally different from the sticker mascot used in onboarding/marketing and is correct as-is, not a contradiction. Onboarding/settings/about = sticker mascot. AI chat screen = glowing orb.

---

## 2. Navigation (locked)
Bottom nav: **black rounded pill**, 5 tabs, identical on every screen, no exceptions (R-3 carried forward):

1. **Home** — house icon
2. **Transactions** — bag icon
3. **Statistics** — bar-chart/doc icon
4. **Wally AI** — robot icon
5. **Profile** — person icon

Correction to prior assumption: **Goals is not a 6th nav tab.** Goals lives inside the Home screen (Goals list + "Add Goal" action). Do not build a separate Goals tab.

Active tab: filled green icon on black pill. Inactive: white/grey outline icon.

---

## 3. Language & copy rule (resolved — overrides all prior Hinglish guidance)
**All UI copy is English. No Hinglish anywhere in static UI text** — no roast lines baked into the Home screen, no Hinglish category labels, no Hinglish onboarding copy.

Hinglish / sarcastic "roast" tone is **exclusively** a property of live conversation with Wally in the AI chat screen (generated per-message from real spending data, per the no-fake-data rule). It is never pre-written static copy anywhere else in the app.

This resolves the former R-11 ("Hinglish stays Hinglish") — that rule is retired.

---

## 4. Category labels (resolved)
Categories are plain English, matching the actual Categories Settings screen:
Food & Dining, Transport, Shopping, Education, Medical, Hostel/Rent, Person/Contacts, Games, Bills, Others. (10 total, user-editable, each with an icon + delete + edit action.)

Category auto-prediction logic (AI-predicted, non-blocking save) is unchanged from PRD §6.1 / TRD §6 — only the *labels* were in question, not the prediction mechanism.

---

## 5. Chart type (resolved)
Statistics screen uses a **vertical bar chart** with a gradient fill (dark green top → light green bottom on each bar), not a line chart. This retires the former R-10.

---

## 6. Screens (as confirmed by reference images)

### 6.1 Onboarding sequence
1. **Startup / Get Started** — sticker mascot (arms crossed), headline "Paisa samjho, zindagi badlo" *(tagline stays as-is — this is a fixed brand tagline, not general UI copy, so the Hinglish-copy retirement in §3 does not apply to it)*, subtext "Your smart money companion for everyday finances", primary CTA **Get Started**, secondary "Already have an account? Log in". Dot pagination (3 dots) at bottom.
2. **Name screen** — "What should Wally call you?" — single text input, name field, **Continue** CTA. (Corrects prior open question — this screen collects name, not occupation or currency.)
3. **Budget screen** — "What's your monthly budget?" — ₹ numeric input defaulting to 0, helper text "You can change this anytime in Settings", **Get Started** CTA (final onboarding step).
4. Returning users skip straight to Home.

Note: no separate occupation or currency-selection screen exists in the reference set. If occupation-based logic is still wanted for category tailoring, that's a **new open decision** — flag before building, don't assume it back in.

### 6.2 Home screen (locked reference — do not deviate)
- Greeting: "Hello [Name] 👋" + circular profile avatar, top right
- "Monthly Overview" label + large ₹ amount (bold, forest green)
- Spent / Remaining two-column stat row
- Horizontal progress bar: green fill + black secondary segment, percentage labels inside filled circles (e.g. 95% / 05%)
- "Today's Spend" card: full-width, forest-green gradient background, white text, ₹ amount, delta badge (e.g. "↓14% than yesterday"), "Mostly on [Category]" on the right
- Three-way action row: **Pay** / **Add** / **Add Goal** (icon + label each, no fill, on card background)
- **Goals** section: list of goal cards (icon, name, progress "₹X / ₹Y", overflow menu), mint-green tinted background per card

### 6.3 Pay / Add flows
- Pay → UPI app picker → external handoff → return to capture screen (screenshot OCR or manual fill), per PRD §3 payment flow — unchanged logic, re-skin only to match tokens above
- Add → same two capture options (screenshot / manual), used for cash/missed transactions
- Category is never a blocking step — auto-predicted, editable chip after save (R-2, unchanged)

### 6.4 Statistics screen
- Header "Statistics" + export icon (top right)
- Segmented control: Week / Month / Year (active = filled green pill)
- Horizontal-scroll category summary cards (icon + label + ₹ total) — carousel with dot indicator
- "Spending Trend" card: bar chart, gradient-fill bars, value labels above each bar, month labels below
- "On Repeat" section: recurring bills list (icon, name, next-due date, amount, frequency badge, chevron)
- Floating **+** action button, bottom right, solid forest green circle

### 6.5 Transaction History
- Full chronological list, most recent first, GPay-style familiar pattern (per PRD §3 Stats screen intent)
- **Known bug to fix during rebuild**: broken date-grouping logic — verify date-header grouping (Today/Yesterday/date) computes from real transaction timestamps, not a stale/hardcoded index

### 6.6 Wally AI screen
- **Empty state**: "Hey, [Name] 👋" + "What's on your mind today?" + glowing gradient orb (Wally's chat avatar, distinct from sticker mascot — see §1) + two primary action cards (**Chat with Wally** / **Talk with Wally**) + 4 quick-action chips (Show my top expenses / Get tips to save more / Generate weekly recap / Bills due this week)
- **Chat state**: same header, orb collapses/shrinks as conversation starts, message input pill at bottom (attach icon, text field, mic icon)
- History icon top-right (past conversation log)

### 6.7 Settings hub
- Profile card at top (photo, full name)
- Grouped sections with green all-caps section labels: **GENERAL** (Profile, AI Preferences, Language, Budget & Currency, Categories), **PREFERENCES** (Notifications toggle, Export Data, Security), **SUPPORT** (About Walleto, Help & Support)
- Each row: icon (forest green outline) + label + chevron, mint-green card background grouping

### 6.8 AI Preferences → API Key Settings (resolved — BYOK confirmed)
- Confirmed via reference screenshot: dedicated screen with 4 key fields — **Gemini**, **OpenAI**, **Anthropic**, **Other AI** — each masked password-style input with eye-toggle, lock icon
- Footer trust note: "Your keys are safe with us — All API keys are encrypted and stored securely on your device only."
- This confirms R-13 (no bundled key, user supplies own) is correct and final — build exactly this.

### 6.9 Categories Settings
- "Categories Settings" header, "Manage your expense categories", count badge "YOUR CATEGORIES (10)"
- List: icon (colored circle) + English label + edit (pencil) + delete (trash) per row
- Bottom CTA: solid forest-green "+ Add Category" button

### 6.10 About Walleto
- App icon (green rounded-square, mascot holding wallet)
- "Walleto" wordmark, tagline "Paise Samjho, Zindagi Badlo" *(brand tagline — exempt from §3, same reasoning as onboarding tagline)*, version badge
- Short description, GitHub repo link card, "Built with ❤️ by [dev name]" card, footer copyright

**Known bug in reference image**: this screen shows "About Paisa Guru" as the header — leftover from the pre-rename build. Must render "About Walleto" everywhere, no exceptions, per the completed rename.

---

## 7. Non-negotiable rules (carried forward, unchanged)
- **No fake data, ever** — every score/trend/delta/stat is computed from real Room data. No placeholder shown as real. Empty states say so honestly.
- **Fully responsive** — no fixed/static positioning, respect WindowInsets, scale across phone/tablet/foldable.
- **Motion is mandatory** — ripple feedback, animated transitions, animated value changes, no instant snaps.
- **Design restraint** — one visual effect per element, consistent spacing/radius scale, mascot only where specified.
- **Category never blocks a transaction save** — auto-predict, editable chip after.
- **Carry-forward vs rewrite boundary** — Room entities, Repository/ViewModel, Groq/Gemini integration (with markdown-strip fix) are proven, extend don't replace. UI layer, nav visuals, onboarding are full rewrite.

---

## 8. Naming — final
- App name: **Walleto** everywhere (code constants, strings.xml, UI, package-level naming where reasonable)
- AI companion: **Wally** everywhere — replace every remaining "Guru" reference, including the About screen bug above
