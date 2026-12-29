package feria.base;

import android.os.Build;

/**
 * Collects device memory readings without linking any post-API-4 class.
 *
 * <p>ActivityManager.getMemoryClass() arrived in API 5 and MemoryInfo details
 * changed across versions. Direct references would fail Dalvik verification on
 * API 4 even inside a guarded branch, so every reading goes through reflection
 * and fails closed to zero (which forces the extreme profile).
 */
public final class TierDetector {
    private TierDetector() {
    }

    /**
     * Detects the tier for this process launch.
     *
     * @return The computed tier; never null.
     */
    public static Tier detect() {
        return Tier.decide(Build.VERSION.SDK_INT, readMemoryClass(),
                readAvailMem(), Runtime.getRuntime().maxMemory());
    }

    private static int readMemoryClass() {
        try {
            Class<?> am = Class.forName("android.app.ActivityManager");
            Object service = invokeStatic(am, "getRuntime");
            Object result = am.getMethod("getMemoryClass").invoke(service);
            return ((Integer) result).intValue();
        } catch (Throwable ignored) {
            // API 4 has no getMemoryClass(); assume the smallest heap class.
            return 0;
        }
    }

    private static long readAvailMem() {
        try {
            Class<?> am = Class.forName("android.app.ActivityManager");
            Class<?> infoClass = Class.forName("android.app.ActivityManager$MemoryInfo");
            Object service = invokeStatic(am, "getRuntime");
            Object info = infoClass.newInstance();
            am.getMethod("getMemoryInfo", infoClass).invoke(service, info);
            return infoClass.getField("availMem").getLong(info);
        } catch (Throwable ignored) {
            // Unknown availability must select the extreme profile, not relax it.
            return 0L;
        }
    }

    private static Object invokeStatic(Class<?> type, String name) throws Exception {
        return type.getMethod(name).invoke(null);
    }
}
