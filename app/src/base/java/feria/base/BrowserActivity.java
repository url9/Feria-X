package feria.base;

import android.app.Activity;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.webkit.WebView;

/**
 * The single activity and single WebView that make up Feria.
 *
 * <p>The UI is built programmatically instead of inflated from XML so the APK
 * carries no layout resources and startup allocates no LayoutInflater.
 */
public final class BrowserActivity extends Activity {
    private static final String VERSION = "0.1.0";

    private Tier tier;
    private HistoryStore history;
    private WebView webView;
    private EditText address;
    private Button jsButton;
    private TextView status;
    private View progress;
    private int screenWidth;
    private boolean jsEnabled;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tier = TierDetector.detect();
        history = new HistoryStore(getFilesDir());
        history.load();
        // Sweep before creating the WebView so cold start cannot exceed quota.
        CacheJanitor.sweep(getCacheDir(), tier.cacheBudgetBytes);

        int density = (int) getResources().getDisplayMetrics().density;
        if (density < 1) {
            density = 1;
        }
        screenWidth = getResources().getDisplayMetrics().widthPixels;
        setContentView(buildRoot(4 * density, density));
        String last = history.lastUrl();
        if (last != null) {
            navigate(last);
        } else {
            showAbout();
        }
    }

    @Override
    protected void onPause() {
        if (webView != null) {
            webView.stopLoading();
        }
        history.save();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.stopLoading();
            webView.setWebViewClient(null);
            webView.setWebChromeClient(null);
            webView.destroy();
            webView = null;
        }
        history.save();
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            finish();
        }
    }

    /** Navigates to normalized user input or shows a policy message. */
    public void navigate(String raw) {
        String url = UrlPolicy.normalize(raw, tier.prefersHttps());
        if (url == null) {
            showMessage("Only http/https URLs are allowed");
            return;
        }
        address.setText(url);
        if (UrlPolicy.ABOUT_FERIA.equals(url)) {
            showAbout();
            return;
        }
        webView.stopLoading();
        webView.loadUrl(url);
    }

    /** Called by BrowserClient when a document starts loading. */
    public void onPageStarted(String url) {
        status.setText("Loading " + url);
    }

    /** Called by BrowserClient when a document finishes loading. */
    public void onPageFinished(String url) {
        onProgress(100);
        recordHistory(url, null);
    }

    /** Called by BrowserChrome with load progress from 0 to 100. */
    public void onProgress(int value) {
        if (value >= 100 || screenWidth <= 0) {
            progress.setVisibility(View.GONE);
            return;
        }
        int width = screenWidth * value / 100;
        progress.setLayoutParams(new LinearLayout.LayoutParams(width > 0 ? width : 2, 2));
        progress.setVisibility(View.VISIBLE);
    }

    /** Called by BrowserChrome with the document title. */
    public void onTitle(String title) {
        if (title != null && title.length() > 0) {
            status.setText(title);
        }
    }

    /** Records an allowed URL in the bounded history. */
    public void recordHistory(String url, String title) {
        if (url != null && UrlPolicy.isAllowed(url)) {
            history.record(url, title);
        }
    }

    /** Shows a short toast without allocating a dialog. */
    public void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    /** Shows a self-contained error page without network or asset files. */
    public void showError(int errorCode, String description, String failingUrl) {
        onProgress(100);
        String target = failingUrl == null ? "" : failingUrl;
        String html = UrlPolicy.page("Load failed",
                "Error " + errorCode + " while opening " + target);
        webView.loadDataWithBaseURL(UrlPolicy.ABOUT_FERIA, html, "text/html", "utf-8", null);
    }

    private LinearLayout buildRoot(int pad, int density) {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.addView(buildToolbar(pad), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        progress = new View(this);
        progress.setVisibility(View.GONE);
        progress.setBackgroundColor(0xFF336699);
        root.addView(progress, new LinearLayout.LayoutParams(0, 2 * density));

        status = new TextView(this);
        status.setTextSize(11f);
        status.setSingleLine(true);
        status.setPadding(pad, pad / 2, pad, pad / 2);
        root.addView(status, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        webView = new WebView(this);
        BaseSettings.apply(webView.getSettings(), tier);
        webView.setWebViewClient(new BrowserClient(this));
        webView.setWebChromeClient(new BrowserChrome(this));
        root.addView(webView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return root;
    }

    private LinearLayout buildToolbar(int pad) {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setPadding(pad, pad, pad, pad);

        Button back = makeButton("<", pad);
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                onBackPressed();
            }
        });
        bar.addView(back, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        address = new EditText(this);
        address.setSingleLine(true);
        address.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        address.setTextSize(14f);
        LinearLayout.LayoutParams addressParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        addressParams.setMargins(pad, 0, pad, 0);
        bar.addView(address, addressParams);

        Button go = makeButton("Go", pad);
        go.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                navigate(address.getText().toString());
            }
        });
        bar.addView(go, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        jsButton = makeButton("JS:off", pad);
        jsButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                toggleJavaScript();
            }
        });
        bar.addView(jsButton, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return bar;
    }

    private Button makeButton(String label, int pad) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(12f);
        button.setPadding(pad, pad / 2, pad, pad / 2);
        return button;
    }

    private void toggleJavaScript() {
        if (!tier.allowsJavaScriptOptIn()) {
            showMessage("JavaScript is disabled on the low-RAM profile");
            return;
        }
        boolean next = !jsEnabled;
        if (CapabilityBridge.setJavaScript(webView.getSettings(), next)) {
            jsEnabled = next;
            jsButton.setText(jsEnabled ? "JS:on" : "JS:off");
            showMessage(jsEnabled ? "JavaScript enabled" : "JavaScript disabled");
        }
    }

    private void showAbout() {
        address.setText(UrlPolicy.ABOUT_FERIA);
        String profile = tier.profile == Tier.PROFILE_EXTREME ? "extreme" : "standard";
        String body = "Feria " + VERSION + " — API " + tier.sdk + ", tier " + tier.level
                + ", " + profile + " profile, cache <= " + (tier.cacheBudgetBytes / 1024) + " KB."
                + " Enter an http/https address above to browse.";
        webView.loadDataWithBaseURL(UrlPolicy.ABOUT_FERIA,
                UrlPolicy.page("Feria", body), "text/html", "utf-8", null);
    }
}
