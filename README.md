# Navigation bar for Kiosk Satellite

<p align="center"><img src="docs/images/bar.png" alt="The navigation bar along the bottom of a dashboard" width="720"></p>

A native navigation bar for wall panels: highlights the current page, opens menus and camera grids, and keeps the dashboard clear. **Requires Kiosk Satellite 2026.10.42 or newer.**

| Grid menu | List menu | Hidden |
| :---: | :---: | :---: |
| <img src="docs/images/grid.png" alt="A camera grid menu" width="260"> | <img src="docs/images/list.png" alt="A list menu of kiosk actions" width="260"> | <img src="docs/images/tab.png" alt="The bar hidden behind a tab" width="260"> |
| Long menus show as tiles | Short menus show as a list | Swipe down to hide behind a tab |

## Install

[![Install in Kiosk Satellite](https://kiosksatellite.com/img/badges/plugin-add.svg)](https://kiosksatellite.com/redirect/plugin/?repository=dimatx/kiosk-satellite-navbar)

Or add `https://github.com/dimatx/kiosk-satellite-navbar` under **Settings → Plugin Manager → Add plugin**. Enable it on each kiosk.

## Set up

1. Turn on **Navigation bar**. It starts with a Home item.
2. Open **Navigation bar** and add your items under **Items**.
3. Adjust position, size and hiding under **Appearance** and **Behavior**.
4. With Fleet Management, add it to a profile's **Plugins** row so every kiosk gets the same bar.

## What it shows

Each item has a **Label**, what it **Opens**, and optional icons.

| Opens | Result |
| --- | --- |
| Page, Built-in page | Opens it. The item lights up while it's shown |
| Menu | List, or a grid above 6 entries (up to 16). A long press opens it if the item also has a page |
| Camera view, Calendar | Opens that view |
| Kiosk action, App | Music, Now playing, Screensaver, App launcher, Reload, Start page, or an app |
| Any action, Kiosk link | Runs any action or `ks://` link |
| Web address | Loads an `https://` address |

| Setting | What it does |
| --- | --- |
| Position, Labels, Size, Opacity | Edge (Bottom, Top, Left, Right), label visibility, 80–140% size, translucency |
| Swipe to hide, Hide after | Swipe the bar behind a tab; auto-hide after N seconds |
| Keep the dashboard clear | Dashboard ends above the bar |
| Show over camera views | Bar stays over camera views, with a Close button |
| Hide the bar on | Pages, kiosk screens, popups and dialogs where the bar hides |

Full tables, menus, hiding, rails, gestures and build notes: [docs/reference.md](docs/reference.md).

## Layout

The bar sits on the bottom or top edge, or as a rail on the left or right. It follows each kiosk's **Scale UI** (2026.10.30 and newer).

## Privacy

Sends nothing anywhere. It asks Kiosk Satellite to open the pages, views and actions you configure, and reads which page is showing. It has no network access and never sees a Home Assistant token.

## Development

```sh
python3 tools/test.py
python3 tools/build.py
```

See [docs/reference.md](docs/reference.md#build-from-source) and [docs/releasing.md](docs/releasing.md). Changes: [CHANGELOG.md](CHANGELOG.md). Problems: [Issues](https://github.com/dimatx/kiosk-satellite-navbar/issues).

## More Kiosk Satellite plugins

- [Action bar](https://github.com/dimatx/kiosk-satellite-action-bar) — controls for lights, shades, locks and more
- [Live notifications](https://github.com/dimatx/kiosk-satellite-live-notifications) — rotating entity updates on dashboards and screensavers
- [Uptime card](https://github.com/dimatx/kiosk-satellite-uptime-card) — monitor status at a glance
- [Leak card](https://github.com/dimatx/ks-leak-card) — leak and battery status at a glance
- [Door card](https://github.com/dimatx/kiosk-satellite-door-card) — door and lock status at a glance

## Credits

Built for [Kiosk Satellite](https://github.com/jxlarrea/kiosk-satellite) by [@jxlarrea](https://github.com/jxlarrea), whose native plugin SDK, overlays, pickers and icons make a bar like this possible. Started from the [plugin template](https://github.com/jxlarrea/kiosk-satellite-plugins).

Loosely inspired by [lovelace-navbar-card](https://github.com/joseluis9595/lovelace-navbar-card) by [@joseluis9595](https://github.com/joseluis9595). SDK limits found along the way: [docs/sdk-gaps.md](docs/sdk-gaps.md).

## License

Apache-2.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE).
