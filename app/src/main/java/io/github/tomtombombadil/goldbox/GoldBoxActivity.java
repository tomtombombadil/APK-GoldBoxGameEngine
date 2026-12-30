package io.github.tomtombombadil.goldbox;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;
import android.view.DisplayCutout;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;

import org.libsdl.app.SDLActivity;

import java.io.File;

/**
 * The game: SDL's activity running the port's front end and the engine
 * (libmain.so), told where the games, the settings and the log are - the
 * folder screen (SetupActivity) settled the folder.
 */
public class GoldBoxActivity extends SDLActivity {

    // ---- The app's own controls round the game (Shell; the front end's src/shell.*)

    /** A pad button down / up (the front end's Btn numbers). */
    static native void nativeButton(int button, boolean down);
    /** Where the game goes and the Enhanced Map/Party Display (w 0: none), in the surface's pixels; its view 0 both, 1 map, 2 party. */
    static native void nativeLayout(int gx, int gy, int gw, int gh, int cx, int cy, int cw, int ch, int view);

    /** The menu drawer's taps (MenuDrawer: CLOSE, CHOOSE, CHANGE, BACK, SET). */
    static native void nativeMenu(int op, int index, int value);

    /** The Enhanced Map/Party Display's pictures as the app placed them (view 4): groups of 7 - which, x, y, w, h, top row, rows. */
    static native void nativePictures(int[] v);

    /** The Character Editor page's taps (EditorView; the front end's android_editor_op): an op, a number, a text. */
    static native void nativeEditor(int op, int arg, String text);

    /** Two screens: the front end sends the Map / Party pictures' pixels (onShellPictures) while this is on. */
    static native void nativeRemote(boolean on);

    private Shell shell;
    private static java.lang.ref.WeakReference<GoldBoxActivity> now = new java.lang.ref.WeakReference<>(null);

    /** The running game's Shell (SecondActivity: the second screen's views are its). */
    static Shell shellNow() {
        final GoldBoxActivity a = now.get();
        return a == null || a.isFinishing() ? null : a.shell;
    }

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        if (mBrokenLibraries || mLayout == null) return;
        clearNavBar();
        shell = new Shell(this);
        now = new java.lang.ref.WeakReference<>(this);
        updateBack();
        mLayout.addView(shell.root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        // (the update check when the app opens - quiet, the GitHub build's alone; a moment after, the chooser up)
        // Never over a scan (Tom, 2026-12-07 - a new version often makes the first start look the games over again):
        // it waits until the scan's page is gone and the chooser or a game is up
        if (saved == null) mLayout.postDelayed(this::startCheck, 4000);
        // (a second screen - Tom, 2026-12-04: watched for as it comes and goes)
        final android.hardware.display.DisplayManager dm =
                (android.hardware.display.DisplayManager) getSystemService(DISPLAY_SERVICE);
        if (dm != null) dm.registerDisplayListener(displays, new android.os.Handler(getMainLooper()));
        ui.post(this::syncSecond);
    }

    /**
     * The navigation bar's background see-through (Android 5 and later): the AYN Thor paints its bar over the app though
     * Android reports it hidden, and in the old full-screen theme that bar's colour is black - a black band across the
     * chooser's foot (issue #2; 0.68.0 / 0.68.1 hadn't cleared it - Tom, 2026-12-30). Clear, the app's own colours show
     * under the gesture line, as the home screen's wallpaper does; Android's contrast scrim off (10 and later).
     */
    private void clearNavBar() {
        final android.view.Window w = getWindow();
        if (w == null || Build.VERSION.SDK_INT < 21) return;
        w.clearFlags(android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
        w.addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        w.setNavigationBarColor(android.graphics.Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 29) w.setNavigationBarContrastEnforced(false);
        if (Build.VERSION.SDK_INT >= 28) w.setNavigationBarDividerColor(android.graphics.Color.TRANSPARENT);
    }

    /**
     * The chooser out of the full-screen (immersive) mode: its navigation bar shown, see-through, the chooser drawn under
     * it to the screen's edge (the status bar stays hidden). The AYN Thor paints a black strip over an immersive app
     * where its hidden bar would be - 0.68.2's Layout line: window 1080 high, nav colour 00000000, the strip still
     * there - while its home screen, not immersive, shows the wallpaper to the bezel (issue #2, Tom 2026-12-30). A game
     * goes back to SDL's immersive mode. SDL re-hides the bars 2 s after any change while its full-screen flag is on -
     * not while the chooser is up (onSystemUiVisibilityChange below).
     */
    private boolean barsShown;

    void chooserBars(boolean show) {
        if (barsShown == show && !show) return;
        barsShown = show;
        final android.view.Window w = getWindow();
        if (w == null || Build.VERSION.SDK_INT < 19) return;
        final View d = w.getDecorView();
        if (show) {
            d.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        } else {
            d.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        }
    }

    @Override
    public void onSystemUiVisibilityChange(int visibility) {
        if (barsShown) return;          // (the chooser's bar stays: SDL would hide it again)
        super.onSystemUiVisibilityChange(visibility);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        // (back from another window - the update's installer, the email app - the chooser's bar as it was)
        if (hasFocus && barsShown) ui.postDelayed(() -> { if (barsShown) chooserBars(true); }, 150);
    }

    // ---- Two screens (Tom, 2026-12-04: the AYN Thor, the RG DS, a Retroid with its add-on)

    private SecondScreen presentation;
    private int secondOn = -1;              // (the display the second screen's views are on; -1 none)
    private long secondAsked;               // (when SecondActivity was last asked for)

    private final android.hardware.display.DisplayManager.DisplayListener displays =
            new android.hardware.display.DisplayManager.DisplayListener() {
                @Override public void onDisplayAdded(int id) { syncLater(); }
                @Override public void onDisplayRemoved(int id) { syncLater(); }
                @Override public void onDisplayChanged(int id) { syncLater(); }
            };

    private final Runnable syncNow = this::syncSecond;
    // (timers on the main thread's own handler: a view's posts can wait while its window moves between screens)
    private final android.os.Handler ui = new android.os.Handler(android.os.Looper.getMainLooper());

    private void syncLater() {
        ui.removeCallbacks(syncNow);
        ui.postDelayed(syncNow, 300);
    }

    /** The second screen's views on the screen that isn't the game's - or gone, with no such screen. */
    void syncSecond() {
        if (shell == null || isFinishing() || moving >= 0) return;      // (mid-move: when it's done)
        final android.view.Display other = Dual.second(this, Dual.displayOf(this));
        final int want = other == null ? -1 : other.getDisplayId();
        final boolean up = presentation != null || SecondActivity.current != null;
        if (want == secondOn && up == (want >= 0)) return;
        // (an activity just asked for and not up yet - a slow device: not asked for again meanwhile)
        if (want == secondOn && want >= 0 && android.os.SystemClock.uptimeMillis() - secondAsked < 4000) return;
        closeSecond();
        if (other == null) return;
        secondOn = want;
        if (Dual.presentable(other)) {
            try {
                presentation = new SecondScreen(this, other, shell);
                presentation.show();
                return;
            } catch (RuntimeException e) {
                android.util.Log.w("GoldBox", "second screen as a presentation: " + e);
                presentation = null;
            }
        }
        try {
            final Intent i = new Intent(this, SecondActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_MULTIPLE_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
            secondAsked = android.os.SystemClock.uptimeMillis();
            startActivity(i, Dual.exactly(want));      // (the primary too: never the caller's own screen)
        } catch (RuntimeException e) {
            android.util.Log.w("GoldBox", "second screen as an activity: " + e);
            secondOn = -1;
        }
    }

    private void closeSecond() {
        secondOn = -1;
        if (presentation != null) {
            try {
                presentation.dismiss();
            } catch (RuntimeException ignored) {
                // (its screen already gone)
            }
            presentation = null;
        }
        // (its task gone with it: a plain finish left the Thor's bottom screen showing the app after Back left it - the
        // process ended before Android had taken the activity down; Tom, 2026-12-30)
        if (SecondActivity.current != null) SecondActivity.current.finishAndRemoveTask();
        if (shell != null) shell.detachSecond(null);
    }

    /**
     * The second screen's window takes focus (true) while a typing box is up there - the keyboard needs a focused
     * window (Tom, 2026-12-04, his RG DS: the Character Editor's box brought none); false: back to never taking it,
     * so a controller's keys stay with the game.
     */
    void secondFocusable(boolean on) {
        final android.view.Window w = presentation != null ? presentation.getWindow()
                : SecondActivity.current != null ? SecondActivity.current.getWindow() : null;
        if (w == null) return;
        if (on) w.clearFlags(android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        else w.addFlags(android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
    }

    /** The front end: the screens it may offer Display › Game Screen for (1, or 2 with a second one). */
    public int screens() {
        return Dual.other(this, Dual.displayOf(this)) != null ? 2 : 1;
    }

    /** The front end: Display › Game Screen (0 Primary, 1 Secondary). */
    public int gameScreen() { return Dual.gameScreen(this); }

    /** The front end: Display's Screens - the map (0), the party (1), the journal (2): where each goes (Shell.dual). */
    public int dualSetting(int which) { return shell != null ? shell.dual(which) : 0; }

    /** The front end: a Screens line changed - which * 16 + its value. */
    public void onShellDual(int v) {
        runOnUiThread(() -> { if (shell != null) shell.setDual(v >> 4, v & 15); });
    }

    /** The front end: the game's screen has room beside the game (else Game's Screen is greyed for the pictures). */
    public int dualRoom() { return shell != null && shell.dualRoom() ? 1 : 0; }

    /** The front end: the journal's viewer is on the screen without the game - the game goes on while it's open. */
    public int journalAway() { return shell != null && shell.journalAway() ? 1 : 0; }

    /**
     * The front end: Display › Game Screen changed - kept, and the game moved to that screen (Android moves the
     * running game's task there; the second screen's views follow to the other one).
     */
    public void onShellGameScreen(int v) {
        runOnUiThread(() -> {
            Dual.setGameScreen(this, v);
            final int target = Dual.gameDisplay(this);
            if (target == Dual.displayOf(this) || Build.VERSION.SDK_INT < 26) return;
            closeSecond();
            try {
                final Intent i = new Intent(this, GoldBoxActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(i, android.app.ActivityOptions.makeBasic().setLaunchDisplayId(target).toBundle());
            } catch (RuntimeException e) {
                android.util.Log.w("GoldBox", "game screen: " + e);
            }
            // (the second screen's views put back once the game is on its new screen - looked for every half second, up
            // to 10 s; Android didn't move it: the next start puts the game there - SetupActivity starts it on that screen)
            moving = target;
            waitMoved(0);
        });
    }

    private int moving = -1;                // (the screen the game is being moved to; -1 none)

    private void waitMoved(int tries) {
        if (isFinishing() || moving < 0) return;
        if (Dual.displayOf(this) == moving || tries >= 20) {
            if (Dual.displayOf(this) != moving)
                android.widget.Toast.makeText(this, "The game moves to that screen the next time you start the app.",
                        android.widget.Toast.LENGTH_LONG).show();
            moving = -1;
            syncSecond();
            return;
        }
        ui.postDelayed(() -> waitMoved(tries + 1), 500);
    }

    /** The front end: the Map / Party pictures' pixels for the second screen (a null `a`: none shown now). */
    public void onShellPictures(int[] a, int[] b, int aRows, int bRows) {
        runOnUiThread(() -> { if (shell != null) shell.pictures(a, b); });
    }

    @Override
    public void onConfigurationChanged(android.content.res.Configuration c) {
        super.onConfigurationChanged(c);
        syncLater();        // (moved to another screen: the second screen's views to the other one)
    }

    @Override
    protected void onResume() {
        super.onResume();
        safely(() -> Updater.resume(this));
    }

    /** (the updater never takes the app down with it) */
    private static void safely(Runnable r) {
        try {
            r.run();
        } catch (Throwable t) {
            android.util.Log.w("GoldBox", "updater: " + t);
        }
    }

    /** Menu › System: Check for Updates is there (the front end asks: the GitHub build signed with our key). */
    public boolean canUpdate() {
        try {
            return Updater.available(this);
        } catch (Throwable t) {
            return false;
        }
    }

    /** Menu › System › Check for Updates (the front end calls this; `playing`: a game is open). */
    private void startCheck() {
        if (isFinishing() || mLayout == null) return;
        if (!startSettled()) {
            mLayout.postDelayed(this::startCheck, 2000);
            return;
        }
        safely(() -> Updater.check(this, true, false));
    }

    /** No scan running and the chooser or a game on screen (the updater's quiet offer waits for it too). */
    static boolean startSettled() {
        final Shell s = shellNow();
        return s != null && s.settled();
    }

    public void checkUpdate(boolean playing) {
        runOnUiThread(() -> safely(() -> Updater.check(this, false, playing)));
    }

    /** Menu › System › Change Log (the front end calls this): every version's notes. */
    public void showChangeLog() {
        runOnUiThread(() -> safely(() -> Notes.changeLog(this)));
    }

    /** The front end: what it has on screen changed (its game thread). */
    public void onShellState(int state) {
        runOnUiThread(() -> { if (shell != null) shell.setState(state); });
    }

    /** The front end: what one of its own screens shows (Shell.text's channels; its game thread). */
    public void onShellText(int channel, byte[] text) {
        if (channel == 3) {
            // The scan's page (Tom, 2026-12-22, Tab S2: the page stood at "Curse, map 6 of 14" while the scan went on
            // to the Dark Queen's 10th map): the front end sends the whole page with each counter, up to 20 a second;
            // each was queued and drawn in turn, so a slow device fell minutes behind (and held every copy). Only the
            // newest page is drawn: one waits on the UI thread at most, taking the latest text when it runs.
            scanText.set(text);
            if (scanPosted.compareAndSet(false, true))
                runOnUiThread(() -> {
                    scanPosted.set(false);
                    final byte[] t = scanText.getAndSet(null);
                    if (t != null && shell != null) shell.text(3, t);
                });
            return;
        }
        runOnUiThread(() -> { if (shell != null) shell.text(channel, text); });
    }

    private final java.util.concurrent.atomic.AtomicReference<byte[]> scanText =
            new java.util.concurrent.atomic.AtomicReference<>();
    private final java.util.concurrent.atomic.AtomicBoolean scanPosted = new java.util.concurrent.atomic.AtomicBoolean();

    /**
     * The scan's step for the game chooser (its game thread, while the scan's page is up): the
     * game's box art (the launcher's JPEG, decoded whole here) or its logo (rgba, w x h, from the
     * engine's icon reader) saved as out - the chooser only reads it later.
     */
    public static boolean saveArt(String jpeg, byte[] rgba, int w, int h, String out) {
        Bitmap b = null;
        try {
            boolean photo = false;
            if (jpeg != null && !jpeg.isEmpty()) {
                final BitmapFactory.Options o = new BitmapFactory.Options();
                o.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(jpeg, o);
                int sample = 1;
                while (Math.max(o.outWidth, o.outHeight) / (sample * 2) >= 1200) sample *= 2;
                final BitmapFactory.Options d = new BitmapFactory.Options();
                d.inSampleSize = sample;
                b = BitmapFactory.decodeFile(jpeg, d);
                photo = b != null;
            }
            if (b == null && rgba != null && w > 0 && h > 0 && rgba.length >= w * h * 4) {
                b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                b.copyPixelsFromBuffer(java.nio.ByteBuffer.wrap(rgba));       // (R G B A bytes, as ARGB_8888 keeps them)
            }
            if (b == null) return false;
            final File f = new File(out);
            final File dir = f.getParentFile();
            if (dir != null) dir.mkdirs();
            // (compress's answer kept: a full disk had saved an empty picture and said yes - the code review's m13)
            boolean ok;
            try (java.io.FileOutputStream os = new java.io.FileOutputStream(f)) {
                ok = b.compress(photo ? Bitmap.CompressFormat.JPEG : Bitmap.CompressFormat.PNG, 90, os);
            }
            if (!ok) f.delete();
            return ok;
        } catch (Exception | OutOfMemoryError e) {
            new File(out).delete();
            return false;
        } finally {
            if (b != null) b.recycle();
        }
    }

    /** The front end: Controls - Button Size / Opacity for the pad (its game thread). */
    public void onShellPad(int size, int alpha) {
        runOnUiThread(() -> { if (shell != null) shell.padStyle(size, alpha); });
    }

    /** The front end: Y on a controller - the Enhanced Map/Party Display out / away (its game thread). */
    public void onShellCompanion() {
        runOnUiThread(() -> { if (shell != null) shell.toggleCompanion(); });
    }

    private static boolean fromController(InputDevice d, int source) {
        final int s = d != null ? d.getSources() : source;
        return (s & InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD
                || (s & InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
                || (s & InputDevice.SOURCE_DPAD) == InputDevice.SOURCE_DPAD && d != null && !d.isVirtual();
    }

    // ---- Back on Android 13 and later (the manifest's enableOnBackInvokedCallback): the app takes it everywhere
    // (Tom, 2026-12-04: at the chooser Android's own Back didn't leave the app - it only moves the task behind, and
    // on a two-screen device it could do nothing) - back() leaves at the chooser with nothing over it
    // (finishAndRemoveTask), anywhere else it is the game's B (a journal entry's close)
    private Object backCallback;        // (an OnBackInvokedCallback - kept as Object for Android 12 and older)
    private long lastBack;

    /** Back's owner, the app's callback: registered once (called after anything that changes what Back does). */
    void updateBack() {
        if (Build.VERSION.SDK_INT < 33 || shell == null || backCallback != null) return;
        backCallback = (android.window.OnBackInvokedCallback) this::back;
        getOnBackInvokedDispatcher().registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                (android.window.OnBackInvokedCallback) backCallback);
    }

    /**
     * Out of the app (Back at the chooser): this task gone from Recents too, so nothing of the app - not the first-start
     * screens - comes back after it (Tom, 2026-11-29, his Tab S2).
     */
    private void leave() {
        finishAndRemoveTask();
    }

    /** Back as the app takes it: a journal entry closed, else the game's B (as the Back key's). */
    private void back() {
        final long now = android.os.SystemClock.uptimeMillis();
        if (now - lastBack < 150) return;           // (a Back key and its callback both: once)
        lastBack = now;
        if (shell == null) return;
        if (shell.backLeaves()) {
            leave();
            return;
        }
        if (shell.musicUp()) {
            shell.musicClose();
            return;
        }
        if (shell.pdf().isUp() && shell.viewerKeys()) {
            shell.pdf().close();
            return;
        }
        if (shell.editor().isUp()) {
            shell.editor().back();
            return;
        }
        if (shell.jump().isUp()) {
            shell.jump().cancel();
            return;
        }
        if (shell.journal().isUp() && shell.viewerKeys()) {
            shell.journal().back();
            return;
        }
        SDLActivity.onNativeKeyDown(KeyEvent.KEYCODE_BACK);
        SDLActivity.onNativeKeyUp(KeyEvent.KEYCODE_BACK);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        // (Back at the game chooser closes the app - Tom, 2026-11-24; elsewhere it is the game's B)
        if (shell != null && event.getKeyCode() == KeyEvent.KEYCODE_BACK && shell.backLeaves()) {
            if (event.getAction() == KeyEvent.ACTION_UP) leave();
            return true;
        }
        // (a controller in use: no pad - a touch brings it back)
        if (shell != null && event.getAction() == KeyEvent.ACTION_DOWN && event.getKeyCode() != KeyEvent.KEYCODE_BACK
                && fromController(event.getDevice(), event.getSource())) shell.controller(true);
        // (the GBC music panel up: Back closes it)
        if (shell != null && shell.musicUp() && event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
            if (event.getAction() == KeyEvent.ACTION_UP) back();
            return true;
        }
        // (a PDF or a journal entry up: Back, B and the rest are its own - not the game's)
        if (shell != null && shell.viewerKeys() && shell.pdf().key(event)) return true;
        // (the Character Editor: Back closes it, its changes kept - its typing box is a window of its own)
        if (shell != null && (shell.editor().isUp() || shell.jump().isUp()) && event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
            if (event.getAction() == KeyEvent.ACTION_UP) back();
            return true;
        }
        if (shell != null && shell.viewerKeys() && shell.journal().key(event)) return true;
        return super.dispatchKeyEvent(event);
    }

    @Override
    public boolean dispatchGenericMotionEvent(MotionEvent event) {
        if (shell != null && fromController(event.getDevice(), event.getSource())) shell.controller(true);
        if (shell != null && fromController(event.getDevice(), event.getSource()) && shell.journal().motion(event)) return true;
        return super.dispatchGenericMotionEvent(event);
    }

    @Override
    protected String[] getLibraries() {
        return new String[] {"c++_shared", "SDL2", "main"};
    }

    // (the folders as getArguments gave them to the front end - worked out once, read by deviceInfo / reportProblem /
    // exportState on the front end's thread: the code review's m14)
    private volatile String argGames, argConf, argLog;

    @Override
    protected String[] getArguments() {
        final Intent i = getIntent();
        String games = i != null ? i.getStringExtra(SetupActivity.EXTRA_GAMES) : null;
        String conf = i != null ? i.getStringExtra(SetupActivity.EXTRA_CONF) : null;
        String log = i != null ? i.getStringExtra(SetupActivity.EXTRA_LOG) : null;
        if (games == null || conf == null || log == null) {
            // (started again by Android without the folder screen: the same folder)
            games = SetupActivity.gamesDir(this).getAbsolutePath();
            conf = SetupActivity.confDir(this).getAbsolutePath();
            log = SetupActivity.logFile(this).getAbsolutePath();
        }
        argGames = games;
        argConf = conf;
        argLog = log;
        final String game = i != null ? i.getStringExtra(SetupActivity.EXTRA_GAME) : null;
        if (game != null && !game.isEmpty())
            return new String[] {"--games", games, "--conf", conf, "--log", log, "--app-version", appVersion(),
                    "--game-folder", game};
        return new String[] {"--games", games, "--conf", conf, "--log", log, "--app-version", appVersion()};
    }

    private String appVersion() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "?";
        }
    }

    /** Device Info's lines of the device (the front end calls this): "name\tvalue" lines - Report's, as DEVICE.TXT. */
    public String deviceInfo() {
        folders();
        final StringBuilder b = new StringBuilder();
        for (String[] f : Report.device(this, argGames)) b.append(f[0]).append('\t').append(f[1]).append('\n');
        return b.toString();
    }

    /** Menu › System › Report a Problem, and the chooser's hold menu (the front end calls this, with what it knows:
     *  "key\tvalue" lines - the game, where in it, the games found, the snapshot's folder, its versions). */
    public void reportProblem(String info) {
        folders();
        final Report r = Report.parse(info, argGames, argConf, argLog, appVersion());
        runOnUiThread(() -> { if (!isFinishing() && !isDestroyed()) ReportDialog.show(this, r); });
    }

    /** (getArguments not yet run - never so once the front end is going - worked out now) */
    private void folders() {
        if (argGames == null) getArguments();
    }

    /** Developer Mode's Export Game State (the front end calls this: "export", then the save's folder, Where Am I,
     *  the screenshot, the versions). */
    public void exportState(String info) {
        folders();
        final Report r = Report.parse(info, argGames, argConf, argLog, appVersion());
        runOnUiThread(() -> { if (!isFinishing() && !isDestroyed()) ExportDialog.show(this, r); });
    }

    /** The Journal list's Documents: a game's PDF (its device path), a page at a time (the front end calls this). */
    public void openPdf(String path, String title, int page) {
        runOnUiThread(() -> { if (shell != null) shell.openPdf(path, title, page); });
    }

    /**
     * Start - System - Games Folder (the front end calls this, then ends):
     * the folder screen opens to choose another folder.
     */
    public void chooseFolder() {
        runOnUiThread(() -> {
            final Intent i = new Intent(this, SetupActivity.class);
            i.putExtra(SetupActivity.EXTRA_CHANGE, true);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        });
    }

    /**
     * The camera cutout's / notch's safe margins - left, top, right, bottom in
     * pixels (0s without one). The front end asks about once a second and
     * keeps the game, the on-screen buttons and the Enhanced Map/Party Display out of them
     * (Tom's Pixel 10a, 2026-11-23: the cutout sat in the top centre of the
     * game in portrait). SDL draws into the cutout's edge (SHORT_EDGES), so
     * these are in the same pixels as its surface.
     */
    public int[] cutoutInsets() {
        final int[] r = new int[4];
        if (Build.VERSION.SDK_INT < 23) return r;           // (Android 5: no insets to read - none counted, as before)
        final View v = getWindow() != null ? getWindow().getDecorView() : null;
        final WindowInsets wi = v != null ? v.getRootWindowInsets() : null;
        if (wi == null) return r;
        if (Build.VERSION.SDK_INT >= 28) {
            final DisplayCutout dc = wi.getDisplayCutout();
            if (dc != null) {
                r[0] = dc.getSafeInsetLeft();
                r[1] = dc.getSafeInsetTop();
                r[2] = dc.getSafeInsetRight();
                r[3] = dc.getSafeInsetBottom();
            }
        }
        // (a navigation bar Android keeps on screen - the AYN Thor's top screen: the chooser's foot ran under it,
        // Tom, 2026-12-04 - counts as the cutout does; a hidden one, or one only swiped in for a moment, counts nothing)
        final int[] bars = new int[4];
        if (Build.VERSION.SDK_INT >= 30) {
            final android.graphics.Insets in = wi.getInsets(WindowInsets.Type.systemBars());
            bars[0] = in.left; bars[1] = in.top; bars[2] = in.right; bars[3] = in.bottom;
        } else {
            bars[0] = wi.getSystemWindowInsetLeft(); bars[1] = wi.getSystemWindowInsetTop();
            bars[2] = wi.getSystemWindowInsetRight(); bars[3] = wi.getSystemWindowInsetBottom();
        }
        // (only what lies over the app's own view: where Android already lays the window out above the bar, nothing)
        final View content = findViewById(android.R.id.content);
        if (content != null && v.getWidth() > 0 && content.getWidth() > 0) {
            final int[] cl = new int[2], dl = new int[2];
            content.getLocationInWindow(cl);
            v.getLocationInWindow(dl);
            final int cx = cl[0] - dl[0], cy = cl[1] - dl[1];
            bars[0] = Math.max(0, bars[0] - cx);
            bars[1] = Math.max(0, bars[1] - cy);
            bars[2] = Math.max(0, cx + content.getWidth() - (v.getWidth() - bars[2]));
            bars[3] = Math.max(0, cy + content.getHeight() - (v.getHeight() - bars[3]));
        }
        for (int i = 0; i < 4; ++i) r[i] = Math.max(r[i], bars[i]);
        return r;
    }

    /**
     * The navigation bar's room even while it is hidden (Android 11 and later; 0s before): the AYN Thor's top screen
     * paints its bar black over the app though Android reports it hidden (issue #2, Tom 2026-12-30: window 1080 high,
     * bars 0, hidden ones 0/55/0/55). The app's own pages - the chooser - keep their buttons above it.
     */
    int[] navRoom() {
        final int[] r = new int[4];
        if (Build.VERSION.SDK_INT < 30) return r;
        final View v = getWindow() != null ? getWindow().getDecorView() : null;
        final WindowInsets wi = v != null ? v.getRootWindowInsets() : null;
        if (wi == null) return r;
        final android.graphics.Insets n = wi.getInsetsIgnoringVisibility(WindowInsets.Type.navigationBars());
        r[0] = n.left; r[1] = n.top; r[2] = n.right; r[3] = n.bottom;
        return r;
    }

    /** What the layout is told and why (Report a Problem's DEVICE.TXT / Device Info): the window, the screen, the bars. */
    String layoutInfo() {
        final StringBuilder b = new StringBuilder();
        final View v = getWindow() != null ? getWindow().getDecorView() : null;
        final View content = findViewById(android.R.id.content);
        if (v == null || content == null) return "";
        final android.util.DisplayMetrics real = new android.util.DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(real);
        b.append("screen ").append(real.widthPixels).append(" x ").append(real.heightPixels);
        b.append(", window ").append(v.getWidth()).append(" x ").append(v.getHeight());
        final int[] cs = new int[2];
        content.getLocationOnScreen(cs);
        b.append(", app ").append(content.getWidth()).append(" x ").append(content.getHeight())
         .append(" at ").append(cs[0]).append(',').append(cs[1]);
        final android.graphics.Rect vis = new android.graphics.Rect();
        v.getWindowVisibleDisplayFrame(vis);
        b.append(", visible ").append(vis.left).append(',').append(vis.top).append(" - ").append(vis.right).append(',').append(vis.bottom);
        final WindowInsets wi = Build.VERSION.SDK_INT >= 23 ? v.getRootWindowInsets() : null;
        if (wi != null && Build.VERSION.SDK_INT >= 30) {
            final android.graphics.Insets s = wi.getInsets(WindowInsets.Type.systemBars());
            final android.graphics.Insets h = wi.getInsetsIgnoringVisibility(WindowInsets.Type.systemBars());
            b.append(", bars ").append(s.left).append('/').append(s.top).append('/').append(s.right).append('/').append(s.bottom)
             .append(" (hidden ones too: ").append(h.left).append('/').append(h.top).append('/').append(h.right).append('/')
             .append(h.bottom).append(')');
        }
        if (Build.VERSION.SDK_INT >= 21 && getWindow() != null)
            b.append(", nav colour ").append(String.format("%08X", getWindow().getNavigationBarColor()));
        final int[] ins = cutoutInsets();
        b.append(", kept clear ").append(ins[0]).append('/').append(ins[1]).append('/').append(ins[2]).append('/').append(ins[3]);
        return b.toString();
    }

    /**
     * A home-screen shortcut tapped while the app runs (singleInstance: the running one gets it).
     * At the chooser with nothing over it, nothing is lost: the app starts again on that game
     * (the folder screen, in its own process, waits for this one to end - SetupActivity.play).
     * In a game, the game in play comes back as it was - a shortcut never ends a game unsaved.
     */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        final String game = intent != null ? intent.getStringExtra(SetupActivity.EXTRA_GAME) : null;
        if (game == null || game.isEmpty() || shell == null || !shell.backLeaves()) return;
        final Intent i = new Intent(this, SetupActivity.class);
        i.putExtra(SetupActivity.EXTRA_GAME, game);
        i.putExtra(SetupActivity.EXTRA_RESTART, true);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
        finish();
    }

    /** Android short of memory: the PDF viewer's pages ahead let go (the code review's m17). */
    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (shell != null) shell.pdf().trim(level);
    }

    @Override
    protected void onDestroy() {
        final android.hardware.display.DisplayManager dm =
                (android.hardware.display.DisplayManager) getSystemService(DISPLAY_SERVICE);
        if (dm != null) dm.unregisterDisplayListener(displays);
        ui.removeCallbacksAndMessages(null);
        moving = -1;
        final boolean second = SecondActivity.current != null;
        closeSecond();
        super.onDestroy();
        // The front end keeps its state in statics, as a program does: a fresh
        // process for the next start, not this one's leftovers (the folder
        // screen runs in a process of its own, so it stays). With the second screen an activity of its own, the
        // process ends once Android has taken that one down (SecondActivity.onDestroy), or after a second at most
        if (isFinishing()) {
            if (!second) System.exit(0);
            else {
                SecondActivity.exitAfter = true;
                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> System.exit(0), 1000);
            }
        }
    }
}
