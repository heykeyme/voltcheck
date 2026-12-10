package com.example.voltcheck.activity;

import android.database.SQLException;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.voltcheck.R;
import com.example.voltcheck.data.BillDao;
import com.example.voltcheck.logic.BillCalculator;
import com.example.voltcheck.logic.UnitValidator;
import com.example.voltcheck.model.Bill;
import com.example.voltcheck.ui.BillInputForm;
import com.example.voltcheck.ui.EditPreview;
import com.example.voltcheck.ui.UiUtils;
import com.example.voltcheck.ui.WindowInsetsHelper;

/**
 * Screen 06: EDIT RECORD. Loads one bill (READ), lets the user change it with a live preview,
 * and saves the change (UPDATE). CANCEL / Back leave the record unchanged.
 */
public class EditBillActivity extends AppCompatActivity {

    public static final String EXTRA_BILL_ID = "bill_id";

    private BillDao dao;
    private BillInputForm form;
    private EditPreview preview;
    private Bill original;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_bill);
        WindowInsetsHelper.apply(this);

        dao = new BillDao(this);
        original = loadBill(getIntent().getLongExtra(EXTRA_BILL_ID, Bill.NO_ID));
        if (original == null) {
            UiUtils.showError(this, R.string.error_bill_missing);
            finish();
            return;
        }

        preview = new EditPreview(this);
        form = new BillInputForm(this);
        form.setHelperText(units -> getString(R.string.helper_units_was, original.getUnit(), units));
        form.setOnChanged(this::updatePreview);
        ((TextView) findViewById(R.id.tvEditTitle))
                .setText(getString(R.string.edit_title, original.getMonth()));

        // After a screen rotation Android restores the inputs itself, so only fill them the first time.
        if (savedInstanceState == null) {
            form.setMonth(original.getMonth());
            form.setUnits(original.getUnit());
            form.setRebate(original.getRebate());
        }
        updatePreview();

        findViewById(R.id.btnUpdate).setOnClickListener(v -> update());
        findViewById(R.id.btnCancel).setOnClickListener(v -> finish());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    /** READ one: the saved bill, or null if it is missing. */
    private Bill loadBill(long billId) {
        if (billId == Bill.NO_ID) {
            return null;
        }
        try {
            return dao.getById(billId);
        } catch (SQLException e) {
            return null;
        }
    }

    /** Recalculates the "LIVE PREVIEW" box every time an input changes. */
    private void updatePreview() {
        if (preview == null) {
            return;
        }
        UnitValidator.Check check = form.peek();
        if (!check.isValid()) {
            preview.showInvalid();
            return;
        }
        preview.show(BillCalculator.calculate(check.getValue(), form.getRebate()), original);
    }

    /** UPDATE: saves the changed bill to SQLite, then returns to Bill details. */
    private void update() {
        UiUtils.hideKeyboard(this);
        UnitValidator.Check check = form.validate();
        if (!check.isValid()) {
            return;   // the error is already shown under the field
        }

        Bill changed = BillCalculator.calculate(check.getValue(), form.getRebate())
                .toBill(original.getId(), form.getMonth());
        boolean saved;
        try {
            saved = dao.update(changed);
        } catch (SQLException e) {
            saved = false;
        }
        if (!saved) {
            UiUtils.showError(this, R.string.error_database);
            return;
        }
        UiUtils.toast(this, getString(R.string.updated, changed.getMonth()));
        finish();
    }
}
