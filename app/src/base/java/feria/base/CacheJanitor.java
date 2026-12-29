package feria.base;

import java.io.File;

/**
 * Bounded oldest-first disk cache eviction.
 *
 * <p>Runs synchronously before WebView creation so a cold start on a 64 MB ROM
 * device never writes past its cache quota. No background thread is kept alive.
 */
public final class CacheJanitor {
    private CacheJanitor() {
    }

    /**
     * Deletes the oldest files in a directory until its byte total fits budget.
     *
     * @param dir Cache directory to sweep.
     * @param budgetBytes Maximum bytes allowed in the directory.
     * @return Bytes remaining after the sweep, or 0 when the directory is unusable.
     */
    public static long sweep(File dir, long budgetBytes) {
        if (dir == null || !dir.isDirectory() || budgetBytes <= 0L) {
            return 0L;
        }
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) {
            return 0L;
        }
        sortByAge(files);
        long total = 0L;
        for (int i = 0; i < files.length; i++) {
            total += files[i].isFile() ? files[i].length() : 0L;
        }
        for (int i = 0; i < files.length && total > budgetBytes; i++) {
            File file = files[i];
            if (file.isFile()) {
                long size = file.length();
                if (file.delete()) {
                    total -= size;
                }
            }
        }
        return total;
    }

    /**
     * Insertion sort by lastModified; chosen over Collections.sort to avoid
     * allocating a comparator and a TimSort workspace on a tiny heap.
     */
    private static void sortByAge(File[] files) {
        for (int i = 1; i < files.length; i++) {
            File key = files[i];
            int j = i - 1;
            while (j >= 0 && files[j].lastModified() > key.lastModified()) {
                files[j + 1] = files[j];
                j--;
            }
            files[j + 1] = key;
        }
    }
}
