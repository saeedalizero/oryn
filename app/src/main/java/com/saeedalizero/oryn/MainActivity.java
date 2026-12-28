package com.saeedalizero.oryn;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.graphics.Color;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSocketFactory;

public final class MainActivity extends Activity {
    private static final String LATEST_RELEASE_API =
            "https://api.github.com/repos/saeedalizero/oryn/releases/latest";
    private static final String RELEASE_PAGE_PREFIX =
            "https://github.com/saeedalizero/oryn/releases/";

    private WebView clockWebView;
    private boolean settingsVisible;
    private AsyncTask<Void, Void, UpdateInfo> updateCheckTask;
    private UpdateInfo pendingUpdate;
    private boolean pageReady;
    private boolean updateDialogVisible;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        clockWebView = new WebView(this);
        WebSettings webSettings = clockWebView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        // The bundled clock uses localStorage for the last selected face and theme.
        // DOM storage survives process death, force-stop, and clearing the WebView cache.
        webSettings.setDomStorageEnabled(true);
        webSettings.setDatabaseEnabled(true);
        webSettings.setAllowFileAccess(true);
        webSettings.setSupportZoom(false);
        webSettings.setBuiltInZoomControls(false);
        clockWebView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (url == null || url.startsWith("file:") || "about:blank".equals(url)) {
                    return false;
                }
                if (url.startsWith("oryn-settings:")) {
                    settingsVisible = url.endsWith("open");
                    return true;
                }
                if (url.startsWith("oryn-dialog:")) {
                    updateDialogVisible = url.endsWith("open");
                    return true;
                }
                if (url.startsWith("oryn-update:")) {
                    String releasePage = Uri.decode(url.substring("oryn-update:".length()));
                    if (releasePage.startsWith(RELEASE_PAGE_PREFIX)) openReleasePage(releasePage);
                    return true;
                }
                if (url.startsWith("oryn-share:")) {
                    try {
                        String shareText = Uri.decode(url.substring("oryn-share:".length()));
                        Intent shareIntent = new Intent(Intent.ACTION_SEND);
                        shareIntent.setType("text/plain");
                        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "ORYN");
                        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
                        startActivity(Intent.createChooser(shareIntent, "Share ORYN"));
                    } catch (ActivityNotFoundException exception) {
                        Toast.makeText(MainActivity.this, "No sharing app is available.",
                                Toast.LENGTH_LONG).show();
                    }
                    return true;
                }
                if (url.startsWith("https:") || url.startsWith("http:")
                        || url.startsWith("mailto:") || url.startsWith("sms:")) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                    } catch (ActivityNotFoundException exception) {
                        Toast.makeText(MainActivity.this,
                                "No app is available to open this link.",
                                Toast.LENGTH_LONG).show();
                    }
                    return true;
                }
                return false;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (url != null && url.startsWith("file:")) {
                    pageReady = true;
                    if (pendingUpdate != null && !isFinishing()) {
                        UpdateInfo update = pendingUpdate;
                        pendingUpdate = null;
                        showOptionalUpdateDialog(update, getInstalledVersion());
                    }
                }
            }
        });
        clockWebView.setBackgroundColor(Color.BLACK);
        clockWebView.setHorizontalScrollBarEnabled(false);
        clockWebView.setVerticalScrollBarEnabled(false);
        setContentView(clockWebView);
        clockWebView.loadUrl("file:///android_asset/clock-screensaver.html");
        hideSystemUi();
        checkForUpdates();
    }

    private void checkForUpdates() {
        updateCheckTask = new AsyncTask<Void, Void, UpdateInfo>() {
            @Override
            protected UpdateInfo doInBackground(Void... ignored) {
                return fetchLatestRelease();
            }

            @Override
            protected void onPostExecute(UpdateInfo update) {
                updateCheckTask = null;
                if (update == null || isFinishing()) {
                    return;
                }

                String installedVersion = getInstalledVersion();
                if (!UpdateVersionPolicy.isNewer(update.version, installedVersion)) return;
                if (!pageReady) { pendingUpdate = update; return; }
                showOptionalUpdateDialog(update, installedVersion);
            }
        };
        updateCheckTask.execute();
    }

    private UpdateInfo fetchLatestRelease() {
        HttpsURLConnection connection = null;
        try {
            URL url = new URL(LATEST_RELEASE_API);
            connection = (HttpsURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(7000);
            connection.setReadTimeout(7000);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("Accept", "application/vnd.github+json");
            connection.setRequestProperty("User-Agent", "ORYN-Android");

            // TLS 1.2 exists on API 16–19 but is not enabled by default there.
            if (Build.VERSION.SDK_INT >= 16 && Build.VERSION.SDK_INT < 20) {
                SSLSocketFactory factory =
                        (SSLSocketFactory) SSLSocketFactory.getDefault();
                connection.setSSLSocketFactory(new Tls12SocketFactory(factory));
            }

            if (connection.getResponseCode() != HttpsURLConnection.HTTP_OK) {
                return null;
            }

            InputStream stream = connection.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(stream, "UTF-8"));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
                if (response.length() > 65536) {
                    return null;
                }
            }
            reader.close();

            JSONObject release = new JSONObject(response.toString());
            String tag = release.optString("tag_name", "");
            String version = tag.startsWith("v") ? tag.substring(1) : tag;
            String releasePage = release.optString("html_url", "");
            String notes = release.optString("body", "");
            if (notes.length() > 2500) notes = notes.substring(0, 2500);
            if (!UpdateVersionPolicy.isValid(version) || !releasePage.startsWith(RELEASE_PAGE_PREFIX)) return null;
            return new UpdateInfo(version, releasePage, notes);
        } catch (Exception ignored) {
            // Network, TLS, API, and parsing errors never interrupt the clock experience.
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private String getInstalledVersion() {
        try {
            PackageInfo packageInfo =
                    getPackageManager().getPackageInfo(getPackageName(), 0);
            return packageInfo.versionName;
        } catch (Exception ignored) {
            return "";
        }
    }

    private void showOptionalUpdateDialog(UpdateInfo update, String installedVersion) {
        if (isFinishing() || clockWebView == null) return;
        String script = "showUpdateDialog(" + JSONObject.quote(update.version) + ","
                + JSONObject.quote(installedVersion) + "," + JSONObject.quote(update.notes)
                + "," + JSONObject.quote(update.url) + ")";
        if (Build.VERSION.SDK_INT >= 19) clockWebView.evaluateJavascript(script, null);
        else clockWebView.loadUrl("javascript:" + script);
    }

    private void openReleasePage(String releasePage) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(releasePage));
            startActivity(intent);
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, "No browser is available to open the update page.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private static final class UpdateInfo {
        final String version;
        final String url;
        final String notes;
        UpdateInfo(String version, String url, String notes) { this.version = version; this.url = url; this.notes = notes; }
    }

    private void hideSystemUi() {
        if (clockWebView == null) {
            return;
        }

        // FLAG_FULLSCREEN above hides the status bar on every supported API.
        // HIDE_NAVIGATION and LOW_PROFILE are available on API 14+.
        int flags = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LOW_PROFILE;

        // SYSTEM_UI_FLAG_FULLSCREEN was added in API 16.
        if (Build.VERSION.SDK_INT >= 16) {
            flags |= View.SYSTEM_UI_FLAG_FULLSCREEN;
        }

        // Sticky immersive mode exists only on Android 4.4 and newer.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            flags |= View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
        }
        clockWebView.setSystemUiVisibility(flags);
    }

    @Override
    public void onBackPressed() {
        if (updateDialogVisible && clockWebView != null) {
            if (Build.VERSION.SDK_INT >= 19) clockWebView.evaluateJavascript("closeUpdateDialogFromAndroid()", null);
            else clockWebView.loadUrl("javascript:closeUpdateDialogFromAndroid()");
            updateDialogVisible = false;
            return;
        }
        if (settingsVisible && clockWebView != null) {
            // Keep the clock on screen; close settings when Android's Back action is used.
            if (Build.VERSION.SDK_INT >= 19) {
                clockWebView.evaluateJavascript("closeSettingsFromAndroid()", null);
            } else {
                clockWebView.loadUrl("javascript:closeSettingsFromAndroid()");
            }
            return;
        }
        super.onBackPressed();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemUi();
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (clockWebView != null) {
            // The manifest keeps this Activity alive across sensor-driven rotation.
            // The bundled HTML also listens for orientationchange and recalculates its canvas.
            clockWebView.requestLayout();
            clockWebView.invalidate();
            hideSystemUi();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemUi();
        if (clockWebView != null) {
            clockWebView.onResume();
        }
    }

    @Override
    protected void onPause() {
        if (clockWebView != null) {
            clockWebView.onPause();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (updateCheckTask != null) {
            updateCheckTask.cancel(true);
            updateCheckTask = null;
        }
        if (clockWebView != null) {
            clockWebView.stopLoading();
            clockWebView.loadUrl("about:blank");
            clockWebView.destroy();
            clockWebView = null;
        }
        super.onDestroy();
    }
}
