package com.amsyarlky.wattwise;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import java.math.BigDecimal;

public class DetailActivity extends BaseActivity {
    private BillDatabase database;
    private long id;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state); database=new BillDatabase(this); id=getIntent().getLongExtra(MainActivity.EXTRA_ID,-1);
    }
    @Override protected void onResume() {
        super.onResume(); Bill bill=database.find(id);
        if(bill==null) { android.widget.Toast.makeText(this,"Bill no longer exists",android.widget.Toast.LENGTH_SHORT).show(); finish(); return; }
        shell("SAVED BILL DETAILS",true); LinearLayout body=scrollBody();
        heading(body,BillCalculator.MONTHS[bill.month-1],"Your saved monthly electricity estimate.");
        LinearLayout summary=Ui.card(this); summary.setBackground(Ui.shape(Ui.LIME,Ui.dp(this,22)));
        summary.addView(Ui.text(this,"FINAL COST AFTER REBATE",12,Ui.INK,true)); Ui.space(summary,8);
        summary.addView(Ui.text(this,BillCalculator.moneyCents(bill.finalCents),36,Ui.INK,true)); body.addView(summary); Ui.space(body,20);
        LinearLayout details=Ui.card(this); body.addView(details);
        Ui.row(details,"Month",BillCalculator.MONTHS[bill.month-1]);
        Ui.row(details,"Electricity used",bill.units+" kWh");
        Ui.row(details,"Total charges",BillCalculator.money(BigDecimal.valueOf(bill.totalMills,3)));
        Ui.row(details,"Rebate",bill.rebate+"%");
        Ui.row(details,"Final cost",BillCalculator.moneyCents(bill.finalCents));
        Ui.space(body,16); LinearLayout breakdown=Ui.card(this);
        breakdown.addView(Ui.text(this,"Tariff breakdown",17,Ui.INK,true)); Ui.space(breakdown,10);
        breakdown.addView(Ui.text(this,BillCalculator.breakdown(bill.units),13,Ui.MUTED,false)); Ui.space(breakdown,8);
        breakdown.addView(Ui.text(this,"Unrounded total: RM "+BigDecimal.valueOf(bill.totalMills,3).toPlainString(),12,Ui.MUTED,false));
        body.addView(breakdown); Ui.space(body,20);
        Button edit=Ui.button(this,"Edit bill",true), delete=Ui.button(this,"Delete bill",false);
        body.addView(edit); Ui.space(body,8); body.addView(delete);
        edit.setOnClickListener(v->startActivity(new Intent(this,MainActivity.class).putExtra(MainActivity.EXTRA_ID,id)));
        delete.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Delete "+BillCalculator.MONTHS[bill.month-1]+" bill?")
                .setMessage("This removes the bill from this device. This action cannot be undone.")
                .setNegativeButton("Keep bill",null).setPositiveButton("Delete",(dialog,which)-> {
                    try {
                        if(database.delete(id)) { android.widget.Toast.makeText(this,"Bill deleted",android.widget.Toast.LENGTH_SHORT).show(); finish(); }
                        else { Ui.notice(this,"This bill has already been removed."); finish(); }
                    } catch(android.database.sqlite.SQLiteException e) { Ui.notice(this,"Could not delete the bill. Please try again."); }
                }).show());
    }
    @Override protected void onDestroy() { database.close(); super.onDestroy(); }
}
