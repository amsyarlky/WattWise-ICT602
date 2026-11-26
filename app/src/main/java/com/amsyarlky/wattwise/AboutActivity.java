package com.amsyarlky.wattwise;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class AboutActivity extends BaseActivity {
    private static final int PHOTO=41;
    private ImageView picture;
    private TextView website,photoHint;
    private SharedPreferences profile;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state); profile=getSharedPreferences("profile",MODE_PRIVATE); shell("ABOUT & HELP",true);
        LinearLayout body=scrollBody(); heading(body,"Thoughtful estimates.","WattWise 1.0 | ICT602 individual assignment");
        LinearLayout student=Ui.card(this); body.addView(student);
        picture=new ImageView(this); picture.setImageResource(R.drawable.student_photo); picture.setScaleType(ImageView.ScaleType.CENTER_CROP);
        picture.setContentDescription("Student profile photo");
        LinearLayout.LayoutParams photoParams=new LinearLayout.LayoutParams(Ui.dp(this,112),Ui.dp(this,112)); photoParams.gravity=Gravity.CENTER_HORIZONTAL;
        student.addView(picture,photoParams); Ui.space(student,12);
        photoHint=Ui.text(this,"Add your student photo before recording.",12,Ui.MUTED,false); photoHint.setGravity(Gravity.CENTER); student.addView(photoHint);
        Button choosePhoto=Ui.button(this,"Choose my photo",false); student.addView(choosePhoto);
        choosePhoto.setOnClickListener(v-> {
            Intent picker=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE);
            picker.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            try { startActivityForResult(picker,PHOTO); }
            catch(ActivityNotFoundException e) { Ui.notice(this,"No photo picker is available. Add a photo on a device with a file picker."); }
        });
        Ui.space(student,16);
        student.addView(Ui.text(this,getString(R.string.student_name),20,Ui.INK,true));
        Ui.space(student,8); student.addView(Ui.text(this,"Student ID: "+getString(R.string.student_id),15,Ui.MUTED,false));
        Ui.space(student,8); student.addView(Ui.text(this,getString(R.string.course),14,Ui.MUTED,true));
        Ui.space(student,16); student.addView(Ui.text(this,"APPLICATION WEBSITE",12,Ui.MUTED,true));
        website=Ui.text(this,"",14,Ui.TEAL,true); website.setMinHeight(Ui.dp(this,48)); website.setGravity(Gravity.CENTER_VERTICAL);
        website.setPaintFlags(website.getPaintFlags() | android.graphics.Paint.UNDERLINE_TEXT_FLAG);
        student.addView(website); website.setOnClickListener(v->openWebsite());
        Button setWebsite=Ui.button(this,"Update website link",false); student.addView(setWebsite);
        setWebsite.setOnClickListener(v->editWebsite());
        Ui.space(student,8); student.addView(Ui.text(this,"Set this to your app repository URL after publishing the source code.",12,Ui.MUTED,false));
        Ui.space(body,20); LinearLayout help=Ui.card(this); body.addView(help);
        help.addView(Ui.text(this,"How to use WattWise",21,Ui.INK,true)); Ui.space(help,12);
        String[] instructions={
            "1. On the calculator, choose January to December.",
            "2. Enter a whole number from 1 to 1000 kWh. Empty, decimal, negative and out-of-range values are rejected.",
            "3. Move the rebate slider to choose 0% to 5%.",
            "4. Tap Calculate estimate. Total charges and the final cost appear on the same page, with a block-by-block breakdown.",
            "5. Tap Save this bill. The inputs and both results are stored in an offline SQLite database. Confirm before replacing a saved month.",
            "6. Open Saved bills. The list shows only month and final cost, sorted from January to December.",
            "7. Tap a month to view every detail. Tap Edit bill, change the values, recalculate and Save changes. A month already occupied by another bill cannot be selected for an edit.",
            "8. Tap Delete bill and confirm to remove a saved record.",
            "9. Choose your photo here, then update the application website to your published GitHub repository. The photo and website choice stay on this device.",
            "10. Bills work without internet. The website link opens in your browser and requires connectivity. Uninstalling the app clears local records."};
        for(String instruction:instructions) { help.addView(Ui.text(this,instruction,14,Ui.MUTED,false)); Ui.space(help,12); }
        Ui.space(body,20);
        body.addView(Ui.text(this,"The calculation uses the assignment tariff. Up to 200 kWh is charged at RM0.218, the next 100 at RM0.334, the next 300 at RM0.516, and units above 600 up to 1000 at RM0.546.\n\nFinal cost = total charges x (1 - rebate / 100). Full precision is retained until the final amount is rounded to two decimal places.",12,Ui.MUTED,false));
        Ui.space(body,20); body.addView(Ui.text(this,"Copyright © 2026 "+getString(R.string.student_name)+". All rights reserved.",12,Ui.MUTED,false));
        loadPhoto(); refreshWebsite();
    }
    private void loadPhoto() {
        String uri=profile.getString("photo",""); if(uri.isEmpty()) return;
        try {
            picture.setImageURI(Uri.parse(uri));
            if(picture.getDrawable()==null) throw new IllegalArgumentException();
            photoHint.setText("Your student photo");
        } catch(Exception e) { picture.setImageResource(R.drawable.student_photo); photoHint.setText("Photo unavailable. Choose it again."); }
    }
    private String websiteUrl() { return profile.getString("website",getString(R.string.website)); }
    private void refreshWebsite() { website.setText(websiteUrl()); website.setContentDescription("Open application website, "+websiteUrl()); }
    private void openWebsite() {
        try { startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(websiteUrl()))); }
        catch(ActivityNotFoundException e) { Ui.notice(this,"No browser is installed to open this website."); }
    }
    private void editWebsite() {
        EditText input=new EditText(this); input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI); input.setText(websiteUrl());
        input.setContentDescription("Application website URL"); input.setSelectAllOnFocus(true);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Application website")
                .setMessage("Paste the full https:// URL of your app repository or website.").setView(input)
                .setNegativeButton("Cancel",null).setPositiveButton("Save",null).create();
        dialog.setOnShowListener(d->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v-> {
            String value=input.getText().toString().trim(); Uri parsed=Uri.parse(value);
            if(!"https".equalsIgnoreCase(parsed.getScheme()) || parsed.getHost()==null || parsed.getHost().isEmpty()
                    || parsed.getUserInfo()!=null || value.contains(" ")) {
                input.setError("Enter a valid https:// website address."); return;
            }
            profile.edit().putString("website",value).apply(); refreshWebsite(); dialog.dismiss();
        })); dialog.show();
    }
    @Override protected void onActivityResult(int request,int result,Intent data) {
        super.onActivityResult(request,result,data);
        if(request==PHOTO && result==RESULT_OK && data!=null && data.getData()!=null) {
            Uri uri=data.getData();
            try {
                if((data.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION)==0)
                    throw new SecurityException("The picker did not grant read access.");
                getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                profile.edit().putString("photo",uri.toString()).apply(); loadPhoto();
            } catch(SecurityException e) { Ui.notice(this,"Could not retain access to that photo. Choose a photo from device storage."); }
        }
    }
}
