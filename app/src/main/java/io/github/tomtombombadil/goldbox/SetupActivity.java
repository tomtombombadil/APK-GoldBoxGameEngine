package io.github.tomtombombadil.goldbox;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;
import android.provider.DocumentsContract;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The first-start screens (Tom, 2026-11-29 - mock-ups approved with his changes): where the player's games go.
 *
 *   1. Welcome - what the app needs: the games from Steam or GOG, copied in a later step.
 *   2. Where to Put Your Games - Documents › GoldBox (recommended: the saves outlive the app; internal storage or an
 *      SD card, neither picked for the player), A Folder You Choose, The App's Own Folder (no permission; uninstalling
 *      deletes the saves). Never a folder at the top of the storage (Tom: sloppy, not modern Android).
 *   3. Allow Access - the first two need All Files Access (the engine opens its files by path; one-folder access is
 *      a later project - docs/TODO.md); the (i) says what is where and what may read what.
 *   4. Copy Your Game Files - the folder as the phone and a PC show it, the steps from a Windows PC, then "Copy
 *      Complete. Scan for My Games" - the game starts, its scan runs, and the scan's page ends on the nine games'
 *      state (Screens.ScanView; the front end's android_scan_text).
 * The player leaving to copy and coming back returns to 4 (prefs SETUP). After that the app goes straight to the
 * game list unless the folder is gone or can't be read - or the player chose System › Games Folder in the game
 * (GoldBoxActivity.chooseFolder: from 2).
 *
 * Folder kinds (prefs KIND):
 *   documents - Documents › GoldBox on a volume; the game folders in it, the app's settings and log in its own
 *               folder (the GoldBox folder holds the player's games and the engine's _CYD only)
 *   picked    - a folder the player chose; as documents
 *   private   - the app's own folder (games/, conf/, log.txt in it)
 *   default, chosen - before 0.21: Internal storage › GoldBox / a chosen folder, games/, conf/ and log.txt in it -
 *               kept as they are for players set up so (never moved)
 *
 * Runs in its own process (":setup", the manifest): the game's process ends when the game does (GoldBoxActivity)
 * and must not take this with it.
 */
public class SetupActivity extends Activity {

    static final String PREFS = "goldbox";
    static final String KIND = "kind";          // "documents", "picked", "private" (and before 0.21 "default", "chosen")
    static final String FOLDER = "folder";      // documents / picked / chosen: the folder's path
    static final String SETUP = "setup";        // "copy": the first-start screens wait at Copy Your Game Files
    static final String EXTRA_CHANGE = "change";
    static final String EXTRA_GAMES = "games", EXTRA_CONF = "conf", EXTRA_LOG = "log";
    // A home-screen shortcut's game (its folder under games/ - the chooser's Add to Home Screen; Tom, 2026-11-26)
    static final String EXTRA_GAME = "game_folder";
    /** The game's process is ending to start again on a shortcut's game: wait for it (GoldBoxActivity.onNewIntent). */
    static final String EXTRA_RESTART = "restart";

    private static final int ASK_ACCESS = 1, ASK_STORAGE = 2, PICK_FOLDER = 3;
    private static final int NAVY = 0xFF0B1024, SURFACE = 0xFF141B36, EDGE = 0xFF2A3360, GOLD = 0xFFE8B840,
        CREAM = 0xFFF0E6C8, SOFT = 0xFFC8D0EA, WARN = 0xFFE86A5A;

    private static final int WELCOME = 1, PLACE = 2, ACCESS = 3, COPY = 4;
    private int step = WELCOME;
    private boolean change;                 // from the game's System › Games Folder
    private String choice = "documents";    // screen 2's card
    private int volume = -1;                // Documents on which volume (-1: not picked yet - only asked with an SD card)
    private Runnable afterAccess;           // what was waiting for All Files Access
    private String problem;                 // a message about the last try (null: none)
    private LinearLayout col;
    private ScrollView scroll;

    // ---- Where things are (also read by GoldBoxActivity) ----------------------

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, MODE_PRIVATE);
    }

    /** Before 0.21 the default: Internal storage › GoldBox (kept for players set up so; never offered again). */
    static File defaultFolder() {
        return new File(Environment.getExternalStorageDirectory(), "GoldBox");
    }

    static File privateFolder(Context c) {
        File own = c.getExternalFilesDir(null);
        return own != null ? own : c.getFilesDir();
    }

    private static String kind(Context c) {
        return prefs(c).getString(KIND, "");
    }

    /** The player's folder: documents / picked - the folder the game folders go in; else the Gold Box folder. */
    static File folder(Context c) {
        final SharedPreferences p = prefs(c);
        switch (kind(c)) {
            case "documents": case "picked": case "chosen":
                return new File(p.getString(FOLDER, defaultFolder().getPath()));
            case "private": return privateFolder(c);
            default: return defaultFolder();
        }
    }

    /** documents / picked: the settings and the log in the app's own folder, the player's folder for games alone. */
    private static boolean ownConf(Context c) {
        final String k = kind(c);
        return k.equals("documents") || k.equals("picked");
    }

    static File gamesDir(Context c) {
        final File f = folder(c);
        if (ownConf(c)) {
            final File sub = new File(f, "games");
            return sub.isDirectory() ? sub : f;
        }
        return games(f);
    }

    static File confDir(Context c) {
        return new File(ownConf(c) ? privateFolder(c) : folder(c), "conf");
    }

    static File logFile(Context c) {
        return new File(ownConf(c) ? privateFolder(c) : folder(c), "log.txt");
    }

    static boolean needsAccess(Context c) {
        return !"private".equals(kind(c));
    }

    /**
     * The games folder in a Gold Box folder: its "games" folder - or, when the
     * player chose the folder that holds the games themselves, that folder.
     */
    static File games(File folder) {
        final File sub = new File(folder, "games");
        if (sub.isDirectory()) return sub;
        if (folder.getName().equalsIgnoreCase("games") || countGames(folder) > 0) return folder;
        return sub;
    }

    /**
     * The game folders in a games folder - as the front end's scan finds them (its library.cpp): the game's files
     * (*.DAX) in the folder or up to two folders down (a GOG install: one; a Steam / SNEG one: <folder>/GAME/<SHORT>
     * - Tom, 2026-11-25: all nine Steam games were "No games in it yet"), else a Krynn's *.TLB / *.GLB up to three
     * down; a GOG Mac .app's from its Contents/Resources/game. Not the engine's own folders (_CYD ...), conf, nor the
     * Steam collection's Launcher and GBC folders.
     */
    static int countGames(File games) {
        final File[] dirs = games.listFiles(File::isDirectory);
        if (dirs == null) return 0;
        int n = 0;
        for (File d : dirs) {
            final String name = d.getName();
            if (name.startsWith("_") || name.equalsIgnoreCase("conf") || name.equalsIgnoreCase("Launcher")
                    || name.equalsIgnoreCase("GBC"))
                continue;
            // (GOG's Mac release copied as its .app folder: the game's files in Contents/Resources/game - the engine's
            // game_find.h, 0.270.0)
            final File mac = new File(d, "Contents/Resources/game");
            final File base = mac.isDirectory() ? mac : d;
            if (has(base, 2, ".dax") || has(base, 3, ".tlb", ".glb")) ++n;
        }
        return n;
    }

    /** A file ending so in dir or up to depth folders below it. */
    private static boolean has(File dir, int depth, String... ends) {
        final File[] in = dir.listFiles();
        if (in == null) return false;
        for (File f : in) {
            if (!f.isFile()) continue;
            final String n = f.getName().toLowerCase(Locale.ROOT);
            if (n.startsWith("._")) continue;       // (a Mac's AppleDouble notes on a FAT card - no game files)
            for (String e : ends)
                if (n.endsWith(e)) return true;
        }
        if (depth > 0)
            for (File f : in)
                if (f.isDirectory() && has(f, depth - 1, ends)) return true;
        return false;
    }

    static boolean haveAccess(Context c) {
        if (Build.VERSION.SDK_INT >= 30) return Environment.isExternalStorageManager();
        if (Build.VERSION.SDK_INT >= 23)
            return c.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        return true;
    }

    /** A path as the phone's file manager and a PC over USB name it. */
    static String shown(String path) {
        final String own = Environment.getExternalStorageDirectory().getPath();
        if (path.startsWith(own)) return "Internal storage" + path.substring(own.length()).replace("/", " › ");
        if (path.startsWith("/storage/")) {
            final int end = path.indexOf('/', 9);
            return "SD card" + (end < 0 ? "" : path.substring(end).replace("/", " › "));
        }
        return path;
    }

    /** The volumes Documents › GoldBox may go on: internal storage, then each SD card (Android 11 on - before it an
     *  app can't write on a card); names and roots. */
    private List<String[]> volumes() {
        final List<String[]> out = new ArrayList<>();
        out.add(new String[] {"Internal Storage", Environment.getExternalStorageDirectory().getPath()});
        if (Build.VERSION.SDK_INT >= 30) {
            final StorageManager sm = (StorageManager) getSystemService(STORAGE_SERVICE);
            if (sm != null)
                for (StorageVolume v : sm.getStorageVolumes()) {
                    if (!v.isRemovable() || !Environment.MEDIA_MOUNTED.equals(v.getState()) || v.getDirectory() == null)
                        continue;
                    out.add(new String[] {out.size() == 1 ? "SD Card" : v.getDescription(this), v.getDirectory().getPath()});
                }
        }
        return out;
    }

    // ---- Starting -------------------------------------------------------------

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        change = getIntent() != null && getIntent().getBooleanExtra(EXTRA_CHANGE, false);
        if (!change && ready()) {
            play();
            return;
        }
        if (prefs(this).getString(SETUP, "").equals("copy") && prefs(this).contains(KIND)) step = COPY;
        else step = change ? PLACE : WELCOME;
        if (Build.VERSION.SDK_INT >= 33)
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::back);
        build();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (col != null) build();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        back();
    }

    /** Back: a screen back; from the first, out (from System › Games Folder: back to the game as it was). */
    private void back() {
        problem = null;
        if (step == COPY || step == ACCESS) {
            show(PLACE);
        } else if (step == PLACE && !change) {
            show(WELCOME);
        } else if (change && wasReady()) {
            play();
        } else {
            finish();
        }
    }

    /** Chosen before, and usable now. */
    private boolean ready() {
        if (!prefs(this).contains(KIND) || prefs(this).getString(SETUP, "").equals("copy")) return false;
        return wasReady();
    }

    private boolean wasReady() {
        if (!prefs(this).contains(KIND)) return false;
        if (needsAccess(this) && !haveAccess(this)) return false;
        final File f = folder(this);
        return f.isDirectory() || f.mkdirs();
    }

    private void show(int s) {
        step = s;
        build();
        if (scroll != null) scroll.scrollTo(0, 0);
    }

    // ---- The look --------------------------------------------------------------

    private int dp(float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()));
    }

    private TextView text(ViewGroup into, CharSequence s, int colour, float sp, boolean medium, int top) {
        final TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(colour);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setLineSpacing(0, 1.2f);
        t.setTypeface(Typeface.create(medium ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        final LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(top);
        into.addView(t, lp);
        return t;
    }

    private TextView title(ViewGroup into, String s) {
        return text(into, s, GOLD, 24, false, 8);
    }

    private GradientDrawable round(int fill, int stroke, float radius) {
        final GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        if (stroke != 0) g.setStroke(dp(stroke == GOLD ? 2 : 1), stroke);
        g.setCornerRadius(dp(radius));
        return g;
    }

    /** A pill: the main one gold, another an outline. */
    private TextView button(ViewGroup into, String s, boolean main, View.OnClickListener go) {
        final TextView b = new TextView(this);
        b.setText(s);
        b.setGravity(Gravity.CENTER);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, main ? 17 : 15);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setTextColor(main ? NAVY : GOLD);
        b.setBackground(main ? round(GOLD, 0, 28) : round(0, 0x88E8B840, 28));
        b.setPadding(dp(20), dp(14), dp(20), dp(14));
        b.setFocusable(true);
        b.setClickable(true);
        b.setOnClickListener(go);
        final LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(main ? 24 : 10);
        into.addView(b, lp);
        return b;
    }

    private LinearLayout card(ViewGroup into, boolean lit, int top) {
        final LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(round(SURFACE, lit ? GOLD : EDGE, 14));
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        final LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(top);
        into.addView(c, lp);
        return c;
    }

    /** The window under the status and navigation bars, on every Android (15 does it by itself). */
    @SuppressWarnings("deprecation")
    private void edgeToEdge() {
        final Window w = getWindow();
        w.setStatusBarColor(android.graphics.Color.TRANSPARENT);
        w.setNavigationBarColor(android.graphics.Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 29) w.setNavigationBarContrastEnforced(false);
        if (Build.VERSION.SDK_INT >= 28) w.getAttributes().layoutInDisplayCutoutMode =
                android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        if (Build.VERSION.SDK_INT >= 30) w.setDecorFitsSystemWindows(false);
        else w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    /** Wide enough for screen 2's cards side by side (a tablet sideways). */
    private boolean wide() {
        return getResources().getConfiguration().screenWidthDp >= 720;
    }

    private void build() {
        scroll = new ScrollView(this);
        scroll.setBackgroundColor(NAVY);
        scroll.setFillViewport(true);
        final FrameLayout frame = new FrameLayout(this);
        col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        // (a column of a readable width, centred - wider for screen 2's cards side by side)
        final int most = dp(step == PLACE && wide() ? 900 : 560);
        frame.addView(col, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        scroll.addView(frame);
        // Edge to edge: the navy under the status and navigation bars, the words clear of them and of a cutout
        scroll.setOnApplyWindowInsetsListener((v, in) -> {   // (deprecated getters: the same on Android 5 - 15)
            int l = in.getSystemWindowInsetLeft(), t = in.getSystemWindowInsetTop(),
                r = in.getSystemWindowInsetRight(), b = in.getSystemWindowInsetBottom();
            if (Build.VERSION.SDK_INT >= 28 && in.getDisplayCutout() != null) {
                l = Math.max(l, in.getDisplayCutout().getSafeInsetLeft());
                t = Math.max(t, in.getDisplayCutout().getSafeInsetTop());
                r = Math.max(r, in.getDisplayCutout().getSafeInsetRight());
                b = Math.max(b, in.getDisplayCutout().getSafeInsetBottom());
            }
            // (the sides: 24dp at least, more where the screen is wider than the column)
            final int side = Math.max(dp(24), (getResources().getDisplayMetrics().widthPixels - l - r - most) / 2);
            frame.setPadding(side + l, dp(20) + t, side + r, dp(20) + b);
            return in;
        });
        switch (step) {
            case PLACE: place(); break;
            case ACCESS: access(); break;
            case COPY: copy(); break;
            default: welcome();
        }
        edgeToEdge();
        setContentView(scroll);
    }

    /** The space between a screen's words and its buttons, so the buttons sit at the foot. */
    private void spring() {
        col.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1));
    }

    private void say(int top) {
        if (problem != null) text(col, problem, WARN, 15, false, top);
    }

    // ---- 1. Welcome --------------------------------------------------------------

    private void welcome() {
        spring();
        final ImageView icon = new ImageView(this);
        icon.setImageResource(R.drawable.ic_launcher);
        if (Build.VERSION.SDK_INT >= 21) {
            icon.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View v, Outline o) {
                    o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), dp(18));
                }
            });
            icon.setClipToOutline(true);
        }
        final LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(84), dp(84));
        ip.gravity = Gravity.CENTER_HORIZONTAL;
        col.addView(icon, ip);
        final TextView t = text(col, "Gold Box Game Engine", GOLD, 26, false, 16);
        t.setGravity(Gravity.CENTER_HORIZONTAL);
        final TextView p = text(col, "Play SSI's Gold Box games on your phone or tablet, from your own copies of the "
                + "games.", SOFT, 16, false, 10);
        p.setGravity(Gravity.CENTER_HORIZONTAL);
        final LinearLayout c = card(col, false, 24);
        text(c, "You'll Need", CREAM, 16, true, 0);
        text(c, "The games installed from Steam or GOG on a PC. You will copy those game folders to this device in a "
                + "later step.", SOFT, 14, false, 4);
        spring();
        button(col, "Get Started", true, v -> show(PLACE));
    }

    // ---- 2. Where to Put Your Games -------------------------------------------

    private void place() {
        title(col, "Where to Put Your Games");
        final List<String[]> vols = volumes();
        final boolean sd = vols.size() > 1;
        final LinearLayout row = new LinearLayout(this);
        row.setOrientation(wide() ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        col.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        final LinearLayout docs = choiceCard(row, "documents", "Documents › GoldBox", true,
                "Your saves stay safe, even if you uninstall the app. Needs your permission.");
        if (sd) {
            // (internal storage or the card - shown alike: the player decides; Tom, 2026-11-29)
            final LinearLayout seg = new LinearLayout(this);
            seg.setPadding(0, dp(10), 0, 0);
            for (int i = 0; i < vols.size(); ++i) {
                final int k = i;
                final TextView v = new TextView(this);
                v.setText(vols.get(i)[0]);
                v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                final boolean on = volume == i && choice.equals("documents");
                v.setTextColor(on ? NAVY : CREAM);
                v.setBackground(round(on ? GOLD : 0, on ? 0 : EDGE, 14));
                v.setPadding(dp(12), dp(6), dp(12), dp(6));
                v.setClickable(true);
                v.setFocusable(true);
                v.setOnClickListener(x -> {
                    choice = "documents";
                    volume = k;
                    problem = null;
                    build();
                });
                final LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.rightMargin = dp(8);
                seg.addView(v, lp);
            }
            docs.addView(seg);
        }
        choiceCard(row, "picked", "A Folder You Choose", false,
                "Anywhere on your " + (wide() ? "tablet" : "phone") + (sd ? " or SD card" : "") + ". Needs your permission.");
        choiceCard(row, "private", "The App's Own Folder", false,
                "No permission needed - but uninstalling the app deletes your saves, and most file managers can't open "
                + "it.");
        say(12);
        spring();
        final LinearLayout foot = new LinearLayout(this);
        foot.setGravity(Gravity.END);
        col.addView(foot, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        final TextView go = button(wide() ? foot : col, "Continue", true, v -> placeChosen(vols));
        if (wide()) go.getLayoutParams().width = dp(220);
    }

    private LinearLayout choiceCard(LinearLayout row, String kind, String name, boolean recommended, String about) {
        final boolean on = choice.equals(kind);
        final LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(round(SURFACE, on ? GOLD : EDGE, 14));
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        c.setClickable(true);
        c.setFocusable(true);
        c.setOnClickListener(v -> {
            choice = kind;
            problem = null;
            build();
        });
        final LinearLayout.LayoutParams lp = wide()
                ? new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1)
                : new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (wide()) {
            lp.topMargin = dp(12);
            if (row.getChildCount() > 0) lp.leftMargin = dp(12);
        } else lp.topMargin = dp(12);
        row.addView(c, lp);
        final android.text.SpannableStringBuilder h = new android.text.SpannableStringBuilder();
        h.append(on ? "◉  " : "○  ");
        h.setSpan(new android.text.style.ForegroundColorSpan(on ? GOLD : SOFT), 0, 1,
                android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        h.append(name);
        if (recommended) {
            final int at = h.length();
            h.append("   Recommended");
            h.setSpan(new android.text.style.ForegroundColorSpan(GOLD), at, h.length(),
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            h.setSpan(new android.text.style.RelativeSizeSpan(0.8f), at, h.length(),
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        text(c, h, CREAM, 16, true, 0);
        text(c, about, SOFT, 14, false, 4);
        return c;
    }

    private void placeChosen(List<String[]> vols) {
        problem = null;
        switch (choice) {
            case "documents":
                if (vols.size() > 1 && (volume < 0 || volume >= vols.size())) {
                    problem = "Choose Internal Storage or SD Card for Documents › GoldBox.";
                    build();
                    return;
                }
                final String root = vols.get(Math.max(volume, 0))[1];
                if (haveAccess(this)) makeDocuments(root);
                else {
                    afterAccess = () -> makeDocuments(root);
                    show(ACCESS);
                }
                break;
            case "picked":
                if (haveAccess(this)) pick();
                else {
                    afterAccess = this::pick;
                    show(ACCESS);
                }
                break;
            default:
                settle("private", null);
                show(COPY);
        }
    }

    /** Documents › GoldBox on that volume: made, and found writable. */
    private void makeDocuments(String root) {
        final File dir = new File(new File(root, Environment.DIRECTORY_DOCUMENTS), "GoldBox");
        if (!(dir.isDirectory() || dir.mkdirs()) || !writable(dir)) {
            problem = "Android doesn't let the app make " + shown(dir.getPath()) + ". Choose another place.";
            show(PLACE);
            return;
        }
        settle("documents", dir.getPath());
        show(COPY);
    }

    private static boolean writable(File dir) {
        try {
            final File probe = new File(dir, ".write-test");
            try {
                new FileOutputStream(probe).close();
                return probe.delete();
            } finally {
                probe.delete();                 // (never left behind, whatever failed: the code review's m12)
            }
        } catch (Exception e) {
            return false;
        }
    }

    /** The choice kept (the screens now wait at Copy Your Game Files until a scan). The settings of a folder used
     *  before 0.21 come along: its conf/settings.cfg into the app's own folder, once. */
    private void settle(String kind, String path) {
        final File oldConf = prefs(this).contains(KIND) && !ownConf(this) ? confDir(this) : null;
        final SharedPreferences.Editor e = prefs(this).edit().putString(KIND, kind).putString(SETUP, "copy");
        if (path != null) e.putString(FOLDER, path);
        e.apply();
        if (oldConf != null) {
            final File from = new File(oldConf, "settings.cfg"), to = new File(confDir(this), "settings.cfg");
            if (from.isFile() && !to.exists() && !from.equals(to)) {
                // (into a temporary name, then renamed: a copy that fails half-way leaves no part-file that would
                // never be tried again - the code review's m10)
                to.getParentFile().mkdirs();
                final File part = new File(to.getParentFile(), "settings.cfg.part");
                try {
                    try (InputStream in = new FileInputStream(from); OutputStream out = new FileOutputStream(part)) {
                        final byte[] buf = new byte[8192];
                        for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
                    }
                    if (!part.renameTo(to)) throw new java.io.IOException("couldn't rename " + part);
                } catch (Exception ex) {
                    android.util.Log.w("GoldBox", "settings.cfg not brought along: " + ex);
                    part.delete();
                }
            }
        }
    }

    // ---- 3. Allow Access -------------------------------------------------------

    private void access() {
        final LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        col.addView(head, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        final TextView t = title(head, "Allow Access");
        ((LinearLayout.LayoutParams) t.getLayoutParams()).width = 0;
        ((LinearLayout.LayoutParams) t.getLayoutParams()).weight = 1;
        final TextView info = new TextView(this);
        info.setText("ⓘ");
        info.setTextColor(GOLD);
        info.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        info.setPadding(dp(12), dp(12), dp(4), dp(4));     // (level with the title, below its top margin)
        info.setContentDescription("About this permission");
        info.setFocusable(true);
        info.setClickable(true);
        info.setOnClickListener(v -> about());
        head.addView(info);
        text(col, "Your game files come from your PC. This app needs your permission to read and write those files.",
                SOFT, 16, false, 12);
        text(col, Build.VERSION.SDK_INT >= 30
                ? "Android opens its All Files Access screen next: turn it on for Gold Box Game Engine, then come back."
                : "Android asks next: tap Allow.", SOFT, 16, false, 12);
        say(16);
        spring();
        button(col, "Allow Access", true, v -> withAccess(afterAccess != null ? afterAccess : () -> placeChosen(volumes())));
        button(col, "Choose Another Place", false, v -> show(PLACE));
    }

    /** The (i): what is where, and what may read what. */
    private void about() {
        final String where = choice.equals("documents") ? "Documents › GoldBox" : "the folder you choose";
        final Dialog d = new Dialog(this);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        final LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(round(SURFACE, 0, 24));
        c.setPadding(dp(22), dp(20), dp(22), dp(14));
        text(c, "About This Permission", GOLD, 20, false, 0);
        final android.text.SpannableStringBuilder b = new android.text.SpannableStringBuilder();
        para(b, "What it reads: ", "the game folders you copy into " + where + " - their game files, journals, "
                + "cluebooks and art.");
        para(b, "What it writes: ", "your saved games, next to each game's files as the original games did, and a "
                + "folder of its own there (_CYD) with what it makes from your files.");
        para(b, "Nothing else: ", "it doesn't look at your photos or your other files, and none of your files are "
                + "sent anywhere.");
        para(b, "Turning it off: ", "you can, any time, in Android's Settings › Apps › Gold Box Game Engine - but "
                + "Gold Box Game Engine won't work without it.");
        text(c, b, SOFT, 14, false, 10);
        final LinearLayout foot = new LinearLayout(this);
        foot.setGravity(Gravity.END);
        c.addView(foot);
        final TextView ok = button(foot, "OK", true, v -> d.dismiss());
        ok.getLayoutParams().width = ViewGroup.LayoutParams.WRAP_CONTENT;
        ((LinearLayout.LayoutParams) ok.getLayoutParams()).topMargin = dp(14);
        d.setContentView(c);
        final Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(0x00000000));
            w.setLayout(Math.min(dp(480), getResources().getDisplayMetrics().widthPixels - dp(32)),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        d.show();
    }

    private void para(android.text.SpannableStringBuilder b, String lead, String rest) {
        if (b.length() > 0) b.append("\n\n");
        final int at = b.length();
        b.append(lead);
        b.setSpan(new android.text.style.ForegroundColorSpan(CREAM), at, b.length(),
                android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        b.setSpan(new android.text.style.StyleSpan(Typeface.BOLD), at, b.length(),
                android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        b.append(rest);
    }

    // ---- 4. Copy Your Game Files ----------------------------------------------

    private void copy() {
        final String path = shown(gamesDir(this).getPath());
        title(col, "Copy Your Game Files");
        text(col, "Copy each game's whole folder - as Steam or GOG installed it - into:", SOFT, 16, false, 12);
        final LinearLayout where = card(col, false, 10);
        text(where, path, CREAM, 16, true, 0);
        final LinearLayout pc = card(col, false, 12);
        text(pc, "From a Windows PC", CREAM, 16, true, 0);
        text(pc, "1. Connect this device to the PC by USB.\n2. On the device, choose File Transfer.\n3. In File "
                + "Explorer, open the device, then " + path + ".\n4. Drag the game folders in.", SOFT, 14, false, 6);
        say(14);
        spring();
        button(col, "Copy Complete. Scan for My Games", true, v -> scan());
    }

    private boolean looking;

    /** The games folder looked through off the UI thread - an SD card's folders can take a while (the code review's
     *  m11); a second tap meanwhile does nothing. */
    private void scan() {
        if (looking) return;
        looking = true;
        new Thread(() -> {
            final File games = gamesDir(this);
            final int found = countGames(games);
            runOnUiThread(() -> {
                looking = false;
                if (isFinishing() || isDestroyed()) return;
                if (found == 0) {
                    problem = "No games found in " + shown(games.getPath()) + " yet. Copy each game's whole folder in - "
                            + "the one with its game files - then try again.";
                    build();
                    scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
                    return;
                }
                prefs(this).edit().remove(SETUP).apply();
                play();
            });
        }, "setup-scan").start();
    }

    // ---- Into the game ----------------------------------------------------------

    /** Straight to the game: its folders made. */
    private void play() {
        if (getIntent() != null && getIntent().getBooleanExtra(EXTRA_RESTART, false) && gameRunning()) {
            // the game's process still ending (a fresh one for the shortcut's game): look again shortly
            if (waited++ < 50) {
                getWindow().getDecorView().postDelayed(this::play, 100);
                return;
            }
        }
        final File games = gamesDir(this);
        games.mkdirs();
        confDir(this).mkdirs();
        final Intent i = new Intent(this, GoldBoxActivity.class);
        i.putExtra(EXTRA_GAMES, games.getAbsolutePath());
        i.putExtra(EXTRA_CONF, confDir(this).getAbsolutePath());
        i.putExtra(EXTRA_LOG, logFile(this).getAbsolutePath());
        final String game = getIntent() != null ? getIntent().getStringExtra(EXTRA_GAME) : null;
        if (game != null && !game.isEmpty()) i.putExtra(EXTRA_GAME, game);
        // (the game in a task of its own, these screens' task gone with them: Back at the chooser leaves the app -
        // Tom, 2026-11-29, his Tab S2 after a first start: Back there brought these screens back)
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        // (two screens - Tom, 2026-12-04: the game on Display › Game Screen's, whichever screen this was started on -
        // the Thor's launcher can start it from its lower screen)
        try {
            startActivity(i, Dual.exactly(Dual.gameDisplay(this)));
        } catch (RuntimeException e) {
            startActivity(i);
        }
        finishAndRemoveTask();
    }

    private int waited;

    /** The game's process (the app's main one; this screen runs in :setup) is alive. */
    private boolean gameRunning() {
        final android.app.ActivityManager am = (android.app.ActivityManager) getSystemService(ACTIVITY_SERVICE);
        if (am == null || am.getRunningAppProcesses() == null) return false;
        for (android.app.ActivityManager.RunningAppProcessInfo p : am.getRunningAppProcesses())
            if (getPackageName().equals(p.processName)) return true;
        return false;
    }

    private void withAccess(Runnable then) {
        if (haveAccess(this)) {
            afterAccess = null;
            then.run();
            return;
        }
        afterAccess = then;
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                startActivityForResult(new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                    Uri.parse("package:" + getPackageName())), ASK_ACCESS);
            } catch (ActivityNotFoundException e) {
                startActivityForResult(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION), ASK_ACCESS);
            }
        } else if (Build.VERSION.SDK_INT >= 23) {
            requestPermissions(new String[] {Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE}, ASK_STORAGE);
        }
    }

    private void accessAnswered() {
        if (haveAccess(this)) {
            final Runnable then = afterAccess;
            afterAccess = null;
            problem = null;
            if (then != null) then.run();
        } else {
            problem = "Without your permission the app can't read games there. Allow access, or choose The App's Own "
                + "Folder.";
            build();
        }
    }

    private void pick() {
        try {
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE), PICK_FOLDER);
        } catch (ActivityNotFoundException e) {
            problem = "This device has no folder chooser. Choose Documents › GoldBox instead.";
            show(PLACE);
        }
    }

    /** The folder chooser's answer, as a path the engine can open. */
    private void picked(Uri tree) {
        String path = null;
        if (tree != null && "com.android.externalstorage.documents".equals(tree.getAuthority())) {
            // "primary:Games/GoldBox" -> the device's storage; "1A2B-3C4D:GoldBox" -> that SD card
            final String id = DocumentsContract.getTreeDocumentId(tree);
            final int colon = id.indexOf(':');
            final String volume = colon < 0 ? id : id.substring(0, colon);
            final String rel = colon < 0 ? "" : id.substring(colon + 1);
            final String base = volume.equalsIgnoreCase("primary")
                ? Environment.getExternalStorageDirectory().getPath() : "/storage/" + volume;
            path = rel.isEmpty() ? base : base + "/" + rel;
        }
        if (path == null) {
            problem = "Choose a folder on the device's storage or its SD card (not Downloads' shortcuts or a cloud "
                + "drive).";
        } else if (!new File(path).isDirectory()) {
            problem = "The app can't open " + shown(path) + ".";
        } else if (!writable(new File(path))) {
            problem = "Android doesn't let the app write in " + shown(path) + " (your saves go next to the games). "
                + "Choose another folder.";
        } else {
            settle("picked", path);
            show(COPY);
            return;
        }
        show(PLACE);
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == ASK_ACCESS) accessAnswered();
        else if (request == PICK_FOLDER && result == RESULT_OK && data != null) picked(data.getData());
    }

    @Override
    public void onRequestPermissionsResult(int request, String[] perms, int[] results) {
        super.onRequestPermissionsResult(request, perms, results);
        if (request == ASK_STORAGE) accessAnswered();
    }
}
