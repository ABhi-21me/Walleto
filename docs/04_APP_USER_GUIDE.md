# Walleto — App Guide

## What this app is
Walleto is a personal finance tracker built for Indian college students and young professionals. It's UPI-first (most spending happens through UPI apps outside this app), speaks Hinglish, and has a sarcastic AI companion called **Wally** who comments on your spending instead of just showing you numbers. The core idea: logging an expense should take seconds, not feel like data entry.

It's a native Android app (not a website or cross-platform app), so it behaves like a proper Android app — system back button, native navigation, works offline for anything that doesn't need AI.

---

## First-time setup (onboarding)

When you open the app for the first time, you go through a short setup before reaching the main app:

1. **Splash screen** — brief animation while the app loads
2. **Get started** — a welcome screen explaining what the app does
3. **Login/Signup** — create your local profile
4. **Budget question** — the app asks what your monthly budget is, so it has a baseline to track against from day one
5. **Role question** — asks what best describes you (student, working professional, freelancer, etc.), so the app can tailor categories and Wally's tone to your situation
6. **Ready to start** — final confirmation screen before you land in the app

If you already have a profile, none of this repeats — you go straight to the Home screen on every future open.

---

## Home screen
This is where you land every time you open the app. It's the single most important screen — everything else is one tap away from here.

What's on it:
- **Your Wally Score** — a 0–100 number that reflects your financial health right now, based on your real spending and budget data. It's not a vanity number; it changes as your habits change.
- **Wally's roast** — a short sarcastic comment reacting to your recent spending. If you overspent on food delivery this week, Wally will let you know about it.
- **Budget track** — a simple bar showing how much of your monthly budget you've used and how much is left.
- **Pay** — the button you tap when you're about to make a UPI payment.
- **Add** — the button you tap to log a transaction that already happened (cash spend, something you forgot to log, etc.)
- **Savings goal / wishlist** — a place to track something you're saving up to buy, so you can see progress toward it.

---

## Logging a payment (the "Pay" flow)
1. Tap **Pay** on the Home screen.
2. Pick which UPI app you want to pay through (GPay, PhonePe, Paytm, whichever you have).
3. Complete the payment in that app, like you normally would.
4. Come back to Walleto — you'll be asked how you want to record it:
   - **Screenshot** — upload a screenshot of the payment confirmation and the app fills in the details for you automatically.
   - **Manual** — type in the amount and merchant yourself.
5. That's it. You don't have to pick a category — the app figures that out on its own based on the merchant and amount. If it's confident, it just saves. If it's unsure (a merchant it hasn't seen before), it'll ask you once, quickly.

## Logging a missed or cash transaction (the "Add" flow)
Same idea as Pay, but for anything that didn't go through the app just now — cash spending, a transaction from earlier you forgot to log, or anything outside UPI. Same two options: screenshot or manual entry.

---

## Stats screen
A full list of every transaction you've logged, most recent first — similar to how your UPI app shows your own payment history. Easy to scroll back and check "what did I spend on X last week."

## Report screen
Where you see your spending as a chart instead of a list.
- Line chart of your spending, switchable between **weekly**, **monthly**, and **yearly** view.
- **Export** your data as an Excel or CSV file, if you want to look at it outside the app or share it.

## Chat with Wally
A chat screen where you can talk to Wally directly — ask about your spending patterns, get advice on saving, or just get roasted about that late-night food order. This is powered by AI, so it needs an internet connection to respond.

## Settings
Everything you'd expect to configure:
- **Personal info** — your profile details
- **Budget setting** — change your monthly budget
- **Privacy policy** — how your data is handled
- **Notifications** — reminders and alerts you get from the app
- **Manage categories** — the list of spending categories the app uses to sort your transactions

---

## What makes this app different from a generic expense tracker
- **You don't manually categorize every expense.** The AI does it, and only asks you when it's genuinely unsure.
- **Wally gives you commentary, not just charts.** It's meant to feel like a slightly judgmental friend, not a spreadsheet.
- **It's built around how Indian users actually pay** — UPI first, screenshot-based logging, Hinglish throughout.
- **The Score is always real.** It's never a placeholder or a default number — if you haven't logged enough data yet, the app will tell you honestly instead of showing a fake number.
