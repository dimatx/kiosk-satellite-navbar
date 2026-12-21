<div align="center">

<img src="assets/icon.png" alt="Navigation bar" width="96">

# Navigation bar for Kiosk Satellite

### Every page, menu and camera, one tap away.

<p>
<a href="https://github.com/jxlarrea/kiosk-satellite"><img src="https://img.shields.io/badge/Kiosk%20Satellite-2026.10.42%2B-41BDF5.svg" alt="Kiosk Satellite 2026.10.42 or newer"></a>
<a href="https://github.com/dimatx/kiosk-satellite-navbar/releases/latest"><img src="https://img.shields.io/github/v/release/dimatx/kiosk-satellite-navbar?label=Release&color=e2702f" alt="The latest release"></a>
<a href="https://github.com/dimatx/kiosk-satellite-navbar/blob/main/LICENSE"><img src="https://img.shields.io/badge/License-Apache--2.0-green.svg" alt="Apache-2.0 license"></a>
</p>

A [Kiosk Satellite](https://github.com/jxlarrea/kiosk-satellite) plugin that gives your wall panel a native navigation bar, with menus and camera grids that open right from it.

<p>
<a href="https://kiosksatellite.com/redirect/plugin/?repository=dimatx/kiosk-satellite-navbar"><img src="https://kiosksatellite.com/img/badges/plugin-add.svg" alt="Install in Kiosk Satellite"></a>
</p>

<p>
<a href="#get-started">Get started</a> &middot;
<a href="#what-it-shows">What it shows</a> &middot;
<a href="#settings">Settings</a> &middot;
<a href="CHANGELOG.md">Changelog</a> &middot;
<a href="#contributing">Contributing</a>
</p>

<p>
<img src="docs/images/bar.png" alt="Navigation bar along the bottom of a dashboard" width="760">
</p>

</div>

## Features

| Menus as tiles | Menus as a list |
| :---: | :---: |
| ![Camera grid menu opening above the bar](docs/images/grid.png) | ![List menu of kiosk actions](docs/images/list.png) |
| Long menus show as tiles | Short menus show as a list |

| Out of the way | Where it fits |
| :---: | :---: |
| ![Bar hidden behind a small tab](docs/images/tab.png) | ![Bar as a rail on the left edge, with the current page lit](docs/images/rail.png) |
| Swipe the bar behind a tab, or let it hide after a delay | Bottom, top, or a rail on the left or right |

| Pick a page | Build a menu |
| :---: | :---: |
| ![The item editor with a label, a page and an icon](docs/images/editor-page.png) | ![The item editor with a menu and its entries](docs/images/editor-menu.png) |
| Choose the page an item opens and its icon | Add entries to a menu, up to 16 |

Also built in:

- 💡 **Current page lit.** The item for the page you are on stays highlighted.
- 📹 **Cameras and calendar.** Items open a camera view or the calendar directly.
- ⚡ **Any action.** An item runs a kiosk action, an app, a `ks://` link or a web address.
- 🔍 **Scales with the kiosk.** The bar follows each kiosk's **Scale UI**.
- 🖥️ **Fleet ready.** Add it to a profile's **Plugins** row and every kiosk gets the same bar.

<details>
<summary><b>Every feature in detail</b></summary>

- **Know where you are.** The item for the current page lights up.
- **Reach more with fewer taps.** Menus open as a list, or as a grid above 6 entries (up to 16). A long press opens a menu if the item also has a page.
- **Keep the dashboard clear.** Swipe the bar behind a tab, or hide it after a delay you choose. The dashboard can end above the bar instead of under it.
- **Put it where it fits.** Bottom or top as a full-width bar, left or right as a rail. Choose label visibility, 80-140% size and opacity.
- **Open anything.** A page, built-in page, menu, camera view, calendar, kiosk action, app, any action, a `ks://` link or an `https://` address.
- **Stay over cameras.** The bar can remain over camera views, with a Close button.
- **Hide it where it does not belong.** Name the pages, kiosk screens, popups and dialogs where the bar hides.
- **Follows Scale UI** on Kiosk Satellite 2026.10.30 and newer.
- **One bar for every kiosk** with Fleet Management.

</details>

## Get started

You need Kiosk Satellite **2026.10.42** or newer. Fleet Management is optional.

1. **Install it** with the badge above, or add `https://github.com/dimatx/kiosk-satellite-navbar` under **Settings → Plugin Manager → Add plugin**.
2. **Turn it on** for each kiosk. Switch on **Navigation bar** and it starts with a Home item.
3. **Add your items.** Open **Navigation bar** and add them under **Items**.
4. **Tune it.** Adjust position, size and hiding under **Appearance** and **Behavior**.
5. **Share it.** With Fleet Management, add the plugin to a profile's **Plugins** row so every kiosk gets the same bar.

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

## Settings

<img src="docs/images/settings.png" alt="The settings page with Appearance, Items, Behavior and Hide the bar on" width="360">

<details>
<summary><b>Every setting</b></summary>

| Setting | What it does |
| --- | --- |
| Position, Labels, Size, Opacity | Edge (Bottom, Top, Left, Right), label visibility, 80–140% size, translucency |
| Swipe to hide, Hide after | Swipe the bar behind a tab; auto-hide after N seconds |
| Keep the dashboard clear | Dashboard ends above the bar |
| Show over camera views | Bar stays over camera views, with a Close button |
| Hide the bar on | Pages, kiosk screens, popups and dialogs where the bar hides |

| Edge | Behavior |
| --- | --- |
| Bottom, Top | Full-width bar |
| Left, Right | Rail |

</details>

Menus, hiding, rails, gestures and build notes: [docs/reference.md](docs/reference.md).

## Where data goes

Nowhere. The bar sends nothing anywhere, has no network access and never sees a Home Assistant token. It asks Kiosk Satellite to open the pages, views and actions you configure, and reads which page is showing.

## Contributing

- **Test:** `python3 tools/test.py`
- **Build:** `python3 tools/build.py`
- **Release:** publish a `vX.Y.Z` release and the **Release** workflow attaches the assets. Never upload them by hand ([docs/releasing.md](docs/releasing.md)).
- **More:** [build from source](docs/reference.md#build-from-source), [changelog](CHANGELOG.md) and [Issues](https://github.com/dimatx/kiosk-satellite-navbar/issues).
## More Kiosk Satellite plugins

- [Action bar](https://github.com/dimatx/kiosk-satellite-action-bar) — controls for lights, shades, locks and more
- [Live notifications](https://github.com/dimatx/kiosk-satellite-live-notifications) — rotating entity updates on dashboards and screensavers
- [Uptime card](https://github.com/dimatx/kiosk-satellite-uptime-card) — monitor status at a glance
- [Door card](https://github.com/dimatx/kiosk-satellite-door-card) — door and lock status at a glance
- [Leak card](https://github.com/dimatx/ks-leak-card) — leak and battery status at a glance
- [Vehicle card](https://github.com/dimatx/kiosk-satellite-vehicle-card) — battery, charging and controls for your car
- [Battery card](https://github.com/dimatx/kiosk-satellite-battery-card) — low and critical batteries at a glance
- [Days until card](https://github.com/dimatx/ks-days-until-card) — countdown to your next event

## Credits

Built for [Kiosk Satellite](https://github.com/jxlarrea/kiosk-satellite) by [@jxlarrea](https://github.com/jxlarrea), whose native plugin SDK, overlays, pickers and icons make a bar like this possible. Started from the [plugin template](https://github.com/jxlarrea/kiosk-satellite-plugins).

Loosely inspired by [lovelace-navbar-card](https://github.com/joseluis9595/lovelace-navbar-card) by [@joseluis9595](https://github.com/joseluis9595). SDK limits found along the way: [docs/sdk-gaps.md](docs/sdk-gaps.md).

## License

Apache-2.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE).
