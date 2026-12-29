package feria.base;

/**
 * Dependency-free test entry point; no JUnit jar is added to the project.
 *
 * <p>Runs on a plain JVM against the same API-4 stubs used to verify the base
 * compile floor, so pure policy and budget logic is exercised on every build.
 */
public final class TestRunner {
    private TestRunner() {
    }

    /**
     * Executes all pure-Java test suites.
     *
     * @param args Command-line arguments are ignored.
     */
    public static void main(String[] args) throws Exception {
        UrlPolicyTest.run();
        TierTest.run();
        CacheJanitorTest.run();
        System.out.println("PASS: UrlPolicyTest, TierTest, CacheJanitorTest");
    }
}
