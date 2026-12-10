package com.example.voltcheck.activity;

import android.content.Intent;
import android.database.SQLException;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.voltcheck.R;
import com.example.voltcheck.data.BillDao;
import com.example.voltcheck.model.Bill;
import com.example.voltcheck.ui.DeleteDialog;
import com.example.voltcheck.ui.UiUtils;
import com.example.voltcheck.ui.WindowInsetsHelper;
import com.example.voltcheck.util.Money;
import com.example.voltcheck.util.Months;

/**
 * Screen 05: BILL DETAILS. Shows month, unit, total charges, rebate and final cost (READ one),
 * with EDIT (opens Edit record) and DELETE (confirmation dialog, then DELETE).
 */
public class BillDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_BILL_ID = "bill_id";

    private BillDao dao;
    private long billId;
    private Bill bill;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_bill_details);
        WindowInsetsHelper.apply(this);

        dao = new BillDao(this);
        billId = getIntent().getLongExtra(EXTRA_BILL_ID, Bill.NO_ID);
        if (billId == Bill.NO_ID) {
            finish();
            return;
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnEdit).setOnClickListener(v -> openEdit());
        findViewById(R.id.btnDelete).setOnClickListener(v ->
                DeleteDialog.show(this, bill, this::deleteBill));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBill();   // reload after coming back from Edit
    }

    /** READ one: loads this bill from SQLite. Closes the page if it no longer exists. */
    private void loadBill() {
        try {
            bill = dao.getById(billId);
        } catch (SQLException e) {
            bill = null;
        }
        if (bill == null) {
            UiUtils.showError(this, R.string.error_bill_missing);
            finish();
            return;
        }
        render(bill);
    }

    private void render(Bill b) {
        String finalCost = Money.rm(b.getFinalCost());
        setText(R.id.tvDetailsTitle, getString(R.string.details_title, b.getMonth()));
        setText(R.id.tvDetailsBadge, Months.shortName(b.getMonth()));
        setText(R.id.tvDetailsFinalHighlight, finalCost);
        setText(R.id.tvDetailsMonth, b.getMonth());
        setText(R.id.tvDetailsUnit, getString(R.string.details_unit, b.getUnit()));
        setText(R.id.tvDetailsTotal, Money.rm(b.getTotalCharges()));
        setText(R.id.tvDetailsRebate, getString(R.string.details_rebate,
                b.getRebate(), Money.rm(b.getRebateAmount())));
        setText(R.id.tvDetailsFinal, finalCost);
    }

    private void setText(int viewId, String text) {
        ((TextView) findViewById(viewId)).setText(text);
    }

    private void openEdit() {
        Intent intent = new Intent(this, EditBillActivity.class);
        intent.putExtra(EditBillActivity.EXTRA_BILL_ID, billId);
        startActivity(intent);
    }

    /** DELETE: removes this bill from SQLite, then goes back to History. */
    private void deleteBill() {
        try {
            dao.delete(billId);
        } catch (SQLException e) {
            UiUtils.showError(this, R.string.error_database);
            return;
        }
        UiUtils.toast(this, getString(R.string.deleted, bill.getMonth()));
        finish();
    }
}
