package feria.base;

/**
 * Named resource ceilings for every mutable structure in Feria.
 *
 * <p>These are hard limits, not tuning hints: on a device with 32 MB available
 * RAM and 64 MB total ROM each constant protects the process from being killed
 * by the low-memory killer or from exhausting the install footprint.
 */
public final class Budgets {
    /** Maximum number of history entries kept in memory and on disk. */
    public static final int MAX_HISTORY_ENTRIES = 40;

    /** Maximum size of the single flat history/state file, in bytes. */
    public static final long MAX_DATA_BYTES = 512L * 1024L;

    /** Maximum address-bar length accepted by the URL policy. */
    public static final int MAX_URL_LENGTH = 2048;

    /** Disk cache ceiling for capability levels 0, 1, 2 and 3. */
    public static final long CACHE_LEVEL_0 = 512L * 1024L;
    public static final long CACHE_LEVEL_1 = 1024L * 1024L;
    public static final long CACHE_LEVEL_2 = 2L * 1024L * 1024L;
    public static final long CACHE_LEVEL_3 = 4L * 1024L * 1024L;

    /** Maximum accepted APK size, including signature and manifest. */
    public static final long APK_LIMIT_BYTES = 512L * 1024L;

    /** Steady-state and peak PSS ceilings in kilobytes for the extreme profile. */
    public static final int EXTREME_PSS_STEADY_KB = 8 * 1024;
    public static final int EXTREME_PSS_PEAK_KB = 12 * 1024;

    /** Steady-state and peak PSS ceilings in kilobytes for the standard profile. */
    public static final int STANDARD_PSS_STEADY_KB = 20 * 1024;
    public static final int STANDARD_PSS_PEAK_KB = 28 * 1024;

    private Budgets() {
    }
}
