package android.webkit;

/** API 4 stub: only methods present in Android 1.6 are declared. */
public class WebSettings {
    public static final int LOAD_DEFAULT = 0;
    public static final int LOAD_CACHE_ELSE_NETWORK = 1;
    public static final int LOAD_NO_CACHE = 2;
    public static final int LOAD_CACHE_ONLY = 3;

    public enum RenderPriority {
        NORMAL,
        HIGH,
        LOW
    }

    public void setJavaScriptEnabled(boolean flag) {
    }

    public void setCacheMode(int mode) {
    }

    public void setAllowFileAccess(boolean allow) {
    }

    public void setJavaScriptCanOpenWindowsAutomatically(boolean allow) {
    }

    public void setUseWideViewPort(boolean use) {
    }

    public void setLoadWithOverviewMode(boolean overview) {
    }

    public void setBuiltInZoomControls(boolean enabled) {
    }

    public void setDefaultTextEncodingName(String encoding) {
    }

    public void setRenderPriority(RenderPriority priority) {
    }
}
