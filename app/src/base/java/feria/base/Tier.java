package feria.base;

/**
 * Immutable runtime capability and resource profile computed once at startup.
 *
 * <p>Separating the pure decision from Android API calls lets the tier logic be
 * unit-tested on a plain JVM without an emulator or device.
 */
public final class Tier {
    /** Extreme profile: hard 8 MB steady / 12 MB peak PSS ceiling. */
    public static final int PROFILE_EXTREME = 0;
    /** Standard profile: only for devices with ample memory class and free RAM. */
    public static final int PROFILE_STANDARD = 1;

    /** Capability level 0: API 4-15; base WebSettings only, never loads capability classes. */
    public static final int LEVEL_0 = 0;
    /** Capability level 1: API 16-23; reflective API 7+ settings. */
    public static final int LEVEL_1 = 1;
    /** Capability level 2: API 24-28 or low free RAM; Chromium WebView policies. */
    public static final int LEVEL_2 = 2;
    /** Capability level 3: API 29-36 with enough memory; standard profile. */
    public static final int LEVEL_3 = 3;

    public final int sdk;
    public final int memoryClassMb;
    public final long availMemBytes;
    public final long maxHeapBytes;
    public final int profile;
    public final int level;
    public final long cacheBudgetBytes;

    private Tier(int sdk, int memoryClassMb, long availMemBytes, long maxHeapBytes,
                 int profile, int level, long cacheBudgetBytes) {
        this.sdk = sdk;
        this.memoryClassMb = memoryClassMb;
        this.availMemBytes = availMemBytes;
        this.maxHeapBytes = maxHeapBytes;
        this.profile = profile;
        this.level = level;
        this.cacheBudgetBytes = cacheBudgetBytes;
    }

    /**
     * Decides the capability level and memory profile from device readings.
     *
     * <p>Available memory wins over API level: an API 36 device with only
     * 32 MB free must run the extreme profile, never the standard one.
     *
     * @param sdk Android API level from Build.VERSION.SDK_INT.
     * @param memoryClassMb Application heap class, or 0 when unknown.
     * @param availMemBytes Currently available system RAM, or 0 when unknown.
     * @param maxHeapBytes Runtime maximum heap in bytes.
     * @return The immutable tier for this launch.
     */
    public static Tier decide(int sdk, int memoryClassMb, long availMemBytes, long maxHeapBytes) {
        int level = decideLevel(sdk, memoryClassMb, availMemBytes);
        boolean ample = sdk >= 29
                && memoryClassMb >= 96
                && availMemBytes >= 128L * 1024L * 1024L;
        int profile = ample ? PROFILE_STANDARD : PROFILE_EXTREME;
        return new Tier(sdk, memoryClassMb, availMemBytes, maxHeapBytes,
                profile, level, cacheBudget(level));
    }

    /** Returns whether JavaScript may be enabled by explicit user opt-in. */
    public boolean allowsJavaScriptOptIn() {
        return level >= LEVEL_2;
    }

    /** Returns whether the device is expected to have modern TLS roots. */
    public boolean prefersHttps() {
        return level >= LEVEL_2;
    }

    private static int decideLevel(int sdk, int memoryClassMb, long availMemBytes) {
        if (sdk <= 15 || memoryClassMb < 32) {
            return LEVEL_0;
        }
        if (sdk <= 23 || memoryClassMb < 64) {
            return LEVEL_1;
        }
        if (sdk <= 28 || availMemBytes < 128L * 1024L * 1024L) {
            return LEVEL_2;
        }
        return LEVEL_3;
    }

    private static long cacheBudget(int level) {
        if (level >= LEVEL_3) {
            return Budgets.CACHE_LEVEL_3;
        }
        if (level == LEVEL_2) {
            return Budgets.CACHE_LEVEL_2;
        }
        if (level == LEVEL_1) {
            return Budgets.CACHE_LEVEL_1;
        }
        return Budgets.CACHE_LEVEL_0;
    }
}
