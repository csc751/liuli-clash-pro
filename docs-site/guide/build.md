# 构建与部署

## 环境要求

| 项目 | 版本 / 说明 |
|---|---|
| JDK | 17 |
| Gradle | 仓库自带 `./gradlew`（8.10.2 wrapper） |
| Android SDK | compileSdk / targetSdk 35，minSdk 23 |
| Android NDK | `29.0.14206865` |
| Go | 1.20+（`core/src/main/golang/go.mod`） |
| CMake | Android SDK 自带版本 |
| Git | 子模块 `core/src/foss/golang/clash`（mihomo Alpha） |

## 1. 克隆源码

```bash
git clone https://github.com/csc751/liuli-clash-pro.git
cd liuli-clash-pro
git submodule update --init --recursive
```

## 2. 配置 `local.properties`

在根目录创建 `local.properties`：

```properties
sdk.dir=/path/to/Android/sdk
```

可选：

```properties
# 自定义 applicationId（默认 com.liuli.clash）
custom.application.id=com.my.clash
# 去掉 .Pro / .Alpha 后缀
remove.suffix=true
```

## 3. 准备资源

`app/src/main/assets` 中的规则库若缺失，可以用 Gradle 任务下载：

```bash
./gradlew downloadGeoFiles
```

图标、壁纸和本地 AAR 已随仓库提供，无需额外准备。

## 4. 构建 Debug APK

```bash
./gradlew :app:assembleMetaDebug
```

产物：

```
app/build/outputs/apk/meta/debug/liuli-clash-2.11.38-meta-arm64-v8a-debug.apk
app/build/outputs/apk/meta/debug/liuli-clash-2.11.38-meta-universal-debug.apk
```

`meta` 是琉璃 Clash Pro 使用的变体；`alpha` 是原版风格变体。

## 5. 安装

```bash
adb install -r app/build/outputs/apk/meta/debug/liuli-clash-2.11.38-meta-arm64-v8a-debug.apk
```

## 6. Release 构建

在根目录创建 `signing.properties`：

```properties
keystore.path=/path/to/keystore.jks
keystore.password=your_store_password
key.alias=your_key_alias
key.password=your_key_password
```

然后：

```bash
./gradlew :app:assembleMetaRelease
```

## 7. 文档站部署

文档站在 `docs-site/`，使用 VitePress 构建，通过 GitHub Actions 自动发布到 GitHub Pages：

```bash
cd docs-site
npm install
npm run docs:dev      # 本地预览
npm run docs:build    # 输出到 .vitepress/dist
```

仓库包含 `.github/workflows/deploy-docs.yml`；推送到 `main` 后会自动构建并发布到：

`https://csc751.github.io/liuli-clash-pro/`

## 常见问题

- **AAPT2 报 `Exec format error`**：在 `gradle.properties` 中使用 `android.aapt2FromMavenOverride=/path/to/aapt2`。
- **依赖下载慢**：根 `build.gradle.kts` 已优先使用阿里云镜像，仍慢可调整仓库顺序。
- **内存占用高**：构建完成后运行 `./gradlew --stop`，或结束残留的 Gradle / Kotlin daemon。
