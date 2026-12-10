package com.example.doancanhan_nguyenhuuhoanganh_3465;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.text.DecimalFormat;
import java.util.ArrayList;

public class TransactionAdapter extends BaseAdapter {

    private final Context context;
    private final ArrayList<Transaction> data;
    private final DecimalFormat formatter = new DecimalFormat("#,###");

    public TransactionAdapter(Context context, ArrayList<Transaction> data) {
        this.context = context;
        this.data = data;
    }

    public void updateData(ArrayList<Transaction> newItems) {
        this.data.clear();
        this.data.addAll(newItems);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return data.size();
    }

    @Override
    public Transaction getItem(int position) {
        return data.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(android.R.layout.simple_list_item_2, parent, false);
            convertView.setBackgroundColor(Color.parseColor("#800F172A"));
        }

        Transaction item = data.get(position);
        TextView txtTitle = convertView.findViewById(android.R.id.text1);
        TextView txtSubtitle = convertView.findViewById(android.R.id.text2);

        String sign = "IN".equals(item.getType()) ? "+" : "-";
        txtTitle.setText(item.getCategory() + " • " + sign + formatter.format(item.getAmount()) + " đ");
        txtTitle.setTextColor(Color.parseColor("IN".equals(item.getType()) ? "#4ADE80" : "#F87171"));

        txtSubtitle.setText(item.getNote() + " • " + item.getDate());
        txtSubtitle.setTextColor(Color.parseColor("#E2E8F0"));

        return convertView;
    }
}