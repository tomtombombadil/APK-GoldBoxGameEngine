package io.github.tomtombombadil.goldbox;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.TextView;

import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The Character Editor (Tom, 2026-11-30 - the mock-up he approved): Menu › Cheats › Character Editor, a full-screen
 * page of the app's own over the game. The front end's editor (main.cpp's ed_*, the engine's play::edit_*) decides
 * everything and says what it holds on channel 6 (android_editor_text); a tap here is one of its ops
 * (android_editor_op), done as the handhelds' page's own buttons do it - their words, their checks. A controller still
 * drives the front end's page: the row it has chosen is outlined here.
 */
final class EditorView extends FrameLayout {

    // The front end's ops (main.cpp's android_editor_op)
    private static final int CLOSE = 0, MEMBER = 1, TAB = 2, STEP = 3, SET = 4, NAME = 5, LIMITS = 6, UNDO = 7,
            ITEM = 8, MAGIC = 9, GIVE = 10, LEARN = 11, UNAFFECT = 12, TYPE = 13, CANCEL = 14;
    // The tabs (main.cpp's EdTab) and an item's actions (its kEdAct)
    private static final String[] TABS = {"Stats", "Items", "Add Item", "Spells", "Effects"};
    private static final int ST = 0, IT = 1, ADD = 2, SP = 3, EF = 4;
    private static final int A_READY = 0, A_REMOVE = 1, A_ID = 2, A_UNCURSE = 3, A_LESS = 4, A_MORE = 5,
            A_PLUS = 6, A_MINUS = 7, A_CHG_UP = 8, A_CHG_DOWN = 9, A_DUP = 10;   // (the op's arg: item * 16 + action)          // (6 / 7: the magic bonus - the app's alone, play::ItemAct PlusUp / PlusDown)

    private static final int NAVY = Shell.NAVY, SURFACE = Shell.SURFACE, KEY = Shell.KEY, GOLD = Shell.GOLD,
            CREAM = Shell.CREAM, LINE = 0xFF3A4570, SOFT = 0xFFC9C0A6, DIM = 0xFF8F96B8, RULE = 0xFF1F2850;

    private static final String WARNING = "Save your game first: every change acts at once. Undo All puts them back.";

    /** A Stats field (play::EditField). */
    private static final class Field {
        String label, shown;
        long value, lo, hi;
        boolean choice, big;
        String[] words = new String[0];
        int steps = -1;             // (1 down, 2 up - the engine's own say, Strength's 18/xx; -1: an older front end)
        boolean canDown() { return steps >= 0 ? (steps & 1) != 0 : value > lo; }
        boolean canUp() { return steps >= 0 ? (steps & 2) != 0 : value < hi; }
    }

    /** An item carried (play::EditItem). */
    private static final class Item {
        String name;
        boolean readied, cursed, unknown, pile, bonus, charged;
        int count, plus, charges;
    }

    private final Activity act;
    private final float dp;
    private boolean up = false;
    private boolean ctl = false;                // (a controller in use)

    // What the front end holds
    private int member, members, tab = -1, row, actSel, kb = -1;
    private String[] names = new String[0];
    private boolean limits = true, magic = true, bad;
    private String msgText = "", kbText = "";
    private final List<Field> fields = new ArrayList<>();
    private final List<Item> items = new ArrayList<>();
    private final List<String> plain = new ArrayList<>();         // (Add Item's, Spells' to learn, Effects' names)
    // (Spells: the heading over each - "Level 3" where a level starts, "" otherwise; Tom, 2026-12-12: "insert headers for
    // each level")
    private final List<String> plainHead = new ArrayList<>(), bookHead = new ArrayList<>();
    private final List<String> book = new ArrayList<>();          // (Spells: the spell book as it is)
    private String rowsWere = "", shapeWas = "";
    private int itemOpen = -1;                  // (the item card opened by a tap)
    private String find = "";                   // (Add Item's search)
    private final List<Integer> shown = new ArrayList<>();         // (Add Item: the catalogue's entries the search keeps)

    // The page
    private final LinearLayout page;
    private TextView who, whoSub, undo, msg;
    private Toggle lim;
    private FrameLayout content;
    private final List<TextView> tabViews = new ArrayList<>();
    private ListView list;                      // (Add Item's)
    private BaseAdapter adapter;
    private Box box;                            // (a value or the name being typed)
    private int boxFor = -1;
    private int boxDone = -99;                  // (the box just set / cancelled: not opened again until kb is -1)

    EditorView(Activity a) {
        super(a);
        act = a;
        dp = Screens.dp(a);
        setBackgroundColor(NAVY);
        setClickable(true);             // (nothing under it is touched)
        setVisibility(GONE);
        page = new LinearLayout(a);
        page.setOrientation(LinearLayout.VERTICAL);
        addView(page, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
    }

    boolean isUp() { return up; }

    /** A controller in use (Shell): the front end's chosen row outlined - touch alone shows none. */
    void controller(boolean on) {
        if (ctl == on) return;
        ctl = on;
        if (up) {
            rowsWere = "";
            header();
            fill();
        }
    }

    /** Android's Back: the editor closed, its changes kept - back to the Cheats page. */
    void back() {
        if (box != null) {
            box.cancel();
            return;
        }
        send(CLOSE, 0, null);
    }

    // ---- A − / + held down repeats (Tom, 2026-12-12: "you should be able to hold a plus or minus button to get a
    // continuously increasing number until you release it"): a step at once, then after 400 ms a step every 120 ms,
    // quicker the longer it's held (60 ms after 1.5 s, five steps a tick after 4 s). The page is made again after
    // each step - the button pressed goes and Android cancels its touch - so the repeat is the editor's, stopped by
    // the finger's own lift (dispatchTouchEvent) or the editor going away.
    private final android.os.Handler holdH = new android.os.Handler(android.os.Looper.getMainLooper());
    private int holdOp, holdArg;
    private String holdText;
    private long holdSince;
    private boolean holding;
    private final Runnable holdTick = new Runnable() {
        @Override public void run() {
            if (!holding) return;
            final long held = android.os.SystemClock.uptimeMillis() - holdSince;
            final int n = held > 4000 ? 5 : 1;
            for (int i = 0; i < n; ++i) send(holdOp, holdArg, holdText);
            holdH.postDelayed(this, held > 1500 ? 60 : 120);
        }
    };

    private void hold(TextView b, int op, int arg, String text) {
        // (a click - accessibility's, a controller's A - one step)
        b.setOnClickListener(v -> { tap(v); send(op, arg, text); });
        b.setOnTouchListener((v, e) -> {
            if (e.getActionMasked() == android.view.MotionEvent.ACTION_DOWN) {
                tap(v);
                stopHold();
                holdOp = op;
                holdArg = arg;
                holdText = text;
                holdSince = android.os.SystemClock.uptimeMillis();
                holding = true;
                send(op, arg, text);
                holdH.postDelayed(holdTick, 400);
            }
            return true;
        });
    }

    private void stopHold() {
        holding = false;
        holdH.removeCallbacks(holdTick);
    }

    @Override public boolean dispatchTouchEvent(android.view.MotionEvent e) {
        final int a = e.getActionMasked();
        if (a == android.view.MotionEvent.ACTION_UP || a == android.view.MotionEvent.ACTION_CANCEL) stopHold();
        return super.dispatchTouchEvent(e);
    }

    @Override protected void onDetachedFromWindow() {
        stopHold();
        super.onDetachedFromWindow();
    }

    private static void send(int op, int arg, String text) {
        GoldBoxActivity.nativeEditor(op, arg, text);
    }

    private int px(float v) { return Math.round(v * dp); }

    private static int num(String s, int d) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return d;
        }
    }

    /** A name: only what the handhelds' keyboard offers - A-Z, 0-9, space and ' - . , - in capitals (what the game's
     *  records hold); anything else typed is dropped (the app's code review M1, 2026-12-01; the front end filters too). */
    static final InputFilter NAME_CHARS = (src, start, end, dst, dstart, dend) -> {
        final StringBuilder b = new StringBuilder(end - start);
        for (int i = start; i < end; ++i) {
            final char c = Character.toUpperCase(src.charAt(i));
            if ((c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || " '-.,".indexOf(c) >= 0) b.append(c);
        }
        return b.toString().contentEquals(src.subSequence(start, end)) ? null : b;
    };

    private static long lnum(String s) {
        try {
            return Long.parseLong(s.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    // ---- The front end's words (channel 6)

    void update(byte[] bytes) {
        final String s = new String(bytes, StandardCharsets.UTF_8);
        if (!s.startsWith("editor\n")) {
            if (up) {
                up = false;
                setVisibility(GONE);
                closeBox();
                tab = -1;
                rowsWere = "";
                itemOpen = -1;
                find = "";
            }
            return;
        }
        final String[] lines = s.split("\n", -1);
        final int tabWas = tab, memberWas = member;
        final StringBuilder rows = new StringBuilder();
        fields.clear();
        items.clear();
        plain.clear();
        plainHead.clear();
        bookHead.clear();
        book.clear();
        for (int i = 1; i < lines.length; ++i) {
            final String[] f = lines[i].split("\t", -1);
            if (f[0].isEmpty()) continue;
            switch (f[0]) {
                case "who":
                    member = f.length > 1 ? num(f[1], 0) : 0;
                    members = f.length > 2 ? num(f[2], 0) : 0;
                    names = f.length > 3 ? f[3].split("\u001f", -1) : new String[0];
                    break;
                case "limits": limits = f.length > 1 && f[1].equals("1"); break;
                case "tab": tab = f.length > 1 ? num(f[1], 0) : 0; break;
                case "row":
                    row = f.length > 1 ? num(f[1], 0) : 0;
                    actSel = f.length > 2 ? num(f[2], 0) : 0;
                    break;
                case "magic": magic = f.length > 1 && f[1].equals("1"); break;
                case "msg":
                    bad = f.length > 1 && f[1].equals("1");
                    msgText = f.length > 2 ? f[2] : "";
                    break;
                case "kb":
                    kb = f.length > 1 ? num(f[1], -1) : -1;
                    kbText = f.length > 2 ? f[2] : "";
                    break;
                case "f": {
                    final Field x = new Field();
                    x.label = f.length > 1 ? f[1] : "";
                    x.shown = f.length > 2 ? f[2] : "";
                    x.value = f.length > 3 ? lnum(f[3]) : 0;
                    x.lo = f.length > 4 ? lnum(f[4]) : 0;
                    x.hi = f.length > 5 ? lnum(f[5]) : 0;
                    x.choice = f.length > 6 && f[6].equals("1");
                    x.big = f.length > 7 && f[7].equals("1");
                    if (f.length > 8 && !f[8].isEmpty()) x.words = f[8].split("\u001f", -1);
                    if (f.length > 9) x.steps = num(f[9], -1);
                    fields.add(x);
                    rows.append(lines[i]).append('\n');
                    break;
                }
                case "i": {
                    final Item x = new Item();
                    x.name = f.length > 1 ? f[1] : "";
                    x.readied = f.length > 2 && f[2].equals("1");
                    x.cursed = f.length > 3 && f[3].equals("1");
                    x.unknown = f.length > 4 && f[4].equals("1");
                    x.count = f.length > 5 ? num(f[5], 0) : 0;
                    x.pile = f.length > 6 ? f[6].equals("1") : x.count > 0;
                    x.bonus = f.length > 7 && f[7].equals("1");
                    x.plus = f.length > 8 ? num(f[8], 0) : 0;
                    x.charged = f.length > 9 && f[9].equals("1");
                    x.charges = f.length > 10 ? num(f[10], 0) : 0;
                    items.add(x);
                    rows.append(lines[i]).append('\n');
                    break;
                }
                case "c":
                case "s":
                case "e":
                    plain.add(f.length > 1 ? f[1] : "");
                    plainHead.add(f[0].equals("s") && f.length > 2 ? f[2] : "");
                    rows.append(lines[i]).append('\n');
                    break;
                case "b":
                    book.add(f.length > 1 ? f[1] : "");
                    bookHead.add(f.length > 2 ? f[2] : "");
                    rows.append(lines[i]).append('\n');
                    break;
                default: break;
            }
        }
        if (!up) {
            up = true;
            setVisibility(VISIBLE);
        }
        if (tab != tabWas || member != memberWas) {
            itemOpen = -1;
            if (tab != tabWas) find = "";
        }
        final String shape = shape();
        final boolean rebuilt = !shape.equals(shapeWas) || tab != tabWas;
        if (rebuilt) build();
        header();
        final String r = tab + "|" + member + "|" + magic + "|" + row + "|" + actSel + "|" + itemOpen + "\n" + rows;
        if (rebuilt || !r.equals(rowsWere)) fill();
        rowsWere = r;
        message();
        typing();
    }

    // ---- The page's frame: sideways the tabs a rail at the left, upright a bar under the member

    private boolean sideways() { return getWidth() > getHeight(); }

    private String shape() { return getWidth() + "x" + getHeight(); }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        if (up) post(() -> {
            build();
            header();
            fill();
            message();
        });
    }

    private void build() {
        shapeWas = shape();
        page.removeAllViews();
        tabViews.clear();
        list = null;
        adapter = null;
        final boolean side = sideways();
        page.setPadding(px(side ? 16 : 12), px(side ? 0 : 8), px(side ? 24 : 12), px(12));

        // The bar: back (keeps the changes), the title, the member, Game's Limits, Undo All
        final LinearLayout bar = new LinearLayout(act);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        final View backB = new Arrow(act);
        backB.setContentDescription("Back");
        backB.setOnClickListener(v -> { tap(v); send(CLOSE, 0, null); });
        bar.addView(backB, new LinearLayout.LayoutParams(px(44), px(44)));
        final TextView title = Screens.text(act, 19, GOLD, true);
        title.setText("Character Editor");
        title.setSingleLine(true);
        bar.addView(title, wrap(px(8), 0));
        final LinearLayout memberRow = memberPicker();
        lim = new Toggle(act);
        final LinearLayout limRow = new LinearLayout(act);
        limRow.setGravity(Gravity.CENTER_VERTICAL);
        final TextView limT = Screens.text(act, side ? 14 : 13, SOFT, false);
        limT.setText("Game's Limits");
        limRow.addView(limT);
        limRow.addView(lim, sized(px(40), px(22), px(8)));
        limRow.setPadding(px(8), px(8), px(4), px(8));
        limRow.setOnClickListener(v -> { tap(v); send(LIMITS, limits ? 0 : 1, null); });
        undo = pill("Undo All", false);
        undo.setOnClickListener(v -> { tap(v); send(UNDO, 0, null); });
        // (the bar in one row where it fits - sideways on most phones; else the member on a row of its own)
        final boolean oneRow = side && (getWidth() - getPaddingLeft() - getPaddingRight()) / dp >= 760;
        if (oneRow) {
            bar.addView(memberRow, wrap(px(16), 0));
            bar.addView(new View(act), new LinearLayout.LayoutParams(0, 1, 1));
            bar.addView(limRow, wrap(0, 0));
            bar.addView(undo, wrap(px(8), 0));
            page.addView(bar, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, px(52)));
        } else {
            bar.addView(new View(act), new LinearLayout.LayoutParams(0, 1, 1));
            bar.addView(undo, wrap(0, 0));
            page.addView(bar, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, px(48)));
            final LinearLayout second = new LinearLayout(act);
            second.setGravity(Gravity.CENTER_VERTICAL);
            second.addView(memberRow, wrap(0, 0));
            second.addView(new View(act), new LinearLayout.LayoutParams(0, 1, 1));
            second.addView(limRow, wrap(0, 0));
            final LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            sl.topMargin = px(4);
            page.addView(second, sl);
        }

        // The tabs and the tab's room
        content = new FrameLayout(act);
        msg = Screens.text(act, 14, CREAM, false);
        msg.setLineSpacing(0, 1.1f);
        msg.setPadding(px(14), px(10), px(14), px(10));
        msg.setBackground(Screens.round(KEY, 12 * dp));
        if (side) {
            final LinearLayout body = new LinearLayout(act);
            body.setOrientation(LinearLayout.HORIZONTAL);
            final LinearLayout rail = new LinearLayout(act);
            rail.setOrientation(LinearLayout.VERTICAL);
            rail.setPadding(0, px(6), 0, 0);
            for (int i = 0; i < TABS.length; ++i) {
                final TextView t = Screens.text(act, 15, SOFT, false);
                t.setText(TABS[i]);
                t.setGravity(Gravity.CENTER_VERTICAL);
                t.setPadding(px(16), 0, px(16), 0);
                final int k = i;
                t.setOnClickListener(v -> { tap(v); send(TAB, k, null); });
                tabViews.add(t);
                final LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                        px(44));
                tl.bottomMargin = px(4);
                rail.addView(t, tl);
            }
            body.addView(rail, new LinearLayout.LayoutParams(px(150), LinearLayout.LayoutParams.MATCH_PARENT));
            final LinearLayout right = new LinearLayout(act);
            right.setOrientation(LinearLayout.VERTICAL);
            right.addView(content, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
            final LinearLayout.LayoutParams ml = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            ml.topMargin = px(8);
            right.addView(msg, ml);
            final LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1);
            rl.leftMargin = px(20);
            body.addView(right, rl);
            page.addView(body, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        } else {
            final LinearLayout tabs = new LinearLayout(act);
            tabs.setOrientation(LinearLayout.HORIZONTAL);
            for (int i = 0; i < TABS.length; ++i) {
                final TextView t = Screens.text(act, 14, SOFT, false);
                t.setText(TABS[i]);
                t.setGravity(Gravity.CENTER);
                t.setSingleLine(true);
                final int k = i;
                t.setOnClickListener(v -> { tap(v); send(TAB, k, null); });
                tabViews.add(t);
                tabs.addView(t, new LinearLayout.LayoutParams(0, px(44), i == ADD ? 1.3f : 1f));
            }
            final LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            tl.topMargin = px(10);
            page.addView(tabs, tl);
            final View rule = new View(act);
            rule.setBackgroundColor(KEY);
            page.addView(rule, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, px(1))));
            final LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1);
            cl.topMargin = px(12);
            page.addView(content, cl);
            final LinearLayout.LayoutParams ml = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            ml.topMargin = px(12);
            page.addView(msg, ml);
        }
    }

    /** ‹ Name ▾ › and "1 of 6". */
    private LinearLayout memberPicker() {
        final LinearLayout r = new LinearLayout(act);
        r.setGravity(Gravity.CENTER_VERTICAL);
        final TextView prev = Screens.text(act, 22, CREAM, false);
        prev.setText("‹");
        prev.setGravity(Gravity.CENTER);
        prev.setContentDescription("Previous member");
        prev.setOnClickListener(v -> {
            if (members > 1) { tap(v); send(MEMBER, (member + members - 1) % members, null); }
        });
        final TextView next = Screens.text(act, 22, CREAM, false);
        next.setText("›");
        next.setGravity(Gravity.CENTER);
        next.setContentDescription("Next member");
        next.setOnClickListener(v -> {
            if (members > 1) { tap(v); send(MEMBER, (member + 1) % members, null); }
        });
        who = Screens.text(act, 15, CREAM, true);
        who.setGravity(Gravity.CENTER);
        who.setSingleLine(true);
        who.setEllipsize(android.text.TextUtils.TruncateAt.END);
        who.setMaxWidth(px(170));
        who.setPadding(px(14), 0, px(14), 0);
        final GradientDrawable wb = Screens.round(SURFACE, 18 * dp);
        wb.setStroke(Math.max(1, px(1)), LINE);
        who.setBackground(wb);
        who.setOnClickListener(v -> {
            tap(v);
            final PopupMenu m = new PopupMenu(new android.view.ContextThemeWrapper(act, android.R.style.Theme_Material), v);
            for (int i = 0; i < names.length; ++i) {
                final android.view.MenuItem it = m.getMenu().add(0, i, i, names[i]);
                it.setCheckable(true);
                it.setChecked(i == member);
            }
            m.getMenu().setGroupCheckable(0, true, true);
            m.setOnMenuItemClickListener(it -> {
                send(MEMBER, it.getItemId(), null);
                return true;
            });
            m.show();
        });
        whoSub = Screens.text(act, 13, DIM, false);
        whoSub.setSingleLine(true);
        r.addView(prev, new LinearLayout.LayoutParams(px(40), px(40)));
        r.addView(who, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, px(36)));
        r.addView(next, new LinearLayout.LayoutParams(px(40), px(40)));
        r.addView(whoSub, wrap(px(6), 0));
        return r;
    }

    /** The bar's state: the member, the limits, the tab chosen, a controller's choice of Limits / Undo All. */
    private void header() {
        if (who == null) return;
        who.setText((member >= 0 && member < names.length ? names[member] : "") + "  ▾");
        whoSub.setText(members > 0 ? (member + 1) + " of " + members : "");
        // ("1 of 6" where the row has room for it beside the rest)
        final float across = (getWidth() - getPaddingLeft() - getPaddingRight()) / dp;
        whoSub.setVisibility(across >= (sideways() && across >= 760 ? 840 : 480) ? VISIBLE : GONE);
        lim.on = limits;
        lim.invalidate();
        final boolean side = sideways();
        for (int i = 0; i < tabViews.size(); ++i) {
            final TextView t = tabViews.get(i);
            final boolean on = i == tab;
            t.setTextColor(on ? GOLD : SOFT);
            t.setTypeface(android.graphics.Typeface.create(on ? "sans-serif-medium" : "sans-serif",
                    android.graphics.Typeface.NORMAL));
            if (side) t.setBackground(on ? Screens.round(KEY, 22 * dp) : null);
            else t.setBackground(on ? new Underline(GOLD, px(3)) : null);
        }
        // (a controller on the top row: Limits / Undo All outlined)
        final boolean top = ctl && row < 0;
        ring((View) lim.getParent(), top && actSel == 0);
        final GradientDrawable ub = Screens.round(0x00000000, 18 * dp);
        ub.setStroke(px(top && actSel == 1 ? 2 : 1), top && actSel == 1 ? CREAM : GOLD);
        undo.setBackground(ub);
    }

    private void ring(View v, boolean on) {
        if (v == null) return;
        if (!on) {
            v.setBackground(null);
            return;
        }
        final GradientDrawable d = Screens.round(0x00000000, 18 * dp);
        d.setStroke(px(2), CREAM);
        v.setBackground(d);
    }

    private void message() {
        if (msg == null) return;
        final boolean none = msgText.isEmpty();
        msg.setText(none ? WARNING : msgText);
        msg.setTextColor(none || bad ? GOLD : CREAM);
    }

    // ---- The tab's room

    private void fill() {
        if (content == null) return;
        if (tab == ADD) {
            fillAdd();
            return;
        }
        final ScrollView sv = content.getChildCount() == 1 && content.getChildAt(0) instanceof ScrollView
                ? (ScrollView) content.getChildAt(0) : null;
        final int y = sv != null ? sv.getScrollY() : 0;
        content.removeAllViews();
        list = null;
        final ScrollView s = new ScrollView(act);
        s.setFillViewport(false);
        final LinearLayout col = new LinearLayout(act);
        col.setOrientation(LinearLayout.VERTICAL);
        s.addView(col, new ScrollView.LayoutParams(ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.WRAP_CONTENT));
        content.addView(s, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        View chosen = null;
        switch (tab) {
            case ST: chosen = fillStats(col); break;
            case IT: chosen = fillItems(col); break;
            case SP: chosen = fillSpells(col); break;
            default: chosen = fillNames(col, "Remove", UNAFFECT, "No effects the game names."); break;
        }
        s.post(() -> s.scrollTo(0, y));
        if (chosen != null) {
            final View c = chosen;
            s.post(() -> {
                // (a controller's row kept in sight)
                final android.graphics.Rect r = new android.graphics.Rect();
                c.getDrawingRect(r);
                s.offsetDescendantRectToMyCoords(c, r);
                if (r.top < s.getScrollY()) s.scrollTo(0, r.top);
                else if (r.bottom > s.getScrollY() + s.getHeight()) s.scrollTo(0, r.bottom - s.getHeight());
            });
        }
    }

    /** Stats: the name, then each field - − value +, a tap on the value types it; Condition a list of the game's words. */
    private View fillStats(LinearLayout col) {
        final LinearLayout panel = new LinearLayout(act);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackground(Screens.round(SURFACE, 16 * dp));
        panel.setPadding(px(8), px(6), px(8), px(6));
        col.addView(panel);
        final int room = sideways() ? getWidth() - getPaddingLeft() - getPaddingRight() - px(16 + 24 + 150 + 20)
                : getWidth() - getPaddingLeft() - getPaddingRight() - px(24);
        final boolean two = room >= px(560);
        final List<View> rows = new ArrayList<>();
        View chosen = null;
        // (the name first: the front end's row 0)
        {
            final LinearLayout r = statRow("Name", ctl && row == 0);
            final TextView v = value(member >= 0 && member < names.length ? names[member] : "");
            v.setOnClickListener(x -> { tap(x); send(TYPE, -2, null); });
            r.addView(v, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, px(36)));
            rows.add(r);
            if (ctl && row == 0) chosen = r;
        }
        for (int i = 0; i < fields.size(); ++i) {
            final Field f = fields.get(i);
            final int k = i;
            final LinearLayout r = statRow(f.label, ctl && row == i + 1);
            if (f.choice) {
                final TextView v = value(f.shown + "  ▾");
                v.setOnClickListener(x -> {
                    tap(x);
                    final PopupMenu m = new PopupMenu(new android.view.ContextThemeWrapper(act,
                            android.R.style.Theme_Material), x);
                    for (int w = 0; w < f.words.length; ++w) {
                        final android.view.MenuItem it = m.getMenu().add(0, w, w, f.words[w]);
                        it.setCheckable(true);
                        it.setChecked(f.lo + w == f.value);
                    }
                    m.getMenu().setGroupCheckable(0, true, true);
                    m.setOnMenuItemClickListener(it -> {
                        send(SET, k, Long.toString(f.lo + it.getItemId()));
                        return true;
                    });
                    m.show();
                });
                r.addView(v, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, px(36)));
            } else {
                final TextView less = round("−", f.canDown());
                less.setContentDescription("Less");
                hold(less, STEP, k, "-1");
                final TextView v = value(f.shown);
                v.setMinWidth(px(88));
                v.setOnClickListener(x -> { tap(x); send(TYPE, k, null); });
                final TextView more = round("+", f.canUp());
                more.setContentDescription("More");
                hold(more, STEP, k, "1");
                r.addView(less, new LinearLayout.LayoutParams(px(36), px(36)));
                r.addView(v, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, px(36)));
                r.addView(more, new LinearLayout.LayoutParams(px(36), px(36)));
            }
            rows.add(r);
            if (ctl && row == i + 1) chosen = r;
        }
        if (!two) {
            for (View r : rows) panel.addView(r, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, px(48)));
            return chosen;
        }
        // (two columns: down the left, then down the right - the order read as the game lists them)
        final int half = (rows.size() + 1) / 2;
        for (int i = 0; i < half; ++i) {
            final LinearLayout pair = new LinearLayout(act);
            pair.setOrientation(LinearLayout.HORIZONTAL);
            pair.addView(rows.get(i), new LinearLayout.LayoutParams(0, px(48), 1));
            final View gap = new View(act);
            pair.addView(gap, new LinearLayout.LayoutParams(px(20), 1));
            if (i + half < rows.size()) pair.addView(rows.get(i + half), new LinearLayout.LayoutParams(0, px(48), 1));
            else pair.addView(new View(act), new LinearLayout.LayoutParams(0, px(48), 1));
            panel.addView(pair, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, px(48)));
        }
        return chosen;
    }

    private LinearLayout statRow(String label, boolean chosen) {
        final LinearLayout r = new LinearLayout(act);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(px(6), 0, px(6), 0);
        r.setBackground(chosen ? chosenBox(10) : new Underline(RULE, Math.max(1, px(1))));
        final TextView t = Screens.text(act, 14, SOFT, false);
        t.setText(label);
        t.setSingleLine(true);
        t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        r.addView(t, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        return r;
    }

    private TextView value(String s) {
        final TextView v = Screens.text(act, 15, CREAM, true);
        v.setText(s);
        v.setSingleLine(true);
        v.setGravity(Gravity.CENTER);
        v.setPadding(px(8), 0, px(8), 0);
        v.setPaintFlags(v.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        return v;
    }

    private TextView round(String s, boolean can) {
        final TextView b = Screens.text(act, 18, can ? CREAM : 0xFF4A5480, false);
        b.setText(s);
        b.setGravity(Gravity.CENTER);
        final GradientDrawable d = Screens.round(0x00000000, 18 * dp);
        d.setStroke(Math.max(1, px(1)), can ? LINE : 0xFF262E52);
        b.setBackground(d);
        return b;
    }

    /** Items: a card each - Readied / Cursed / Not Identified; a tap opens its actions. */
    private View fillItems(LinearLayout col) {
        if (items.isEmpty()) {
            col.addView(note("Nothing carried."));
            return null;
        }
        View chosen = null;
        for (int i = 0; i < items.size(); ++i) {
            final Item it = items.get(i);
            final int k = i;
            final boolean on = ctl && row == i, open = itemOpen == i || on && itemOpen < 0;
            final LinearLayout card = new LinearLayout(act);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(px(14), px(10), px(14), px(10));
            final GradientDrawable cb = Screens.round(SURFACE, 12 * dp);
            if (on || open) cb.setStroke(px(on ? 2 : 1), on ? CREAM : GOLD);
            card.setBackground(cb);
            final LinearLayout top = new LinearLayout(act);
            top.setGravity(Gravity.CENTER_VERTICAL);
            // (Readied / Not Equipped first, as the game's own list has it - a tap readies or puts it away)
            final TextView rd = it.readied ? tag("Readied", 0xFF2F4A2C, 0xFFBFE3B4) : tag("Not Equipped", 0xFF262E52, SOFT);
            rd.setMinWidth(px(96));
            rd.setGravity(Gravity.CENTER);
            rd.setPadding(px(8), px(5), px(8), px(5));
            rd.setContentDescription(it.readied ? "Readied: tap to put it away" : "Not equipped: tap to ready it");
            rd.setOnClickListener(v -> { tap(v); send(ITEM, k * 16 + A_READY, null); });
            if (on && actSel == A_READY) {
                final GradientDrawable rb = Screens.round(it.readied ? 0xFF2F4A2C : 0xFF262E52, 10 * dp);
                rb.setStroke(px(2), CREAM);
                rd.setBackground(rb);
            }
            top.addView(rd);
            final TextView n = Screens.text(act, 15, CREAM, false);
            n.setText(it.name);
            final LinearLayout.LayoutParams nl = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
            nl.leftMargin = px(10);
            top.addView(n, nl);
            if (it.cursed) top.addView(tag("Cursed", 0xFF5A2430, 0xFFF2B8C2), wrap(px(6), 0));
            if (it.unknown) top.addView(tag("Not Identified", 0xFF3A3F60, 0xFFD0D4EE), wrap(px(6), 0));
            card.addView(top);
            card.setOnClickListener(v -> {
                tap(v);
                itemOpen = itemOpen == k ? -1 : k;
                fill();
                rowsWere = "";
            });
            if (open) {
                final FlowRow acts = new FlowRow(act, px(6));
                acts.addView(action("Remove", false, k, A_REMOVE, on));
                acts.addView(action("Duplicate", false, k, A_DUP, on));
                if (it.unknown || on && actSel == A_ID) acts.addView(action("Identify", false, k, A_ID, on));
                if (it.cursed || on && actSel == A_UNCURSE) acts.addView(action("Uncurse", false, k, A_UNCURSE, on));
                // (a pile's quantity - a single item never piles: none shown)
                if (it.pile) acts.addView(stepper("Quantity", Integer.toString(it.count), it.count > 1, it.count < 255,
                        k * 16 + A_LESS, k * 16 + A_MORE, on && actSel == A_LESS, on && actSel == A_MORE));
                // (a weapon's, a shield's or armour's magic bonus)
                if (it.bonus) acts.addView(stepper("Magic Bonus", it.plus > 0 ? "+" + it.plus : Integer.toString(it.plus),
                        true, true, k * 16 + A_MINUS, k * 16 + A_PLUS, false, false));
                // (a wand's, a staff's ... charges - one that never runs out says so)
                if (it.charged && it.charges > 0) acts.addView(stepper("Charges", Integer.toString(it.charges),
                        it.charges > 1, it.charges < 255, k * 16 + A_CHG_DOWN, k * 16 + A_CHG_UP, false, false));
                else if (it.charged) {
                    final TextView u = Screens.text(act, 14, SOFT, false);
                    u.setText("Charges: never runs out");
                    u.setGravity(Gravity.CENTER_VERTICAL);
                    u.setMinHeight(px(36));
                    u.setPadding(px(4), 0, px(4), 0);
                    acts.addView(u);
                }
                final LinearLayout.LayoutParams al = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                al.topMargin = px(8);
                card.addView(acts, al);
            }
            final LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            l.bottomMargin = px(6);
            col.addView(card, l);
            if (on) chosen = card;
        }
        return chosen;
    }

    private boolean controllerUsed() { return ctl; }

    /** "Quantity  − 20 +", "Magic Bonus  − +2 +": a name, then the value between its steps. */
    private View stepper(String name, String value, boolean canLess, boolean canMore, int lessArg, int moreArg,
            boolean ringLess, boolean ringMore) {
        final LinearLayout r = new LinearLayout(act);
        r.setGravity(Gravity.CENTER_VERTICAL);
        final TextView t = Screens.text(act, 14, SOFT, false);
        t.setText(name);
        t.setPadding(px(4), 0, px(8), 0);
        r.addView(t);
        final TextView less = round("−", canLess);
        less.setContentDescription(name + " down");
        hold(less, ITEM, lessArg, null);
        if (ringLess) ring(less, true);
        final TextView c = Screens.text(act, 15, CREAM, true);
        c.setText(value);
        c.setGravity(Gravity.CENTER);
        c.setMinWidth(px(44));
        final TextView more = round("+", canMore);
        more.setContentDescription(name + " up");
        hold(more, ITEM, moreArg, null);
        if (ringMore) ring(more, true);
        r.addView(less, new LinearLayout.LayoutParams(px(36), px(36)));
        r.addView(c);
        r.addView(more, new LinearLayout.LayoutParams(px(36), px(36)));
        return r;
    }

    /** Spells: the ones the member can learn now (Learn), then the spell book as it is - a learnt one moves there. */
    private View fillSpells(LinearLayout col) {
        View chosen = null;
        col.addView(heading("Can Learn Now"));
        if (plain.isEmpty()) {
            col.addView(note(book.isEmpty()
                    ? "None - this member has no spells to learn at their level (no magic-user levels yet, or a class "
                    + "that doesn't learn spells from a book)."
                    : "None - every spell this member can learn at their level is in the book already."));
        } else {
            final LinearLayout panel = new LinearLayout(act);
            panel.setOrientation(LinearLayout.VERTICAL);
            panel.setBackground(Screens.round(SURFACE, 12 * dp));
            col.addView(panel);
            for (int i = 0; i < plain.size(); ++i) {
                final int k = i;
                if (i < plainHead.size() && !plainHead.get(i).isEmpty()) panel.addView(levelHead(plainHead.get(i)));
                final View r = nameRow(plain.get(i), "Learn", ctl && row == i, v -> { tap(v); send(LEARN, k, null); });
                panel.addView(r, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, px(52)));
                if (ctl && row == i) chosen = r;
            }
        }
        col.addView(heading("In the Spell Book"));
        if (book.isEmpty()) {
            col.addView(note("Empty."));
        } else {
            final LinearLayout panel = new LinearLayout(act);
            panel.setOrientation(LinearLayout.VERTICAL);
            panel.setBackground(Screens.round(SURFACE, 12 * dp));
            col.addView(panel);
            for (int i = 0; i < book.size(); ++i) {
                final String b = book.get(i);
                if (i < bookHead.size() && !bookHead.get(i).isEmpty()) panel.addView(levelHead(bookHead.get(i)));
                final TextView n = Screens.text(act, 15, CREAM, false);
                n.setText(b);
                n.setGravity(Gravity.CENTER_VERTICAL);
                n.setPadding(px(14), 0, px(14), 0);
                n.setBackground(new Underline(RULE, Math.max(1, px(1))));
                panel.addView(n, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, px(44)));
            }
        }
        return chosen;
    }

    /** A spell level's heading inside a list's panel ("Level 3"). */
    private TextView levelHead(String s) {
        final TextView t = Screens.text(act, 13, GOLD, true);
        t.setText(s);
        t.setPadding(px(14), px(10), px(14), px(4));
        t.setBackground(new Underline(RULE, Math.max(1, px(1))));
        return t;
    }

    private TextView heading(String s) {
        final TextView t = Screens.text(act, 13, GOLD, true);
        t.setText(s);
        t.setPadding(px(6), px(12), px(6), px(6));
        return t;
    }

    private TextView action(String label, boolean filled, int k, int a, boolean ctl) {
        final TextView b = pill(label, filled);
        b.setOnClickListener(v -> {
            tap(v);
            if (a == A_REMOVE) itemOpen = -1;       // (the cards below move up: none left open by it)
            send(ITEM, k * 16 + a, null);
        });
        if (ctl && actSel == a) {
            final GradientDrawable d = Screens.round(filled ? GOLD : 0x00000000, 18 * dp);
            d.setStroke(px(2), CREAM);
            b.setBackground(d);
        }
        return b;
    }

    private TextView tag(String s, int bg, int fg) {
        final TextView t = Screens.text(act, 12, fg, false);
        t.setText(s);
        t.setPadding(px(8), px(2), px(8), px(2));
        t.setBackground(Screens.round(bg, 10 * dp));
        return t;
    }

    /** Spells (Learn) and Effects (Remove): a name and its one button each. */
    private View fillNames(LinearLayout col, String button, int op, String none) {
        if (plain.isEmpty()) {
            col.addView(note(none));
            return null;
        }
        final LinearLayout panel = new LinearLayout(act);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackground(Screens.round(SURFACE, 12 * dp));
        col.addView(panel);
        View chosen = null;
        for (int i = 0; i < plain.size(); ++i) {
            final int k = i;
            final View r = nameRow(plain.get(i), button, ctl && row == i, v -> { tap(v); send(op, k, null); });
            panel.addView(r, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, px(52)));
            if (ctl && row == i) chosen = r;
        }
        return chosen;
    }

    private View nameRow(String name, String button, boolean chosen, View.OnClickListener l) {
        final LinearLayout r = new LinearLayout(act);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(px(14), 0, px(8), 0);
        r.setBackground(chosen ? chosenBox(10) : new Underline(RULE, Math.max(1, px(1))));
        final TextView n = Screens.text(act, 15, CREAM, false);
        n.setText(name);
        n.setSingleLine(true);
        n.setEllipsize(android.text.TextUtils.TruncateAt.END);
        r.addView(n, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        final TextView b = Screens.text(act, 13, GOLD, true);
        b.setText(button);
        b.setGravity(Gravity.CENTER);
        b.setPadding(px(14), 0, px(14), 0);
        final GradientDrawable d = Screens.round(0x00000000, 17 * dp);
        d.setStroke(Math.max(1, px(1)), GOLD);
        b.setBackground(d);
        b.setOnClickListener(l);
        r.addView(b, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, px(34)));
        return r;
    }

    private TextView note(String s) {
        final TextView t = Screens.text(act, 14, DIM, false);
        t.setText(s);
        t.setLineSpacing(0, 1.15f);
        t.setPadding(px(6), px(10), px(6), px(10));
        return t;
    }

    // ---- Add Item: a search, Magic / All, the game's items A-Z with Give, the A-Z rail

    private void fillAdd() {
        if (list == null) {
            content.removeAllViews();
            final LinearLayout col = new LinearLayout(act);
            col.setOrientation(LinearLayout.VERTICAL);
            final LinearLayout top = new LinearLayout(act);
            top.setGravity(Gravity.CENTER_VERTICAL);
            final EditText search = new EditText(act);
            search.setSingleLine(true);
            search.setHint("Find an item");
            search.setHintTextColor(0xFF7A84AC);
            search.setTextColor(CREAM);
            search.setTextSize(15);
            search.setText(find);
            search.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
            search.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            final GradientDrawable sb = Screens.round(SURFACE, 22 * dp);
            sb.setStroke(Math.max(1, px(1)), LINE);
            search.setBackground(sb);
            search.setPadding(px(16), 0, px(16), 0);
            search.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
                @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
                @Override public void afterTextChanged(Editable e) {
                    find = e.toString();
                    filter();
                    if (adapter != null) adapter.notifyDataSetChanged();
                }
            });
            search.setOnEditorActionListener((v, id, ev) -> {
                hideKeys(v);
                return true;
            });
            top.addView(search, new LinearLayout.LayoutParams(0, px(44), 1));
            final LinearLayout seg = new LinearLayout(act);
            final GradientDrawable gb = Screens.round(0x00000000, 18 * dp);
            gb.setStroke(Math.max(1, px(1)), LINE);
            seg.setBackground(gb);
            seg.setTag("seg");
            for (int i = 0; i < 2; ++i) {
                final TextView t = Screens.text(act, 13, SOFT, i == 0);
                t.setText(i == 0 ? "Magic" : "All");
                t.setGravity(Gravity.CENTER);
                t.setPadding(px(12), 0, px(12), 0);
                final int on = i == 0 ? 1 : 0;
                t.setOnClickListener(v -> { tap(v); send(MAGIC, on, null); });
                seg.addView(t, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, px(36)));
            }
            top.addView(seg, wrap(px(8), 0));
            col.addView(top);
            final LinearLayout body = new LinearLayout(act);
            body.setOrientation(LinearLayout.HORIZONTAL);
            list = new ListView(act);
            list.setDivider(null);
            list.setSelector(new ColorDrawable(0x00000000));
            list.setBackground(Screens.round(SURFACE, 12 * dp));
            list.setClipToOutline(true);
            list.setFastScrollEnabled(false);
            adapter = new BaseAdapter() {
                @Override public int getCount() { return shown.size(); }
                @Override public Object getItem(int p) { return shown.get(p); }
                @Override public long getItemId(int p) { return shown.get(p); }
                @Override public View getView(int p, View old, ViewGroup parent) {
                    final int k = shown.get(p);
                    final View r = nameRow(k < plain.size() ? plain.get(k) : "", "Give", ctl && row == k,
                            v -> { tap(v); send(GIVE, k, null); });
                    r.setLayoutParams(new ListView.LayoutParams(ListView.LayoutParams.MATCH_PARENT, px(52)));
                    return r;
                }
            };
            list.setAdapter(adapter);
            final LinearLayout.LayoutParams ll = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1);
            body.addView(list, ll);
            final Rail rail = new Rail(act);
            final LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(px(22), LinearLayout.LayoutParams.MATCH_PARENT);
            rl.leftMargin = px(6);
            body.addView(rail, rl);
            final LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1);
            bl.topMargin = px(12);
            col.addView(body, bl);
            final TextView empty = note(""); empty.setTag("empty");
            col.addView(empty);
            content.addView(col, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        }
        // (Magic / All as the front end has it)
        final View segV = content.findViewWithTag("seg");
        if (segV instanceof LinearLayout) {
            final LinearLayout seg = (LinearLayout) segV;
            for (int i = 0; i < seg.getChildCount(); ++i) {
                final TextView t = (TextView) seg.getChildAt(i);
                final boolean on = (i == 0) == magic;
                t.setTextColor(on ? NAVY : SOFT);
                t.setBackground(on ? Screens.round(GOLD, 18 * dp) : null);
            }
        }
        filter();
        adapter.notifyDataSetChanged();
        final TextView empty = content.findViewWithTag("empty");
        if (empty != null) {
            empty.setText(plain.isEmpty() ? "The game's items aren't prepared yet: Menu › System › Rescan Game Files makes them."
                    : shown.isEmpty() ? "No item's name has \"" + find.trim() + "\" in it." : "");
            empty.setVisibility(plain.isEmpty() || shown.isEmpty() ? VISIBLE : GONE);
        }
        // (a controller's row kept in sight)
        final int at = shown.indexOf(row);
        if (at >= 0 && controllerUsed() && (at < list.getFirstVisiblePosition() || at > list.getLastVisiblePosition()))
            list.setSelection(at);
    }

    private void filter() {
        shown.clear();
        final String q = find.trim().toLowerCase(Locale.ROOT);
        for (int i = 0; i < plain.size(); ++i)
            if (q.isEmpty() || plain.get(i).toLowerCase(Locale.ROOT).contains(q)) shown.add(i);
    }

    /** The A-Z rail: a touch (or a drag down it) goes to the first item of that letter. */
    private final class Rail extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        Rail(Context c) {
            super(c);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(11 * getResources().getDisplayMetrics().scaledDensity);
            p.setColor(DIM);
            setContentDescription("A to Z");
        }

        @Override
        protected void onDraw(Canvas c) {
            final float h = getHeight() - 8 * dp, step = h / 26f;
            for (int i = 0; i < 26; ++i)
                c.drawText(String.valueOf((char) ('A' + i)), getWidth() / 2f, 4 * dp + step * (i + 0.75f), p);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (e.getAction() == MotionEvent.ACTION_DOWN || e.getAction() == MotionEvent.ACTION_MOVE) {
                final int k = Math.max(0, Math.min(25, (int) ((e.getY() - 4 * dp) / ((getHeight() - 8 * dp) / 26f))));
                final char letter = (char) ('a' + k);
                for (int i = 0; i < shown.size(); ++i) {
                    final String n = plain.get(shown.get(i));
                    if (!n.isEmpty() && Character.toLowerCase(n.charAt(0)) >= letter) {
                        if (list != null) list.setSelection(i);
                        break;
                    }
                }
                return true;
            }
            return e.getAction() == MotionEvent.ACTION_UP;
        }
    }

    // ---- Typing a value or the name: Android's own box (the front end has said which: its "kb" line)

    private void typing() {
        if (kb == -1) {
            boxDone = -99;
            closeBox();
            return;
        }
        if (box != null && boxFor == kb) return;
        if (box == null && kb == boxDone) return;
        closeBox();
        final boolean name = kb == -2;
        final Field f = !name && kb >= 0 && kb < fields.size() ? fields.get(kb) : null;
        if (!name && f == null) return;
        final String whoName = member >= 0 && member < names.length ? names[member] : "";
        // (Tom, 2026-12-04, his RG DS: on a second screen's presentation a dialog of the activity's isn't that
        // screen's, and the presentation's window takes no focus - the box drawn here, that window focusable while
        // it is up, so the keyboard comes)
        final boolean inline = act.getWindow() != null && getWindowToken() != null
                && getWindowToken() != act.getWindow().getDecorView().getWindowToken();
        final Dialog dlg = inline ? null : new Dialog(act);
        if (dlg != null) dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        final Box d = new Box(dlg);
        final LinearLayout card = new LinearLayout(act);
        card.setOrientation(LinearLayout.VERTICAL);
        final GradientDrawable cb = Screens.round(SURFACE, 24 * dp);
        cb.setStroke(Math.max(1, px(1)), KEY);
        card.setBackground(cb);
        card.setPadding(px(24), px(22), px(24), px(16));
        final TextView t = Screens.text(act, 18, GOLD, true);
        t.setText(name ? "Name" : f.label);
        card.addView(t);
        final TextView sub = Screens.text(act, 13, SOFT, false);
        final NumberFormat nf = NumberFormat.getIntegerInstance(Locale.US);
        sub.setText(name ? whoName + " · 15 letters at most"
                : whoName + " · " + (limits ? "the game's limits: " : "up to what the save holds: ") + nf.format(f.lo)
                + " - " + nf.format(f.hi) + (limits ? " (Game's Limits off goes past them)" : ""));
        sub.setPadding(0, px(8), 0, px(12));
        card.addView(sub);
        final TextView lab = Screens.text(act, 12, DIM, false);
        lab.setText(name ? "Name" : "Value");
        lab.setPadding(0, 0, 0, px(4));
        card.addView(lab);
        final EditText e = new EditText(act);
        e.setSingleLine(true);
        e.setTextColor(CREAM);
        e.setTextSize(18);
        final GradientDrawable eb = Screens.round(NAVY, 8 * dp);
        eb.setStroke(px(2), GOLD);
        e.setBackground(eb);
        e.setPadding(px(12), 0, px(12), 0);
        if (name) {
            e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
                    | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            e.setFilters(new InputFilter[] {NAME_CHARS, new InputFilter.LengthFilter(15)});
            e.setText(kbText.isEmpty() ? whoName : kbText);
        } else {
            e.setInputType(InputType.TYPE_CLASS_NUMBER);
            e.setFilters(new InputFilter[] {new InputFilter.LengthFilter(10)});
            e.setText(kbText.isEmpty() ? Long.toString(f.value) : kbText);
        }
        e.setSelectAllOnFocus(true);
        e.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        card.addView(e, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, px(48)));
        final int forKb = kb;
        final Runnable set = () -> {
            final String v = e.getText().toString().trim();
            box = null;
            boxDone = forKb;
            d.dismiss();
            if (name) send(NAME, 0, v);
            else if (v.isEmpty()) send(CANCEL, 0, null);
            else send(SET, forKb, v);
        };
        e.setOnEditorActionListener((v, id, ev) -> {
            set.run();
            return true;
        });
        final LinearLayout buttons = new LinearLayout(act);
        buttons.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        buttons.setPadding(0, px(14), 0, 0);
        final TextView cancel = Screens.text(act, 14, GOLD, true);
        cancel.setText("Cancel");
        cancel.setGravity(Gravity.CENTER);
        cancel.setPadding(px(18), 0, px(18), 0);
        cancel.setOnClickListener(v -> d.cancel());
        buttons.addView(cancel, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, px(40)));
        final TextView ok = pill("Set", true);
        ok.setOnClickListener(v -> { tap(v); set.run(); });
        buttons.addView(ok, wrap(px(8), 0));
        card.addView(buttons, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        d.onCancel = () -> {
            if (box == d) {
                box = null;
                boxDone = forKb;
                send(CANCEL, 0, null);
            }
        };
        if (dlg == null) {
            final FrameLayout over = new FrameLayout(act);
            over.setBackgroundColor(0xA004060E);
            over.setClickable(true);
            over.setOnClickListener(v -> d.cancel());
            card.setClickable(true);
            final FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    Math.min(px(400), getWidth() - px(32)), ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER_HORIZONTAL | Gravity.TOP);
            lp.topMargin = px(24);
            over.addView(card, lp);
            addView(over, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            d.over = over;
            box = d;
            boxFor = kb;
            if (act instanceof GoldBoxActivity) ((GoldBoxActivity) act).secondFocusable(true);
            e.requestFocus();
            e.postDelayed(() -> {
                final android.view.inputmethod.InputMethodManager m = (android.view.inputmethod.InputMethodManager)
                        act.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (m != null && box == d) m.showSoftInput(e, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
            }, 200);
            return;
        }
        dlg.setContentView(card);
        dlg.setOnCancelListener(x -> d.onCancel.run());
        final Window w = dlg.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(0x00000000));
            w.setLayout(Math.min(px(400), getResources().getDisplayMetrics().widthPixels - px(32)),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        box = d;
        boxFor = kb;
        dlg.show();
        e.requestFocus();
    }

    /** The typing box: Android's dialog, or (on a second screen's presentation) a card over the editor. */
    private final class Box {
        final Dialog dlg;
        View over;
        Runnable onCancel;

        Box(Dialog d) { dlg = d; }

        void dismiss() {
            if (dlg != null) dlg.dismiss();
            else gone();
        }

        void cancel() {
            if (dlg != null) {
                dlg.cancel();
                return;
            }
            gone();
            if (onCancel != null) onCancel.run();
        }

        private void gone() {
            if (over == null || over.getParent() == null) return;
            hideKeys(over);
            removeView(over);
            if (act instanceof GoldBoxActivity) ((GoldBoxActivity) act).secondFocusable(false);
        }
    }

    private void closeBox() {
        if (box == null) return;
        final Box d = box;
        box = null;
        boxFor = -1;
        d.dismiss();
    }

    // ---- Bits

    private void tap(View v) { v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY); }

    private void hideKeys(View v) {
        final android.view.inputmethod.InputMethodManager m =
                (android.view.inputmethod.InputMethodManager) act.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (m != null) m.hideSoftInputFromWindow(v.getWindowToken(), 0);
    }

    private TextView pill(String label, boolean filled) {
        final TextView b = Screens.text(act, 14, filled ? NAVY : CREAM, true);
        b.setText(label);
        b.setGravity(Gravity.CENTER);
        b.setSingleLine(true);
        b.setMinHeight(px(36));
        b.setPadding(px(14), 0, px(14), 0);
        final GradientDrawable d = Screens.round(filled ? GOLD : 0x00000000, 18 * dp);
        if (!filled) d.setStroke(Math.max(1, px(1)), label.equals("Undo All") ? GOLD : LINE);
        b.setBackground(d);
        if (label.equals("Undo All")) b.setTextColor(GOLD);
        return b;
    }

    private GradientDrawable chosenBox(float r) {
        final GradientDrawable d = Screens.round(KEY, r * dp);
        d.setStroke(px(2), CREAM);
        return d;
    }

    private static LinearLayout.LayoutParams wrap(int left, int top) {
        final LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        l.leftMargin = left;
        l.topMargin = top;
        return l;
    }

    private static LinearLayout.LayoutParams sized(int w, int h, int left) {
        final LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(w, h);
        l.leftMargin = left;
        return l;
    }

    /** A line along a view's foot (a row's rule, a tab's gold mark). */
    private static final class Underline extends android.graphics.drawable.Drawable {
        private final Paint p = new Paint();
        private final int h;

        Underline(int colour, int h) {
            p.setColor(colour);
            this.h = h;
        }

        @Override public void draw(Canvas c) {
            final android.graphics.Rect b = getBounds();
            c.drawRect(b.left, b.bottom - h, b.right, b.bottom, p);
        }

        @Override public void setAlpha(int a) {}
        @Override public void setColorFilter(android.graphics.ColorFilter f) {}
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    /** A switch, Material's shape (as the menu's). */
    private final class Toggle extends View {
        boolean on;

        Toggle(Context c) {
            super(c);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override
        protected void onDraw(Canvas c) {
            final float w = getWidth(), h = getHeight(), r = h / 2;
            final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(on ? GOLD : 0xFF3A4A86);
            c.drawRoundRect(new RectF(0, 0, w, h), r, r, p);
            p.setColor(on ? NAVY : 0xFF9AA3C2);
            c.drawCircle(on ? w - r : r, r, r - 3 * dp, p);
        }
    }

    /** The back arrow (gold). */
    private final class Arrow extends View {
        Arrow(Context c) {
            super(c);
            setClickable(true);
        }

        @Override
        protected void onDraw(Canvas c) {
            final float cx = getWidth() / 2f, cy = getHeight() / 2f, u = 7 * dp;
            final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(GOLD);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2 * dp);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            final Path path = new Path();
            path.moveTo(cx + u * 0.4f, cy - u);
            path.lineTo(cx - u * 0.6f, cy);
            path.lineTo(cx + u * 0.4f, cy + u);
            c.drawPath(path, p);
        }
    }

    /** A row of views that wraps onto more lines when it runs out of width (an item's actions). */
    private static final class FlowRow extends ViewGroup {
        private final int gap;

        FlowRow(Context c, int gap) {
            super(c);
            this.gap = gap;
        }

        @Override
        protected void onMeasure(int ws, int hs) {
            final int max = MeasureSpec.getSize(ws);
            int x = 0, y = 0, line = 0;
            for (int i = 0; i < getChildCount(); ++i) {
                final View v = getChildAt(i);
                v.measure(MeasureSpec.makeMeasureSpec(max, MeasureSpec.AT_MOST), MeasureSpec.makeMeasureSpec(0,
                        MeasureSpec.UNSPECIFIED));
                if (x > 0 && x + v.getMeasuredWidth() > max) {
                    x = 0;
                    y += line + gap;
                    line = 0;
                }
                x += v.getMeasuredWidth() + gap;
                line = Math.max(line, v.getMeasuredHeight());
            }
            setMeasuredDimension(max, y + line);
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            final int max = r - l;
            int x = 0, y = 0, line = 0;
            for (int i = 0; i < getChildCount(); ++i) {
                final View v = getChildAt(i);
                if (x > 0 && x + v.getMeasuredWidth() > max) {
                    x = 0;
                    y += line + gap;
                    line = 0;
                }
                v.layout(x, y, x + v.getMeasuredWidth(), y + v.getMeasuredHeight());
                x += v.getMeasuredWidth() + gap;
                line = Math.max(line, v.getMeasuredHeight());
            }
        }
    }
}
