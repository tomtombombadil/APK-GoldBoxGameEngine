package io.github.tomtombombadil.goldbox;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.widget.Toast;

/**
 * Android's installer on the update (Updater.install): its confirmation screen when it needs the player's yes,
 * a word if it failed. Success needs nothing - Android replaces the app (it closes; opened again, it is the new one).
 */
public final class UpdateReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        final int status = i.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            // (Android 13+: the typed call - the untyped one is deprecated there; the code review's m4)
            @SuppressWarnings("deprecation")
            final Intent confirm = android.os.Build.VERSION.SDK_INT >= 33
                    ? i.getParcelableExtra(Intent.EXTRA_INTENT, Intent.class) : i.getParcelableExtra(Intent.EXTRA_INTENT);
            if (confirm != null) {
                confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                c.startActivity(confirm);
            }
        } else if (status != PackageInstaller.STATUS_SUCCESS && status != PackageInstaller.STATUS_FAILURE_ABORTED) {
            Toast.makeText(c, "The update didn't install. Try Check for Updates again later.", Toast.LENGTH_LONG).show();
        }
    }
}
