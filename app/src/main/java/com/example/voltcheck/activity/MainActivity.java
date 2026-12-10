package com.example.voltcheck.activity;

import android.content.Intent;
import android.database.SQLException;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;

import com.example.voltcheck.R;
import com.example.voltcheck.data.BillDao;
import com.example.voltcheck.logic.BillCalculator;
import com.example.voltcheck.logic.UnitValidator;
import com.example.voltcheck.model.Bill;
import com.example.voltcheck.ui.BillInputForm;
import com.example.voltcheck.ui.BottomNav;
import com.example.voltcheck.ui.ResultCard;
import com.example.voltcheck.ui.UiUtils;
import com.example.voltcheck.ui.WindowInsetsHelper;

/**
 * Screen 01-03: CALCULATOR (start screen).
 * Month + units + rebate -> CALCULATE shows the result on the same page
 * -> SAVE TO HISTORY stores it in SQLite (CREATE).
 */
public class MainActivity extends AppCompatActivity {

    private BillDao dao;
    private BillInputForm form;
    private ResultCard resultCard;
    private NestedScrollView scroll;
    private View cardError;
    private TextView tvErrorBody;

    /** The last calculation shown on screen (null when nothing is shown). */
    private BillCalculator.Result result;
    private String resultMonth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        WindowInsetsHelper.apply(this);
        BottomNav.setup(this, MainActivity.class);

        dao = new BillDao(this);
        scroll = findViewById(R.id.scroll);
        cardError = findViewById(R.id.cardError);
        tvErrorBody = findViewById(R.id.tvErrorBody);
        resultCard = new ResultCard(this);

        form = new BillInputForm(this);
        form.setHelperText(units -> getString(R.string.helper_units_ok, units));
        form.setOnChanged(this::onInputChanged);

        findViewById(R.id.btnCalculate).setOnClickListener(v -> calculate());
        findViewById(R.id.btnReset).setOnClickListener(v -> reset());
        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    /** Any change after calculating makes the old result out of date, so hide it. */
    private void onInputChanged() {
        if (result != null) {
            result = null;
            resultCard.showPlaceholder(false);
        }
        if (cardError.getVisibility() == View.VISIBLE && form.peek().isValid()) {
            cardError.setVisibility(View.GONE);
        }
    }

    private void calculate() {
        UiUtils.hideKeyboard(this);
        UnitValidator.Check check = form.validate();
        if (!check.isValid()) {
            showErrorBanner();
            return;
        }
        cardError.setVisibility(View.GONE);

        result = BillCalculator.calculate(check.getValue(), form.getRebate());
        resultMonth = form.getMonth();
        resultCard.show(resultMonth, result);
        scroll.post(() -> scroll.smoothScrollTo(0, resultCard.getView().getTop()));
    }

    private void showErrorBanner() {
        result = null;
        String entered = form.getUnitsText();
        tvErrorBody.setText(entered.isEmpty()
                ? getString(R.string.error_units_empty)
                : getString(R.string.calc_error_body_entered, entered));
        cardError.setVisibility(View.VISIBLE);
        resultCard.showPlaceholder(true);
        scroll.smoothScrollTo(0, 0);
    }

    private void reset() {
        UiUtils.hideKeyboard(this);
        form.reset();
        result = null;
        cardError.setVisibility(View.GONE);
        resultCard.showPlaceholder(false);
        scroll.smoothScrollTo(0, 0);
    }

    /** CREATE: saves the shown result (all inputs + outputs) to SQLite, then opens History. */
    private void save() {
        if (result == null) {
            return;
        }
        Bill bill = result.toBill(Bill.NO_ID, resultMonth);
        long newId;
        try {
            newId = dao.insert(bill);
        } catch (SQLException e) {
            UiUtils.showError(this, R.string.error_database);
            return;
        }

        Intent intent = new Intent(this, HistoryActivity.class);
        intent.putExtra(HistoryActivity.EXTRA_SAVED_ID, newId);
        intent.putExtra(HistoryActivity.EXTRA_SAVED_MONTH, bill.getMonth());
        startActivity(intent);
        reset();
    }
}
