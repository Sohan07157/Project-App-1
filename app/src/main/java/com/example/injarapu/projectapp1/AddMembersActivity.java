package com.example.injarapu.projectapp1;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.Message;
import android.provider.ContactsContract;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import components.ContactClass;
import components.ContactsAdapter;
import components.ContactsThread;
import components.SingleGroupNameData;
import components.VerifyPreference;
import components.myUtilityClass;

public class AddMembersActivity extends AppCompatActivity {

    SharedPreferences myContactPreference;
    SharedPreferences.Editor myContactEditor;
    ProgressDialog myDialog;
    ListView lstContactsRegistered;
    ContactsAdapter adapterReg;

    public static Handler myHandler;

    ContactClass lastContact;

    Cursor c;

    ImageButton btnNext;

    public static List<ContactClass> myselectedContacts;

    int addmode;

    HashMap<String, SingleGroupNameData> myMemHashMap;

    TextView txtmsgdisplay;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_members);
        Bundle b=getIntent().getExtras();
        addmode=(int)b.getInt("addmode");
        if(addmode==10){
            myMemHashMap=(HashMap<String, SingleGroupNameData>) b.getSerializable("hashmap");
/*
            for (Map.Entry<String,SingleGroupNameData> e:myMemHashMap.entrySet()){

            }*/
        }

        setActionBar("Add to Group");

        myDialog=new ProgressDialog(this);

        btnNext=(ImageButton)findViewById(R.id.btnaddmem);

        txtmsgdisplay=(TextView)findViewById(R.id.txtdisplaymsg);


        myContactPreference=getSharedPreferences("contacts",MODE_PRIVATE);
        myContactEditor=myContactPreference.edit();

        lastContact=new ContactClass("###","###");
        lstContactsRegistered = (ListView) findViewById(R.id.lstaddRegContacts);
        Uri mUri = ContactsContract.Contacts.CONTENT_URI;

        adapterReg = new ContactsAdapter(this,true);

        lstContactsRegistered.setAdapter(adapterReg);

        c = getContentResolver().query(mUri, null, null, null, "UPPER(" + ContactsContract.Contacts.DISPLAY_NAME + ") ASC");

        adapterReg.clear();



        myHandler=new Handler() {
            @Override
            public void handleMessage(Message msg) {

                int arg1=msg.arg1;
                if(arg1==5){

                }
                else if(arg1==10){

                    lastContact=(ContactClass)msg.obj;
                }else if(arg1==40){
                    //offline.............

                }else if (arg1==50){
                    ContactClass temp=(ContactClass)msg.obj;
                    if(addmode==10){
                        if(myMemHashMap.containsKey(temp.getPhone())){

                        }else {
                            adapterReg.add(temp);
                            dialogCancle(temp);
                        }
                    }else {

                        adapterReg.add(temp);
                        dialogCancle(temp);
                    }


                }else  if(arg1==60){
                    ContactClass temp=(ContactClass)msg.obj;
                    dialogCancle(temp);
                }
            }
        };


        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                List<ContactClass> mycontactsselected = new ArrayList<ContactClass>();
                String numbers = "";
                for (int i = 0; i < adapterReg.getCount(); i++) {
                    ContactClass c = adapterReg.getItem(i);
                    if(c.isSelected()){

                        mycontactsselected.add(c);
                        numbers += "\n" + c.getPhone().toString();
                    }

                }

                Toast.makeText(AddMembersActivity.this, "" + numbers, Toast.LENGTH_SHORT).show();

                if(addmode==0) {

                    IntentToCreate(mycontactsselected);
                }
                else {

                    IntentBackToInfo(mycontactsselected);
                }
            }
        });


        VerifyPreference.myhash=new HashMap<>();

        new ContactsThread(this,c,false,20,myContactPreference).start();
        myDialog.setMessage("processing...");
        myDialog.setCancelable(false);
        //myDialog.show();

    }


    public void IntentBackToInfo(List<ContactClass> mycontacts){
        Intent resultIntent=new Intent();
        Bundle b=new Bundle();

        b.putInt("result",10);
        b.putSerializable("list", (Serializable) mycontacts);
        resultIntent.putExtras(b);
        setResult(RESULT_OK,resultIntent);
        finish();
    }

    @Override
    public void onBackPressed() {
        Intent resultIntent=new Intent();
        setResult(RESULT_CANCELED,resultIntent);
        Log.d("data","on back pressed");
        super.onBackPressed();
    }

    public void IntentToCreate(List<ContactClass> mycontacts){
        Intent in=new Intent(AddMembersActivity.this,CreateGroupActivity.class);

        Bundle b=new Bundle();

        b.putInt("mode",10);
        b.putSerializable("list", (Serializable) mycontacts);
        in.putExtras(b);
        startActivity(in);

    }

    public void dialogCancle(ContactClass temp){
        if(lastContact.getPhone().equals(temp.getPhone())){

            adapterReg.notifyDataSetChanged();
            myUtilityClass.setListViewHeightBasedOnChildren(lstContactsRegistered);
            myDialog.cancel();
            Log.d("mycon",""+temp.getPhone());
            if(adapterReg.getCount()==0){
                txtmsgdisplay.setText("you dont have new registered contacts ");
            }

        }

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
