package feria.base;

import java.io.File;
import java.io.FileOutputStream;

/** Pure-Java tests for bounded cache eviction and history persistence. */
final class CacheJanitorTest {
    private CacheJanitorTest() {
    }

    static void run() throws Exception {
        File dir = new File(System.getProperty("java.io.tmpdir"), "feria-cache-test");
        deleteTree(dir);
        check(dir.mkdirs(), "create test dir");
        try {
            write(dir, "old.dat", 600, 1000L);
            write(dir, "mid.dat", 600, 2000L);
            write(dir, "new.dat", 600, 3000L);
            long remaining = CacheJanitor.sweep(dir, 700L);
            check(remaining <= 700L, "cache within budget");
            check(!new File(dir, "old.dat").exists(), "oldest file evicted");
            check(new File(dir, "new.dat").exists(), "newest file kept");
        } finally {
            deleteTree(dir);
        }

        File state = new File(System.getProperty("java.io.tmpdir"), "feria-history-test");
        deleteTree(state);
        check(state.mkdirs(), "create history dir");
        try {
            HistoryStore store = new HistoryStore(state);
            store.record("https://example.org/", "Example");
            store.save();
            HistoryStore reloaded = new HistoryStore(state);
            reloaded.load();
            check("https://example.org/".equals(reloaded.lastUrl()), "history reloaded");
            check(reloaded.size() == 1, "one history entry");
            for (int i = 0; i < Budgets.MAX_HISTORY_ENTRIES + 10; i++) {
                store.record("https://example.org/p" + i, "Page " + i);
            }
            check(store.size() == Budgets.MAX_HISTORY_ENTRIES, "history bounded");
        } finally {
            deleteTree(state);
        }
    }

    private static void write(File dir, String name, int size, long modified) throws Exception {
        File file = new File(dir, name);
        FileOutputStream out = new FileOutputStream(file);
        try {
            for (int i = 0; i < size; i++) {
                out.write('x');
            }
        } finally {
            out.close();
        }
        check(file.setLastModified(modified), "set modified time");
    }

    private static void deleteTree(File dir) {
        if (!dir.exists()) {
            return;
        }
        File[] files = dir.listFiles();
        if (files != null) {
            for (int i = 0; i < files.length; i++) {
                files[i].delete();
            }
        }
        dir.delete();
    }

    private static void check(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError("CacheJanitorTest: " + label);
        }
    }
}
