package com.example.voltcheck.ui;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;

import com.example.voltcheck.R;

/**
 * How the "electricity used" field looks: normal (helper text under it)
 * or error (red border, warning icon and a red message under it).
 */
public class UnitsFieldState {

    private final Activity activity;
    private final View boxUnits;
    private final ImageView ivUnitsIcon;
    private final View layoutHelper;
    private final TextView tvHelper;
    private final View layoutError;
    private final TextView tvError;
    private boolean showingError;

    public UnitsFieldState(Activity activity) {
        this.activity = activity;
        boxUnits = activity.findViewById(R.id.boxUnits);
        ivUnitsIcon = activity.findViewById(R.id.ivUnitsIcon);
        layoutHelper = activity.findViewById(R.id.layoutUnitsHelper);
        tvHelper = activity.findViewById(R.id.tvUnitsHelper);
        layoutError = activity.findViewById(R.id.layoutUnitsError);
        tvError = activity.findViewById(R.id.tvUnitsError);
    }

    public boolean isShowingError() {
        return showingError;
    }

    public void showError(@StringRes int messageRes) {
        showingError = true;
        boxUnits.setBackgroundResource(R.drawable.bg_input_error);
        ivUnitsIcon.setImageResource(R.drawable.ic_alert);
        ivUnitsIcon.setImageTintList(ColorStateList.valueOf(
                ContextCompat.getColor(activity, R.color.vc_red)));
        tvError.setText(messageRes);
        layoutError.setVisibility(View.VISIBLE);
        layoutHelper.setVisibility(View.GONE);
    }

    public void clearError() {
        showingError = false;
        boxUnits.setBackgroundResource(R.drawable.bg_card_white);
        ivUnitsIcon.setImageResource(R.drawable.ic_bolt);
        ivUnitsIcon.setImageTintList(null);
        layoutError.setVisibility(View.GONE);
        layoutHelper.setVisibility(View.VISIBLE);
    }

    /** Text under the field; null shows the default hint "Whole number from 1 to 1000...". */
    public void setHelper(String text) {
        tvHelper.setText(text != null ? text : activity.getString(R.string.helper_units));
    }
}
