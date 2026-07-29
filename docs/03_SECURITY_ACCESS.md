# Walleto — Security & Access Requirements

## 1. Data storage
- All financial data (transactions, budgets, savings goals, user profile) stored **locally only** in Room. No cloud sync in this build — flag explicitly if this changes later, since it would add a whole new data-protection surface (encryption in transit, backend auth, etc.) not currently scoped.
- Room database should use `SQLCipher` or Android's `EncryptedFile`/Jetpack Security library for at-rest encryption of the local DB, since this app stores real financial transaction data on-device. This was not explicitly present in the prior build — add it as a new requirement.

## 2. API key handling
- Groq and Gemini API keys must **never** be hardcoded in source (this was a previously-fixed bug in `BuildConfigHelper.kt` — do not reintroduce)
- Keys loaded from `local.properties` (gitignored) at build time via `BuildConfig` fields, or from Android Keystore if the key needs to be present at runtime beyond build-time injection
- If this app is ever distributed publicly (Play Store), do not ship a personal Groq/Gemini API key inside the APK at all — API calls should proxy through a minimal backend you control, or require the user to supply their own key. Flag this as a pre-launch blocker, not a v1 concern, but worth stating now so it's not a surprise later.

## 3. On-device permissions
- **Camera / storage access** for screenshot capture: request only `READ_MEDIA_IMAGES` (Android 13+) or scoped storage access via the system photo picker — do not request broad storage permissions. The system photo picker (`ActivityResultContracts.PickVisualMedia`) avoids needing storage permission entirely on modern Android and should be preferred.
- **No SMS/notification-listener permissions.** The screenshot-based capture flow means Walleto does not need `READ_SMS` or `BIND_NOTIFICATION_LISTENER_SERVICE`. Do not add these later without re-scoping — they are highly sensitive permissions that would require Play Store policy justification and materially increase the app's privacy footprint for a UPI-adjacent financial app.

## 4. OCR privacy
- Screenshot OCR must run **on-device** via ML Kit (as specified in TRD §5) — screenshots of UPI payment confirmations are sensitive (contain bank/UPI handle info) and must never be uploaded to any third-party service for parsing.
- Discard the screenshot bitmap from memory/cache after parsing unless the user explicitly opts to keep it attached to the transaction record.

## 5. AI chat data handling
- When sending data to Groq/Gemini for chat or category prediction, send only the minimum necessary fields (merchant name, amount, category history) — never send the user's full transaction history or profile in a single prompt unless the feature genuinely requires it (e.g. "help me plan savings" chat context can reasonably include recent spend summary, but should not include raw PII like full name/phone if avoidable).
- No transaction data should be used to train external models — this is standard for API-based Groq/Gemini usage (not fine-tuning), but worth stating as an explicit constraint so future features don't accidentally opt into training-data sharing.

## 6. Local export files
- Excel/CSV exports must go through Android's Storage Access Framework (`Intent.ACTION_CREATE_DOCUMENT` or share sheet) so the user explicitly chooses the destination — never silently write financial exports to public/shared storage.

## 7. Auth
- If Login/Signup screen implies account creation: clarify before building whether this is local-only (device-bound profile, no real auth backend) or backed by a real auth provider (Firebase Auth, etc.). Given the current architecture is local-Room-only with no backend, default assumption is a **local profile, not a networked account system** — confirm this before Antigravity builds a signup flow that implies server-side accounts that don't exist.
