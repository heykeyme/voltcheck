package com.example.voltcheck.ui;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.InsetDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatDialog;

import com.example.voltcheck.R;
import com.example.voltcheck.model.Bill;
import com.example.voltcheck.util.Money;

/** "Delete May record?" confirmation popup (layout/dialog_delete.xml). */
public final class DeleteDialog {

    private DeleteDialog() {
    }

    @SuppressLint("InflateParams") // a dialog has no parent view
    public static void show(Activity activity, Bill bill, Runnable onConfirm) {
        View view = activity.getLayoutInflater().inflate(R.layout.dialog_delete, null);

        TextView title = view.findViewById(R.id.tvDeleteTitle);
        TextView body = view.findViewById(R.id.tvDeleteBody);
        title.setText(activity.getString(R.string.delete_title, bill.getMonth()));
        body.setText(activity.getString(R.string.delete_body,
                bill.getMonth(), bill.getUnit(), Money.rm(bill.getFinalCost())));

        AppCompatDialog dialog = new AppCompatDialog(activity);
        dialog.supportRequestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(view);

        Window window = dialog.getWindow();
        if (window != null) {
            int margin = activity.getResources().getDimensionPixelSize(R.dimen.dialog_margin);
            window.setBackgroundDrawable(new InsetDrawable(new ColorDrawable(Color.TRANSPARENT), margin));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        view.findViewById(R.id.btnDialogCancel).setOnClickListener(v -> dialog.dismiss());
        view.findViewById(R.id.btnDialogDelete).setOnClickListener(v -> {
            dialog.dismiss();
            onConfirm.run();
        });
        dialog.show();
    }
}
