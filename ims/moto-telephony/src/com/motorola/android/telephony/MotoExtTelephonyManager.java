// SPDX-FileCopyrightText: 2026 Gavin-Guiii
// SPDX-License-Identifier: Apache-2.0

package com.motorola.android.telephony;

import android.content.Context;

/**
 * moto-telephony stub with only the methods the MTK ImsService uses.
 *
 * The stock library forwards calls to the Moto telephony service and returns
 * these defaults when it is missing, as it is on LineageOS. This stub returns
 * the same defaults.
 */
public class MotoExtTelephonyManager {
    public MotoExtTelephonyManager(Context context) {}

    public MotoExtTelephonyManager(Context context, int subId) {}

    public boolean getAndResetInTestEmergencyCall(int phoneId) {
        return false;
    }

    public int getVoiceDomainSetting() {
        return -1;
    }

    public boolean setVoiceDomainSetting(int setting) {
        return false;
    }

    public void listen(MotoExtPhoneStateListener listener, int events) {}
}
