# 安装

## 环境要求

| 项目 | 要求 |
|---|---|
| 系统 | Android 6.0 及以上（`minSdk 23`） |
| 推荐 | Android 10 及以上 |
| 架构 | arm64-v8a（主流手机）、armeabi-v7a、x86、x86_64 |
| 版本 | 2.11.38，包名 `com.liuli.clash.pro` |

## 从 Releases 安装

1. 打开 [GitHub Releases](https://github.com/csc751/liuli-clash-pro/releases)。
2. 下载适合自己设备架构的 APK；不确定时选 `arm64-v8a` 或 `universal`。
3. 在手机上点击 APK 安装，按系统提示允许「安装未知来源应用」。
4. 首次启动会申请 VPN 权限，用于创建本地 TUN 代理。

> 琉璃 Clash Pro 是社区二次创作项目，与 MetaCubeX 无关。

## 首次配置

1. 打开应用，进入「配置 / 订阅」页面。
2. 添加订阅：填写订阅链接，或从本地文件导入配置文件。
3. 选中一个配置并返回首页。
4. 点击首页的「已停止」状态卡，再点击弹出的「已停止 · 点此启动」即可启动代理。

## 覆盖安装与升级

同签名的新版 APK 可以直接覆盖安装，配置、订阅和权限都会保留。不同签名之间无法直接覆盖，需要先卸载旧版；卸载前请确认已导出需要的订阅。

## 手动构建后安装

```bash
./gradlew :app:assembleMetaDebug
adb install -r app/build/outputs/apk/meta/debug/liuli-clash-2.11.38-meta-arm64-v8a-debug.apk
```

完整的构建环境与参数见 [构建与部署](/guide/build)。
