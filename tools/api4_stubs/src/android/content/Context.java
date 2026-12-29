package android.content;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import android.content.res.Resources;

/** API 4 stub: only methods used by feria.base are declared. */
public class Context {
    public Resources getResources() {
        return null;
    }

    public File getCacheDir() {
        return null;
    }

    public File getFilesDir() {
        return null;
    }

    public FileOutputStream openFileOutput(String name, int mode) {
        return null;
    }

    public FileInputStream openFileInput(String name) {
        return null;
    }

    public Object getSystemService(String name) {
        return null;
    }
}
