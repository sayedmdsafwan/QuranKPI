package com.safwan.qurankpi;

import android.app.Activity;
import android.content.ClipData;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.Toast;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Single-activity Android host for Quran KPI (Java 17, minSdk 29, targetSdk 37).
 *
 * <p>Architecture & Invariants:
 * <ul>
 *   <li><b>100% Offline / 0 Permissions:</b> Loads {@code file:///android_asset/Quran_KPI.html}
 *       (mirrored to {@code docs/index.html} for the GitHub Pages PWA). No {@code INTERNET} or
 *       storage permissions are declared.</li>
 *   <li><b>Why {@code minSdk 29}:</b> Scoped {@code MediaStore.Downloads} and
 *       {@code MediaStore.Images} writes work with zero runtime storage permissions starting on
 *       Android 10 (API 29). Do not lower {@code minSdk} below 29 without replacing MediaStore
 *       writes with SAF pickers.</li>
 *   <li><b>API 35–37 Edge-to-Edge ({@link Api35Impl}):</b> Draws a brand-colored status bar
 *       scrim ({@code #15493C}) and margins the WebView by {@code systemBars | displayCutout | ime}
 *       insets so headers and inputs stay clear on every device.</li>
 *   <li><b>Predictive Back:</b> Relies on native system Predictive Back-to-Home
 *       ({@code enableOnBackInvokedCallback="true"}) on API 33+ since this single-page SPA has no
 *       navigation history stack, with {@code onKeyUp} fallback on API 29–32.</li>
 * </ul>
 *
 * <p>See {@code AGENTS.md} for {@code assets/ <-> docs/} mirroring, signing, and release rules.
 */
public class MainActivity extends Activity {

    private static final int REQ_FILE = 1001;
    private static final int COLOR_BRAND = 0xFF15493C;
    private static final int COLOR_BG = 0xFFFFFFFF;

    private WebView web;
    private ValueCallback<Uri[]> fileCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        web.setBackgroundColor(0xFFF3F6F4);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            Api35Impl.setupEdgeToEdgeContent(this, web);
        } else {
            setContentView(web);
        }

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(false);

        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = cb;
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*");
                try {
                    startActivityForResult(Intent.createChooser(i, "Select backup file"), REQ_FILE);
                } catch (Exception e) {
                    fileCallback = null;
                    cb.onReceiveValue(null);
                    return false;
                }
                return true;
            }
        });
        web.addJavascriptInterface(new Bridge(), "Android");

        if (savedInstanceState == null || web.restoreState(savedInstanceState) == null) {
            web.loadUrl("file:///android_asset/Quran_KPI.html");
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (web != null) web.saveState(out);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (web != null) web.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
    }

    @Override
    protected void onDestroy() {
        if (fileCallback != null) {
            fileCallback.onReceiveValue(null);
            fileCallback = null;
        }
        if (web != null) {
            web.stopLoading();
            web.removeJavascriptInterface("Android");
            if (web.getParent() instanceof ViewGroup) {
                ((ViewGroup) web.getParent()).removeView(web);
            }
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_FILE && fileCallback != null) {
            Uri[] r = null;
            if (res == RESULT_OK && data != null && data.getData() != null) {
                r = new Uri[]{data.getData()};
            }
            fileCallback.onReceiveValue(r);
            fileCallback = null;
        }
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                && keyCode == KeyEvent.KEYCODE_BACK && web != null && web.canGoBack()) {
            web.goBack();
            return true;
        }
        return super.onKeyUp(keyCode, event);
    }

    private void toast(final String m) {
        runOnUiThread(() -> {
            if (!isDestroyed()) {
                Toast.makeText(MainActivity.this, m, Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Android 15+ (API 35–37) enforced Edge-to-Edge container: places a brand-tinted top scrim
     * behind the status bar and insets the WebView cleanly for system bars, cutouts, and IME.
     */
    private static final class Api35Impl {
        static void setupEdgeToEdgeContent(Activity activity, WebView webView) {
            FrameLayout root = new FrameLayout(activity);
            root.setBackgroundColor(COLOR_BG);

            View statusBarBg = new View(activity);
            statusBarBg.setBackgroundColor(COLOR_BRAND);
            FrameLayout.LayoutParams statusParams = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, Gravity.TOP);

            FrameLayout.LayoutParams webParams = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);

            root.addView(webView, webParams);
            root.addView(statusBarBg, statusParams);

            root.setOnApplyWindowInsetsListener((v, insets) -> {
                Insets sys = insets.getInsets(WindowInsets.Type.systemBars());
                Insets cutout = insets.getInsets(WindowInsets.Type.displayCutout());
                Insets ime = insets.getInsets(WindowInsets.Type.ime());

                int left = Math.max(sys.left, cutout.left);
                int top = Math.max(sys.top, cutout.top);
                int right = Math.max(sys.right, cutout.right);
                int bottom = Math.max(Math.max(sys.bottom, cutout.bottom), ime.bottom);

                FrameLayout.LayoutParams sp = (FrameLayout.LayoutParams) statusBarBg.getLayoutParams();
                if (sp.height != top) {
                    sp.height = top;
                    statusBarBg.setLayoutParams(sp);
                }

                FrameLayout.LayoutParams wp = (FrameLayout.LayoutParams) webView.getLayoutParams();
                if (wp.leftMargin != left || wp.topMargin != top
                        || wp.rightMargin != right || wp.bottomMargin != bottom) {
                    wp.setMargins(left, top, right, bottom);
                    webView.setLayoutParams(wp);
                }

                return WindowInsets.CONSUMED;
            });

            activity.setContentView(root);

            try {
                WindowInsetsController controller = activity.getWindow().getInsetsController();
                if (controller != null) {
                    int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    controller.setSystemBarsAppearance(
                            WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS, mask);
                }
            } catch (Throwable ignored) {
            }

            root.requestApplyInsets();
        }
    }

    /** JS bridge exposed as {@code window.Android} for zero-permission JSON backups & 2x PNG statement sharing. */
    private class Bridge {
        /** Save JSON backup to Downloads. */
        @JavascriptInterface
        public void saveFile(String name, String text) {
            if (name == null || name.trim().isEmpty() || text == null || text.isEmpty()) {
                toast("Save failed: empty data");
                return;
            }
            ContentResolver cr = getContentResolver();
            Uri uri = null;
            try {
                ContentValues v = new ContentValues();
                v.put(MediaStore.Downloads.DISPLAY_NAME, name);
                v.put(MediaStore.Downloads.MIME_TYPE, "application/json");
                v.put(MediaStore.Downloads.RELATIVE_PATH, "Download");
                v.put(MediaStore.MediaColumns.IS_PENDING, 1);
                uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                if (uri == null) throw new Exception("insert failed");
                try (OutputStream os = cr.openOutputStream(uri)) {
                    if (os == null) throw new Exception("openOutputStream failed");
                    os.write(text.getBytes(StandardCharsets.UTF_8));
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                cr.update(uri, done, null, null);
                toast("Saved to Downloads: " + name);
            } catch (Exception e) {
                if (uri != null) {
                    try {
                        cr.delete(uri, null, null);
                    } catch (Exception ignored) {
                    }
                }
                toast("Save failed: " + e.getMessage());
            }
        }

        /** Share the statement PNG (WhatsApp etc.). */
        @JavascriptInterface
        public void shareImage(String name, String base64Png) {
            if (name == null || name.trim().isEmpty() || base64Png == null || base64Png.isEmpty()) {
                toast("Share failed: empty image");
                return;
            }
            ContentResolver cr = getContentResolver();
            Uri uri = null;
            try {
                byte[] bytes = Base64.decode(base64Png, Base64.DEFAULT);
                if (bytes.length == 0) throw new Exception("empty image");
                ContentValues v = new ContentValues();
                v.put(MediaStore.Images.Media.DISPLAY_NAME, name);
                v.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
                v.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/QuranKPI");
                v.put(MediaStore.MediaColumns.IS_PENDING, 1);
                uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
                if (uri == null) throw new Exception("insert failed");
                try (OutputStream os = cr.openOutputStream(uri)) {
                    if (os == null) throw new Exception("openOutputStream failed");
                    os.write(bytes);
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                cr.update(uri, done, null, null);
                final Uri shareUri = uri;
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    try {
                        Intent i = new Intent(Intent.ACTION_SEND);
                        i.setType("image/png");
                        i.putExtra(Intent.EXTRA_STREAM, shareUri);
                        i.setClipData(ClipData.newRawUri("", shareUri));
                        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        startActivity(Intent.createChooser(i, "Share"));
                    } catch (Exception e) {
                        toast("Share failed: " + e.getMessage());
                    }
                });
            } catch (Exception e) {
                if (uri != null) {
                    try {
                        cr.delete(uri, null, null);
                    } catch (Exception ignored) {
                    }
                }
                toast("Share failed: " + e.getMessage());
            }
        }
    }
}
