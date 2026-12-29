package feria.base;

/**
 * Address-bar and navigation policy.
 *
 * <p>Only http and https are permitted from user input and from WebView link
 * clicks. Rejecting other schemes keeps file, content and javascript URLs from
 * reaching the rendering engine and prevents implicit intents to other apps.
 */
public final class UrlPolicy {
    /** Internal informational page; never a real network origin. */
    public static final String ABOUT_FERIA = "about:feria";

    private UrlPolicy() {
    }

    /**
     * Normalizes user input into a navigable URL or rejects it.
     *
     * @param input Raw text from the address bar.
     * @param secureDefault Whether bare hosts default to https instead of http.
     * @return An allowed URL, or null when the input must be rejected.
     */
    public static String normalize(String input, boolean secureDefault) {
        if (input == null) {
            return null;
        }
        String text = input.trim();
        if (text.length() == 0 || text.length() > Budgets.MAX_URL_LENGTH) {
            return null;
        }
        if (ABOUT_FERIA.equals(text)) {
            return ABOUT_FERIA;
        }
        int colon = text.indexOf(':');
        int slash = text.indexOf('/');
        if (colon > 0 && (slash < 0 || colon < slash)) {
            return isAllowed(text) ? text : null;
        }
        String prefix = secureDefault ? "https://" : "http://";
        String candidate = prefix + text;
        return isAllowed(candidate) ? candidate : null;
    }

    /**
     * Checks whether a URL is safe to hand to the WebView.
     *
     * @param url Candidate URL.
     * @return True only for well-formed http/https URLs with a host.
     */
    public static boolean isAllowed(String url) {
        if (url == null || url.length() == 0 || url.length() > Budgets.MAX_URL_LENGTH) {
            return false;
        }
        String lower = url.toLowerCase();
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
            return false;
        }
        int authorityStart = url.indexOf("://") + 3;
        int authorityEnd = findAuthorityEnd(url, authorityStart);
        int at = lastIndexOf(url, '@', authorityStart, authorityEnd);
        int hostStart = at >= 0 ? at + 1 : authorityStart;
        return hostStart < authorityEnd && !hasForbiddenChar(url);
    }

    /**
     * Builds a small self-contained HTML page for errors and the about screen.
     *
     * @param title Document heading.
     * @param body One-line message shown to the user.
     * @return Minimal HTML with all user-derived text escaped.
     */
    public static String page(String title, String body) {
        return "<!doctype html><meta charset=utf-8>"
                + "<style>body{font:14px sans-serif;margin:12px;color:#222}"
                + "h1{font-size:18px}</style><h1>" + escape(title)
                + "</h1><p>" + escape(body) + "</p>";
    }

    /** Escapes HTML metacharacters so error text cannot inject markup. */
    public static String escape(String text) {
        if (text == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '&') {
                out.append("&amp;");
            } else if (c == '<') {
                out.append("&lt;");
            } else if (c == '>') {
                out.append("&gt;");
            } else if (c == '"') {
                out.append("&quot;");
            } else if (c < 0x20) {
                out.append(' ');
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    private static int findAuthorityEnd(String url, int start) {
        for (int i = start; i < url.length(); i++) {
            char c = url.charAt(i);
            if (c == '/' || c == '?' || c == '#') {
                return i;
            }
        }
        return url.length();
    }

    private static boolean hasForbiddenChar(String url) {
        for (int i = 0; i < url.length(); i++) {
            char c = url.charAt(i);
            if (c <= 0x20 || c == 0x7f || c == '\\' || c == ' ') {
                return true;
            }
        }
        return false;
    }

    private static int lastIndexOf(String text, char target, int from, int to) {
        int found = -1;
        for (int i = from; i < to; i++) {
            if (text.charAt(i) == target) {
                found = i;
            }
        }
        return found;
    }
}
