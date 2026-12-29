package android.view;

import android.content.Context;

/** API 4 stub. */
public class View {
    public static final int VISIBLE = 0;
    public static final int INVISIBLE = 4;
    public static final int GONE = 8;

    public interface OnClickListener {
        void onClick(View v);
    }

    public View(Context context) {
    }

    public void setLayoutParams(ViewGroup.LayoutParams params) {
    }

    public void setVisibility(int visibility) {
    }

    public void setBackgroundColor(int color) {
    }

    public void setPadding(int left, int top, int right, int bottom) {
    }

    public void setOnClickListener(OnClickListener listener) {
    }
}
