package com.example.injarapu.projectapp1;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.ContactsContract;
import android.support.design.widget.Snackbar;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.ActionMode;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;



import components.*;

public class ContactsActivity extends AppCompatActivity implements InternetReceiver.ConnectivityReceiverListener{

    ListView lstContactsRegistered;
    ListView lstContactsNotRegstered;
    ContactsAdapter adapterReg,adapterNOtReg;

    List<ContactClass> myContactList;
    List<ContactClass> myNotRegContactList;
    List<ContactClass> myRegContactList;

    ActionMode mactionMode;
    FirebaseDatabase myphoneDatabase;
    DatabaseReference myRegReference;

    SharedPreferences myPreferences,myContactPreference;
    SharedPreferences.Editor myEditor,myContactEditor;

    boolean b;

    int i=0;

    int count=0;


    ProgressDialog myDialog;

    boolean isCancled=false;

    String msg, numbers, msg1, msg2;

    ProgressBar pbar;
    InternetReceiver myreceiver;

    Snackbar snackbar;
    boolean isDataConnected=false;

    public static Handler myHandler;

    boolean fromOnline;


    Cursor c;


    ContactClass lastContact;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contacts);

        myPreferences = getSharedPreferences("database", MODE_PRIVATE);
        myEditor=myPreferences.edit();

        myDialog=new ProgressDialog(this);

        myContactPreference=getSharedPreferences("contacts",MODE_PRIVATE);
        myContactEditor=myContactPreference.edit();

        if(myPreferences.contains("online")){

        }else{
            myEditor.putString("online","yes");
            myEditor.commit();
        }

        String t=myPreferences.getString("online","def");

        if(t.equals("yes")){
            fromOnline=true;
        }else {
            fromOnline=false;
        }

        Log.d("da fr on","from online"+fromOnline);

        myContactList = new ArrayList<>();
        myRegContactList = new ArrayList<>();
        myNotRegContactList = new ArrayList<>();

        setActionBar("Contacts");
        snackbar= Snackbar.make(findViewById(R.id.contactslayout) , "No internet connection!",Snackbar.LENGTH_INDEFINITE);
        TextView t1=(TextView) snackbar.getView().findViewById(android.support.design.R.id.snackbar_text);
        t1.setTextColor(Color.YELLOW);

        lastContact=new ContactClass("###","###");

        pbar = (ProgressBar) findViewById(R.id.mypbar);

        lstContactsRegistered = (ListView) findViewById(R.id.lstcontactRegistered);
        lstContactsNotRegstered = (ListView) findViewById(R.id.lstcontactnotRegistered);
        Uri mUri = ContactsContract.Contacts.CONTENT_URI;

        adapterReg = new ContactsAdapter(this,false);
        adapterNOtReg = new ContactsAdapter(this,false);
        lstContactsRegistered.setAdapter(adapterReg);
        lstContactsNotRegstered.setAdapter(adapterNOtReg);



        LayoutInflater layoutInflater=(LayoutInflater) getSystemService(LAYOUT_INFLATER_SERVICE);

        final View footerview=layoutInflater.inflate(R.layout.morelayout,null);
        lstContactsRegistered.addFooterView(footerview);



        c = getContentResolver().query(mUri, null, null, null, "UPPER(" + ContactsContract.Contacts.DISPLAY_NAME + ") ASC");

        count=c.getCount();



        myHandler=new Handler() {
            @Override
            public void handleMessage(Message msg) {

                i++;

                if (i == 1) {
                    pbar.setVisibility(View.GONE);
                }


                int arg1=msg.arg1;
                if(arg1==5){
                    lstContactsRegistered.removeFooterView(footerview);
                }
                else if(arg1==10){
                    lstContactsRegistered.removeFooterView(footerview);
                    lastContact=(ContactClass)msg.obj;
                }
                else if(arg1==20){
                    ContactClass temp=(ContactClass)msg.obj;
                    myRegContactList.add(temp);
                    adapterReg.add(temp);
                    adapterReg.notifyDataSetChanged();

                    myContactEditor.putString(temp.getCrtPhone(),temp.getName());
                    myContactEditor.commit();
                    dialogCancle(temp);



                }else if(arg1==30){
                    ContactClass temp=(ContactClass)msg.obj;
                    myNotRegContactList.add(temp);

                    adapterNOtReg.add(temp);
                    adapterNOtReg.notifyDataSetChanged();
                    dialogCancle(temp);




                }else if(arg1==40){
                    //offline.............

                    ContactClass temp=(ContactClass)msg.obj;





                }
                else if (arg1==50){
                    ContactClass temp=(ContactClass)msg.obj;
                    adapterReg.add(temp);
                    dialogCancle(temp);
                    if (isCancled){
                        myUtilityClass.setListViewHeightBasedOnChildren(lstContactsRegistered);
                        myUtilityClass.setListViewHeightBasedOnChildren(lstContactsNotRegstered);
                    }

                }else  if(arg1==60){
                    ContactClass temp=(ContactClass)msg.obj;
                    adapterNOtReg.add(temp);
                    if (isCancled){
                        myUtilityClass.setListViewHeightBasedOnChildren(lstContactsRegistered);
                        myUtilityClass.setListViewHeightBasedOnChildren(lstContactsNotRegstered);
                    }


                    dialogCancle(temp);
                }

            }
        };


        adapterReg.clear();
        adapterNOtReg.clear();
        if(!fromOnline){
            VerifyPreference.myhash=new HashMap<>();
        }

        Log.d("llll0","......fromonline");
        new ContactsThread(this,c,fromOnline,10,myContactPreference).start();


        myDialog.setMessage("processing...");
        myDialog.setCancelable(true);
        myDialog.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                myUtilityClass.setListViewHeightBasedOnChildren(lstContactsRegistered);
                myUtilityClass.setListViewHeightBasedOnChildren(lstContactsNotRegstered);
                myDialog.cancel();
                Log.d("data","contact........0  on cacle");
                isCancled=true;

            }
        });
        myDialog.show();



        myEditor.putString("online","no");
        myEditor.commit();






    }

    public void dialogCancle(ContactClass temp){

        if(adapterReg.getPosition(lastContact)!=-1 || adapterNOtReg.getPosition(lastContact)!=-1){
            myUtilityClass.setListViewHeightBasedOnChildren(lstContactsRegistered);
            myUtilityClass.setListViewHeightBasedOnChildren(lstContactsNotRegstered);
            myDialog.cancel();
            Log.d("mycon",""+temp.getPhone());
        }

        Log.d("my con",temp.getPhone());


    }



    public void Refresh(boolean fromOnline){
        if(isDataConnected) {

            adapterReg.clear();
            adapterNOtReg.clear();
            adapterReg.notifyDataSetChanged();
            adapterNOtReg.notifyDataSetChanged();
            Uri mUri = ContactsContract.Contacts.CONTENT_URI;
            c = getContentResolver().query(mUri, null, null, null, "UPPER(" + ContactsContract.Contacts.DISPLAY_NAME + ") ASC");
            count=c.getCount();
            new ContactsThread(this, c, fromOnline, 10, myContactPreference).start();
            myDialog.show();
        }else {
            Toast.makeText(this, "check your internet connection ", Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater=getMenuInflater();
        inflater.inflate(R.menu.contactsmenu,menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        switch (item.getItemId()){
            case R.id.mnurefresh:
                Refresh(true);
                break;
            case android.R.id.home:
                finish();
                break;
        }

        return super.onOptionsItemSelected(item);
    }

    public void setActionBar(String heading) {

        ActionBar actionBar = getSupportActionBar();

        actionBar.setHomeButtonEnabled(true);
        actionBar.setDisplayHomeAsUpEnabled(true);

        actionBar.setTitle(heading);
        actionBar.show();

    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(myreceiver);
    }

    @Override
    protected void onResume() {
        super.onResume();
        myreceiver=new InternetReceiver();
        IntentFilter filter=new IntentFilter();
        filter.addAction("android.net.conn.CONNECTIVITY_CHANGE");

        myreceiver.setConnectivityReceiverListener(this);

        check();

        this.registerReceiver(myreceiver,filter);

    }
    public void check(){
        isDataConnected=new myUtilityClass().isDataConnected(this);


        if(isDataConnected){
            if(snackbar!=null && snackbar.isShown() ) {
                snackbar.setText("Connection established");
                snackbar.setDuration(Snackbar.LENGTH_SHORT);
                snackbar.show();
            }
        }else{
            snackbar.setText("No internet connection!");
            snackbar.setDuration(Snackbar.LENGTH_INDEFINITE);
            snackbar.show();
        }
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        check();
    }
}
