// SPDX-FileCopyrightText: 2026 Gavin-Guiii
// SPDX-License-Identifier: Apache-2.0

package vegas26.battery;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.util.Log;

/**
 * Charge limit: saves the setting and applies it via the stock Moto health HAL.
 *
 * <p>motorola.hardware.health.IMotoHealth has no public .aidl. The transaction
 * code and arguments come from the client in the stock services.jar:
 * <ul>
 *   <li>setChgLimits(int lower, int upper) returns int, code FIRST_CALL_TRANSACTION + 1.
 *       Both values are -1..100 with lower &lt;= upper; -1 means no limit.</li>
 * </ul>
 * The HAL writes /sys/module/qpnp_adaptive_charge/parameters/{lower,upper}_limit;
 * charging stops at upper and resumes at lower.
 */
final class ChargeLimit {
    private static final String TAG = "Vegas26Battery";

    private static final String HAL_SERVICE = "motorola.hardware.health.IMotoHealth/default";
    private static final String HAL_DESCRIPTOR = "motorola.hardware.health.IMotoHealth";
    private static final int TRANSACTION_SET_CHG_LIMITS = IBinder.FIRST_CALL_TRANSACTION + 1;

    /** No limit (stock default) */
    static final int NO_LIMIT = -1;
    /** Charging resumes at upper minus this, to avoid toggling near the limit */
    private static final int RESUME_GAP = 5;

    private static final String PREFS = "charge_limit";
    private static final String KEY_UPPER = "upper";

    private ChargeLimit() {}

    /** Device-protected storage, readable before the first unlock */
    private static SharedPreferences prefs(Context context) {
        return context.createDeviceProtectedStorageContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static int getSaved(Context context) {
        return prefs(context).getInt(KEY_UPPER, NO_LIMIT);
    }

    /** Saves and applies the limit. Call from a background thread (may block). */
    static boolean saveAndApply(Context context, int upper) {
        prefs(context).edit().putInt(KEY_UPPER, upper).commit();
        return apply(upper);
    }

    /** Applies the saved limit (at boot). Call from a background thread. */
    static boolean applySaved(Context context) {
        return apply(getSaved(context));
    }

    private static boolean apply(int upper) {
        int lower = upper == NO_LIMIT ? NO_LIMIT : upper - RESUME_GAP;
        IBinder hal = ServiceManager.waitForDeclaredService(HAL_SERVICE);
        if (hal == null) {
            Log.e(TAG, HAL_SERVICE + " not available");
            return false;
        }
        Parcel data = Parcel.obtain(hal);
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(HAL_DESCRIPTOR);
            data.writeInt(lower);
            data.writeInt(upper);
            hal.transact(TRANSACTION_SET_CHG_LIMITS, data, reply, 0);
            reply.readException();
            int result = reply.readInt();
            Log.i(TAG, "setChgLimits(lower=" + lower + ", upper=" + upper + ") = " + result);
            return result == 0;
        } catch (RemoteException | RuntimeException e) {
            Log.e(TAG, "setChgLimits(lower=" + lower + ", upper=" + upper + ") failed", e);
            return false;
        } finally {
            data.recycle();
            reply.recycle();
        }
    }
}
