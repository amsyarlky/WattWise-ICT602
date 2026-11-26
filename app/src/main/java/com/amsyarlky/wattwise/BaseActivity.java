package com.amsyarlky.wattwise;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public abstract class BaseActivity extends Activity {
    protected LinearLayout root;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        // Force light mode so the app looks the same on every device during the demo.
        if(android.os.Build.VERSION.SDK_INT>=29)
            getWindow().getDecorView().setForceDarkAllowed(false);
    }
    protected void shell(String subtitle,boolean back) {
        root=Ui.column(this); root.setBackgroundColor(Ui.INK);
        root.setOnApplyWindowInsetsListener((view,insets)-> {
            view.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
            return insets.consumeSystemWindowInsets();
        });
        setContentView(root);
        LinearLayout bar=new LinearLayout(this); bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(Ui.dp(this,16),Ui.dp(this,12),Ui.dp(this,20),Ui.dp(this,14));
        if(back) {
            Button b=Ui.button(this,"Back",false);
            b.setOnClickListener(v->finish());
            bar.addView(b,new LinearLayout.LayoutParams(Ui.dp(this,72),Ui.dp(this,48)));
            View gap=new View(this); bar.addView(gap,new LinearLayout.LayoutParams(Ui.dp(this,12),1));
        } else {
            ImageView icon=new ImageView(this); icon.setImageResource(com.amsyarlky.wattwise.R.drawable.ic_wattwise);
            icon.setContentDescription("WattWise lightning bolt logo");
            bar.addView(icon,new LinearLayout.LayoutParams(Ui.dp(this,48),Ui.dp(this,48)));
            View gap=new View(this); bar.addView(gap,new LinearLayout.LayoutParams(Ui.dp(this,12),1));
        }
        LinearLayout title=Ui.column(this);
        title.addView(Ui.text(this,"WattWise",22,android.graphics.Color.WHITE,true));
        title.addView(Ui.text(this,subtitle,12,Ui.LIME,false));
        bar.addView(title,new LinearLayout.LayoutParams(0,-2,1)); root.addView(bar);
    }
    protected LinearLayout scrollBody() {
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(Ui.PAPER);
        LinearLayout body=Ui.column(this); body.setPadding(Ui.dp(this,20),Ui.dp(this,22),Ui.dp(this,20),Ui.dp(this,28));
        scroll.addView(body); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1)); return body;
    }
    protected void heading(LinearLayout body,String title,String description) {
        TextView h=Ui.text(this,title,28,Ui.INK,true);
        if(android.os.Build.VERSION.SDK_INT>=28) h.setAccessibilityHeading(true);
        body.addView(h); Ui.space(body,6); body.addView(Ui.text(this,description,14,Ui.MUTED,false)); Ui.space(body,22);
    }
}
