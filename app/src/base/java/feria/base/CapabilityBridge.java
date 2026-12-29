package feria.base;

import java.lang.reflect.Method;

/**
 * The only link from the API-4 base layer to post-API-4 capability classes.
 *
 * <p>Capability class names are string literals so Dalvik on API 4 never
 * resolves or verifies them at class load; they are only requested on tiers
 * whose API level actually provides the referenced methods. Every call is
 * catch-all: a failed optional capability degrades to base behavior.
 */
public final class CapabilityBridge {
    private static final String SETTINGS = "feria.capability.SettingsBridge";

    private CapabilityBridge() {
    }

    /**
     * Applies capability-level WebSettings toggles reflectively.
     *
     * @param settings The WebSettings instance from the base WebView.
     * @param tier The computed runtime tier.
     * @return True when the capability class accepted the settings.
     */
    public static boolean applySettings(Object settings, Tier tier) {
        if (tier.level <= Tier.LEVEL_0) {
            return false;
        }
        Object result = call(SETTINGS, "apply", new Class<?>[] {Object.class, int.class},
                new Object[] {settings, Integer.valueOf(tier.level)});
        return Boolean.TRUE.equals(result);
    }

    /**
     * Toggles JavaScript through the capability layer after profile checks.
     *
     * @param settings The WebSettings instance from the base WebView.
     * @param enabled Whether JavaScript should be enabled.
     * @return True when the toggle was applied.
     */
    public static boolean setJavaScript(Object settings, boolean enabled) {
        Object result = call(SETTINGS, "setJavaScript",
                new Class<?>[] {Object.class, boolean.class},
                new Object[] {settings, Boolean.valueOf(enabled)});
        return Boolean.TRUE.equals(result);
    }

    /**
     * Disables WebView cookie storage on tiers where it is supported.
     *
     * @param tier The computed runtime tier.
     * @return True when the capability call succeeded.
     */
    public static boolean disableCookies(Tier tier) {
        if (tier.level <= Tier.LEVEL_0) {
            return false;
        }
        Object result = call(SETTINGS, "disableCookies", new Class<?>[] {int.class},
                new Object[] {Integer.valueOf(tier.level)});
        return Boolean.TRUE.equals(result);
    }

    private static Object call(String className, String methodName,
                               Class<?>[] parameterTypes, Object[] args) {
        try {
            Class<?> type = Class.forName(className);
            Method method = type.getMethod(methodName, parameterTypes);
            return method.invoke(null, args);
        } catch (Throwable ignored) {
            // Old Dalvik can throw VerifyError/NoClassDefFoundError here;
            // losing an optional capability must never stop the browser.
            return Boolean.FALSE;
        }
    }
}
