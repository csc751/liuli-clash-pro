# Install

## Requirements

| Item | Requirement |
|---|---|
| Android | 6.0+ (`minSdk 23`), 10+ recommended |
| ABI | arm64-v8a (most phones), armeabi-v7a, x86, x86_64 |
| Version | 2.11.38, package `com.liuli.clash.pro` |

## From Releases

1. Open [GitHub Releases](https://github.com/csc751/liuli-clash-pro/releases).
2. Download the APK matching your device; pick `arm64-v8a` or `universal` if unsure.
3. Tap the APK on the phone and allow installing from unknown sources.
4. On first launch, grant VPN permission — it is required for the local TUN proxy.

> Liuli Clash Pro is a community fork and is not affiliated with MetaCubeX.

## First setup

1. Open the app and go to Profiles.
2. Add a subscription URL or import a local profile file.
3. Select a profile and return to the home screen.
4. Tap the "Stopped" status card, then tap "Stopped · Tap to start" to start the proxy.

## Updating

APKs signed with the same key can be installed over the previous version, keeping profiles and permissions. Different keys require uninstalling first; export your profiles before doing so.

## Build and install manually

```bash
./gradlew :app:assembleMetaDebug
adb install -r app/build/outputs/apk/meta/debug/liuli-clash-2.11.38-meta-arm64-v8a-debug.apk
```

See [Build & Deploy](/en/guide/build) for full build details.
