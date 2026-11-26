package com.amsyarlky.wattwise;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;

public class MainActivity extends BaseActivity {
    public static final String EXTRA_ID="bill_id";
    private BillDatabase database;
    private Spinner month;
    private EditText units;
    private SeekBar rebate;
    private TextView rebateLabel,saveStatus;
    private LinearLayout result;
    private long editingId=-1;
    private boolean calculated=false;
    private boolean saved=false;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state); database=new BillDatabase(this);
        editingId=getIntent().getLongExtra(EXTRA_ID,-1);
        shell(editingId<0 ? "YOUR MONTHLY ENERGY COMPANION" : "EDIT SAVED BILL",editingId>=0);
        LinearLayout body=scrollBody();
        heading(body,editingId<0 ? "A clearer energy bill." : "Update your bill.",
                "Choose a month, enter your usage and set your rebate. Your estimate appears below.");
        if(editingId<0) {
            LinearLayout links=new LinearLayout(this);
            Button history=Ui.button(this,"Saved bills",false), about=Ui.button(this,"About & help",false);
            links.addView(history,new LinearLayout.LayoutParams(0,-2,1));
            links.addView(about,new LinearLayout.LayoutParams(0,-2,1)); body.addView(links); Ui.space(body,18);
            history.setOnClickListener(v->startActivity(new Intent(this,HistoryActivity.class)));
            about.setOnClickListener(v->startActivity(new Intent(this,AboutActivity.class)));
        }
        LinearLayout form=Ui.card(this); body.addView(form);
        TextView monthLabel=Ui.text(this,"BILLING MONTH",12,Ui.MUTED,true); form.addView(monthLabel);
        month=new Spinner(this); month.setId(View.generateViewId()); monthLabel.setLabelFor(month.getId());
        String[] options=new String[13]; options[0]="Select month";
        System.arraycopy(BillCalculator.MONTHS,0,options,1,12);
        ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item); month.setAdapter(adapter);
        month.setContentDescription("Billing month"); form.addView(month,new LinearLayout.LayoutParams(-1,Ui.dp(this,52)));
        Ui.space(form,16);
        TextView unitLabel=Ui.text(this,"ELECTRICITY USED (kWh)",12,Ui.MUTED,true); form.addView(unitLabel);
        units=new EditText(this); units.setId(View.generateViewId()); unitLabel.setLabelFor(units.getId());
        units.setSingleLine(true); units.setInputType(InputType.TYPE_CLASS_NUMBER); units.setTextSize(22);
        units.setHint("e.g. 467"); units.setTextColor(Ui.INK); units.setContentDescription("Electricity used in kWh, 1 to 1000");
        form.addView(units,new LinearLayout.LayoutParams(-1,Ui.dp(this,58)));
        form.addView(Ui.text(this,"Enter a whole number between 1 and 1000.",12,Ui.MUTED,false));
        Ui.space(form,18); rebateLabel=Ui.text(this,"REBATE  0%",14,Ui.INK,true); form.addView(rebateLabel);
        rebate=new SeekBar(this); rebate.setMax(5); rebate.setContentDescription("Rebate percentage, 0 to 5");
        form.addView(rebate,new LinearLayout.LayoutParams(-1,Ui.dp(this,52)));
        LinearLayout range=new LinearLayout(this);
        TextView minimum=Ui.text(this,"0%",12,Ui.MUTED,false), maximum=Ui.text(this,"5%",12,Ui.MUTED,false);
        maximum.setGravity(android.view.Gravity.END);
        range.addView(minimum,new LinearLayout.LayoutParams(0,-2,1));
        range.addView(maximum,new LinearLayout.LayoutParams(0,-2,1)); form.addView(range);
        Ui.space(form,12); Button calculate=Ui.button(this,"Calculate estimate",true); form.addView(calculate);
        Ui.space(body,20); result=Ui.column(this); body.addView(result); result.setVisibility(View.GONE);
        Ui.space(body,18);
        body.addView(Ui.text(this,"ASSIGNMENT TARIFF",12,Ui.MUTED,true)); Ui.space(body,8);
        body.addView(Ui.text(this,"1-200 kWh: 21.8 sen  /  201-300: 33.4 sen\n301-600 kWh: 51.6 sen  /  601-1000: 54.6 sen",12,Ui.MUTED,false));
        Ui.space(body,8); body.addView(Ui.text(this,"One saved bill per month. This estimate uses the assignment rates and excludes other fees or taxes.",12,Ui.MUTED,false));
        month.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent,View view,int position,long id) { invalidateResult(); }
            @Override public void onNothingSelected(AdapterView<?> parent) { invalidateResult(); }
        });
        units.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s,int start,int count,int after) {}
            public void onTextChanged(CharSequence s,int start,int before,int count) { invalidateResult(); }
            public void afterTextChanged(Editable value) {}
        });
        rebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar bar,int progress,boolean fromUser) {
                rebateLabel.setText("REBATE  "+progress+"%"); invalidateResult();
            }
            public void onStartTrackingTouch(SeekBar bar) {}
            public void onStopTrackingTouch(SeekBar bar) {}
        });
        calculate.setOnClickListener(v->calculate());
        if(state!=null) {
            month.setSelection(state.getInt("month")); units.setText(state.getString("units",""));
            rebate.setProgress(state.getInt("rebate"));
            if(state.getBoolean("calculated")) month.post(()-> { calculate();
                if(state.getBoolean("saved")) markSaved(); });
        } else if(editingId>=0) {
            Bill bill=database.find(editingId);
            if(bill==null) { Ui.notice(this,"This bill no longer exists."); finish(); return; }
            month.setSelection(bill.month); units.setText(String.valueOf(bill.units)); rebate.setProgress(bill.rebate);
        }
    }
    private void invalidateResult() {
        calculated=false; saved=false;
        if(result!=null) result.setVisibility(View.GONE);
    }
    private int inputUnits() {
        try { return BillCalculator.parseUnits(units.getText().toString()); }
        catch(IllegalArgumentException e) { units.setError(e.getMessage()); units.requestFocus(); throw e; }
    }
    private void calculate() {
        if(month.getSelectedItemPosition()==0) { Ui.notice(this,"Choose a billing month first."); return; }
        int used;
        try { used=inputUnits(); } catch(IllegalArgumentException e) { return; }
        units.setError(null);
        InputMethodManager keyboard=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
        keyboard.hideSoftInputFromWindow(units.getWindowToken(),0); units.clearFocus();
        int pct=rebate.getProgress(); calculated=true; saved=false; result.removeAllViews();
        LinearLayout summary=Ui.card(this); summary.setBackground(Ui.shape(Ui.LIME,Ui.dp(this,22)));
        summary.addView(Ui.text(this,BillCalculator.MONTHS[month.getSelectedItemPosition()-1].toUpperCase(java.util.Locale.US)+" ESTIMATE",12,Ui.INK,true));
        Ui.space(summary,8); summary.addView(Ui.text(this,"Final cost after rebate",14,Ui.INK,false));
        summary.addView(Ui.text(this,BillCalculator.moneyCents(BillCalculator.finalCents(used,pct)),36,Ui.INK,true));
        Ui.space(summary,8); Ui.row(summary,"Total charges",BillCalculator.money(BillCalculator.total(used)));
        Ui.row(summary,"Rebate ("+pct+"%)",BillCalculator.money(BillCalculator.total(used).subtract(BillCalculator.finalExact(used,pct))));
        result.addView(summary); Ui.space(result,16);
        LinearLayout detail=Ui.card(this); detail.addView(Ui.text(this,"How it adds up",17,Ui.INK,true)); Ui.space(detail,8);
        detail.addView(Ui.text(this,BillCalculator.breakdown(used),13,Ui.MUTED,false)); Ui.space(detail,10);
        detail.addView(Ui.text(this,"Unrounded total: RM "+BillCalculator.total(used).toPlainString()
                +"\nFinal = total x (1 - rebate / 100). Amounts are rounded to 2 decimal places after calculation.",12,Ui.MUTED,false));
        result.addView(detail); Ui.space(result,12);
        Button save=Ui.button(this,editingId<0 ? "Save this bill" : "Save changes",true);
        result.addView(save); save.setOnClickListener(v->save());
        saveStatus=Ui.text(this,"Calculated. Tap Save to store this bill on your device.",13,Ui.MUTED,false);
        saveStatus.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE); result.addView(saveStatus);
        result.setVisibility(View.VISIBLE);
        result.post(()->result.requestRectangleOnScreen(new android.graphics.Rect(0,0,result.getWidth(),Ui.dp(this,190)),false));
    }
    private void markSaved() { saved=true; if(saveStatus!=null) saveStatus.setText("Saved on this device. Open Saved bills to view, edit or delete."); }
    private void save() {
        if(!calculated || saved) return;
        int used;
        try { used=inputUnits(); } catch(IllegalArgumentException e) { return; }
        int selected=month.getSelectedItemPosition(), pct=rebate.getProgress();
        Bill existing=database.findMonth(selected);
        if(existing!=null && existing.id!=editingId) {
            if(editingId>=0) {
                Ui.notice(this,"A bill is already saved for this month. Choose another month, or edit that existing bill from Saved bills."); return;
            }
            new AlertDialog.Builder(this).setTitle("Replace saved bill?")
                    .setMessage("A bill for "+BillCalculator.MONTHS[selected-1]+" already exists. Replace it with this estimate?")
                    .setNegativeButton("Cancel",null).setPositiveButton("Replace",(dialog,which)->persist(existing.id,selected,used,pct)).show();
        } else persist(editingId,selected,used,pct);
    }
    private void persist(long id,int selected,int used,int pct) {
        try {
            database.save(id,selected,used,pct); markSaved();
            if(editingId>=0) { android.widget.Toast.makeText(this,"Bill updated",android.widget.Toast.LENGTH_SHORT).show(); finish(); }
        } catch(SQLiteConstraintException e) { Ui.notice(this,"That month is already saved. Open Saved bills to edit it."); }
        catch(SQLiteException | IllegalStateException e) { Ui.notice(this,"The bill could not be saved. Please try again."); }
    }
    @Override protected void onResume() {
        super.onResume();
        if(saved && saveStatus!=null) {
            Bill stored=database.findMonth(month.getSelectedItemPosition());
            int entered;
            try { entered=BillCalculator.parseUnits(units.getText().toString()); }
            catch(IllegalArgumentException e) { entered=-1; }
            if(stored==null || stored.units!=entered || stored.rebate!=rebate.getProgress()) {
                saved=false; saveStatus.setText("This estimate is not currently saved. Tap Save to store it.");
            }
        }
    }
    @Override protected void onSaveInstanceState(Bundle state) {
        state.putInt("month",month.getSelectedItemPosition()); state.putString("units",units.getText().toString());
        state.putInt("rebate",rebate.getProgress()); state.putBoolean("calculated",calculated); state.putBoolean("saved",saved);
        super.onSaveInstanceState(state);
    }
    @Override protected void onDestroy() { if(database!=null) database.close(); super.onDestroy(); }
}
