// SPDX-FileCopyrightText: 2026 Gavin-Guiii
// SPDX-License-Identifier: Apache-2.0

package vegas26.dolby;

import android.os.Bundle;
import android.os.UserManager;

import com.android.settingslib.widget.SettingsBasePreferenceFragment;

/** Only saves the settings; {@link DolbyController} listens and applies them. */
public class DolbySettingsFragment extends SettingsBasePreferenceFragment {
    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        // Same storage as DolbyController
        getPreferenceManager().setStorageDeviceProtected();
        setPreferencesFromResource(R.xml.dolby_settings, rootKey);
        // The effect belongs to the main user
        getPreferenceScreen().setEnabled(
                requireContext().getSystemService(UserManager.class).isSystemUser());
    }
}
