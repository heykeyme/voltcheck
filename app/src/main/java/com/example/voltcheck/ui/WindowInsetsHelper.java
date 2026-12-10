package com.example.voltcheck.ui;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.voltcheck.R;

/**
 * Edge-to-edge support: keeps content clear of the status bar, navigation bar and keyboard.
 *  - Top: the root view (R.id.main) gets padding, so the yellow top bar sits under the clock.
 *  - Bottom: the bottom navigation (or the scroll view, on pages without it) gets the padding.
 *  - Keyboard open: the bottom navigation hides so the inputs have more room.
 */
public final class WindowInsetsHelper {

    private WindowInsetsHelper() {
    }

    public static void apply(Activity activity) {
        View root = activity.findViewById(R.id.main);
        View nav = activity.findViewById(R.id.bottomNav);
        View scroll = activity.findViewById(R.id.scroll);
        View bottomTarget = nav != null ? nav : scroll;
        int baseBottom = bottomTarget != null ? bottomTarget.getPaddingBottom() : 0;

        if (nav == null && scroll instanceof ViewGroup) {
            ((ViewGroup) scroll).setClipToPadding(false);
        }

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = windowInsets.getInsets(WindowInsetsCompat.Type.ime());
            boolean keyboardOpen = windowInsets.isVisible(WindowInsetsCompat.Type.ime());

            if (nav != null) {
                nav.setVisibility(keyboardOpen ? View.GONE : View.VISIBLE);
                setBottomPadding(nav, baseBottom + bars.bottom);
                v.setPadding(bars.left, bars.top, bars.right, keyboardOpen ? ime.bottom : 0);
            } else {
                v.setPadding(bars.left, bars.top, bars.right, 0);
                if (bottomTarget != null) {
                    setBottomPadding(bottomTarget, baseBottom + Math.max(bars.bottom, ime.bottom));
                }
            }
            return WindowInsetsCompat.CONSUMED;
        });
    }

    private static void setBottomPadding(View view, int bottom) {
        view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(), bottom);
    }
}
