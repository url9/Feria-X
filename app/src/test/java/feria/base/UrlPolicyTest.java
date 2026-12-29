package feria.base;

/** Pure-Java tests for URL normalization and policy enforcement. */
final class UrlPolicyTest {
    private UrlPolicyTest() {
    }

    static void run() {
        check("https://example.org".equals(
                UrlPolicy.normalize("https://example.org", true)), "HTTPS preserved");
        check("http://example.org".equals(
                UrlPolicy.normalize("example.org", false)), "bare host uses http on legacy");
        check("https://example.org".equals(
                UrlPolicy.normalize("example.org", true)), "bare host uses https on modern");
        check(UrlPolicy.ABOUT_FERIA.equals(
                UrlPolicy.normalize("about:feria", true)), "about:feria allowed");
        check(UrlPolicy.normalize("javascript:alert(1)", true) == null, "javascript rejected");
        check(UrlPolicy.normalize("file:///sdcard/x.html", true) == null, "file rejected");
        check(UrlPolicy.normalize("content://com.example/x", true) == null, "content rejected");
        check(UrlPolicy.normalize("data:text/html,hi", true) == null, "data rejected");
        check(UrlPolicy.normalize("http://example.org\r\nX-Injected: 1", true) == null,
                "CRLF rejected");
        check(UrlPolicy.normalize("", true) == null, "empty rejected");
        check(UrlPolicy.normalize(null, false) == null, "null rejected");
        check(UrlPolicy.isAllowed("https://example.org/a?b=1#c"), "query and fragment allowed");
        check(!UrlPolicy.isAllowed("https://"), "missing host rejected");
        check("&lt;script&gt;".equals(UrlPolicy.escape("<script>")), "HTML escaped");
    }

    private static void check(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError("UrlPolicyTest: " + label);
        }
    }
}
