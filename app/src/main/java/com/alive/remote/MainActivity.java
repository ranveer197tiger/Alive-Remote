package com.alive.remote;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.content.res.ColorStateList;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int CAPTURE_REQUEST = 4101;
    private TextView status;
    private TextView connection;
    private EditText friendAddress;
    private EditText friendPin;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 4102);
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 42, 32, 32);
        root.setBackgroundColor(0xFF09090F);

        TextView brand = text("ALIVE REMOTE", 27, 0xFFFFFFFF);
        brand.setLetterSpacing(0.12f);
        root.addView(brand);
        root.addView(text("Private screen sharing on the same Wi-Fi network.", 14, 0xFFAAA8BC));

        root.addView(text("SHARE THIS PHONE", 13, 0xFFB9A5FF), params(42, 0));
        status = text("Not sharing. Your screen is private.", 15, 0xFFE8E6F0);
        root.addView(status, params(10, 0));

        Button accessibility = button("Enable touch control (Accessibility)", 0xFF49377E);
        root.addView(accessibility, params(16, 0));
        accessibility.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        Button start = button("Start screen sharing", 0xFF7652D6);
        root.addView(start, params(18, 0));
        start.setOnClickListener(v -> requestScreenCapture());

        Button stop = button("Stop sharing", 0xFF292638);
        root.addView(stop, params(8, 0));
        stop.setOnClickListener(v -> {
            stopService(new Intent(this, ScreenShareService.class));
            status.setText("Sharing stopped.");
            connection.setText("");
        });

        connection = text("", 15, 0xFFB9A5FF);
        root.addView(connection, params(12, 0));

        root.addView(text("VIEW A FRIEND'S PHONE", 13, 0xFFB9A5FF), params(34, 0));
        friendAddress = new EditText(this);
        friendAddress.setSingleLine(true);
        friendAddress.setHint("Friend's IP address, e.g. 192.168.1.20:8080");
        friendAddress.setTextColor(0xFFFFFFFF);
        friendAddress.setHintTextColor(0xFF777487);
        root.addView(friendAddress, params(8, 0));

        friendPin = new EditText(this);
        friendPin.setSingleLine(true);
        friendPin.setHint("6-digit session PIN");
        friendPin.setInputType(2);
        friendPin.setTextColor(0xFFFFFFFF);
        friendPin.setHintTextColor(0xFF777487);
        root.addView(friendPin, params(4, 0));

        Button view = button("Connect in browser", 0xFF49377E);
        root.addView(view, params(8, 0));
        view.setOnClickListener(v -> openFriendScreen());

        TextView note = text("HOW IT WORKS\nBoth phones must be on the same Wi-Fi. The phone being viewed must tap Start and approve Android's screen-capture prompt, then share its address and PIN. The viewer enters those details here. Stop sharing ends the session. For taps and swipes, the phone owner must first enable Alive Remote touch control in Android Accessibility settings.", 12, 0xFF8E8B9D);
        root.addView(note, params(28, 0));
        setContentView(root);
    }

    private LinearLayout.LayoutParams params(int top, int bottom) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = top;
        p.bottomMargin = bottom;
        return p;
    }

    private TextView text(String value, float size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }

    private Button button(String label, int color) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(0xFFFFFFFF);
        b.setBackgroundTintList(ColorStateList.valueOf(color));
        return b;
    }

    private void requestScreenCapture() {
        MediaProjectionManager manager =
            (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        startActivityForResult(manager.createScreenCaptureIntent(), CAPTURE_REQUEST);
    }

    private void openFriendScreen() {
        String address = friendAddress.getText().toString().trim();
        String pin = friendPin.getText().toString().trim();
        if (address.isEmpty() || !pin.matches("\\d{6}")) {
            status.setText("Enter the friend's address and 6-digit PIN.");
            return;
        }
        if (!address.matches("[A-Za-z0-9.:-]+")) {
            status.setText("That address contains unsupported characters.");
            return;
        }
        String url = "http://" + address + "/?pin=" + Uri.encode(pin);
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != CAPTURE_REQUEST) return;
        if (resultCode == RESULT_OK && data != null) {
            Intent service = new Intent(this, ScreenShareService.class);
            service.putExtra(ScreenShareService.EXTRA_RESULT_CODE, resultCode);
            service.putExtra(ScreenShareService.EXTRA_DATA, data);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(service);
            else startService(service);
            status.setText("Screen sharing started. Give your friend the address and PIN below.");
            connection.setText("Address: finding local IP…\nPIN: shown when service starts");
            connection.postDelayed(() -> {
                if (!ScreenShareService.connectionAddress.isEmpty()) {
                    connection.setText("Address: " + ScreenShareService.connectionAddress
                        + "\nPIN: " + ScreenShareService.connectionPin);
                } else {
                    connection.setText("Could not detect a Wi-Fi address. Connect both phones to the same Wi-Fi and retry.");
                }
            }, 1200);
        } else {
            status.setText("Screen sharing was not approved.");
        }
    }
}
