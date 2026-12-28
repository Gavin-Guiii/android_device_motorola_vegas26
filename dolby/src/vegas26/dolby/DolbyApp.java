// SPDX-FileCopyrightText: 2026 Gavin-Guiii
// SPDX-License-Identifier: Apache-2.0

package vegas26.dolby;

import android.app.Application;
import android.os.UserManager;

/** Persistent app: the system starts it at boot and restarts it if it dies. */
public class DolbyApp extends Application {
    private DolbyController mController;

    @Override
    public void onCreate() {
        super.onCreate();
        // One effect for the whole phone, owned by the main user
        if (getSystemService(UserManager.class).isSystemUser()) {
            mController = new DolbyController(this);
            mController.start();
        }
    }
}
