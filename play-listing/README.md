# TorchKeep · Google Play listing kit

Everything needed to fill in Play Console for `in.captaintorch.vault`. Prepared 2026-12-10, updated 2026-12-11 to match the real Play Console screens.

## Files in this folder

| File | Use in Play Console |
|---|---|
| `app-icon-512.png` | Store listing → App icon (512×512), Classic |
| `app-icon-512-glass.png` | Store listing → App icon (512×512), Glass (from 2.0.0) |
| `feature-graphic-1024x500.png` | Store listing → Feature graphic |
| `screenshots/` | Store listing → Phone screenshots (take them with the screenshot build, see "Screenshots" below; 2 minimum, 4 to 8 recommended) |

## Create app (Play Console → Create app)

| Field | Answer |
|---|---|
| App name | `TorchKeep: Credit & Gift Cards` |
| Default language | English (India) – en-IN |
| App or game | App |
| Free or paid | Free |
| Declarations | Tick both (Developer Program Policies, US export laws) |

## Store listing

**App name** (30 max)
```
TorchKeep: Credit & Gift Cards
```

**Short description** (80 max)
```
Offline, encrypted vault for your credit cards and gift cards. No internet.
```

**Full description** (4,000 max)
```
TorchKeep keeps your credit card and gift card details on your phone, locked behind your fingerprint or screen lock. It has no internet permission, so your card details can never leave your phone.

WHY TORCHKEEP

✦ Totally offline
The app does not have the internet permission. No servers, no accounts, no sign-in, no cloud sync, no analytics and no ads.

✦ Bank-grade encryption
Every card is encrypted with AES-256-GCM. The key lives in your phone's secure hardware (Android Keystore, StrongBox where available) and unlocks only with your fingerprint, face or screen lock.

✦ Locks itself
TorchKeep locks when you leave the app, or after a delay you choose. Turning the screen off always locks it. Screenshots and screen recording are blocked, and the app shows blank in Recents.

✦ Safer copying
Copied numbers are marked sensitive and cleared from the clipboard after 45 seconds. Revealed numbers hide again after 20 seconds.

CREDIT CARDS

✦ Add a card in seconds: tap it on your phone (NFC) to read the number and expiry, scan a photo of it, or type it in
✦ Pick your bank and card from a list of 450+ Indian credit cards
✦ Cards shown in their real colours, with bank and network logos
✦ The bank is suggested from the first 6 digits of the card number
✦ One-tap copy for number, expiry, CVV, or all three
✦ Payment due dates with reminders
✦ Pin favourites, group by bank, collapse or expand all, filter, and sort by bank, recently added, expiry or due date
✦ Light, dark and four more themes, accent colours, fonts and text sizes

GIFT CARDS

✦ Paste or share gift card messages, or scan a photo or screenshot (barcodes and QR codes too), and TorchKeep pulls out the card numbers, PINs, amounts and expiry
✦ Expiry reminders before a card runs out
✦ Record partial spends: the balance updates and the card is marked used at zero
✦ Pay an amount: TorchKeep picks cards of that brand, soonest expiry first, and copies them all
✦ Note where you bought each card and what you paid, and see what you saved this year
✦ Grouped by brand in brand colours, with copy for number, PIN, or both, and redeem links for Amazon, Flipkart and Google Play
✦ Select several cards to copy, mark used or delete them together

BACKUP

✦ Encrypted backup file protected by a passphrase you choose, saved wherever you like. Restore it on a new phone.

TorchKeep is made by CaptainTorch, an independent guide to Indian credit cards. It is not a bank and does not issue cards or process payments.
```

**App category:** Finance (App, not game)
**Tags (up to 5, use Search tags):** Personal finance, Password manager (or Security), Productivity, Shopping. Avoid Banking and Payments.
**Contact email:** contact@captaintorch.in (phone: leave blank)
**Website:** https://captaintorch.in
**External marketing:** leave on
**Privacy policy:** https://captaintorch.in/torchkeep/privacy (live)

## App content (Policy and programs → App content)

Answers in the order Play Console shows them (same flow as the CaptainTorch app, with TorchKeep's answers).

**1. Privacy policy:** https://captaintorch.in/torchkeep/privacy

**2. App access ("Sign in details" → Is any part of your app restricted?):** **Yes**, because the list includes "biometric authentication" and the app opens only after the phone's fingerprint, face or screen lock. Tap Add instructions:
- Name: `Phone screen lock`
- Username / password: leave blank (or tick "No username or password required" if shown)
- Leave "Allow Android to use the credentials..." unticked
- Any other information required to access your app:
```
TorchKeep has no account or login. It is an offline vault that unlocks with the device's own security: fingerprint, face unlock, or the device PIN/pattern/password.

To review:
1. Make sure the test device has a screen lock set (Settings > Security > Screen lock). If no screen lock is set, the app shows a "Set a screen lock" screen with a button that opens those settings.
2. Open TorchKeep and confirm with the device's fingerprint, face or PIN.
3. All features are then available. No codes, payments or other devices are needed.

To add a sample card, tap "Add card" and enter test number 4111 1111 1111 1111 with any future expiry.
```

**3. Ads:** **No**, my app does not contain ads

**4. Content rating**
- Email: contact@captaintorch.in · Category: **All other app types** · agree to IARC terms
- Violence, fear, sexuality, language, controlled substances, gambling, hate speech: all **No**
- Users interact or exchange content: **No**
- Online Content (content not part of the initial download): **No** (fully offline)
- Share user's precise location: **No**
- Purchase digital goods: **No**
- Cash rewards, gift cards, play-to-earn, crypto, NFTs: **No**, both boxes unticked (the app stores gift cards the user owns; it gives no rewards)
- Web browser or search engine: **No**
- Primarily news or educational: **No**
- Next → Submit

**5. Target audience:** tick only **18 and over**. Could the store listing unintentionally appeal to children? **No**

**6. News app:** **No**

**7. Data safety**
- Does your app collect or share any of the required user data types? **No**
- If still asked: account creation → "My app does not allow users to create an account"; deletion URL → https://captaintorch.in/torchkeep/privacy
- No data types to tick → preview → Save. Listing shows "No data collected" and "No data shared".

Why No: Play counts data as collected only when it leaves the device. TorchKeep has no INTERNET permission, so nothing leaves the phone.

**8. Government app:** **No**

**9. Financial features:** tick only **My app doesn't provide any financial features** (don't tick payments, wallets or anything else)

**10. Advertising ID:** Does your app use advertising ID? **No** (no AD_ID permission in the build)

**11. Health apps:** **My app does not have any health features**

**12. App-level trader status and Terms of Service**
- Does your trader status apply to this app? **Yes**
- Terms of Service link: https://captaintorch.in/terms
- If Save is greyed out: tap No, then Yes, then Save

### Permissions Play may ask about

| Permission | Why |
|---|---|
| NFC | Read the card number and expiry when the user taps a card |
| POST_NOTIFICATIONS | Payment due date reminders the user turns on |
| RECEIVE_BOOT_COMPLETED | Re-schedule those reminders after a restart |

No camera permission (the scan uses the system camera app or gallery), no exact alarms, no location, no contacts, no internet.

## Release

**Bundle:** `../TorchKeep-1.0.0-play.aab` (after signing, see below). versionCode 21, versionName 1.0.0, minSdk 30, targetSdk 36.

**Track:** Production → Countries / regions → India → Create new release → keep Google-generated key → Upload → check versionCode 21 (1.0.0). Country India (organization accounts can skip the 12-tester closed test). Internal testing first is optional.

**Release name:** `1.0.0`

**Release notes** (paste exactly, tags included)
```
<en-IN>
First release of TorchKeep: an offline, encrypted vault for your credit cards and gift cards. Tap or scan a card to add it, copy details in one tap, set due date reminders, and back up to an encrypted file.
</en-IN>
```

## Release history

**2.0.1** (versionCode 39, `../TorchKeep-2.0.1-build39-play.aab`), release name `2.0.1`. If 38 is not live yet, upload 39 in its place with the 2.0.0 notes below plus the fix line. Notes:

```
<en-IN>
• Fixed: in rare cases the vault could stop unlocking after the app restarted during the very first unlock
• Gift cards sorted by brand: every brand has its own heading and stack
</en-IN>
```

**2.0.0** (versionCode 38, `../TorchKeep-2.0.0-build38-play.aab`; build 37 was signed but not used), release name `2.0.0`, notes:
```
<en-IN>
• New Glass look: frosted glass, swipe a card for quick actions, stacked or compact cards. Your current look stays until you switch
• Glass strength: Clear, Frosted or Solid
• Bank accounts: number, IFSC, MMID, customer ID. Paste a bank message to fill them in, share in one tap
• Quick tour, in Settings or Classic's menu
• Share gift card messages or card photos to TorchKeep
• Debit cards, search and filters
• Fixed: scanning card photos and QR codes
Thanks Schoudhary023 and krsambhav
</en-IN>
```

**1.3.1** (versionCode 36, `../TorchKeep-1.3.1-build36-play.aab`), release name `1.3.1`, notes:
```
<en-IN>
• Redeem on a gift card copies the code, puts the PIN in a notification and opens the brand's redeem page (Amazon, Flipkart, Google Play)
• Already saved gift cards are no longer added twice: new details like amount, PIN or expiry fill in what's missing
• Amazon Pay e-mails: every card found, with its amount
• Amazon codes made of letters only are read
</en-IN>
```

**1.3.0** (versionCode 35, `../TorchKeep-1.3.0-build35-play.aab`), release name `1.3.0`, notes:
```
<en-IN>
• Debit cards: set a card as Credit or Debit; debit skips payment reminders
• Search by bank, card name, cardholder or last four digits
• Filter by card type, bank and cardholder
• Share a gift card message or card photo to TorchKeep
• Last four digits on stacked cards
• Reads card numbers printed on two lines
• Safer gift card PIN matching and backup imports
• Fixed: unlock ignored after a fingerprint check
• Fixed: empty backup if the vault locked mid-export
Thanks krsambhav and Schoudhary023
</en-IN>
```

**1.2.1** (versionCode 34, `../TorchKeep-1.2.1-build34-play.aab`), release name `1.2.1`, notes:
```
<en-IN>
• Redeem gift cards: code and PIN in a notification, Next for several
• Mark a gift card used from the list
• Reads spaced codes (Flipkart), Google Play and Amazon Shopping Vouchers
• Mixed-brand pastes: each card gets its brand
• One code pasted: a simple single card form
• Warns if your keyboard (like Samsung) keeps copied numbers
• Backup export and card sharing ask for your fingerprint again
• Typed CVV cleared on lock; scanner logging off
Security audit: github.com/yashsartanpara/TorchKeep
</en-IN>
```

**1.2.0** (versionCode 32, `../TorchKeep-1.2.0-build32-play.aab`), release name `1.2.0`, notes:
```
<en-IN>
Gift cards got a big upgrade:
• Expiry reminders before a card runs out
• Partial spends: the balance updates and the card turns Used at zero
• Pay an amount: picks cards soonest expiry first and copies them all
• Scan a photo or screenshot, barcodes and QR codes too
• Purchase details and a yearly savings total
Also new: bank and network logos, bank suggested from the card number, more reliable Tap card, collapse or expand all, and a duplicate check.
</en-IN>
```

## Status

- Bundle signed: `captaintorch-vault\TorchKeep-1.0.0-play.aab` (build 21, upload key SHA-256 42:F4:DD:0A...). Next time sign with `sign-play.ps1`.
- Privacy page live, screenshots ready in `screenshots/` (personal details replaced with samples).

## Screenshots

The real app blocks screenshots (FLAG_SECURE). Use the screenshot build `TorchKeep-shots.apk` instead:

- Build it with `./gradlew assembleShots` (output `app/build/outputs/apk/shots/app-shots.apk`). It installs as a separate app (`in.captaintorch.vault.shots`), so it never touches your real vault, and it allows screenshots.
- Add **sample cards only** (for example 4111 1111 1111 1111, 5555 5555 5555 4444, any future expiry, a made-up name). Never screenshot real cards.
- Suggested shots, in order: card list (card view), card details, add card (bank and card dropdown), compact list, gift cards, due date reminder, CaptainTorch (Classic) and Ember themes.
- Uninstall it when done. Never upload it to Play.

## Future builds

`./gradlew bundleRelease` with JAVA_HOME set (see the main README). Raise versionCode every upload; keep versionName as the user wants it. Check `aapt2 dump permissions` shows no INTERNET.
