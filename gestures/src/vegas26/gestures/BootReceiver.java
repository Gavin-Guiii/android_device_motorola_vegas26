// SPDX-FileCopyrightText: 2026 Gavin-Guiii
// SPDX-License-Identifier: Apache-2.0

package vegas26.gestures;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/**
 * Starts {@link GestureService} at boot.
 *
 * <p>Runs on both LOCKED_BOOT_COMPLETED and BOOT_COMPLETED; starting a running
 * service again only calls onStartCommand.
 */
public class BootReceiver extends BroadcastReceiver {
    private static final String TAG = "Vegas26Gestures";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.i(TAG, "Boot broadcast: " + intent.getAction() + ", starting GestureService");
        // Runs as system, so background start limits don't apply
        context.startService(new Intent(context, GestureService.class));
    }
}
