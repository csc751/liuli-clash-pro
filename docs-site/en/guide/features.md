# Features

## Who suffers, who changes

Upstream Clash Meta for Android is complete but sparse on the home page. Liuli Clash Pro keeps rules, proxy groups, profiles and logs, while putting the common status right on the home screen.

## Liquid glass bottom bar

A floating capsule with **Proxy / Logs / Settings / About**, powered by [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) `LiquidBottomTabs`:

- samples the page content beneath it on every draw;
- refraction and blur follow tab switches and scrolling;
- press-scale, spring and highlight effects.

## miuix-style home

Built with real [miuix](https://github.com/compose-miuix-ui/miuix) components (`MiuixTheme`, `Card`, `Icon`, `Text`):

**Status hero card** — Working / Stopped, mode tag, version and a big check icon. Tapping it expands the classic action cards and slides the tiles below down; collapsing slides them back up.

**Two stat tiles** — profile count on the left, latest update time on the right.

**Current profile card** — active profile, proxy mode, used / total traffic, expiry and update interval.

## Built-in wallpaper

One portrait wallpaper behind the home page, proxy, logs, settings and every secondary screen (About keeps its own gradient), center-cropped with no stretching or black bars. Dark theme adds a translucent scrim for readable text, and the glass bar's live backdrop includes the wallpaper too.

## Gradient About page

Keeps the Clash Wiki, Clash Meta Core and Clash Meta for Android links, plus the author credit and GitHub link. The background ports miuix's official OS3 shader, slowly shifting purple-blue-pink.

## Relation to upstream

- Based on [Clash Meta for Android](https://github.com/MetaCubeX/ClashMetaForAndroid) v2.11.38.
- Core: [Clash.Meta](https://github.com/MetaCubeX/Clash.Meta).
- License: GPL-3.0, same as upstream.
- Liuli Clash Pro is a community fork and is not affiliated with MetaCubeX.
