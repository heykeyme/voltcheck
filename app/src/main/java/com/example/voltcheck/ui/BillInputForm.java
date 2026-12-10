package com.example.voltcheck.ui;

import android.app.Activity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Spinner;

import androidx.annotation.Nullable;

import com.example.voltcheck.R;
import com.example.voltcheck.logic.BillCalculator;
import com.example.voltcheck.logic.UnitValidator;
import com.example.voltcheck.util.Months;

/**
 * The three inputs (month, units, rebate), shared by the Calculator and Edit screens.
 * Both layouts use the same view IDs, so this one class drives both.
 * It keeps the kWh text box and the slider in sync and validates the units.
 */
public class BillInputForm {

    /** Called whenever the user changes any input. */
    public interface OnChanged {
        void onInputChanged();
    }

    /** Builds the helper text shown under a valid kWh value (null = default hint). */
    public interface HelperText {
        @Nullable
        String forUnits(int units);
    }

    private final Activity activity;
    private final Spinner spMonth;
    private final EditText etUnits;
    private final SeekBar sbUnits;
    private final RadioGroup rgRebate;
    private final UnitsFieldState field;

    private OnChanged onChanged = () -> { };
    private HelperText helperText = units -> null;
    private boolean syncing;   // stops the text box and slider updating each other forever

    public BillInputForm(Activity activity) {
        this.activity = activity;
        spMonth = activity.findViewById(R.id.spMonth);
        etUnits = activity.findViewById(R.id.etUnits);
        sbUnits = activity.findViewById(R.id.sbUnits);
        rgRebate = activity.findViewById(R.id.rgRebate);
        field = new UnitsFieldState(activity);
        sbUnits.setMax(BillCalculator.MAX_UNIT);
        wireListeners();
    }

    public void setOnChanged(OnChanged listener) {
        onChanged = listener;
    }

    public void setHelperText(HelperText helper) {
        helperText = helper;
    }

    private void wireListeners() {
        etUnits.addTextChangedListener(new SimpleTextWatcher(this::onUnitsTyped));
        sbUnits.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (fromUser && !syncing) {
                    syncing = true;
                    etUnits.setText(String.valueOf(Math.max(BillCalculator.MIN_UNIT, progress)));
                    etUnits.setSelection(etUnits.length());
                    syncing = false;
                    onUnitsTyped(etUnits.getText().toString());
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
                UiUtils.hideKeyboard(activity);
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
            }
        });
        rgRebate.setOnCheckedChangeListener((group, checkedId) -> onChanged.onInputChanged());
        spMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                onChanged.onInputChanged();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void onUnitsTyped(String text) {
        if (syncing) {
            return;
        }
        UnitValidator.Check check = UnitValidator.check(text);
        syncing = true;
        sbUnits.setProgress(check.isValid() ? check.getValue() : clampedNumber(text));
        syncing = false;

        if (field.isShowingError()) {
            validate();            // re-check live so the error disappears once fixed
        } else {
            updateHelper(check);
        }
        onChanged.onInputChanged();
    }

    /** Checks the units without changing the screen. */
    public UnitValidator.Check peek() {
        return UnitValidator.check(etUnits.getText());
    }

    /** Checks the units and shows or clears the error under the field. */
    public UnitValidator.Check validate() {
        UnitValidator.Check check = peek();
        if (check.isValid()) {
            field.clearError();
            updateHelper(check);
        } else {
            field.showError(check.getErrorRes());
        }
        return check;
    }

    private void updateHelper(UnitValidator.Check check) {
        field.setHelper(check.isValid() ? helperText.forUnits(check.getValue()) : null);
    }

    private static int clampedNumber(String text) {
        try {
            return Math.min(BillCalculator.MAX_UNIT, Math.max(0, Integer.parseInt(text.trim())));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // ---- Read / fill the inputs ----

    public String getMonth() {
        return (String) spMonth.getSelectedItem();
    }

    public void setMonth(String month) {
        spMonth.setSelection(Math.max(0, Months.indexOf(activity, month)));
    }

    public String getUnitsText() {
        return etUnits.getText().toString().trim();
    }

    public void setUnits(int units) {
        etUnits.setText(String.valueOf(units));
    }

    /** Rebate % = position of the checked chip (0% is the first chip ... 5% is the sixth). */
    public int getRebate() {
        View checked = rgRebate.findViewById(rgRebate.getCheckedRadioButtonId());
        return checked == null ? 0 : rgRebate.indexOfChild(checked);
    }

    public void setRebate(int percent) {
        int index = Math.min(Math.max(percent, 0), BillCalculator.MAX_REBATE);
        rgRebate.check(rgRebate.getChildAt(index).getId());
    }

    public void reset() {
        spMonth.setSelection(0);
        etUnits.setText("");
        sbUnits.setProgress(BillCalculator.MIN_UNIT);
        setRebate(0);
        field.clearError();
        field.setHelper(null);
    }
}
