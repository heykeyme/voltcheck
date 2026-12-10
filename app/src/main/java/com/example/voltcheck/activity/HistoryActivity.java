package com.example.voltcheck.activity;

import android.content.Intent;
import android.database.SQLException;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.voltcheck.R;
import com.example.voltcheck.adapter.BillAdapter;
import com.example.voltcheck.data.BillDao;
import com.example.voltcheck.model.Bill;
import com.example.voltcheck.ui.BottomNav;
import com.example.voltcheck.ui.UiUtils;
import com.example.voltcheck.ui.WindowInsetsHelper;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/**
 * Screen 04: HISTORY. ListView of saved bills (month + final cost only) - READ all.
 * Tapping a row opens Bill details. After a save, a Snackbar offers UNDO (DELETE).
 */
public class HistoryActivity extends AppCompatActivity {

    public static final String EXTRA_SAVED_ID = "saved_id";
    public static final String EXTRA_SAVED_MONTH = "saved_month";

    private BillDao dao;
    private BillAdapter adapter;
    private TextView tvSubtitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);
        WindowInsetsHelper.apply(this);
        BottomNav.setup(this, HistoryActivity.class);

        dao = new BillDao(this);
        tvSubtitle = findViewById(R.id.tvHistorySubtitle);
        adapter = new BillAdapter(this);

        ListView lvBills = findViewById(R.id.lvBills);
        lvBills.setAdapter(adapter);
        lvBills.setEmptyView(findViewById(R.id.layoutEmpty));
        lvBills.setOnItemClickListener((parent, view, position, id) -> openDetails(id));

        if (savedInstanceState == null) {
            showSavedMessage();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();   // reload every time, so edits and deletes show up straight away
    }

    /** READ all: fetches every bill from SQLite into the ListView. */
    private void loadBills() {
        List<Bill> bills;
        try {
            bills = dao.getAll();
        } catch (SQLException e) {
            tvSubtitle.setText(R.string.history_load_failed);
            UiUtils.showError(this, R.string.error_database);
            return;
        }
        adapter.setBills(bills);
        tvSubtitle.setText(getResources().getQuantityString(
                R.plurals.history_count, bills.size(), bills.size()));
    }

    private void openDetails(long billId) {
        Intent intent = new Intent(this, BillDetailsActivity.class);
        intent.putExtra(BillDetailsActivity.EXTRA_BILL_ID, billId);
        startActivity(intent);
    }

    /** "May bill saved to History  UNDO" after coming from the Calculator. */
    private void showSavedMessage() {
        long savedId = getIntent().getLongExtra(EXTRA_SAVED_ID, Bill.NO_ID);
        String month = getIntent().getStringExtra(EXTRA_SAVED_MONTH);
        if (savedId == Bill.NO_ID || month == null) {
            return;
        }
        Snackbar.make(findViewById(R.id.main), getString(R.string.saved_to_history, month),
                        Snackbar.LENGTH_LONG)
                .setAnchorView(R.id.bottomNav)
                .setBackgroundTint(ContextCompat.getColor(this, R.color.vc_ink))
                .setTextColor(ContextCompat.getColor(this, R.color.vc_white))
                .setActionTextColor(ContextCompat.getColor(this, R.color.vc_yellow))
                .setAction(R.string.undo, v -> undoSave(savedId))
                .show();
    }

    /** DELETE the bill that was just saved. */
    private void undoSave(long billId) {
        try {
            dao.delete(billId);
        } catch (SQLException e) {
            UiUtils.showError(this, R.string.error_database);
            return;
        }
        UiUtils.toast(this, getString(R.string.undo_done));
        loadBills();
    }
}
