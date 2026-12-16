// SPDX-FileCopyrightText: 2026 Gavin-Guiii
// SPDX-License-Identifier: Apache-2.0

package vegas26.gestures;

import android.os.Bundle;
import android.os.SystemProperties;
import android.util.Log;

import androidx.preference.ListPreference;
import androidx.preference.SwitchPreferenceCompat;

import com.android.settingslib.widget.SettingsBasePreferenceFragment;

/**
 * Screen-off gesture settings. Both only set persist properties:
 * <ul>
 *   <li>tap to wake (0 off / 1 single / 2 double): init.vegas26.gestures.rc writes it to the touch driver</li>
 *   <li>lift to wake (on / off): GestureService registers or unregisters the Ltv sensor</li>
 * </ul>
 */
public class TapGestureSettingsFragment extends SettingsBasePreferenceFragment {
    private static final String TAG = "Vegas26Gestures";

    private static final String KEY_TAP_MODE = "tap_mode";
    private static final String PROP_TAP_MODE = "persist.vegas26.gesture.tap_mode";
    /** Same default as the rc file */
    private static final String DEFAULT_TAP_MODE = "0";

    private static final String KEY_LIFT_TO_WAKE = "lift_to_wake";

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.tap_gesture_settings, rootKey);

        ListPreference tapMode = findPreference(KEY_TAP_MODE);
        tapMode.setValue(SystemProperties.get(PROP_TAP_MODE, DEFAULT_TAP_MODE));
        tapMode.setOnPreferenceChangeListener((preference, newValue) -> {
            try {
                SystemProperties.set(PROP_TAP_MODE, (String) newValue);
            } catch (RuntimeException e) {
                // e.g. denied by SELinux: return false to keep the old value
                Log.e(TAG, "Failed to set " + PROP_TAP_MODE, e);
                return false;
            }
            Log.i(TAG, "Tap mode set to " + newValue);
            // true: let the ListPreference update its value and summary
            return true;
        });

        SwitchPreferenceCompat liftToWake = findPreference(KEY_LIFT_TO_WAKE);
        liftToWake.setChecked(SystemProperties.getBoolean(GestureService.PROP_LIFT_TO_WAKE,
                GestureService.DEFAULT_LIFT_TO_WAKE));
        liftToWake.setOnPreferenceChangeListener((preference, newValue) -> {
            try {
                SystemProperties.set(GestureService.PROP_LIFT_TO_WAKE,
                        (Boolean) newValue ? "true" : "false");
            } catch (RuntimeException e) {
                Log.e(TAG, "Failed to set " + GestureService.PROP_LIFT_TO_WAKE, e);
                return false;
            }
            Log.i(TAG, "Lift to wake set to " + newValue);
            GestureService.notifyLiftToWakeChanged(requireContext());
            return true;
        });
    }
}
