package io.github.tomtombombadil.goldbox;

import android.app.Activity;

/**
 * The F-Droid build's updater: none (Tom, 2026-11-29) - F-Droid updates the app itself, and this build has no
 * INTERNET or install permission. The GitHub build's is app/src/github/java/.../Updater.java.
 */
final class Updater {
    private Updater() {}

    static boolean available(Activity a) { return false; }

    static void check(Activity a, boolean quiet, boolean playing) {}

    static void resume(Activity a) {}
}
