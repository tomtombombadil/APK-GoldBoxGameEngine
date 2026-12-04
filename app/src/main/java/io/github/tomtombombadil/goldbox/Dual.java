package io.github.tomtombombadil.goldbox;

import android.app.ActivityOptions;
import android.content.Context;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Display;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Devices with two screens (Tom, 2026-12-04 - his AYN Thor, Anbernic RG DS, Retroid Pocket 5 with its Dual Screen
 * Add-On): Android shows the second screen as a second Display. The game goes on the one Display › Game Screen names
 * (Primary - the one Android starts apps on - or Secondary); the Map / Party, the menu and the journal on the other.
 * Android knows primary and secondary, never top and bottom: the Thor's primary is its upper screen, the Retroid's
 * its lower one.
 */
final class Dual {
    private Dual() {}

    /** A screen other than `besides` the app can show things on (null: none) - never a private one (a cast's). */
    static Display other(Context c, int besides) {
        final DisplayManager dm = (DisplayManager) c.getSystemService(Context.DISPLAY_SERVICE);
        if (dm == null) return null;
        for (Display d : dm.getDisplays()) {
            if (d.getDisplayId() == besides || !d.isValid()) continue;
            if ((d.getFlags() & Display.FLAG_PRIVATE) != 0) continue;
            if (d.getState() == Display.STATE_OFF) continue;
            return d;
        }
        return null;
    }

    /** The second screen's Display, for the game on display `game` (null: one screen). */
    static Display second(Context c, int game) { return other(c, game); }

    /** The Display an activity is on. */
    static int displayOf(android.app.Activity a) {
        // (its window's own display first - moved to another screen, the window knows before the activity does)
        final android.view.View v = a.getWindow() != null ? a.getWindow().getDecorView() : null;
        Display d = v != null && Build.VERSION.SDK_INT >= 17 ? v.getDisplay() : null;
        if (d == null) d = Build.VERSION.SDK_INT >= 30 ? a.getDisplay() : a.getWindowManager().getDefaultDisplay();
        return d == null ? Display.DEFAULT_DISPLAY : d.getDisplayId();
    }

    /**
     * Display › Game Screen: 0 Primary, 1 Secondary. Kept in a file of its own, not the preferences: the folder screen
     * (its own process) reads it when it starts the game, and preferences aren't shared between processes.
     */
    static int gameScreen(Context c) {
        try {
            final File f = new File(c.getFilesDir(), "game_screen");
            if (!f.exists()) return 0;
            try (java.io.FileInputStream in = new java.io.FileInputStream(f)) {
                return in.read() == '1' ? 1 : 0;
            }
        } catch (Exception | Error e) {
            return 0;
        }
    }

    static void setGameScreen(Context c, int v) {
        try (FileOutputStream o = new FileOutputStream(new File(c.getFilesDir(), "game_screen"))) {
            o.write((v == 1 ? "1" : "0").getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            android.util.Log.w("GoldBox", "game screen not kept: " + e);
        }
    }

    /** The screen the game should be on now (Display › Game Screen; Secondary without a second screen: the primary). */
    static int gameDisplay(Context c) {
        if (gameScreen(c) != 1) return Display.DEFAULT_DISPLAY;
        final Display d = other(c, Display.DEFAULT_DISPLAY);
        return d == null ? Display.DEFAULT_DISPLAY : d.getDisplayId();
    }

    /** Options that start an activity on display `id`, the primary too (null: before Android 8). */
    static Bundle exactly(int id) {
        if (Build.VERSION.SDK_INT < 26) return null;
        return ActivityOptions.makeBasic().setLaunchDisplayId(id).toBundle();
    }

    /** A presentation window can go on this screen (Android's rule: a public presentation display). */
    static boolean presentable(Display d) {
        return d != null && d.getDisplayId() != Display.DEFAULT_DISPLAY && (d.getFlags() & Display.FLAG_PRESENTATION) != 0;
    }
}
