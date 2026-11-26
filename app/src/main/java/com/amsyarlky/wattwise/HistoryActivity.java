package com.amsyarlky.wattwise;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends BaseActivity {
    private BillDatabase database;
    private final List<Bill> bills=new ArrayList<>();
    private BaseAdapter adapter;
    private TextView empty;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state); database=new BillDatabase(this); shell("YOUR OFFLINE RECORDS",true);
        LinearLayout body=Ui.column(this); body.setBackgroundColor(Ui.PAPER);
        body.setPadding(Ui.dp(this,20),Ui.dp(this,22),Ui.dp(this,20),Ui.dp(this,20));
        root.addView(body,new LinearLayout.LayoutParams(-1,0,1));
        heading(body,"Saved bills", "Tap a month to view its details, edit the bill or delete it. Records are ordered January to December.");
        empty=Ui.text(this,"No bills saved yet.\nGo back, calculate an estimate and tap Save this bill.",16,Ui.MUTED,false);
        empty.setPadding(Ui.dp(this,20),Ui.dp(this,32),Ui.dp(this,20),Ui.dp(this,32)); body.addView(empty);
        ListView list=new ListView(this); list.setDividerHeight(Ui.dp(this,10));
        list.setDivider(new android.graphics.drawable.ColorDrawable(Ui.PAPER));
        list.setContentDescription("Saved bills, month and final cost");
        body.addView(list,new LinearLayout.LayoutParams(-1,0,1)); list.setEmptyView(empty);
        adapter=new BaseAdapter() {
            public int getCount() { return bills.size(); }
            public Bill getItem(int position) { return bills.get(position); }
            public long getItemId(int position) { return getItem(position).id; }
            @Override public boolean hasStableIds() { return true; }
            public View getView(int position,View recycled,ViewGroup parent) {
                Bill bill=getItem(position);
                LinearLayout row=new LinearLayout(HistoryActivity.this); row.setGravity(Gravity.CENTER_VERTICAL);
                row.setBackground(Ui.shape(android.graphics.Color.WHITE,Ui.dp(HistoryActivity.this,16)));
                row.setPadding(Ui.dp(HistoryActivity.this,18),Ui.dp(HistoryActivity.this,22),Ui.dp(HistoryActivity.this,18),Ui.dp(HistoryActivity.this,22));
                TextView label=Ui.text(HistoryActivity.this,BillCalculator.MONTHS[bill.month-1],17,Ui.INK,true);
                TextView amount=Ui.text(HistoryActivity.this,BillCalculator.moneyCents(bill.finalCents),18,Ui.TEAL,true);
                amount.setGravity(Gravity.END);
                row.addView(label,new LinearLayout.LayoutParams(0,-2,1));
                row.addView(amount,new LinearLayout.LayoutParams(0,-2,1));
                row.setContentDescription(label.getText()+", "+amount.getText()); return row;
            }
        };
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent,view,position,id)->startActivity(new Intent(this,DetailActivity.class)
                .putExtra(MainActivity.EXTRA_ID,id)));
    }
    @Override protected void onResume() {
        super.onResume(); bills.clear(); bills.addAll(database.all()); adapter.notifyDataSetChanged();
        empty.setVisibility(bills.isEmpty() ? View.VISIBLE : View.GONE);
    }
    @Override protected void onDestroy() { database.close(); super.onDestroy(); }
}
