// SPDX-License-Identifier: Apache-2.0
package com.shymoose.ksnavbar;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import me.jxl.kiosk.plugins.OverlayFactory;
import me.jxl.kiosk.plugins.OverlaySpec;
import me.jxl.kiosk.plugins.PluginHost;

/** Exercises the real controller with a virtual clock and deferred host callbacks, without drawing. */
public final class ControllerTest {
    private static int checks;

    public static void main(String[] args) throws Exception {
        menuTimeout();
        menuReplacement();
        changedDelay();
        cameraOrdering();
        viewsLayer();
        hideOnScreens();
        hideOverPopups();
        leaveScreens();
        foldOverScreens();
        statusRecovery();
        stoppedSession();
        layoutBounds();
        appChoices();
        chosenActions();
        System.out.println("ControllerTest: " + checks + " checks passed");
    }

    private static void menuTimeout() throws Exception {
        Fixture f = new Fixture(10);
        f.plugin.taps.onMenu(0, 0, 80);
        f.clock.advance(29_999);
        check(!collapsed(f.plugin), "open menu must suspend auto-hide");
        check(f.host.menu, "menu must stay open before 30 seconds");
        f.clock.advance(1);
        check(!f.host.menu, "menu must close at 30 seconds");
        f.clock.advance(9_999);
        check(!collapsed(f.plugin), "bar gets a fresh delay after menu closes");
        f.clock.advance(1);
        check(collapsed(f.plugin), "bar hides at 40 seconds");

        f = new Fixture(10);
        f.plugin.taps.onMenu(0, 0, 80);
        f.clock.advance(2_000);
        f.plugin.onEvent("overlay.closed", map("key", "menu"));
        f.clock.flush();
        f.clock.advance(9_999);
        check(!collapsed(f.plugin), "outside dismissal restarts the delay");
        f.clock.advance(1);
        check(collapsed(f.plugin), "outside dismissal eventually hides the bar");

        f = new Fixture(0);
        f.plugin.taps.onMenu(0, 0, 80);
        f.clock.advance(60_000);
        check(!f.host.menu && !collapsed(f.plugin), "zero delay keeps only the bar visible");
    }

    private static void changedDelay() throws Exception {
        Fixture f = new Fixture(60);
        f.clock.advance(5_000);
        int shows = f.host.barShows;
        f.plugin.configure(settings(2));
        f.clock.flush();
        check(shows == f.host.barShows, "delay-only change must not rebuild the overlay");
        f.clock.advance(2_000);
        check(collapsed(f.plugin), "new delay applies without a tap");

        f = new Fixture(2);
        f.plugin.configure(settings(0));
        f.clock.advance(10_000);
        check(!collapsed(f.plugin), "zero cancels an armed timer");
        f.plugin.configure(settings(1));
        f.plugin.execute("hide", Collections.emptyMap());
        f.clock.advance(5_000);
        check(!collapsed(f.plugin), "hidden bar has no auto-hide timer");
        f.plugin.execute("show", Collections.emptyMap());
        f.clock.flush();
        f.clock.advance(1_000);
        check(collapsed(f.plugin), "show starts a new timer");
    }

    private static void menuReplacement() throws Exception {
        Fixture f = new Fixture(5);
        f.plugin.taps.onMenu(0, 0, 80);
        OverlayFactory old = f.host.menus.get(0);
        f.plugin.taps.onMenu(0, 0, 80);
        f.plugin.taps.onMenu(0, 0, 80);
        old.onDestroy(null);
        f.clock.advance(10_000);
        check(!collapsed(f.plugin), "old menu destruction must not re-arm auto-hide");
        check((Integer) field(f.plugin, "openMenu") == 0, "old menu destruction preserves replacement");
        f.plugin.taps.onTarget(NavTarget.page("demo/page"));
        f.clock.advance(4_999);
        check(!collapsed(f.plugin), "choosing a menu entry restarts auto-hide");
        f.clock.advance(1);
        check(collapsed(f.plugin), "chosen menu entry eventually hides bar");
    }

    private static void cameraOrdering() throws Exception {
        Fixture f = new Fixture(0, false);
        setField(f.plugin, "viewsLayer", false);
        f.plugin.onEvent("ks.camera.view", camera(true, "new"));
        f.host.reply("getCameraViewState", true, camera(false, null), null);
        f.clock.flush();
        check("new".equals(field(f.plugin, "camera")), "late startup read must not overwrite a camera event");
        check(!(Boolean) field(f.plugin, "builtOver"), "unknown screensaver state stays below KS");
        f.plugin.onEvent("ks.screensaver.state", map("active", false));
        f.host.reply("isScreensaverActive", true, true, null);
        f.clock.flush();
        check((Boolean) field(f.plugin, "builtOver"), "late screensaver read must not overwrite an event");
        f.plugin.onEvent("ks.screensaver.state", map("active", true));
        f.clock.flush();
        check(!(Boolean) field(f.plugin, "builtOver"), "active screensaver moves bar below KS");

        f = new Fixture(0, false);
        setField(f.plugin, "viewsLayer", false);
        f.host.reply("getCameraViewState", true, camera(true, "existing"), null);
        f.host.reply("isScreensaverActive", true, true, null);
        f.clock.flush();
        check(!(Boolean) field(f.plugin, "builtOver"), "startup with an active screensaver never moves above it");
    }

    private static void viewsLayer() throws Exception {
        Fixture f = new Fixture(0, false);
        f.plugin.onEvent("ks.screensaver.state", map("active", false));
        f.clock.flush();
        int shows = f.host.barShows;
        f.plugin.onEvent("ks.camera.view", camera(true, "new"));
        f.plugin.onEvent("ks.screensaver.state", map("active", true));
        f.plugin.onEvent("ks.screensaver.state", map("active", false));
        f.plugin.onEvent("ks.camera.view", camera(false, null));
        f.clock.flush();
        check(f.host.barShows == shows, "in the views layer the bar is not rebuilt for cameras or the screensaver");
        check((Boolean) field(f.plugin, "builtOver"), "in the views layer the bar always carries its camera Close button");
    }

    private static void hideOnScreens() {
        Fixture f = new Fixture(0);
        Map<String, Object> s = settings(0);
        s.put("hideMusicLibrary", true);
        f.plugin.configure(s);
        f.clock.flush();
        check(!f.host.barHidden, "the bar shows until a chosen screen opens");
        f.plugin.onEvent("ks.navigation.view", map("view", "calendar"));
        f.clock.flush();
        check(!f.host.barHidden, "a screen that is not chosen leaves the bar");
        f.plugin.onEvent("ks.navigation.view", map("view", "music_library"));
        f.clock.flush();
        check(f.host.barHidden, "a chosen screen hides the bar");
        f.plugin.onEvent("ks.navigation.view", map("view", "dashboard"));
        f.clock.flush();
        check(!f.host.barHidden, "the bar returns with the dashboard");
        check(!f.host.barHidden, "the bar is back before the next check");

        Fixture g = new Fixture(0);
        s = settings(0);
        s.put("hideMusicLibrary", true);
        g.plugin.configure(s);
        g.host.reply("getNavigationView", true, map("view", "music_library"), null);
        g.clock.flush();
        check(g.host.barHidden, "the screen on top at startup counts");
    }

    private static void hideOverPopups() {
        Fixture f = new Fixture(0);
        Map<String, Object> dialog = map("view", "dashboard");
        dialog.put("dialog", "popup");
        f.plugin.onEvent("ks.navigation.view", dialog);
        f.clock.flush();
        check(f.host.barHidden, "a popup hides the bar");
        f.plugin.onEvent("ks.navigation.view", map("view", "dashboard"));
        f.clock.flush();
        check(!f.host.barHidden, "the bar returns when the popup closes");
        Map<String, Object> s = settings(0);
        s.put("hideDialogs", false);
        Fixture g = new Fixture(0);
        g.plugin.configure(s);
        g.plugin.onEvent("ks.navigation.view", dialog);
        g.clock.flush();
        check(!g.host.barHidden, "the switch can keep the bar over popups");
    }

    /** Issue 12: a page item tapped over the timers, the alarm list or another kiosk screen closes it first. */
    private static void leaveScreens() {
        Fixture f = new Fixture(0);
        NavTarget page = NavTarget.page("lovelace/lights");
        // On the dashboard a tap only navigates.
        f.plugin.onEvent("ks.navigation.view", map("view", "dashboard"));
        f.clock.flush();
        f.plugin.taps.onTarget(page);
        check(sent(f, "haNavigate") == 1 && sent(f, "hideCalendar") + sent(f, "hideTimers") == 0, "on the dashboard nothing is closed");
        f.host.reply("haNavigate", true, true, null);
        f.clock.flush();

        // Over the alarm list the tap closes it and navigates.
        f.plugin.onEvent("ks.navigation.view", map("view", "alarms"));
        f.clock.flush();
        f.plugin.taps.onTarget(page);
        check(sent(f, "hideAlarms") == 1 && sent(f, "haNavigate") == 1, "a page tap closes the screen on top and navigates");
        f.host.reply("hideAlarms", true, null, null);
        f.host.reply("haNavigate", true, true, null);
        // The calendar was under the alarm list: it is closed as it comes to the top.
        f.plugin.onEvent("ks.navigation.view", map("view", "calendar"));
        f.clock.flush();
        check(sent(f, "hideCalendar") == 1, "a screen that was underneath is closed too");
        f.host.reply("hideCalendar", true, null, null);
        // Once the dashboard is back the tap is done, and a screen opened afterwards stays.
        f.plugin.onEvent("ks.navigation.view", map("view", "dashboard"));
        f.plugin.onEvent("ks.navigation.view", map("view", "calendar"));
        f.clock.flush();
        check(sent(f, "hideCalendar") == 0, "a screen opened after the tap arrived stays");
        check(f.host.status.isEmpty(), "closing screens leaves no error");

        // A refusal, as from Kiosk Satellite 2026.12.16 for the timers, is shown and the tap still navigates.
        f.plugin.onEvent("ks.navigation.view", map("view", "timers"));
        f.clock.flush();
        f.plugin.taps.onTarget(page);
        check(sent(f, "hideTimers") == 1 && sent(f, "haNavigate") == 1, "timers are asked to close");
        f.host.reply("hideTimers", false, null, "Command is not available through this plugin session");
        f.host.reply("haNavigate", true, true, null);
        f.clock.flush();
        check(f.host.status.contains("timers") && f.host.error, "a refused close is explained");

        // The window ends: a later screen is left alone.
        f.clock.advance(2_000);
        f.plugin.onEvent("ks.navigation.view", map("view", "alarms"));
        f.clock.flush();
        check(sent(f, "hideAlarms") == 0, "screens are closed only right after a tap");

        // A tap that opens the screen on top leaves it, and one that opens another closes it.
        NavTarget alarms = NavTarget.link("ks://alarms");
        f.plugin.taps.onTarget(alarms);
        check(sent(f, "hideAlarms") == 0 && sent(f, "openKioskLink") == 1, "the screen the tap opens stays");
        f.host.reply("openKioskLink", true, null, null);
        f.plugin.taps.onTarget(NavTarget.link("ks://timers"));
        check(sent(f, "hideAlarms") == 1 && sent(f, "openKioskLink") == 1, "another screen's link closes the one on top");
        f.host.reply("hideAlarms", true, null, null);
        f.host.reply("openKioskLink", true, null, null);
        f.plugin.onEvent("ks.navigation.view", map("view", "timers"));
        f.clock.flush();
        check(sent(f, "hideTimers") == 0, "the screen the tap opened is not closed");
        check(f.host.status.isEmpty(), "a close that works clears the earlier refusal");

        // The screensaver, an app or the user's own action leave the screens alone.
        f.plugin.taps.onTarget(NavTarget.action("Screensaver"));
        f.plugin.taps.onTarget(NavTarget.app("com.spotify.music"));
        check(sent(f, "hideTimers") == 0, "targets that open no screen close none");
        f.host.reply("startScreensaver", true, null, null);
        f.host.reply("launchApp", true, null, null);

        // A stopped session drops the pending tap.
        f.plugin.onEvent("ks.navigation.view", map("view", "calendar"));
        f.clock.flush();
        f.plugin.taps.onTarget(page);
        f.host.reply("hideCalendar", true, null, null);
        f.host.reply("haNavigate", true, true, null);
        f.plugin.stop();
        f.clock.flush();
        check(f.clock.tasks.isEmpty(), "stop leaves no close window behind");
    }

    private static int sent(Fixture f, String command) {
        List<PluginHost.CommandCallback> waiting = f.host.replies.get(command);
        return waiting == null ? 0 : waiting.size();
    }

    /** Fold over kiosk screens: the bar folds into its tab over a kiosk screen and opens again once it closes. */
    private static void foldOverScreens() throws Exception {
        Fixture f = new Fixture(0);
        Map<String, Object> s = settings(0);
        s.put("collapseOnScreens", true);
        f.plugin.configure(s);
        f.clock.flush();
        check(!collapsed(f.plugin), "the bar starts open");
        f.plugin.onEvent("ks.navigation.view", map("view", "timers"));
        f.clock.flush();
        check(collapsed(f.plugin), "a kiosk screen folds the bar");
        f.plugin.onEvent("ks.navigation.view", map("view", "calendar"));
        f.clock.flush();
        check(collapsed(f.plugin), "from one screen to the next it stays folded");
        f.plugin.onEvent("ks.navigation.view", map("view", "dashboard"));
        f.clock.flush();
        check(!collapsed(f.plugin), "back on the dashboard it opens again");

        // Folded by hand on the dashboard: a screen that opens and closes leaves it folded.
        f.plugin.taps.onCollapse();
        f.clock.flush();
        f.plugin.onEvent("ks.navigation.view", map("view", "intercom"));
        f.plugin.onEvent("ks.navigation.view", map("view", "dashboard"));
        f.clock.flush();
        check(collapsed(f.plugin), "a bar folded by hand stays folded");

        // Opened by hand over a screen: it stays open there and afterwards.
        f.plugin.taps.onExpand();
        f.plugin.onEvent("ks.navigation.view", map("view", "alarms"));
        f.clock.flush();
        check(collapsed(f.plugin), "the next screen folds it again");
        f.plugin.taps.onExpand();
        f.clock.flush();
        check(!collapsed(f.plugin), "the user can open it over the screen");
        f.plugin.onEvent("ks.navigation.view", map("view", "dashboard"));
        f.clock.flush();
        check(!collapsed(f.plugin), "and it stays open afterwards");

        // The dashboard's own popups, the kiosk menu and camera views are not kiosk screens.
        Map<String, Object> popup = map("view", "dashboard");
        popup.put("dialog", "popup");
        f.plugin.onEvent("ks.navigation.view", popup);
        f.plugin.onEvent("ks.navigation.view", map("view", "menu"));
        f.plugin.onEvent("ks.navigation.view", map("view", "camera"));
        f.clock.flush();
        check(!collapsed(f.plugin), "popups, the menu and camera views do not fold the bar");

        // Off by default, and never with Swipe to hide off.
        Fixture g = new Fixture(0);
        g.plugin.onEvent("ks.navigation.view", map("view", "timers"));
        g.clock.flush();
        check(!collapsed(g.plugin), "without the setting nothing folds");
        s = settings(0);
        s.put("collapseOnScreens", true);
        s.put("collapse", "Off");
        Fixture h = new Fixture(0);
        h.plugin.configure(s);
        h.plugin.onEvent("ks.navigation.view", map("view", "timers"));
        h.clock.flush();
        check(!collapsed(h.plugin), "with Swipe to hide off the bar never folds");
    }

    private static void statusRecovery() {
        Fixture f = new Fixture(0);
        NavTarget target = NavTarget.page("lovelace/lights");
        f.plugin.taps.onTarget(target);
        f.host.reply("haNavigate", false, null, "offline");
        f.clock.flush();
        check(f.host.status.contains("offline") && f.host.error, "command failure is visible");
        f.plugin.taps.onTarget(target);
        f.host.reply("haNavigate", true, true, null);
        f.clock.flush();
        check(f.host.status.isEmpty() && !f.host.error, "successful retry clears cached error");

        f.plugin.taps.onTarget(target);
        f.plugin.taps.onTarget(target);
        f.host.reply("haNavigate", false, null, "stale");
        f.host.reply("haNavigate", true, true, null);
        f.clock.flush();
        check(f.host.status.isEmpty(), "stale navigation error is ignored");

        f.plugin.onEvent("ks.browser.state", Collections.emptyMap());
        f.host.reply("getDashboardState", false, null, "read failed");
        f.clock.flush();
        check(f.host.status.contains("read failed"), "read error is visible");
        f.plugin.taps.onTarget(target);
        f.host.reply("haNavigate", true, true, null);
        f.clock.flush();
        check(f.host.status.contains("read failed"), "navigation success must not clear an unrelated error");
        f.plugin.onEvent("ks.browser.state", Collections.emptyMap());
        f.host.reply("getDashboardState", true, map("currentPath", "/lovelace/0"), null);
        f.clock.flush();
        check(f.host.status.isEmpty(), "same-page healthy read clears read error");
    }

    private static void stoppedSession() throws Exception {
        Fixture f = new Fixture(1, false);
        f.plugin.taps.onMenu(0, 0, 80);
        f.plugin.stop();
        f.clock.flush();
        f.host.reply("getCameraViewState", true, camera(true, "old"), null);
        f.host.reply("isScreensaverActive", true, false, null);
        f.clock.advance(60_000);
        check(!collapsed(f.plugin), "stop cancels pending timers");
        check(field(f.plugin, "camera") == null, "stopped session ignores reads");
        check(f.clock.tasks.isEmpty(), "stop leaves no scheduled work");
        Host replacement = new Host();
        f.plugin.start(replacement, settings(0));
        replacement.reply("getDashboardState", true, map("currentPath", "/demo/new"), null);
        replacement.reply("getCameraViewState", true, camera(false, null), null);
        replacement.reply("isScreensaverActive", true, false, null);
        f.clock.flush();
        check(replacement.barShows == 1, "reused plugin starts one new bar");
        check(replacement.status.isEmpty(), "new session starts clean");
    }

    private static void appChoices() {
        Fixture f = new Fixture(0);
        List<Object> apps = new ArrayList<>();
        Map<String, Object> app = new HashMap<>();
        app.put("package", "com.spotify.music");
        app.put("label", "Spotify");
        apps.add(app);
        // The list is made at start, with no run to report to.
        f.host.reply("getLauncherApps", true, apps, null);
        check(f.host.listed.get("items.app") == 1 && f.host.listed.get("items.entries.app") == 1, "apps listed for both pickers at start");
        check(f.host.results.isEmpty(), "a start listing has no run to end");
        // A Refresh press names its run and gets the outcome.
        f.plugin.onEvent("settings.choices", refresh("items.app", "r1"));
        f.host.reply("getLauncherApps", true, apps, null);
        check("r1:success:Found 1 app.".equals(f.host.results.get(0)), "refresh reports what it found");
        f.plugin.onEvent("settings.choices", refresh("items.entries.app", "r2"));
        f.host.reply("getLauncherApps", true, new ArrayList<Object>(), null);
        check(f.host.results.get(1).startsWith("r2:success:No apps are listed"), "an empty launcher says where to add apps");
        f.plugin.onEvent("settings.choices", refresh("items.app", "r3"));
        f.host.reply("getLauncherApps", false, null, "launcher off");
        check("r3:error:Could not list apps: launcher off".equals(f.host.results.get(2)), "a failed listing ends the run with the reason");
        // Another setting's refresh is not ours.
        f.plugin.onEvent("settings.choices", refresh("other", "r4"));
        check(f.host.replies.get("getLauncherApps").isEmpty(), "other settings are left alone");
        // A tap launches the app, and a refusal is shown.
        f.plugin.taps.onTarget(NavTarget.app("com.spotify.music"));
        f.host.reply("launchApp", true, null, null);
        f.clock.flush();
        check(f.host.status.isEmpty(), "launching an app leaves no error");
        f.plugin.taps.onTarget(NavTarget.app("com.spotify.music"));
        f.host.reply("launchApp", false, null, "not in the launcher");
        f.clock.flush();
        check(f.host.status.contains("not in the launcher") && f.host.error, "a refused launch is shown");
    }

    private static void chosenActions() {
        Fixture f = new Fixture(0);
        // A tap runs the action the user picked, by naming where it sits in the saved settings.
        NavTarget doorbell = NavTarget.any("items.2.anyAction", map("type", "plugin_action"));
        f.plugin.taps.onTarget(doorbell);
        check(f.host.ran.equals(Collections.singletonList("items.2.anyAction")), "the row's action field is named");
        check(f.host.replies.get("haNavigate") == null && f.host.replies.get("launchApp") == null, "no command of the plugin's own runs");
        f.host.finishAction(true, null);
        f.clock.flush();
        check(f.host.status.isEmpty(), "a finished action leaves no error");
        // A failure says why, and a later success clears it.
        f.plugin.taps.onTarget(doorbell);
        f.host.finishAction(false, "Lockdown Mode is on");
        f.clock.flush();
        check(f.host.status.contains("Could not run the action") && f.host.status.contains("Lockdown Mode is on") && f.host.error, "a refused action is shown");
        f.plugin.taps.onTarget(doorbell);
        f.host.finishAction(true, null);
        f.clock.flush();
        check(f.host.status.isEmpty() && !f.host.error, "a retry that works clears the error");
        // A tap that has been replaced by a newer one does not report.
        f.plugin.taps.onTarget(doorbell);
        f.plugin.taps.onTarget(doorbell);
        f.host.finishAction(false, "stale");
        f.host.finishAction(true, null);
        f.clock.flush();
        check(f.host.status.isEmpty(), "a stale action result is ignored");
        // A Kiosk Satellite without action settings says so, and the bar goes on working.
        f.host.actionsUnavailable = true;
        f.plugin.taps.onTarget(doorbell);
        f.clock.flush();
        check(f.host.status.contains("Action settings are unavailable") && f.host.error, "an old host is explained");
    }

    private static Map<String, Object> refresh(String key, String run) {
        Map<String, Object> payload = map("key", key);
        payload.put("run", run);
        return payload;
    }

    private static void layoutBounds() {
        for (int available : new int[] {240, 320, 480, 800}) {
            for (float scale : new float[] {.8f, 1f, 1.4f}) {
                int margin = Math.round(4 * scale);
                int columns = NavLayout.columns(16, available, Math.round(108 * scale));
                int width = NavLayout.tileWidth(available, columns, Math.round(104 * scale), margin);
                check(columns >= 1 && columns <= 4, "bounded grid columns");
                check(columns * (width + margin) <= available, "grid fits the available width");
                check(width >= NavLayout.MIN_TOUCH_DP, "grid tiles retain usable width");
            }
        }
    }

    private static boolean collapsed(NavbarPlugin plugin) throws Exception { return (Boolean) field(plugin, "collapsed"); }

    private static void setField(NavbarPlugin plugin, String name, Object value) throws Exception {
        java.lang.reflect.Field f = NavbarPlugin.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(plugin, value);
    }

    private static Object field(NavbarPlugin plugin, String name) throws Exception {
        Field field = NavbarPlugin.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(plugin);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        checks++;
    }

    private static Map<String, Object> map(String key, Object value) {
        Map<String, Object> map = new HashMap<>();
        map.put(key, value);
        return map;
    }

    private static Map<String, Object> camera(boolean active, String id) {
        Map<String, Object> map = map("active", active);
        map.put("viewId", id);
        return map;
    }

    private static Map<String, Object> settings(int delay) {
        Map<String, Object> page = map("label", "Home");
        page.put("opens", "Page");
        page.put("page", "lovelace/0");
        page.put("icon", "mdi:home");
        Map<String, Object> menu = map("label", "Menu");
        menu.put("opens", "Menu");
        menu.put("entries", Collections.singletonList(page));
        menu.put("icon", "mdi:menu");
        Map<String, Object> settings = map("items", Collections.singletonList(menu));
        settings.put("autoCollapse", delay);
        return settings;
    }

    private static final class Fixture {
        final Clock clock = new Clock();
        final Host host = new Host();
        final NavbarPlugin plugin = new NavbarPlugin(clock);
        Fixture(int delay) { this(delay, true); }
        Fixture(int delay, boolean ready) {
            plugin.start(host, settings(delay));
            host.reply("getDashboardState", true, map("currentPath", "/lovelace/0"), null);
            if (ready) {
                host.reply("getCameraViewState", true, camera(false, null), null);
                host.reply("isScreensaverActive", true, false, null);
            }
            clock.flush();
        }
    }

    private static final class Clock implements NavbarPlugin.Scheduler {
        private static final class Task {
            final Runnable run;
            final long time;
            Task(Runnable run, long time) { this.run = run; this.time = time; }
        }
        final List<Task> tasks = new ArrayList<>();
        long now;
        public void post(Runnable run) { postDelayed(run, 0); }
        public void postDelayed(Runnable run, long delay) { tasks.add(new Task(run, now + delay)); }
        public void removeCallbacks(Runnable run) { tasks.removeIf(task -> task.run == run); }
        void flush() { advance(0); }
        void advance(long duration) {
            long end = now + duration;
            int count = 0;
            while (!tasks.isEmpty()) {
                tasks.sort(Comparator.comparingLong(task -> task.time));
                Task next = tasks.get(0);
                if (next.time > end) break;
                tasks.remove(0);
                now = next.time;
                next.run.run();
                if (++count > 1_000) throw new AssertionError("runaway scheduler");
            }
            now = end;
        }
    }

    private static final class Host implements PluginHost {
        final Map<String, List<CommandCallback>> replies = new HashMap<>();
        int barShows;
        boolean barHidden;
        boolean menu;
        String status = "";
        boolean error;
        final List<OverlayFactory> menus = new ArrayList<>();
        public void subscribe(String event) {}
        public void executeCommand(String name, Map<String, Object> args, CommandCallback callback) {
            replies.computeIfAbsent(name, key -> new ArrayList<>()).add(callback);
        }
        void reply(String name, boolean ok, Object value, String error) {
            replies.get(name).remove(0).onResult(ok, value, error);
        }
        public void showOverlay(String key, OverlaySpec spec, OverlayFactory factory) {
            if ("bar".equals(key)) { barShows++; barHidden = false; }
            else {
                menu = true;
                menus.add(factory);
            }
        }
        public void hideOverlay(String key) {
            if ("menu".equals(key)) menu = false;
            if ("bar".equals(key)) barHidden = true;
        }
        public void setContentInsets(int l, int t, int r, int b) {}
        final List<String> ran = new ArrayList<>();
        private final List<CommandCallback> actionCallbacks = new ArrayList<>();
        boolean actionsUnavailable;
        public void runAction(String setting, CommandCallback callback) {
            if (actionsUnavailable) throw new UnsupportedOperationException("Action settings are unavailable");
            ran.add(setting);
            actionCallbacks.add(callback);
        }
        void finishAction(boolean ok, String error) { actionCallbacks.remove(0).onResult(ok, null, error); }
        final Map<String, Integer> listed = new HashMap<>();
        final List<String> results = new ArrayList<>();
        public void setSettingChoices(String key, List<Map<String, Object>> choices) { listed.put(key, choices.size()); }
        public boolean setupResult(String run, String state, String message) { results.add(run + ":" + state + ":" + message); return true; }
        public void status(String message, boolean error) { this.status = message; this.error = error; }
        public void showWindow(String title, String message, String button) {}
        public void hideWindow() {}
        public void log(String message) { throw new AssertionError(message); }
    }
}
