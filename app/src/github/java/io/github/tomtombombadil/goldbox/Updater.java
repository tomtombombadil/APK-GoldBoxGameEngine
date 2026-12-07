package io.github.tomtombombadil.goldbox;

import android.app.Activity;
import android.app.Dialog;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;


import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

/**
 * The GitHub build's updater (Tom, 2026-11-29): a quiet check when the app opens and System › Check for Updates.
 * GitHub's latest release against this version; found: "There's an update to Gold Box Game Engine. Would you like
 * to download and install it?" - What's New (the release notes since this version, from the release's own copy),
 * Update / Cancel. Update downloads the release's APK and hands it to Android's installer (the player confirms;
 * Android asks once to allow installs from this app). Only in an APK signed with our key (KEY): any other build of
 * this flavour (a debug build, someone's fork) never offers what it couldn't install. The F-Droid build has none of
 * this (app/src/fdroid).
 */
final class Updater {
    private Updater() {}

    /** The release key's certificate, SHA-256 (CN=tomtombombadil, O=Gold Box Game Engine - the GitHub releases'). */
    private static final String KEY = "4db3ee83b23ef5a3a980cb3052491f972d4821eb7e003989942eb32ad04100b6";
    private static final String REPO = "tomtombombadil/APK-GoldBoxGameEngine";
    private static final String NOTES = "fastlane/metadata/android/en-US/changelogs";

    // (shared by the UI thread and the check's / download's threads: volatile - the code review's m3)
    private static volatile Boolean ours;
    private static volatile boolean busy, allowPending;
    private static volatile Found pending;

    /** A newer release: its name, its APK, the notes since this version (null: none to be had). */
    private static final class Found {
        int code;
        String tag, apk;
        long size;
        List<Notes.Note> notes;
        boolean playing;
    }

    /** Our key's APK (or a debug build told to pretend, for testing: Android/data/<app>/files/update-test). */
    static boolean available(Activity a) {
        if (ours == null) ours = signedByUs(a) || testCode(a) > 0;
        return ours;
    }

    /** The check: quiet (the app opening) says nothing unless there is an update. */
    static void check(Activity a, boolean quiet, boolean playing) {
        if (!available(a) || busy) return;
        busy = true;
        new Thread(() -> {
            Found f = null;
            String error = null;
            try {
                f = latest(installed(a));
            } catch (Throwable e) {
                android.util.Log.w("GoldBox", "update check: " + e);
                error = (e instanceof java.net.UnknownHostException || e instanceof java.net.ConnectException
                        || e instanceof java.net.SocketTimeoutException
                        ? "Gold Box Game Engine couldn't reach GitHub to check for updates. Check your internet "
                          + "connection. If it's working, Android may not be letting the app use it: in Android's "
                          + "Settings › Apps › Gold Box Game Engine, allow network access, then try again."
                        : e instanceof SecurityException
                        ? "Android isn't letting Gold Box Game Engine use the internet. In Android's Settings › Apps "
                          + "› Gold Box Game Engine, allow it network access, then try again."
                        : "Gold Box Game Engine couldn't check GitHub for updates. Try again later.")
                        + "\n\nDetails: " + e;
            }
            busy = false;
            final Found found = f;
            final String err = error;
            a.runOnUiThread(() -> {
                if (a.isFinishing()) return;
                try {
                    if (found != null) {
                        found.playing = playing;
                        offerWhenSettled(a, found, quiet);
                    } else if (!quiet)
                        message(a, "Check for Updates", err != null ? err
                                : "Gold Box Game Engine is up to date (" + Notes.name(installed(a)) + ").");
                } catch (Throwable t) {
                    android.util.Log.w("GoldBox", "updater: " + t);
                }
            });
        }, "update-check").start();
    }

    /**
     * The start's own offer never comes up over a scan (one begun while the check was out on the network): it waits
     * until the scan's page is gone - Tom, 2026-12-07.
     */
    private static void offerWhenSettled(Activity a, Found found, boolean quiet) {
        if (a.isFinishing()) return;
        if (quiet && !GoldBoxActivity.startSettled()) {
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                try {
                    offerWhenSettled(a, found, true);
                } catch (Throwable t) {
                    android.util.Log.w("GoldBox", "updater: " + t);
                }
            }, 2000);
            return;
        }
        offer(a, found);
    }

    /** Back from Android's settings: installs allowed now - the download goes on. */
    static void resume(Activity a) {
        if (!allowPending) return;
        allowPending = false;
        if (pending != null && canInstall(a)) download(a, pending);
    }

    // ---- what GitHub has

    /**
     * GitHub's web pages, never its API (0.20.1: the API allows 60 asks an hour per internet address, and a phone's
     * carrier shares one address among many phones - 0.20.0 said "couldn't reach GitHub" on Tom's Pixel). A debug
     * build's test may point both at a server of its own: update-test's second word.
     */
    private static String web = "https://github.com", raw = "https://raw.githubusercontent.com";

    private static Found latest(int mine) throws Exception {
        // the latest release: github.com/<repo>/releases/latest answers with a redirect to its tag's page
        final HttpURLConnection c = open(web + "/" + REPO + "/releases/latest");
        c.setInstanceFollowRedirects(false);
        final String to;
        try {
            final int rc = c.getResponseCode();
            to = c.getHeaderField("Location");
            if (rc / 100 != 3 || to == null) throw new java.io.IOException("GitHub answered " + rc);
        } finally {
            c.disconnect();
        }
        final String tag = to.substring(to.lastIndexOf('/') + 1);
        final int code = Notes.code(tag);
        if (code < 0) throw new java.io.IOException("no release found (" + tag + ")");
        if (code <= mine) return null;
        final Found f = new Found();
        f.code = code;
        f.tag = tag;
        // its APK: the name app/build.gradle gives it
        f.apk = web + "/" + REPO + "/releases/download/" + tag + "/GoldBoxGameEngine-" + tag.substring(1) + ".apk";
        // What's New: the releases since this version (the releases' feed lists the latest ten), each one's note
        // from the release's own copy; the feed missing, the new version's note alone
        final List<Integer> codes = new ArrayList<>();
        try {
            final java.util.regex.Matcher m = java.util.regex.Pattern.compile("/releases/tag/(v\\d+\\.\\d+\\.\\d+)")
                    .matcher(get(web + "/" + REPO + "/releases.atom"));
            while (m.find()) {
                final int k = Notes.code(m.group(1));
                if (k > mine && k <= code && !codes.contains(k)) codes.add(k);
            }
        } catch (Exception ignored) {
        }
        if (!codes.contains(code)) codes.add(code);
        final List<Notes.Note> l = new ArrayList<>();
        // (each note as main has it now - a note rewritten after its release, as "Crystal Ball" -> "Map / Party" on
        // 2026-11-30, reads as rewritten; a tag's copy never changes. Not on main: the release's own copy)
        for (int k : codes)
            try {
                l.add(new Notes.Note(k, get(raw + "/" + REPO + "/main/" + NOTES + "/" + k + ".txt")));
            } catch (Exception e) {
                try {
                    l.add(new Notes.Note(k, get(raw + "/" + REPO + "/" + Notes.name(k) + "/" + NOTES + "/" + k + ".txt")));
                } catch (Exception ignored) {
                }
            }
        Notes.sort(l);
        f.notes = l.isEmpty() ? null : l;
        return f;
    }

    private static HttpURLConnection open(String url) throws Exception {
        final HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(20000);
        c.setRequestProperty("User-Agent", "GoldBoxGameEngine-Android");
        return c;
    }

    private static String get(String url) throws Exception {
        final HttpURLConnection c = open(url);
        try {
            if (c.getResponseCode() != 200) throw new java.io.IOException("GitHub answered " + c.getResponseCode());
            try (InputStream in = c.getInputStream()) {
                return Notes.read(in);
            }
        } finally {
            c.disconnect();
        }
    }

    // ---- the player's side

    private static void offer(Activity a, Found f) {
        final Dialog d = new Dialog(a);
        final float dp = Screens.dp(a);
        final LinearLayout body = new LinearLayout(a);
        body.setOrientation(LinearLayout.VERTICAL);
        final TextView t = Screens.text(a, 15, Screens.CREAM, false);
        t.setLineSpacing(0, 1.2f);
        t.setText("There's an update to Gold Box Game Engine. Would you like to download and install it?");
        body.addView(t);
        final TextView v = Screens.text(a, 13, Screens.MUTED, false);
        v.setText(Notes.name(installed(a)) + "  →  " + Notes.name(f.code));
        v.setPadding(0, Math.round(8 * dp), 0, 0);
        body.addView(v);
        if (f.playing) {
            final TextView s = Screens.text(a, 13, Screens.CREAM, false);
            s.setText("Save your game first - the app closes to install the update.");
            s.setPadding(0, Math.round(8 * dp), 0, 0);
            body.addView(s);
        }
        if (f.notes != null) {
            final TextView w = Screens.text(a, 15, Screens.GOLD, true);
            w.setText("What's New");
            w.setPaintFlags(w.getPaintFlags() | android.graphics.Paint.UNDERLINE_TEXT_FLAG);
            w.setPadding(0, Math.round(12 * dp), 0, Math.round(4 * dp));
            w.setFocusable(true);
            w.setClickable(true);
            w.setOnClickListener(x -> {
                d.dismiss();
                whatsNew(a, f);
            });
            body.addView(w);
        }
        card(a, d, "Update Available", body, new View[] {
                Screens.button(a, "Cancel", false, x -> d.dismiss()),
                Screens.button(a, "Update", true, x -> {
                    d.dismiss();
                    start(a, f);
                })});
    }

    private static void whatsNew(Activity a, Found f) {
        final Dialog d = new Dialog(a);
        // (Back - the arrow or Android's - returns to the notice)
        final boolean[] on = {false};
        final Runnable back = () -> {
            on[0] = true;
            d.dismiss();
            offer(a, f);
        };
        d.setOnCancelListener(x -> { if (!on[0]) back.run(); });
        Notes.show(a, d, "What's New", back, f.notes, new View[] {
                Screens.button(a, "Cancel", false, x -> { on[0] = true; d.dismiss(); }),
                Screens.button(a, "Update", true, x -> {
                    on[0] = true;
                    d.dismiss();
                    start(a, f);
                })}, "");
    }

    private static void start(Activity a, Found f) {
        if (canInstall(a)) {
            download(a, f);
            return;
        }
        // (Android 8+: installs from this app allowed once, in Android's settings)
        final Dialog d = new Dialog(a);
        final TextView t = Screens.text(a, 15, Screens.CREAM, false);
        t.setLineSpacing(0, 1.2f);
        t.setText("Android needs your permission for Gold Box Game Engine to install its updates. In the next "
                + "screen, turn on Allow from This Source, then come back - the update carries on. You only need to "
                + "do this once.");
        card(a, d, "Allow Updates", t, new View[] {
                Screens.button(a, "Cancel", false, x -> d.dismiss()),
                Screens.button(a, "Open Settings", true, x -> {
                    d.dismiss();
                    pending = f;
                    allowPending = true;
                    a.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            Uri.parse("package:" + a.getPackageName())));
                })});
    }

    private static boolean canInstall(Activity a) {
        return Build.VERSION.SDK_INT < 26 || a.getPackageManager().canRequestPackageInstalls();
    }

    private static void download(Activity a, Found f) {
        final float dp = Screens.dp(a);
        final Dialog d = new Dialog(a);
        d.setCancelable(false);
        final LinearLayout body = new LinearLayout(a);
        body.setOrientation(LinearLayout.VERTICAL);
        final ProgressBar bar = new ProgressBar(a, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(1000);
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(Screens.GOLD));
        body.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.round(12 * dp)));
        final TextView how = Screens.text(a, 13, Screens.MUTED, false);
        how.setPadding(0, Math.round(8 * dp), 0, 0);
        how.setText("Starting ...");
        body.addView(how);
        final boolean[] stop = {false};
        card(a, d, "Downloading Update", body, new View[] {Screens.button(a, "Cancel", false, x -> {
            stop[0] = true;
            d.dismiss();
        })});
        new Thread(() -> {
            final File dir = new File(a.getCacheDir(), "updates");
            final File apk = new File(dir, "update.apk");
            String fail = null;
            try {
                dir.mkdirs();
                final HttpURLConnection c = open(f.apk);
                if (c.getResponseCode() != 200) throw new java.io.IOException("GitHub answered " + c.getResponseCode());
                final long total = c.getContentLength() > 0 ? c.getContentLength() : f.size;
                long got = 0;
                try (InputStream in = c.getInputStream(); OutputStream out = new FileOutputStream(apk)) {
                    final byte[] buf = new byte[65536];
                    long shown = 0;
                    for (int n; (n = in.read(buf)) > 0; ) {
                        if (stop[0]) break;
                        out.write(buf, 0, n);
                        got += n;
                        if (got - shown > 200000 || got == total) {
                            shown = got;
                            final long g = got;
                            a.runOnUiThread(() -> {
                                if (total > 0) bar.setProgress((int) (g * 1000 / total));
                                how.setText(String.format(java.util.Locale.US, total > 0 ? "%.1f of %.1f MB" : "%.1f MB",
                                        g / 1048576.0, total / 1048576.0));
                            });
                        }
                    }
                } finally {
                    c.disconnect();
                }
                if (stop[0]) {
                    apk.delete();
                    return;
                }
                // (a download cut short: said as such, not as a wrong file - the code review's m2)
                if (total > 0 && got != total)
                    throw new java.io.IOException("the download stopped at " + got + " of " + total + " bytes");
                fail = verify(a, apk, f.code);
                // (Android's installer given the APK here, off the UI thread - tens of MB written and synced: m1)
                if (fail == null) fail = install(a, apk);
            } catch (Exception e) {
                android.util.Log.w("GoldBox", "update download: " + e);
                fail = "The download didn't finish. Check your internet connection and try again.\n\nDetails: " + e;
            }
            apk.delete();                       // (the installer's session has its own copy now, or it failed)
            final String why = fail;
            a.runOnUiThread(() -> {
                if (a.isFinishing() || a.isDestroyed()) return;
                try {
                    d.dismiss();
                    if (why != null) message(a, "Update", why);
                } catch (RuntimeException e) {
                    android.util.Log.w("GoldBox", "updater: " + e);
                }
            });
        }, "update-download").start();
    }

    /** The download is our app, newer, signed with the key this one is (null), else why not. */
    @SuppressWarnings("deprecation")
    private static String verify(Activity a, File apk, int code) {
        final PackageManager pm = a.getPackageManager();
        final PackageInfo p = pm.getPackageArchiveInfo(apk.getPath(),
                Build.VERSION.SDK_INT >= 28 ? PackageManager.GET_SIGNING_CERTIFICATES : PackageManager.GET_SIGNATURES);
        if (p == null || !a.getPackageName().equals(p.packageName) || p.versionCode < code)
            return "The download wasn't the update it should have been. Try again later.";
        final Signature[] s = Build.VERSION.SDK_INT >= 28 && p.signingInfo != null
                ? p.signingInfo.getApkContentsSigners() : p.signatures;
        if (s == null || s.length == 0 || !KEY.equals(sha256(s[0].toByteArray())))
            return "The download isn't signed by Gold Box Game Engine's developer, so it wasn't installed.";
        return null;
    }

    /** Android's installer: a session with the APK; Android asks the player (UpdateReceiver shows its screen). Run on
     *  the download's thread; null - committed, else what to tell the player (a failed session abandoned). */
    private static String install(Activity a, File apk) {
        PackageInstaller pi = null;
        int id = -1;
        try {
            pi = a.getPackageManager().getPackageInstaller();
            final PackageInstaller.SessionParams sp =
                    new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
            sp.setAppPackageName(a.getPackageName());
            sp.setSize(apk.length());
            if (Build.VERSION.SDK_INT >= 31)
                sp.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED);
            id = pi.createSession(sp);
            try (PackageInstaller.Session s = pi.openSession(id)) {
                try (InputStream in = new FileInputStream(apk); OutputStream out = s.openWrite("update.apk", 0, apk.length())) {
                    final byte[] buf = new byte[65536];
                    for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
                    s.fsync(out);
                }
                final Intent i = new Intent(a, UpdateReceiver.class);
                final PendingIntent cb = PendingIntent.getBroadcast(a, id, i,
                        PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0));
                s.commit(cb.getIntentSender());
            }
            return null;
        } catch (Exception e) {
            android.util.Log.w("GoldBox", "update install: " + e);
            if (pi != null && id >= 0)
                try {
                    pi.abandonSession(id);
                } catch (Exception ignored) {
                    // (already gone)
                }
            return "Android couldn't start the update. Try again later.";
        }
    }

    // ---- helpers

    private static int installed(Activity a) {
        final int t = testCode(a);
        if (t > 0) return t;
        try {
            return (int) a.getPackageManager().getPackageInfo(a.getPackageName(), 0).versionCode;
        } catch (Exception e) {
            return Integer.MAX_VALUE;
        }
    }

    /** (testing, a debug build only: a versionCode in Android/data/<app>/files/update-test to pretend to be) */
    private static int testCode(Activity a) {
        if ((a.getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) == 0) return 0;
        final File f = new File(a.getExternalFilesDir(null), "update-test");
        if (!f.isFile()) return 0;
        try (InputStream in = new FileInputStream(f)) {
            final String[] w = Notes.read(in).trim().split("\\s+");
            if (w.length > 1) web = raw = w[1];
            return Integer.parseInt(w[0]);
        } catch (Exception e) {
            return 0;
        }
    }

    @SuppressWarnings("deprecation")
    private static boolean signedByUs(Activity a) {
        try {
            final PackageManager pm = a.getPackageManager();
            final Signature[] s;
            if (Build.VERSION.SDK_INT >= 28) {
                final PackageInfo p = pm.getPackageInfo(a.getPackageName(), PackageManager.GET_SIGNING_CERTIFICATES);
                s = p.signingInfo != null ? p.signingInfo.getApkContentsSigners() : null;
            } else s = pm.getPackageInfo(a.getPackageName(), PackageManager.GET_SIGNATURES).signatures;
            return s != null && s.length > 0 && KEY.equals(sha256(s[0].toByteArray()));
        } catch (Exception e) {
            return false;
        }
    }

    private static String sha256(byte[] b) {
        try {
            final StringBuilder h = new StringBuilder();
            for (byte x : MessageDigest.getInstance("SHA-256").digest(b)) h.append(String.format("%02x", x & 0xff));
            return h.toString();
        } catch (Exception e) {
            return "";
        }
    }

    private static void message(Activity a, String title, String text) {
        final Dialog d = new Dialog(a);
        final TextView t = Screens.text(a, 15, Screens.CREAM, false);
        t.setLineSpacing(0, 1.2f);
        t.setText(text);
        card(a, d, title, t, new View[] {Screens.button(a, "OK", true, x -> d.dismiss())});
    }

    /** A card in the app's look (ReportDialog's): its title, what it says, its buttons at the foot. */
    private static void card(Activity a, Dialog d, String title, View body, View[] buttons) {
        final float dp = Screens.dp(a);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        final LinearLayout card = new LinearLayout(a);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Screens.round(Screens.PANEL, 28 * dp));
        final int p = Math.round(22 * dp);
        card.setPadding(p, p, p, Math.round(14 * dp));
        final TextView t = Screens.text(a, 20, Screens.GOLD, false);
        t.setText(title);
        t.setPadding(0, 0, 0, Math.round(12 * dp));
        card.addView(t);
        card.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        final LinearLayout row = new LinearLayout(a);
        row.setGravity(Gravity.END);
        row.setPadding(0, Math.round(16 * dp), 0, 0);
        for (int i = 0; i < buttons.length; ++i) {
            final LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) lp.leftMargin = Math.round(10 * dp);
            row.addView(buttons[i], lp);
        }
        card.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        d.setContentView(card);
        final Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(0x00000000));
            w.setLayout(Math.min(Math.round(440 * dp), a.getResources().getDisplayMetrics().widthPixels
                    - Math.round(40 * dp)), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        d.show();
        buttons[buttons.length - 1].requestFocus();
    }
}
