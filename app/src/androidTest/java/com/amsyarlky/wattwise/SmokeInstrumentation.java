package com.amsyarlky.wattwise;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Intent;
import android.database.sqlite.SQLiteConstraintException;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;

/** Dependency-free device checks. Uses a separate database and never saves UI test bills. */
public class SmokeInstrumentation extends Instrumentation {
    @Override public void onCreate(Bundle arguments) { super.onCreate(arguments); start(); }
    private static void require(boolean condition,String message) {
        if(!condition) throw new AssertionError(message);
    }
    @Override public void onStart() {
        Bundle result=new Bundle();
        Bundle status=new Bundle();
        status.putString("id","InstrumentationTestRunner");
        status.putString("class",getClass().getName());
        status.putString("test","databaseAndCalculator");
        status.putInt("numtests",1); status.putInt("current",1);
        sendStatus(1,status);
        try {
            String filename="wattwise-instrumentation.db";
            getTargetContext().deleteDatabase(filename);
            long id;
            try(BillDatabase db=new BillDatabase(getTargetContext(),filename)) {
                id=db.save(-1,3,467,5);
                db.save(-1,1,150,0);
                require(db.all().get(0).month==1,"Months must be sorted");
                Bill bill=db.find(id);
                require(bill.units==467 && bill.rebate==5 && bill.totalMills==163172 && bill.finalCents==15501,
                        "All inputs and outputs must be stored");
                try { db.save(-1,3,250,0); throw new AssertionError("Duplicate month accepted"); }
                catch(SQLiteConstraintException expected) { }
                db.save(id,4,1000,5);
                require(db.findMonth(3)==null && db.find(id).month==4,"Edit must update the month");
                require(db.find(id).finalCents==42769,"Edit must recalculate cost");
            }
            try(BillDatabase db=new BillDatabase(getTargetContext(),filename)) {
                require(db.find(id).units==1000,"Bill must survive database close and reopen");
                require(db.delete(id) && db.find(id)==null,"Delete must remove the bill");
            } finally { getTargetContext().deleteDatabase(filename); }
            Activity activity=startActivitySync(new Intent(getTargetContext(),MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            waitForIdleSync();
            runOnMainSync(()-> {
                ViewGroup decor=(ViewGroup)activity.getWindow().getDecorView();
                first(decor,Spinner.class).setSelection(3);
                first(decor,EditText.class).setText("467");
                first(decor,SeekBar.class).setProgress(5);
            });
            waitForIdleSync();
            Throwable[] uiFailure=new Throwable[1];
            runOnMainSync(()-> { try {
                ViewGroup decor=(ViewGroup)activity.getWindow().getDecorView();
                text(decor,"Calculate estimate").performClick();
                require(text(decor,"RM 155.01")!=null,"Calculator output missing");
                require(text(decor,"RM 163.17")!=null,"Total output missing");
                first(decor,EditText.class).setText("1001");
                text(decor,"Calculate estimate").performClick();
                require(first(decor,EditText.class).getError()!=null,"Invalid input must show an error");
                activity.finish();
            } catch(Throwable error) { uiFailure[0]=error; activity.finish(); } });
            if(uiFailure[0]!=null) throw new AssertionError("Calculator UI check failed",uiFailure[0]);
            result.putString("stream","PASS: SQLite CRUD, persistence, duplicate months, UI calculation and validation.\n");
            sendStatus(0,status);
            finish(Activity.RESULT_OK,result);
        } catch(Throwable error) {
            status.putString("stack",android.util.Log.getStackTraceString(error)); sendStatus(-2,status);
            result.putString("stream","FAIL: "+error+"\n"); finish(Activity.RESULT_CANCELED,result);
        }
    }
    private static <T extends View> T first(View view,Class<T> type) {
        if(type.isInstance(view)) return type.cast(view);
        if(view instanceof ViewGroup) for(int i=0;i<((ViewGroup)view).getChildCount();i++) {
            T found=first(((ViewGroup)view).getChildAt(i),type); if(found!=null) return found;
        }
        return null;
    }
    private static TextView text(View view,String value) {
        if(view instanceof TextView && value.contentEquals(((TextView)view).getText())) return (TextView)view;
        if(view instanceof ViewGroup) for(int i=0;i<((ViewGroup)view).getChildCount();i++) {
            TextView found=text(((ViewGroup)view).getChildAt(i),value); if(found!=null) return found;
        }
        return null;
    }
}
