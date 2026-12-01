package io.github.tomtombombadil.goldbox;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;

/**
 * Developer Mode's Export Game State (Tom, 2026-11-30 - mock-up approved): "What's wrong here?", what is sent, Send via
 * Email - the game state as it is now, Where Am I, the log and a screenshot in one zip to the logs address (Report's
 * own zip and intents, its export look).
 */
final class ExportDialog {
    private ExportDialog() {}

    static void show(Activity a, Report r) {
        final float dp = Screens.dp(a);
        final Dialog d = new Dialog(a);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setOnCancelListener(x -> r.clearSave());
        final LinearLayout card = new LinearLayout(a);
        card.setOrientation(LinearLayout.VERTICAL);
        final int p = Math.round(24 * dp);
        card.setPadding(p, p, p, Math.round(16 * dp));
        final TextView title = Screens.text(a, 20, Screens.GOLD, false);
        title.setText("Export Game State");
        card.addView(title);
        final TextView where = Screens.text(a, 12, Screens.MUTED, false);
        where.setText(r.devWhere);
        where.setPadding(0, Math.round(6 * dp), 0, Math.round(10 * dp));
        card.addView(where);
        final TextView label = Screens.text(a, 12, Screens.MUTED, false);
        label.setText("What's wrong here?");
        card.addView(label);
        final EditText note = new EditText(a);
        note.setTextColor(Screens.CREAM);
        note.setHintTextColor(Screens.MUTED);
        note.setTextSize(14);
        note.setMinLines(3);
        note.setGravity(Gravity.TOP | Gravity.START);
        note.setHint("The arrow is a square left of the door.");
        note.setBackground(Screens.round(0xFF0B1024, 8 * dp));
        final int np = Math.round(10 * dp);
        note.setPadding(np, np, np, np);
        card.addView(note, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        final TextView what = Screens.text(a, 12, 0xFFC8D0EA, false);
        what.setText("Sent: the game state, Where Am I, the log and a screenshot. No personal information.");
        what.setPadding(0, Math.round(10 * dp), 0, 0);
        card.addView(what);
        final LinearLayout buttons = new LinearLayout(a);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        buttons.setPadding(0, Math.round(16 * dp), 0, 0);
        buttons.addView(Screens.button(a, "Cancel", false, v -> d.cancel()));
        final TextView[] send = new TextView[1];
        send[0] = Screens.button(a, "Send via Email", true, v -> {
            r.happened = note.getText().toString().trim();
            send[0].setEnabled(false);
            send[0].setText("Preparing…");
            new Thread(() -> {
                File zip = null;
                try {
                    zip = r.makeZip(a);
                } catch (Exception e) {
                    android.util.Log.w("goldbox", "export zip", e);
                }
                final File z = zip;
                a.runOnUiThread(() -> {
                    if (a.isFinishing() || a.isDestroyed()) return;     // (the app gone meanwhile)
                    d.dismiss();
                    final String say = z == null ? "The game state couldn't be put together (the app's storage may be full)."
                            : r.send(a, z);
                    if (say != null) ReportDialog.message(a, say);
                });
            }, "export").start();
        });
        final LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        sl.leftMargin = Math.round(10 * dp);
        buttons.addView(send[0], sl);
        card.addView(buttons);
        final ScrollView sv = new ScrollView(a);
        sv.setBackground(Screens.round(Screens.PANEL, 28 * dp));
        sv.addView(card);
        d.setContentView(sv);
        final Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(0x00000000));
            final android.util.DisplayMetrics m = a.getResources().getDisplayMetrics();
            w.setLayout(Math.min(Math.round(480 * dp), m.widthPixels - Math.round(32 * dp)), ViewGroup.LayoutParams.WRAP_CONTENT);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        }
        d.show();
    }
}
