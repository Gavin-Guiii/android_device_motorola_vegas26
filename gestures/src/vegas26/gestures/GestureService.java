// SPDX-FileCopyrightText: 2026 Gavin-Guiii
// SPDX-License-Identifier: Apache-2.0

package vegas26.gestures;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.IBinder;
import android.os.PowerManager;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.util.Log;

/**
 * Screen-off gestures: tap to wake and lift to wake.
 *
 * <p>Both are special-trigger wake-up sensors from the Moto sensor HAL. SystemUI
 * doze and WakeGestureListener use requestTriggerSensor(), which only accepts
 * one-shot sensors, so this service uses registerListener(). Wake-up sensor
 * events wake the CPU from suspend.
 *
 * <p>Tap (dt-gesture, ilitek touch driver): init.vegas26.gestures.rc decides whether
 * the chip detects gestures, so the listener stays registered. The driver
 * ignores taps while the proximity sensor is covered.
 *
 * <p>Lift (Ltv = Lift To View, as used by the stock Moto SystemUI):
 * values[0] == 1 means lifted; a 2 follows about 2s later and is ignored.
 * The sensor hub doesn't report when stowed (in a pocket), so no proximity
 * check is needed. When off, the listener is unregistered.
 */
public class GestureService extends Service {
    private static final String TAG = "Vegas26Gestures";

    private static final String SENSOR_TYPE_TAP = "com.motorola.sensor.double_tap";
    private static final String SENSOR_TYPE_LIFT = "com.motorola.sensor.ltv";

    /** Lift to wake switch, shared with TapGestureSettingsFragment */
    static final String PROP_LIFT_TO_WAKE = "persist.vegas26.gesture.lift_to_wake";
    static final boolean DEFAULT_LIFT_TO_WAKE = false;

    /** Sent by the settings page to reload the switch */
    private static final String ACTION_UPDATE_LIFT_TO_WAKE =
            "vegas26.gestures.UPDATE_LIFT_TO_WAKE";

    /** Tap gesture codes in event.values[0], matching the driver */
    private static final int GESTURE_SINGLE_TAP = 1;
    private static final int GESTURE_DOUBLE_TAP = 4;

    /** Lift event: values[0] == 1 means lifted */
    private static final int LIFT_EVENT_PICKED_UP = 1;

    private SensorManager mSensorManager;
    private PowerManager mPowerManager;
    private Sensor mTapSensor;
    private Sensor mLiftSensor;
    private boolean mLiftListening;

    private final SensorEventListener mTapListener = new SensorEventListener() {
        @Override
        public void onSensorChanged(SensorEvent event) {
            int gesture = (int) event.values[0];
            Log.d(TAG, "Tap gesture event: " + tapGestureName(gesture));
            // Each tap is reported twice; the second wakeUp() does nothing
            wakeUp(PowerManager.WAKE_REASON_TAP, "tap");
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    };

    private final SensorEventListener mLiftListener = new SensorEventListener() {
        @Override
        public void onSensorChanged(SensorEvent event) {
            int type = (int) event.values[0];
            Log.d(TAG, "Lift event: " + type);
            if (type == LIFT_EVENT_PICKED_UP) {
                wakeUp(PowerManager.WAKE_REASON_LIFT, "lift");
            }
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    };

    /** Called by the settings page: reload the properties */
    static void notifyLiftToWakeChanged(Context context) {
        context.startService(new Intent(context, GestureService.class)
                .setAction(ACTION_UPDATE_LIFT_TO_WAKE));
    }

    @Override
    public void onCreate() {
        super.onCreate();
        mSensorManager = getSystemService(SensorManager.class);
        mPowerManager = getSystemService(PowerManager.class);

        mTapSensor = findSensor(SENSOR_TYPE_TAP);
        if (mTapSensor != null) {
            boolean ok = mSensorManager.registerListener(mTapListener, mTapSensor,
                    SensorManager.SENSOR_DELAY_NORMAL);
            Log.i(TAG, "Register tap listener (" + mTapSensor.getName() + "): " + ok);
        } else {
            Log.e(TAG, "Sensor " + SENSOR_TYPE_TAP + " not found");
        }

        mLiftSensor = findSensor(SENSOR_TYPE_LIFT);
        if (mLiftSensor == null) {
            Log.e(TAG, "Sensor " + SENSOR_TYPE_LIFT + " not found");
        }
        updateLiftListener();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_UPDATE_LIFT_TO_WAKE.equals(intent.getAction())) {
            updateLiftListener();
        }
        // Restart the service if the process is killed
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        mSensorManager.unregisterListener(mTapListener);
        mSensorManager.unregisterListener(mLiftListener);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    /** Registers or unregisters the lift listener from the property */
    private void updateLiftListener() {
        if (mLiftSensor == null) return;
        boolean enabled = SystemProperties.getBoolean(PROP_LIFT_TO_WAKE, DEFAULT_LIFT_TO_WAKE);
        if (enabled && !mLiftListening) {
            mLiftListening = mSensorManager.registerListener(mLiftListener, mLiftSensor,
                    SensorManager.SENSOR_DELAY_NORMAL);
            Log.i(TAG, "Register lift listener (" + mLiftSensor.getName() + "): "
                    + mLiftListening);
        } else if (!enabled && mLiftListening) {
            mSensorManager.unregisterListener(mLiftListener);
            mLiftListening = false;
            Log.i(TAG, "Unregistered lift listener");
        }
    }

    private void wakeUp(int reason, String details) {
        mPowerManager.wakeUp(SystemClock.uptimeMillis(), reason, "vegas26.gestures:" + details);
    }

    private static String tapGestureName(int gesture) {
        switch (gesture) {
            case GESTURE_SINGLE_TAP: return "single tap";
            case GESTURE_DOUBLE_TAP: return "double tap";
            default: return "unknown (" + gesture + ")";
        }
    }

    /** Finds a sensor by stringType, since vendor sensors have no fixed type */
    private Sensor findSensor(String stringType) {
        for (Sensor sensor : mSensorManager.getSensorList(Sensor.TYPE_ALL)) {
            if (stringType.equals(sensor.getStringType())) {
                return sensor;
            }
        }
        return null;
    }
}
