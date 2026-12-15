package org.openremote.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class MainActivity extends Activity {
    private WebView webView;
    private TextView status;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildScreen();
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(20), dp(16), dp(12));
        root.setBackgroundColor(Color.rgb(15, 20, 30));

        TextView title = new TextView(this);
        title.setText("OpenRemote");
        title.setTextColor(Color.WHITE);
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(52)));

        TextView hint = new TextView(this);
        hint.setText("Connect to a remote computer or phone on your trusted network.");
        hint.setTextColor(Color.LTGRAY);
        hint.setTextSize(14);
        root.addView(hint);

        EditText address = new EditText(this);
        address.setSingleLine(true);
        address.setTextColor(Color.WHITE);
        address.setHintTextColor(Color.GRAY);
        address.setHint("https://device-address:7443");
        address.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_URI);
        address.setImeOptions(EditorInfo.IME_ACTION_GO);
        root.addView(address, new LinearLayout.LayoutParams(-1, dp(54)));

        Button connect = new Button(this);
        connect.setText("Connect");
        root.addView(connect, new LinearLayout.LayoutParams(-1, dp(52)));

        status = new TextView(this);
        status.setText("Not connected");
        status.setTextColor(Color.rgb(255, 205, 90));
        status.setPadding(0, dp(8), 0, dp(8));
        root.addView(status);

        webView = new WebView(this);
        webView.setBackgroundColor(Color.BLACK);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.setWebViewClient(new WebViewClient() {
            @Override public void onPageStarted(WebView view, String url, android.graphics.Bitmap icon) {
                status.setText("Connecting…");
            }
            @Override public void onPageFinished(WebView view, String url) {
                status.setText("Page loaded: " + url);
            }
            @Override public void onReceivedError(WebView view, android.webkit.WebResourceRequest request,
                    android.webkit.WebResourceError error) {
                if (request.isForMainFrame()) status.setText("Connection failed. Check address and network.");
            }
        });
        webView.setWebChromeClient(new WebChromeClient());
        root.addView(webView, new LinearLayout.LayoutParams(-1, 0, 1f));

        View.OnClickListener action = v -> openAddress(address.getText().toString());
        connect.setOnClickListener(action);
        address.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO) {
                openAddress(address.getText().toString());
                return true;
            }
            return false;
        });
        setContentView(root);
    }

    private void openAddress(String value) {
        String url = value.trim();
        if (url.isEmpty()) {
            status.setText("Enter the remote device address.");
            return;
        }
        if (!url.matches("(?i)^https?://.*")) url = "https://" + url;
        if (url.contains("@")) {
            status.setText("User-info in URLs is not allowed.");
            return;
        }
        webView.loadUrl(url);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        if (webView != null) webView.destroy();
        super.onDestroy();
    }
}
