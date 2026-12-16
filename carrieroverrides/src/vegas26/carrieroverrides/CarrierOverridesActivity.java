// SPDX-FileCopyrightText: 2026 Gavin-Guiii
// SPDX-License-Identifier: Apache-2.0

package vegas26.carrieroverrides;

import android.os.Bundle;

import com.android.settingslib.collapsingtoolbar.CollapsingToolbarBaseActivity;

/**
 * Settings page shell: collapsing toolbar Activity hosting the Fragment.
 * Injected into Settings > Network & internet via IA_SETTINGS in the manifest.
 */
public class CarrierOverridesActivity extends CollapsingToolbarBaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(com.android.settingslib.collapsingtoolbar.R.id.content_frame,
                            new CarrierOverridesFragment())
                    .commit();
        }
    }
}
