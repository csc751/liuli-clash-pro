---
title: Changelog
---

# Changelog

> Timeline starts from v2.11.38. Versioning rule: `2.11.38` is the baseline; each release bumps by `0.00.01`.

## v2.11.39 · 2026-12-17

- **miuix component coverage expanded further**: the settings home, app settings, network settings, override settings, Meta feature settings, access control, log history page and log detail page are all migrated to real miuix components.
- Settings screens now use miuix `Scaffold`, `TopAppBar`, `Card`, `ArrowPreference`, `SwitchPreference`, `TextField`, `TextButton`, `OverlayDialog`/`WindowDialog` and related components; input and confirmation dialogs follow miuix style, with keyboard overlap, dropdown anchoring and width fixes.
- The log page uses miuix card lists: entering the Logs tab while recording opens the live log screen automatically; stopping recording returns to the tabbed main Logs screen with the bottom bar; fixed confirmation dialog animation and overlap with the floating bottom bar.
- App version bumped from `2.11.38` to `2.11.39` (versionCode `211038` → `211039`).

## v2.11.38 · baseline

- Liuli Clash Pro interface redesign based on Clash Meta for Android v2.11.38: liquid glass bottom bar, miuix-style home cards, built-in wallpaper, animated About page and new icons.
- Keeps the complete upstream proxy core, profiles, proxy groups, rule/global/direct modes, logs, access control and Meta features.
