package com.example.injarapu.projectapp1;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.location.Location;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.provider.Settings;
import android.support.design.widget.Snackbar;
import android.support.v4.app.NotificationCompat;
import android.support.v4.content.LocalBroadcastManager;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.injarapu.projectapp1.services.MyLocationService;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;

import components.ChatViewAdapter;
import components.Constants;
import components.InternetReceiver;
import components.ListAdapter;
import components.LocalReceiver;
import components.SingleMsgData;
import components.single_msg_data;
import components.myUtilityClass;

public class GroupChatActivity extends AppCompatActivity implements InternetReceiver.ConnectivityReceiverListener, InternetReceiver.ProviderChangedListener, LocalReceiver.LocationChangedListener{
    ListView lstview;

    Context context;

   ChatViewAdapter arrAdapter;
    EditText edttext;
    long onlinetsLong;
    ImageButton btnsend;
    ValueEventListener statusEventListener;

    public static boolean isActivityRunning=false;

    FirebaseDatabase myphoneDatabase;
    DatabaseReference mygroupReference;
    DatabaseReference mygroupchatReference;
    DatabaseReference myNotificationReference;

    String MyPhoneNumber;
    String myFirstKey="";

    String Groupid;
    boolean GroupStatus;
    int count;
    String InActiveStatusTime="";
    String InActiveGroupName="";

    boolean isLocationAvailable=false;

    ChildEventListener myFirstchatEventListener,mychatEventListener;


    SharedPreferences mySwitchPreferences;
    SharedPreferences.Editor mySwitchPreferenceEditor;

    SharedPreferences myLastseenKeyPreferences;
    SharedPreferences.Editor myLastEditor;

    int size=0;
    String LastKey="";

    LinearLayout sendMsgLayout,cantSendMsgLayout;

    SharedPreferences myContactPreference;
    SharedPreferences.Editor myContactEditor;


    Snackbar snackbar;




    Location location;
    LocalReceiver receiver;
    LocationManager myLocationManager;

    AlertDialog alert;
    AlertDialog permissonAlert;
    AlertDialog closeAlert;


    InternetReceiver myreceiver;

    boolean b=false;
    String myLastKey="";
    boolean isDataConnected=false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_chat);
         Bundle b=getIntent().getExtras();
        Groupid=b.getString("groupid");
        GroupStatus=b.getBoolean("status");
        count=b.getInt("count");
        String gname=b.getString("groupname");
        setActionBar(gname);
        if(!GroupStatus){
            InActiveStatusTime=b.getString("inactivetime");
            InActiveGroupName=b.getString("inactivegroupname");
            setActionBar(InActiveGroupName);
        }

        sendMsgLayout=(LinearLayout)findViewById(R.id.sendmsglayout);
        cantSendMsgLayout=(LinearLayout)findViewById(R.id.cantsendlayout);

        myContactPreference=getSharedPreferences("contacts",MODE_PRIVATE);
        myContactEditor=myContactPreference.edit();

        snackbar=Snackbar.make(findViewById(R.id.groupchatlayout) , "No internet connection!",Snackbar.LENGTH_INDEFINITE);
        TextView t=(TextView) snackbar.getView().findViewById(android.support.design.R.id.snackbar_text);
        t.setTextColor(Color.YELLOW);

        context=this;
        lstview = (ListView) findViewById(R.id.gcmsgview);
        arrAdapter = new ChatViewAdapter(this, R.layout.singl_message_layout,myContactPreference);

        arrAdapter.notifyDataSetChanged();
        lstview.setAdapter(arrAdapter);
        btnsend = (ImageButton) findViewById(R.id.btngcsend);
        edttext = (EditText) findViewById(R.id.edgc);

        myphoneDatabase = FirebaseDatabase.getInstance();


        myLastseenKeyPreferences=getSharedPreferences("lastkeyseen",MODE_PRIVATE);


        edttext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });


        myLastEditor=myLastseenKeyPreferences.edit();


        mygroupReference = myphoneDatabase.getReference("Group");
        mygroupchatReference = myphoneDatabase.getReference("Group").child(Groupid).child("chat");
        myNotificationReference=myphoneDatabase.getReference("Notification");

        mygroupReference.keepSynced(true);
        MyPhoneNumber= FirebaseAuth.getInstance().getCurrentUser().getPhoneNumber();

        myLocationManager = (LocationManager) this.getSystemService(Context.LOCATION_SERVICE);


        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Your GPS seems to be disabled, do you want to enable it?")
                .setCancelable(false)
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    public void onClick(final DialogInterface dialog, final int id) {
                        startActivity(new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    public void onClick(final DialogInterface dialog, final int id) {

                    }
                });
        builder.create();
        alert = builder.create();


        permissonAlert = new AlertDialog.Builder(this).setTitle("Permission is denied")
                .setMessage("do you want to accept  ?")
                .setCancelable(false)
                .setPositiveButton("yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        goToSettings();
                    }
                })
                .setNegativeButton("NO", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        closeAlert.show();
                    }
                }).create();


        closeAlert = new AlertDialog.Builder(this).setTitle("EXIT")
                .setMessage("do you want to close the app ?")
                .setCancelable(false)
                .setPositiveButton("yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        finish();
                    }
                })
                .setNegativeButton("NO", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        permissonAlert.show();
                    }
                }).create();



        mygroupReference.child(Groupid).child("firstmsg").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                myFirstKey=(String) dataSnapshot.getValue();
                String s=Groupid;
                Toast.makeText(context, ""+myFirstKey, Toast.LENGTH_SHORT).show();
                Log.d("data fir",""+myFirstKey);
                getChat(0,"");
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });

        lstview.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Toast.makeText(GroupChatActivity.this, ""+position, Toast.LENGTH_SHORT).show();
                SingleMsgData m=arrAdapter.getItem(position);
                Log.d("data lst","listview click listenet.............."+m.getIsme()+".................."+m.getPhone());
           }
        });
        myNotificationReference.child(MyPhoneNumber).child("groups").child(Groupid).child("status").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                statusEventListener=this;
                for(DataSnapshot d:dataSnapshot.getChildren()){
                    String in=d.getKey();
                    if(in.equals("1")){
                        GroupStatus=Constants.group_status_Active;
                    }else {
                        GroupStatus=Constants.group_status_InActive;
                    }
                }

                if(GroupStatus== Constants.group_status_Active) {

                    sendMsgLayout.setVisibility(View.VISIBLE);
                    cantSendMsgLayout.setVisibility(View.GONE);

                } else {
                    sendMsgLayout.setVisibility(View.GONE);
                    cantSendMsgLayout.setVisibility(View.VISIBLE);

                }



            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });










        btnsend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if(isLocationAvailable && location!=null){

                    String msg = edttext.getText().toString();
                    edttext.setText("");
                    long timeInMillis = System.currentTimeMillis();
                    String timeinMillisString = Long.toString(timeInMillis);

                    onlinetsLong = timeInMillis;
                    SingleMsgData tempSingleMsgData = new SingleMsgData(MyPhoneNumber, msg, timeinMillisString, location.getLatitude()+"", location.getLongitude()+"",null);
                    tempSingleMsgData.setIsme(0);

                    arrAdapter.add(tempSingleMsgData);
                    arrAdapter.notifyDataSetChanged();

                    myLastEditor.putString(Groupid,timeinMillisString);
                    myLastEditor.commit();

                    Send_msg(tempSingleMsgData);


                }else {
                    Toast.makeText(GroupChatActivity.this, "location isnt available", Toast.LENGTH_SHORT).show();
                }




            }
        });

        lstview.setOnScrollListener(new AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {

            }

            @Override
            public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {

            }
        });



    }


    public void getChat(final int i,final String key){

        Log.d("sss","sss");

        if(i==0) {
            mygroupchatReference.orderByKey().limitToLast(count+1 ).addChildEventListener(new ChildEventListener() {
                @Override
                public void onChildAdded(DataSnapshot dataSnapshot, String s) {
                    myFirstchatEventListener=this;

                    Log.d("data msg","message from i==0 ......"+dataSnapshot.getKey());


                    if(size==0){
                        LastKey=dataSnapshot.getKey();
                        if(LastKey.equals(myFirstKey)){
                            b=true;
                            String action="new messages";
                            SingleMsgData msgData=new SingleMsgData(null,null,null,null,null,action);
                            msgData.setIsme(20);
                            arrAdapter.add(msgData);
                        }
                    }


                    size++;



                    DoOnChildAdded(dataSnapshot,s,i,0);

                    //Log.d("data size"," *** sizeeeee...1.."+size);
                    if(b && size==count && count!=0){
                        myLastEditor.putString(Groupid,dataSnapshot.getKey());
                        myLastEditor.commit();
                    }

                   /* if(size==count+1 && count!=0 && !b){
                        Log.d("..las","......................."+dataSnapshot.getKey());
                        myLastEditor.putString(Groupid,dataSnapshot.getKey());
                        myLastEditor.commit();
                    }*/

                    if(count!=0){
                        myLastEditor.putString(Groupid,dataSnapshot.getKey());
                        myLastEditor.commit();
                    }

                    if(count==0){

                    }else{
                        if(size==1 && !b){
                            String action="new messages";
                            SingleMsgData msgData=new SingleMsgData(null,null,null,null,null,action);
                            msgData.setIsme(20);
                            arrAdapter.add(msgData);
                        }
                    }


                    if(myFirstKey.equals(dataSnapshot.getKey())){
                        Log.d("data last"," *** *** ***........done 1");
                    }else {
                        //Toast.makeText(GroupChatActivity.this, ""+LastKey, Toast.LENGTH_SHORT).show();
                        if(size==count+1){
                            size=0;
                            Log.d("data last"," *** *** ***........go to 2");
                            getChat(1,LastKey);
                        }

                    }
                }

                @Override
                public void onChildChanged(DataSnapshot dataSnapshot, String s) {

                }

                @Override
                public void onChildRemoved(DataSnapshot dataSnapshot) {

                }

                @Override
                public void onChildMoved(DataSnapshot dataSnapshot, String s) {

                }

                @Override
                public void onCancelled(DatabaseError databaseError) {

                }
            });
        }else{
            Log.d("ttt","ttt");
            mygroupchatReference.orderByKey().endAt(key).limitToLast(20).addChildEventListener(new ChildEventListener() {
                @Override
                public void onChildAdded(DataSnapshot dataSnapshot, String s) {

                    Log.d("data msg","message from i==0 ......"+dataSnapshot.getKey());

                    if(size==0){
                       myLastKey=dataSnapshot.getKey();
                    }

                    Log.d("data size"," *** sizeeeee...2.."+size);
                    if(dataSnapshot.getKey().equals(LastKey)){

                    }else {
                        DoOnChildAdded(dataSnapshot, s, i, size);
                    }
                    size++;
                    if(myFirstKey.equals(myLastKey) && dataSnapshot.getKey().equals(LastKey)){
                        Log.d("data last"," *** *** ***........done 2");
                        mygroupchatReference.orderByKey().endAt(key).limitToLast(20).removeEventListener(this);
                    }else {
                       // Toast.makeText(GroupChatActivity.this, ""+LastKey, Toast.LENGTH_SHORT).show();
                        if(size==20){
                            size=0;
                            LastKey=myLastKey;
                            getChat(1,LastKey);
                            Log.d("dddd","dddd");
                        }

                    }





                }

                @Override
                public void onChildChanged(DataSnapshot dataSnapshot, String s) {

                }

                @Override
                public void onChildRemoved(DataSnapshot dataSnapshot) {

                }

                @Override
                public void onChildMoved(DataSnapshot dataSnapshot, String s) {

                }

                @Override
                public void onCancelled(DatabaseError databaseError) {

                }
            });
        }
    }


    public void DoOnChildAdded(DataSnapshot dataSnapshot,String s,int i,int size){
        Log.d("data chat","1.....****......."+dataSnapshot.toString());
        String time=dataSnapshot.getKey();
        String mode=null;
        String operation=null,operationTo=null,operationBy=null;
        for(DataSnapshot temp:dataSnapshot.getChildren()){
            mode=temp.getKey();
            Log.d("data chat",mode+"......................"+temp.toString());
            if (mode.equals("1")){
                for (DataSnapshot op:temp.getChildren()){
                    operation=op.getKey();
                    for(DataSnapshot user:op.getChildren()){
                        operationTo=user.getKey();
                        operationBy=(String)user.getValue();
                    }
                }
                String action=null;
                if(operation.equals("added"))
                {
                    action=operationTo+"is added by"+operationBy;
                }else if(operation.equals("created")){
                    action="Group is created by"+operationBy;
                }else if(operation.equals("admin")){
                    action="Group admin is "+operationBy;
                }else if(operation.equals("left")) {
                    action=operationBy+" left";
                }else if(operation.equals("removed")){
                    action=operationTo+" is removed by "+operationBy;
                }else if (operation.equals("changedadmin")){
                    action=operationTo+" is admin now";
                }else {
                    action="others";
                }
                Log.d("data act",""+action);
                SingleMsgData msgData=new SingleMsgData(null,null,null,null,null,action);
                msgData.setIsme(20);

                if(i==0) {
                    arrAdapter.add(msgData);
                }else{
                    arrAdapter.insert(msgData,size);
                }



            }else{
                for(DataSnapshot se:dataSnapshot.getChildren()){
                    for(DataSnapshot sender:se.getChildren()) {
                        String MsgPhone=sender.getKey();
                        String[] msg=new String[3];
                        int ij=0;

                        for(DataSnapshot msgds:sender.getChildren()){
                            msg[ij]=(String)msgds.getValue();
                            Log.d("data cht", "onChildAdded: "+msgds.toString());
                            ij++;
                        }
                        SingleMsgData msgdata = new SingleMsgData(MsgPhone, msg[2], time, msg[0], msg[1],null);
                        if (MyPhoneNumber.contains(MsgPhone)) {
                            msgdata.setIsme(0);
                        }else{
                            msgdata.setIsme(10);
                        }


                        if(onlinetsLong > Long.parseLong(time) ){
                            if(i==0) {
                                arrAdapter.add(msgdata);
                            }else{
                                arrAdapter.insert(msgdata,size);
                            }
                        }else {

                            if (MyPhoneNumber.contains(MsgPhone)) {

                            } else {
                                long timeInMillis = System.currentTimeMillis();
                                String timeinMillisString = Long.toString(timeInMillis);
                                String t=new myUtilityClass().getTimeInFormatWithMillis(Long.parseLong(msgdata.getTime()));
                                String d=arrAdapter.getTimedelay(Long.parseLong(msgdata.getTime()),timeInMillis);
                                msgdata.setMsg(msgdata.getMsg()+"\ntime delay:"+d);
                                msgdata.setTime(timeinMillisString);
                                if(i==0) {
                                    arrAdapter.add(msgdata);
                                }else{

                                    arrAdapter.insert(msgdata,size);
                                }

                            }

                        }



                    }


                }



            }
        }


    }

    @Override
    public void onBackPressed() {

        Intent resultIntent=new Intent();
        resultIntent.putExtra("groupid",Groupid);
        setResult(RESULT_OK,resultIntent);
        super.onBackPressed();
    }

    public void Send_msg(SingleMsgData tempSingleMsgData) {
        long timeInMillis = System.currentTimeMillis();
        String timeinMillisString = Long.toString(timeInMillis);
        HashMap<String,String> msgHashMap=new HashMap<>();
        msgHashMap.put("message",tempSingleMsgData.getMsg());
        msgHashMap.put("latitude",tempSingleMsgData.getLat());
        msgHashMap.put("longitude",tempSingleMsgData.getLon());
        mygroupchatReference.child(timeinMillisString).child("2").child(MyPhoneNumber).setValue(msgHashMap);
        mygroupReference.child(Groupid).child("lastmsg").setValue(timeinMillisString);

        myLastEditor.putString(Groupid,timeinMillisString);
        myLastEditor.commit();
    }


    public void check(){
        boolean b=new myUtilityClass().isServiceRunning(this);
        boolean isproviderEnabled=myLocationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        isDataConnected=new myUtilityClass().isDataConnected(this);


        if(isDataConnected){

            if(!isproviderEnabled){
                alert.show();
            }else {
                if (alert.isShowing()){
                    alert.cancel();
                }
            }


        }else{
            snackbar.setText("No internet connection!");
            snackbar.setDuration(Snackbar.LENGTH_INDEFINITE);
            snackbar.show();
        }

        if( isproviderEnabled && isDataConnected)
        {
            btnsend.setClickable(true);
            if(!b){
                startService();
                snackbar.setText("Getting your location..");
                snackbar.setDuration(Snackbar.LENGTH_INDEFINITE);
                snackbar.show();
            }
        }else{
            if(b){
                stopService();
            }

            btnsend.setClickable(false);

        }
    }
    public void startService(){

        Intent i = new Intent(GroupChatActivity.this, MyLocationService.class);
        startService(i);
        Log.d("data","service started");

    }

    public void stopService(){
        Intent i=new Intent(GroupChatActivity.this, MyLocationService.class);
        stopService(i);
        Log.d("data","service stopped");
    }

    @Override
    protected void onResume() {
        super.onResume();
        isActivityRunning=true;
        long timeInMillis = System.currentTimeMillis();
        onlinetsLong=timeInMillis;
        ProjectApp1.activityNumber=2;

        myreceiver=new InternetReceiver();
        IntentFilter filter=new IntentFilter();
        filter.addAction("android.net.conn.CONNECTIVITY_CHANGE");
        filter.addAction("android.location.PROVIDERS_CHANGED");


        myreceiver.setConnectivityReceiverListener(this);

        myreceiver.setProviderChangedListener(this);
        this.registerReceiver(myreceiver,filter);
        check();

        receiver = new LocalReceiver();
        IntentFilter intentFilter = new IntentFilter(
                Constants.Location_Service_Broadcast_Action);
        LocalReceiver.setLocationChangedListener(this);
        LocalBroadcastManager.getInstance(this).registerReceiver(receiver, intentFilter);
    }



    @Override
    protected void onPause() {
        super.onPause();
        isActivityRunning=false;
        unregisterReceiver(myreceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(receiver);
    }
    private void goToSettings() {
        Intent myAppSettings = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName()));


        myAppSettings.addCategory(Intent.CATEGORY_DEFAULT);
        myAppSettings.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivityForResult(myAppSettings, 12);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if(statusEventListener!=null){
            myNotificationReference.child(MyPhoneNumber).child("groups").child(Groupid).child("status").removeEventListener(statusEventListener);
        }
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        check();
    }

    @Override
    public void onProviderChanged() {
        check();
    }
    public void IntentToMaps(){
        Intent in=new Intent(GroupChatActivity.this,GroupMapsActivity.class);
        in.putExtra("groupid",Groupid);
        in.putExtra("status",GroupStatus);
        if(GroupStatus==Constants.group_status_InActive){
            in.putExtra("inactivetime",InActiveStatusTime);
            in.putExtra("inactivegroupname",InActiveGroupName);
        }
        startActivity(in);
    }

    public void IntentToInfo(){

        Intent in=new Intent(GroupChatActivity.this,Group_Info_Activity.class);
        in.putExtra("groupid",Groupid);
        in.putExtra("status",GroupStatus);
        if(GroupStatus==Constants.group_status_InActive){
            in.putExtra("inactivetime",InActiveStatusTime);
            in.putExtra("inactivegroupname",InActiveGroupName);
        }
        startActivity(in);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater=getMenuInflater();
        inflater.inflate(R.menu.mychatmenu,menu);
        return super.onCreateOptionsMenu(menu);
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        switch (item.getItemId()){
            case R.id.mnuinfo:
                IntentToInfo();
                break;

            case R.id.mnuchatmaps:
                IntentToMaps();
                break;

            case android.R.id.home:
                Intent resultIntent=new Intent();
                resultIntent.putExtra("groupid",Groupid);
                setResult(RESULT_OK,resultIntent);
                finish();
                break;


        }


        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onLocationChanged(Location location) {
        this.location=location;
        Log.d("dddd","on  loca change  ........in chat");
        isLocationAvailable=true;
        btnsend.setClickable(true);
        if(snackbar.isShown()&& isDataConnected){
            snackbar.dismiss();
        }
    }

    public void setActionBar(String heading) {

        ActionBar actionBar = getSupportActionBar();

        actionBar.setHomeButtonEnabled(true);
        actionBar.setDisplayHomeAsUpEnabled(true);

        actionBar.setTitle(heading);
        actionBar.show();

    }
}