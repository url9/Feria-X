package feria.base;

import android.graphics.Bitmap;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * API-4 WebViewClient that enforces the URL policy on every navigation.
 *
 * <p>Only the original three-argument onReceivedError signature is overridden:
 * the API 23 overload lives in a different class and cannot be referenced here
 * without breaking Dalvik verification on Android 1.6.
 */
public final class BrowserClient extends WebViewClient {
    private final BrowserActivity owner;

    /**
     * Creates a client bound to the single browser activity.
     *
     * @param owner Activity receiving navigation callbacks.
     */
    public BrowserClient(BrowserActivity owner) {
        this.owner = owner;
    }

    @Override
    public boolean shouldOverrideUrlLoading(WebView view, String url) {
        if (UrlPolicy.isAllowed(url)) {
            view.loadUrl(url);
            return true;
        }
        owner.showMessage("Blocked: only http/https URLs are allowed");
        return true;
    }

    @Override
    public void onPageStarted(WebView view, String url, Bitmap favicon) {
        owner.onPageStarted(url);
    }

    @Override
    public void onPageFinished(WebView view, String url) {
        owner.onPageFinished(url);
    }

    @Override
    public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
        owner.showError(errorCode, description, failingUrl);
    }

    @Override
    public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
        if (!isReload) {
            owner.recordHistory(url, null);
        }
    }
}
