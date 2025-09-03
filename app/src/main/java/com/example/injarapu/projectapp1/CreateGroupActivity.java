package com.example.injarapu.projectapp1;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.support.design.widget.Snackbar;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import components.Constants;
import components.ContactClass;
import components.GroupListAdapter;
import components.InternetReceiver;
import components.SingleGroupNameData;
import components.myUtilityClass;

public class CreateGroupActivity extends AppCompatActivity implements InternetReceiver.ConnectivityReceiverListener{


    TextView txtErrorMsg;
    EditText edtGroupName,edtPhone;
    Button btnAddToGroup,btnCreateGroup;
    ListView lstGroup;
    ArrayAdapter<SingleGroupNameData> arrayAdapter;

    boolean isPhnChanged;
    boolean b;

    boolean isNetConnected;

    FirebaseDatabase myDatabase;
    DatabaseReference myRegReference;
    DatabaseReference myGroupReference;
    DatabaseReference myNotificationReference;

    Handler handler;

    String memberPhone;
    String memberName;
    String myphone,myName;

    long timeInMillis;
    String timeinMillisString;

    HashMap<String,String> myMemHashMap;

    AlertDialog alertRemoveMember;

    List<ContactClass> selectedContactList;
    int mode;

    InternetReceiver myreceiver;

    boolean isDataConnected=false;

    Snackbar snackbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_group);

        myMemHashMap=new HashMap<>();

        selectedContactList=new ArrayList<ContactClass>();

        Bundle b=getIntent().getExtras();

        mode=(int)b.get("mode");
        if(mode==10){
            selectedContactList=(List<ContactClass>)b.getSerializable("list");
        }


        setActionBar("Create Group");

        snackbar=Snackbar.make(findViewById(R.id.creategrouplayout) , "No internet connection!",Snackbar.LENGTH_INDEFINITE);
        TextView t=(TextView) snackbar.getView().findViewById(android.support.design.R.id.snackbar_text);
        t.setTextColor(Color.YELLOW);


        txtErrorMsg=(TextView)findViewById(R.id.txtcgerrormsg);

        edtGroupName=(EditText)findViewById(R.id.edtcggroupname);
        edtPhone=(EditText)findViewById(R.id.edtcgphn);

        btnAddToGroup=(Button)findViewById(R.id.btncgadd);
        btnCreateGroup=(Button)findViewById(R.id.btncgcreate);

        lstGroup=(ListView)findViewById(R.id.lstcggrp);
        arrayAdapter=new GroupListAdapter(this,R.layout.single_groupname_layout, Constants.single_groupname_mode_member);
        lstGroup.setAdapter(arrayAdapter);
        arrayAdapter.notifyDataSetChanged();




        myphone= FirebaseAuth.getInstance().getCurrentUser().getPhoneNumber();


        myDatabase=FirebaseDatabase.getInstance();
        myRegReference=myDatabase.getReference("Registered");
        myGroupReference=myDatabase.getReference("Group");
        myNotificationReference=myDatabase.getReference("Notification");

        SharedPreferences mypreference=getApplicationContext().getSharedPreferences("phone.txt", MODE_PRIVATE);
        myName=mypreference.getString("name",null);
        Log.d("data prf",myName+"   ");

        myMemHashMap.put(myphone,myName);
        SingleGroupNameData myMemData=new SingleGroupNameData(myphone,myName,true);

        arrayAdapter.add(myMemData);

        btnAddToGroup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SingleGroupNameData MemData=new SingleGroupNameData(memberPhone,memberName,false);
                arrayAdapter.add(MemData);
                myMemHashMap.put(memberPhone,memberName);
                btnAddToGroup.setClickable(false);
            }
        });
        btnAddToGroup.setClickable(false);

        if(mode==10){
            for (ContactClass c:selectedContactList) {
                memberPhone=c.getPhone();
                if (memberPhone.length() < 10) {

                } else {
                    memberPhone = memberPhone.replace(" ", "");
                    memberPhone = memberPhone.replace("-", "");
                    memberPhone = memberPhone.replace("(", "");
                    memberPhone = memberPhone.replace(")", "");

                    if (memberPhone.contains("+91")) {

                    } else {
                        memberPhone = "+91" + memberPhone;
                    }

                    memberName=c.getName();
                    SingleGroupNameData MemData = new SingleGroupNameData(memberPhone, memberName, false);
                    arrayAdapter.add(MemData);
                    myMemHashMap.put(memberPhone, memberName);
                }

            }
        }


        edtPhone.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(s.length()<10){
                    txtErrorMsg.setVisibility(View.GONE);
                    btnAddToGroup.setClickable(false);
                }
                else if(s.length()==10){
                    String phn=edtPhone.getText().toString();
                    if(myMemHashMap.containsKey("+91" + phn)){
                        txtErrorMsg.setVisibility(View.VISIBLE);
                        txtErrorMsg.setText("already added to the List");
                    }else {
                        verifyPhone("+91" + phn);
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        handler=new Handler(Looper.getMainLooper()){
            @Override
            public void handleMessage(Message msg) {
                int i=msg.arg1;

                if(i==10){
                    // is register msg
                    boolean isRegisterd=(boolean)msg.obj;

                    if(isRegisterd){
                        btnAddToGroup.setClickable(true);
                        txtErrorMsg.setText(getString(R.string.Error_msg_If_True));
                    }else{
                        txtErrorMsg.setText(getString(R.string.Error_msg_If_False));

                    }
                    txtErrorMsg.setVisibility(View.VISIBLE);

                }





            }

        };


        lstGroup.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Toast.makeText(CreateGroupActivity.this, ""+position, Toast.LENGTH_SHORT).show();
                if(position!=0)
                {
                    final SingleGroupNameData removedata=arrayAdapter.getItem(position);

                    AlertDialog.Builder builder = new AlertDialog.Builder(CreateGroupActivity.this);
                    builder.setMessage(" do you want to remove ?")
                            .setCancelable(true)
                            .setTitle("Removing Participant")
                            .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                                public void onClick(final DialogInterface dialog, final int id) {
                                    arrayAdapter.remove(removedata);
                                    myMemHashMap.remove(removedata.getMemPhone());
                                }
                            })
                            .setNegativeButton("No", new DialogInterface.OnClickListener() {
                                public void onClick(final DialogInterface dialog, final int id) {

                                }
                            });
                    alertRemoveMember = builder.create();
                    alertRemoveMember.show();

                }

            }
        });



        btnCreateGroup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (isNetConnected) {
                    String groupname = edtGroupName.getText().toString();
                    String admin = myphone;

                    timeInMillis = System.currentTimeMillis();
                    timeinMillisString = Long.toString(timeInMillis);

                    String groupid = timeinMillisString + " " + myphone;

                    //all not to null check condition
                    HashMap<String, Object> hashMap = new HashMap<>();
                    hashMap.put("groupname", groupname);
                    hashMap.put("admin", admin);
                    hashMap.put("firstmsg", timeinMillisString);
                    //hashMap.put("lastmsg",timeinMillisString);
                    myGroupReference.child(groupid).setValue(hashMap);
                    myGroupReference.child(groupid).child("chat").child(timeinMillisString).child("1").child("created").child(admin).setValue(admin);
                    myGroupReference.child(groupid).child("lastmsg").setValue(timeinMillisString);
                    timeInMillis = System.currentTimeMillis();
                    timeinMillisString = Long.toString(timeInMillis);

                    myGroupReference.child(groupid).child("chat").child(timeinMillisString).child("1").child("admin").child(admin).setValue(admin);
                    myGroupReference.child(groupid).child("lastmsg").setValue(timeinMillisString);

                    for (int i = 0; i < arrayAdapter.getCount(); i++) {
                        SingleGroupNameData temp = arrayAdapter.getItem(i);
                        String strphn = temp.getMemPhone();
                        timeInMillis = System.currentTimeMillis();
                        timeinMillisString = Long.toString(timeInMillis);
                        HashMap<String, Object> memHashMap = new HashMap<>();
                        memHashMap.put("name", myMemHashMap.get(strphn));
                        memHashMap.put("time", timeinMillisString);
                        myGroupReference.child(groupid).child("members").child(strphn).setValue(memHashMap);
                        if (strphn.equals(admin)) {

                        } else {


                            myGroupReference.child(groupid).child("chat").child(timeinMillisString).child("1").child("added").child(strphn).setValue(admin);
                            myGroupReference.child(groupid).child("lastmsg").setValue(timeinMillisString);

                        }

                        HashMap<String, Object> temp1 = new HashMap<>();
                        temp1.put("groupid", groupid);
                        temp1.put("phone", admin);
                        myNotificationReference.child(strphn).child("notification").child(timeinMillisString).child("1").child("added").setValue(temp1);

                        HashMap<String, Object> group = new HashMap<>();
                        group.put("time", timeinMillisString);
                        HashMap<String, Object> subgroup = new HashMap<>();

                        HashMap<String, Object> temp4 = new HashMap<>();
                        temp4.put("status", "active");

                        subgroup.put("1", temp4);
                        group.put("status", subgroup);

                        myNotificationReference.child(strphn).child("groups").child(groupid).setValue(group);

                    }


                    Toast.makeText(CreateGroupActivity.this, "group is created", Toast.LENGTH_SHORT).show();
                    IntentToReg();
                }else {
                    Toast.makeText(CreateGroupActivity.this, "group is not created", Toast.LENGTH_SHORT).show();
                    Toast.makeText(CreateGroupActivity.this, "check your internet connection", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        });

    }



    public void IntentToReg(){
        try {
            Intent in = new Intent(CreateGroupActivity.this, RegisterActivity.class);
            in.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(in);
        }catch (Exception e){

        }
    }
    public void setActionBar(String heading) {

        ActionBar actionBar = getSupportActionBar();

        actionBar.setHomeButtonEnabled(true);
        actionBar.setDisplayHomeAsUpEnabled(true);

        actionBar.setTitle(heading);
        actionBar.show();

    }


    public void verifyPhone(final String phn){

        try{

            myRegReference.child(phn).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {

                    Log.d("data sn",dataSnapshot.toString());

                    if(dataSnapshot.hasChild("name")){

                        memberName= (String) dataSnapshot.child("name").getValue();
                        memberPhone=phn;
                        //myMemHashMap.put(memberPhone,memberName);
                        b=true;
                        Log.d("data","contain");

                    }else{
                        b=false;
                        Log.d("data","not contain"+phn);
                    }
                    Message isRegisteredmsg=handler.obtainMessage();
                    isRegisteredmsg.obj=b;
                    isRegisteredmsg.arg1=10;

                    handler.sendMessage(isRegisteredmsg);
                    myRegReference.removeEventListener(this);
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {

                }
            });

        }catch (Exception e){
            b=false;

            e.printStackTrace();
        }
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        isNetConnected=isConnected;
    }


    @Override
    protected void onResume() {
        super.onResume();
        isNetConnected=new myUtilityClass().isDataConnected(this);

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
    protected void onPause() {
        super.onPause();
        unregisterReceiver(myreceiver);
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch(item.getItemId()){
            case android.R.id.home:
                finish();
                break;
        }
        return super.onOptionsItemSelected(item);
    }



}