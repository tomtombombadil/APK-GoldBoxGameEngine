package io.github.tomtombombadil.goldbox;

import android.app.Activity;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.FrameLayout;

/**
 * The second screen as an activity of its own (Tom, 2026-12-04: dual-screen devices) - where a presentation window
 * can't go: the primary screen while the game is on the secondary (Display › Game Screen: Secondary), or a second
 * screen Android doesn't offer presentations on. Never focusable: the controller's keys stay with the game.
 */
public final class SecondActivity extends Activity {
    static SecondActivity current;
    private FrameLayout root;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        final Shell s = GoldBoxActivity.shellNow();
        if (s == null) {
            finish();
            return;
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        root = new FrameLayout(this);
        setContentView(root);
        SecondScreen.immersive(root);
        current = this;
        s.attachSecond(this, root);
    }

    @Override
    protected void onDestroy() {
        if (current == this) {
            current = null;
            final Shell s = GoldBoxActivity.shellNow();
            if (s != null) s.detachSecond(this);
        }
        super.onDestroy();
    }
}
