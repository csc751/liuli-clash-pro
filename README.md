<div align="center">

<img src="docs/icon.png" alt="琉璃 Clash Pro" width="128" />

# 琉璃 Clash Pro

**Liuli Clash Pro** · 基于 Clash Meta for Android 的开源二次创作

[![GitHub stars](https://img.shields.io/github/stars/csc751/liuli-clash-pro?style=flat&label=stars)](https://github.com/csc751)
[![GitHub forks](https://img.shields.io/github/forks/csc751/liuli-clash-pro?style=flat&label=forks)](https://github.com/csc751)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL--3.0-blue.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%206.0%2B-green.svg)](#-关于)

[中文](#-中文) · [English](#-english)

</div>

### 更新日志

> 时间轴从 v2.11.38 开始记录。版本号规则：`2.11.38` 为基线版本，后续每版递增 `0.00.01`。

#### v2.11.39 · 2026-12-17
- **miuix 组件范围继续扩大**：设置主页、应用设置、网络设置、覆写设置、Meta 特性设置、访问控制、日志列表页与日志详情页全部迁移到真实 miuix 组件。
- 设置相关页面改用 miuix `Scaffold`、`TopAppBar`、`Card`、`ArrowPreference`、`SwitchPreference`、`TextField`、`TextButton`、`OverlayDialog`/`WindowDialog` 等组件，输入弹窗和确认弹窗统一为 miuix 风格，并修复键盘遮挡、下拉菜单锚定与宽度问题。
- 日志页改为 miuix 卡片列表：进入日志 Tab 时，如果正在记录日志会自动打开实时日志页；停止记录后返回带底部导航栏的主界面日志 Tab；修复清空日志确认弹窗动画与底栏重叠问题。
- 应用版本从 `2.11.38` 提升到 `2.11.39`（versionCode `211038` → `211039`）。

#### v2.11.38 · 基础版本
- 基于 Clash Meta for Android v2.11.38 的琉璃 Clash Pro 界面重做版本：液态玻璃底栏、miuix 风格首页卡片、内置壁纸、动画关于页和新图标。
- 保留原版完整代理内核、订阅、代理组、规则/全局/直连模式、日志、访问控制与 Meta 特性能力。


---

## 中文

### 谁痛苦，谁改变

Clash Meta for Android（原版）使用传统的 Material 界面：功能齐全，但首页信息较少，入口都堆在列表里。琉璃 Clash Pro 在保持完整代理内核和全部上游功能的基础上，围绕“打开就能看到当前状态”重做了界面。

| 原版 Clash Meta for Android | 琉璃 Clash Pro |
|:---:|:---:|
| <img src="docs/screenshots/clash-meta-original.jpg" width="360" alt="Clash Meta for Android 原版首页" /> | <img src="docs/screenshots/liuli-clash-pro.jpg" width="360" alt="琉璃 Clash Pro 首页" /> |

### 功能与界面改动

#### 液态玻璃底栏
首页使用 [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) 的 `LiquidBottomTabs`：底栏是浮动胶囊，四个入口「代理 / 日志 / 设置 / 关于」。底栏每次绘制时实时采样下方页面内容，支持按下放大、弹簧回弹与折射；切页或滚动时折射内容跟着变化。

#### miuix 风格首页
首页内容全部来自真实的 [miuix](https://github.com/compose-miuix-ui/miuix) 组件（`MiuixTheme`、`Card`、`Icon`、`Text`）：

- **状态大卡片**：显示「工作中 / 已停止」、当前模式标签和版本号；右下角是 SukiSU 风格的大号对勾图标。点击卡片会展开原来的两张操作卡（启动/停止、配置），统计卡和下方内容会随布局动画顺势下移，收起时再上移。
- **双统计卡**：左侧是订阅数量，右侧是多个订阅中最新的更新时间，自动显示 `5s前 / 12m前 / 3h前 / 7d前` 或 `yy/MM/dd`。
- **当前配置信息卡**：当前配置、代理模式、已用流量（显示「已用 / 总量」）、到期时间、更新间隔。点击进入订阅列表。

#### 内置壁纸
一张竖版壁纸覆盖首页、代理、日志、设置以及全部二级菜单（关于页除外），用 `CENTER_CROP` 等比铺满，不拉伸、不留黑边；深色主题在壁纸与页面之间加半透明蒙层，保证白字可读。底栏的实时折射采样也会带上壁纸。

#### 其他
- **关于页**：紫蓝粉渐变背景，移植 miuix 官方 OS3 背景着色器并随时间缓慢变色；保留 Clash Wiki / Clash Meta Core / Clash Meta for Android 三条链接，以及「琉璃 Clash Pro 作者·忆星河」和 GitHub 地址。
- **图标**：桌面图标、圆形图标、自适应图标前景、关于页图标和通知小图标统一替换为新图标。
- **完整上游能力**：订阅管理、规则/全局/直连模式、代理组、日志、访问控制、Meta 特性等核心功能保持原样。

### 项目结构

```
clash-compose/
├─ app/                    # Android 应用入口、MiuiX 卡片、玻璃底栏与内置壁纸
│  ├─ src/main/java/.../glasscompose/   # LiquidBottomTabs、HomeStatusCard、AboutPage、Os3Background
│  └─ src/main/res/        # 图标、主题、壁纸（drawable-nodpi/liuli_wallpaper.jpg）
├─ design/                 # 页面布局与 UI 设计（XML View 体系）
├─ service/                # Clash 服务、订阅管理、通知
├─ core/                   # Clash 内核桥接与 Go/C++ native 代码
├─ common/                 # 通用工具
├─ docs/                   # README 用图标与截图
└─ build.gradle.kts        # 根构建脚本（minSdk 23 / targetSdk 35）
```

### 部署与构建

#### 环境要求

| 项目 | 版本 / 说明 |
|---|---|
| JDK | 17 |
| Gradle | 使用仓库自带 `./gradlew`（Gradle 8.10.2 wrapper；本项目实际使用 Gradle 8.13） |
| Android SDK | `compileSdk` / `targetSdk` 35，`minSdk` 23（Android 6.0+） |
| Android NDK | `29.0.14206865` |
| Go | 1.20+（`core/src/main/golang/go.mod`） |
| CMake | Android SDK 自带版本 |
| Git | 需要子模块 `core/src/foss/golang/clash`（[mihomo](https://github.com/MetaCubeX/mihomo) `Alpha` 分支） |

#### 1. 克隆并初始化子模块

```bash
git clone https://github.com/csc751/liuli-clash-pro.git
cd liuli-clash-pro
git submodule update --init --recursive
```

如果只是想要能直接安装的包，可以直接下载 Releases 里的 APK，跳过下面步骤。

#### 2. 配置 `local.properties`

在项目根目录创建 `local.properties`：

```properties
sdk.dir=/path/to/Android/sdk
```

可选自定义应用包名与后缀：

```properties
# 自定义 applicationId（默认 com.liuli.clash）
custom.application.id=com.my.clash
# 去掉 .Pro / .Alpha 后缀
remove.suffix=true
```

#### 3. 准备原生依赖与资源

- **壁纸/图标等资源**已经随仓库提交，无需额外下载。
- **`app/src/main/assets` 下的规则库**（`geoip.metadb`、`geosite.dat`、`ASN.mmdb`、`BundleMRS.7z`）如缺失，可用 Gradle 任务下载：

  ```bash
  ./gradlew downloadGeoFiles
  ```

- **Go 核心**：`core/src/foss/golang/clash` 子模块初始化后，Gradle 会通过 Go 插件编译 `libclash.so`，需要本机 `go` 在 `PATH` 中。
- **本地 AAR**：`app/local-aars/backdrop.aar` 与 `shapes.aar` 已随仓库提供。

#### 4. 构建 Debug APK

```bash
# macOS / Linux / Windows Git Bash 通用
./gradlew :app:assembleMetaDebug
```

Windows 下使用：

```powershell
gradlew.bat :app:assembleMetaDebug
```

产物在：

```
app/build/outputs/apk/meta/debug/liuli-clash-2.11.39-meta-arm64-v8a-debug.apk
app/build/outputs/apk/meta/debug/liuli-clash-2.11.39-meta-universal-debug.apk
```

- **meta** 是琉璃 Clash Pro 使用的变体（包名 `com.liuli.clash.pro`，版本名后缀 `.Pro`）。
- **alpha** 是原版风格的另一个变体（`com.liuli.clash.alpha`）。
- `arm64-v8a` 是现在绝大多数手机使用的架构，若不确定可用 `universal`。

#### 5. 安装

```bash
adb install -r app/build/outputs/apk/meta/debug/liuli-clash-2.11.39-meta-arm64-v8a-debug.apk
```

或把 APK 传到手机后手动安装。

#### 6. Release 构建（可选）

在 `signing.properties` 写入自己的签名信息：

```properties
keystore.path=/path/to/keystore.jks
keystore.password=your_store_password
key.alias=your_key_alias
key.password=your_key_password
```

然后执行：

```bash
./gradlew :app:assembleMetaRelease
```

#### 7. 常见问题

- **AAPT2 报 `Exec format error` / `Syntax error`**：某些非 x86_64 环境（如手机上的 proot）需要指定可用的 aapt2，在 `gradle.properties` 中使用：

  ```properties
  android.aapt2FromMavenOverride=/path/to/your/aapt2
  ```

  Linux / macOS / Windows 正常桌面环境不需要这一项。

- **依赖下载慢**：根 `build.gradle.kts` 已优先使用阿里云镜像（`maven.aliyun.com`），仍慢可自行调整仓库顺序或配置代理。
- **构建时内存占用高**：任务结束后执行 `./gradlew --stop`，或直接结束残留的 Gradle / Kotlin daemon 进程。
- **壁纸只在部分页面出现**：壁纸通过 `BaseActivity` 的页面容器统一挂载；新增页面继承 `BaseActivity` 即可自动带上，关于页按设计不显示。

### 文档站

琉璃 Clash Pro 的在线文档使用 VitePress 编写，位于 `docs-site/`，构建产物发布到 GitHub Pages 的 `gh-pages` 分支：

- 中文：https://csc751.github.io/liuli-clash-pro/
- English：https://csc751.github.io/liuli-clash-pro/en/

本地预览：

```bash
cd docs-site
npm install
npm run docs:dev
```

发布站点：

```bash
cd docs-site
npm run docs:build
# 将 .vitepress/dist 内容发布到 gh-pages 分支
```

### 关于

- 基于 [Clash Meta for Android](https://github.com/MetaCubeX/ClashMetaForAndroid)（原版 v2.11.38）
- 内核：[Clash.Meta](https://github.com/MetaCubeX/Clash.Meta)
- 作者：忆星河 · [GitHub @csc751](https://github.com/csc751)
- 许可证：[GPL-3.0](LICENSE)

> 琉璃 Clash Pro 是社区二次创作项目，与 MetaCubeX 无关。原版项目版权归原作者所有，本项目同样以 GPL-3.0 开源。

---

<div align="center">
  <sub>Built with ☕ and 琉璃.</sub>
</div>

<div align="center">

### 如果这个项目让你少痛苦了一点，点个 Star 吧 ⭐

[![Star History Chart](https://api.star-history.com/svg?repos=csc751/liuli-clash-pro&type=Date)](https://github.com/csc751)

</div>

<details>
<summary><h3 style="display:inline">English</h3></summary>

## English

### Changelog

> Timeline starts from v2.11.38. Versioning rule: `2.11.38` is the baseline; each release bumps by `0.00.01`.

#### v2.11.39 · 2026-12-17
- **miuix component coverage expanded further**: the settings home, app settings, network settings, override settings, Meta feature settings, access control, log history page and log detail page are all migrated to real miuix components.
- Settings screens now use miuix `Scaffold`, `TopAppBar`, `Card`, `ArrowPreference`, `SwitchPreference`, `TextField`, `TextButton`, `OverlayDialog`/`WindowDialog` and related components; input and confirmation dialogs follow miuix style, with keyboard overlap, dropdown anchoring and width fixes.
- The log page uses miuix card lists: entering the Logs tab while recording opens the live log screen automatically; stopping recording returns to the tabbed main Logs screen with the bottom bar; fixed confirmation dialog animation and overlap with the floating bottom bar.
- App version bumped from `2.11.38` to `2.11.39` (versionCode `211038` → `211039`).

#### v2.11.38 · baseline
- Liuli Clash Pro interface redesign based on Clash Meta for Android v2.11.38: liquid glass bottom bar, miuix-style home cards, built-in wallpaper, animated About page and new icons.
- Keeps the complete upstream proxy core, profiles, proxy groups, rule/global/direct modes, logs, access control and Meta features.


### Who suffers, who changes

Clash Meta for Android (upstream) ships with a classic Material interface: everything works, but the home page is sparse and most entries live in lists. Liuli Clash Pro keeps the full proxy core and all upstream features while rebuilding the interface around "see your current state the moment you open it".

| Upstream Clash Meta for Android | Liuli Clash Pro |
|:---:|:---:|
| <img src="docs/screenshots/clash-meta-original.jpg" width="360" alt="Clash Meta for Android home" /> | <img src="docs/screenshots/liuli-clash-pro.jpg" width="360" alt="Liuli Clash Pro home" /> |

### What's new

#### Liquid glass bottom bar
Powered by [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) `LiquidBottomTabs`: a floating capsule with four entries (Proxy / Logs / Settings / About). It samples the page content beneath it on every draw, with press-scale, spring and refraction that follow page switches and scrolling.

#### miuix-style home
Built with the real [miuix](https://github.com/compose-miuix-ui/miuix) components (`MiuixTheme`, `Card`, `Icon`, `Text`):

- **Status hero card** — "Working / Stopped", a mode tag and version text, with a big SukiSU-style check icon at the bottom-right. Tapping it expands the two classic action cards (start/stop, profile); the stat tiles and everything below slide down, and slide back up when collapsed.
- **Two stat tiles** — subscription count on the left, the latest update time across all subscriptions on the right (`5s / 12m / 3h / 7d ago` or `yy/MM/dd`).
- **Current profile card** — active profile, proxy mode, used traffic ("used / total"), expiry and update interval. Tap to open the profile list.

#### Built-in wallpaper
One portrait wallpaper behind the home page, proxy, logs, settings and every secondary screen (About keeps its own gradient): `CENTER_CROP`, no stretching, no black bars. Dark theme adds a translucent scrim between wallpaper and page so white text stays readable, and the glass bar's live backdrop includes the wallpaper too.

#### More
- **About page** — purple-blue-pink animated gradient ported from miuix's official OS3 background shader; keeps the Clash Wiki / Clash Meta Core / Clash Meta for Android links, plus "琉璃 Clash Pro 作者·忆星河" and the GitHub link.
- **Icons** — launcher, round, adaptive foreground, About page and notification icons all share the new artwork.
- **Full upstream capabilities** — profiles, rule/global/direct mode, proxy groups, logs, access control and Meta features are unchanged.

### Project layout

```
clash-compose/
├─ app/                    # Android entry, miuix cards, glass bar and wallpaper
│  ├─ src/main/java/.../glasscompose/
│  └─ src/main/res/        # icons, themes, drawable-nodpi/liuli_wallpaper.jpg
├─ design/                 # XML View layouts and UI
├─ service/                # Clash service, profiles, notifications
├─ core/                   # core bridge and Go/C++ native code
├─ common/                 # shared utilities
├─ docs/                   # README icons and screenshots
└─ build.gradle.kts        # root build script (minSdk 23 / targetSdk 35)
```

### Build & deploy

#### Requirements

| Item | Version / Notes |
|---|---|
| JDK | 17 |
| Gradle | Bundled `./gradlew` (Gradle 8.10.2 wrapper; built with 8.13 locally) |
| Android SDK | `compileSdk`/`targetSdk` 35, `minSdk` 23 (Android 6.0+) |
| Android NDK | `29.0.14206865` |
| Go | 1.20+ (`core/src/main/golang/go.mod`) |
| CMake | bundled with Android SDK |
| Git | submodule `core/src/foss/golang/clash` ([mihomo](https://github.com/MetaCubeX/mihomo) `Alpha`) required |

#### 1. Clone with submodules

```bash
git clone https://github.com/csc751/liuli-clash-pro.git
cd liuli-clash-pro
git submodule update --init --recursive
```

If you only want an installable build, grab an APK from Releases instead.

#### 2. Configure `local.properties`

```properties
sdk.dir=/path/to/Android/sdk
```

Optional package customisation:

```properties
# custom applicationId (default: com.liuli.clash)
custom.application.id=com.my.clash
# strip the .Pro / .Alpha suffix
remove.suffix=true
```

#### 3. Prepare native deps & assets

- Wallpaper/icons are already in the repo.
- If `app/src/main/assets` rule databases (`geoip.metadb`, `geosite.dat`, `ASN.mmdb`, `BundleMRS.7z`) are missing, fetch them with:

  ```bash
  ./gradlew downloadGeoFiles
  ```

- **Go core**: after the submodule is initialised, Gradle builds `libclash.so` through the Go plugin; make sure `go` is on `PATH`.
- **Local AARs**: `app/local-aars/backdrop.aar` and `shapes.aar` are already included.

#### 4. Build the debug APK

```bash
./gradlew :app:assembleMetaDebug
```

On Windows use `gradlew.bat :app:assembleMetaDebug`.

Outputs:

```
app/build/outputs/apk/meta/debug/liuli-clash-2.11.39-meta-arm64-v8a-debug.apk
app/build/outputs/apk/meta/debug/liuli-clash-2.11.39-meta-universal-debug.apk
```

- **meta** is the Liuli Clash Pro flavour (package `com.liuli.clash.pro`, version suffix `.Pro`).
- **alpha** is the upstream-style flavour (package `com.liuli.clash.alpha`).
- `arm64-v8a` covers almost all current phones; use `universal` if unsure.

#### 5. Install

```bash
adb install -r app/build/outputs/apk/meta/debug/liuli-clash-2.11.39-meta-arm64-v8a-debug.apk
```

Or copy the APK to the phone and install it manually.

#### 6. Release build (optional)

Put your signing details in `signing.properties`:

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

#### 7. Troubleshooting

- **AAPT2 `Exec format error` / syntax error**: on unusual hosts (e.g. proot on a phone), point to a working binary via `gradle.properties`:

  ```properties
  android.aapt2FromMavenOverride=/path/to/your/aapt2
  ```

  Normal desktop Linux / macOS / Windows does not need this.

- **Slow dependency downloads**: the root `build.gradle.kts` already prefers Aliyun mirrors (`maven.aliyun.com`); adjust repository order or configure a proxy if still slow.
- **High build memory**: run `./gradlew --stop` after building, or kill leftover Gradle/Kotlin daemon processes.
- **Wallpaper missing on some screens**: it is attached by `BaseActivity`'s content wrapper; new screens extending `BaseActivity` get it automatically, while the About page intentionally keeps its gradient.

### About

- Based on [Clash Meta for Android](https://github.com/MetaCubeX/ClashMetaForAndroid) (upstream v2.11.38)
- Core: [Clash.Meta](https://github.com/MetaCubeX/Clash.Meta)
- Author: 忆星河 · [GitHub @csc751](https://github.com/csc751)
- License: [GPL-3.0](LICENSE)

> Liuli Clash Pro is a community fork and is not affiliated with MetaCubeX. Upstream copyrights belong to their original authors; this project is released under GPL-3.0 as well.

---

<div align="center">

### If this project made your day a little less painful, give it a Star ⭐

[![Star History Chart](https://api.star-history.com/svg?repos=csc751/liuli-clash-pro&type=Date)](https://github.com/csc751)

</div>

</details>

---

欢迎提出意见与建议，也欢迎到 [Issues](https://github.com/csc751/liuli-clash-pro/issues) 反馈问题。如果这个项目帮到了你，恳请点上宝贵的 Star ⭐️！
