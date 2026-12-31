package com.fahim.desktop;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceError;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

public class MainActivity extends Activity {
    private WebView webView;
    private EditText address;
    private ProgressBar progress;
    private boolean cacheMissRetryUsed = false;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);

        LinearLayout bar = new LinearLayout(this);
        bar.setPadding(8, 8, 8, 8);
        address = new EditText(this);
        address.setSingleLine(true);
        address.setHint("أدخل رابط الموقع");
        address.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_URI);
        address.setImeOptions(EditorInfo.IME_ACTION_GO);
        bar.addView(address, new LinearLayout.LayoutParams(0, -2, 1));

        Button open = new Button(this);
        open.setText("فتح");
        bar.addView(open);
        Button refresh = new Button(this);
        refresh.setText("تحديث");
        bar.addView(refresh);
        root.addView(bar);

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        root.addView(progress, new LinearLayout.LayoutParams(-1, 5));

        webView = new WebView(this);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setSupportZoom(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        webView.clearCache(true);
        s.setUserAgentString("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36");
        webView.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (url.startsWith("https://")) return false;
                Toast.makeText(MainActivity.this, "يسمح بروابط HTTPS فقط", Toast.LENGTH_SHORT).show();
                return true;
            }

            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (url != null && url.startsWith("https://")) return false;
                Toast.makeText(MainActivity.this, "يسمح بروابط HTTPS فقط", Toast.LENGTH_SHORT).show();
                return true;
            }

            @Override public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                String description = error.getDescription() == null ? "" : error.getDescription().toString();
                if (request.isForMainFrame() && description.contains("ERR_CACHE_MISS") && !cacheMissRetryUsed) {
                    cacheMissRetryUsed = true;
                    view.clearCache(true);
                    view.loadUrl(request.getUrl().toString());
                    return;
                }
                if (request.isForMainFrame()) {
                    Toast.makeText(MainActivity.this, "تعذر الاتصال بالموقع. اضغط فتح لإعادة المحاولة.", Toast.LENGTH_LONG).show();
                }
            }

            @Override public void onPageFinished(WebView view, String url) {
                cacheMissRetryUsed = false;
                address.setText(url);
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView view, int p) {
                progress.setProgress(p);
                progress.setVisibility(p == 100 ? View.GONE : View.VISIBLE);
            }
        });
        root.addView(webView, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);

        open.setOnClickListener(v -> loadAddress());
        refresh.setOnClickListener(v -> {
            String current = webView.getUrl();
            if (current != null && current.startsWith("https://")) {
                cacheMissRetryUsed = false;
                webView.loadUrl(current);
            } else {
                loadAddress();
            }
        });
        address.setOnEditorActionListener((v, action, event) -> {
            if (action == EditorInfo.IME_ACTION_GO) { loadAddress(); return true; }
            return false;
        });
    }

    private void loadAddress() {
        String url = address.getText().toString().trim();
        if (!url.startsWith("https://")) {
            Toast.makeText(this, "أدخل رابطًا يبدأ بـ https://", Toast.LENGTH_SHORT).show();
            return;
        }
        cacheMissRetryUsed = false;
        webView.loadUrl(url);
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        if (webView != null) { webView.destroy(); webView = null; }
        super.onDestroy();
    }
}