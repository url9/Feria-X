package feria.base;

import android.webkit.WebChromeClient;
import android.webkit.WebView;

/**
 * Minimal WebChromeClient used only for load progress and document title.
 *
 * <p>Custom dialogs, permission prompts, geolocation, and file choosers are
 * deliberately unimplemented so they cannot keep the process alive or widen
 * the permission surface.
 */
public final class BrowserChrome extends WebChromeClient {
    private final BrowserActivity owner;

    /**
     * Creates a chrome client bound to the single browser activity.
     *
     * @param owner Activity receiving progress and title callbacks.
     */
    public BrowserChrome(BrowserActivity owner) {
        this.owner = owner;
    }

    @Override
    public void onProgressChanged(WebView view, int newProgress) {
        owner.onProgress(newProgress);
    }

    @Override
    public void onReceivedTitle(WebView view, String title) {
        owner.onTitle(title);
    }
}
