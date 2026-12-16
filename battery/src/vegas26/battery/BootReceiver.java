// SPDX-FileCopyrightText: 2026 Gavin-Guiii
// SPDX-License-Identifier: Apache-2.0

package vegas26.battery;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Applies the charge limit at boot; the module parameter resets to -1 (none).
 *
 * <p>Runs on both LOCKED_BOOT_COMPLETED and BOOT_COMPLETED; setting it twice is fine.
 * Waiting for the HAL may block, so goAsync() and a background thread are used.
 */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        PendingResult result = goAsync();
        new Thread(() -> {
            try {
                ChargeLimit.applySaved(context);
            } finally {
                result.finish();
            }
        }, "Vegas26Battery-boot").start();
    }
}
