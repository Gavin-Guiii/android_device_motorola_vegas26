// SPDX-FileCopyrightText: 2026 Gavin-Guiii
// SPDX-License-Identifier: Apache-2.0

package vegas26.carrieroverrides;

import android.content.Context;
import android.os.Bundle;
import android.os.PersistableBundle;
import android.telephony.CarrierConfigManager;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.util.Log;

import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceScreen;
import androidx.preference.SwitchPreferenceCompat;

import com.android.settingslib.widget.SettingsBasePreferenceFragment;

import java.util.List;

/**
 * Lists common boolean carrier config items per SIM; toggling one overrides it.
 *
 * <p>Switches show the effective value (carrier default plus overrides) from
 * CarrierConfigManager. Toggling calls overrideConfig(subId, {key: value}, true),
 * which merges with existing overrides and is saved per SIM in /data.
 * "Reset to carrier defaults" passes null to clear all overrides for the SIM.
 *
 * <p>The page is rebuilt on CarrierConfigChangeListener, so it always shows real values.
 */
public class CarrierOverridesFragment extends SettingsBasePreferenceFragment {
    private static final String TAG = "Vegas26CarrierOverrides";

    /** An overridable item: CarrierConfigManager key, title and summary */
    private static final class Flag {
        final String key;
        final int title;
        final int summary;

        Flag(String key, int title, int summary) {
            this.key = key;
            this.title = title;
            this.summary = summary;
        }
    }

    // In UI order. Booleans only. No video calling (carrier_vt_available_bool):
    // there is no stock vtservice.
    private static final Flag[] FLAGS = {
        // VoLTE
        new Flag(CarrierConfigManager.KEY_CARRIER_VOLTE_AVAILABLE_BOOL,
                R.string.volte_available_title, R.string.volte_available_summary),
        new Flag(CarrierConfigManager.KEY_HIDE_ENHANCED_4G_LTE_BOOL,
                R.string.hide_volte_title, R.string.hide_volte_summary),
        new Flag(CarrierConfigManager.KEY_EDITABLE_ENHANCED_4G_LTE_BOOL,
                R.string.editable_volte_title, R.string.editable_volte_summary),
        new Flag(CarrierConfigManager.KEY_ENHANCED_4G_LTE_ON_BY_DEFAULT_BOOL,
                R.string.volte_default_on_title, R.string.volte_default_on_summary),
        // Wi-Fi calling
        new Flag(CarrierConfigManager.KEY_CARRIER_WFC_IMS_AVAILABLE_BOOL,
                R.string.wfc_available_title, R.string.wfc_available_summary),
        new Flag(CarrierConfigManager.KEY_CARRIER_DEFAULT_WFC_IMS_ENABLED_BOOL,
                R.string.wfc_default_on_title, R.string.wfc_default_on_summary),
        new Flag(CarrierConfigManager.KEY_EDITABLE_WFC_MODE_BOOL,
                R.string.editable_wfc_mode_title, R.string.editable_wfc_mode_summary),
        new Flag(CarrierConfigManager.KEY_CARRIER_WFC_SUPPORTS_WIFI_ONLY_BOOL,
                R.string.wfc_wifi_only_title, R.string.wfc_wifi_only_summary),
        // VoNR (5G SA calling)
        new Flag(CarrierConfigManager.KEY_VONR_ENABLED_BOOL,
                R.string.vonr_enabled_title, R.string.vonr_enabled_summary),
        new Flag(CarrierConfigManager.KEY_VONR_SETTING_VISIBILITY_BOOL,
                R.string.vonr_visible_title, R.string.vonr_visible_summary),
        new Flag(CarrierConfigManager.KEY_VONR_ON_BY_DEFAULT_BOOL,
                R.string.vonr_default_on_title, R.string.vonr_default_on_summary),
        // Other
        new Flag(CarrierConfigManager.KEY_CARRIER_SUPPORTS_SS_OVER_UT_BOOL,
                R.string.ss_over_ut_title, R.string.ss_over_ut_summary),
        new Flag(CarrierConfigManager.KEY_SHOW_IMS_REGISTRATION_STATUS_BOOL,
                R.string.show_ims_status_title, R.string.show_ims_status_summary),
        new Flag(CarrierConfigManager.KEY_SHOW_4G_FOR_LTE_DATA_ICON_BOOL,
                R.string.show_4g_title, R.string.show_4g_summary),
    };

    private CarrierConfigManager mConfigManager;
    private SubscriptionManager mSubscriptionManager;

    private final CarrierConfigManager.CarrierConfigChangeListener mConfigListener =
            (slotIndex, subId, carrierId, specificCarrierId) -> rebuild();

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        Context context = requireContext();
        mConfigManager = context.getSystemService(CarrierConfigManager.class);
        mSubscriptionManager = context.getSystemService(SubscriptionManager.class);
        setPreferenceScreen(getPreferenceManager().createPreferenceScreen(context));
        rebuild();
    }

    @Override
    public void onResume() {
        super.onResume();
        mConfigManager.registerCarrierConfigChangeListener(
                requireContext().getMainExecutor(), mConfigListener);
        rebuild();
    }

    @Override
    public void onPause() {
        mConfigManager.unregisterCarrierConfigChangeListener(mConfigListener);
        super.onPause();
    }

    /** Rebuilds the page from the current SIMs and effective values */
    private void rebuild() {
        if (!isAdded()) {
            return;
        }
        Context context = requireContext();
        PreferenceScreen screen = getPreferenceScreen();
        screen.removeAll();

        List<SubscriptionInfo> subs = mSubscriptionManager.getActiveSubscriptionInfoList();
        if (subs == null || subs.isEmpty()) {
            Preference empty = new Preference(context);
            empty.setTitle(R.string.no_sim);
            empty.setSelectable(false);
            screen.addPreference(empty);
            return;
        }

        String[] keys = new String[FLAGS.length];
        for (int i = 0; i < FLAGS.length; i++) {
            keys[i] = FLAGS[i].key;
        }

        for (SubscriptionInfo sub : subs) {
            int subId = sub.getSubscriptionId();
            PreferenceCategory category = new PreferenceCategory(context);
            category.setTitle(getString(R.string.sim_title, sub.getSimSlotIndex() + 1,
                    sub.getDisplayName()));
            screen.addPreference(category);

            PersistableBundle config = mConfigManager.getConfigForSubId(subId, keys);
            for (Flag flag : FLAGS) {
                SwitchPreferenceCompat pref = new SwitchPreferenceCompat(context);
                pref.setPersistent(false);
                pref.setTitle(flag.title);
                pref.setSummary(flag.summary);
                pref.setChecked(config.getBoolean(flag.key));
                pref.setOnPreferenceChangeListener((p, newValue) ->
                        override(subId, flag.key, (Boolean) newValue));
                category.addPreference(pref);
            }

            Preference reset = new Preference(context);
            reset.setTitle(R.string.reset_title);
            reset.setSummary(R.string.reset_summary);
            reset.setOnPreferenceClickListener(p -> override(subId, null, false));
            category.addPreference(reset);
        }
    }

    /**
     * Overrides one item; a null key clears all overrides for the SIM.
     * On success mConfigListener rebuilds the page.
     */
    private boolean override(int subId, String key, boolean value) {
        PersistableBundle overrides = null;
        if (key != null) {
            overrides = new PersistableBundle();
            overrides.putBoolean(key, value);
        }
        try {
            mConfigManager.overrideConfig(subId, overrides, true);
        } catch (RuntimeException e) {
            // e.g. SIM just removed (invalid subId): return false, keep the switch
            Log.e(TAG, "overrideConfig failed: subId=" + subId + " key=" + key, e);
            return false;
        }
        Log.i(TAG, "Override subId=" + subId + " " + (key == null ? "cleared" : key + "=" + value));
        return true;
    }
}
