package com.yomener.register;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.JavascriptInterface;
import android.webkit.ServiceWorkerController;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

public class MainActivity extends Activity {
    private static final String APP_URL =
            "https://yomeneroperation-art.github.io/yomener-site-delivery-register/";
    private static final String APP_HOST = "yomeneroperation-art.github.io";
    private static final int MAX_EXPORT_BASE64_CHARS = 30 * 1024 * 1024;

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(23, 76, 112));
        getWindow().setNavigationBarColor(Color.rgb(16, 47, 70));
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        webView = new WebView(this);
        webView.setBackgroundColor(Color.rgb(243, 245, 247));
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setUserAgentString(settings.getUserAgentString() + " YomenerAndroid/1.0");

        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        cookies.setAcceptThirdPartyCookies(webView, true);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            ServiceWorkerController.getInstance().getServiceWorkerWebSettings()
                    .setJavaScriptEnabled(true);
        }

        webView.addJavascriptInterface(new YomenerDownloadBridge(), "YomenerAndroid");
        webView.setWebChromeClient(new WebChromeClient());
        webView.setDownloadListener(new YomenerDownloadListener());

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return routeNavigation(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return routeNavigation(Uri.parse(url));
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                installBlobDownloadHandler(view);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request,
                                        WebResourceError error) {
                super.onReceivedError(view, request, error);
                if (request.isForMainFrame()) {
                    showToast("Connection problem. Check internet and reload the app.");
                }
            }
        });

        setContentView(webView);
        webView.loadUrl(APP_URL);
    }

    private boolean routeNavigation(Uri uri) {
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase();
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase();

        if ("https".equals(scheme) && APP_HOST.equals(host)) {
            return false;
        }

        try {
            if ("mailto".equals(scheme) || "tel".equals(scheme)
                    || "sms".equals(scheme) || "smsto".equals(scheme)) {
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
            } else if ("https".equals(scheme) || "http".equals(scheme)) {
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
            }
        } catch (Exception ignored) {
            showToast("No compatible app is available to open this link.");
        }
        return true;
    }

    private void installBlobDownloadHandler(WebView view) {
        String script = "(function(){"
                + "if(window.__yomenerNativeDownloadInstalled)return;"
                + "window.__yomenerNativeDownloadInstalled=true;"
                + "document.addEventListener('click',function(event){"
                + "var node=event.target;"
                + "var link=node&&node.closest?node.closest('a'):null;"
                + "if(!link)return;"
                + "var href=link.href||'';"
                + "if(href.indexOf('blob:')!==0&&href.indexOf('data:')!==0)return;"
                + "event.preventDefault();event.stopImmediatePropagation();"
                + "fetch(href).then(function(response){return response.blob();})"
                + ".then(function(blob){"
                + "var reader=new FileReader();"
                + "reader.onloadend=function(){"
                + "var data=String(reader.result).split(',')[1]||'';"
                + "window.YomenerAndroid.saveBase64("
                + "link.getAttribute('download')||'yomener-export',"
                + "blob.type||'application/octet-stream',data);"
                + "};reader.readAsDataURL(blob);"
                + "}).catch(function(){"
                + "window.YomenerAndroid.reportDownloadError();"
                + "});"
                + "},true);"
                + "})();";
        view.evaluateJavascript(script, null);
    }

    private class YomenerDownloadListener implements DownloadListener {
        @Override
        public void onDownloadStart(String url, String userAgent, String contentDisposition,
                                    String mimeType, long contentLength) {
            try {
                Uri uri = Uri.parse(url);
                if (!"https".equalsIgnoreCase(uri.getScheme())) {
                    showToast("Only secure downloads are supported.");
                    return;
                }

                String fileName = android.webkit.URLUtil.guessFileName(
                        url, contentDisposition, mimeType);
                DownloadManager.Request request = new DownloadManager.Request(uri)
                        .setTitle(fileName)
                        .setDescription("Downloading from Yomener Register")
                        .setNotificationVisibility(
                                DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                        .setDestinationInExternalPublicDir(
                                Environment.DIRECTORY_DOWNLOADS, fileName);

                String cookie = CookieManager.getInstance().getCookie(url);
                if (cookie != null && !cookie.isEmpty()) {
                    request.addRequestHeader("Cookie", cookie);
                }
                if (userAgent != null) {
                    request.addRequestHeader("User-Agent", userAgent);
                }

                DownloadManager manager =
                        (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
                if (manager == null) {
                    showToast("Android download service is unavailable.");
                    return;
                }
                manager.enqueue(request);
                showToast("Download started. Check your Downloads folder.");
            } catch (Exception error) {
                showToast("The file could not be downloaded.");
            }
        }
    }

    private class YomenerDownloadBridge {
        @JavascriptInterface
        public void saveBase64(String fileName, String mimeType, String base64Data) {
            if (base64Data == null || base64Data.length() > MAX_EXPORT_BASE64_CHARS) {
                showToast("Export is too large to save.");
                return;
            }

            new Thread(() -> {
                try {
                    byte[] bytes = Base64.decode(base64Data, Base64.DEFAULT);
                    String safeName = sanitizeFileName(fileName);
                    String safeMime = (mimeType == null || mimeType.trim().isEmpty())
                            ? "application/octet-stream" : mimeType;

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        ContentValues values = new ContentValues();
                        values.put(MediaStore.Downloads.DISPLAY_NAME, safeName);
                        values.put(MediaStore.Downloads.MIME_TYPE, safeMime);
                        values.put(MediaStore.Downloads.RELATIVE_PATH,
                                Environment.DIRECTORY_DOWNLOADS + "/Yomener Register");
                        values.put(MediaStore.Downloads.IS_PENDING, 1);

                        Uri item = getContentResolver().insert(
                                MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                        if (item == null) {
                            throw new IllegalStateException("Could not create download file");
                        }

                        try (OutputStream output = getContentResolver().openOutputStream(item)) {
                            if (output == null) {
                                throw new IllegalStateException("Could not open download file");
                            }
                            output.write(bytes);
                            output.flush();
                        }

                        ContentValues complete = new ContentValues();
                        complete.put(MediaStore.Downloads.IS_PENDING, 0);
                        getContentResolver().update(item, complete, null, null);
                    } else {
                        File base = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                        File folder = new File(base, "Yomener Register");
                        if (!folder.exists() && !folder.mkdirs()) {
                            throw new IllegalStateException("Could not create download folder");
                        }
                        File outputFile = new File(folder, safeName);
                        try (FileOutputStream output = new FileOutputStream(outputFile)) {
                            output.write(bytes);
                            output.flush();
                        }
                    }
                    showToast("Export saved to Downloads / Yomener Register.");
                } catch (Exception error) {
                    showToast("Could not save the export. Try again.");
                }
            }).start();
        }

        @JavascriptInterface
        public void reportDownloadError() {
            showToast("Could not prepare the export file.");
        }
    }

    private String sanitizeFileName(String fileName) {
        String candidate = (fileName == null || fileName.trim().isEmpty())
                ? "yomener-export.xlsx" : fileName.trim();
        candidate = candidate.replaceAll("[\\\\/\\r\\n\\t:*?\"<>|]", "_");
        if (candidate.length() > 120) {
            candidate = candidate.substring(candidate.length() - 120);
        }
        return candidate;
    }

    private void showToast(String message) {
        runOnUiThread(() ->
                Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show());
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.stopLoading();
            webView.setWebViewClient(null);
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
