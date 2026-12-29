package android.webkit;

import android.graphics.Bitmap;

/** API 4 stub: original WebViewClient callback signatures. */
public class WebViewClient {
    public boolean shouldOverrideUrlLoading(WebView view, String url) {
        return false;
    }

    public void onPageStarted(WebView view, String url, Bitmap favicon) {
    }

    public void onPageFinished(WebView view, String url) {
    }

    public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
    }

    public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
    }
}
