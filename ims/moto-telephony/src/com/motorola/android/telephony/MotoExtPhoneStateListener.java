// SPDX-FileCopyrightText: 2026 Gavin-Guiii
// SPDX-License-Identifier: Apache-2.0

package com.motorola.android.telephony;

/**
 * moto-telephony stub. ImsService's ImsPhoneStateListener extends this class,
 * calls this constructor and reads mSubId (protected Integer, as in stock).
 * Without the Moto service, listen() does nothing and no callbacks fire.
 */
public class MotoExtPhoneStateListener {
    protected Integer mSubId;

    public MotoExtPhoneStateListener(Integer subId) {
        mSubId = subId;
    }
}
