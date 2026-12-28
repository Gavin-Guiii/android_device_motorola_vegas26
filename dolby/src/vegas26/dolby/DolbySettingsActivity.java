// SPDX-FileCopyrightText: 2026 Gavin-Guiii
// SPDX-License-Identifier: Apache-2.0

package vegas26.dolby;

import android.os.Bundle;

import com.android.settingslib.collapsingtoolbar.CollapsingToolbarBaseActivity;

/** Settings page shell, injected into Settings > Sound & vibration. */
public class DolbySettingsActivity extends CollapsingToolbarBaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // The Fragment is restored on recreation, so only add it the first time
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(com.android.settingslib.collapsingtoolbar.R.id.content_frame,
                            new DolbySettingsFragment())
                    .commit();
        }
    }
}
