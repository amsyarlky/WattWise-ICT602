package com.amsyarlky.wattwise;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

final class Ui {
    static final int INK=Color.rgb(16,61,56), TEAL=Color.rgb(19,118,107),
            PAPER=Color.rgb(245,246,242), MUTED=Color.rgb(83,104,97),
            LIME=Color.rgb(215,239,154), LINE=Color.rgb(217,227,220);
    private Ui() {}
    static int dp(Context c,int size) { return Math.round(size*c.getResources().getDisplayMetrics().density); }
    static GradientDrawable shape(int color,int radius) {
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d;
    }
    static LinearLayout column(Context c) {
        LinearLayout box=new LinearLayout(c); box.setOrientation(LinearLayout.VERTICAL); return box;
    }
    static TextView text(Context c,String value,int sp,int color,boolean bold) {
        TextView view=new TextView(c); view.setText(value); view.setTextSize(sp); view.setTextColor(color);
        view.setLineSpacing(dp(c,3),1);
        if(bold) view.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        return view;
    }
    static void space(LinearLayout parent,int height) {
        View view=new View(parent.getContext()); parent.addView(view,new LinearLayout.LayoutParams(1,dp(parent.getContext(),height)));
    }
    static LinearLayout card(Context c) {
        LinearLayout box=column(c); box.setPadding(dp(c,20),dp(c,20),dp(c,20),dp(c,20));
        box.setBackground(shape(Color.WHITE,dp(c,22))); box.setElevation(dp(c,1)); return box;
    }
    static Button button(Context c,String label,boolean primary) {
        Button button=new Button(c); button.setText(label); button.setAllCaps(false); button.setTextSize(15);
        button.setTextColor(primary ? Color.WHITE : INK);
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(primary ? TEAL : Color.rgb(229,239,233)));
        button.setMinHeight(dp(c,52)); button.setPadding(dp(c,12),dp(c,8),dp(c,12),dp(c,8));
        button.setContentDescription(label);
        return button;
    }
    static void row(LinearLayout parent,String label,String value) {
        Context c=parent.getContext(); LinearLayout line=new LinearLayout(c); line.setGravity(Gravity.CENTER_VERTICAL);
        line.setPadding(0,dp(c,10),0,dp(c,10));
        TextView left=text(c,label,14,MUTED,false), right=text(c,value,16,INK,true);
        right.setGravity(Gravity.END);
        line.addView(left,new LinearLayout.LayoutParams(0,-2,1));
        line.addView(right,new LinearLayout.LayoutParams(0,-2,1)); parent.addView(line);
    }
    static void notice(Activity activity,String message) {
        new android.app.AlertDialog.Builder(activity).setTitle("WattWise").setMessage(message)
                .setPositiveButton("OK",null).show();
    }
}
