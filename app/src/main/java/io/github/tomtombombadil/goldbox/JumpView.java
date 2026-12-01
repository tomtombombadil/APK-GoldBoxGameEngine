package io.github.tomtombombadil.goldbox;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.nio.charset.StandardCharsets;

/**
 * Developer Mode's square picker (Tom, 2026-11-30 - the mock-up's Jump to Map, "zoomed out, more of an overview",
 * the drop point tapped or dragged): the whole map in view, a gold square where the party will be put, N / E / S / W,
 * Jump and Cancel. The front end's channel 7: "jump\t<name>\t<w>\t<h>\t<x>\t<y>\t<dir>\t<squares>" (two hex digits
 * a square: walls N E S W bits 0 - 3, doors 4 - 7); "" closes it. Jump: nativeMenu(21, x + 256 y, facing); Cancel:
 * nativeMenu(22).
 */
final class JumpView extends FrameLayout {
    static final int OP_JUMP = 21, OP_CANCEL = 22;
    private final float dp;
    private boolean up;
    private int w = 16, h = 16, x, y, dir;
    private int[] sq = new int[0];
    private final TextView title, at;
    private final TextView[] faces = new TextView[4];
    private final MapView map;

    JumpView(Context c) {
        super(c);
        dp = c.getResources().getDisplayMetrics().density;
        setBackgroundColor(0xCC05070F);
        setVisibility(GONE);
        setClickable(true);
        final LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Screens.round(Shell.SURFACE, 16 * dp));
        final int p = Math.round(14 * dp);
        card.setPadding(p, p, p, p);
        title = Screens.text(c, 17, Screens.GOLD, false);
        card.addView(title);
        final TextView hint = Screens.text(c, 12, Screens.MUTED, false);
        hint.setText("Tap or drag to the square, pick the facing, then Jump.");
        card.addView(hint);
        map = new MapView(c);
        final LinearLayout.LayoutParams ml = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1);
        ml.topMargin = ml.bottomMargin = Math.round(8 * dp);
        card.addView(map, ml);
        final LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        at = Screens.text(c, 13, Screens.CREAM, false);
        row.addView(at, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        final String[] names = {"N", "E", "S", "W"};
        for (int i = 0; i < 4; ++i) {
            final int d = i * 2;
            faces[i] = Screens.button(c, names[i], false, v -> {
                dir = d;
                refresh();
            });
            final LinearLayout.LayoutParams fl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            fl.leftMargin = Math.round(4 * dp);
            row.addView(faces[i], fl);
        }
        card.addView(row);
        final LinearLayout buttons = new LinearLayout(c);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.END);
        buttons.setPadding(0, Math.round(10 * dp), 0, 0);
        buttons.addView(Screens.button(c, "Cancel", false, v -> cancel()));
        final TextView go = Screens.button(c, "Jump", true, v -> {
            up = false;
            setVisibility(GONE);
            GoldBoxActivity.nativeMenu(OP_JUMP, x + 256 * y, dir);
        });
        final LinearLayout.LayoutParams gl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        gl.leftMargin = Math.round(10 * dp);
        buttons.addView(go, gl);
        card.addView(buttons);
        final LayoutParams cl = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        final int m = Math.round(16 * dp);
        cl.setMargins(m, m, m, m);
        addView(card, cl);
    }

    boolean isUp() { return up; }

    void cancel() {
        up = false;
        setVisibility(GONE);
        GoldBoxActivity.nativeMenu(OP_CANCEL, 0, 0);
    }

    void update(byte[] t) {
        final String s = new String(t, StandardCharsets.UTF_8);
        final String[] f = s.split("\t", -1);
        if (f.length < 8 || !f[0].equals("jump")) {
            up = false;
            setVisibility(GONE);
            return;
        }
        // (all of it read before anything changes, and a map's size kept to what a map can be: a malformed line is
        // ignored, never a crash on the UI thread - the code review's m15)
        final int nw, nh, nx, ny, nd;
        final int[] nsq;
        try {
            nw = Integer.parseInt(f[2]);
            nh = Integer.parseInt(f[3]);
            nx = Integer.parseInt(f[4]);
            ny = Integer.parseInt(f[5]);
            nd = Integer.parseInt(f[6]) & 6;
            if (nw < 1 || nh < 1 || nw > 255 || nh > 255) return;     // (the engine's map: a byte each way)
            nsq = new int[nw * nh];
            for (int i = 0; i < nw * nh && 2 * i + 2 <= f[7].length(); ++i)
                nsq[i] = Integer.parseInt(f[7].substring(2 * i, 2 * i + 2), 16);
        } catch (NumberFormatException e) {
            return;
        }
        w = nw;
        h = nh;
        x = nx;
        y = ny;
        dir = nd;
        sq = nsq;
        title.setText(f[1].isEmpty() ? "Jump Here" : "Jump Here: " + f[1]);
        up = true;
        setVisibility(VISIBLE);
        bringToFront();
        refresh();
    }

    private void refresh() {
        at.setText(x + ", " + y + " facing " + "NESW".charAt(dir / 2));
        for (int i = 0; i < 4; ++i) faces[i].setAlpha(i * 2 == dir ? 1f : 0.45f);
        map.invalidate();
    }

    /** The whole map, as large as fits; the drop point. */
    final class MapView extends View {
        private final Paint wall = new Paint(Paint.ANTI_ALIAS_FLAG), door = new Paint(Paint.ANTI_ALIAS_FLAG),
                drop = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float cell, ox, oy;

        MapView(Context c) {
            super(c);
            wall.setColor(Screens.CREAM);
            wall.setStrokeWidth(Math.max(1f, dp));
            door.setColor(Screens.GOLD);
            door.setStrokeWidth(Math.max(2f, 2 * dp));
            drop.setColor(Screens.GOLD);
            setContentDescription("The map: tap or drag to the square to jump to");
        }

        @Override
        protected void onDraw(Canvas c) {
            if (w <= 0 || h <= 0) return;
            cell = Math.min(getWidth() / (float) w, getHeight() / (float) h);
            ox = (getWidth() - cell * w) / 2;
            oy = (getHeight() - cell * h) / 2;
            c.drawColor(0xFF000000);
            final RectF r = new RectF(ox + x * cell + 1, oy + y * cell + 1, ox + (x + 1) * cell - 1, oy + (y + 1) * cell - 1);
            c.drawRect(r, drop);
            for (int j = 0; j < h; ++j)
                for (int i = 0; i < w; ++i) {
                    final int b = sq[j * w + i];
                    final float x0 = ox + i * cell, y0 = oy + j * cell, x1 = x0 + cell, y1 = y0 + cell;
                    if ((b & 1) != 0) c.drawLine(x0, y0, x1, y0, (b & 16) != 0 ? door : wall);
                    if ((b & 2) != 0) c.drawLine(x1, y0, x1, y1, (b & 32) != 0 ? door : wall);
                    if ((b & 4) != 0) c.drawLine(x0, y1, x1, y1, (b & 64) != 0 ? door : wall);
                    if ((b & 8) != 0) c.drawLine(x0, y0, x0, y1, (b & 128) != 0 ? door : wall);
                }
            // (the facing: a small arrow in the drop point)
            final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
            ink.setColor(0xFF0B1024);
            final float cx = r.centerX(), cy = r.centerY(), a = cell * 0.3f;
            final float[][] tip = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
            final float[] t = tip[dir / 2];
            final android.graphics.Path p = new android.graphics.Path();
            p.moveTo(cx + t[0] * a, cy + t[1] * a);
            p.lineTo(cx - t[0] * a / 2 + t[1] * a * 0.7f, cy - t[1] * a / 2 - t[0] * a * 0.7f);
            p.lineTo(cx - t[0] * a / 2 - t[1] * a * 0.7f, cy - t[1] * a / 2 + t[0] * a * 0.7f);
            p.close();
            c.drawPath(p, ink);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            final int a = e.getActionMasked();
            if (a != MotionEvent.ACTION_DOWN && a != MotionEvent.ACTION_MOVE && a != MotionEvent.ACTION_UP) return true;
            if (cell <= 0) return true;
            final int i = (int) Math.floor((e.getX() - ox) / cell), j = (int) Math.floor((e.getY() - oy) / cell);
            if (i >= 0 && j >= 0 && i < w && j < h && (i != x || j != y)) {
                x = i;
                y = j;
                if (a == MotionEvent.ACTION_DOWN) performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                refresh();
            }
            return true;
        }
    }
}
