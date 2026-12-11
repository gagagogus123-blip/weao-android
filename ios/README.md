# WEAO Companion for iOS

Native SwiftUI port of the Android client. This is an MVP that covers the core experience:

- exploit list, search and quick filters
- sections, status, badges and recommendation score
- detail screen with links, breakdown, features and screenshots
- Roblox versions (current/future/past) with copy and RDD links
- theme and six accent colors, persisted locally
- favorites stored on device
- English/Russian UI selected from the system language

## Build

The iOS target is generated with [XcodeGen](https://github.com/yonaskolb/XcodeGen).
On macOS with Xcode 15+:

```bash
brew install xcodegen
bash build.sh
```

The unsigned IPA appears at `ios/WEAO-unsigned.ipa`. Esign can sign it with your
certificate. The app has no entitlements and does not use push, keychain sharing
or background modes.

## GitHub Actions

`../ci/ios.yml` is a ready workflow that builds the unsigned IPA on a macOS
runner and uploads it as an artifact. Copy it to `.github/workflows/ios.yml`
(or grant the GitHub CLI token `workflow` scope and push it), then run
**Actions → iOS unsigned IPA → Run workflow**.

## Notes

- The app is a tracker, not an executor: it only displays public WEAO data.
- Auto-update/install is intentionally not implemented on iOS. The app links to
  GitHub Releases; sideload updates are applied by Esign.
- The Android-specific floating navigation bubble, Jetpack Compose effects and
  Android update installer are not part of this MVP.
