# Walleto — Product Requirements Document (PRD)

## 1. Product summary
Walleto is a native Android (Kotlin + Jetpack Compose) personal finance tracker for Indian college students and young professionals. It differentiates on: Hinglish UX copy, a sarcastic AI "Wally" companion, a proprietary Wally Score (0–100), UPI-first expense capture, and college-native spending categories.

This document defines **what** the rewrite must do. Technical implementation lives in the TRD. Visual language lives in the UI Design Prompt.

## 2. Target users
- Indian college students managing pocket money / part-time income
- Young professionals in their first 1–3 jobs, UPI-dependent spending habits
- Comfortable in Hinglish, expect fast, low-friction logging (most spend happens via UPI apps outside this app)

## 3. Core user flow (screen-by-screen)

### Onboarding (first launch only)
1. **Splash screen** — brief animation, app identity
2. **Get started screen** — value prop, single CTA
3. **Login / Signup screen**
4. **Budget screen** — "what's your budget" — sets initial monthly budget
5. **Role screen** — "what describes your role best" — sets occupation (student / working professional / freelancer / other) → feeds `UserProfile.occupation`
6. **Ready-to-start confirmation screen** — final onboarding step before entering the app
7. Returning users skip 2–6 and land directly on Home

### Home screen
Single scrollable screen containing (**updated to match the confirmed redesign — the old 0–100 Score concept and static roast line are retired from Home**):
- **Monthly Overview** — total ₹ amount, spent/remaining two-column stat row
- **Budget track** — horizontal progress bar (green fill + black secondary segment, percentage labels)
- **Today's Spend card** — gradient forest-green card: today's ₹ spend, delta vs yesterday, top category
- **Pay / Add / Add Goal** — three primary actions
- **Goals** — list of active savings goals with progress (ties into existing `SavingsGoal` entity)

Note: sarcastic "roast" commentary still exists in the product, but only inside the Wally AI chat screen — never as static Home-screen copy (see R-11). The Score concept is fully retired; budget-used percentage is the health signal now.

### Payment flow (UPI-first)
1. User taps **Pay**
2. Selects which UPI app to pay through (app picker — GPay, PhonePe, Paytm, etc.)
3. App hands off to the external UPI app; user completes payment there
4. On return, user is given **2 capture options**:
   - **Screenshot** — user provides a screenshot of the payment confirmation; app extracts amount/merchant via on-device OCR
   - **Manual fill** — user types amount, merchant, notes
5. Category is auto-predicted (see §6.1) — not a blocking step in this flow

### Add flow (missed/manual transactions)
- Triggered by the **Add** button on Home
- Same 2 capture options as the payment flow: **screenshot** or **manual entry**
- Used for cash spends, transactions made outside the app, or backfilling missed entries

### Statistics screen (merged — confirmed as one screen, not two)
The reference redesign combines what this doc previously split into "Stats" and "Report" into a single **Statistics** screen:
- Segmented toggle: **Week / Month / Year**
- Horizontal-scroll category summary cards (icon, label, ₹ total)
- **Spending Trend**: vertical bar chart with gradient-fill bars, value labels
- **On Repeat**: recurring bills/subscriptions list (next due date, amount, frequency)
- **Export** icon (top right): Excel (.xlsx) and CSV formats

### Transaction History screen (separate from Statistics)
- Full chronological transaction list, most recent first, GPay-style familiar pattern
- **Known bug to fix during rebuild**: date-grouping logic is currently broken — must compute Today/Yesterday/date headers from real timestamps

### AI chat (Wally)
- Persistent chat log
- Purpose: discuss how to manage savings, ask questions about spending, get sarcastic commentary
- Groq/Gemini-backed; markdown must be stripped before rendering (known critical bug — see TRD)

### Settings hub
- Personal info
- Budget setting
- Privacy policy
- Notifications / reminders
- Manage categories

## 4. Non-functional requirements (product-level)
- **Fully responsive**: every screen must render correctly across all Android device sizes and aspect ratios (small phones, tall phones, tablets, foldables) with zero fixed/static-position elements that can clip or overlap. This is a hard product requirement, not a nice-to-have — see TRD §3 for the technical mandate.
- **Hinglish throughout**: all user-facing copy, including Wally's roast lines and onboarding copy, in Hindi-English mixed register consistent with existing app voice.
- **Low friction on capture**: payment logging should never feel like data entry. Category selection in particular must not block the flow (see §6.1).

## 5. Out of scope (deferred to v2)
- Split expenses
- Anonymous benchmarking against other users

## 6. Non-negotiable product rules

### 6.1 Category auto-detection (resolves the "category friction" problem)
Category selection is a known UX barrier if forced as a blocking step during payment. Resolution:
- AI (Groq/Gemini) predicts category from merchant name + amount pattern + user's historical category choices for similar merchants
- Transaction saves immediately with `isAutoPredicted = true` and the predicted category
- Category appears as an **editable chip** on the transaction (Home feed, Stats screen) — user can tap to correct, but is never forced to choose before the transaction saves
- Manual category selection is only surfaced as an *optional* prompt when AI confidence is low (new/unrecognized merchant) — same intent-framing pattern already used for People category (Gift vs Udhaar), not a generic dropdown

### 6.2 No fake data, ever (carried forward from existing build)
Score, trends, deltas, and any displayed statistic must be derived from real stored data. No default/placeholder values presented as real data (e.g. a Score defaulting to 75 with zero transactions). Empty states must say so honestly.

## 7. Success signals (informal, no analytics infra assumed)
- User can complete a full payment-to-logged-transaction cycle in under 3 taps after returning from the UPI app
- Onboarding (steps 1–6) completable in under 60 seconds
- Report export produces a file usable in Excel/Sheets without manual cleanup
