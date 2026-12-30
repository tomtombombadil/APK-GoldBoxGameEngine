package io.github.tomtombombadil.goldbox;

import android.app.ActivityManager;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.StatFs;
import android.util.DisplayMetrics;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Report a Problem (Tom, 2026-11-28; the Android app's alone - the handhelds keep Send Logs by the relay): what the
 * front end knows (ReportDialog fills its fields from it), the zip - the log, settings, the engine's notes,
 * DEVICE.TXT (what the relay's email body holds on a handheld), REPORT.TXT (the player's answers), and the save made
 * for the report if ticked - and the email intent: email apps only, none - Android's Share menu, nothing at all - the
 * zip in the GoldBox folder.
 */
final class Report {
    static final String TO = "cyd.classic.games.logs@gmail.com";

    String game = "", area = "", square = "", save = "", front = "?", engine = "?", app = "?";
    String[] games = new String[0];
    String gamesDir, confDir, logFile;

    // the player's answers (ReportDialog)
    String where = "", happened = "", expected = "", other = "";
    boolean withSave;

    // Developer Mode's Export Game State (Tom, 2026-11-30): the game state, Where Am I and a screenshot
    boolean export;
    String devWhere = "", shot = "";

    static Report parse(String info, String games, String conf, String log, String app) {
        final Report r = new Report();
        r.gamesDir = games;
        r.confDir = conf;
        r.logFile = log;
        r.app = app;
        for (String line : (info == null ? "" : info).split("\n")) {
            if (line.equals("export")) r.export = r.withSave = true;
            final int t = line.indexOf('\t');
            if (t < 0) continue;
            final String k = line.substring(0, t), v = line.substring(t + 1);
            switch (k) {
                case "game": r.game = v; break;
                case "games": r.games = v.isEmpty() ? new String[0] : v.split("\u001f"); break;
                case "area": r.area = v; break;
                case "square": r.square = v; break;
                case "save": r.save = v; break;
                case "front": r.front = v; break;
                case "engine": r.engine = v; break;
                case "where": r.devWhere = v; break;
                case "shot": r.shot = v; break;
                default: break;
            }
        }
        return r;
    }

    boolean saveAvailable() { return !save.isEmpty() && new File(save).isDirectory(); }

    /** "Where in the game" as first filled in: the area and the square. */
    String whereGuess() {
        if (square.isEmpty()) return area;
        return area.isEmpty() ? square : area + ", " + square;
    }

    // ---- What goes in the zip

    /** The files the zip takes from the device (shown by See What's Sent too), with the names they go under. */
    List<String[]> files() {
        final List<String[]> out = new ArrayList<>();
        if (logFile != null) {
            final File log = new File(logFile);
            if (log.isFile()) out.add(new String[] {log.getPath(), "log.txt"});
            // (the run before this one's - a crash's last lines: the front end keeps it at each start)
            final String n = log.getName();
            final int dot = n.lastIndexOf('.');
            final File prev = new File(log.getParentFile(), (dot > 0 ? n.substring(0, dot) : n) + "-previous.txt");
            if (prev.isFile()) out.add(new String[] {prev.getPath(), "log-previous.txt"});
        }
        if (confDir != null) {
            final File cfg = new File(confDir, "settings.cfg");
            if (cfg.isFile()) out.add(new String[] {cfg.getPath(), "settings.cfg"});
        }
        if (gamesDir != null) {
            // (the engine's notes: games/_CYD/*.TXT and one folder down - never a journal's BOOK.TXT, the scan's
            // marks or anything of the report's own folder; as sendlogs.sh takes them)
            final File cyd = new File(gamesDir, "_CYD");
            // (the last scan's own log, by name - log.txt is replaced at each start: Tom, 2026-12-05)
            final File scan = new File(cyd, "SCANLOG.TXT");
            if (scan.isFile()) out.add(new String[] {scan.getPath(), "scanlog.txt"});
            final File[] top = cyd.listFiles();
            if (top != null) {
                Arrays.sort(top);
                for (File f : top) if (f.isFile() && note(f)) out.add(new String[] {f.getPath(), "engine/" + f.getName()});
                for (File d : top) {
                    if (!d.isDirectory() || d.getName().startsWith("_")) continue;
                    final File[] in = d.listFiles();
                    if (in == null) continue;
                    Arrays.sort(in);
                    for (File f : in)
                        if (f.isFile() && note(f)) out.add(new String[] {f.getPath(), "engine/" + d.getName() + "/" + f.getName()});
                }
            }
            musicPack(new File(gamesDir), out);
        }
        if (export && !shot.isEmpty() && new File(shot).isFile()) out.add(new String[] {shot, "screenshot.bmp"});
        if (withSave && saveAvailable()) {
            final File[] in = new File(save).listFiles();
            if (in != null) {
                Arrays.sort(in);
                for (File f : in) if (f.isFile()) out.add(new String[] {f.getPath(), "save/" + f.getName()});
            }
        }
        return out;
    }

    private static boolean note(File f) {
        final String n = f.getName().toUpperCase(Locale.ROOT);
        return n.endsWith(".TXT") && !n.equals("BOOK.TXT") && !n.equals("PMSCAN.TXT") && !n.equals("SCANLOG.TXT");
    }

    /** DEVICE.TXT: what a handheld's report email says about the device (the relay's body), and the log's end. */
    String deviceText(Context c) {
        final StringBuilder b = new StringBuilder();
        b.append("Gold Box Game Engine for Android - problem report\n");
        b.append("Made: ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm Z", Locale.US).format(new Date())).append('\n');
        b.append("App: ").append(app).append('\n');
        b.append("Front end (PM-GoldBoxGameEngine): ").append(front).append('\n');
        b.append("Engine (CYD-GoldBoxGameEngine): ").append(engine).append('\n');
        for (String[] f : device(c, gamesDir)) b.append(f[0]).append(": ").append(f[1]).append('\n');
        b.append("Games found: ").append(games.length == 0 ? "none" : android.text.TextUtils.join(", ", games)).append('\n');
        b.append("Game: ").append(game.isEmpty() ? "none" : game).append('\n');
        if (!area.isEmpty() || !square.isEmpty()) b.append("Where (the app's): ").append(whereGuess()).append('\n');
        b.append("Save of the game included: ").append(withSave && saveAvailable() ? "yes (save/, slot A's files)" : "no")
                .append('\n');
        b.append("\nThe log's last 40 lines:\n");
        b.append(lastLines(logFile, 40));
        return b.toString();
    }

    /**
     * What the app can see of the device - DEVICE.TXT's lines and Device Info's (Tom, 2026-11-28: "the same info that
     * would be sent with a Report a Problem send"). No personal information: no accounts, numbers or names.
     */
    static List<String[]> device(Context c, String gamesDir) {
        final List<String[]> o = new ArrayList<>();
        o.add(new String[] {"Device", Build.MANUFACTURER + " " + Build.MODEL + " (" + Build.DEVICE + ")"});
        o.add(new String[] {"Android", Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")"});
        o.add(new String[] {"Processor", Build.SUPPORTED_ABIS.length > 0 ? Build.SUPPORTED_ABIS[0] : "?"});
        final DisplayMetrics m = c.getResources().getDisplayMetrics();
        o.add(new String[] {"Screen", m.widthPixels + " x " + m.heightPixels + " pixels, " + m.densityDpi
                + " dpi, smallest width " + c.getResources().getConfiguration().smallestScreenWidthDp + " dp"});
        if (c instanceof GoldBoxActivity) {
            String lay = "";
            try { lay = ((GoldBoxActivity) c).layoutInfo(); } catch (RuntimeException e) { /* (never stops the report) */ }
            if (!lay.isEmpty()) o.add(new String[] {"Layout", lay});
        }
        final ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
        if (am != null) {
            final ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(mi);
            o.add(new String[] {"Memory", (mi.totalMem >> 20) + " MB, " + (mi.availMem >> 20) + " MB free"
                    + (mi.lowMemory ? " (low)" : "")});
        }
        o.add(new String[] {"App memory limit", (Runtime.getRuntime().maxMemory() >> 20) + " MB"});
        if (gamesDir != null) {
            try {
                o.add(new String[] {"Storage free", (new StatFs(gamesDir).getAvailableBytes() >> 20) + " MB (the games folder's)"});
            } catch (Exception ignored) {
            }
            o.add(new String[] {"Games folder", folderKind(c, gamesDir)});
        }
        return o;
    }

    /** The games folder named as the player sees it - no user names (Android has none in these paths anyway). */
    private static String folderKind(Context c, String gamesDir) {
        final File priv = c.getExternalFilesDir(null);
        if (priv != null && gamesDir.startsWith(priv.getPath())) return "the app's private folder";
        final String root = android.os.Environment.getExternalStorageDirectory().getPath();
        if (gamesDir.startsWith(root)) return "Internal storage" + gamesDir.substring(root.length()).replace("/", " › ");
        return "a folder of the player's (SD card or other)";
    }

    String reportText() {
        final StringBuilder b = new StringBuilder();
        if (export) {
            b.append("Game state export (Developer Mode)\n");
            b.append("Game: ").append(game.isEmpty() ? "(none)" : game).append('\n');
            b.append("Where Am I: ").append(devWhere).append('\n');
            b.append("\nWhat's wrong here?\n").append(happened.isEmpty() ? "(not given)" : happened).append('\n');
            return b.toString();
        }
        b.append("Game: ").append(game.isEmpty() ? "(none chosen)" : game).append('\n');
        b.append("Where in the game: ").append(where.isEmpty() ? "(not given)" : where).append('\n');
        b.append("\nWhat happened?\n").append(happened.isEmpty() ? "(not given)" : happened).append('\n');
        b.append("\nWhat should have happened instead?\n").append(expected.isEmpty() ? "(not given)" : expected).append('\n');
        b.append("\nAnything else?\n").append(other.isEmpty() ? "(not given)" : other).append('\n');
        return b.toString();
    }

    String subject() {
        if (export) return "Gold Box Game Engine game state - " + (game.isEmpty() ? "" : game + ", ") + "app " + app;
        return "Gold Box Game Engine problem report - app " + app + ", " + Build.MANUFACTURER + " " + Build.MODEL
                + ", Android " + Build.VERSION.RELEASE;
    }

    /** The zip, made in the app's cache (ReportProvider serves it); the report's save folder emptied after. */
    File makeZip(Context c) throws Exception {
        final File dir = ReportProvider.folder(c);
        final File[] old = dir.listFiles();
        // (an earlier report's kept a day: an email app may read its attachment only when the mail goes - the code
        // review's m6; to the second, so two reports never share a name)
        final long day = System.currentTimeMillis() - 24L * 3600 * 1000;
        if (old != null) for (File f : old) if (f.lastModified() < day) f.delete();
        final String stamp = new SimpleDateFormat("yyyy-MM-dd-HHmmss", Locale.US).format(new Date());
        final File zip = new File(dir, (export ? "GoldBox-State-" : "GoldBox-Report-") + stamp + ".zip");
        // (the report's save emptied whatever happens - a zip that failed had left it behind: the code review's m5)
        boolean made = false;
        try {
            try (ZipOutputStream z = new ZipOutputStream(new FileOutputStream(zip))) {
                put(z, "REPORT.TXT", reportText().getBytes(StandardCharsets.UTF_8));
                put(z, "DEVICE.TXT", scrub(deviceText(c)).getBytes(StandardCharsets.UTF_8));
                for (String[] f : files()) {
                    final File src = new File(f[0]);
                    z.putNextEntry(new ZipEntry(f[1]));
                    if (text(f[1])) {
                        // (a text file: its paths as the player sees them - no folder names of the player's own in what
                        // is sent, so "no personal information" holds: the code review's m9; a very long log: its
                        // end, as sendlogs.sh)
                        z.write(scrub(new String(tail(src, 2_000_000), StandardCharsets.UTF_8)).getBytes(StandardCharsets.UTF_8));
                    } else {
                        try (InputStream in = new FileInputStream(src)) {
                            final byte[] buf = new byte[16384];
                            for (int n; (n = in.read(buf)) > 0;) z.write(buf, 0, n);
                        }
                    }
                    z.closeEntry();
                }
            }
            made = true;
        } finally {
            clearSave();
            if (!made) zip.delete();
        }
        return zip;
    }

    /** The GBC music pack's game settings ("01. Pool of Radiance.txt" ...): beside the games, else in a game's folder. */
    private static void musicPack(File games, List<String[]> out) {
        File music = new File(games, "GBC/Music");
        if (!music.isDirectory()) {
            music = null;
            final File[] tops = games.listFiles();
            if (tops != null)
                for (File t : tops) {
                    final File m = new File(t, "GBC/Music");
                    if (!t.getName().startsWith("_") && m.isDirectory()) {
                        music = m;
                        break;
                    }
                }
        }
        if (music == null) return;
        final File[] txt = music.listFiles();
        if (txt == null) return;
        for (File f : txt) {
            final String n = f.getName();
            if (f.isFile() && n.toLowerCase(Locale.ROOT).endsWith(".txt") && f.length() < 256 * 1024
                    && !n.isEmpty() && Character.isDigit(n.charAt(0)))
                out.add(new String[] {f.getPath(), "gbcmusic/" + n});
        }
    }

    /** The zip's text files (the log, settings, the engine's notes) - not the save's files or the screenshot. */
    private static boolean text(String name) {
        return !name.startsWith("save/") && (name.equals("log.txt") || name.equals("settings.cfg")
                || name.toUpperCase(Locale.ROOT).endsWith(".TXT"));
    }

    /** The folders' own paths named for what they are: the games folder, the settings' and the log's, the device's
     *  storage - the rest of a path (a game's folder, a file) kept, as it helps. */
    String scrub(String t) {
        final String[][] names = {
                {gamesDir, "[games folder]"},
                {confDir, "[settings folder]"},
                {logFile != null ? new File(logFile).getParent() : null, "[log folder]"},
                {android.os.Environment.getExternalStorageDirectory().getPath(), "[internal storage]"}};
        for (String[] n : names)
            if (n[0] != null && n[0].length() > 1) t = t.replace(n[0], n[1]);
        // (an SD card's own name: /storage/XXXX-XXXX)
        return t.replaceAll("/storage/[0-9A-Fa-f]{4}-[0-9A-Fa-f]{4}", "[SD card]");
    }

    void clearSave() {
        if (save.isEmpty()) return;
        final File[] in = new File(save).listFiles();
        if (in != null) for (File f : in) f.delete();
    }

    private static void put(ZipOutputStream z, String name, byte[] b) throws Exception {
        z.putNextEntry(new ZipEntry(name));
        z.write(b);
        z.closeEntry();
    }

    private static byte[] tail(File f, int max) throws Exception {
        try (RandomAccessFile r = new RandomAccessFile(f, "r")) {
            // (the length read once: the game may be writing the log meanwhile - the code review's m7)
            final long len = r.length(), from = Math.max(0, len - max);
            final byte[] b = new byte[(int) (len - from)];
            r.seek(from);
            int got = 0;
            for (int n; got < b.length && (n = r.read(b, got, b.length - got)) > 0; ) got += n;
            return got == b.length ? b : Arrays.copyOf(b, got);     // (a log cut short meanwhile: what there was)
        }
    }

    private static String lastLines(String path, int n) {
        if (path == null) return "(no log)\n";
        try {
            final String s = new String(tail(new File(path), 64 * 1024), StandardCharsets.UTF_8);
            final String[] l = s.split("\n");
            final StringBuilder b = new StringBuilder();
            for (int i = Math.max(0, l.length - n); i < l.length; ++i) b.append(l[i]).append('\n');
            return b.toString();
        } catch (Exception e) {
            return "(the log couldn't be read)\n";
        }
    }

    // ---- Sending

    /** The email's body: the player's answers (the zip holds them too, and everything else). */
    String body() {
        return reportText() + "\nThe logs and the device's details are in the attached zip.\n";
    }

    /**
     * The player's email app with the report (To, Subject, the answers, the zip); none - Android's Share menu; nothing
     * that takes it - the zip copied into the GoldBox folder. Returns what to tell the player, or null (an app opened).
     */
    String send(Context c, File zip) {
        final Uri u = ReportProvider.uri(c, zip);
        final Intent mail = new Intent(Intent.ACTION_SEND);
        mail.setType("application/zip");
        mail.putExtra(Intent.EXTRA_EMAIL, new String[] {TO});
        mail.putExtra(Intent.EXTRA_SUBJECT, subject());
        mail.putExtra(Intent.EXTRA_TEXT, body());
        mail.putExtra(Intent.EXTRA_STREAM, u);
        mail.setClipData(ClipData.newRawUri(zip.getName(), u));
        mail.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
        // (email apps only: the mailto selector - the apps that send email - with the attachment kept)
        final Intent only = new Intent(mail);
        only.setSelector(new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")));
        try {
            c.startActivity(only);
            return null;
        } catch (ActivityNotFoundException | SecurityException ignored) {
        }
        try {
            final Intent share = Intent.createChooser(mail, "Send the Report With");
            share.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            c.startActivity(share);
            return null;
        } catch (ActivityNotFoundException | SecurityException ignored) {
        }
        // (nothing to send it with: the zip where the player's files are)
        try {
            // (the player's GoldBox folder: the games folder itself - Documents › GoldBox, a picked one - or, where the
            // games are in its "games" folder (the app's own, a folder set up before 0.21), the folder holding that;
            // it had always gone one up, into Documents: the code review's m8)
            File where = gamesDir != null ? new File(gamesDir) : null;
            if (where != null && where.getName().equalsIgnoreCase("games")) where = where.getParentFile();
            if (where == null) throw new Exception();
            final File out = new File(where, zip.getName());
            try (InputStream in = new FileInputStream(zip); FileOutputStream o = new FileOutputStream(out)) {
                final byte[] buf = new byte[16384];
                for (int n; (n = in.read(buf)) > 0;) o.write(buf, 0, n);
            }
            return "This device has no email app or other app to send it with. The report was saved as "
                    + shown(c, out) + " - attach it to an email to " + TO + " from another device.";
        } catch (Exception e) {
            return "This device has no email app or other app to send it with, and the report couldn't be saved.";
        }
    }

    private static String shown(Context c, File f) {
        final String root = android.os.Environment.getExternalStorageDirectory().getPath();
        final String p = f.getPath();
        return p.startsWith(root) ? "Internal storage" + p.substring(root.length()).replace("/", " › ") : p;
    }
}
