// SPDX-License-Identifier: Apache-2.0
package com.shymoose.ksnavbar;

import java.util.Map;

/**
 * How Now Playing is drawn, from {@code navigation.view} (Kiosk Satellite releases after
 * 2026.12.15), and whether a bar on a given edge would cover part of it. Overlays cannot make Now
 * Playing smaller, so a bar steps aside while it would cover something and stays the rest of the time.
 */
final class NowPlaying {
    final String layout;
    final String panel;
    final String side;
    final boolean controls;

    private NowPlaying(String layout, String panel, String side, boolean controls) {
        this.layout = layout;
        this.panel = panel;
        this.side = side;
        this.controls = controls;
    }

    /** The Now Playing fields of a navigation view, or null while the view is not Now Playing or they are unknown. */
    static NowPlaying from(Map<?, ?> state) {
        if (state == null || !"now_playing".equals(state.get("view"))) return null;
        Object layout = state.get("nowPlayingLayout");
        if (!(layout instanceof String)) return null;
        Object panel = state.get("nowPlayingPanel");
        Object side = state.get("nowPlayingSide");
        return new NowPlaying((String) layout, panel instanceof String ? (String) panel : null,
            side instanceof String ? (String) side : null, Boolean.TRUE.equals(state.get("nowPlayingControls")));
    }

    /**
     * Whether a bar on {@code edge} (BOTTOM, TOP, LEFT or RIGHT) would cover Now Playing's transport,
     * its lyrics or queue, or the player beside the screensaver.
     */
    boolean covers(String edge) {
        if ("BOTTOM".equals(edge)) {
            return controls || "bottom".equals(side) || (panel != null && !"horizontal".equals(layout));
        }
        if ("RIGHT".equals(edge)) {
            return "right".equals(side) || (panel != null && "horizontal".equals(layout));
        }
        return false;
    }

    @Override public boolean equals(Object other) {
        if (!(other instanceof NowPlaying)) return false;
        NowPlaying that = (NowPlaying) other;
        return controls == that.controls && java.util.Objects.equals(layout, that.layout)
            && java.util.Objects.equals(panel, that.panel) && java.util.Objects.equals(side, that.side);
    }

    @Override public int hashCode() {
        return java.util.Objects.hash(layout, panel, side, controls);
    }
}
