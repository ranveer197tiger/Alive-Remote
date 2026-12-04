package com.alive.remote;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.WindowManager;

import fi.iki.elonen.NanoHTTPD;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.Inet4Address;
import java.net.NetworkInterface;
import java.nio.ByteBuffer;
import java.security.SecureRandom;
import java.util.Collections;

public class ScreenShareService extends Service {
    public static final String EXTRA_RESULT_CODE = "result_code";
    public static final String EXTRA_DATA = "result_data";
    private static final String CHANNEL_ID = "alive_screen_share";
    private static final int PORT = 8080;

    private MediaProjection projection;
    private VirtualDisplay virtualDisplay;
    private ImageReader imageReader;
    private StreamServer server;
    private volatile byte[] latestFrame;
    private String pin;
    private int displayWidth;
    private int displayHeight;

    public static volatile String connectionAddress = "";
    public static volatile String connectionPin = "";

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        createChannel();
        Notification notification = new Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("Alive Remote screen sharing is active")
            .setContentText("Your screen is visible on your local Wi-Fi. Stop from the app.")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setOngoing(true)
            .build();

        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(7, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
        } else {
            startForeground(7, notification);
        }

        if (intent == null || !intent.hasExtra(EXTRA_DATA)) {
            stopSelf();
            return START_NOT_STICKY;
        }

        try {
            int resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, 0);
            Intent data = intent.getParcelableExtra(EXTRA_DATA);
            MediaProjectionManager manager =
                (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);
            projection = manager.getMediaProjection(resultCode, data);
            if (projection == null) throw new IllegalStateException("Screen capture permission was not available.");
            projection.registerCallback(new MediaProjection.Callback() {
                @Override public void onStop() { stopSelf(); }
            }, new Handler(Looper.getMainLooper()));

            DisplayMetrics metrics = new DisplayMetrics();
            WindowManager wm = (WindowManager) getSystemService(WINDOW_SERVICE);
            wm.getDefaultDisplay().getRealMetrics(metrics);
            int width = Math.min(metrics.widthPixels, 1280);
            int height = Math.max(1, (int) (width * (metrics.heightPixels / (float) metrics.widthPixels)));
            int density = metrics.densityDpi;
            displayWidth = metrics.widthPixels;
            displayHeight = metrics.heightPixels;

            imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2);
            imageReader.setOnImageAvailableListener(this::captureFrame, new Handler(Looper.getMainLooper()));
            virtualDisplay = projection.createVirtualDisplay(
                "AliveRemoteDisplay", width, height, density,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                imageReader.getSurface(), null, null);

            pin = String.format("%06d", new SecureRandom().nextInt(1_000_000));
            connectionPin = pin;
            String ip = findLocalIpAddress();
            connectionAddress = ip.isEmpty() ? "" : ip + ":" + PORT;
            server = new StreamServer();
            server.start(NanoHTTPD.SOCKET_READ_TIMEOUT, false);
        } catch (Exception error) {
            stopSelf();
            return START_NOT_STICKY;
        }

        return START_NOT_STICKY;
    }

    private void captureFrame(ImageReader reader) {
        Image image = null;
        try {
            image = reader.acquireLatestImage();
            if (image == null) return;
            Image.Plane plane = image.getPlanes()[0];
            ByteBuffer buffer = plane.getBuffer();
            int pixelStride = plane.getPixelStride();
            int rowStride = plane.getRowStride();
            int paddedWidth = rowStride / pixelStride;
            Bitmap padded = Bitmap.createBitmap(paddedWidth, image.getHeight(), Bitmap.Config.ARGB_8888);
            buffer.rewind();
            padded.copyPixelsFromBuffer(buffer);
            Bitmap cropped = Bitmap.createBitmap(padded, 0, 0, image.getWidth(), image.getHeight());
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            cropped.compress(Bitmap.CompressFormat.JPEG, 55, output);
            latestFrame = output.toByteArray();
            padded.recycle();
            if (cropped != padded) cropped.recycle();
        } catch (Exception ignored) {
            // A dropped frame is harmless; the next ImageReader frame will replace it.
        } finally {
            if (image != null) image.close();
        }
    }

    private float clamp(float value) { return Math.max(0f, Math.min(1f, value)); }

    private String findLocalIpAddress() {
        try {
            for (NetworkInterface network : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!network.isUp() || network.isLoopback()) continue;
                for (java.net.InetAddress address : Collections.list(network.getInetAddresses())) {
                    if (address instanceof Inet4Address && !address.isLoopbackAddress()) {
                        return address.getHostAddress();
                    }
                }
            }
        } catch (Exception ignored) { }
        return "";
    }

    private class StreamServer extends NanoHTTPD {
        StreamServer() { super(PORT); }

        @Override
        public Response serve(IHTTPSession session) {
            String suppliedPin = session.getParms().get("pin");
            if (pin == null || !pin.equals(suppliedPin)) {
                return newFixedLengthResponse(Response.Status.FORBIDDEN, "text/plain", "Invalid session PIN");
            }
            if ("/tap".equals(session.getUri()) || "/swipe".equals(session.getUri())) {
                if (!RemoteInputAccessibilityService.isEnabled()) {
                    return newFixedLengthResponse(Response.Status.FORBIDDEN, "text/plain",
                        "The phone owner must enable Alive Remote touch control in Android Accessibility settings.");
                }
                try {
                    float x = clamp(Float.parseFloat(session.getParms().get("x")));
                    float y = clamp(Float.parseFloat(session.getParms().get("y")));
                    float x2 = clamp(Float.parseFloat(session.getParms().getOrDefault("x2", session.getParms().get("x"))));
                    float y2 = clamp(Float.parseFloat(session.getParms().getOrDefault("y2", session.getParms().get("y"))));
                    boolean accepted = "/tap".equals(session.getUri())
                        ? RemoteInputAccessibilityService.performTap(x * displayWidth, y * displayHeight)
                        : RemoteInputAccessibilityService.performSwipe(x * displayWidth, y * displayHeight,
                            x2 * displayWidth, y2 * displayHeight);
                    return newFixedLengthResponse(accepted ? Response.Status.OK : Response.Status.SERVICE_UNAVAILABLE,
                        "text/plain", accepted ? "Gesture sent" : "Touch control is unavailable.");
                } catch (Exception invalid) {
                    return newFixedLengthResponse(Response.Status.BAD_REQUEST, "text/plain", "Invalid gesture coordinates.");
                }
            }
            if ("/frame.jpg".equals(session.getUri())) {
                byte[] frame = latestFrame;
                if (frame == null) {
                    return newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "text/plain", "Waiting for first frame");
                }
                Response response = newFixedLengthResponse(Response.Status.OK, "image/jpeg",
                    new java.io.ByteArrayInputStream(frame), frame.length);
                response.addHeader("Cache-Control", "no-store");
                return response;
            }
            String page = "<!doctype html><html><head><meta name='viewport' content='width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no'><title>Alive Remote</title><style>body{margin:0;background:#09090f;color:#eee;font:16px sans-serif;text-align:center;touch-action:none}header{padding:14px;color:#c6b4ff}#screen{width:100%;height:auto;max-height:88vh;object-fit:contain;touch-action:none;user-select:none;-webkit-user-select:none}</style></head><body><header>ALIVE REMOTE · LIVE VIEW + TOUCH<br><small>Tap or drag on the screen to control this phone</small></header><img id='screen' draggable='false' src='/frame.jpg?pin=" + pin + "'><script>const img=document.getElementById('screen');let start=null;const pin='" + pin + "';function point(e){const r=img.getBoundingClientRect();return {x:Math.max(0,Math.min(1,(e.clientX-r.left)/r.width)),y:Math.max(0,Math.min(1,(e.clientY-r.top)/r.height))}}function send(path,a,b){fetch(path+'?pin='+pin+'&x='+a.x+'&y='+a.y+(b?'&x2='+b.x+'&y2='+b.y:'' )).catch(()=>{})}img.addEventListener('pointerdown',e=>{e.preventDefault();start=point(e);img.setPointerCapture(e.pointerId)});img.addEventListener('pointerup',e=>{if(!start)return;e.preventDefault();const end=point(e);if(Math.hypot(end.x-start.x,end.y-start.y)<0.025)send('/tap',start);else send('/swipe',start,end);start=null});img.addEventListener('pointercancel',()=>start=null);setInterval(()=>{img.src='/frame.jpg?pin='+pin+'&t='+Date.now()},450)</script></body></html>";
            return newFixedLengthResponse(Response.Status.OK, "text/html", page);
        }
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, "Screen sharing", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    @Override
    public void onDestroy() {
        connectionAddress = "";
        connectionPin = "";
        if (server != null) server.stop();
        if (virtualDisplay != null) virtualDisplay.release();
        if (imageReader != null) imageReader.close();
        if (projection != null) projection.stop();
        latestFrame = null;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
