// SPDX-FileCopyrightText: 2026 Gavin-Guiii
// SPDX-License-Identifier: Apache-2.0

package vegas26.gpuoverclock;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemProperties;
import android.os.UserManager;
import android.util.Log;

import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.SwitchPreferenceCompat;

import com.android.settingslib.widget.SettingsBasePreferenceFragment;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/**
 * Only sets persist properties; init.vegas26.gpuoverclock.rc writes them to the
 * GPU driver, now and at every boot.
 */
public class GpuOverclockFragment extends SettingsBasePreferenceFragment {
    private static final String TAG = "Vegas26GpuOverclock";

    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_FREQ = "freq";
    private static final String KEY_CURRENT = "current";

    /** Also in the rc file */
    private static final String PROP_ENABLED = "persist.vegas26.gpu_oc.enabled";
    private static final String PROP_FREQ = "persist.vegas26.gpu_oc.freq";

    /** Frequencies in MHz that this chip can use, separated by spaces */
    private static final Path AVAILABLE_FREQS =
            Path.of("/sys/module/mtk_gpufreq_mt6835/parameters/oc_available");
    /** Current highest frequency (kHz) and its voltage (mV x 100) */
    private static final Path MAX_OPP =
            Path.of("/sys/module/mtk_gpufreq_mt6835/parameters/oc_max_opp");

    /** init needs a moment to apply a change */
    private static final int[] REFRESH_DELAYS_MS = {200, 1000};

    /** From here on the voltage is at the limit */
    private static final int EXPERIMENTAL_FREQ = 1250;

    private final Handler mHandler = new Handler(Looper.getMainLooper());

    private SwitchPreferenceCompat mEnabled;
    private ListPreference mFreq;
    private Preference mCurrent;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.gpu_overclock_settings, rootKey);
        mEnabled = findPreference(KEY_ENABLED);
        mFreq = findPreference(KEY_FREQ);
        mCurrent = findPreference(KEY_CURRENT);

        String[] freqs = readParameter(AVAILABLE_FREQS);
        if (freqs.length == 0) {
            mEnabled.setSummary(R.string.unsupported);
            mEnabled.setEnabled(false);
            mFreq.setVisible(false);
            return;
        }

        mFreq.setEntryValues(freqs);
        mFreq.setEntries(Arrays.stream(freqs).map(this::getEntry).toArray(String[]::new));
        String freq = SystemProperties.get(PROP_FREQ);
        // The lowest one by default
        mFreq.setValue(Arrays.asList(freqs).contains(freq) ? freq : freqs[0]);
        mFreq.setOnPreferenceChangeListener(
                (preference, newValue) -> setProperty(PROP_FREQ, (String) newValue));

        mEnabled.setChecked(SystemProperties.getBoolean(PROP_ENABLED, false));
        mEnabled.setOnPreferenceChangeListener((preference, newValue) -> {
            if ((Boolean) newValue) {
                // The dialog turns it on
                confirm();
                return false;
            }
            return setProperty(PROP_ENABLED, "0");
        });

        // One setting for the whole phone, owned by the main user
        getPreferenceScreen().setEnabled(
                requireContext().getSystemService(UserManager.class).isSystemUser());
    }

    @Override
    public void onResume() {
        super.onResume();
        updateCurrent();
    }

    @Override
    public void onPause() {
        super.onPause();
        mHandler.removeCallbacksAndMessages(null);
    }

    private void updateCurrent() {
        String[] opp = readParameter(MAX_OPP);
        mCurrent.setVisible(opp.length == 2);
        if (opp.length == 2) {
            mCurrent.setSummary(getString(R.string.current_summary,
                    Integer.parseInt(opp[0]) / 1000,
                    new BigDecimal(opp[1]).movePointLeft(5).stripTrailingZeros()
                            .toPlainString()));
        }
    }

    private void confirm() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.confirm_title)
                .setMessage(R.string.confirm_message)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.confirm_ok, (dialog, which) -> {
                    // The frequency first, enabled applies it
                    if (setProperty(PROP_FREQ, mFreq.getValue())
                            && setProperty(PROP_ENABLED, "1")) {
                        mEnabled.setChecked(true);
                    }
                })
                .show();
    }

    private String getEntry(String freq) {
        int mhz = Integer.parseInt(freq);
        return getString(mhz >= EXPERIMENTAL_FREQ
                ? R.string.freq_entry_experimental : R.string.freq_entry, mhz);
    }

    /** Reads a driver parameter with values separated by spaces */
    private static String[] readParameter(Path path) {
        try {
            String values = Files.readString(path).trim();
            return values.isEmpty() ? new String[0] : values.split(" ");
        } catch (IOException e) {
            Log.e(TAG, "Failed to read " + path, e);
            return new String[0];
        }
    }

    private boolean setProperty(String name, String value) {
        try {
            SystemProperties.set(name, value);
        } catch (RuntimeException e) {
            // e.g. denied by SELinux
            Log.e(TAG, "Failed to set " + name, e);
            return false;
        }
        Log.i(TAG, name + " set to " + value);
        for (int delay : REFRESH_DELAYS_MS) {
            mHandler.postDelayed(this::updateCurrent, delay);
        }
        return true;
    }
}
