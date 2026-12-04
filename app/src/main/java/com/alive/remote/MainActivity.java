package com.alive.remote;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int CAPTURE_REQUEST = 4101;
    private TextView status;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 4102);
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(36, 48, 36, 36);
        root.setBackgroundColor(0xFF09090F);

        TextView brand = text("ALIVE REMOTE", 27, 0xFFFFFFFF);
        brand.setLetterSpacing(0.12f);
        root.addView(brand);

        TextView subtitle = text("Remote support, with permission.", 15, 0xFFAAA8BC);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
        subParams.topMargin = 10;
        root.addView(subtitle, subParams);

        TextView panel = text("SCREEN SHARING", 13, 0xFFB9A5FF);
        LinearLayout.LayoutParams panelParams = new LinearLayout.LayoutParams(-1, -2);
        panelParams.topMargin = 52;
        root.addView(panel, panelParams);

        status = text("Not sharing. Your screen stays private until you approve Android's screen-capture prompt.", 16, 0xFFE8E6F0);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(-1, -2);
        statusParams.topMargin = 14;
        root.addView(status, statusParams);

        Button start = new Button(this);
        start.setText("Start screen sharing");
        start.setAllCaps(false);
        start.setTextColor(0xFFFFFFFF);
        start.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF7652D6));
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(-1, 58);
        buttonParams.topMargin = 28;
        root.addView(start, buttonParams);
        start.setOnClickListener(v -> requestScreenCapture());

        Button stop = new Button(this);
        stop.setText("Stop sharing");
        stop.setAllCaps(false);
        stop.setTextColor(0xFFFFFFFF);
        stop.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF292638));
        LinearLayout.LayoutParams stopParams = new LinearLayout.LayoutParams(-1, 54);
        stopParams.topMargin = 12;
        root.addView(stop, stopParams);
        stop.setOnClickListener(v -> {
            stopService(new Intent(this, ScreenShareService.class));
            status.setText("Sharing stopped.");
        });

        TextView note = text("SAFETY\nAndroid displays its own screen-sharing consent prompt and a persistent notification. You can stop the session at any time. Remote viewing and input are not connected in this starter build.", 13, 0xFF8E8B9D);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(-1, -2);
        noteParams.topMargin = 42;
        root.addView(note, noteParams);

        setContentView(root);
    }

    private TextView text(String value, float size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }

    private void requestScreenCapture() {
        MediaProjectionManager manager =
            (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        startActivityForResult(manager.createScreenCaptureIntent(), CAPTURE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CAPTURE_REQUEST && resultCode == RESULT_OK && data != null) {
            Intent service = new Intent(this, ScreenShareService.class);
            service.putExtra(ScreenShareService.EXTRA_RESULT_CODE, resultCode);
            service.putExtra(ScreenShareService.EXTRA_DATA, data);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(service);
            else startService(service);
            status.setText("Screen-capture permission granted. Sharing service is active on this device.");
        } else if (requestCode == CAPTURE_REQUEST) {
            status.setText("Screen sharing was not approved.");
        }
    }
}
