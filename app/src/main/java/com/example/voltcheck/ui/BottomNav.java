package com.example.voltcheck.ui;

import android.app.Activity;
import android.content.Intent;
import android.view.View;

import com.example.voltcheck.R;
import com.example.voltcheck.activity.AboutActivity;
import com.example.voltcheck.activity.HistoryActivity;
import com.example.voltcheck.activity.MainActivity;

/**
 * Bottom navigation (CALCULATE / HISTORY / ABOUT) and the (i) button in the top bar.
 * The Calculator is always the first screen; History and About open on top of it,
 * so the phone's Back button always returns to the Calculator.
 */
public final class BottomNav {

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
        Intent intent = new Intent(activity, target);
        if (target == MainActivity.class) {
            // Go back to the existing Calculator instead of creating a new one.
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        }
        activity.startActivity(intent);
        if (current != MainActivity.class) {
            activity.finish();
        }
    }
}
