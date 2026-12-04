package io.github.tomtombombadil.goldbox;

import android.app.Presentation;
import android.content.Context;
import android.os.Bundle;
import android.view.Display;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;

/**
 * The second screen as a presentation window (Tom, 2026-12-04: dual-screen devices): Android's way to show an app's
 * own views on another screen while the app runs on its own. Never focusable - the controller's keys stay with the
 * game; touches still come. Where the other screen can't take a presentation (the primary itself, the game being on
 * the second screen), SecondActivity does the same as an activity.
 */
final class SecondScreen extends Presentation {
    private final Shell shell;
    private FrameLayout root;

    SecondScreen(Context outer, Display d, Shell s) {
        super(outer, d);
        shell = s;
    }

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        if (getWindow() != null) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                    | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        }
        root = new FrameLayout(getContext());
        setContentView(root);
        immersive(root);
        shell.attachSecond(getContext(), root);
    }

    @Override
    protected void onStop() {
        shell.detachSecond(getContext());
        super.onStop();
    }

    /** No bars on the second screen: the whole of it ours. */
    @SuppressWarnings("deprecation")
    static void immersive(View v) {
        v.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }
}
