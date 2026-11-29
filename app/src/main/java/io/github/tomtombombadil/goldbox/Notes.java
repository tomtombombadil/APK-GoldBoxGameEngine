package io.github.tomtombombadil.goldbox;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The release notes in the player's words (Tom, 2026-11-29): the fastlane changelogs, one a version - F-Droid's,
 * the GitHub releases', and the app's own copy (assets/changelogs, copied in by app/build.gradle). System › Change
 * Log shows them all, newest first; the update notice's What's New the ones since the installed version.
 */
final class Notes {
    private Notes() {}

    /** One version's note: its versionCode, "v0.19.0", its words. */
    static final class Note {
        final int code;
        final String name, text;
        Note(int code, String text) {
            this.code = code;
            this.name = name(code);
            this.text = text.trim();
        }
    }

    /** versionCode -> "v<major>.<minor>.<patch>" (version.properties: major * 1000000 + minor * 1000 + patch). */
    static String name(int code) {
        return "v" + code / 1000000 + "." + code / 1000 % 1000 + "." + code % 1000;
    }

    /** "v0.20.0" / "0.20.0" -> its versionCode, -1 if it isn't one. */
    static int code(String name) {
        final String[] p = name.replaceFirst("^v", "").trim().split("\\.");
        if (p.length != 3) return -1;
        try {
            return Integer.parseInt(p[0]) * 1000000 + Integer.parseInt(p[1]) * 1000 + Integer.parseInt(p[2]);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** The app's own notes, newest first. */
    static List<Note> bundled(Context c) {
        final List<Note> out = new ArrayList<>();
        try {
            final String[] files = c.getAssets().list("changelogs");
            if (files != null)
                for (String f : files) {
                    if (!f.endsWith(".txt")) continue;
                    try (InputStream in = c.getAssets().open("changelogs/" + f)) {
                        out.add(new Note(Integer.parseInt(f.substring(0, f.length() - 4)), read(in)));
                    } catch (Exception ignored) {
                    }
                }
        } catch (Exception ignored) {
        }
        sort(out);
        return out;
    }

    static void sort(List<Note> l) {
        Collections.sort(l, (a, b) -> Integer.compare(b.code, a.code));
    }

    static String read(InputStream in) throws java.io.IOException {
        final ByteArrayOutputStream b = new ByteArrayOutputStream();
        final byte[] buf = new byte[8192];
        for (int n; (n = in.read(buf)) > 0; ) b.write(buf, 0, n);
        return new String(b.toByteArray(), "UTF-8");
    }

    /** System › Change Log: every version's note in a box that scrolls; Close (or Back) returns to the menu. */
    static void changeLog(Activity a) {
        final List<Note> l = bundled(a);
        final Dialog d = new Dialog(a);
        final View[] buttons = {Screens.button(a, "Close", true, v -> d.dismiss())};
        show(a, d, "Change Log", null, l.isEmpty() ? null : l, buttons, "No release notes in this build.");
    }

    /**
     * A card of notes over the screen (the app's look - ReportDialog's): its title (a back arrow before it when
     * `back` is given), the notes in a box that scrolls (or `empty`'s words), the buttons at its foot.
     */
    static void show(Activity a, Dialog d, String title, Runnable back, List<Note> notes, View[] buttons, String empty) {
        final float dp = Screens.dp(a);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        final LinearLayout card = new LinearLayout(a);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Screens.round(Screens.PANEL, 28 * dp));
        final int p = Math.round(22 * dp);
        card.setPadding(p, p, p, Math.round(14 * dp));

        final LinearLayout head = new LinearLayout(a);
        head.setGravity(Gravity.CENTER_VERTICAL);
        if (back != null) {
            final TextView arrow = Screens.text(a, 22, Screens.GOLD, false);
            arrow.setText("←");
            arrow.setPadding(0, 0, Math.round(12 * dp), 0);
            arrow.setFocusable(true);
            arrow.setClickable(true);
            arrow.setContentDescription("Back");
            arrow.setOnClickListener(v -> back.run());
            head.addView(arrow);
        }
        final TextView t = Screens.text(a, 20, Screens.GOLD, false);
        t.setText(title);
        head.addView(t);
        card.addView(head);

        final LinearLayout list = new LinearLayout(a);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, Math.round(6 * dp), 0, Math.round(6 * dp));
        if (notes == null) {
            final TextView e = Screens.text(a, 15, 0xFFC8D0EA, false);
            e.setText(empty);
            e.setPadding(0, Math.round(10 * dp), 0, 0);
            list.addView(e);
        } else
            for (Note n : notes) {
                final TextView v = Screens.text(a, 15, Screens.GOLD, true);
                v.setText(n.name);
                v.setPadding(0, Math.round(12 * dp), 0, Math.round(3 * dp));
                list.addView(v);
                final TextView b = Screens.text(a, 15, Screens.CREAM, false);
                b.setLineSpacing(0, 1.2f);
                b.setText(n.text);
                list.addView(b);
            }
        final ScrollView sv = new ScrollView(a);
        sv.setFocusable(true);         // (a controller's D-pad scrolls it)
        sv.addView(list);
        final android.util.DisplayMetrics m = a.getResources().getDisplayMetrics();
        // (as tall as its notes, at most most of the screen)
        list.measure(View.MeasureSpec.makeMeasureSpec(Math.min(Math.round(600 * dp), m.widthPixels - Math.round(70 * dp)),
                View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED);
        final int most = Math.round(m.heightPixels * 0.62f);
        card.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.min(most, list.getMeasuredHeight())));

        final LinearLayout row = new LinearLayout(a);
        row.setGravity(Gravity.END);
        row.setPadding(0, Math.round(10 * dp), 0, 0);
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
            w.setLayout(Math.min(Math.round(640 * dp), m.widthPixels - Math.round(24 * dp)),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        d.show();
        buttons[buttons.length - 1].requestFocus();
    }
}
