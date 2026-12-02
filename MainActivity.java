package com.podual.live;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.util.Base64;
import android.view.WindowManager;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;

public class MainActivity extends Activity {
    private static final int REQ_CAPTURE = 7401;
    private WebView web;
    private MediaProjectionManager manager;
    private android.media.projection.MediaProjection projection;
    private VirtualDisplay virtualDisplay;
    private ImageReader reader;
    private long lastFrame = 0;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new CaptureBridge(), "AndroidCapture");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
        manager = (MediaProjectionManager)getSystemService(Context.MEDIA_PROJECTION_SERVICE);
    }

    private class CaptureBridge {
        @JavascriptInterface public void start() { runOnUiThread(() -> startActivityForResult(manager.createScreenCaptureIntent(), REQ_CAPTURE)); }
        @JavascriptInterface public void stop() { runOnUiThread(() -> stopCapture()); }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != REQ_CAPTURE) return;
        if (result != RESULT_OK || data == null) { state("Дэлгэц холболт цуцлагдлаа"); return; }
        try {
            projection = manager.getMediaProjection(result, data);
            android.util.DisplayMetrics dm = new android.util.DisplayMetrics();
            getWindowManager().getDefaultDisplay().getRealMetrics(dm);
            int width = dm.widthPixels, height = dm.heightPixels, density = dm.densityDpi;
            reader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2);
            virtualDisplay = projection.createVirtualDisplay("PODualV4", width, height, density,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, reader.getSurface(), null, null);
            reader.setOnImageAvailableListener(r -> {
                Image image = null;
                try {
                    image = r.acquireLatestImage();
                    long now = System.currentTimeMillis();
                    if (image == null || now - lastFrame < 650) return;
                    lastFrame = now;
                    Image.Plane plane = image.getPlanes()[0];
                    ByteBuffer buffer = plane.getBuffer();
                    int pixelStride = plane.getPixelStride(), rowStride = plane.getRowStride();
                    int rowPadding = rowStride - pixelStride * width;
                    Bitmap bitmap = Bitmap.createBitmap(width + rowPadding / pixelStride, height, Bitmap.Config.ARGB_8888);
                    bitmap.copyPixelsFromBuffer(buffer);
                    Bitmap scaled = Bitmap.createScaledBitmap(bitmap, Math.min(width, 1100), Math.round(height * (Math.min(width,1100)/(float)width)), true);
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    scaled.compress(Bitmap.CompressFormat.JPEG, 65, out);
                    String encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
                    runOnUiThread(() -> web.evaluateJavascript("window.onNativeFrame('" + encoded + "')", null));
                    bitmap.recycle(); scaled.recycle();
                } catch (Exception ignored) { }
                finally { if (image != null) image.close(); }
            }, null);
            state("ДЭЛГЭЦ ХОЛБОГДЛОО");
            new AlertDialog.Builder(this).setTitle("Дэлгэц холбогдлоо")
                .setMessage("Одоо Recent Apps → Pocket Option руу шилжинэ. Боломжтой бол Pocket Option болон анализаторыг Split Screen горимд зэрэг харуулна уу. Дараа нь chart-ийн харагдаж буй хэсэгт тайралтын тохиргоог тааруулна.")
                .setPositiveButton("Ойлголоо", (d,w) -> {}).show();
        } catch (Exception e) { state("Capture эхлүүлэхэд алдаа: " + e.getMessage()); }
    }

    private void state(String s) { if (web != null) web.evaluateJavascript("window.onNativeCaptureState(" + org.json.JSONObject.quote(s) + ")", null); }
    private void stopCapture() {
        if (virtualDisplay != null) { virtualDisplay.release(); virtualDisplay = null; }
        if (reader != null) { reader.close(); reader = null; }
        if (projection != null) { projection.stop(); projection = null; }
        state("ЗОГССОН");
    }
    @Override protected void onDestroy() { stopCapture(); if (web != null) web.destroy(); super.onDestroy(); }
}
