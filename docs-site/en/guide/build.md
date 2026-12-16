# Build & Deploy

## Requirements

| Item | Version / Notes |
|---|---|
| JDK | 17 |
| Gradle | bundled `./gradlew` (8.10.2 wrapper) |
| Android SDK | compileSdk / targetSdk 35, minSdk 23 |
| Android NDK | `29.0.14206865` |
| Go | 1.20+ (`core/src/main/golang/go.mod`) |
| CMake | bundled with Android SDK |
| Git | submodule `core/src/foss/golang/clash` (mihomo Alpha) |

## 1. Clone

```bash
git clone https://github.com/csc751/liuli-clash-pro.git
cd liuli-clash-pro
git submodule update --init --recursive
```

## 2. `local.properties`

```properties
sdk.dir=/path/to/Android/sdk
```

Optional:

```properties
custom.application.id=com.my.clash
remove.suffix=true
```

## 3. Assets

If `app/src/main/assets` rule databases are missing:

```bash
./gradlew downloadGeoFiles
```

Icons, wallpaper and local AARs are already in the repo.

## 4. Debug APK

```bash
./gradlew :app:assembleMetaDebug
```

Outputs:

```
app/build/outputs/apk/meta/debug/liuli-clash-2.11.38-meta-arm64-v8a-debug.apk
app/build/outputs/apk/meta/debug/liuli-clash-2.11.38-meta-universal-debug.apk
```

`meta` is the Liuli Clash Pro flavour; `alpha` is the upstream-style flavour.

## 5. Install

```bash
adb install -r app/build/outputs/apk/meta/debug/liuli-clash-2.11.38-meta-arm64-v8a-debug.apk
```

## 6. Release build

Create `signing.properties`:

```properties
keystore.path=/path/to/keystore.jks
keystore.password=your_store_password
key.alias=your_key_alias
key.password=your_key_password
```

Then:

```bash
./gradlew :app:assembleMetaRelease
```

## 7. Docs site deployment

The documentation site lives in `docs-site/`, built with VitePress and deployed to GitHub Pages via GitHub Actions:

```bash
cd docs-site
npm install
npm run docs:dev
npm run docs:build
```

Pushing to `main` triggers `.github/workflows/deploy-docs.yml`, published at:

`https://csc751.github.io/liuli-clash-pro/`

## Troubleshooting

- **AAPT2 `Exec format error`**: set `android.aapt2FromMavenOverride=/path/to/aapt2` in `gradle.properties`.
- **Slow dependency downloads**: the root build script prefers Aliyun mirrors; adjust order if needed.
- **High memory**: run `./gradlew --stop` after building.
