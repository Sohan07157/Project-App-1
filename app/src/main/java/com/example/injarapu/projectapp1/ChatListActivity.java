package com.example.injarapu.projectapp1;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.provider.Settings;
import android.support.design.widget.Snackbar;
import android.support.v4.content.LocalBroadcastManager;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v4.app.NotificationCompat;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import components.Constants;
import components.GroupListAdapter;
import components.InternetReceiver;
import components.LocalReceiver;
import components.SingleGroupNameData;
import components.myUtilityClass;

public class ChatListActivity extends AppCompatActivity implements InternetReceiver.ConnectivityReceiverListener, InternetReceiver.ProviderChangedListener{

    ImageButton btnCreateNewGroup;

    public static int totalnewMsgs,totalnewGroups;
    public static String IntendedGroupid;


    String NotificationString,MessageString;

    FirebaseDatabase myDatabase;
    DatabaseReference myRegReference;
    DatabaseReference myGroupReference;
    DatabaseReference myNotificationReference;
    DatabaseReference mygroupChatReference;

    String myphone;

    ListView lstView;
    GroupListAdapter arrayAdapter;

    HashMap<String,SingleGroupNameData> mygroupidHashMap;

    HashMap<String,SingleGroupNameData> myNotificationHasmap;

    HashMap<String,SingleGroupNameData> myNotiHashMap;

    HashMap<String,Object> myInactiveHashMap;

    public static boolean isChatListActivityRunning;


    LocationManager myLocationManager;



    SharedPreferences mySwitchPreferences;
    SharedPreferences.Editor mySwitchPreferenceEditor;

    SharedPreferences myFirstKeyPreference,myLastseenKeyPreferences,myCountPreference;
    SharedPreferences.Editor myFirstEditor,myLastEditor,mycountEditor;

    ChildEventListener myNotificationListener;

    HashMap<String,ChildEventListener> mygrouplistenerHash,myGroupListener;
    HashMap<String,ValueEventListener> grplastlistenerHash,grpNamelistenerHash;


    InternetReceiver myreceiver;
    Snackbar snackbar;
    boolean isDataConnected;

    int oldtotalmsgs=0;
    int oldtotalgroups=0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_list);
        Bundle b=getIntent().getExtras();
        int value=b.getInt("value");

        setActionBar("chat");

        mygroupidHashMap=new HashMap<>();
        myInactiveHashMap=new HashMap<>();
        myNotificationHasmap=new HashMap<>();
        myNotiHashMap=new HashMap<>();

        mygrouplistenerHash=new HashMap<>();
        myGroupListener=new HashMap<>();
        grplastlistenerHash=new HashMap<>();
        grpNamelistenerHash=new HashMap<>();

        lstView=(ListView)findViewById(R.id.lstclchat);
        arrayAdapter= new GroupListAdapter(this,R.layout.single_groupname_layout, Constants.single_groupname_mode_group);


        lstView.setAdapter(arrayAdapter);
        arrayAdapter.notifyDataSetChanged();

        myDatabase=FirebaseDatabase.getInstance();
        myRegReference=myDatabase.getReference("Registered");
        myGroupReference=myDatabase.getReference("Group");
        myNotificationReference=myDatabase.getReference("Notification");


        myphone= FirebaseAuth.getInstance().getCurrentUser().getPhoneNumber();


        myLocationManager = (LocationManager) this.getSystemService(Context.LOCATION_SERVICE);

        mySwitchPreferences=getSharedPreferences("switchpreference",MODE_PRIVATE);
        mySwitchPreferenceEditor=mySwitchPreferences.edit();

        //myFirstKeyPreference=getSharedPreferences("firstkey",MODE_PRIVATE);
        myLastseenKeyPreferences=getSharedPreferences("lastkeyseen",MODE_PRIVATE);
        //myCountPreference=getSharedPreferences("countno",MODE_PRIVATE);

        //myFirstEditor=myFirstKeyPreference.edit();
        myLastEditor=myLastseenKeyPreferences.edit();
        //mycountEditor=myCountPreference.edit();

        if(mySwitchPreferences.contains("isswitchedon")){

        }else {
            mySwitchPreferenceEditor.putString("isswitchedon","no");
            mySwitchPreferenceEditor.commit();
        }

        String preferencevalue=mySwitchPreferences.getString("isswitchedon","def");
        if(preferencevalue.equals("yes")){
            MyLocationService.ismonitoringon=true;
        }else {
            MyLocationService.ismonitoringon=false;
        }

        if(value==0){

        }else{

        }

        btnCreateNewGroup=(ImageButton)findViewById(R.id.btnclnewgrp);
        btnCreateNewGroup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startNewGroup();
            }
        });

        snackbar=Snackbar.make(findViewById(R.id.chatlistlayout) , "No internet connection!",Snackbar.LENGTH_INDEFINITE);
        TextView t=(TextView) snackbar.getView().findViewById(android.support.design.R.id.snackbar_text);
        t.setTextColor(Color.YELLOW);




        myNotificationReference.child(myphone).child("groups").addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(DataSnapshot dataSnapshot, String s) {

                myNotificationListener=this;
                Log.d("data", "onChildAdded: "+dataSnapshot.toString());

                String groupid=(String)dataSnapshot.getKey();


                Log.d("n",groupid);




                String time=(String)dataSnapshot.child("time").getValue();
                boolean status=false;
                String InactiveTime="";
                String InActiveGroupName="";
                for(DataSnapshot temp:dataSnapshot.child("status").getChildren()){
                    String status1=temp.getKey();
                    if(status1.equals("1")){
                        status=true;
                    }else{
                        status=false;
                        InactiveTime=(String) temp.child("time").getValue();
                        InActiveGroupName=(String)temp.child("groupname").getValue();

                        myInactiveHashMap.put(groupid,InactiveTime);
                    }
                }

                if(status==Constants.group_status_Active){
                    addToList(groupid);
                }else {
                    SingleGroupNameData tempdata=new SingleGroupNameData(InActiveGroupName,InactiveTime,groupid,Constants.group_status_InActive);
                    tempdata.setInactiveStatusTime(InactiveTime);
                    tempdata.setCount(-1);
                    arrayAdapter.add(tempdata);
                    if(myNotiHashMap.containsKey(groupid)){

                    }else {
                        Noti(groupid);
                        myNotiHashMap.put(groupid,tempdata);

                    }
                    //myLastmsgTimeEditor.putString(tempdata.getGroupid(),InactiveTime);


                }



                if(status){
                    addListenForMessages(groupid);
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




        lstView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent in=new Intent(ChatListActivity.this,GroupChatActivity.class);
                SingleGroupNameData tempdata=arrayAdapter.getItem(position);
                in.putExtra("groupid",tempdata.getGroupid());
                in.putExtra("count",tempdata.getCount());
                in.putExtra("groupname",tempdata.getGroupName());

                arrayAdapter.getItem(position).setCount(0);
                arrayAdapter.notifyDataSetChanged();

                boolean b=tempdata.isStatus();
                in.putExtra("status",b);

                if(!b){
                    in.putExtra("inactivetime",tempdata.getInactiveStatusTime());
                    in.putExtra("inactivegroupname",tempdata.getGroupName());
                }
                IntendedGroupid=tempdata.getGroupid();
                startActivityForResult(in,Constants.Request_code_ChatList_to_GroupChat);
            }
        });



    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode){
            case Constants.Request_code_ChatList_to_GroupChat:
                if(resultCode== Activity.RESULT_OK){
                    Toast.makeText(this, "result ok", Toast.LENGTH_SHORT).show();
                    String gid=data.getStringExtra("groupid");
                    SingleGroupNameData changeddata = mygroupidHashMap.get(gid);
                    int prevposition=arrayAdapter.getPosition(changeddata);
                    Log.d("data","11"+arrayAdapter.getItem(prevposition).getCount());
                    arrayAdapter.getItem(prevposition).setCount(0);
                    Log.d("data","22"+arrayAdapter.getItem(prevposition).getCount());
                    changeddata.setCount(0);
                    myNotificationHasmap.remove(gid);
                    arrayAdapter.notifyDataSetChanged();
                }
                break;
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        MenuInflater inflater=getMenuInflater();
        inflater.inflate(R.menu.chatlistmenu,menu);

        return super.onCreateOptionsMenu(menu);
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()){
            case R.id.mnunewgroup:
                startNewGroup();
                break;
            case R.id.mnusettings:
                GoToSettings();
                break;
            case R.id.mnucontacts:
                GoToContacts();
                break;
            case android.R.id.home:
                finish();
                break;
            default :
                break;
        }
        return super.onOptionsItemSelected(item);
    }

    public void GoToContacts(){
        Intent in=new Intent(ChatListActivity.this,ContactsActivity.class);
        startActivity(in);
    }
    public void GoToSettings(){
        Intent in=new Intent(ChatListActivity.this,SettingsActivity.class);
        startActivity(in);
    }

    public void startNewGroup(){

        if(isDataConnected) {
            //Intent i=new Intent(ChatListActivity.this,CreateGroupActivity.class);
            Intent i = new Intent(ChatListActivity.this, AddMembersActivity.class);
            i.putExtra("addmode", 0);
            startActivity(i);
        }
    }

    public void addListenForMessages(String groupid){

    }


    public void Noti(final String groupid){
        String lk="";
        int i=0;

        if(myLastseenKeyPreferences.contains(groupid)) {
        }else {
            myLastEditor.putString(groupid,"");
            myLastEditor.commit();
        }
        lk = myLastseenKeyPreferences.getString(groupid, "");

        myGroupReference.child(groupid).child("chat").orderByKey().startAt(lk).addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(DataSnapshot dataSnapshot, String s) {


                myGroupListener.put(groupid,this);

                SingleGroupNameData changeddata = mygroupidHashMap.get(groupid);
                int prevposition=arrayAdapter.getPosition(changeddata);
                if(prevposition >=0) {
                    arrayAdapter.getItem(prevposition).IncrementCount();

                    arrayAdapter.notifyDataSetChanged();

                    SendNotificationToUI();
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
    public void SendNotificationToUI(){

        if(!isChatListActivityRunning){

            Intent intent = new Intent(this, RegisterActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

            PendingIntent   pendingIntent = PendingIntent.getActivity(this, 0, intent, 0);

            int totalgroup=0;
            int totalmsgs=0;

            int a[]=arrayAdapter.getTotalmsgCount();
            totalmsgs=a[0];
            totalgroup=a[1];

            NotificationCompat.Builder mBuilder =
                    new NotificationCompat.Builder(this)
                            .setSmallIcon(R.drawable.safe)
                            .setContentTitle("New messages")
                            .setContentIntent(pendingIntent)
                            .setContentText(totalmsgs+"new messages from"+totalgroup+" groups")
                            .setAutoCancel(true)
                            .setDefaults(Notification.DEFAULT_LIGHTS | Notification.DEFAULT_SOUND);
            NotificationManager mNotificationManager =

                    (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

            if(totalmsgs==0){

            }else {
                mNotificationManager.notify(001, mBuilder.build());
            }

            Log.d("log...","send to ui....."+oldtotalgroups+"...."+oldtotalmsgs+"...."+totalgroup+"...."+totalmsgs);
            oldtotalmsgs=totalmsgs;
            oldtotalgroups=totalgroup;


        }

    }

    public void addToList(final String groupid){
        Log.d("data","add to list:");

        myGroupReference.child(groupid).child("lastmsg").addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {

                    grplastlistenerHash.put(groupid,this);

                    String time=(String) dataSnapshot.getValue();

                    if(mygroupidHashMap.containsKey(groupid)) {

                        ListenForOneTime(groupid,time,1);


                    }else {
                        if(time!=null) {
                            ListenForOneTime(groupid, time, 0);
                        }
                    }

                }

                @Override
                public void onCancelled(DatabaseError databaseError) {

                }
            });



    }

    public void ListenForOneTime(final String groupid,final String time,final int i) {
        myGroupReference.child(groupid).child("groupname").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                String name=(String)dataSnapshot.getValue();
                if(i==0){

                    grpNamelistenerHash.put(groupid,this);

                    SingleGroupNameData tempdata=new SingleGroupNameData(name,time,groupid,Constants.group_status_Active);
                    tempdata.setCount(-1);
                    if(mygroupidHashMap.containsKey(groupid)){
                        int n=arrayAdapter.getPosition(mygroupidHashMap.get(groupid));
                        arrayAdapter.getItem(n).setGroupName(name);
                        mygroupidHashMap.get(groupid).setGroupName(name);
                    }else {

                        mygroupidHashMap.put(groupid,tempdata);
                        arrayAdapter.insert(tempdata,0);

                    }



                    if(myNotiHashMap.containsKey(groupid)){

                    }else {
                        Noti(groupid);
                        myNotiHashMap.put(groupid,tempdata);

                    }
                    if(arrayAdapter.getCount()>=2) {
                        sortList();
                    }
                }else{
                    SingleGroupNameData changeddata = mygroupidHashMap.get(groupid);
                    int prevposition=arrayAdapter.getPosition(changeddata);
                    SingleGroupNameData chdata=arrayAdapter.getItem(prevposition);
                    arrayAdapter.remove(chdata);
                    chdata.setLastTime(time);
                    //chdata.IncrementCount();
                    chdata.setGroupName(name);
                    if(myNotificationHasmap.containsKey(groupid)){
                       myNotificationHasmap.remove(groupid);
                    }
                    myNotificationHasmap.put(groupid,chdata);
                    //NotifyUser();
                    arrayAdapter.insert(chdata,0);
                    if(myNotiHashMap.containsKey(groupid)){

                    }else {
                        Noti(groupid);
                        myNotiHashMap.put(groupid,chdata);

                    }
                    mygroupidHashMap.put(groupid,chdata);
                }
                //myGroupReference.child(groupid).child("groupname").removeEventListener(this);

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
    }




    public void sortList(){
        arrayAdapter.sort(new Comparator<SingleGroupNameData>() {
            @Override
            public int compare(SingleGroupNameData o1, SingleGroupNameData o2) {
                return  o2.getLastTime().compareTo(o1.getLastTime());
            }
        });
    }






    public void check(){
        boolean b=new myUtilityClass().isServiceRunning(this);
        boolean isproviderEnabled=myLocationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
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
        if( isproviderEnabled && isDataConnected)
        {
            if(!b){
                startService();
            }
        }else{
            if(b){
                stopService();
            }

            if(!isDataConnected){

            }

        }
    }
    public void startService(){

            Intent i = new Intent(ChatListActivity.this, MyLocationService.class);
            startService(i);
            Log.d("data","service started");

    }

    public void stopService(){
        Intent i=new Intent(ChatListActivity.this, MyLocationService.class);
        stopService(i);
        Log.d("data","service stopped");
    }

    @Override
    protected void onResume() {
        super.onResume();
        ProjectApp1.activityNumber=1;
        isChatListActivityRunning=true;

        myreceiver=new InternetReceiver();
        IntentFilter filter=new IntentFilter();
        filter.addAction("android.net.conn.CONNECTIVITY_CHANGE");
        filter.addAction("android.location.PROVIDERS_CHANGED");


        myreceiver.setConnectivityReceiverListener(this);

        myreceiver.setProviderChangedListener(this);
        this.registerReceiver(myreceiver,filter);
        check();
    }

    @Override
    protected void onPause() {
        super.onPause();
        isChatListActivityRunning=false;
        unregisterReceiver(myreceiver);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (myNotificationListener != null) {
                myNotificationReference.child(myphone).child("groups").removeEventListener(myNotificationListener);
            }
            for (Map.Entry<String, ChildEventListener> e : myGroupListener.entrySet()) {
                if (e.getValue() != null)
                    myGroupReference.child(e.getKey()).child("chat").removeEventListener(e.getValue());
            }
            for (Map.Entry<String, ValueEventListener> e : grplastlistenerHash.entrySet()) {
                if (e.getValue() != null)
                    myGroupReference.child(e.getKey()).child("lastmsg").removeEventListener(e.getValue());
            }
            for (Map.Entry<String, ValueEventListener> e : grpNamelistenerHash.entrySet()) {
                if (e.getValue() != null) {
                    myGroupReference.child(e.getKey()).child("groupname").removeEventListener(e.getValue());
                }
            }
            if (!MyLocationService.ismonitoringon) {
                stopService();
            }
        }catch (Exception e){
            e.printStackTrace();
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
    public void setActionBar(String heading) {

        ActionBar actionBar = getSupportActionBar();
        actionBar.setTitle(heading);
        actionBar.show();

    }
}