// SPDX-FileCopyrightText: 2026 Gavin-Guiii
// SPDX-License-Identifier: Apache-2.0

package vegas26.dolby;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.audiofx.AudioEffect;
import android.util.Log;

import androidx.preference.PreferenceManager;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Keeps the Dolby effect in step with the settings.
 *
 * <p>All effect calls run on one background thread. The effect is created again
 * when audioserver restarts, because the old one is dead then.
 */
class DolbyController {
    private static final String TAG = "Vegas26Dolby";

    /** Keys and defaults as in res/xml/dolby_settings.xml */
    private static final String KEY_ENABLED = "enabled";
    private static final boolean DEFAULT_ENABLED = true;
    private static final String KEY_PROFILE = "profile";
    private static final String DEFAULT_PROFILE = "0";

    private static final int MAX_RETRIES = 5;
    private static final int RETRY_DELAY_SECONDS = 3;

    private final ScheduledExecutorService mExecutor =
            Executors.newSingleThreadScheduledExecutor();
    private final AudioManager mAudioManager;
    private final SharedPreferences mPrefs;

    /** A field, because SharedPreferences only keeps a weak reference to it */
    private final SharedPreferences.OnSharedPreferenceChangeListener mPrefsListener;

    // Only used on mExecutor
    private DolbyEffect mEffect;
    private int mRetries;

    DolbyController(Context context) {
        mAudioManager = context.getSystemService(AudioManager.class);
        // Readable before the first unlock
        mPrefs = PreferenceManager.getDefaultSharedPreferences(
                context.createDeviceProtectedStorageContext());
        mPrefsListener = (prefs, key) -> mExecutor.execute(this::apply);
    }

    void start() {
        mPrefs.registerOnSharedPreferenceChangeListener(mPrefsListener);
        mAudioManager.setAudioServerStateCallback(mExecutor,
                new AudioManager.AudioServerStateCallback() {
                    @Override
                    public void onAudioServerUp() {
                        Log.i(TAG, "audioserver restarted");
                        release();
                        mRetries = 0;
                        apply();
                    }
                });
        mExecutor.execute(this::apply);
    }

    private void apply() {
        boolean enabled = mPrefs.getBoolean(KEY_ENABLED, DEFAULT_ENABLED);
        int profile = Integer.parseInt(mPrefs.getString(KEY_PROFILE, DEFAULT_PROFILE));
        try {
            if (!enabled) {
                // No effect at all when off, so it can't cost anything
                release();
            } else {
                if (mEffect == null) mEffect = new DolbyEffect();
                mEffect.setProfile(profile);
                mEffect.setOn();
            }
            mRetries = 0;
            Log.i(TAG, enabled ? "On, profile " + profile : "Off");
        } catch (RuntimeException e) {
            Log.e(TAG, "Failed to apply the settings", e);
            release();
            if (mRetries++ < MAX_RETRIES) {
                mExecutor.schedule(this::apply, RETRY_DELAY_SECONDS, TimeUnit.SECONDS);
            }
        }
    }

    private void release() {
        if (mEffect != null) {
            mEffect.release();
            mEffect = null;
        }
    }
}
