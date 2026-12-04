package com.alive.remote;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;

public class RemoteInputAccessibilityService extends AccessibilityService {
    private static volatile RemoteInputAccessibilityService instance;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }
    @Override public void onInterrupt() { }

    @Override public void onDestroy() {
        if (instance == this) instance = null;
        super.onDestroy();
    }

    public static boolean isEnabled() {
        return Build.VERSION.SDK_INT >= 24 && instance != null;
    }

    public static boolean performTap(float x, float y) {
        RemoteInputAccessibilityService service = instance;
        return service != null && Build.VERSION.SDK_INT >= 24 && service.dispatchPath(x, y, x, y, 90);
    }

    public static boolean performSwipe(float x1, float y1, float x2, float y2) {
        RemoteInputAccessibilityService service = instance;
        return service != null && Build.VERSION.SDK_INT >= 24 && service.dispatchPath(x1, y1, x2, y2, 350);
    }

    private boolean dispatchPath(float x1, float y1, float x2, float y2, long duration) {
        Path path = new Path();
        path.moveTo(x1, y1);
        path.lineTo(x2, y2);
        GestureDescription gesture = new GestureDescription.Builder()
            .addStroke(new GestureDescription.StrokeDescription(path, 0, duration))
            .build();
        return dispatchGesture(gesture, null, mainHandler);
    }
}
