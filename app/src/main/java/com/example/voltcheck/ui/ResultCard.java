package com.example.voltcheck.ui;

import android.app.Activity;
import android.view.View;
import android.widget.TextView;

import com.example.voltcheck.R;
import com.example.voltcheck.logic.BillCalculator;
import com.example.voltcheck.util.Money;

import java.util.List;

/**
 * The output area of the Calculator: either the dashed placeholder box,
 * or the result card (block breakdown, total charges, rebate, final cost, SAVE button).
 */
public class ResultCard {

    private static final int[] ROW_IDS = {R.id.rowBlock1, R.id.rowBlock2, R.id.rowBlock3, R.id.rowBlock4};
    private static final int[] LABEL_IDS = {R.id.tvBlock1Label, R.id.tvBlock2Label, R.id.tvBlock3Label, R.id.tvBlock4Label};
    private static final int[] AMOUNT_IDS = {R.id.tvBlock1Amount, R.id.tvBlock2Amount, R.id.tvBlock3Amount, R.id.tvBlock4Amount};

    private final Activity activity;
    private final View cardResult;
    private final View layoutPlaceholder;
    private final TextView tvPlaceholder;
    private final TextView tvEstimateTitle;
    private final TextView tvEstimateTag;
    private final TextView tvTotalCharges;
    private final TextView tvRebateLabel;
    private final TextView tvRebateAmount;
    private final TextView tvFinalCost;

    public ResultCard(Activity activity) {
        this.activity = activity;
        cardResult = activity.findViewById(R.id.cardResult);
        layoutPlaceholder = activity.findViewById(R.id.layoutPlaceholder);
        tvPlaceholder = activity.findViewById(R.id.tvPlaceholder);
        tvEstimateTitle = activity.findViewById(R.id.tvEstimateTitle);
        tvEstimateTag = activity.findViewById(R.id.tvEstimateTag);
        tvTotalCharges = activity.findViewById(R.id.tvTotalCharges);
        tvRebateLabel = activity.findViewById(R.id.tvRebateLabel);
        tvRebateAmount = activity.findViewById(R.id.tvRebateAmount);
        tvFinalCost = activity.findViewById(R.id.tvFinalCost);
    }

    public View getView() {
        return cardResult;
    }

    /** Shows the result of a calculation on the same page. */
    public void show(String month, BillCalculator.Result result) {
        tvEstimateTitle.setText(activity.getString(R.string.estimate_title, month));
        tvEstimateTag.setText(activity.getString(R.string.estimate_tag,
                result.getUnits(), result.getRebatePercent()));
        showBlocks(result.getBlocks());

        tvTotalCharges.setText(Money.rm(result.getTotalCharges()));
        tvRebateLabel.setText(activity.getString(R.string.rebate_label, result.getRebatePercent()));
        tvRebateAmount.setText(activity.getString(R.string.minus_amount,
                Money.rm(result.getRebateAmountRounded())));
        tvFinalCost.setText(Money.rm(result.getFinalCost()));

        layoutPlaceholder.setVisibility(View.GONE);
        cardResult.setVisibility(View.VISIBLE);
    }

    private void showBlocks(List<BillCalculator.Block> blocks) {
        for (int i = 0; i < ROW_IDS.length; i++) {
            View row = activity.findViewById(ROW_IDS[i]);
            if (i >= blocks.size()) {
                row.setVisibility(View.GONE);
                continue;
            }
            BillCalculator.Block block = blocks.get(i);
            int format = block.isFirst() ? R.string.block_first : R.string.block_next;
            TextView label = activity.findViewById(LABEL_IDS[i]);
            TextView amount = activity.findViewById(AMOUNT_IDS[i]);
            label.setText(activity.getString(format, block.getUnits(), block.getRateSen()));
            amount.setText(Money.rm(block.getAmount()));
            row.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Hides the result and shows the dashed placeholder.
     * @param inputInvalid true to ask the user to fix the highlighted field.
     */
    public void showPlaceholder(boolean inputInvalid) {
        tvPlaceholder.setText(inputInvalid ? R.string.calc_placeholder_fix : R.string.calc_placeholder);
        cardResult.setVisibility(View.GONE);
        layoutPlaceholder.setVisibility(View.VISIBLE);
    }
}
