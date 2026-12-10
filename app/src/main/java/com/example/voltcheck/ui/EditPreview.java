package com.example.voltcheck.ui;

import android.app.Activity;
import android.widget.TextView;

import com.example.voltcheck.R;
import com.example.voltcheck.logic.BillCalculator;
import com.example.voltcheck.model.Bill;
import com.example.voltcheck.util.Money;

import java.math.BigDecimal;

/** The "LIVE PREVIEW" box on the Edit record screen: new totals and the change from before. */
public class EditPreview {

    private final Activity activity;
    private final TextView tvTag;
    private final TextView tvTotal;
    private final TextView tvRebateLabel;
    private final TextView tvRebate;
    private final TextView tvFinal;
    private final TextView tvChange;

    public EditPreview(Activity activity) {
        this.activity = activity;
        tvTag = activity.findViewById(R.id.tvPreviewTag);
        tvTotal = activity.findViewById(R.id.tvPreviewTotal);
        tvRebateLabel = activity.findViewById(R.id.tvPreviewRebateLabel);
        tvRebate = activity.findViewById(R.id.tvPreviewRebate);
        tvFinal = activity.findViewById(R.id.tvPreviewFinal);
        tvChange = activity.findViewById(R.id.tvPreviewChange);
    }

    public void show(BillCalculator.Result result, Bill original) {
        tvTag.setText(activity.getString(R.string.estimate_tag,
                result.getUnits(), result.getRebatePercent()));
        tvTotal.setText(Money.rm(result.getTotalCharges()));
        tvRebateLabel.setText(activity.getString(R.string.rebate_label, result.getRebatePercent()));
        tvRebate.setText(activity.getString(R.string.minus_amount,
                Money.rm(result.getRebateAmountRounded())));
        tvFinal.setText(Money.rm(result.getFinalCost()));
        tvChange.setText(changeText(result, original));
    }

    /** "Was RM 202.39 → +RM 22.46" */
    private String changeText(BillCalculator.Result result, Bill original) {
        BigDecimal oldFinal = BillCalculator.round(BigDecimal.valueOf(original.getFinalCost()));
        BigDecimal newFinal = BillCalculator.round(result.getFinalCost());
        BigDecimal diff = newFinal.subtract(oldFinal);
        String was = Money.rm(oldFinal);

        int sign = diff.signum();
        if (sign == 0) {
            return activity.getString(R.string.preview_change_same, was);
        }
        int format = sign > 0 ? R.string.preview_change_up : R.string.preview_change_down;
        return activity.getString(format, was, Money.rm(diff.abs()));
    }

    /** Units are invalid: clear the numbers and ask for a valid value. */
    public void showInvalid() {
        String none = activity.getString(R.string.no_value);
        tvTag.setText(none);
        tvTotal.setText(none);
        tvRebateLabel.setText(R.string.label_rebate_row);
        tvRebate.setText(none);
        tvFinal.setText(none);
        tvChange.setText(R.string.preview_invalid);
    }
}
