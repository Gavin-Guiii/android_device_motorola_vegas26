// SPDX-FileCopyrightText: 2026 Gavin-Guiii
// SPDX-License-Identifier: Apache-2.0

package vegas26.dolby;

import android.media.audiofx.AudioEffect;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.UUID;

/**
 * The Dolby audio processing effect (libswdap.so, see audio_effects.xml) on the
 * global output mix. The library picks the tuning for speaker or headphones.
 */
class DolbyEffect {
    /** "dap" in /vendor/etc/audio_effects.xml */
    private static final UUID EFFECT_UUID =
            UUID.fromString("9d4921da-8225-4f29-aefa-39537a04bcaa");

    /** Session 0 = global output mix */
    private static final int SESSION_GLOBAL = 0;
    private static final int PRIORITY = 0;

    /** Effect parameter that carries {id, number of values, values...} as int32 */
    private static final int PARAM_SET_VALUES = 5;
    private static final int VALUE_ENABLE = 0;
    private static final int VALUE_PROFILE = 0x0A000000;

    private final AudioEffect mEffect =
            new AudioEffect(AudioEffect.EFFECT_TYPE_NULL, EFFECT_UUID, PRIORITY, SESSION_GLOBAL);

    void setProfile(int profile) {
        setValue(VALUE_PROFILE, profile);
    }

    void setOn() {
        setValue(VALUE_ENABLE, 1);
        check("setEnabled", mEffect.setEnabled(true));
    }

    void release() {
        mEffect.release();
    }

    private void setValue(int id, int value) {
        byte[] data = ByteBuffer.allocate(3 * Integer.BYTES).order(ByteOrder.LITTLE_ENDIAN)
                .putInt(id).putInt(1).putInt(value).array();
        check("setParameter 0x" + Integer.toHexString(id),
                mEffect.setParameter(PARAM_SET_VALUES, data));
    }

    private static void check(String what, int status) {
        if (status < 0) {
            throw new IllegalStateException(what + " failed: " + status);
        }
    }
}
