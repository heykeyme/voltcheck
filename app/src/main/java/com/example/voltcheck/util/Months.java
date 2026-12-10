package com.example.voltcheck.util;

import android.content.Context;

import androidx.annotation.ColorInt;
import androidx.core.content.ContextCompat;

import com.example.voltcheck.R;

import java.util.Locale;

/** Helpers for month names (January ... December, from res/values/strings.xml). */
public final class Months {

    /** Badge colours used in the History list, repeating every 6 months. */
    private static final int[] BADGE_COLORS = {
            R.color.vc_pink, R.color.vc_cyan, R.color.vc_green,
            R.color.vc_purple, R.color.vc_orange, R.color.vc_yellow
    };

    private Months() {
    }

    public static String[] all(Context context) {
        return context.getResources().getStringArray(R.array.months);
    }

    /** Position of the month in the list (0 = January), or -1 if not found. */
    public static int indexOf(Context context, String month) {
        String[] months = all(context);
        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(month)) {
                return i;
            }
        }
        return -1;
    }

    /** "January" -> "JAN" */
    public static String shortName(String month) {
        String upper = month.toUpperCase(Locale.US);
        return upper.length() <= 3 ? upper : upper.substring(0, 3);
    }

    @ColorInt
    public static int badgeColor(Context context, String month) {
        int index = Math.max(0, indexOf(context, month));
        return ContextCompat.getColor(context, BADGE_COLORS[index % BADGE_COLORS.length]);
    }
}
