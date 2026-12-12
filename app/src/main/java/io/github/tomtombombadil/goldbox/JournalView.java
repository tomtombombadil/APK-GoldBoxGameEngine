package io.github.tomtombombadil.goldbox;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * A journal entry, Android's own (Tom, 2026-11-25 afternoon - part of the glow-up): the game's "X Width  B Back"
 * line and its entry number / % line are gone. A text entry: Android's type (Display › Journal Font) on a page in a
 * scrolling pop-up. A picture entry: an image viewer - it opens fitted whole; pinch to zoom, drag to pan, double-tap
 * to zoom in and back to fit. X (fit / the width) and B (close) as round buttons, shown only with a controller.
 *
 * The front end's channel 5: "journal\t<title>\t<font>\n", then a line a piece - "T\t<text, line breaks as \x1f>"
 * or "P\t<path>\t<w>\t<h>" (a picture it saved); "" closes. Closing here: nativeMenu op 15 (its B).
 */
final class JournalView extends FrameLayout {

    static final int OP_CLOSE = 15;
    private static final int PAPER = 0xFFF3EAD3, INK = 0xFF2A2116;
    // Display › Journal Font: Journal, Book, Serif, Plain (assets/fonts; Plain is Android's own Roboto)
    private static final String[] FONTS = {"fonts/Fondamento-Italic.ttf", "fonts/Alegreya-Italic.ttf",
            "fonts/LiberationSerif-Regular.ttf", null};

    private final float dp;
    private final TextView title;
    private final FrameLayout body;
    private final LinearLayout hints;
    private boolean up, controller;
    private String last = "";
    private ScrollView scroll;          // a text entry (or mixed): its scroller
    private ZoomImage zoom;             // a picture entry: its viewer (or a picture opened from a mixed entry)
    private boolean zoomOverScroll;     // (that picture opened over the scroller: B / Back go back to it)
    private final List<Bitmap> bitmaps = new ArrayList<>();

    JournalView(Context c) {
        super(c);
        dp = c.getResources().getDisplayMetrics().density;
        setVisibility(GONE);
        setBackgroundColor(0xFF060A18);
        setClickable(true);             // (the game under it gets nothing)

        final LinearLayout col = new LinearLayout(c);
        col.setOrientation(LinearLayout.VERTICAL);
        addView(col, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // The bar: the entry's name, the close button
        bar = new LinearLayout(c);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(0xFF0B1024);
        bar.setPadding(px(20), px(6), px(8), px(6));
        title = new TextView(c);
        title.setTextColor(0xFFF0E6C8);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setSingleLine(true);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        bar.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        // (two screens - Tom, 2026-12-04: the journal on either, this button moving it; shown only then)
        mover = new TextView(c);
        mover.setText("⇅");
        mover.setTextColor(0xFFE8B840);
        mover.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        mover.setGravity(Gravity.CENTER);
        mover.setContentDescription("Move the journal to the other screen");
        mover.setVisibility(GONE);
        mover.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            if (move != null) move.run();
        });
        bar.addView(mover, new LinearLayout.LayoutParams(px(48), px(48)));
        final TextView close = new TextView(c);
        close.setText("✕");
        close.setTextColor(0xFFE8B840);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        close.setGravity(Gravity.CENTER);
        close.setContentDescription("Close the journal entry");
        close.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            back();
        });
        bar.addView(close, new LinearLayout.LayoutParams(px(48), px(48)));
        col.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        body = new FrameLayout(c);
        col.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        // X and B, round - a controller's only
        hints = new LinearLayout(c);
        hints.setOrientation(LinearLayout.HORIZONTAL);
        hints.setGravity(Gravity.CENTER_VERTICAL);
        hints.setPadding(px(12), px(8), px(12), px(8));
        hints.setBackground(round(0xE00B1024, px(24)));
        final LayoutParams hl = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.END);
        hl.setMargins(px(16), px(16), px(16), px(16));
        addView(hints, hl);
        hints.setVisibility(GONE);
    }

    private final TextView mover;
    private final LinearLayout bar;
    private Runnable move;

    /** Two screens: the button that moves the journal to the other one (null: one screen - no button). */
    void setMover(Runnable r) {
        move = r;
        mover.setVisibility(r == null ? GONE : VISIBLE);
    }

    private int px(float v) { return Math.round(v * dp); }

    private static GradientDrawable round(int colour, float r) {
        final GradientDrawable d = new GradientDrawable();
        d.setColor(colour);
        d.setCornerRadius(r);
        return d;
    }

    boolean isUp() { return up; }

    /** A controller in use (its X / B shown) or a touch. */
    void controller(boolean on) {
        controller = on;
        showHints();
    }

    private void showHints() {
        hints.removeAllViews();
        if (!up || !controller) {
            hints.setVisibility(GONE);
            return;
        }
        if (zoom != null) hint("X", zoomFitted() ? "Width" : "Fit");
        hint("B", zoomOverScroll ? "Back" : "Close");
        hints.setVisibility(VISIBLE);
    }

    private void hint(String key, String words) {
        final TextView k = new TextView(getContext());
        k.setText(key);
        k.setTextColor(0xFF0B1024);
        k.setTypeface(Typeface.DEFAULT_BOLD);
        k.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        k.setGravity(Gravity.CENTER);
        final GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(0xFFE8B840);
        k.setBackground(d);
        final LinearLayout.LayoutParams kl = new LinearLayout.LayoutParams(px(30), px(30));
        kl.leftMargin = hints.getChildCount() > 0 ? px(16) : 0;
        hints.addView(k, kl);
        final TextView w = new TextView(getContext());
        w.setText(words);
        w.setTextColor(0xFFF0E6C8);
        w.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        w.setPadding(px(8), 0, 0, 0);
        hints.addView(w);
    }

    /**
     * Two screens (Tom, 2026-12-07: "map on whichever screen it will appear larger", the legend on the other): the
     * Map Markers view in two views - this one shows the map alone (1) or the key alone (2), the two tied by the
     * link they share; 0: the whole view here.
     */
    void setPart(int part, MarkLink link) {
        if (part != this.part || link != shared) last = "";
        this.part = part;
        shared = link;
    }

    private int part;
    private MarkLink shared;

    /** What ties a map to its key: the map's picture, the key's entries, the markers between them. */
    static final class MarkLink {
        ZoomImage zi;
        List<TextView> entries;
        ScrollView sv;
        List<int[]> marks = new ArrayList<>();
        int gx, gy, sq;
        float dp = 1;

        void light(TextView tv) {
            if (entries == null) return;
            for (TextView e : entries) e.setBackgroundColor(0);
            tv.setBackground(round(0x33E8B840, Math.round(6 * dp)));
            final List<RectF> boxes = new ArrayList<>();
            for (int[] k : marks)
                if (labelHas((String) tv.getTag(), k[2]))
                    boxes.add(new RectF(gx + k[0] * sq, gy + k[1] * sq, gx + (k[0] + 1) * sq, gy + (k[1] + 1) * sq));
            if (zi != null) zi.light(boxes);
        }

        /** A tap on the map, in its picture's pixels: the nearest marked square within about a square. */
        void tap(float bx, float by) {
            if (sq <= 0 || entries == null || sv == null) return;
            final float u = (bx - gx) / sq, v = (by - gy) / sq;
            int[] best = null;
            float bd = 1.2f * 1.2f;
            for (int[] k : marks) {
                final float du = k[0] + 0.5f - u, dv = k[1] + 0.5f - v;
                final float d2 = du * du + dv * dv;
                if (d2 < bd) {
                    bd = d2;
                    best = k;
                }
            }
            if (best == null) return;
            for (TextView tv : entries)
                if (labelHas((String) tv.getTag(), best[2])) {
                    sv.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    light(tv);
                    final int top = tv.getTop();
                    final ScrollView s = sv;
                    s.post(() -> s.smoothScrollTo(0, Math.max(0, top - Math.round(8 * dp))));
                    return;
                }
        }
    }

    /** The front end's text: an entry, or "" (closed there). */
    void update(byte[] t) {
        final String s = new String(t, StandardCharsets.UTF_8);
        if (s.isEmpty()) {
            hide();
            return;
        }
        if (s.equals(last) && up) return;
        last = s;
        clear();
        final String[] lines = s.split("\n");
        final String[] head = lines[0].split("\t", -1);
        title.setText(head.length > 1 ? head[1] : "Journal");
        int font = 0;
        try {
            if (head.length > 2) font = Integer.parseInt(head[2].trim());
        } catch (NumberFormatException ignored) {
            font = 0;
        }
        final Typeface face = typeface(font);
        // (a cluebook map's key - the front end's "Key: <area>" / "Map Key": a numbered list, not a book's page)
        final String name = head.length > 1 ? head[1] : "";
        final boolean key = name.equals("Map Key") || name.startsWith("Key: ") || name.startsWith("Map Markers");
        int texts = 0;
        String[] mapLine = null;        // (the Map Markers view: the map's picture beside the key)
        String[] bookLine = null;       // (a cluebook with no words: its key's page beside the map instead)
        final List<int[]> marks = new ArrayList<>();    // (the map's numbered markers: square x, y, number)
        final List<String[]> parts = new ArrayList<>();
        for (int i = 1; i < lines.length; ++i) {
            final String[] f = lines[i].split("\t", -1);
            if (f.length >= 2 && f[0].equals("T")) {
                parts.add(f);
                ++texts;
            } else if (f.length >= 11 && f[0].equals("M")) {
                mapLine = f;
            } else if (f.length >= 6 && f[0].equals("B")) {
                bookLine = f;
            } else if (f.length >= 4 && f[0].equals("N")) {
                try {
                    marks.add(new int[] {Integer.parseInt(f[1].trim()), Integer.parseInt(f[2].trim()), Integer.parseInt(f[3].trim())});
                } catch (NumberFormatException ignored) {
                    // (a line that isn't a marker)
                }
            } else if (f.length >= 4 && f[0].equals("P")) {
                parts.add(f);
            }
        }
        if (key && mapLine != null && (texts > 0 || bookLine != null) && markers(mapLine, parts, name, bookLine, marks)) {
            // (the Map Markers view is up)
        } else if (texts == 0 && parts.size() == 1) {
            // (one picture: the viewer, fitted whole)
            final Bitmap b = load(parts.get(0)[1]);
            if (b != null) {
                zoom = new ZoomImage(getContext(), b);
                body.addView(zoom, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            }
        } else {
            // (text - and any pictures with it - on a page that scrolls; a picture's tap opens it in the viewer)
            scroll = new ScrollView(getContext());
            scroll.setFillViewport(true);
            final LinearLayout page = new LinearLayout(getContext());
            page.setOrientation(LinearLayout.VERTICAL);
            page.setBackground(round(PAPER, px(6)));
            page.setPadding(px(22), px(18), px(22), px(26));
            for (String[] f : parts) {
                if (f[0].equals("T")) {
                    final TextView tv = new TextView(getContext());
                    tv.setTextColor(INK);
                    tv.setTypeface(face);
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, font == 0 ? 19 : 18);
                    final String words = f[1].replace('\u001f', '\n').trim();
                    tv.setText(key ? numbered(words, tv.getPaint()) : paragraphs(words, px(28)));
                    tv.setLineSpacing(0, 1.2f);
                    tv.setTextIsSelectable(false);
                    page.addView(tv);
                } else {
                    final Bitmap b = load(f[1]);
                    if (b == null) continue;
                    final ImageView iv = new ImageView(getContext());
                    iv.setImageBitmap(b);
                    iv.setAdjustViewBounds(true);
                    iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    iv.setContentDescription("A picture from the journal: tap to zoom");
                    iv.setOnClickListener(v -> openPicture(b));
                    final LinearLayout.LayoutParams il = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT);
                    il.topMargin = il.bottomMargin = px(10);
                    page.addView(iv, il);
                }
            }
            final FrameLayout holder = new FrameLayout(getContext());
            holder.setPadding(px(12), px(12), px(12), px(12));
            // (a readable measure: no wider than about 70 characters of the type)
            final LayoutParams pl = new LayoutParams(Math.min(px(720), getResources().getDisplayMetrics().widthPixels - px(24)),
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL);
            holder.addView(page, pl);
            scroll.addView(holder);
            body.addView(scroll, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        up = true;
        setVisibility(VISIBLE);
        bringToFront();
        showHints();
    }

    /**
     * The Map Markers view (Tom, 2026-12-07: "the markers are pretty illegible ... there's no substitute for size"):
     * the map as large as it goes at the left - the screen's height, at most two thirds of its width - and the key in
     * a scrolling list at the right; upright the map on top (at most two thirds of the height), the key under it. The
     * map takes a pinch, a drag and a double-tap of its own. It covers the game; closing it puts everything back as
     * it was. The front end's "M" line: the cluebook picture's file, the part shown (x, y, w, h), light paper turned
     * dark (1), a square's size, the middle of the party's square from that part's corner, and the party's step
     * ((dx + 1) * 3 + dy + 1).
     */
    private boolean markers(String[] m, List<String[]> parts, String name, String[] book, List<int[]> marks) {
        final Bitmap map = mapPicture(m);
        if (map == null) return false;
        bitmaps.add(map);
        final Context c = getContext();
        final MarkLink link = part != 0 && shared != null ? shared : new MarkLink();
        link.dp = dp;
        link.marks = marks;
        try {
            if (m.length >= 13) {
                link.sq = Integer.parseInt(m[7].trim());
                link.gx = Integer.parseInt(m[11].trim());
                link.gy = Integer.parseInt(m[12].trim());
            }
        } catch (NumberFormatException e) {
            link.sq = 0;
        }
        if (part == 1) {
            // (two screens, this one the map's: the map alone under the bar - its name there, and the close button)
            mover.setVisibility(GONE);
            final ZoomImage only = new ZoomImage(c, map);
            only.setBackgroundColor(0xFF000000);
            only.setContentDescription("The map: pinch to zoom, drag to move it, double-tap to zoom");
            only.tapper = link::tap;
            link.zi = only;
            body.addView(only, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            return true;
        }
        bar.setVisibility(GONE);        // (its name and close button stand over the key: the map has the full height)
        final ViewGroup split = part == 2 ? new FrameLayout(c) : new Split(c, (float) map.getWidth() / map.getHeight());
        final ZoomImage zi = part == 2 ? null : new ZoomImage(c, map);
        if (zi != null) {
            zi.setBackgroundColor(0xFF000000);
            zi.setContentDescription("The map: pinch to zoom, drag to move it, double-tap to zoom");
            zi.tapper = link::tap;
            link.zi = zi;
            split.addView(zi);
        }

        final LinearLayout col = new LinearLayout(c);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setBackgroundColor(0xFF141B36);
        final LinearLayout head = new LinearLayout(c);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setBackgroundColor(0xFF0B1024);
        head.setPadding(px(16), px(4), px(4), px(4));
        final LinearLayout names = new LinearLayout(c);
        names.setOrientation(LinearLayout.VERTICAL);
        final TextView t1 = new TextView(c);
        t1.setText("Map Markers");
        t1.setTextColor(0xFFE8B840);
        t1.setTypeface(Typeface.DEFAULT_BOLD);
        t1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        t1.setSingleLine(true);
        names.addView(t1);
        final int colon = name.indexOf(": ");
        if (colon > 0) {
            final TextView t2 = new TextView(c);
            t2.setText(name.substring(colon + 2));
            t2.setTextColor(0xFFB9B08F);
            t2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            t2.setSingleLine(true);
            t2.setEllipsize(android.text.TextUtils.TruncateAt.END);
            names.addView(t2);
        }
        head.addView(names, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (move != null && part == 0) {
            final TextView mv = new TextView(c);
            mv.setText("⇅");
            mv.setTextColor(0xFFE8B840);
            mv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            mv.setGravity(Gravity.CENTER);
            mv.setContentDescription("Move the map markers to the other screen");
            mv.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                if (move != null) move.run();
            });
            head.addView(mv, new LinearLayout.LayoutParams(px(48), px(48)));
        }
        final TextView close = new TextView(c);
        close.setText("✕");
        close.setTextColor(0xFFE8B840);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        close.setGravity(Gravity.CENTER);
        close.setContentDescription("Close the map markers");
        close.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            back();
        });
        head.addView(close, new LinearLayout.LayoutParams(px(48), px(48)));
        col.addView(head, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (book != null) {
            // (a cluebook with no words - GOG Secret / Gateway; Tom, 2026-12-07: the book's own page here, with a
            // pinch and a drag of its own, opened one column wide where this map's entries start)
            final FrameLayout holder = new FrameLayout(c);
            holder.setBackgroundColor(0xFF141B36);
            col.addView(holder, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
            split.addView(col);
            body.addView(split, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            bookPage(holder, book);
            return true;
        }
        scroll = new ScrollView(c);
        final LinearLayout list = new LinearLayout(c);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(px(16), px(12), px(16), px(24));
        // (an entry a view of its own: a tap on it lights its squares on the map, a tap on a marker's square brings
        // its entry up - Tom, 2026-12-07)
        final List<TextView> entries = new ArrayList<>();
        for (String[] f : parts) {
            if (!f[0].equals("T")) continue;
            for (String item : f[1].replace('\u001f', '\n').trim().split("\n\\s*\n")) {
                if (item.trim().isEmpty()) continue;
                final TextView tv = new TextView(c);
                tv.setTextColor(0xFFF0E6C8);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                tv.setText(numbered(item.trim(), tv.getPaint()));
                tv.setLineSpacing(0, 1.25f);
                tv.setPadding(px(6), px(5), px(6), px(5));
                final int gap = item.trim().indexOf("  ");
                tv.setTag(gap > 0 && gap <= 8 ? item.trim().substring(0, gap) : "");
                entries.add(tv);
                list.addView(tv);
            }
        }
        scroll.addView(list);
        link.entries = entries;
        link.sv = scroll;
        if (link.sq > 0 && !marks.isEmpty()) {
            for (TextView tv : entries) {
                boolean any = false;
                for (int[] k : marks) any |= labelHas((String) tv.getTag(), k[2]);
                if (!any) continue;         // (a number not placed on the map: nothing to light)
                tv.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    link.light((TextView) v);
                });
            }
        }
        col.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        split.addView(col);
        body.addView(split, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return true;
    }

    private static final java.util.regex.Pattern RANGE = java.util.regex.Pattern.compile("^\\s*(\\d+)\\s*-\\s*(\\d+)\\s*$"),
            LEAD = java.util.regex.Pattern.compile("^\\s*(\\d+)");

    /**
     * Whether a key entry's label - "7", "14,15", "1-6", "49a", or a letter alone ("B": the engine's mark 1000 + its
     * capital - Secret's Mines' B, C, J, M, U) - is for that number.
     */
    static boolean labelHas(String label, int n) {
        if (label == null) return false;
        for (String part : label.split(",")) {
            final String t = part.trim();
            if (t.length() == 1 && Character.isLetter(t.charAt(0))) {
                if (n == 1000 + Character.toUpperCase(t.charAt(0))) return true;
                continue;
            }
            final java.util.regex.Matcher r = RANGE.matcher(part);
            if (r.matches()) {
                if (n >= Integer.parseInt(r.group(1)) && n <= Integer.parseInt(r.group(2))) return true;
                continue;
            }
            final java.util.regex.Matcher d = LEAD.matcher(part);
            if (d.find() && Integer.parseInt(d.group(1)) == n) return true;
        }
        return false;
    }

    private int bookTurn;       // (a page being rendered for a view since closed is dropped)

    /**
     * The key's page of the player's own cluebook, in the Map Markers view. The front end's "B" line: the PDF, its
     * page (from 1), the key column's left and right edges and the first entry's top in thousandths of that page. A
     * scan of an open book (two pages a PDF page): the half the column is in. Rendered off the screen's thread.
     */
    private void bookPage(final FrameLayout holder, String[] b) {
        final String path = b[1];
        final int page, x0, x1, top;
        try {
            page = Integer.parseInt(b[2].trim());
            x0 = Integer.parseInt(b[3].trim());
            x1 = Integer.parseInt(b[4].trim());
            top = Integer.parseInt(b[5].trim());
        } catch (NumberFormatException e) {
            return;
        }
        final int turn = ++bookTurn;
        new Thread(() -> {
            Bitmap bmp = null;
            float fx0 = x0 / 1000f, fx1 = x1 / 1000f;
            final float fy = top / 1000f;
            try (android.os.ParcelFileDescriptor fd = android.os.ParcelFileDescriptor.open(new java.io.File(path),
                    android.os.ParcelFileDescriptor.MODE_READ_ONLY);
                 android.graphics.pdf.PdfRenderer r = new android.graphics.pdf.PdfRenderer(fd)) {
                if (page >= 1 && page <= r.getPageCount()) {
                    try (android.graphics.pdf.PdfRenderer.Page p = r.openPage(page - 1)) {
                        final float pw = p.getWidth(), ph = p.getHeight();
                        final boolean spread = pw > ph * 1.15f;
                        final boolean right = spread && (fx0 + fx1) / 2 >= 0.5f;
                        final float partW = spread ? pw / 2 : pw;
                        final int bw = 1800, bh = Math.max(1, Math.round(bw * ph / partW));
                        bmp = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
                        bmp.eraseColor(0xFFFFFFFF);
                        final Matrix mx = new Matrix();
                        mx.setScale(bw / partW, bh / ph);
                        if (right) mx.postTranslate(-bw, 0);
                        p.render(bmp, null, mx, android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                        if (spread) {
                            fx0 = (fx0 - (right ? 0.5f : 0)) * 2;
                            fx1 = (fx1 - (right ? 0.5f : 0)) * 2;
                        }
                    }
                }
            } catch (Exception | OutOfMemoryError e) {
                android.util.Log.w("GoldBox", "the cluebook's key page: " + e);
                bmp = null;
            }
            final Bitmap got = bmp;
            final float a = Math.max(0, fx0), z = Math.min(1, fx1);
            post(() -> {
                if (turn != bookTurn || !up || holder.getParent() == null) {
                    if (got != null) got.recycle();
                    return;
                }
                if (got == null) {
                    final TextView tv = new TextView(getContext());
                    tv.setText("This page of the cluebook could not be shown.");
                    tv.setTextColor(0xFFF0E6C8);
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                    tv.setPadding(px(16), px(16), px(16), px(16));
                    holder.addView(tv);
                    return;
                }
                bitmaps.add(got);
                final ZoomImage zi = new ZoomImage(getContext(), got);
                zi.setContentDescription("The cluebook's page: pinch to zoom, drag to move it, double-tap to zoom");
                if (z > a) zi.startAt(a, z, fy);
                holder.addView(zi, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            });
        }, "cluebook-page").start();
    }

    /** The map and the key: side by side on a wide screen (the map at most two thirds across), stacked on a tall one. */
    private static final class Split extends ViewGroup {
        private final float aspect;         // the map's width over its height
        private int mapW, mapH;
        private boolean wide;

        Split(Context c, float aspect) {
            super(c);
            this.aspect = aspect > 0 ? aspect : 1;
        }

        @Override
        protected void onMeasure(int ws, int hs) {
            final int w = MeasureSpec.getSize(ws), h = MeasureSpec.getSize(hs);
            setMeasuredDimension(w, h);
            if (getChildCount() < 2) return;
            wide = w >= h;
            if (wide) {
                mapH = h;
                mapW = Math.min(Math.round(h * aspect), w * 2 / 3);
                getChildAt(1).measure(MeasureSpec.makeMeasureSpec(w - mapW, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
            } else {
                mapW = w;
                mapH = Math.min(Math.round(w / aspect), h * 2 / 3);
                getChildAt(1).measure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(h - mapH, MeasureSpec.EXACTLY));
            }
            getChildAt(0).measure(MeasureSpec.makeMeasureSpec(mapW, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(mapH, MeasureSpec.EXACTLY));
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            if (getChildCount() < 2) return;
            getChildAt(0).layout(0, 0, mapW, mapH);
            if (wide) getChildAt(1).layout(mapW, 0, r - l, b - t);
            else getChildAt(1).layout(0, mapH, r - l, b - t);
        }
    }

    /**
     * The cluebook's map from the front end's own picture file ("CMI1", a square's size, the width and the height -
     * two bytes each, low first - then RGB): the part the "M" line names, light paper turned dark as the front end
     * turns it, the party's arrow drawn on its square.
     */
    static Bitmap mapPicture(String[] m) {
        try (java.io.RandomAccessFile f = new java.io.RandomAccessFile(m[1], "r")) {
            final int x = Integer.parseInt(m[2]), y = Integer.parseInt(m[3]), w = Integer.parseInt(m[4]),
                    h = Integer.parseInt(m[5]), sq = Integer.parseInt(m[7]), px = Integer.parseInt(m[8]),
                    py = Integer.parseInt(m[9]), dir = Integer.parseInt(m[10].trim());
            final boolean flip = m[6].equals("1");
            final byte[] head = new byte[10];
            f.readFully(head);
            if (head[0] != 'C' || head[1] != 'M' || head[2] != 'I' || head[3] != '1') return null;
            final int pw = (head[6] & 255) | (head[7] & 255) << 8, ph = (head[8] & 255) | (head[9] & 255) << 8;
            if (w <= 0 || h <= 0 || x < 0 || y < 0 || x + w > pw || y + h > ph || w > 4096 || h > 4096) return null;
            if (f.length() != 10L + (long) pw * ph * 3) return null;
            final int[] px32 = new int[w * h];
            final byte[] row = new byte[w * 3];
            for (int j = 0; j < h; ++j) {
                f.seek(10L + ((long) (y + j) * pw + x) * 3);
                f.readFully(row);
                for (int i = 0; i < w; ++i) {
                    int r = row[i * 3] & 255, g = row[i * 3 + 1] & 255, b = row[i * 3 + 2] & 255;
                    if (flip) {         // (each colour's lightness turned over, its hue kept - the front end's own sum)
                        final int l = (r * 3 + g * 6 + b) / 10, shift = 255 - 2 * l;
                        r = Math.max(0, Math.min(255, r + shift));
                        g = Math.max(0, Math.min(255, g + shift));
                        b = Math.max(0, Math.min(255, b + shift));
                    }
                    px32[j * w + i] = 0xFF000000 | r << 16 | g << 8 | b;
                }
            }
            final Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            bmp.setPixels(px32, 0, w, 0, 0, w, h);
            if (sq > 0 && px >= 0 && py >= 0 && px < w && py < h) {
                // The party's arrow: its square's middle, pointing the way the party faces
                final int dx = dir / 3 - 1, dy = dir % 3 - 1;
                final float a = sq * 0.40f;
                final android.graphics.Path p = new android.graphics.Path();
                p.moveTo(px + dx * a, py + dy * a);
                p.lineTo(px - dx * a - dy * a * 0.8f, py - dy * a + dx * a * 0.8f);
                p.lineTo(px - dx * a + dy * a * 0.8f, py - dy * a - dx * a * 0.8f);
                p.close();
                final Canvas cv = new Canvas(bmp);
                final Paint pt = new Paint(Paint.ANTI_ALIAS_FLAG);
                pt.setStyle(Paint.Style.FILL);
                pt.setColor(0xFF28FF28);
                cv.drawPath(p, pt);
                pt.setStyle(Paint.Style.STROKE);
                pt.setStrokeWidth(Math.max(2f, sq / 14f));
                pt.setStrokeJoin(Paint.Join.ROUND);
                pt.setColor(0xFF004000);
                cv.drawPath(p, pt);
            }
            return bmp;
        } catch (java.io.IOException | RuntimeException | OutOfMemoryError e) {
            return null;
        }
    }

    /**
     * A text piece as a book sets it (Tom, 2026-11-27: "indent the paragraphs and put a slight space between
     * paragraphs"): a line a paragraph, its first line indented, half a line between paragraphs; a line of
     * capitals (the entry's title, a heading) centred, not indented. A sentence the scan broke over two lines
     * (one ending mid-sentence, the next starting in lower case) is one paragraph again.
     */
    static CharSequence paragraphs(String text, int indent) {
        final List<String> paras = new ArrayList<>();
        for (String line : text.split("\n")) {
            final String l = line.trim();
            if (l.isEmpty()) continue;
            if (!paras.isEmpty()) {
                final String prev = paras.get(paras.size() - 1);
                final char last = prev.charAt(prev.length() - 1);
                final boolean open = Character.isLetter(last) || last == ',' || last == ';' || last == '-';
                if (open && Character.isLowerCase(l.charAt(0)) && !heading(prev)) {
                    paras.set(paras.size() - 1, last == '-' ? prev + l : prev + " " + l);
                    continue;
                }
            }
            paras.add(l);
        }
        // (spans set once the text is whole: a paragraph span must end at a line's end)
        final android.text.SpannableStringBuilder b = new android.text.SpannableStringBuilder();
        final int[] from = new int[paras.size()], to = new int[paras.size()];
        for (int i = 0; i < paras.size(); ++i) {
            from[i] = b.length();
            b.append(paras.get(i));
            if (i + 1 < paras.size()) b.append('\n');
            to[i] = b.length();
            if (i + 1 < paras.size()) b.append('\n');      // (the space between: an empty line, its type small)
        }
        for (int i = 0; i < paras.size(); ++i) {
            final String p = paras.get(i);
            if (i + 1 < paras.size())
                b.setSpan(new android.text.style.RelativeSizeSpan(0.45f), to[i], to[i] + 1,
                        android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            if (heading(p)) {
                b.setSpan(new android.text.style.AlignmentSpan.Standard(android.text.Layout.Alignment.ALIGN_CENTER),
                        from[i], to[i], android.text.Spanned.SPAN_PARAGRAPH);
            } else if (i > 0 && !heading(paras.get(i - 1))) {
                // (the first paragraph, and the first after a heading, start flush, as a book's)
                b.setSpan(new android.text.style.LeadingMarginSpan.Standard(indent, 0), from[i], to[i],
                        android.text.Spanned.SPAN_PARAGRAPH);
            }
        }
        return b;
    }

    /**
     * A map's key as a numbered list (Tom, 2026-11-30): every item flush left - nothing centred, no first-line
     * indent - its number first, and the item's following lines indented under its words (a hanging indent the
     * width of its number), half a line between items. Items come a blank line apart ("12  The words ...").
     */
    static CharSequence numbered(String text, android.text.TextPaint paint) {
        final List<String> items = new ArrayList<>();
        final StringBuilder cur = new StringBuilder();
        for (String line : text.split("\n", -1)) {
            final String l = line.trim();
            if (l.isEmpty()) {
                if (cur.length() > 0) items.add(cur.toString());
                cur.setLength(0);
                continue;
            }
            if (cur.length() > 0) cur.append(' ');
            cur.append(l);
        }
        if (cur.length() > 0) items.add(cur.toString());
        // (the text first, the spans after: a paragraph span ending at the text's end grows over whatever is appended
        // after it - each item's hang was carried on into every item below, adding up to the page's right side; Tom,
        // 2026-11-30)
        final android.text.SpannableStringBuilder b = new android.text.SpannableStringBuilder();
        final int[] from = new int[items.size()], to = new int[items.size()], hang = new int[items.size()];
        final List<Integer> gaps = new ArrayList<>();
        for (int i = 0; i < items.size(); ++i) {
            final String it = items.get(i);
            from[i] = b.length();
            b.append(it);
            if (i + 1 < items.size()) b.append('\n');
            to[i] = b.length();
            // (the hang: the number and the space after it, so a wrapped line starts under the item's words)
            final int gap = it.indexOf("  ");
            final String label = gap > 0 && gap <= 8 ? it.substring(0, gap + 2) : "";
            hang[i] = label.isEmpty() ? Math.round(paint.measureText("00  ")) : Math.round(paint.measureText(label));
            if (i + 1 < items.size()) {
                b.append('\n');            // (the space between: an empty line, its type small)
                gaps.add(b.length() - 1);
            }
        }
        for (int i = 0; i < items.size(); ++i)
            b.setSpan(new android.text.style.LeadingMarginSpan.Standard(0, hang[i]), from[i], to[i],
                    android.text.Spanned.SPAN_PARAGRAPH);
        for (int g : gaps)
            b.setSpan(new android.text.style.RelativeSizeSpan(0.45f), g, g + 1, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return b;
    }

    /** A heading: short, its letters capitals ("INTRODUCTION", "BJORN'S TALE"). */
    static boolean heading(String p) {
        if (p.length() > 70) return false;
        int up = 0, low = 0;
        for (int i = 0; i < p.length(); ++i) {
            final char c = p.charAt(i);
            if (Character.isUpperCase(c)) ++up;
            else if (Character.isLowerCase(c)) ++low;
        }
        return up >= 3 && low * 6 <= up;
    }

    private Typeface typeface(int font) {
        final String f = font >= 0 && font < FONTS.length ? FONTS[font] : FONTS[0];
        if (f == null) return Typeface.create("sans-serif", Typeface.NORMAL);
        try {
            return Screens.font(getContext(), f);
        } catch (RuntimeException e) {
            return Typeface.SERIF;
        }
    }

    private Bitmap load(String path) {
        try {
            final BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, o);
            int sample = 1;
            // (a texture's limit, and memory: at most 4096 on a side)
            while (Math.max(o.outWidth, o.outHeight) / sample > 4096) sample *= 2;
            final BitmapFactory.Options d = new BitmapFactory.Options();
            d.inSampleSize = sample;
            final Bitmap b = BitmapFactory.decodeFile(path, d);
            if (b != null) bitmaps.add(b);
            return b;
        } catch (OutOfMemoryError e) {
            return null;
        }
    }

    private void openPicture(Bitmap b) {
        zoom = new ZoomImage(getContext(), b);
        zoom.setBackgroundColor(0xFF060A18);
        zoomOverScroll = true;
        body.addView(zoom, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        showHints();
    }

    /** Back, B or the close button: a picture opened from the page back to the page; else the entry closed. */
    void back() {
        if (zoomOverScroll && zoom != null) {
            body.removeView(zoom);
            zoom = null;
            zoomOverScroll = false;
            showHints();
            return;
        }
        hide();
        GoldBoxActivity.nativeMenu(OP_CLOSE, 0, 0);
        if (closed != null) closed.run();
    }

    /** Told when this view is closed here (its X, Back, B): two screens' Map Markers view closes its other half. */
    Runnable closed;

    private void hide() {
        if (!up) return;
        up = false;
        last = "";
        setVisibility(GONE);
        clear();
        showHints();
    }

    private void clear() {
        bar.setVisibility(VISIBLE);
        mover.setVisibility(move == null ? GONE : VISIBLE);
        body.removeAllViews();
        scroll = null;
        zoom = null;
        zoomOverScroll = false;
        for (Bitmap b : bitmaps) b.recycle();
        bitmaps.clear();
    }

    private boolean zoomFitted() { return zoom == null || zoom.fitted(); }

    /** A controller's key while the entry is up (true: taken). */
    boolean key(KeyEvent e) {
        if (!up) return false;
        final int k = e.getKeyCode();
        final boolean down = e.getAction() == KeyEvent.ACTION_DOWN;
        switch (k) {
            case KeyEvent.KEYCODE_BACK:
            case KeyEvent.KEYCODE_BUTTON_B:
            case KeyEvent.KEYCODE_ESCAPE:
                if (!down && !e.isCanceled()) back();
                return true;
            case KeyEvent.KEYCODE_BUTTON_X:
                if (down && e.getRepeatCount() == 0 && zoom != null) {
                    zoom.toggleWidth();
                    showHints();
                }
                return true;
            case KeyEvent.KEYCODE_BUTTON_L1:
            case KeyEvent.KEYCODE_BUTTON_R1:
                if (down && zoom != null) zoom.zoomBy(k == KeyEvent.KEYCODE_BUTTON_R1 ? 1.25f : 0.8f);
                if (down) showHints();
                return true;
            case KeyEvent.KEYCODE_DPAD_UP:
            case KeyEvent.KEYCODE_DPAD_DOWN:
            case KeyEvent.KEYCODE_DPAD_LEFT:
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                if (down) {
                    final float step = 90 * dp;
                    final float dx = k == KeyEvent.KEYCODE_DPAD_LEFT ? -step : k == KeyEvent.KEYCODE_DPAD_RIGHT ? step : 0;
                    final float dy = k == KeyEvent.KEYCODE_DPAD_UP ? -step : k == KeyEvent.KEYCODE_DPAD_DOWN ? step : 0;
                    if (zoom != null) zoom.panBy(-dx, -dy);
                    else if (scroll != null) scroll.smoothScrollBy(0, Math.round(dy * 2));
                }
                return true;
            case KeyEvent.KEYCODE_BUTTON_A:
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
                // (A: a page down; at the end, nothing - B closes)
                if (down && scroll != null) scroll.smoothScrollBy(0, Math.round(scroll.getHeight() * 0.85f));
                return true;
            default:
                // (the rest of a controller's buttons: nothing while the entry is up)
                return KeyEvent.isGamepadButton(k);
        }
    }

    /** A controller's stick while the entry is up: pans / scrolls. */
    boolean motion(MotionEvent e) {
        if (!up) return false;
        final float x = e.getAxisValue(MotionEvent.AXIS_X), y = e.getAxisValue(MotionEvent.AXIS_Y);
        final float hx = e.getAxisValue(MotionEvent.AXIS_HAT_X), hy = e.getAxisValue(MotionEvent.AXIS_HAT_Y);
        final float ax = Math.abs(x) > 0.2f ? x : hx, ay = Math.abs(y) > 0.2f ? y : hy;
        if (Math.abs(ax) < 0.2f && Math.abs(ay) < 0.2f) return true;
        final float step = 24 * dp;
        if (zoom != null) zoom.panBy(-ax * step, -ay * step);
        else if (scroll != null) scroll.scrollBy(0, Math.round(ay * step * 2));
        return true;
    }

    /**
     * A picture: fitted whole at first; pinch to zoom (about the fingers), drag to pan, double-tap to zoom in there
     * and again back to fit. Never smaller than fitted, at most 6x a scan pixel.
     */
    static final class ZoomImage extends View {
        private final Bitmap bmp;
        private final Matrix m = new Matrix();
        private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        private final ScaleGestureDetector scaler;
        private final GestureDetector gestures;
        private float fit = 1, scale = 1;
        private boolean placed;
        private float startX0 = -1, startX1, startY;       // (startAt: fractions of the picture)
        /** A tap on the picture (the Map Markers view): where, in the picture's own pixels. */
        interface Tapper { void tap(float x, float y); }
        Tapper tapper;
        private List<RectF> lit = new ArrayList<>();        // (squares lit yellow, in the picture's pixels)
        private final android.graphics.Path litShape = new android.graphics.Path(), litOne = new android.graphics.Path();
        private final RectF litRect = new RectF();
        private final Paint litFill = new Paint(), litEdge = new Paint(Paint.ANTI_ALIAS_FLAG);
        private android.animation.ValueAnimator anim;
        /** A page turner (PdfView): a sideways swipe while fitted whole turns the page. */
        interface Pager { void turn(int dir); }
        Pager pager;

        ZoomImage(Context c, Bitmap b) {
            super(c);
            bmp = b;
            setContentDescription("A picture from the journal: pinch to zoom, drag to move it, double-tap to zoom");
            scaler = new ScaleGestureDetector(c, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override
                public boolean onScale(ScaleGestureDetector d) {
                    zoomAbout(d.getScaleFactor(), d.getFocusX(), d.getFocusY());
                    return true;
                }
            });
            gestures = new GestureDetector(c, new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onDown(MotionEvent e) {
                    if (anim != null) anim.cancel();
                    return true;
                }

                @Override
                public boolean onScroll(MotionEvent a, MotionEvent b, float dx, float dy) {
                    panBy(-dx, -dy);
                    return true;
                }

                @Override
                public boolean onFling(MotionEvent a, MotionEvent b, float vx, float vy) {
                    if (pager == null || !fitted() || Math.abs(vx) < 2 * Math.abs(vy) || Math.abs(vx) < 600) return false;
                    pager.turn(vx < 0 ? 1 : -1);
                    return true;
                }

                @Override
                public boolean onSingleTapConfirmed(MotionEvent e) {
                    if (tapper == null) return false;
                    final Matrix inv = new Matrix();
                    if (!m.invert(inv)) return false;
                    final float[] p = {e.getX(), e.getY()};
                    inv.mapPoints(p);
                    tapper.tap(p[0], p[1]);
                    return true;
                }

                @Override
                public boolean onDoubleTap(MotionEvent e) {
                    performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    if (scale > fit * 1.05f) animateTo(fit, getWidth() / 2f, getHeight() / 2f, true);
                    else animateTo(Math.min(max(), fit * 2.5f), e.getX(), e.getY(), false);
                    return true;
                }
            });
        }

        private float max() { return Math.max(fit, 6f); }

        boolean fitted() { return scale <= fit * 1.02f; }

        @Override
        protected void onSizeChanged(int w, int h, int ow, int oh) {
            super.onSizeChanged(w, h, ow, oh);
            if (w <= 0 || h <= 0) return;
            final boolean wasFitted = !placed || fitted();
            fit = Math.min((float) w / bmp.getWidth(), (float) h / bmp.getHeight());
            if (!placed && startX0 >= 0) toStart();
            else if (wasFitted) toFit();
            else clampPan();
            placed = true;
        }

        /** Opens with that part of the picture's width filling the view, that height at its top (a book's column). */
        void startAt(float x0, float x1, float y) {
            startX0 = x0;
            startX1 = x1;
            startY = y;
        }

        private void toStart() {
            final float gap = 0.03f * (startX1 - startX0);          // (a little air each side of the column)
            final float span = Math.max(1f, (startX1 - startX0 + 2 * gap) * bmp.getWidth());
            scale = Math.max(fit, Math.min(max(), getWidth() / span));
            m.reset();
            m.postScale(scale, scale);
            m.postTranslate(-(startX0 - gap) * bmp.getWidth() * scale, -(startY * bmp.getHeight() * scale - getHeight() * 0.04f));
            clampPan();
            invalidate();
        }

        private void toFit() {
            scale = fit;
            m.reset();
            m.postScale(scale, scale);
            m.postTranslate((getWidth() - bmp.getWidth() * scale) / 2f, (getHeight() - bmp.getHeight() * scale) / 2f);
            invalidate();
        }

        /** X: fitted whole <-> the picture's width filling the screen (from its top). */
        void toggleWidth() {
            final float wide = Math.max(fit, (float) getWidth() / bmp.getWidth());
            if (fitted() && wide > fit * 1.02f) {
                scale = wide;
                m.reset();
                m.postScale(scale, scale);
                m.postTranslate((getWidth() - bmp.getWidth() * scale) / 2f, 0);
                clampPan();
                invalidate();
            } else {
                toFit();
            }
        }

        void zoomBy(float f) { zoomAbout(f, getWidth() / 2f, getHeight() / 2f); }

        private void zoomAbout(float f, float fx, float fy) {
            final float to = Math.max(fit, Math.min(max(), scale * f));
            f = to / scale;
            scale = to;
            m.postScale(f, f, fx, fy);
            clampPan();
            invalidate();
        }

        void panBy(float dx, float dy) {
            m.postTranslate(dx, dy);
            clampPan();
            invalidate();
        }

        /** Never past the picture's edges (smaller than the screen that way: centred). */
        private void clampPan() {
            final RectF r = new RectF(0, 0, bmp.getWidth(), bmp.getHeight());
            m.mapRect(r);
            float dx = 0, dy = 0;
            if (r.width() <= getWidth()) dx = (getWidth() - r.width()) / 2f - r.left;
            else if (r.left > 0) dx = -r.left;
            else if (r.right < getWidth()) dx = getWidth() - r.right;
            if (r.height() <= getHeight()) dy = (getHeight() - r.height()) / 2f - r.top;
            else if (r.top > 0) dy = -r.top;
            else if (r.bottom < getHeight()) dy = getHeight() - r.bottom;
            m.postTranslate(dx, dy);
        }

        private void animateTo(float to, float fx, float fy, boolean centre) {
            if (anim != null) anim.cancel();
            final float from = scale;
            anim = android.animation.ValueAnimator.ofFloat(0f, 1f);
            anim.setDuration(220);
            anim.setInterpolator(new android.view.animation.DecelerateInterpolator());
            final float[] prev = {from};
            anim.addUpdateListener(a -> {
                final float t = (float) a.getAnimatedValue();
                final float s = from + (to - from) * t;
                final float f = s / prev[0];
                prev[0] = s;
                scale = s;
                m.postScale(f, f, fx, fy);
                clampPan();
                invalidate();
            });
            anim.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(android.animation.Animator a) {
                    if (centre) toFit();
                }
            });
            anim.start();
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            scaler.onTouchEvent(e);
            gestures.onTouchEvent(e);
            if (e.getPointerCount() > 1 || scaler.isInProgress()) getParent().requestDisallowInterceptTouchEvent(true);
            return true;
        }

        @Override
        protected void onDraw(Canvas c) {
            if (!bmp.isRecycled()) c.drawBitmap(bmp, m, paint);
            if (lit.isEmpty()) return;
            litFill.setColor(0x38FFE000);       // (thin: the number under it stays readable)
            litEdge.setColor(0xFFFFE000);
            litEdge.setStyle(Paint.Style.STROKE);
            litEdge.setStrokeWidth(Math.max(2f, getResources().getDisplayMetrics().density * 2));
            // (squares side by side - a number printed mid-room lights every square it touches, Tom 2026-12-08 - are
            // one shape: the edge round the whole, none across the number in their middle)
            litShape.rewind();
            for (RectF b : lit) {
                m.mapRect(litRect, b);
                litOne.rewind();
                litOne.addRect(litRect, android.graphics.Path.Direction.CW);
                litShape.op(litOne, android.graphics.Path.Op.UNION);
            }
            c.drawPath(litShape, litFill);
            c.drawPath(litShape, litEdge);
        }

        /** Squares lit yellow (the Map Markers view: an entry's places); zoomed in, the view slides to the first. */
        void light(List<RectF> boxes) {
            lit = boxes;
            if (!boxes.isEmpty() && !fitted()) {
                final RectF r = new RectF();
                m.mapRect(r, boxes.get(0));
                if (r.left < 0 || r.top < 0 || r.right > getWidth() || r.bottom > getHeight()) {
                    m.postTranslate(getWidth() / 2f - r.centerX(), getHeight() / 2f - r.centerY());
                    clampPan();
                }
            }
            invalidate();
        }
    }
}
