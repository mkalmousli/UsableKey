package dev.usablekey.ime;

import android.os.SystemClock;
import android.view.View;

/** Smoothly animates a view's height fraction between 0 (collapsed) and 1 (open). */
final class Collapse {
    private static final int MS = 160, HOLD = 450;
    private final View v;
    private float frac;
    private boolean open;
    private long last;

    private final Runnable step = new Runnable() {
        public void run() {
            long now = SystemClock.uptimeMillis();
            float d = (now - last) / (float) MS, t = open ? 1 : 0;
            last = now;
            frac = open ? Math.min(t, frac + d) : Math.max(t, frac - d);
            v.requestLayout();
            if (frac != t) v.postDelayed(this, 16);
        }
    };
    private final Runnable close = new Runnable() {
        public void run() { go(false); }
    };

    Collapse(View v) { this.v = v; }

    float frac() { return frac; }
    boolean isOpen() { return open; }

    private void go(boolean to) {
        open = to;
        v.removeCallbacks(step);
        last = SystemClock.uptimeMillis();
        v.postDelayed(step, 16);
    }

    void show() {
        v.removeCallbacks(close);
        if (!open) go(true);
    }

    /** Close after a short hold so the row doesn't flap between words. */
    void hideSoon() {
        if (open) v.postDelayed(close, HOLD);
    }

    void snap() {
        v.removeCallbacks(step);
        v.removeCallbacks(close);
        open = false; frac = 0;
        v.requestLayout();
    }
}
