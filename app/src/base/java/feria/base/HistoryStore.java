package feria.base;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

/**
 * Fixed-size flat-file history store.
 *
 * <p>A single tab-separated file in private storage avoids SQLite (native
 * library + page cache) and never grows past {@link Budgets#MAX_DATA_BYTES}.
 * Fixed arrays avoid ArrayList growth and boxing on API 4.
 */
public final class HistoryStore {
    private final File file;
    private final String[] urls = new String[Budgets.MAX_HISTORY_ENTRIES];
    private final String[] titles = new String[Budgets.MAX_HISTORY_ENTRIES];
    private int size;

    /**
     * Creates a store backed by one file inside the private files directory.
     *
     * @param filesDir Directory returned by Context.getFilesDir().
     */
    public HistoryStore(File filesDir) {
        this.file = new File(filesDir, "history.txt");
    }

    /** Loads persisted entries, silently ignoring corrupt or oversized files. */
    public void load() {
        if (file == null || !file.isFile() || file.length() > Budgets.MAX_DATA_BYTES) {
            return;
        }
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(
                    new FileInputStream(file), "utf-8"), 1024);
            String line;
            while ((line = reader.readLine()) != null && size < Budgets.MAX_HISTORY_ENTRIES) {
                int tab = line.indexOf('\t');
                String url = tab >= 0 ? line.substring(0, tab) : line;
                String title = tab >= 0 ? line.substring(tab + 1) : "";
                if (UrlPolicy.isAllowed(url)) {
                    urls[size] = url;
                    titles[size] = title;
                    size++;
                }
            }
        } catch (Throwable ignored) {
            // A damaged history file must not prevent the browser from starting.
            size = 0;
        } finally {
            closeQuietly(reader);
        }
    }

    /**
     * Records a visited URL at the front of the bounded history.
     *
     * @param url Navigable URL; rejected when not allowed by UrlPolicy.
     * @param title Page title, may be null.
     */
    public void record(String url, String title) {
        if (!UrlPolicy.isAllowed(url)) {
            return;
        }
        int existing = indexOf(url);
        if (existing == 0) {
            titles[0] = sanitize(title);
            return;
        }
        int limit = existing >= 0 ? existing : size - 1;
        for (int i = limit; i > 0; i--) {
            urls[i] = urls[i - 1];
            titles[i] = titles[i - 1];
        }
        urls[0] = url;
        titles[0] = sanitize(title);
        if (size < Budgets.MAX_HISTORY_ENTRIES) {
            size++;
        }
    }

    /** Persists the bounded history with a hard byte guard. */
    public void save() {
        if (file == null || size == 0) {
            return;
        }
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new OutputStreamWriter(
                    new FileOutputStream(file, false), "utf-8"), 1024);
            for (int i = 0; i < size; i++) {
                writer.write(urls[i]);
                writer.write('\t');
                writer.write(titles[i]);
                writer.write('\n');
            }
            writer.flush();
        } catch (Throwable ignored) {
            // Full or read-only storage is not fatal for browsing.
        } finally {
            closeQuietly(writer);
        }
    }

    /** Returns the most recent allowed URL, or null when history is empty. */
    public String lastUrl() {
        return size > 0 ? urls[0] : null;
    }

    /** Returns the current number of stored entries. */
    public int size() {
        return size;
    }

    private int indexOf(String url) {
        for (int i = 0; i < size; i++) {
            if (url.equals(urls[i])) {
                return i;
            }
        }
        return -1;
    }

    private static String sanitize(String title) {
        if (title == null) {
            return "";
        }
        int end = Math.min(title.length(), 80);
        StringBuilder out = new StringBuilder(end);
        for (int i = 0; i < end; i++) {
            char c = title.charAt(i);
            out.append(c > 0x20 && c != '\t' ? c : ' ');
        }
        return out.toString();
    }

    private static void closeQuietly(java.io.Closeable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (Throwable ignored) {
                // Nothing useful can be done while closing a failed stream.
            }
        }
    }
}
