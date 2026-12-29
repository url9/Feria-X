package android.webkit;

import android.content.Context;
import android.view.View;

/** API 4 stub. */
public class WebView extends View {
    public WebView(Context context) {
        super(context);
    }

    public WebSettings getSettings() {
        return null;
    }

    public void setWebViewClient(WebViewClient client) {
    }

    public void setWebChromeClient(WebChromeClient client) {
    }

    public void loadUrl(String url) {
    }

    public void loadDataWithBaseURL(String baseUrl, String data, String mimeType,
                                    String encoding, String historyUrl) {
    }

    public boolean canGoBack() {
        return false;
    }

    public void goBack() {
    }

    public void stopLoading() {
    }

    public void destroy() {
    }
}
