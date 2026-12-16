// SPDX-FileCopyrightText: 2026 Gavin-Guiii
// SPDX-License-Identifier: Apache-2.0

package vegas26.battery;

import android.content.Context;
import android.os.Bundle;
import android.widget.Toast;

import androidx.preference.ListPreference;

import com.android.settingslib.widget.SettingsBasePreferenceFragment;

/** Charge limit: off / 80% / 85% / 90% / 95% */
public class BatterySettingsFragment extends SettingsBasePreferenceFragment {
    private static final String KEY_CHARGE_LIMIT = "charge_limit";

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.battery_settings, rootKey);

        ListPreference limit = findPreference(KEY_CHARGE_LIMIT);
        limit.setValue(String.valueOf(ChargeLimit.getSaved(requireContext())));
        limit.setOnPreferenceChangeListener((preference, newValue) -> {
            int upper = Integer.parseInt((String) newValue);
            Context appContext = requireContext().getApplicationContext();
            // The HAL call may block, so use a background thread. On failure show a
            // toast; the value is saved and applied again at next boot.
            new Thread(() -> {
                if (!ChargeLimit.saveAndApply(appContext, upper)) {
                    appContext.getMainExecutor().execute(() -> Toast.makeText(appContext,
                            R.string.charge_limit_failed,
                            Toast.LENGTH_LONG).show());
                }
            }, "Vegas26Battery-apply").start();
            // true: let the ListPreference update its value and summary
            return true;
        });
    }
}
