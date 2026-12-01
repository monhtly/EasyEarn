# Easy Earn

An Android app prototype: earn points by playing games or doing surveys,
then redeem them for one reward only — a **Virtual Visa $5**.

- Package: `com.sans.easyearn`
- Min SDK 24, target SDK 34, Kotlin, single `MainActivity`
- No ads SDKs, no external dependencies beyond standard AndroidX
- No APK is included here — the local VM has no Android SDK. Build it with
  GitHub Actions (`.github/workflows/android.yml`) and download the APK
  from the run's artifacts.

## Points

- **100 points = $1**
- **$5 = 500 points**
- Home shows your balance, its dollar value, and a progress bar to $5.

## Tasks (demo only)

4 games + 4 surveys, all mock:

| Task | Points |
| --- | --- |
| Puzzle Game — play 10 min | 160 |
| Racing Game — reach Level 5 | 170 |
| Word Game — complete 20 levels | 170 |
| Match-3 Game — play 15 min | 170 |
| Survey: Shopping habits — 5 min | 150 |
| Survey: Gaming preferences — 7 min | 160 |
| Survey: Food and drinks — 6 min | 140 |
| Survey: Phones and tech — 8 min | 160 |

Completing all 8 earns 1280 points, enough for the $5 reward (500 points),
with 780 points to spare. The top 3 tasks earn 510 points, so 3 tasks
can unlock the $5 reward, and any 4 tasks definitely do.
Tapping a task simulates completing it (about 1.5 seconds), adds the
points, and marks it Done. Balance and completed tasks are saved in
SharedPreferences, so they persist when the app is closed. A Reset button
on Home clears demo progress.

## Redeem (demo only)

The only reward in the app is **Virtual Visa $5 for 500 points**.
The Redeem button stays locked until you have 500 points. Redeeming
deducts 500 points and shows a demo confirmation.

**No real payout is wired up, and no real Visa card is issued by this
prototype.** The note on the Redeem screen says the same thing.

## What real money would actually need

An app alone cannot create real money. For real payouts you would need
all three of these, and none of them is in this prototype:

1. **An offerwall provider** that pays the app owner per completion —
   e.g. Pollfish or AdGem for surveys, or a rewarded-play provider for
   games. That provider pays you a small amount per user completion,
   and you pass part of it on as points.
2. **A Visa payout provider** — e.g. Tremendous or Tango — with an
   account, API integration, and **funding**: you pre-pay / hold a
   balance with them, and they issue the $5 Virtual Visa cards.
3. **Real economics**: the offerwall has to pay you more per user than
   the $5 reward costs you to fulfil, after the payout provider's fees.
   If it does not, every redemption loses money.

Until those are set up and funded, this stays a demo with mock tasks.

## CPX Research

CPX Research is one option for the offerwall in step 1 above (real
surveys that pay the app owner per completion).

- The publisher must sign up at **cpx-research.com with their OWN
  email** — not Muse's email, and not anyone else's. Payouts, tax,
  and app ownership must be in the publisher's name.
- After signing up, the publisher gets a CPX App ID / API key from
  their CPX dashboard.
- Paste that App ID into `CPX_APP_ID` in
  `app/src/main/java/com/sans/easyearn/MainActivity.kt` (it is
  currently `""`, blank on purpose). The stub function
  `openCpxSurveys()` in the same file shows "CPX not connected yet -
  add your App ID" until an App ID is set.
- No CPX key is in this repo, no CPX account was created for it, and
  no CPX SDK dependency is added — the build stays on standard
  AndroidX only, so the CI build still goes green as-is. Adding the
  real CPX SDK is a separate step, after the publisher has their
  own CPX account.

## Build

Push to GitHub and the workflow builds a debug APK:

- Ubuntu runner, JDK 17, Gradle 8.2, `gradle assembleDebug`
- APK artifact: `easy-earn-debug`

Note: the GitHub App used for pushing cannot add files under
`.github/workflows/` (it lacks the "workflows" permission). If CI does
not run after the first push, add `.github/workflows/android.yml`
manually via the GitHub web UI.
