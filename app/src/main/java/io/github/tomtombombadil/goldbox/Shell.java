package io.github.tomtombombadil.goldbox;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.util.SparseIntArray;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Collections;

/**
 * The app's own controls round the game (Tom, 2026-11-24, the redesign - CLAUDE.md
 * "The redesign"): Android's views over SDL's surface. The front end draws the game
 * and the Enhanced Map/Party Display's pictures in the rectangles this gives it (GoldBoxActivity.
 * nativeLayout; the front end's src/shell.*); everything else here is the app's.
 *
 * - The pad: 8 ways (the corners only in a fight and on a Krynn / Darkness overland), OK in its centre, Back, a pin.
 * - The Enhanced Map/Party Display: the front end's pictures in the room given; a tap flips the map
 *   and the party when only one fits; a pin.
 * - Handles on the edges: left - the menu, right - the Enhanced Map/Party Display, bottom - the pad.
 *   (Android's own Back / Home gestures own the edges: the handles are where a
 *   swipe is ours - setSystemGestureExclusionRects - and a tap does as well.)
 * - Defaults by the device's shape and how it is held: a phone (16:9 and wider)
 *   sideways has the game at the left and a column beside it - the Enhanced Map/Party Display over
 *   the pad; upright, and a tablet upright: the game, the Enhanced Map/Party Display, the pad at the
 *   foot; a tablet (near 4:3) sideways: the game alone, the rest on demand.
 * - Pinned: out until unpinned, and remembered (for this shape and way of holding).
 *   Unpinned: swiped back, or put away by a touch on the game.
 * - A controller in use: no pad (a touch brings it back).
 */
final class Shell {

    // The front end's buttons (main.cpp's Btn order)
    static final int UP = 0, DOWN = 1, LEFT = 2, RIGHT = 3, A = 4, B = 5, L1 = 8, R1 = 9, L2 = 10, R2 = 11, START = 12;
    // What the front end has on screen (shell.h State)
    static final int PAGES = 0, TITLES = 1, PLAY = 2, FIGHT = 3, OVERLAND = 4;    // (OVERLAND: a Krynn / Darkness overland walked by the pad)

    static final int NAVY = 0xFF0B1024, SURFACE = 0xFF141B36, KEY = 0xFF26305A, EDGE = 0xFF3A4A86,
            GOLD = 0xFFE8B840, CREAM = 0xFFF0E6C8, MUTED = 0xFF9AA3C2;

    private final GoldBoxActivity act;
    private final float dp;
    private final SharedPreferences prefs;
    final Root root;
    private final PadView pad;
    private final CompView comp;
    private final Handle hMenu, hComp, hPad;
    // (the game's screen's own; on a device with two screens the menu's and the journal's may be the second screen's
    // instead - the fields below them are the ones in use: Tom, 2026-12-04)
    private final MenuDrawer drawer1;
    private final JournalView journal1;
    private final PdfView pdf1;             // (a game's PDF, from the Journal list's Documents)
    private final EditorView editor1;       // (Menu › Cheats › Character Editor)
    private final JumpView jump1;           // (Developer Mode: the square picker - channel 7)
    private MenuDrawer drawer;
    private JournalView journal;
    private PdfView pdf;
    private EditorView editor;
    private JumpView jump;
    private final TextView badge;           // (Developer Mode: DEV MODE and Where Am I - channel 8)
    boolean devOn;
    /** The battle map (channel 10 - Tom, 2026-12-05): its zoom, whether it follows the action, its boxes. */
    static final class Battle {
        boolean on, follow = true, pannable;
        int zoom = 1;
        final java.util.ArrayList<int[]> boxes = new java.util.ArrayList<>();      // i, x, y, w, h, side, hp, max
        final java.util.ArrayList<String[]> words = new java.util.ArrayList<>();   // name, AC, weapon, condition
    }
    final Battle battle = new Battle();
    private final MusicPanel music;         // (the GBC music panel - channel 9; Tom, 2026-12-05)
    private final ChooserView chooser;
    private final Screens.ScanView scan;
    private final Screens.NoticeView notice;

    private int state = PAGES;
    private boolean controller = false;
    private String key = "";
    private boolean compOut, padOut, compPin, padPin;
    private float padScale = 1f;            // Controls - Button Size (the front end's setting)
    private CompLayout.Result lay;          // the Enhanced Map/Party Display's layout, as relayout last chose it
    private final CompLayout.Content content = new CompLayout.Content();   // what its pictures hold (channel 4)
    private boolean compChecked;            // (its first-time default for this shape: put away when too small)
    private int[] sentPics = new int[0];
    private int compView = 1;               // 1: the map (a fight: the battlefield), 2: the party
    private final int[] sent = new int[9];
    private boolean sentAny = false;
    private boolean column = false;         // sideways: the Enhanced Map/Party Display and the pad in a column beside the game

    Shell(GoldBoxActivity a) {
        act = a;
        dp = a.getResources().getDisplayMetrics().density;
        prefs = a.getSharedPreferences("shell", Context.MODE_PRIVATE);
        root = new Root(a);
        comp = new CompView(a);
        pad = new PadView(a);
        hMenu = new Handle(a, Handle.RIGHT_EDGE, "MENU");
        hComp = new Handle(a, Handle.RIGHT_EDGE, "MAP / PARTY");
        hPad = new Handle(a, Handle.BOTTOM_EDGE, "CONTROLS");
        root.addView(comp, new FrameLayout.LayoutParams(0, 0));
        root.addView(pad, new FrameLayout.LayoutParams(0, 0));
        root.addView(hMenu, new FrameLayout.LayoutParams(0, 0));
        root.addView(hComp, new FrameLayout.LayoutParams(0, 0));
        root.addView(hPad, new FrameLayout.LayoutParams(0, 0));
        chooser = new ChooserView(a);
        root.addView(chooser, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        scan = new Screens.ScanView(a);
        root.addView(scan, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        journal = journal1 = new JournalView(a);
        pdf = pdf1 = new PdfView(a);
        root.addView(journal, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        root.addView(pdf, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        drawer = drawer1 = new MenuDrawer(a);
        root.addView(drawer, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        editor = editor1 = new EditorView(a);
        root.addView(editor, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        jump = jump1 = new JumpView(a);
        root.addView(jump, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        badge = new TextView(a);
        badge.setTextColor(0xFFFFFFFF);
        badge.setTextSize(11);
        badge.setBackgroundColor(0xCC000000);
        badge.setPadding(Math.round(6 * dp), Math.round(3 * dp), Math.round(6 * dp), Math.round(3 * dp));
        badge.setVisibility(View.GONE);
        badge.setClickable(false);
        root.addView(badge, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT));
        music = new MusicPanel(a);
        music.changed = () -> {
            comp.invalidate();
            pad.invalidate();
            if (secondView != null) secondView.pics.invalidate();
        };
        root.addView(music, new FrameLayout.LayoutParams(Math.round(320 * dp), FrameLayout.LayoutParams.WRAP_CONTENT));
        notice = new Screens.NoticeView(a);
        root.addView(notice, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
    }

    /** Controls - Button Size (0 Small - 3 Huge) and Button Opacity (20 - 100 %), the front end's settings. */
    void padStyle(int size, int alpha) {
        final float[] k = {0.8f, 1f, 1.2f, 1.4f};
        padScale = k[Math.max(0, Math.min(3, size))];
        pad.setAlpha(Math.max(0.2f, Math.min(1f, alpha / 100f)));
        relayout(false);
        pad.invalidate();
    }

    /** One of the front end's own screens (its channels: 0 drawer, 1 notice, 2 chooser, 3 scan). */
    void text(int channel, byte[] t) {
        switch (channel) {
            case 0: lastMenu = t; drawer.update(t); break;
            case 1: notice.update(t); break;
            case 2: chooser.update(t); relayout(false); break;
            case 3: scan.update(t); relayout(false); break;
            case 4: companion(new String(t, java.nio.charset.StandardCharsets.UTF_8)); break;
            case 5:
                lastJournal = t;
                journalText(t);
                viewerOpened();
                break;
            case 6: lastEditor = t; editor.update(t); break;
            case 7: lastJump = t; jump.update(t); break;
            case 8: dev(new String(t, java.nio.charset.StandardCharsets.UTF_8)); break;
            case 10: battle(new String(t, java.nio.charset.StandardCharsets.UTF_8)); break;
            case 9: {
                final boolean was = music.available();
                music.update(new String(t, java.nio.charset.StandardCharsets.UTF_8));
                if (was != music.available()) {
                    stripCount();
                    relayout(false);
                    comp.invalidate();
                    pad.invalidate();
                    if (secondView != null) secondView.pics.invalidate();
                }
                break;
            }
            default: break;
        }
        act.updateBack();
    }

    /**
     * What the Enhanced Map/Party Display's pictures hold ("comp\t<map rows>\t<members>\t<pitch>\t<fight>\t<key>"): their rows in use;
     * key 1: the map has a cluebook key (the strip's legend button - Tom, 2026-11-29).
     */
    private void companion(String s) {
        final String[] f = s.split("\t");
        if (f.length < 5 || !f[0].equals("comp")) return;
        try {
            final int mapRows = Integer.parseInt(f[1]), n = Integer.parseInt(f[2]), pitch = Integer.parseInt(f[3]);
            final boolean key = f.length > 5 && f[5].trim().equals("1");
            secondClue(f);
            if (mapRows == content.mapRows && n == content.members && pitch == content.pitch && key == content.key) return;
            content.key = key;
            content.mapRows = Math.max(1, Math.min(CompLayout.SH, mapRows));
            content.members = Math.max(0, n);
            content.pitch = Math.max(1, pitch);
            relayout(false);
        } catch (NumberFormatException ignored) {
            // (not ours)
        }
    }

    /**
     * The battle map's boxes ("battle\t<zoom>\t<follow>\t<pannable>", then "f\t<i>\t<x>\t<y>\t<w>\t<h>\t<side>\t<name>
     * \t<hp>\t<max>\t<AC>\t<weapon>\t<condition>" a fighter, in the picture's pixels; "" no fight): the zoom buttons in
     * the strip, a tap on a box its card - what the game's Aim tells (Tom, 2026-12-05).
     */
    private void battle(String s) {
        final boolean was = battle.on;
        battle.boxes.clear();
        battle.words.clear();
        battle.on = false;
        final String[] lines = s.split("\n");
        if (lines.length > 0 && lines[0].startsWith("battle\t")) {
            final String[] h = lines[0].split("\t");
            try {
                battle.zoom = Integer.parseInt(h[1]);
                battle.follow = h[2].equals("1");
                battle.pannable = h[3].equals("1");
                battle.on = true;
                for (int k = 1; k < lines.length; ++k) {
                    final String[] f = lines[k].split("\t", -1);
                    if (f.length < 13 || !f[0].equals("f")) continue;
                    battle.boxes.add(new int[] {Integer.parseInt(f[1]), Integer.parseInt(f[2]), Integer.parseInt(f[3]),
                            Integer.parseInt(f[4]), Integer.parseInt(f[5]), Integer.parseInt(f[6]), Integer.parseInt(f[8]),
                            Integer.parseInt(f[9])});
                    battle.words.add(new String[] {f[7], f[10], f[11], f[12]});
                }
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                battle.on = false;
            }
        }
        if (!battle.on) battleCard = -1;
        if (was != battle.on) {
            stripCount();
            relayout(false);
        }
        comp.invalidate();
        if (secondView != null) secondView.pics.invalidate();
    }

    /** Developer Mode's badge ("" off; "dev\t<Where Am I>" on - DEV MODE in bold white on red, Tom 2026-11-30). */
    private void dev(String s) {
        final boolean on = s.startsWith("dev");
        final String where = on && s.indexOf('\t') >= 0 ? s.substring(s.indexOf('\t') + 1) : "";
        if (on) {
            final android.text.SpannableStringBuilder b = new android.text.SpannableStringBuilder(" DEV MODE ");
            b.setSpan(new android.text.style.BackgroundColorSpan(0xFFD21F1F), 0, b.length(), 0);
            b.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD), 0, b.length(), 0);
            if (!where.isEmpty()) b.append("\n").append(where);
            badge.setText(b);
        }
        badge.setVisibility(on ? View.VISIBLE : View.GONE);
        if (on != devOn) {
            devOn = on;
            stripCount();
            relayout(false);
        }
    }

    /** The strip's room: its five buttons, Developer Mode's Jump Here and the music button when they're shown. */
    /**
     * The strip's buttons as ComponentView.kinds() draws them - counted, never a fixed allowance (Tom, 2026-12-07: the
     * layout was told 5 with 4 on screen, and the room for one column came out 1dp short): the pin, swap sides, the
     * key when the map has one, the battle map's two zooms, Jump Here, the music, the menu - and, with both pictures
     * (or a swap mode set), swap the pictures.
     */
    private void stripCount() {
        final int n = 3 + (content.key ? 1 : 0) + (battle.on ? 2 : 0) + (devOn ? 1 : 0) + (music.available() ? 1 : 0);
        CompLayout.shownSingle = n + (picMode() != 0 ? 1 : 0);
        CompLayout.shown = n + 1;
    }

    /** The GBC music panel is up (Back closes it). */
    boolean musicUp() { return music.isUp(); }

    void musicClose() { music.hide(); }

    /** Developer Mode's square picker is up. */
    JumpView jump() { return jump; }

    /** A journal entry is up (Android's own viewer): its keys are its own. */
    JournalView journal() { return journal; }

    /** A game's PDF, a page at a time (over the menu: closing it goes back to the Journal list). */
    PdfView pdf() { return pdf; }

    /** The Character Editor's page (over the menu: closing it goes back to the Cheats page). */
    EditorView editor() { return editor; }

    /** Android's Back here leaves the app (Tom, 2026-11-24): the chooser up, nothing over it. */
    /**
     * The start is over: no scan's page up (Processing Game Files, to its Your Games and the player's tap), and the
     * chooser or a game on screen - the update check waits for this (Tom, 2026-12-07: "the update can interrupt the
     * scan, which is bad").
     */
    boolean settled() { return !scan.isUp() && (chooser.isUp() || state != PAGES); }

    boolean backLeaves() { return chooser.isUp() && !scan.isUp() && !drawer.isOpen() && !notice.isUp(); }

    /** The app's own page is up over the game (the chooser, the scan's page): no handles. */
    private boolean page() { return chooser.isUp() || scan.isUp(); }

    // ---- From the front end (the UI thread)

    void setState(int s) {
        state = s;
        pad.invalidate();           // (the corners: a fight's)
        relayout(true);
    }

    /** Y on a controller: the Enhanced Map/Party Display out / away. */
    void toggleCompanion() {
        if (secondView != null) {           // (two screens: Y swaps the map and the party, as the strip's Swap)
            dualSwap();
            return;
        }
        compOut = !compOut;
        if (compPin) prefs.edit().putBoolean("comp_" + key, compOut).apply();
        relayout(false);
    }

    /** A controller's button or stick (true) / a touch (false). */
    void controller(boolean on) {
        journal1.controller(on);
        editor1.controller(on);
        if (journal2 != null) {
            journal2.controller(on);
            editor2.controller(on);
        }
        if (controller == on) return;
        controller = on;
        relayout(false);
    }

    // ---- The layout

    /** This shape's and way of holding's pins and what is out; d: out by default. */
    private void load(String k, boolean d) {
        key = k;
        compPin = prefs.getBoolean("pin_comp_" + k, d);
        padPin = prefs.getBoolean("pin_pad_" + k, d);
        compOut = compPin && prefs.getBoolean("comp_" + k, d);
        compChecked = false;
        padOut = padPin && prefs.getBoolean("pad_" + k, d);
    }

    private void setCompOut(boolean on) {
        compOut = on;
        if (compPin) prefs.edit().putBoolean("comp_" + key, on).apply();
        relayout(false);
    }

    private void setPadOut(boolean on) {
        padOut = on;
        if (padPin) prefs.edit().putBoolean("pad_" + key, on).apply();
        relayout(false);
    }

    private void togglePin(boolean ofPad) {
        if (ofPad) {
            padPin = !padPin;
            prefs.edit().putBoolean("pin_pad_" + key, padPin).putBoolean("pad_" + key, padOut).apply();
        } else {
            compPin = !compPin;
            prefs.edit().putBoolean("pin_comp_" + key, compPin).putBoolean("comp_" + key, compOut).apply();
        }
        Toast.makeText(act, (ofPad ? padPin : compPin) ? "Pinned: it stays out" : "Unpinned: swipe it away, or touch the game",
                Toast.LENGTH_SHORT).show();
        pad.invalidate();
        comp.invalidate();
    }

    private boolean playing() { return state == PLAY || state == FIGHT || state == OVERLAND; }

    private static void place(View v, int x, int y, int w, int h) {
        final FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) v.getLayoutParams();
        if (w <= 0 || h <= 0) {
            v.setVisibility(View.GONE);
            return;
        }
        v.setVisibility(View.VISIBLE);
        if (lp.leftMargin != x || lp.topMargin != y || lp.width != w || lp.height != h) {
            lp.leftMargin = x;
            lp.topMargin = y;
            lp.width = w;
            lp.height = h;
            v.setLayoutParams(lp);
        }
    }

    /**
     * Which hand the controls are for (Tom, 2026-11-24 - "embrace handedness", as the CYD's): right - the pad
     * and its column at the right, left - mirrored. One for every shape; the swap arrow turns it.
     */
    private boolean leftHand() { return prefs.getBoolean("hand_left", false); }

    /** The Map / Party pictures: 0 as laid out, 1 the map's and the party's places swapped, 2 the map maximised. */
    int picMode() {
        if (!prefs.contains("pic_mode") && prefs.getBoolean("pic_swap", false)) return 1;      // (before 0.15)
        return prefs.getInt("pic_mode", 0);
    }

    void swapHands() {
        prefs.edit().putBoolean("hand_left", !leftHand()).apply();
        relayout(false);
        pad.invalidate();
        comp.invalidate();
    }

    /** How far in from a screen corner a small button must sit (a phone's rounded corners). */
    private int cornerPad() {
        int r = 0;
        if (Build.VERSION.SDK_INT >= 31 && root.getRootWindowInsets() != null) {
            final android.view.WindowInsets wi = root.getRootWindowInsets();
            for (int pos = 0; pos < 4; ++pos) {
                final android.view.RoundedCorner rc = wi.getRoundedCorner(pos);
                if (rc != null) r = Math.max(r, rc.getRadius());
            }
        } else {
            r = Math.round(16 * dp);
        }
        return Math.max(Math.round(6 * dp), Math.round(r * 0.45f));
    }

    /**
     * A tablet by Android's own measure - the screen's smaller side 600dp or more (Tom, 2026-11-25: a Galaxy Tab S8+,
     * 2800 x 1752 - 16:10 - was taken for a phone by its shape); a phone else. In split screen: the window's.
     */
    static boolean tablet(Context c) { return c.getResources().getConfiguration().smallestScreenWidthDp >= 600; }


    /** Lays everything out for the screen as it is now; tells the front end. */
    void relayout(boolean force) {
        final int W = root.getWidth(), H = root.getHeight();
        if (W <= 0 || H <= 0) return;
        final int[] ins = act.cutoutInsets();
        final Rect area = new Rect(ins[0], ins[1], W - ins[2], H - ins[3]);
        journal1.setPadding(ins[0], ins[1], ins[2], ins[3]);     // (a journal entry clear of the cutout too)
        pdf1.setPadding(ins[0], ins[1], ins[2], ins[3]);
        editor1.setPadding(ins[0], ins[1], ins[2], ins[3]);
        jump1.setPadding(ins[0], ins[1], ins[2], ins[3]);
        badge.setTranslationX(ins[0] + Math.round(4 * dp));
        badge.setTranslationY(ins[1] + Math.round(4 * dp));
        // (every page of the app's clear of the camera hole too - the scan's page wasn't: Tom, 2026-11-28)
        scan.setPadding(ins[0], ins[1], ins[2], ins[3]);
        notice.setPadding(ins[0], ins[1], ins[2], ins[3]);
        if (secondView != null) {
            relayoutDual(area, force);
            return;
        }
        final boolean land = W >= H;
        final boolean phone = !tablet(act);
        // (a tablet near 4:3 sideways: the game maximised, the rest on demand; a wider one - 16:10 - has room
        // beside the game: the column out, as a phone's)
        final boolean roomy = (float) Math.max(W, H) / Math.min(W, H) >= 1.5f;
        final String k = (phone ? "phone" : "tablet") + (land ? "_land" : "_port");
        if (!k.equals(key)) load(k, phone || !land || roomy);
        final boolean left = leftHand();

        final boolean showComp = compOut && playing();
        final boolean showPad = padOut && !controller && state != PAGES;

        // The pad: a thumb's keys within the screen's means; beside them a column of small buttons (the pin,
        // Back, put away); no drag bar
        int btn = Math.round(Math.max(46 * dp, Math.min(68 * dp, Math.min(W, H) * 0.14f)) * padScale);
        final int gap = Math.round(6 * dp), sideW = Math.round(52 * dp), m = Math.round(8 * dp);
        int padW = 3 * btn + 2 * gap + sideW + 3 * m, padH = 3 * btn + 2 * gap + 2 * m;

        final Rect game = new Rect(area), cr = new Rect(), pr = new Rect();
        if (state == PAGES) {
            // (the front end's own pages: the whole screen)
        } else if (land) {
            if (showComp || showPad) {
                // (the column as wide with the pad put away as with it out - Tom, 2026-11-25: "Making the map
                // smaller isn't a good look")
                int colW = Math.max(area.width() - area.height() * 4 / 3, padW);
                if (colW > area.width() / 2) colW = area.width() / 2;
                // (the game opposite the hand; its column at the hand's side)
                if (left) {
                    fit43(game, area.left + colW, area.top, area.width() - colW, area.height(), false);
                    game.offsetTo(area.right - game.width(), game.top);
                } else {
                    fit43(game, area.left, area.top, area.width() - colW, area.height(), false);
                }
                final int c0 = left ? area.left : game.right, c1 = left ? game.left : area.right;
                colW = c1 - c0;
                if (padW > colW) {      // (a narrow column: smaller keys)
                    btn = Math.max(Math.round(36 * dp), (colW - 2 * gap - sideW - 3 * m) / 3);
                    padW = 3 * btn + 2 * gap + sideW + 3 * m;
                    padH = 3 * btn + 2 * gap + 2 * m;
                }
                if (showPad) pr.set(c0, area.bottom - padH, c1, area.bottom);
                if (showComp) cr.set(c0, area.top, c1, showPad ? pr.top - m : area.bottom);
            } else {
                fit43(game, area.left, area.top, area.width(), area.height(), true);
            }
        } else {
            final int gh = Math.min(area.width() * 3 / 4, area.height());
            game.set(area.left, area.top, area.left + gh * 4 / 3, area.top + gh);
            if (phone) {
                // (a phone upright: the pad across the foot, its keys at the hand's side; the Enhanced Map/Party Display between)
                if (showPad) pr.set(area.left, area.bottom - padH, area.right, area.bottom);
                if (showComp) cr.set(area.left, game.bottom + m, area.right, (showPad ? pr.top : area.bottom) - m);
            } else {
                // (a tablet upright: the pad in the hand's corner, the Enhanced Map/Party Display opposite it - the room's full
                // height, larger)
                if (showPad) {
                    final int pw = Math.min(padW, area.width() / 2);
                    if (left) pr.set(area.left, area.bottom - padH, area.left + pw, area.bottom);
                    else pr.set(area.right - pw, area.bottom - padH, area.right, area.bottom);
                }
                if (showComp) {
                    if (!showPad) cr.set(area.left, game.bottom + m, area.right, area.bottom - m);
                    else if (left) cr.set(pr.right + m, game.bottom + m, area.right, area.bottom - m);
                    else cr.set(area.left, game.bottom + m, pr.left - m, area.bottom - m);
                }
            }
            if (!showComp && !showPad) fit43(game, area.left, area.top, area.width(), area.height(), true);
        }
        if (cr.height() < 64 * dp || cr.width() < 64 * dp) cr.setEmpty();

        // The Enhanced Map/Party Display: its rooms (the screen less the game and the pad) to CompLayout, which picks by rule - never by
        // device (Tom, 2026-11-25 evening) - the pictures' places and its strip's
        lay = null;
        if (!cr.isEmpty()) {
            final java.util.List<CompLayout.Room> rooms = new java.util.ArrayList<>();
            CompLayout.Room outside = null;
            if (land) {
                rooms.add(room("column", cr));
                if (game.top - area.top >= 40 * dp) outside = new CompLayout.Room("outside", game.left, area.top, game.right, game.top);
            } else if (!phone && showPad) {
                rooms.add(new CompLayout.Room("band", area.left, game.bottom + m, area.right, pr.top - m));
                rooms.add(room("beside", cr));
                rooms.add(new CompLayout.Room("over", pr.left, game.bottom + m, pr.right, pr.top - m));
            } else {
                rooms.add(room("band", cr));
            }
            content.lead = cr.top <= area.top + 1 ? Math.max(10 * dp, cornerPad()) : 10 * dp;
            stripCount();
            lay = CompLayout.choose(rooms.toArray(new CompLayout.Room[0]), outside, dp, content, left, !left, land,
                    land ? new String[] {"top", "bottom"} : new String[] {"bottom"}, land && phone, compView == 2 ? 1 : 0,
                    picMode() == 1, picMode() == 2);
            // (a mode this room can't show - the pictures swapped but only one of them fits, or no room for the map alone:
            // the next one, so the swap button always stays and the cycle goes on - Tom, 2026-11-30, the S2 upright: the
            // swap left one picture and the button with it)
            for (int tries = 0; tries < 2 && picMode() != 0 && (lay == null || (lay.single && !lay.max)); ++tries) {
                prefs.edit().putInt("pic_mode", (picMode() + 1) % 3).apply();
                lay = CompLayout.choose(rooms.toArray(new CompLayout.Room[0]), outside, dp, content, left, !left, land,
                        land ? new String[] {"top", "bottom"} : new String[] {"bottom"}, land && phone,
                        compView == 2 ? 1 : 0, picMode() == 1, picMode() == 2);
            }
            // (the map alone only where it makes the map larger - Tom, 2026-12-01: on the S2 upright it can't grow, so
            // the third press only hid the party; there the button goes from the swap straight back to the first)
            if (lay != null && lay.max) {
                final CompLayout.Result l0 = CompLayout.choose(rooms.toArray(new CompLayout.Room[0]), outside, dp, content,
                        left, !left, land, land ? new String[] {"top", "bottom"} : new String[] {"bottom"}, land && phone,
                        0, false, false);
                float w0 = 0;
                if (l0 != null) for (CompLayout.Pic p : l0.pics) if (p.which == 0) w0 = Math.max(w0, p.w);
                if (l0 != null && lay.pics[0].w < w0 * 1.05f) {
                    prefs.edit().putInt("pic_mode", 0).apply();
                    lay = l0;
                }
            }
            // (a room too small for a picture worth seeing: the Enhanced Map/Party Display starts put away there - once, its own default)
            if (lay != null && lay.scale * CompLayout.SW < 150 * dp && !prefs.contains("comp_" + key) && !compChecked) {
                compChecked = true;
                compOut = false;
                relayout(force);
                return;
            }
            compChecked = true;
            if (lay == null) cr.setEmpty();
        }
        final Rect box = new Rect();
        if (lay != null) box.set((int) Math.floor(lay.x0), (int) Math.floor(lay.y0), (int) Math.ceil(lay.x1), (int) Math.ceil(lay.y1));
        comp.lay = lay;
        // (the menu's button always with the strip's other buttons - Tom, 2026-12-07: it had been sent down to the
        // controls on a phone sideways to make room for the "tap for the party" words, which then weren't shown
        // anyway; the words never take a button's place)
        final boolean menuInStrip = true;
        comp.menuHere = menuInStrip;
        pad.menuHere = lay != null && !menuInStrip;
        pad.btn = btn;
        pad.tray = !land;
        // (its small buttons: sideways at the screen's edge, the keys toward the game; upright the keys at the
        // hand's side, the small buttons inside them)
        pad.sideLeft = land ? left : !left;
        pad.keysLeft = !pad.sideLeft;
        pad.swapHere = cr.isEmpty();
        pad.musicHere = music.available() && lay == null;      // (the strip away: the music button on the pad)
        place(comp, box.left, box.top, box.width(), box.height());
        place(pad, pr.left, pr.top, pr.width(), pr.height());
        comp.invalidate();
        pad.invalidate();

        // The handles: where a swipe is ours. The menu's and the Enhanced Map/Party Display's at the hand's edge, together (Tom,
        // 2026-11-25: the menu's had blended into the game's frame at the other side); with the Enhanced Map/Party Display out
        // the menu is its strip's button.
        final int hw = Math.round(20 * dp), hl = Math.round(96 * dp), hg = Math.round(14 * dp);
        final int edgeX = left ? area.left : area.right - hw;
        hMenu.edge = hComp.edge = left ? Handle.LEFT_EDGE : Handle.RIGHT_EDGE;
        final boolean menuH = !page() && cr.isEmpty(), compH = playing() && cr.isEmpty();
        // (their middle: beside the game; sideways with only the pad in the column, the room above it)
        final int cy;
        if (state == PAGES) cy = area.centerY();
        else if (land && !pr.isEmpty()) cy = (area.top + pr.top) / 2;
        else cy = game.centerY();
        final int n = (menuH ? 1 : 0) + (compH ? 1 : 0), y0 = cy - (n * hl + (n - 1) * hg) / 2;
        if (menuH) place(hMenu, edgeX, y0, hw, hl);
        else place(hMenu, 0, 0, 0, 0);
        if (compH) place(hComp, edgeX, menuH ? y0 + hl + hg : y0, hw, hl);
        else place(hComp, 0, 0, 0, 0);
        hMenu.invalidate();
        hComp.invalidate();
        if (state != PAGES && pr.isEmpty() && !controller) {
            // (where the controls will come out: the hand's side - sideways under the Enhanced Map/Party Display's column, upright
            // the hand's corner; Tom, 2026-11-24: "not centered")
            int bx;
            if (land && !cr.isEmpty()) bx = cr.left + (cr.width() - hl) / 2;
            else if (land) bx = left ? area.left + Math.round(24 * dp) : area.right - hl - Math.round(24 * dp);
            else bx = left ? area.left + Math.round(40 * dp) : area.right - hl - Math.round(40 * dp);
            place(hPad, bx, area.bottom - hw - Math.round(4 * dp), hl, hw);
        } else {
            place(hPad, 0, 0, 0, 0);
        }

        // The front end: the game's place, the Enhanced Map/Party Display's box (view 4: each picture where the app put it)
        final int[] pics = new int[lay == null ? 0 : lay.pics.length * 7];
        for (int i = 0; lay != null && i < lay.pics.length; ++i) {
            final CompLayout.Pic q = lay.pics[i];
            final int px0 = Math.round(q.x), py0 = Math.round(q.y);
            pics[i * 7] = q.which;
            pics[i * 7 + 1] = px0;
            pics[i * 7 + 2] = py0;
            pics[i * 7 + 3] = Math.round(q.x + q.w) - px0;
            pics[i * 7 + 4] = Math.round(q.y + q.h) - py0;
            pics[i * 7 + 5] = q.top;
            pics[i * 7 + 6] = q.rows;
        }
        music.place(area, game, land);
        final boolean noComp = lay == null;
        final int[] v = {game.left, game.top, game.width(), game.height(),
                noComp ? 0 : box.left, noComp ? 0 : box.top, noComp ? 0 : box.width(), noComp ? 0 : box.height(), 4};
        boolean same = sentAny && java.util.Arrays.equals(pics, sentPics);
        for (int i = 0; i < 9 && same; ++i) same = v[i] == sent[i];
        if (same && !force) return;
        System.arraycopy(v, 0, sent, 0, 9);
        sentPics = pics;
        sentAny = true;
        GoldBoxActivity.nativePictures(pics);
        GoldBoxActivity.nativeLayout(v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7], v[8]);
    }

    // ---- Two screens (Tom, 2026-12-04: the AYN Thor, the RG DS, a Retroid with its Dual Screen Add-On)
    //
    // The game on one screen (Display › Game Screen); the other has the menu, and the map, the party and the journal
    // where Display's Screens lines put them (Tom, 2026-12-04 14:02 - each relative to the game: the game's screen,
    // beside the game where there's room, or the other; the party also On a Tap of the map). The front end sends the
    // pictures' pixels (onShellPictures). The other screen's strip: Swap, the Map Markers key, Developer Mode's Jump
    // Here, the menu.

    private Context second;                 // the second screen's context (null: one screen)
    private SecondView secondView;
    private MenuDrawer drawer2;
    private JournalView journal2;
    private PdfView pdf2;
    private EditorView editor2;
    private JumpView jump2;
    private byte[] lastMenu, lastJournal, lastEditor, lastJump;
    private String pdfPath, pdfTitle;
    private final android.graphics.Bitmap[] picture = new android.graphics.Bitmap[2];
    private boolean pictures;               // (the front end has sent them: something to show)
    private volatile boolean roomBeside;    // (the game's screen has room beside the game - 16:9, not 4:3)
    private volatile boolean twoUp;         // (secondView != null, for the front end's thread)
    private final RectF tapAt = new RectF();    // (the map beside the game with the party On a Tap: a tap flips it)
    // (Tom, 2026-12-04: the controller follows the screen last touched - true: the journal / PDF on the other screen has
    // it, its gold outline shown; false: the game)
    private boolean otherFocus;

    /** A controller's keys go to the journal / PDF viewer: it is over the game, or it was tapped last (two screens). */
    boolean viewerKeys() { return secondView == null || journalHere() || otherFocus || markSplit; }

    // (two screens, the Map Markers view - Tom, 2026-12-07: "map on whichever screen it will appear larger", the key on
    // the other: both journal views up, one the map's, one the key's)
    private boolean markSplit;

    private static boolean isMarkers(byte[] t) {
        final String s = new String(t, java.nio.charset.StandardCharsets.UTF_8);
        final int nl = s.indexOf('\n');
        return nl > 0 && s.substring(0, nl).contains("\tMap Markers") && s.contains("\nM\t");
    }

    /** A view's shorter side in inches: how large a square map can be on it. */
    private static float inches(View v) {
        if (v == null || v.getWidth() <= 0 || v.getHeight() <= 0) return 0;
        final android.util.DisplayMetrics m = v.getResources().getDisplayMetrics();
        final float x = m.xdpi > 40 ? m.xdpi : m.densityDpi, y = m.ydpi > 40 ? m.ydpi : m.densityDpi;
        return Math.min(v.getWidth() / x, v.getHeight() / y);
    }

    /** The Map Markers view on both screens put away: each view whole again, closed. */
    private void unsplit() {
        if (!markSplit) return;
        markSplit = false;
        journal1.setPart(0, null);
        journal1.update(new byte[0]);
        if (journal2 != null) {
            journal2.setPart(0, null);
            journal2.update(new byte[0]);
        }
        if (secondView != null) secondView.invalidate();
        act.updateBack();
    }

    /** The journal's text to its view - on two screens the Map Markers view to both. */
    private void journalText(byte[] t) {
        final boolean split = secondView != null && journal2 != null && isMarkers(t);
        if (!split) unsplit();
        if (!split) {
            journal.update(t);
            return;
        }
        final boolean first = inches((View) journal1.getParent()) >= inches(secondView);
        final JournalView.MarkLink link = new JournalView.MarkLink();
        journal1.setPart(first ? 1 : 2, link);
        journal2.setPart(first ? 2 : 1, link);
        // (the key's view first: the map's taps find its entries)
        (first ? journal2 : journal1).update(t);
        (first ? journal1 : journal2).update(t);
        markSplit = true;
        // (closed on either screen - its X, Back, a controller's B: the other half goes with it; the front end may
        // have let the viewer go - the journal on the other screen - and then sends nothing back)
        journal1.closed = this::unsplit;
        journal2.closed = this::unsplit;
        act.updateBack();
        if (secondView != null) secondView.invalidate();
    }

    /** A journal entry / PDF opened: on the other screen the controller stays with the game until it's tapped. */
    private void viewerOpened() {
        otherFocus = false;
        if (secondView != null) secondView.invalidate();
    }

    /** The viewer on the other screen is up (the journal or a PDF). */
    private boolean viewerAway() { return secondView != null && !markSplit && !journalHere() && (journal.isUp() || pdf.isUp()); }

    boolean twoScreens() { return secondView != null; }

    /** The second screen is up: its views are made in its own context (its window, its display). */
    void attachSecond(Context c, FrameLayout parent) {
        detachSecond(null);
        second = c;
        secondView = new SecondView(c);
        twoUp = true;
        otherFocus = false;
        parent.addView(secondView, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        journal2 = new JournalView(c);
        pdf2 = new PdfView(c);
        drawer2 = new MenuDrawer(c);
        editor2 = c instanceof android.app.Activity ? new EditorView((android.app.Activity) c) : new EditorView(act);
        jump2 = new JumpView(c);
        for (View v : new View[] {journal2, pdf2, drawer2, editor2, jump2})
            secondView.addView(v, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT));
        journal2.controller(controller);
        editor2.controller(controller);
        route();
        relayout(true);
    }

    /** The second screen gone (unplugged, folded away, the app closing): everything back on the game's screen. */
    void detachSecond(Context c) {
        if (secondView == null || (c != null && c != second)) return;      // (an older host's, gone after a new one came)
        final SecondView was = secondView;
        secondView = null;
        twoUp = false;
        otherFocus = false;
        final boolean wasSplit = markSplit;
        if (wasSplit) {
            // (the Map Markers view was on both screens: whole on the game's screen now)
            markSplit = false;
            journal1.closed = null;
            journal1.setPart(0, null);
            journal1.update(new byte[0]);
        }
        route();
        if (wasSplit && lastJournal != null) journal.update(lastJournal);
        if (pdf2 != null) pdf2.close();
        if (was.getParent() instanceof ViewGroup) ((ViewGroup) was.getParent()).removeView(was);
        second = null;
        drawer2 = null;
        journal2 = null;
        pdf2 = null;
        editor2 = null;
        jump2 = null;
        GoldBoxActivity.nativeRemote(false);
        relayout(true);
    }

    /** The journal (and a PDF) on the game's screen (true) or the second screen's (false, the default). */
    private boolean journalHere() { return secondView == null || dual(2) == 0; }

    /** The front end's thread: the journal's viewer is on the screen without the game (the game goes on under it). */
    boolean journalAway() { return twoUp && dual(2) == 1; }

    /** The front end's thread: there's room beside the game on its screen. */
    boolean dualRoom() { return twoUp && roomBeside; }

    /**
     * Display's Screens (Tom, 2026-12-04): which 0 the map (0 the game's screen, 1 the other - the default), 1 the party
     * (0 the game's - the default, 1 the other, 2 On a Tap of the map), 2 the journal (0 the game's, 1 the other - the
     * default; 0.36.0's ⇅ choice carried over).
     */
    int dual(int which) {
        if (which == 0) return prefs.getInt("dual_map", 1) == 0 ? 0 : 1;
        if (which == 1) return Math.max(0, Math.min(2, prefs.getInt("dual_party", 0)));
        return prefs.getInt("dual_journal", prefs.getBoolean("dual_journal_here", false) ? 0 : 1) == 0 ? 0 : 1;
    }

    /** A Screens line changed in the menu (the UI thread). */
    void setDual(int which, int v) {
        prefs.edit().putInt(which == 0 ? "dual_map" : which == 1 ? "dual_party" : "dual_journal", v).apply();
        if (which == 2) route();
        else relayout(false);
    }

    /** Where the map and the party show now: 0 beside the game, 1 the other screen, 2 (the party) On a Tap. */
    private int mapWhere() { return dual(0) == 0 && roomBeside ? 0 : 1; }

    private int partyWhere() {
        final int p = dual(1);
        return p == 2 ? 2 : p == 0 && roomBeside ? 0 : 1;
    }

    /** Each view in use where it belongs now: the one leaving closed, the one coming given what it should show. */
    private void route() {
        final boolean two = secondView != null;
        final MenuDrawer d = two ? drawer2 : drawer1;
        if (d != drawer) {
            drawer.update("closed".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            drawer = d;
            if (lastMenu != null) drawer.update(lastMenu);
        }
        final EditorView e = two ? editor2 : editor1;
        if (e != editor) {
            editor.update(new byte[0]);
            editor = e;
            if (lastEditor != null) editor.update(lastEditor);
        }
        final JumpView j = two ? jump2 : jump1;
        if (j != jump) {
            jump.update(new byte[0]);
            jump = j;
            if (lastJump != null) jump.update(lastJump);
        }
        final boolean here = journalHere();
        final JournalView jv = here ? journal1 : journal2;
        if (jv != journal) {
            journal.update(new byte[0]);
            journal = jv;
            if (lastJournal != null) journal.update(lastJournal);
        }
        final PdfView pv = here ? pdf1 : pdf2;
        if (pv != pdf) {
            final boolean open = pdf.isUp();
            pdf.close();
            pdf = pv;
            if (open && pdfPath != null) pdf.open(pdfPath, pdfTitle);
        }
        // (the button that moves the journal: on both screens' viewers while there are two)
        final Runnable mover = two ? this::moveJournal : null;
        journal1.setMover(mover);
        if (journal2 != null) journal2.setMover(mover);
        pdf1.setMover(mover);
        if (pdf2 != null) pdf2.setMover(mover);
        otherFocus = false;         // (a viewer moved or gone: the controller with the game until the viewer is tapped)
        if (secondView != null) secondView.invalidate();
        act.updateBack();
    }

    private void moveJournal() {
        final boolean away = journalHere();
        prefs.edit().putInt("dual_journal", away ? 1 : 0).apply();
        // (moved to the screen without the game while open: the front end lets go of it - the game goes on)
        if (away && (journal.isUp() || pdf.isUp())) GoldBoxActivity.nativeMenu(25, 0, 0);
        route();
    }

    /** A game's PDF (the Journal list's Documents): on the journal's screen. */
    void openPdf(String path, String title, int page) {
        pdfPath = path;
        pdfTitle = title;
        pdf.open(path, title, page);
        viewerOpened();
    }

    // The cluebook's map sharp on the second screen (the comp line's fields 6 - 19: the cluebook picture's file, its part
    // x y w h, turned dark, where in the 208-wide picture x y w h, the arrow's box x y w h): its own pixels drawn over the
    // enlarged picture, the arrow on top - as the front end does on the game's screen (its view 4, PM 0.64.7)
    private String clueKey = "";
    private android.graphics.Bitmap clueBmp, clueArrow;
    private final int[] clueAt = new int[8];

    private void secondClue(String[] f) {
        if (f.length < 20) {
            clueKey = "";
            clueBmp = null;
            clueArrow = null;
            return;
        }
        try {
            for (int i = 0; i < 8; ++i) clueAt[i] = Integer.parseInt(f[12 + i].trim());
        } catch (NumberFormatException e) {
            clueKey = "";
            clueBmp = null;
            return;
        }
        final String key = f[6] + "|" + f[7] + "|" + f[8] + "|" + f[9] + "|" + f[10] + "|" + f[11];
        if (!key.equals(clueKey)) {
            clueKey = key;
            clueBmp = JournalView.mapPicture(new String[] {"M", f[6], f[7], f[8], f[9], f[10], f[11], "0", "-1", "-1", "4"});
        }
        clueArrowFrom();
    }

    /** The arrow's own pixels (its green and its dark edge) out of the map's picture, the rest clear. */
    private void clueArrowFrom() {
        clueArrow = null;
        final android.graphics.Bitmap p = picture[0];
        final int x = clueAt[4], y = clueAt[5], w = clueAt[6], h = clueAt[7];
        if (p == null || clueBmp == null || w <= 0 || h <= 0 || x < 0 || y < 0 || x + w > CompLayout.SW || y + h > CompLayout.SH)
            return;
        final int[] px = new int[w * h];
        p.getPixels(px, 0, w, x, y, w, h);
        for (int i = 0; i < px.length; ++i)
            if (px[i] != 0xFF28FF28 && px[i] != 0xFF004000) px[i] = 0;
        clueArrow = android.graphics.Bitmap.createBitmap(px, w, h, android.graphics.Bitmap.Config.ARGB_8888);
    }

    /** The Map / Party pictures' pixels from the front end (a null `a`: none shown now). */
    void pictures(int[] a, int[] b) {
        if (a == null) {
            pictures = false;
        } else {
            for (int i = 0; i < 2; ++i) {
                final int[] px = i == 0 ? a : b;
                if (px == null || px.length < CompLayout.SW * CompLayout.SH) continue;
                if (picture[i] == null)
                    picture[i] = android.graphics.Bitmap.createBitmap(CompLayout.SW, CompLayout.SH, android.graphics.Bitmap.Config.ARGB_8888);
                picture[i].setPixels(px, 0, CompLayout.SW, 0, 0, CompLayout.SW, CompLayout.SH);
            }
            pictures = true;
            if (clueBmp != null) clueArrowFrom();
        }
        if (secondView != null) secondView.pics.invalidate();
    }

    /** The rows in use of picture `which` (0 the map / battlefield, 1 the party): its legend / members only. */
    private int rowsOf(int which) {
        if (which == 0) return Math.max(1, Math.min(CompLayout.SH, content.mapRows));
        final int n = content.members;
        return Math.max(1, Math.min(CompLayout.SH, n > 0 ? 1 + n * content.pitch : 12));
    }

    /** A picture's height for width w (its rows 1.2 tall, as the game's). */
    private float picH(int which, float w) { return w / CompLayout.SW * rowsOf(which) * 1.2f; }

    /**
     * Swap (Tom, 2026-12-04): the map and the party exchange places wherever they are - on different screens they
     * trade screens (the Screens lines follow), on one they trade places; the party On a Tap: the tap.
     */
    private void dualSwap() {
        final int mw = mapWhere(), pw = partyWhere();
        final SharedPreferences.Editor e = prefs.edit();
        if (pw == 2) e.putBoolean("dual_tap", !prefs.getBoolean("dual_tap", false));
        else if (mw != pw) e.putInt("dual_map", pw).putInt("dual_party", mw);
        else e.putBoolean("dual_swap", !prefs.getBoolean("dual_swap", false));
        e.apply();
        relayout(false);
    }

    /**
     * The game's screen with a second one: the game, and beside it (the hand's side, the game opposite) the pictures
     * Layout puts there when the screen has room; nothing else here - the menu, the strip and the rest are on the
     * second screen. Without a picture beside it the game is centred.
     */
    private void relayoutDual(Rect area, boolean force) {
        place(comp, 0, 0, 0, 0);
        place(pad, 0, 0, 0, 0);
        place(hMenu, 0, 0, 0, 0);
        place(hComp, 0, 0, 0, 0);
        place(hPad, 0, 0, 0, 0);
        comp.lay = null;
        final boolean left = leftHand();
        final int m = Math.round(8 * dp);
        final int gw0 = Math.min(area.width(), area.height() * 4 / 3);
        final int colW0 = area.width() - gw0;
        roomBeside = colW0 >= Math.max(120 * dp, area.width() * 0.12f);
        // (each picture where its Screens line puts it - the game's screen only with room; the party On a Tap in the
        // map's place, the tap choosing which; two in one place in Swap's order)
        final int mw = mapWhere(), pw = partyWhere();
        final boolean tapMode = pw == 2;
        final boolean swap = prefs.getBoolean("dual_swap", false);
        final java.util.List<Integer> b = new java.util.ArrayList<>(), t = new java.util.ArrayList<>();
        final int[] order = swap ? new int[] {1, 0} : new int[] {0, 1};
        for (int q : order) {
            final int where = q == 0 ? mw : pw == 2 ? -1 : pw;
            final int shown = q == 0 && tapMode && prefs.getBoolean("dual_tap", false) ? 1 : q;
            if (where == 0) b.add(shown);
            else if (where == 1) t.add(shown);
        }
        int[] beside = new int[b.size()], there = new int[t.size()];
        for (int i = 0; i < beside.length; ++i) beside[i] = b.get(i);
        for (int i = 0; i < there.length; ++i) there[i] = t.get(i);
        if (!playing()) {
            beside = new int[0];
            there = new int[0];
        }
        final Rect game = new Rect(), col = new Rect();
        if (state == PAGES) {
            game.set(area);
        } else if (beside.length > 0) {
            if (left) {
                fit43(game, area.left + colW0, area.top, gw0, area.height(), false);
                col.set(area.left, area.top, game.left, area.bottom);
            } else {
                fit43(game, area.left, area.top, gw0, area.height(), false);
                col.set(game.right, area.top, area.right, area.bottom);
            }
        } else {
            fit43(game, area.left, area.top, area.width(), area.height(), true);
        }
        // (the pictures beside the game: as wide as the column, stacked, both made smaller together if they're taller)
        final int[] pics = new int[beside.length * 7];
        tapAt.setEmpty();
        if (beside.length > 0) {
            float w = col.width() - 2 * m, total = 0;
            for (int q : beside) total += picH(q, w);
            final float room = col.height() - m * (beside.length + 1);
            if (total > room) {
                w *= room / total;
                total = room;
            }
            float y = col.top + (col.height() - total - m * (beside.length - 1)) / 2f;
            for (int i = 0; i < beside.length; ++i) {
                final float h = picH(beside[i], w);
                final int x0 = Math.round(col.left + (col.width() - w) / 2f), y0 = Math.round(y);
                pics[i * 7] = beside[i];
                pics[i * 7 + 1] = x0;
                pics[i * 7 + 2] = y0;
                pics[i * 7 + 3] = Math.round(col.left + (col.width() + w) / 2f) - x0;
                pics[i * 7 + 4] = Math.round(y + h) - y0;
                pics[i * 7 + 5] = 0;
                pics[i * 7 + 6] = rowsOf(beside[i]);
                if (tapMode) tapAt.set(x0, y0, x0 + pics[i * 7 + 3], y0 + pics[i * 7 + 4]);
                y += h + m;
            }
        }
        secondView.show(there, tapMode && mw == 1);
        GoldBoxActivity.nativeRemote(there.length > 0);
        music.place(area, game, area.width() >= area.height());
        final boolean noComp = col.isEmpty();
        final int[] v = {game.left, game.top, game.width(), game.height(),
                noComp ? 0 : col.left, noComp ? 0 : col.top, noComp ? 0 : col.width(), noComp ? 0 : col.height(), 4};
        boolean same = sentAny && java.util.Arrays.equals(pics, sentPics);
        for (int i = 0; i < 9 && same; ++i) same = v[i] == sent[i];
        if (same && !force) return;
        System.arraycopy(v, 0, sent, 0, 9);
        sentPics = pics;
        sentAny = true;
        GoldBoxActivity.nativePictures(pics);
        GoldBoxActivity.nativeLayout(v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7], v[8]);
    }

    /** The second screen: its pictures and strip, and over them the menu, the journal and the rest when they're up. */
    final class SecondView extends FrameLayout {
        final SecondPics pics;

        SecondView(Context c) {
            super(c);
            setBackgroundColor(NAVY);
            pics = new SecondPics(c);
            addView(pics, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT));
        }

        void show(int[] which, boolean tap) {
            pics.which = which;
            pics.tap = tap;
            pics.invalidate();
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent e) {
            // (a touch on the journal / PDF here gives it the controller - Tom, 2026-12-04)
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                final boolean f = viewerAway();
                if (f != otherFocus) {
                    otherFocus = f;
                    invalidate();
                }
            }
            return super.dispatchTouchEvent(e);
        }

        @Override
        protected void dispatchDraw(Canvas c) {
            super.dispatchDraw(c);
            if (otherFocus && viewerAway()) {
                // (the controller's here: a thin gold outline round the viewer)
                final float w = 3 * getResources().getDisplayMetrics().density;
                final Paint p = paint(GOLD);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(w);
                c.drawRect(w / 2, w / 2, getWidth() - w / 2, getHeight() - w / 2, p);
            }
        }
    }

    /** The second screen's pictures (as large as they fit, side by side or stacked) and its strip at the hand's side. */
    final class SecondPics extends View {
        int[] which = new int[0];
        boolean tap;
        private final float sdp;
        private final RectF[] at = {new RectF(), new RectF()};
        private final Paint pix = new Paint();

        final FieldTouch ft;

        SecondPics(Context c) {
            super(c);
            sdp = c.getResources().getDisplayMetrics().density;
            setContentDescription("Map / Party on the second screen");
            ft = new FieldTouch(this, sdp) {
                @Override
                boolean locate() {
                    if (!battle.on || state == PAGES || !playing() || !pictures) return false;
                    place();
                    for (int i = 0; i < which.length && i < 2; ++i)
                        if (which[i] == 0) {
                            r.set(at[i]);
                            top = 0;
                            rows = rowsOf(0);
                            return true;
                        }
                    return false;
                }

                @Override
                boolean onButton(float x, float y) {
                    final int[] k = kinds();
                    for (int i = 0; i < k.length; ++i)
                        if (Math.hypot(x - bx(), y - by(i, k.length)) < r() + 10 * sdp) return true;
                    return false;
                }

                @Override
                void miss() {
                    // (one picture, Party on a Tap: a tap on it flips the map and the party)
                    if (tap && which.length == 1) {
                        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                        dualSwap();
                    }
                }
            };
        }

        private float r() { return 18 * sdp; }

        /** The strip's buttons: Swap, the key (the map has one), Jump Here (Developer Mode), the menu. */
        private int[] kinds() {
            final java.util.List<Integer> k = new java.util.ArrayList<>();
            if (playing()) {
                k.add(3);
                if (content.key) k.add(4);
                if (battle.on) {
                    k.add(8);
                    k.add(9);
                }
                if (devOn) k.add(5);
                if (music.available()) k.add(7);
            }
            k.add(2);
            final int[] out = new int[k.size()];
            for (int i = 0; i < out.length; ++i) out[i] = k.get(i);
            return out;
        }

        private float stripW() { return 2 * r() + 20 * sdp; }

        private boolean stripLeft() { return leftHand(); }

        private float bx() { return stripLeft() ? stripW() / 2 : getWidth() - stripW() / 2; }

        private float by(int i, int n) {
            final float step = 2 * r() + 16 * sdp;
            return getHeight() / 2f - (n - 1) * step / 2f + i * step;
        }

        /** Where each picture goes: the room left of the strip, both side by side or stacked - whichever is larger. */
        private void place() {
            final float m = 10 * sdp;
            final float x0 = (stripLeft() ? stripW() : 0) + m, x1 = (stripLeft() ? getWidth() : getWidth() - stripW()) - m;
            final float y0 = m, y1 = getHeight() - m;
            final float W = x1 - x0, H = y1 - y0;
            if (which.length == 1) {
                float w = W, h = picH(which[0], w);
                if (h > H) {
                    w *= H / h;
                    h = H;
                }
                at[0].set(x0 + (W - w) / 2, y0 + (H - h) / 2, x0 + (W + w) / 2, y0 + (H + h) / 2);
            } else if (which.length == 2) {
                // (side by side: each half the width; stacked: each the whole width - the larger wins)
                float sw = (W - m) / 2, sh = Math.max(picH(which[0], sw), picH(which[1], sw));
                if (sh > H) {
                    sw *= H / sh;
                    sh = H;
                }
                float tw = W, th = picH(which[0], tw) + picH(which[1], tw) + m;
                if (th > H) {
                    tw *= (H - m) / (th - m);
                    th = H;
                }
                if (sw >= tw) {
                    final float left0 = x0 + (W - 2 * sw - m) / 2;
                    for (int i = 0; i < 2; ++i) {
                        final float h = picH(which[i], sw), l = left0 + i * (sw + m), t = y0 + (H - sh) / 2;
                        at[i].set(l, t, l + sw, t + h);
                    }
                } else {
                    float t = y0 + (H - th) / 2;
                    for (int i = 0; i < 2; ++i) {
                        final float h = picH(which[i], tw);
                        at[i].set(x0 + (W - tw) / 2, t, x0 + (W + tw) / 2, t + h);
                        t += h + m;
                    }
                }
            }
        }

        @Override
        protected void onDraw(Canvas c) {
            if (state == PAGES || !playing()) {
                final Paint t = paint(GOLD);
                t.setTextSize(22 * sdp);
                t.setTextAlign(Paint.Align.CENTER);
                c.drawText("Gold Box Game Engine", (stripLeft() ? getWidth() + stripW() : getWidth() - stripW()) / 2f,
                        getHeight() / 2f, t);
            } else if (pictures) {
                place();
                for (int i = 0; i < which.length && i < 2; ++i) {
                    final android.graphics.Bitmap b = picture[which[i]];
                    if (b == null) continue;
                    // (crisp pixels when it's made much larger; smoothed when it's about its own size)
                    pix.setFilterBitmap(at[i].width() < CompLayout.SW * 2);
                    final Rect src = new Rect(0, 0, CompLayout.SW, rowsOf(which[i]));
                    c.drawBitmap(b, src, at[i], pix);
                    // (a cluebook map shown larger than it is drawn: the book's own pixels over it, the arrow on top)
                    if (which[i] == 0 && clueBmp != null && at[i].width() > CompLayout.SW
                            && clueAt[1] + clueAt[3] <= rowsOf(0)) {
                        final float sx = at[i].width() / CompLayout.SW, sy = at[i].height() / rowsOf(0);
                        final RectF d = new RectF(at[i].left + clueAt[0] * sx, at[i].top + clueAt[1] * sy,
                                at[i].left + (clueAt[0] + clueAt[2]) * sx, at[i].top + (clueAt[1] + clueAt[3]) * sy);
                        pix.setFilterBitmap(true);
                        c.drawBitmap(clueBmp, null, d, pix);
                        if (clueArrow != null) {
                            pix.setFilterBitmap(false);
                            final RectF ad = new RectF(at[i].left + clueAt[4] * sx, at[i].top + clueAt[5] * sy,
                                    at[i].left + (clueAt[4] + clueAt[6]) * sx, at[i].top + (clueAt[5] + clueAt[7]) * sy);
                            c.drawBitmap(clueArrow, null, ad, pix);
                        }
                    }
                }
                if (tap && which.length == 1) {
                    final Paint t = paint(GOLD);
                    t.setTextSize(13 * sdp);
                    t.setTextAlign(Paint.Align.CENTER);
                    final String words = which[0] == 0 ? "Tap for the Party" : "Tap for the Map";
                    final float tw = t.measureText(words) + 20 * sdp;
                    final float cx = at[0].centerX(), cy = Math.min(at[0].bottom, getHeight() - 10 * sdp) - 18 * sdp;
                    final RectF bg = new RectF(cx - tw / 2, cy - 14 * sdp, cx + tw / 2, cy + 10 * sdp);
                    c.drawRoundRect(bg, 12 * sdp, 12 * sdp, paint(0xD90B1024));
                    c.drawText(words, cx, cy + 3 * sdp, t);
                }
            }
            final int[] k = kinds();
            for (int i = 0; i < k.length; ++i) drawRound(c, bx(), by(i, k.length), r(), k[i], false);
            ft.draw(c);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (ft.touch(e)) return true;
            if (e.getActionMasked() != MotionEvent.ACTION_UP) return true;
            final float x = e.getX(), y = e.getY();
            final int[] k = kinds();
            for (int i = 0; i < k.length; ++i) {
                if (Math.hypot(x - bx(), y - by(i, k.length)) >= r() + 10 * sdp) continue;
                performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                if (k[i] == 3) dualSwap();
                else if (k[i] == 7) music.toggle();
                else if (k[i] == 8) ft.zoomIn();
                else if (k[i] == 9) ft.zoomOut();
                else if (k[i] == 4) GoldBoxActivity.nativeMenu(CompView.OP_KEY, 0, 0);
                else if (k[i] == 5) GoldBoxActivity.nativeMenu(24, 0, 0);
                else buttonTap(START);
                return true;
            }
            // (one picture, Party on a Tap: a tap on it flips the map and the party)
            if (tap && which.length == 1 && at[0].contains(x, y)) {
                performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                dualSwap();
            }
            return true;
        }
    }

    private static CompLayout.Room room(String name, Rect r) { return new CompLayout.Room(name, r.left, r.top, r.right, r.bottom); }

    /** The largest 4:3 in w x h at (x, y): at the left and middle, or centred. */
    private static void fit43(Rect r, int x, int y, int w, int h, boolean centre) {
        int gw = w, gh = w * 3 / 4;
        if (gh > h) {
            gh = h;
            gw = h * 4 / 3;
        }
        final int ox = centre ? x + (w - gw) / 2 : x, oy = y + (h - gh) / 2;
        r.set(ox, oy, ox + gw, oy + gh);
    }

    private void buttonTap(int b) {
        GoldBoxActivity.nativeButton(b, true);
        GoldBoxActivity.nativeButton(b, false);
    }

    private static Paint paint(int colour) {
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(colour);
        return p;
    }

    /** A pin, subdued: pinned - a gold pin in a faint ring; unpinned - a muted pin, struck through. */
    private void drawPin(Canvas c, float cx, float cy, float r, boolean pinned) {
        final Paint ring = paint(pinned ? 0x40E8B840 : 0x33465C96);
        c.drawCircle(cx, cy, r, ring);
        final Paint ink = paint(pinned ? GOLD : MUTED);
        ink.setStyle(Paint.Style.STROKE);
        ink.setStrokeWidth(1.6f * dp);
        ink.setStrokeCap(Paint.Cap.ROUND);
        ink.setStrokeJoin(Paint.Join.ROUND);
        final float u = r / 12f;
        final Path p = new Path();
        p.moveTo(cx - 3 * u, cy - 7 * u);
        p.lineTo(cx + 3 * u, cy - 7 * u);
        p.lineTo(cx + 2 * u, cy - 1.5f * u);
        p.lineTo(cx + 5.5f * u, cy + 2 * u);
        p.lineTo(cx - 5.5f * u, cy + 2 * u);
        p.lineTo(cx - 2 * u, cy - 1.5f * u);
        p.close();
        c.drawPath(p, ink);
        c.drawLine(cx, cy + 2 * u, cx, cy + 8 * u, ink);
        if (!pinned) c.drawLine(cx - 7 * u, cy - 7 * u, cx + 7 * u, cy + 7 * u, ink);
    }

    /** A small round button's glyph: the swap arrows (0), down - put away (1), the menu (2, gold), the key (4, gold star). */
    private void drawRound(Canvas c, float cx, float cy, float r, int kind, boolean down) {
        c.drawCircle(cx, cy, r, paint(kind == 5 ? 0xFFD21F1F : down ? 0xFF3A4680 : 0x33465C96));
        if (kind == 5) {
            // (Developer Mode's Jump Here: a crosshair, white on red)
            final Paint w = paint(0xFFFFFFFF);
            w.setStyle(Paint.Style.STROKE);
            w.setStrokeWidth(1.6f * dp);
            final float u = r / 10f;
            c.drawCircle(cx, cy, 5 * u, w);
            c.drawLine(cx, cy - 8.5f * u, cx, cy - 3 * u, w);
            c.drawLine(cx, cy + 3 * u, cx, cy + 8.5f * u, w);
            c.drawLine(cx - 8.5f * u, cy, cx - 3 * u, cy, w);
            c.drawLine(cx + 3 * u, cy, cx + 8.5f * u, cy, w);
            return;
        }
        if (kind == 7) {
            // (the GBC music: a gold rim, a note in it - filled gold while its panel is up)
            final boolean up = music.isUp();
            if (up) c.drawCircle(cx, cy, r, paint(GOLD));
            final Paint rim = paint(GOLD);
            rim.setStyle(Paint.Style.STROKE);
            rim.setStrokeWidth(1.2f * dp);
            c.drawCircle(cx, cy, r, rim);
            final Paint ink = paint(up ? NAVY : GOLD);
            final float u = r / 10f;
            c.drawCircle(cx - 3.5f * u, cy + 3.5f * u, 2.4f * u, ink);
            c.drawCircle(cx + 3.5f * u, cy + 2 * u, 2.4f * u, ink);
            final Paint stem = paint(up ? NAVY : GOLD);
            stem.setStyle(Paint.Style.STROKE);
            stem.setStrokeWidth(1.6f * dp);
            stem.setStrokeJoin(Paint.Join.ROUND);
            final Path n = new Path();
            n.moveTo(cx - 1.3f * u, cy + 3.5f * u);
            n.lineTo(cx - 1.3f * u, cy - 5 * u);
            n.lineTo(cx + 5.8f * u, cy - 6.5f * u);
            n.lineTo(cx + 5.8f * u, cy + 2 * u);
            c.drawPath(n, stem);
            return;
        }
        if (kind == 8 || kind == 9) {
            // (the battle map's zoom in / out: + and -, dimmed at its last level)
            final boolean can = kind == 8 ? battle.zoom < 2 : battle.zoom > 0;
            final Paint z = paint(can ? CREAM : 0x66F0E6C8);
            z.setStyle(Paint.Style.STROKE);
            z.setStrokeWidth(2f * dp);
            z.setStrokeCap(Paint.Cap.ROUND);
            final float u = r / 10f;
            c.drawLine(cx - 5.5f * u, cy, cx + 5.5f * u, cy, z);
            if (kind == 8) c.drawLine(cx, cy - 5.5f * u, cx, cy + 5.5f * u, z);
            return;
        }
        if (kind == 2 || kind == 4) {
            final Paint rim = paint(GOLD);
            rim.setStyle(Paint.Style.STROKE);
            rim.setStrokeWidth(1.2f * dp);
            c.drawCircle(cx, cy, r, rim);
        }
        final Paint ink = paint(kind == 2 || kind == 4 ? GOLD : CREAM);
        ink.setStyle(Paint.Style.STROKE);
        ink.setStrokeWidth(1.8f * dp);
        ink.setStrokeCap(Paint.Cap.ROUND);
        ink.setStrokeJoin(Paint.Join.ROUND);
        final float u = r / 10f;
        final Path p = new Path();
        if (kind == 0) {
            // (swap sides: an arrow each way)
            p.moveTo(cx - 6 * u, cy - 2.5f * u);
            p.lineTo(cx + 6 * u, cy - 2.5f * u);
            p.moveTo(cx + 3.5f * u, cy - 5 * u);
            p.lineTo(cx + 6 * u, cy - 2.5f * u);
            p.lineTo(cx + 3.5f * u, cy);
            p.moveTo(cx + 6 * u, cy + 2.5f * u);
            p.lineTo(cx - 6 * u, cy + 2.5f * u);
            p.moveTo(cx - 3.5f * u, cy);
            p.lineTo(cx - 6 * u, cy + 2.5f * u);
            p.lineTo(cx - 3.5f * u, cy + 5 * u);
        } else if (kind == 3) {
            // (swap the map and the party: two boxes, an arrow each way between them)
            final Paint box = paint(CREAM);
            box.setStyle(Paint.Style.STROKE);
            box.setStrokeWidth(1.4f * dp);
            c.drawRect(cx - 6.5f * u, cy - 5.5f * u, cx - 1.5f * u, cy - 0.5f * u, box);
            c.drawRect(cx + 1.5f * u, cy + 0.5f * u, cx + 6.5f * u, cy + 5.5f * u, box);
            p.moveTo(cx + 1.5f * u, cy - 4 * u);
            p.quadTo(cx + 4 * u, cy - 4 * u, cx + 4 * u, cy - 1.5f * u);
            p.moveTo(cx + 2.5f * u, cy - 2.8f * u);
            p.lineTo(cx + 4 * u, cy - 1.5f * u);
            p.lineTo(cx + 5.5f * u, cy - 2.8f * u);
            p.moveTo(cx - 1.5f * u, cy + 4 * u);
            p.quadTo(cx - 4 * u, cy + 4 * u, cx - 4 * u, cy + 1.5f * u);
            p.moveTo(cx - 2.5f * u, cy + 2.8f * u);
            p.lineTo(cx - 4 * u, cy + 1.5f * u);
            p.lineTo(cx - 5.5f * u, cy + 2.8f * u);
        } else if (kind == 4) {
            // (the map's key, the cluebook's legend: a star in the circle - Tom, 2026-11-29)
            for (int i = 0; i < 10; ++i) {
                final double a = -Math.PI / 2 + i * Math.PI / 5;
                final float rad = (i % 2 == 0 ? 6.5f : 2.7f) * u;
                final float px = cx + (float) Math.cos(a) * rad, py = cy + 0.4f * u + (float) Math.sin(a) * rad;
                if (i == 0) p.moveTo(px, py);
                else p.lineTo(px, py);
            }
            p.close();
        } else if (kind == 6) {
            // (Layout - Tom, 2026-12-04: where the map and the party go - a wide box over two small ones)
            final Paint box = paint(CREAM);
            box.setStyle(Paint.Style.STROKE);
            box.setStrokeWidth(1.4f * dp);
            c.drawRect(cx - 6 * u, cy - 6 * u, cx + 6 * u, cy - 1 * u, box);
            c.drawRect(cx - 6 * u, cy + 1 * u, cx - 1 * u, cy + 6 * u, box);
            c.drawRect(cx + 1 * u, cy + 1 * u, cx + 6 * u, cy + 6 * u, box);
            return;
        } else if (kind == 2) {
            // (the menu: three lines)
            for (int i = -1; i <= 1; ++i) {
                p.moveTo(cx - 5.5f * u, cy + i * 3.5f * u);
                p.lineTo(cx + 5.5f * u, cy + i * 3.5f * u);
            }
        } else {
            // (put away: down)
            p.moveTo(cx - 5 * u, cy - 2 * u);
            p.lineTo(cx, cy + 3 * u);
            p.lineTo(cx + 5 * u, cy - 2 * u);
        }
        c.drawPath(p, ink);
    }

    // ---- The views

    /** The whole screen over SDL's: a touch nobody here takes is the game's. */
    final class Root extends FrameLayout {
        Root(Context c) { super(c); }

        @Override
        protected void onSizeChanged(int w, int h, int ow, int oh) {
            super.onSizeChanged(w, h, ow, oh);
            post(() -> relayout(false));
        }

        /** A navigation bar shown or hidden (the Thor's): everything laid out inside it again. */
        @Override
        public android.view.WindowInsets onApplyWindowInsets(android.view.WindowInsets in) {
            post(() -> {
                relayout(false);
                chooser.insetsChanged();
            });
            return super.onApplyWindowInsets(in);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent e) {
            if (secondView != null) {
                // (two screens: a touch here gives the controller back to the game; the map beside the game with the
                // party On a Tap - a tap flips it)
                if (e.getActionMasked() == MotionEvent.ACTION_DOWN && otherFocus) {
                    otherFocus = false;
                    secondView.invalidate();
                }
                if (!tapAt.isEmpty() && tapAt.contains(e.getX(), e.getY()) && !drawer.isOpen() && !page()
                        && !notice.isUp() && !journal.isUp() && !pdf.isUp()) {
                    if (e.getActionMasked() == MotionEvent.ACTION_UP) {
                        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                        dualSwap();
                    }
                    return true;
                }
            }
            // (the music panel up: a touch outside it, and not on a music button, closes it - that touch only)
            if (music.isUp() && e.getActionMasked() == MotionEvent.ACTION_DOWN && !inside(music, (int) e.getX(), (int) e.getY())
                    && !inside(comp, (int) e.getX(), (int) e.getY()) && !inside(pad, (int) e.getX(), (int) e.getY())) {
                music.hide();
                return true;
            }
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN && !drawer.isOpen() && !page() && !notice.isUp()) {
                controller(false);
                // (a touch on the game puts away what isn't pinned)
                final int x = (int) e.getX(), y = (int) e.getY();
                if (!inside(pad, x, y) && !inside(comp, x, y) && !inside(hMenu, x, y) && !inside(hComp, x, y)
                        && !inside(hPad, x, y)) {
                    boolean changed = false;
                    if (padOut && !padPin && pad.getVisibility() == VISIBLE) { padOut = false; changed = true; }
                    if (compOut && !compPin && comp.getVisibility() == VISIBLE) { compOut = false; changed = true; }
                    if (changed) {
                        relayout(false);
                        return true;        // (this touch only put them away)
                    }
                }
            }
            return super.dispatchTouchEvent(e);
        }
    }

    private static boolean inside(View v, int x, int y) {
        return v.getVisibility() == View.VISIBLE && x >= v.getLeft() && x < v.getRight() && y >= v.getTop()
                && y < v.getBottom();
    }

    /** A handle on an edge: a tap or a swipe inwards brings its panel out. */
    final class Handle extends View {
        static final int LEFT_EDGE = 0, RIGHT_EDGE = 1, BOTTOM_EDGE = 2;
        int edge;
        final String label;
        float downX, downY;

        Handle(Context c, int edge, String label) {
            super(c);
            this.edge = edge;
            this.label = label;
            setContentDescription(label.equals("MENU") ? "Open the menu" : label.equals("MAP / PARTY") ? "Open the map and party"
                    : "Open the controls");
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            super.onLayout(changed, l, t, r, b);
            if (Build.VERSION.SDK_INT >= 29) setSystemGestureExclusionRects(Collections.singletonList(new Rect(0, 0, r - l, b - t)));
        }

        @Override
        protected void onDraw(Canvas c) {
            // (the app's navy with a gold edge and gold words: plain against any of the games' frames - Tom,
            // 2026-11-25: the see-through gold had blended into them)
            final float w = getWidth(), h = getHeight(), r = Math.min(w, h) / 2, sw = 1.5f * dp;
            final RectF box = edge == LEFT_EDGE ? new RectF(-r, sw / 2, w - sw / 2, h - sw / 2)
                    : edge == RIGHT_EDGE ? new RectF(sw / 2, sw / 2, w + r, h - sw / 2)
                    : new RectF(sw / 2, sw / 2, w - sw / 2, h + r);
            c.drawRoundRect(box, r, r, paint(0xF20B1024));
            final Paint rim = paint(GOLD);
            rim.setStyle(Paint.Style.STROKE);
            rim.setStrokeWidth(sw);
            c.drawRoundRect(box, r, r, rim);
            final Paint t = paint(GOLD);
            t.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            t.setTextSize(9 * dp);
            t.setLetterSpacing(0.08f);
            t.setTextAlign(Paint.Align.CENTER);
            c.save();
            c.translate(w / 2, h / 2);
            if (edge == LEFT_EDGE) c.rotate(-90);
            if (edge == RIGHT_EDGE) c.rotate(90);
            c.drawText(label, 0, 3.2f * dp, t);
            c.restore();
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = e.getRawX();
                    downY = e.getRawY();
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    final float dx = e.getRawX() - downX, dy = e.getRawY() - downY;
                    final boolean in = edge == LEFT_EDGE ? dx > 24 * dp : edge == RIGHT_EDGE ? dx < -24 * dp : dy < -24 * dp;
                    if (in) {
                        open();
                        downX = Float.NaN;
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                    if (!Float.isNaN(downX)) open();
                    return true;
                default:
                    return true;
            }
        }

        void open() {
            performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            if (label.equals("MENU")) buttonTap(START);
            else if (label.equals("MAP / PARTY")) setCompOut(true);
            else setPadOut(true);
        }
    }

    /**
     * Over the Enhanced Map/Party Display's pictures (the front end draws them under this, in the room left of its strip). Its
     * strip at the outer edge: the pin (subdued), the swap arrow (Tom: "a left/right arrow ... would swap the
     * controls / companion area to the opposite side"), and on a phone held sideways the map / party words
     * turned along it; on a tablet those words stand above the picture. A tap on the picture flips the map and
     * the party (one shown); a sideways swipe puts it away (unpinned).
     */
    /** The fighter whose card is up on the battle map (-1 none) - one card, on whichever screen shows the map. */
    int battleCard = -1;

    /**
     * The battle map's touches (Tom, 2026-12-05): pinch to zoom, drag to pan, double-tap the next zoom, a tap on a
     * fighter its card (a tap elsewhere puts it away, or - Party on a Tap - flips to the party), the gold Follow the
     * Action pill. The map beside the game (CompView) and on the second screen (SecondPics) alike.
     */
    abstract class FieldTouch {
        static final int OP_ZOOM = 31, OP_PAN = 32, OP_FOLLOW = 33;     // (the front end's kOpBattle*)
        final View v;
        final float d;
        final RectF r = new RectF();     // the battlefield's picture in the view (set by locate)
        int top, rows;
        boolean onField, pinching, panning;
        float downX, downY, lastX, lastY, pinchStart, tapX, tapY, lastTapX, lastTapY;
        long lastTap;
        private final Runnable single = this::tapped;

        FieldTouch(View v, float density) {
            this.v = v;
            this.d = density;
        }

        /** The battlefield's picture shown here: r, top, rows set - false: none. */
        abstract boolean locate();

        /** A strip button there (it wins). */
        abstract boolean onButton(float x, float y);

        /** A tap on no fighter with no card up. */
        abstract void miss();

        private RectF box(int k) {
            final int[] b = battle.boxes.get(k);
            final float sx = r.width() / CompLayout.SW, sy = r.height() / Math.max(1, rows);
            return new RectF(r.left + b[1] * sx, r.top + (b[2] - top) * sy, r.left + (b[1] + b[3]) * sx,
                    r.top + (b[2] + b[4] - top) * sy);
        }

        private RectF follow() {
            if (battle.follow || !battle.pannable || !locate()) return null;
            final float h = 30 * d, w = Math.min(r.width() - 12 * d, 150 * d);
            return new RectF(r.left + 6 * d, r.bottom - 6 * d - h, r.left + 6 * d + w, r.bottom - 6 * d);
        }

        private void refresh() {
            comp.invalidate();
            if (secondView != null) secondView.pics.invalidate();
        }

        private void tapped() {
            if (!locate()) return;
            for (int k = 0; k < battle.boxes.size(); ++k) {
                final RectF b = box(k);
                b.inset(-4 * d, -4 * d);
                if (b.contains(tapX, tapY)) {
                    final int i = battle.boxes.get(k)[0];
                    battleCard = battleCard == i ? -1 : i;
                    v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    refresh();
                    return;
                }
            }
            if (battleCard >= 0) {
                battleCard = -1;
                refresh();
                return;
            }
            miss();
        }

        private float spread(MotionEvent e) {
            return e.getPointerCount() < 2 ? 0 : (float) Math.hypot(e.getX(0) - e.getX(1), e.getY(0) - e.getY(1));
        }

        private void zoom(int step) {
            if (battle.zoom + step < 0 || battle.zoom + step > 2) return;
            battle.zoom += step;
            GoldBoxActivity.nativeMenu(OP_ZOOM, step, 0);
            refresh();
        }

        /** True: the touch was the battlefield's. */
        boolean touch(MotionEvent e) {
            final int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) {
                onField = pinching = panning = false;
                if (!locate() || !r.contains(e.getX(), e.getY()) || onButton(e.getX(), e.getY())) return false;
                onField = true;
                downX = lastX = e.getX();
                downY = lastY = e.getY();
                return true;
            }
            if (!onField) return false;
            switch (a) {
                case MotionEvent.ACTION_POINTER_DOWN:
                    pinching = true;
                    pinchStart = spread(e);
                    v.removeCallbacks(single);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (pinching) {
                        final float s = spread(e);
                        if (pinchStart > 0 && s > 0) {
                            if (s / pinchStart > 1.35f && battle.zoom < 2) {
                                zoom(1);
                                pinchStart = s;
                            } else if (s / pinchStart < 0.74f && battle.zoom > 0) {
                                zoom(-1);
                                pinchStart = s;
                            }
                        }
                        return true;
                    }
                    if (!panning && Math.hypot(e.getX() - downX, e.getY() - downY) > 8 * d && battle.pannable) {
                        panning = true;
                        lastX = e.getX();
                        lastY = e.getY();
                    }
                    if (panning && locate() && rows > 0) {
                        final float dx = (e.getX() - lastX) * CompLayout.SW / r.width(), dy = (e.getY() - lastY) * rows / r.height();
                        lastX = e.getX();
                        lastY = e.getY();
                        GoldBoxActivity.nativeMenu(OP_PAN, Math.round(dx * 100), Math.round(dy * 100));
                    }
                    return true;
                case MotionEvent.ACTION_UP: {
                    onField = false;
                    if (pinching || panning || Math.hypot(e.getX() - downX, e.getY() - downY) > 8 * d) return true;
                    final RectF fo = follow();
                    if (fo != null && fo.contains(e.getX(), e.getY())) {
                        v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                        GoldBoxActivity.nativeMenu(OP_FOLLOW, 0, 0);
                        return true;
                    }
                    final long now = android.os.SystemClock.uptimeMillis();
                    if (now - lastTap < 300 && Math.hypot(e.getX() - lastTapX, e.getY() - lastTapY) < 40 * d) {
                        // (a double tap: the next zoom - round the three)
                        v.removeCallbacks(single);
                        lastTap = 0;
                        v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                        GoldBoxActivity.nativeMenu(OP_ZOOM, 0, 0);
                        battle.zoom = (battle.zoom + 1) % 3;
                        refresh();
                        return true;
                    }
                    lastTap = now;
                    lastTapX = tapX = e.getX();
                    lastTapY = tapY = e.getY();
                    v.postDelayed(single, 300);
                    return true;
                }
                case MotionEvent.ACTION_CANCEL:
                    onField = false;
                    return true;
                default:
                    return true;
            }
        }

        /** The Follow the Action pill and the card, over the battlefield. */
        void draw(Canvas c) {
            final RectF fo = follow();
            if (fo != null) {
                c.drawRoundRect(fo, fo.height() / 2, fo.height() / 2, paint(0xD90B1024));
                final Paint e = paint(GOLD);
                e.setStyle(Paint.Style.STROKE);
                e.setStrokeWidth(1.2f * d);
                c.drawRoundRect(fo, fo.height() / 2, fo.height() / 2, e);
                final float ccx = fo.left + 15 * d, ccy = fo.centerY();
                c.drawCircle(ccx, ccy, 5 * d, e);
                c.drawCircle(ccx, ccy, 1.8f * d, paint(GOLD));
                final Paint t = paint(GOLD);
                t.setTextSize(12 * d);
                String words = "Follow the Action";
                while (words.length() > 1 && t.measureText(words) > fo.width() - 32 * d) words = words.substring(0, words.length() - 1);
                c.drawText(words, fo.left + 26 * d, ccy + 4 * d, t);
            }
            if (battleCard < 0 || !locate()) return;
            int k = -1;
            for (int j = 0; j < battle.boxes.size(); ++j) if (battle.boxes.get(j)[0] == battleCard) k = j;
            if (k < 0) return;
            final int[] b = battle.boxes.get(k);
            final String[] w = battle.words.get(k);
            final int side = b[5] == 2 ? 0xFFD2362F : b[5] == 1 ? 0xFF3B7BE0 : 0xFF2FA65A;
            final float pad = 12 * d, cw = Math.min(r.width() - 12 * d, 300 * d);
            final Paint label = paint(MUTED), value = paint(CREAM), title = paint(CREAM), gold = paint(GOLD);
            label.setTextSize(11 * d);
            value.setTextSize(14 * d);
            gold.setTextSize(14 * d);
            title.setTextSize(17 * d);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            final float ch = pad * 2 + 22 * d + 2 * (14 * d + 20 * d) + 6 * d;
            final RectF box = new RectF(r.left + (r.width() - cw) / 2, r.top + 6 * d, r.left + (r.width() + cw) / 2, r.top + 6 * d + ch);
            c.drawRoundRect(box, 12 * d, 12 * d, paint(SURFACE));
            final Paint edge = paint(side);
            edge.setStyle(Paint.Style.STROKE);
            edge.setStrokeWidth(1.5f * d);
            c.drawRoundRect(box, 12 * d, 12 * d, edge);
            float y = box.top + pad + 16 * d;
            final String chip = b[5] == 2 ? "Foe" : b[5] == 1 ? "Ally" : "Party";
            final Paint cp = paint(side);
            cp.setTextSize(11 * d);
            final float chipW = cp.measureText(chip) + 14 * d;
            String name = w[0];
            final float room = cw - 2 * pad - chipW - 8 * d;
            while (name.length() > 1 && title.measureText(name) > room) name = name.substring(0, name.length() - 1);
            c.drawText(name, box.left + pad, y, title);
            final float cx = box.left + pad + title.measureText(name) + 8 * d;
            final Paint chipEdge = paint(side);
            chipEdge.setStyle(Paint.Style.STROKE);
            chipEdge.setStrokeWidth(1 * d);
            c.drawRoundRect(new RectF(cx, y - 13 * d, cx + chipW, y + 3 * d), 8 * d, 8 * d, chipEdge);
            c.drawText(chip, cx + 7 * d, y - 1 * d, cp);
            final float colW = (cw - 2 * pad) / 2;
            final String[][] cells = {{"Hit Points", b[6] + " / " + b[7]}, {"Armor Class", w[1]},
                    {"Weapon", w[2].isEmpty() ? "None" : w[2]}, {"Condition", w[3]}};
            y += 10 * d;
            for (int i = 0; i < 4; ++i) {
                final float x = box.left + pad + (i % 2) * colW, yy = y + (i / 2) * (34 * d);
                c.drawText(cells[i][0], x, yy + 11 * d, label);
                String val = cells[i][1];
                final Paint vp = i == 3 && !cells[i][1].equals("Okay") ? gold : value;
                while (val.length() > 1 && vp.measureText(val) > colW - 6 * d) val = val.substring(0, val.length() - 1);
                c.drawText(val, x, yy + 28 * d, vp);
            }
        }

        void zoomIn() { zoom(1); }

        void zoomOut() { zoom(-1); }
    }

    final class CompView extends View {
        static final int OP_KEY = 20;       // (the front end's kOpKey)
        CompLayout.Result lay;
        boolean menuHere = true;
        float downX, downY;
        boolean moved;
        // The battle map's touches (Tom, 2026-12-05) - the same on the second screen (FieldTouch)
        final FieldTouch ft;

        CompView(Context c) {
            super(c);
            setContentDescription("Map / Party: the map and the party");
            ft = new FieldTouch(this, dp) {
                @Override
                boolean locate() {
                    if (lay == null || !battle.on) return false;
                    for (CompLayout.Pic p : lay.pics)
                        if (p.which == 0) {
                            r.set(p.x - getLeft(), p.y - getTop(), p.x - getLeft() + p.w, p.y - getTop() + p.h);
                            top = p.top;
                            rows = p.rows;
                            return true;
                        }
                    return false;
                }

                @Override
                boolean onButton(float x, float y) {
                    if (lay == null) return false;
                    final int[] k = kinds();
                    for (int i = 0; i < k.length; ++i)
                        if (Math.hypot(x - bx(i), y - by(i)) < r() + 8 * dp) return true;
                    return false;
                }

                @Override
                void miss() {
                    if (lay != null && lay.single && !lay.max) {
                        compView = compView == 1 ? 2 : 1;
                        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                        relayout(false);
                        invalidate();
                    }
                }
            };
        }

        private float r() { return 13 * dp; }

        /** The strip's buttons as shown: the pin, swap sides, swap the pictures (both shown), the key, the menu. */
        private int[] kinds() {
            final java.util.List<Integer> k = new java.util.ArrayList<>();
            k.add(-1);
            k.add(0);
            if (lay != null && (!lay.single || lay.max || picMode() != 0)) k.add(3);
            if (content.key) k.add(4);
            if (battle.on) {
                // (the battle map's zoom - Tom, 2026-12-05: with the strip's buttons)
                k.add(8);
                k.add(9);
            }
            if (devOn) k.add(5);
            if (music.available()) k.add(7);
            if (menuHere) k.add(2);
            final int[] out = new int[k.size()];
            for (int i = 0; i < out.length; ++i) out[i] = k.get(i);
            return out;
        }

        // (in the view's own coordinates: the layout's are the screen's)
        private float bx(int i) { return lay.bx[i] - getLeft(); }
        private float by(int i) { return lay.by[i] - getTop(); }

        @Override
        protected void onDraw(Canvas c) {
            drawStrip(c);
            ft.draw(c);
        }

        private void drawStrip(Canvas c) {
            if (lay == null) return;
            final int[] k = kinds();
            for (int i = 0; i < k.length; ++i) {
                if (k[i] < 0) drawPin(c, bx(i), by(i), r(), compPin);
                else drawRound(c, bx(i), by(i), r(), k[i], false);
            }
            if (!lay.single || lay.max || lay.stripCols > 1) return;
            // (one picture: the words for the tap - only where they fit along the strip without taking any of the
            // pictures' room, else left out: Tom, 2026-12-07)
            // (one picture: the words for the tap, on past the strip's last button - turned along a strip down the side)
            final Paint t = paint(MUTED);
            t.setTextSize(11 * dp);
            final String words = compView == 1 ? "tap for the party" : "tap for the map";
            final float tw = t.measureText(words), last = k.length - 1;
            final float step = (float) Math.hypot(lay.stepX, lay.stepY);
            if (step <= 0) return;
            final float ux = lay.stepX / step, uy = lay.stepY / step;
            final float d = r() + 12 * dp + tw / 2;
            final float cx = bx((int) last) + ux * d, cy = by((int) last) + uy * d;
            if (cx - tw / 2 < 0 && !lay.stripVertical || cx + tw / 2 > getWidth() && !lay.stripVertical) return;
            if (lay.stripVertical && cy + tw / 2 > getHeight()) return;
            t.setTextAlign(Paint.Align.CENTER);
            c.save();
            c.translate(cx, cy);
            final boolean atLeft = bx(0) < getWidth() / 2f;
            if (lay.stripVertical) c.rotate(atLeft ? -90 : 90);
            c.drawText(words, 0, 4 * dp, t);
            c.restore();
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (ft.touch(e)) return true;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = e.getX();
                    downY = e.getY();
                    moved = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (!moved && Math.abs(e.getX() - downX) > 48 * dp) {
                        moved = true;
                        if (compPin) Toast.makeText(act, "Map / Party is pinned - tap its pin first", Toast.LENGTH_SHORT).show();
                        else setCompOut(false);
                    }
                    return true;
                case MotionEvent.ACTION_UP: {
                    if (moved || lay == null) return true;
                    final float x = e.getX(), y = e.getY(), hit = r() + 8 * dp;
                    final int[] k = kinds();
                    for (int i = 0; i < k.length; ++i) {
                        if (Math.hypot(x - bx(i), y - by(i)) >= hit) continue;
                        if (k[i] < 0) {
                            togglePin(false);
                            return true;
                        }
                        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                        if (k[i] == 0) swapHands();
                        else if (k[i] == 7) music.toggle();
                        else if (k[i] == 8) ft.zoomIn();
                        else if (k[i] == 9) ft.zoomOut();
                        else if (k[i] == 4) GoldBoxActivity.nativeMenu(OP_KEY, 0, 0);
                        else if (k[i] == 5) GoldBoxActivity.nativeMenu(24, 0, 0);     // (Developer Mode's Jump Here)     // (the map's key: the front end opens it in the journal's viewer)
                        else if (k[i] == 3) {
                            // (Tom, 2026-11-28: map and party swapped, then the map alone maximised, then back)
                            prefs.edit().putInt("pic_mode", (picMode() + 1) % 3).apply();
                            relayout(false);
                        } else buttonTap(START);
                        return true;
                    }
                    if (lay.single && !lay.max) {
                        compView = compView == 1 ? 2 : 1;
                        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                        relayout(false);
                        invalidate();
                    }
                    return true;
                }
                default:
                    return true;
            }
        }
    }

    /**
     * The pad: 8 ways (corners in a fight and on those overlands), OK in the middle; beside the keys a column of small buttons - the
     * pin, Back, put away (and the swap arrow when no Enhanced Map/Party Display is out). No drag bar (Tom, 2026-11-24): the keys
     * larger; a swipe still puts it away.
     */
    final class PadView extends View {
        int btn = 56;
        boolean tray;               // at the foot of an upright screen (rounded at the top only)
        boolean sideLeft, keysLeft, swapHere, menuHere, musicHere;
        // pointer id -> the key it holds (-1 none, 0..8 the grid, 9 Back, 10 the pin, 11 the surface, 12 away, 13 swap,
        // 14 the menu)
        private final SparseIntArray held = new SparseIntArray();
        float downX, downY;
        int downPointer = -1;

        // The grid's keys: up-left, up, up-right, left, OK, right, down-left, down, down-right
        private final int[][] keyButtons = {{UP, LEFT}, {UP}, {UP, RIGHT}, {LEFT}, {A}, {RIGHT}, {DOWN, LEFT}, {DOWN}, {DOWN, RIGHT}};
        private final int[] OVER_CORNER = {L1, -1, R1, -1, -1, -1, L2, -1, R2};
        private final int[] keyAngle = {-45, 0, 45, -90, 0, 90, -135, 180, 135};

        PadView(Context c) {
            super(c);
            setContentDescription("Controls");
        }

        private int gap() { return Math.round(6 * dp); }
        private int gridW() { return 3 * btn + 2 * gap(); }
        private float sideW() { return 52 * dp; }
        private float m() { return 8 * dp; }

        /** The keys' left edge: toward the game (sideways) or the hand's side (upright), the side column beside. */
        private float gx() {
            final float w = getWidth(), sw = sideW(), gw = gridW();
            if (!tray) return sideLeft ? w - m() - gw : m();
            // (upright: keys at the hand's side, the side column next to them, inside)
            return keysLeft ? m() : w - m() - gw;
        }
        private float gy() { return (getHeight() - gridW()) / 2f; }
        private float sideX() {
            final float gw = gridW();
            if (!tray) return sideLeft ? m() + sideW() / 2 : getWidth() - m() - sideW() / 2;
            return keysLeft ? gx() + gw + m() + sideW() / 2 : gx() - m() - sideW() / 2;
        }

        private boolean diagonals() { return state == FIGHT || state == OVERLAND; }

        private RectF keyRect(int i) {
            final float x = gx() + (i % 3) * (btn + gap()), y = gy() + (i / 3) * (btn + gap());
            return new RectF(x, y, x + btn, y + btn);
        }

        // The side column's buttons, top to bottom: the pin, Back, put away (+ swap)
        private int items() { return 3 + (swapHere ? 1 : 0) + (musicHere ? 1 : 0) + (menuHere ? 1 : 0); }
        private int musicItem() { return 3 + (swapHere ? 1 : 0); }
        private float itemY(int k) {
            final float h = getHeight(), top = m() + 4 * dp, span = h - 2 * top;
            return top + span * (k + 0.5f) / items();
        }
        private float smallR() { return Math.min(16 * dp, (getHeight() - 2 * m()) / items() / 2 - 3 * dp); }
        private RectF backRect() {
            final float w = Math.min(48 * dp, sideW() - 4 * dp), h = Math.min(34 * dp, smallR() * 2 + 4 * dp);
            return new RectF(sideX() - w / 2, itemY(1) - h / 2, sideX() + w / 2, itemY(1) + h / 2);
        }

        private int hit(float x, float y) {
            for (int i = 0; i < 9; ++i) {
                final RectF r = keyRect(i);
                r.inset(-gap() / 2f, -gap() / 2f);
                if (r.contains(x, y)) return (i % 2 == 0 && i != 4 && !diagonals()) ? 11 : i;
            }
            final float hr = smallR() + 8 * dp;
            if (Math.hypot(x - sideX(), y - itemY(0)) < hr) return 10;
            final RectF b = backRect();
            b.inset(-6 * dp, -6 * dp);
            if (b.contains(x, y)) return 9;
            if (Math.hypot(x - sideX(), y - itemY(2)) < hr) return 12;
            if (swapHere && Math.hypot(x - sideX(), y - itemY(3)) < hr) return 13;
            if (musicHere && Math.hypot(x - sideX(), y - itemY(musicItem())) < hr) return 15;
            if (menuHere && Math.hypot(x - sideX(), y - itemY(items() - 1)) < hr) return 14;
            return 11;
        }

        @Override
        protected void onDraw(Canvas c) {
            final float w = getWidth(), h = getHeight(), rad = 24 * dp;
            final Paint surface = paint(SURFACE);
            if (tray) c.drawRoundRect(new RectF(0, 0, w, h + rad), rad, rad, surface);
            else c.drawRoundRect(new RectF(0, 0, w, h), rad, rad, surface);

            final Paint keyBg = paint(KEY), okBg = paint(GOLD), lit = paint(0xFF3A4680);
            final Paint ink = paint(CREAM);
            ink.setStyle(Paint.Style.STROKE);
            ink.setStrokeWidth(2.4f * dp);
            ink.setStrokeCap(Paint.Cap.ROUND);
            ink.setStrokeJoin(Paint.Join.ROUND);
            final float kr = 12 * dp;
            for (int i = 0; i < 9; ++i) {
                final RectF r = keyRect(i);
                final boolean down = isHeld(i);
                final boolean off = i % 2 == 0 && i != 4 && !diagonals();
                if (i == 4) {
                    c.drawRoundRect(r, kr, kr, down ? paint(0xFFF5D27A) : okBg);
                    final Paint t = paint(NAVY);
                    t.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                    t.setTextSize(16 * dp);
                    t.setTextAlign(Paint.Align.CENTER);
                    c.drawText("OK", r.centerX(), r.centerY() + 5.5f * dp, t);
                    continue;
                }
                keyBg.setAlpha(off ? 90 : 255);
                c.drawRoundRect(r, kr, kr, down ? lit : keyBg);
                ink.setAlpha(off ? 70 : 255);
                c.save();
                c.translate(r.centerX(), r.centerY());
                c.rotate(keyAngle[i]);
                final float u = btn / 24f * 0.9f;
                final Path p = new Path();
                p.moveTo(-6 * u, 3 * u);
                p.lineTo(0, -3 * u);
                p.lineTo(6 * u, 3 * u);
                c.drawPath(p, ink);
                c.restore();
            }
            // The side column: the pin, Back, put away (+ swap)
            drawPin(c, sideX(), itemY(0), smallR(), padPin);
            final RectF b = backRect();
            final Paint outline = paint(isHeld(9) ? KEY : EDGE);
            outline.setStyle(isHeld(9) ? Paint.Style.FILL : Paint.Style.STROKE);
            outline.setStrokeWidth(1.2f * dp);
            c.drawRoundRect(b, b.height() / 2, b.height() / 2, outline);
            final Paint t = paint(CREAM);
            t.setTextSize(13 * dp);
            t.setTextAlign(Paint.Align.CENTER);
            t.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            c.drawText("Back", b.centerX(), b.centerY() + 4.5f * dp, t);
            drawRound(c, sideX(), itemY(2), smallR(), 1, isHeld(12));
            if (swapHere) drawRound(c, sideX(), itemY(3), smallR(), 0, isHeld(13));
            if (musicHere) drawRound(c, sideX(), itemY(musicItem()), smallR(), 7, isHeld(15));
            if (menuHere) drawRound(c, sideX(), itemY(items() - 1), smallR(), 2, isHeld(14));
        }

        private boolean isHeld(int k) {
            for (int i = 0; i < held.size(); ++i)
                if (held.valueAt(i) == k) return true;
            return false;
        }

        private void press(int k, boolean down) {
            if (k < 0 || k > 9) return;
            if (k == 9) {
                GoldBoxActivity.nativeButton(B, down);
            } else {
                // (a Krynn / Darkness overland: the corners are its diagonals, L1 / R1 north-west / north-east, L2 / R2
                // south-west / south-east - two directions together turn and step there; Tom, 2026-12-30)
                final int[] b0 = state == OVERLAND && OVER_CORNER[k] >= 0 ? new int[] {OVER_CORNER[k]} : keyButtons[k];
                for (int b : b0) GoldBoxActivity.nativeButton(b, down);
            }
            if (down) performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            final int ai = e.getActionIndex();
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                case MotionEvent.ACTION_POINTER_DOWN: {
                    final int id = e.getPointerId(ai);
                    final int k = hit(e.getX(ai), e.getY(ai));
                    held.put(id, k);
                    if (k == 11 && downPointer < 0) {
                        downPointer = id;
                        downX = e.getX(ai);
                        downY = e.getY(ai);
                    }
                    press(k, true);
                    invalidate();
                    return true;
                }
                case MotionEvent.ACTION_MOVE:
                    for (int i = 0; i < e.getPointerCount(); ++i) {
                        final int id = e.getPointerId(i);
                        final int was = held.get(id, -1);
                        if (id == downPointer) {
                            final float dx = e.getX(i) - downX, dy = e.getY(i) - downY;
                            final boolean away = tray ? dy > 48 * dp : Math.abs(dx) > 48 * dp || dy > 48 * dp;
                            if (away) {
                                downPointer = -1;
                                if (padPin) Toast.makeText(act, "The controls are pinned - tap the pin first", Toast.LENGTH_SHORT).show();
                                else setPadOut(false);
                            }
                            continue;
                        }
                        if (was < 0 || was > 8) continue;       // (the small buttons don't slide)
                        final int now = hit(e.getX(i), e.getY(i));
                        if (now != was && now <= 8) {
                            press(was, false);
                            held.put(id, now);
                            press(now, true);
                            invalidate();
                        }
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_POINTER_UP: {
                    final int id = e.getPointerId(ai);
                    final int k = held.get(id, -1);
                    held.delete(id);
                    if (id == downPointer) downPointer = -1;
                    press(k, false);
                    if (k == 10) togglePin(true);
                    if (k == 12) {
                        // (put away, pinned or not: the button says so - the pin keeps its state)
                        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                        padOut = false;
                        prefs.edit().putBoolean("pad_" + key, false).apply();
                        relayout(false);
                    }
                    if (k == 13) {
                        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                        swapHands();
                    }
                    if (k == 14) {
                        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                        buttonTap(START);
                    }
                    if (k == 15) {
                        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                        music.toggle();
                    }
                    invalidate();
                    return true;
                }
                case MotionEvent.ACTION_CANCEL:
                    for (int i = 0; i < held.size(); ++i) press(held.valueAt(i), false);
                    held.clear();
                    downPointer = -1;
                    invalidate();
                    return true;
                default:
                    return true;
            }
        }
    }
}
