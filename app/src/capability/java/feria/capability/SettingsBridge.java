package feria.capability;

import android.os.Build;
import android.webkit.CookieManager;
import android.webkit.WebSettings;

/**
 * Post-API-4 WebSettings capability adapter.
 *
 * <p>Never loaded on API 4-15: feria.base.CapabilityBridge only resolves this
 * class by name for tiers 1 and above. Direct references to modern WebSettings
 * methods are safe here because the class is not verified on old Dalvik.
 */
public final class SettingsBridge {
    private SettingsBridge() {
    }

    /**
     * Applies tier-gated WebSettings options.
     *
     * @param settingsObj The WebSettings instance passed reflectively.
     * @param level The capability level from feria.base.Tier.
     * @return True when the settings object was recognized and configured.
     */
    public static boolean apply(Object settingsObj, int level) {
        if (!(settingsObj instanceof WebSettings)) {
            return false;
        }
        WebSettings settings = (WebSettings) settingsObj;
        try {
            if (level >= 1 && Build.VERSION.SDK_INT >= 7) {
                // DOM storage allocates a per-origin database; keeping it off
                // bounds disk and heap use on low-RAM devices. AppCache is off
                // by default and its setter was removed from API 36 android.jar.
                settings.setDomStorageEnabled(false);
            }
            if (level >= 2 && Build.VERSION.SDK_INT >= 11) {
                settings.setAllowContentAccess(false);
                settings.setDisplayZoomControls(false);
            }
            if (level >= 2 && Build.VERSION.SDK_INT >= 17) {
                settings.setMediaPlaybackRequiresUserGesture(true);
            }
            if (level >= 2 && Build.VERSION.SDK_INT >= 21) {
                settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
            }
            return true;
        } catch (Throwable ignored) {
            // A missing WebView implementation on a custom ROM must degrade
            // to the base settings rather than crash the activity.
            return false;
        }
    }

    /**
     * Toggles JavaScript only after the caller has checked the memory profile.
     *
     * @param settingsObj The WebSettings instance passed reflectively.
     * @param enabled Whether JavaScript should be enabled.
     * @return True when the toggle succeeded.
     */
    public static boolean setJavaScript(Object settingsObj, boolean enabled) {
        try {
            if (settingsObj instanceof WebSettings) {
                ((WebSettings) settingsObj).setJavaScriptEnabled(enabled);
                return true;
            }
        } catch (Throwable ignored) {
            return false;
        }
        return false;
    }

    /**
     * Disables cookies on capability tiers where CookieManager is present.
     *
     * @param level The capability level from feria.base.Tier.
     * @return True when the call succeeded.
     */
    public static boolean disableCookies(int level) {
        if (level < 1) {
            return false;
        }
        try {
            CookieManager manager = CookieManager.getInstance();
            if (manager != null) {
                manager.setAcceptCookie(false);
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
