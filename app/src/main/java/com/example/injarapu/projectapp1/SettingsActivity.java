package com.example.injarapu.projectapp1;

import android.content.SharedPreferences;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.TextView;

import com.example.injarapu.projectapp1.services.MyLocationService;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class SettingsActivity extends AppCompatActivity {
    SharedPreferences mySwitchPreferences;
    SharedPreferences.Editor mySwitchPreferenceEditor;
    Switch monitoringswitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        setActionBar("Settings");

        monitoringswitch=(Switch)findViewById(R.id.switchsettings);

        mySwitchPreferences=getSharedPreferences("switchpreference",MODE_PRIVATE);
        mySwitchPreferenceEditor=mySwitchPreferences.edit();

        if(mySwitchPreferences.contains("isswitchedon")){

        }else {
            mySwitchPreferenceEditor.putString("isswitchedon","no");
            mySwitchPreferenceEditor.commit();
        }

        String preferencevalue=mySwitchPreferences.getString("isswitchedon","def");

        if(preferencevalue.equals("no")){
            monitoringswitch.setChecked(false);
        }else if(preferencevalue.equals("yes")){
            monitoringswitch.setChecked(true);
        }else {
            monitoringswitch.setChecked(false);
        }
        monitoringswitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                Log.d("data",""+isChecked);

                MyLocationService.ismonitoringon=isChecked;

                if(isChecked){
                    mySwitchPreferenceEditor.putString("isswitchedon","yes");
                    MyLocationService.ismonitoringon=true;
                }else {
                    mySwitchPreferenceEditor.putString("isswitchedon","no");
                    MyLocationService.ismonitoringon=false;
                }
                mySwitchPreferenceEditor.commit();

            }
        });
    }
    public void setActionBar(String heading) {

        ActionBar actionBar = getSupportActionBar();

        actionBar.setHomeButtonEnabled(true);
        actionBar.setDisplayHomeAsUpEnabled(true);

        actionBar.setTitle(heading);
        actionBar.show();

    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()){
            case android.R.id.home:
                finish();
                break;
        }
        return super.onOptionsItemSelected(item);
    }
}
