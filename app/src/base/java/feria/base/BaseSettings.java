package feria.base;

import android.webkit.WebSettings;

/**
 * Applies the API-4 WebSettings floor before any capability toggles.
 *
 * <p>Every call here exists in Android 1.6. Anything newer is delegated to
 * {@link CapabilityBridge} so this class stays verifiable by Dalvik 1.0.
 */
public final class BaseSettings {
    private BaseSettings() {
    }

    /**
     * Configures the WebView for the computed tier.
     *
     * @param settings The WebSettings obtained from the single WebView.
     * @param tier The computed runtime tier.
     */
    public static void apply(WebSettings settings, Tier tier) {
        // JavaScript is always off at construction; enabling it is a user
        // opt-in gated by the profile in CapabilityBridge.
        settings.setJavaScriptEnabled(false);
        settings.setAllowFileAccess(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setUseWideViewPort(tier.level >= Tier.LEVEL_2);
        settings.setLoadWithOverviewMode(false);
        settings.setBuiltInZoomControls(false);
        settings.setDefaultTextEncodingName("utf-8");
        applyCachePolicy(settings, tier);
        settings.setRenderPriority(WebSettings.RenderPriority.LOW);
        CapabilityBridge.applySettings(settings, tier);
        CapabilityBridge.disableCookies(tier);
    }

    private static void applyCachePolicy(WebSettings settings, Tier tier) {
        // On API 4-15 the old WebKit cache is small but still costs heap;
        // skipping it entirely protects the 32 MB-available profile.
        if (tier.level == Tier.LEVEL_0) {
            settings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        } else if (tier.profile == Tier.PROFILE_STANDARD) {
            settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        } else {
            settings.setCacheMode(WebSettings.LOAD_CACHE_ELSE_NETWORK);
        }
    }
}
