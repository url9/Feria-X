package feria.base;

/** Pure-Java tests for capability level and memory profile selection. */
final class TierTest {
    private TierTest() {
    }

    static void run() {
        Tier api4 = Tier.decide(4, 16, 0L, 16L * 1024L * 1024L);
        check(api4.level == Tier.LEVEL_0 && api4.profile == Tier.PROFILE_EXTREME,
                "API 4 is extreme level 0");
        check(!api4.allowsJavaScriptOptIn() && !api4.prefersHttps(), "API 4 defaults");

        Tier api18 = Tier.decide(18, 48, 40L * 1024L * 1024L, 48L * 1024L * 1024L);
        check(api18.level == Tier.LEVEL_1 && api18.cacheBudgetBytes == Budgets.CACHE_LEVEL_1,
                "API 18 is level 1");

        Tier lowRamModern = Tier.decide(36, 128, 32L * 1024L * 1024L, 128L * 1024L * 1024L);
        check(lowRamModern.level == Tier.LEVEL_2
                && lowRamModern.profile == Tier.PROFILE_EXTREME,
                "API 36 with 32 MB available stays extreme");
        check(lowRamModern.cacheBudgetBytes == Budgets.CACHE_LEVEL_2,
                "low-RAM modern uses 2 MB cache");

        Tier ample = Tier.decide(36, 256, 256L * 1024L * 1024L, 256L * 1024L * 1024L);
        check(ample.level == Tier.LEVEL_3 && ample.profile == Tier.PROFILE_STANDARD,
                "ample device gets standard profile");
        check(ample.cacheBudgetBytes == Budgets.CACHE_LEVEL_3, "standard cache budget");
    }

    private static void check(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError("TierTest: " + label);
        }
    }
}
