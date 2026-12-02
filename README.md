<div align="center">

# Lockleaf

**Seal or free any PDF. On your phone, never in the cloud.**

Add a password to a PDF, or remove one you know.
No account, no upload, no internet permission. Files never leave the device.

[![CI](../../actions/workflows/ci.yml/badge.svg)](../../actions/workflows/ci.yml)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-2D6E61)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-B8392A)
![License](https://img.shields.io/badge/license-Apache--2.0-1C1A16)

<br>

<img src="docs/screenshots/1-home.png" width="200" alt="Home screen: Seal or free any PDF">&nbsp;
<img src="docs/screenshots/2-sealed.png" width="200" alt="A sealed PDF waiting for its password">&nbsp;
<img src="docs/screenshots/3-free.png" width="200" alt="The seal is broken: an unlocked copy is ready">&nbsp;
<img src="docs/screenshots/5-dark-sealed.png" width="200" alt="Dark theme">

</div>

---

## What it does

| You have | Lockleaf shows | You do |
|---|---|---|
| A normal PDF | **Open.** | Choose a password, **hold to seal** → a locked copy (AES-256) |
| A password-protected PDF | **Sealed.** | Enter the password, **hold to break seal** → an unlocked copy |
| A PDF that opens but blocks printing/copying | **Restricted.** | **Hold to remove limits** → an unrestricted copy |

Then **Save copy** anywhere (Downloads, Drive, SD card…) or **Share** it straight to another app.
Your original file is never modified.

You can start from the app, or use **Open with → Lockleaf** / **Share → Lockleaf** from any file manager, mail or chat app.

## Why it feels the way it does

A PDF password is a modern wax seal, so Lockleaf treats documents as sheets of paper:

- **The seal is the only strong color.** Wax red means sealed, verdigris green means open. You can read a file's state from across the room.
- **Press and hold to act.** Sealing or breaking a seal is deliberate. A ring of color fills the button like pressing wax, with a haptic click at the end. A stray tap only shows a hint. (TalkBack users get a normal double-tap action.)
- **The seal stamps on and cracks off.** The result is shown, not just told.

Full brand guide: [docs/brand-guidelines.md](docs/brand-guidelines.md)

## Privacy

- The app has **no `INTERNET` permission**. It physically cannot upload anything.
- Files are copied to the app's private cache while you work and wiped when you pick the next file.
- Passwords are held in memory only and never stored.
- Backups are disabled (`allowBackup="false"`).

## Install

Grab the latest APK from [Releases](../../releases), or build it yourself.

## Build

Requirements: JDK 17+ (21 recommended) and the Android SDK (platform 35).

```bash
./gradlew testDebugUnitTest   # unit tests (Robolectric, no device needed)
./gradlew assembleDebug       # app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug        # install on a connected device/emulator
```

### Releases

Push a tag and GitHub Actions builds, tests, signs and publishes an APK + AAB:

```bash
git tag v1.0.0 && git push origin v1.0.0
```

For a real signing key, add these repository secrets (otherwise the build is signed with a debug key):

| Secret | Value |
|---|---|
| `KEYSTORE_BASE64` | `base64 -w0 release.jks` |
| `KEYSTORE_PASSWORD` | keystore password |
| `KEY_ALIAS` | key alias |
| `KEY_PASSWORD` | key password |

Create a key once with:

```bash
keytool -genkeypair -v -keystore release.jks -alias lockleaf -keyalg RSA -keysize 4096 -validity 10000
```

## Project layout

```
app/src/main/java/app/lockleaf/
├── pdf/PdfLocker.kt        # inspect / lock / unlock — the whole PDF core
├── MainViewModel.kt        # screen state machine, file I/O off the main thread
├── MainActivity.kt         # pickers, open-with / share intents, sharing results
└── ui/
    ├── LockleafScreen.kt   # Empty → Ready → Done screens
    ├── HoldButton.kt       # press-and-hold action
    ├── Seal.kt             # the wax seal (stamp + crack animation)
    ├── DocSheet.kt         # the folded paper card
    └── theme/Theme.kt      # brand tokens, Fraunces typography
```

## Tech

Kotlin · Jetpack Compose · Material 3 · [PdfBox-Android](https://github.com/TomRoush/PdfBox-Android) (Apache-2.0) · Robolectric · GitHub Actions

Encryption is AES-256 (PDF 2.0 / revision 6), the strongest the PDF standard offers.

## Credits

- Display type: [Fraunces](https://github.com/undercasetype/Fraunces) by Undercase Type, SIL Open Font License 1.1
- PDF engine: PdfBox-Android by Tom Roush, a port of Apache PDFBox

## License

[Apache License 2.0](LICENSE)
