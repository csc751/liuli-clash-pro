# FAQ

## Proxy says "Working" but nothing loads?

1. Make sure VPN permission is granted.
2. Test node latency on the proxy page.
3. Check the proxy mode (Global proxies everything; Rule follows routing rules).
4. Check the logs page for connection errors.

## Profile count or last update looks wrong?

- The count covers all profiles in the app list.
- Last update is the maximum `updatedAt` across all profiles.
- Some subscription providers do not expose expiry or update interval; "Not set" / "Manual" is expected then.

## Why does used traffic differ from the notification?

The home screen shows the active profile's `upload + download` field — the subscription allowance usage. The notification may show live speed or per-session traffic.

## Text hard to read in dark theme?

A translucent black scrim is drawn between the wallpaper and the page in dark theme. If still unclear, switch to light theme.

## Why no wallpaper on About?

About intentionally keeps its own gradient background.

## Glass refraction looks weaker on older Android?

Refraction and shader effects depend on newer Android graphics capabilities; older versions fall back to a plain translucent surface.

## Can I modify and rebuild?

Yes. The project is GPL-3.0; modifications and redistributions are allowed under the license, keeping upstream copyright and license notices.
