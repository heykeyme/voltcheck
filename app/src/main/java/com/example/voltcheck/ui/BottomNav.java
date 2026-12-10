package com.example.voltcheck.ui;

import android.app.Activity;
import android.content.Intent;
import android.view.View;

import com.example.voltcheck.R;
import com.example.voltcheck.activity.AboutActivity;
import com.example.voltcheck.activity.HistoryActivity;
import com.example.voltcheck.activity.MainActivity;

import java.util.Arrays;
import java.util.List;

/**
 * Bottom navigation (CALCULATE / HISTORY / ABOUT) and the (i) button in the top bar.
 *
 * The Calculator is always the first screen; History and About open on top of it,
 * so the phone's Back button always returns to the Calculator.
 *
 * Tabs slide in the direction of travel: moving right (Calculate -> History -> About)
 * slides in from the right, moving left slides in from the left.
 */
public final class BottomNav {

    /** Tab order, left to right, as on the bottom bar. */
    private static final List<Class<? extends Activity>> TABS =
            Arrays.asList(MainActivity.class, HistoryActivity.class, AboutActivity.class);

    private BottomNav() {
    }

    public static void setup(Activity activity, Class<? extends Activity> current) {
        bind(activity, R.id.navCalculate, MainActivity.class, current);
        bind(activity, R.id.navHistory, HistoryActivity.class, current);
        bind(activity, R.id.navAbout, AboutActivity.class, current);
        bind(activity, R.id.btnInfo, AboutActivity.class, current);
    }

    private static void bind(Activity activity, int viewId,
                             Class<? extends Activity> target, Class<? extends Activity> current) {
        View view = activity.findViewById(viewId);
        if (view != null) {
            view.setOnClickListener(v -> open(activity, target, current));
        }
    }

    public static void open(Activity activity, Class<? extends Activity> target,
                            Class<? extends Activity> current) {
        if (target == current) {
            return;
        }
        boolean forward = TABS.indexOf(target) > TABS.indexOf(current);

        if (target == MainActivity.class && !activity.isTaskRoot()) {
            // The Calculator is already open underneath: close this screen to uncover it.
            activity.finish();
            reveal(activity);
            return;
        }

        Intent intent = new Intent(activity, target);
        if (target == MainActivity.class) {
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        }
        activity.startActivity(intent);
        if (current != MainActivity.class) {
            activity.finish();   // keep only Calculator + one tab in the back stack
        }
        slide(activity, forward);
    }

    /**
     * Closing a tab to show the Calculator. Android draws the closing screen ON TOP here,
     * so the closing tab must be the one that fades out; the Calculator only slides.
     */
    @SuppressWarnings("deprecation")
    private static void reveal(Activity activity) {
        activity.overridePendingTransition(R.anim.nav_reveal_from_left, R.anim.nav_close_to_right);
    }

    /** Opening a tab: the NEW screen is drawn on top, so it fades in while the old one slides. */
    @SuppressWarnings("deprecation") // still works on all versions; the replacement needs API 34
    private static void slide(Activity activity, boolean forward) {
        if (forward) {
            activity.overridePendingTransition(R.anim.nav_enter_from_right, R.anim.nav_exit_to_left);
        } else {
            activity.overridePendingTransition(R.anim.nav_enter_from_left, R.anim.nav_exit_to_right);
        }
    }
}
