package com.example.voltcheck.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.voltcheck.R;
import com.example.voltcheck.model.Bill;
import com.example.voltcheck.util.Money;
import com.example.voltcheck.util.Months;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

/**
 * Fills the History ListView. Each row (layout/item_bill.xml) shows MONTH and FINAL COST only,
 * as the assignment requires.
 */
public class BillAdapter extends BaseAdapter {

    private final Context context;
    private final LayoutInflater inflater;
    private final List<Bill> bills = new ArrayList<>();

    public BillAdapter(Context context) {
        this.context = context;
        this.inflater = LayoutInflater.from(context);
    }

    public void setBills(List<Bill> newBills) {
        bills.clear();
        bills.addAll(newBills);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return bills.size();
    }

    @Override
    public Bill getItem(int position) {
        return bills.get(position);
    }

    @Override
    public long getItemId(int position) {
        return bills.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_bill, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Bill bill = getItem(position);
        holder.badge.setCardBackgroundColor(Months.badgeColor(context, bill.getMonth()));
        holder.badgeText.setText(Months.shortName(bill.getMonth()));
        holder.month.setText(bill.getMonth());
        holder.finalCost.setText(Money.rm(bill.getFinalCost()));
        return convertView;
    }

    /** Keeps the row's views so findViewById runs only once per row (faster scrolling). */
    private static final class ViewHolder {
        final MaterialCardView badge;
        final TextView badgeText;
        final TextView month;
        final TextView finalCost;

        ViewHolder(View row) {
            badge = row.findViewById(R.id.cardBadge);
            badgeText = row.findViewById(R.id.tvBadge);
            month = row.findViewById(R.id.tvMonth);
            finalCost = row.findViewById(R.id.tvFinalCost);
        }
    }
}
