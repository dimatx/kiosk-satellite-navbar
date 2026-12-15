# Reference

Details for the [Navigation bar](../README.md).

## Items

| Opens | You pick | A tap |
| --- | --- | --- |
| Page | A dashboard view | Opens it. The item lights up while it's shown |
| Built-in page | Energy, Map, Logbook, History, To-do, Media, or Other with a path | Opens a Home Assistant page. Stays lit on its tabs, such as Energy's Electricity and Gas |
| Any action | Anything you can pick in Gestures, including another plugin's command | Runs it. Use it for another plugin's view, or a kiosk screen the other choices lack, such as **Open the alarm list** |
| Kiosk link | A `ks://` link, such as `ks://dashboard/kitchen` | Opens a native dashboard or any kiosk screen with a link, such as `ks://timers`. Copy a dashboard's link from its menu. Needs 2026.10.45 |
| Camera view | One of the kiosk's camera views | Opens it |
| Calendar | Default, Day, Week, Month or Schedule | Opens the calendar. Default uses **Settings > Calendar** |
| Menu | Up to 16 entries | Opens beside the item, or centered on the bar if wider. More than 6 entries show as a grid |
| Kiosk action | Music, Now playing, Screensaver, App launcher, Reload or Start page | Runs it |
| App | An app from **Settings > App Launcher > Apps** | Opens it over the kiosk. **Refresh** after adding apps. The list is empty while the App Launcher is off or Lockdown Mode is on |
| Web address | An `https://` address | Loads it in the kiosk |

| Editing a page item | Editing a menu |
| :---: | :---: |
| <img src="images/editor-page.png" alt="Editing a page item" width="380"> | <img src="images/editor-menu.png" alt="Editing a menu item and its entries" width="380"> |

- **Icons.** Leave empty to pick one from the label (*Garage* gets a garage). **Selected icon** shows while the item's page is open.
- **Tap opens.** On a menu, pick a page: a tap opens it and a long press opens the menu. Empty: a tap opens the menu.
- **Order.** Drag rows by their handle. A bar holds up to 16 items.
- **Small screens.** Scroll the bar to reach hidden items. Menu grids use fewer columns, and tall menus scroll.

## Settings

<p align="center"><img src="images/settings.png" alt="The Navigation bar settings page" width="560"></p>

| Setting | What it does |
| --- | --- |
| Position | Bottom, Top, Left or Right. Left and Right make a vertical rail |
| Labels | Always, Active only or Never |
| Size | 80% to 140%, on top of **Scale UI** |
| Opacity | How much of the dashboard shows through |
| Swipe to hide | Start visible, Start hidden or Off |
| Hide after | Seconds without a tap before the bar hides. 0 keeps it visible |
| Keep the dashboard clear | The dashboard ends above the bar. On by default |
| Show over camera views | Keep the bar over camera views, with a Close button. On by default |
| Hide the bar on > Pages | Pages where the bar stays hidden. `energy` also covers its sub-pages |
| Hide the bar on > screens | Hide the bar over the Calendar, Music Library, alarm list, app launcher, Call a kiosk, Now Playing or other pages over the dashboard. Needs 2026.11.14. With **Now Playing** off, the bar still steps aside where it would cover Now Playing's controls, lyrics or queue (2026.12.16) |
| Hide the bar on > Popups and dialogs | Hide the bar over a native dashboard popup or more info dialog. On by default. Needs 2026.12.8 |

## Rails

<p align="center"><img src="images/rail.png" alt="The navigation bar as a rail on the left" width="560"></p>

On the left or right, the bar is a rail. Menus open beside it, a sideways swipe hides it behind a tab on the edge, and the dashboard keeps clear of it.

## Hiding the bar

Swipe the bar toward its edge to hide it behind a tab showing the current page's icon. Swipe or tap the tab to bring it back. While hidden, the dashboard keeps clear of the tab only.

**Hide after** pauses while a menu is open. A menu closes itself after 30 seconds; closing it restarts the countdown. Changes to **Hide after** apply immediately.

## Gestures and the kiosk drawer

Map **Show navigation bar**, **Hide navigation bar** and **Toggle navigation bar** to a gesture or the kiosk drawer, under the plugin's **Actions**.

## Build from source

Needs a JDK, Python 3 and the Android SDK (`ANDROID_HOME` set).

```sh
python3 tools/test.py
python3 tools/build.py
```

The ZIP lands in `dist/`. Install it with **Plugin Manager > Developer Tools > Install from ZIP**.

`tools/test.py` also runs the controller against a virtual clock and deferred host responses. For native layout checks, run `python3 tools/test_views.py --serial <adb-device-serial>` on an adb-connected device. It measures views without opening a window or installing an app, and cleans up afterward. It checks layout and drawable reuse, not compositor latency.
