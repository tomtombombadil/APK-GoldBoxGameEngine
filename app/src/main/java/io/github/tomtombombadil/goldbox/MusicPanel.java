package io.github.tomtombombadil.goldbox;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

/**
 * The GBC music panel (Tom, 2026-12-05 - the mock-up he approved): the track playing, its folder and the place, the
 * time, Previous / Pause-Play / Next, and the music volume with mute, - and +. Opened by the music button (the Map /
 * Party strip's, or the pad's column when the strip is away); a tap on the game, X or Back closes it. Its words
 * come from the front end (channel 9, main.cpp android_music_text); its taps go back as ops 26 - 30.
 */
final class MusicPanel extends LinearLayout {
    static final int OP_PAUSE = 26, OP_NEXT = 27, OP_PREV = 28, OP_VOLUME = 29, OP_MUTE = 30;

    private final float dp;
    private final TextView title, where, pos, len, volWords;
    private final Bar bar;
    private final Icon play, mute;
    private final SeekBar volume;
    private final LinearLayout timeRow;
    private boolean dragging = false;
    private boolean on = false;
    private String last = "";

    MusicPanel(Context c) {
        super(c);
        dp = Screens.dp(c);
        setOrientation(VERTICAL);
        setVisibility(GONE);
        setClickable(true);             // (its own touches stay its own)
        final GradientDrawable bg = Screens.round(Shell.SURFACE, 16 * dp);
        bg.setStroke(Math.round(1 * dp), Shell.GOLD);
        setBackground(bg);
        setElevation(12 * dp);
        final int p = Math.round(16 * dp);
        setPadding(p, Math.round(10 * dp), p, p);

        // the head: GBC MUSIC and the X
        final LinearLayout head = new LinearLayout(c);
        head.setGravity(Gravity.CENTER_VERTICAL);
        final TextView label = Screens.text(c, 13, Shell.GOLD, true);
        label.setText("GBC MUSIC");
        label.setLetterSpacing(0.05f);
        head.addView(label, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));
        final TextView x = Screens.text(c, 18, Shell.MUTED, false);
        x.setText("✕");
        x.setGravity(Gravity.CENTER);
        x.setContentDescription("Close");
        x.setOnClickListener(v -> hide());
        head.addView(x, new LayoutParams(Math.round(44 * dp), Math.round(36 * dp)));
        addView(head);

        title = Screens.text(c, 17, Shell.CREAM, true);
        title.setSingleLine(true);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        addView(title);
        where = Screens.text(c, 13, 0xFFB8BFDC, false);
        where.setSingleLine(true);
        where.setEllipsize(android.text.TextUtils.TruncateAt.END);
        addView(where);

        // the time: played, the bar, its length (hidden while the length isn't known)
        timeRow = new LinearLayout(c);
        timeRow.setGravity(Gravity.CENTER_VERTICAL);
        pos = Screens.text(c, 11, 0xFFB8BFDC, false);
        len = Screens.text(c, 11, 0xFFB8BFDC, false);
        bar = new Bar(c);
        timeRow.addView(pos);
        final LayoutParams bl = new LayoutParams(0, Math.round(12 * dp), 1);
        bl.setMargins(Math.round(8 * dp), 0, Math.round(8 * dp), 0);
        timeRow.addView(bar, bl);
        timeRow.addView(len);
        final LayoutParams tl = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        tl.topMargin = Math.round(10 * dp);
        addView(timeRow, tl);

        // Previous, Pause / Play, Next
        final LinearLayout keys = new LinearLayout(c);
        keys.setGravity(Gravity.CENTER);
        final Icon prev = new Icon(c, Icon.PREV, false);
        prev.setContentDescription("Previous Track");
        prev.setOnClickListener(v -> op(OP_PREV, 0));
        play = new Icon(c, Icon.PAUSE, true);
        play.setContentDescription("Pause");
        play.setOnClickListener(v -> op(OP_PAUSE, 0));
        final Icon next = new Icon(c, Icon.NEXT, false);
        next.setContentDescription("Next Track");
        next.setOnClickListener(v -> op(OP_NEXT, 0));
        final int small = Math.round(48 * dp), big = Math.round(60 * dp), gap = Math.round(18 * dp);
        final LayoutParams pl = new LayoutParams(small, small);
        final LayoutParams cl = new LayoutParams(big, big);
        cl.setMargins(gap, 0, gap, 0);
        keys.addView(prev, pl);
        keys.addView(play, cl);
        keys.addView(next, new LayoutParams(small, small));
        final LayoutParams kl = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        kl.topMargin = Math.round(12 * dp);
        addView(keys, kl);

        // the volume: mute, -, the slider, +, the per cent
        final LinearLayout vol = new LinearLayout(c);
        vol.setGravity(Gravity.CENTER_VERTICAL);
        mute = new Icon(c, Icon.SPEAKER, false);
        mute.setContentDescription("Mute");
        mute.setOnClickListener(v -> op(OP_MUTE, 0));
        vol.addView(mute, new LayoutParams(Math.round(38 * dp), Math.round(38 * dp)));
        final TextView minus = step(c, "−", -10);
        final LayoutParams ml = new LayoutParams(Math.round(36 * dp), Math.round(36 * dp));
        ml.leftMargin = Math.round(6 * dp);
        vol.addView(minus, ml);
        volume = new SeekBar(c);
        volume.setMax(100);
        volume.setProgressTintList(ColorStateList.valueOf(Shell.GOLD));
        volume.setThumbTintList(ColorStateList.valueOf(Shell.GOLD));
        volume.setProgressBackgroundTintList(ColorStateList.valueOf(0xFF2A3463));
        volume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int v, boolean user) { if (user) volWords.setText(v + "%"); }
            @Override public void onStartTrackingTouch(SeekBar s) { dragging = true; }
            @Override public void onStopTrackingTouch(SeekBar s) {
                dragging = false;
                op(OP_VOLUME, s.getProgress());
            }
        });
        vol.addView(volume, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));
        vol.addView(step(c, "+", 10), new LayoutParams(Math.round(36 * dp), Math.round(36 * dp)));
        volWords = Screens.text(c, 12, 0xFFB8BFDC, false);
        volWords.setGravity(Gravity.END);
        vol.addView(volWords, new LayoutParams(Math.round(40 * dp), LayoutParams.WRAP_CONTENT));
        final LayoutParams vl = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        vl.topMargin = Math.round(12 * dp);
        addView(vol, vl);
    }

    private TextView step(Context c, String sign, int by) {
        final TextView t = Screens.text(c, 20, Shell.CREAM, false);
        t.setText(sign);
        t.setGravity(Gravity.CENTER);
        t.setBackground(Screens.round(0xFF1B2347, 18 * dp));
        t.setContentDescription(by < 0 ? "Quieter" : "Louder");
        t.setOnClickListener(v -> {
            final int now = Math.max(0, Math.min(100, volume.getProgress() + by));
            volume.setProgress(now);
            volWords.setText(now + "%");
            op(OP_VOLUME, now);
        });
        return t;
    }

    private void op(int op, int value) {
        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        GoldBoxActivity.nativeMenu(op, 0, value);
    }

    /** GBC Music in a game: the music button is shown. */
    boolean available() { return on; }

    boolean isUp() { return getVisibility() == VISIBLE; }

    /** Told when it opens or closes (the music buttons are drawn filled while it's up). */
    Runnable changed;

    void show() {
        if (!on || isUp()) return;
        setVisibility(VISIBLE);
        if (changed != null) changed.run();
    }

    void hide() {
        if (!isUp()) return;
        setVisibility(GONE);
        if (changed != null) changed.run();
    }

    void toggle() {
        if (isUp()) hide();
        else show();
    }

    /** The front end's words (channel 9): "" none; "music", paused, title, folder, place, seconds, length, volume, muted. */
    void update(String s) {
        if (s.equals(last)) return;
        last = s;
        final String[] f = s.split("\t", -1);
        on = f.length >= 9 && f[0].equals("music");
        if (!on) {
            hide();
            return;
        }
        final boolean paused = f[1].equals("1");
        title.setText(f[2].isEmpty() ? "Nothing playing" : f[2]);
        final StringBuilder w = new StringBuilder(f[3]);
        if (!f[4].isEmpty()) w.append(w.length() > 0 ? " · " : "").append(f[4]);
        if (paused) w.append(w.length() > 0 ? " · " : "").append("Paused");
        where.setText(w);
        int p = 0, l = -1, v = 70;
        try {
            p = Integer.parseInt(f[5]);
            l = Integer.parseInt(f[6]);
            v = Integer.parseInt(f[7]);
        } catch (NumberFormatException ignored) {
            // (not ours)
        }
        timeRow.setVisibility(l > 0 ? VISIBLE : GONE);
        pos.setText(time(p));
        len.setText(time(l));
        bar.part = l > 0 ? Math.min(1f, p / (float) l) : 0f;
        bar.invalidate();
        play.kind = paused ? Icon.PLAY : Icon.PAUSE;
        play.setContentDescription(paused ? "Play" : "Pause");
        play.invalidate();
        mute.kind = f[8].equals("1") ? Icon.MUTED : Icon.SPEAKER;
        mute.setContentDescription(f[8].equals("1") ? "Unmute" : "Mute");
        mute.invalidate();
        if (!dragging) {
            volume.setProgress(v);
            volWords.setText(v + "%");
        }
    }

    private static String time(int s) {
        if (s < 0) return "";
        return (s / 60) + ":" + (s % 60 < 10 ? "0" : "") + (s % 60);
    }

    /** The time's bar. */
    final class Bar extends View {
        float part;

        Bar(Context c) { super(c); }

        @Override
        protected void onDraw(Canvas c) {
            final float h = 4 * dp, y = (getHeight() - h) / 2f, r = h / 2;
            final Paint back = new Paint(Paint.ANTI_ALIAS_FLAG);
            back.setColor(0xFF2A3463);
            c.drawRoundRect(0, y, getWidth(), y + h, r, r, back);
            final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
            fill.setColor(Shell.GOLD);
            c.drawRoundRect(0, y, getWidth() * part, y + h, r, r, fill);
        }
    }

    /** A round button with its picture drawn (no image files). */
    final class Icon extends View {
        static final int PREV = 0, PLAY = 1, PAUSE = 2, NEXT = 3, SPEAKER = 4, MUTED = 5;
        int kind;
        final boolean main;

        Icon(Context c, int kind, boolean main) {
            super(c);
            this.kind = kind;
            this.main = main;
            setClickable(true);
            setFocusable(true);
        }

        @Override
        protected void onDraw(Canvas c) {
            final float w = getWidth(), h = getHeight(), cx = w / 2f, cy = h / 2f, r = Math.min(w, h) / 2f - dp;
            final Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
            if (main) {
                bg.setColor(isPressed() ? 0xFFF5D27A : Shell.GOLD);
                c.drawCircle(cx, cy, r, bg);
            } else if (kind == SPEAKER || kind == MUTED) {
                bg.setStyle(Paint.Style.STROKE);
                bg.setStrokeWidth(dp);
                bg.setColor(0xFF3B4574);
                c.drawCircle(cx, cy, r, bg);
            } else {
                bg.setColor(isPressed() ? 0xFF3A4680 : 0xFF1B2347);
                c.drawCircle(cx, cy, r, bg);
                final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
                rim.setStyle(Paint.Style.STROKE);
                rim.setStrokeWidth(dp);
                rim.setColor(0xFF3B4574);
                c.drawCircle(cx, cy, r, rim);
            }
            final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
            ink.setColor(main ? Shell.NAVY : Shell.CREAM);
            final float u = r / 12f;
            final Path p = new Path();
            switch (kind) {
                case PREV:
                    c.drawRect(cx - 6 * u, cy - 6 * u, cx - 4 * u, cy + 6 * u, ink);
                    p.moveTo(cx + 6 * u, cy - 6 * u);
                    p.lineTo(cx + 6 * u, cy + 6 * u);
                    p.lineTo(cx - 3.5f * u, cy);
                    p.close();
                    break;
                case NEXT:
                    c.drawRect(cx + 4 * u, cy - 6 * u, cx + 6 * u, cy + 6 * u, ink);
                    p.moveTo(cx - 6 * u, cy - 6 * u);
                    p.lineTo(cx - 6 * u, cy + 6 * u);
                    p.lineTo(cx + 3.5f * u, cy);
                    p.close();
                    break;
                case PLAY:
                    p.moveTo(cx - 3.5f * u, cy - 6 * u);
                    p.lineTo(cx - 3.5f * u, cy + 6 * u);
                    p.lineTo(cx + 6 * u, cy);
                    p.close();
                    break;
                case PAUSE:
                    c.drawRect(cx - 5 * u, cy - 6 * u, cx - 1.5f * u, cy + 6 * u, ink);
                    c.drawRect(cx + 1.5f * u, cy - 6 * u, cx + 5 * u, cy + 6 * u, ink);
                    return;
                default: {
                    // (a speaker; muted: a cross beside it, else a sound wave)
                    p.moveTo(cx - 7 * u, cy - 3 * u);
                    p.lineTo(cx - 3.5f * u, cy - 3 * u);
                    p.lineTo(cx + 1 * u, cy - 7 * u);
                    p.lineTo(cx + 1 * u, cy + 7 * u);
                    p.lineTo(cx - 3.5f * u, cy + 3 * u);
                    p.lineTo(cx - 7 * u, cy + 3 * u);
                    p.close();
                    c.drawPath(p, ink);
                    final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
                    line.setColor(kind == MUTED ? Shell.GOLD : Shell.CREAM);
                    line.setStyle(Paint.Style.STROKE);
                    line.setStrokeWidth(1.6f * dp);
                    line.setStrokeCap(Paint.Cap.ROUND);
                    if (kind == MUTED) {
                        c.drawLine(cx + 3.5f * u, cy - 3 * u, cx + 8.5f * u, cy + 3 * u, line);
                        c.drawLine(cx + 3.5f * u, cy + 3 * u, cx + 8.5f * u, cy - 3 * u, line);
                    } else {
                        c.drawArc(cx - 2 * u, cy - 5 * u, cx + 7 * u, cy + 5 * u, -50, 100, false, line);
                    }
                    return;
                }
            }
            c.drawPath(p, ink);
        }

        @Override
        protected void drawableStateChanged() {
            super.drawableStateChanged();
            invalidate();
        }
    }

    /** Where it goes: sideways over the game's middle; upright across the foot, over the controls. */
    void place(android.graphics.Rect area, android.graphics.Rect game, boolean land) {
        final FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) getLayoutParams();
        if (lp == null) return;
        final int w = Math.min(Math.round(320 * dp), area.width() - Math.round(32 * dp));
        lp.width = w;
        lp.height = FrameLayout.LayoutParams.WRAP_CONTENT;
        lp.gravity = Gravity.TOP | Gravity.LEFT;
        if (land) {
            lp.leftMargin = game.centerX() - w / 2;
            measure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            lp.topMargin = Math.max(area.top, game.centerY() - getMeasuredHeight() / 2);
        } else {
            lp.leftMargin = area.centerX() - w / 2;
            measure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            lp.topMargin = Math.max(area.top, area.bottom - Math.round(24 * dp) - getMeasuredHeight());
        }
        setLayoutParams(lp);
    }
}
