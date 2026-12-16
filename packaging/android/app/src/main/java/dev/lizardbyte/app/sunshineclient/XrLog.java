package dev.lizardbyte.app.sunshineclient;

import android.util.Log;

/** Small tag-scoped logger for the Android XR host and telemetry path. */
public final class XrLog {
    private static final String TAG = "SunshineXR";

    private XrLog() {}

    public static void info(String message) {
        Log.i(TAG, message);
    }

    public static void warning(String message) {
        Log.w(TAG, message);
    }

    public static void severe(String message) {
        Log.e(TAG, message);
    }
}
