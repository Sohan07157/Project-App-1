package com.example.injarapu.projectapp1;

import android.*;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.ActivityManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.design.widget.Snackbar;
import android.support.v4.app.ActivityCompat;
import android.support.v4.app.NotificationCompat;
import android.support.v4.content.LocalBroadcastManager;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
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
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;

import components.*;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

public class ChatActivity extends AppCompatActivity implements InternetReceiver.ConnectivityReceiverListener, InternetReceiver.ProviderChangedListener, LocalReceiver.LocationChangedListener {

    LocationManager myLocationManager;
    Snackbar snackbar;

    AlertDialog alert;
    AlertDialog permissonAlert;
    AlertDialog closeAlert;
    DatabaseReference myMapReference;
    FirebaseDatabase mymapDatabase;

    boolean isnetConnected;
    boolean isProviderEnabled;

    public static boolean isActivityRunning=false;
    public static boolean isActivityFinished=true;
    static final int MyGpsFineLocationRequestCode = 123;

    final long time = 10;
    final float distance = 10;

    Location location;
    LocalReceiver receiver;


    FirebaseDatabase myphoneDatabase;
    DatabaseReference mygroupReference;


    ListView lstview;

    ArrayAdapter arrAdapter;

    SharedPreferences myPreferences;
    SharedPreferences.Editor myEditor;


    String MyPhoneNumber;

    Context context;

    String phone;
    boolean isServiceRunning;

    EditText edttext;
    long onlinetsLong;
    ImageButton btnsend;



    @SuppressLint("ResourceAsColor")
    @Override
    protected void onCreate(final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        this.context=this;

        myphoneDatabase = FirebaseDatabase.getInstance();

        mygroupReference = myphoneDatabase.getReference("groupchat");

         mygroupReference.keepSynced(true);

      MyPhoneNumber=FirebaseAuth.getInstance().getCurrentUser().getPhoneNumber();


        mymapDatabase = FirebaseDatabase.getInstance();

        myMapReference = mymapDatabase.getReference("maps");
        myMapReference.keepSynced(true);
        lstview = (ListView) findViewById(R.id.msgview);
        arrAdapter = new ListAdapter(this, R.layout.singl_message_layout);

        arrAdapter.notifyDataSetChanged();
        lstview.setAdapter(arrAdapter);
        btnsend = (ImageButton) findViewById(R.id.btnsend);
        edttext = (EditText) findViewById(R.id.ed);


        myPreferences = getApplicationContext().getSharedPreferences("phone.txt", MODE_PRIVATE);
        myEditor =myPreferences.edit();

        phone = myPreferences.getString("phone", null);

        phone=MyPhoneNumber;
        Toast.makeText(this, ""+phone, Toast.LENGTH_SHORT).show();




        myLocationManager = (LocationManager) this.getSystemService(Context.LOCATION_SERVICE);

        snackbar = Snackbar
                .make(findViewById(R.id.btnsend), "hello there", Snackbar.LENGTH_LONG);
        //snackbar.setDuration(Snackbar.LENGTH_INDEFINITE);




        View sbView = snackbar.getView();
        TextView textView = (TextView) sbView.findViewById(android.support.design.R.id.snackbar_text);
        textView.setTextColor(R.color.colorAccent);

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
                        finish();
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





        mygroupReference.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(DataSnapshot dataSnapshot, String s) {




                String num[] = new String[3];

                int i = 0;
                String msgphone = null;
                String time = null;
                for (DataSnapshot temp : dataSnapshot.getChildren()) {


                    if (i == 0) {
                        msgphone = temp.getKey();
                        time = dataSnapshot.getKey();
                    }
                    num[i] = temp.getValue().toString();
                    i++;


                }

              //Toast.makeText(ChatActivity.this, msgphone + "\n" + num[0] + "\n" + num[1] + "\n" + num[2] + "\n" + time, Toast.LENGTH_SHORT).show();

                single_msg_data msgdata = new single_msg_data(msgphone, num[0], time, num[1], num[2]);
                if (phone.contains(msgphone)) {
                    msgdata.setIsme(true);
                }else{
                    msgdata.setIsme(false);
                }


             /*   Log.d("data num",num[0]);
                //
                if(true){
                    //check for is running activity
                    //send notification.....
                }*/

                if(onlinetsLong > Long.parseLong(time) ){
                        arrAdapter.add(msgdata);

                    }else {

                        if (phone.contains(msgphone)) {

                        } else {
                            long timeInMillis = System.currentTimeMillis();
                            String timeinMillisString = Long.toString(timeInMillis);
                            String t=getTimeInFormat(Long.parseLong(msgdata.getTime()));

                            msgdata.setMsg(msgdata.getMsg()+"\n"+t);
                            msgdata.setTime(timeinMillisString);
                            arrAdapter.add(msgdata);

                            if (!isActivityRunning){
                                Intent intent = new Intent(context,ChatActivity.class);
                                //intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_ONE_SHOT);

                                NotificationCompat.Builder mBuilder =
                                        new NotificationCompat.Builder(context)
                                                .setSmallIcon(R.drawable.vanet_icon)
                                                .setContentTitle("New messages")
                                                .setContentIntent(pendingIntent)
                                                .setContentText(""+msgdata.getMsg())
                                                .setAutoCancel(true)
                                        .setDefaults(Notification.DEFAULT_LIGHTS | Notification.DEFAULT_SOUND);
                                NotificationManager mNotificationManager =

                                        (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

                                        mNotificationManager.notify(001, mBuilder.build());
                            }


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


        btnsend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isnetConnected && isServiceRunning) {
                    try {
                        Toast.makeText(ChatActivity.this, "button clicked", Toast.LENGTH_SHORT).show();

                        String msg = edttext.getText().toString();
                        edttext.setText("");
                        long timeInMillis = System.currentTimeMillis();
                        String timeinMillisString = Long.toString(timeInMillis);

                        onlinetsLong = timeInMillis;

                        single_msg_data tempSingle_msg_data = new single_msg_data(phone, msg, timeinMillisString, String.valueOf(location.getLatitude()), String.valueOf(location.getLongitude()));
                        tempSingle_msg_data.setIsme(true);

                        arrAdapter.add(tempSingle_msg_data);


                        Send_msg(tempSingle_msg_data);


                    }catch (Exception e){
                        Toast.makeText(ChatActivity.this, "cant send message or Location isnt available", Toast.LENGTH_SHORT).show();
                       //Log.e("exception",e.toString());
                        e.printStackTrace();

                        if(!isServiceRunning && !isnetConnected){
                            Log.d("data send",isServiceRunning+"=service     net="+isnetConnected);
                        }else{
                            if(!isnetConnected){
                                Log.d("data send","net notavailable");
                            }else{
                                Log.d("data send","service notavailable");
                            }
                        }
                    }
                }


            }
        });


    }


    public void Send_msg(single_msg_data tempSingle_msg_data) {
          mygroupReference.child(tempSingle_msg_data.getTime()).child(tempSingle_msg_data.getPhone()).setValue(tempSingle_msg_data.getMsg()+"\n"+tempSingle_msg_data.getLat()+"\n"+tempSingle_msg_data.getLon());
         /*mygroupReference.child(tempSingle_msg_data.getTime()).child("Lat").setValue(tempSingle_msg_data.getLat());
         mygroupReference.child(tempSingle_msg_data.getTime()).child("Long").setValue(tempSingle_msg_data.getLon());*/

        /* mydemo m=new mydemo(sm.getPhone(),sm.getMsg(),sm.getLat(),sm.getLon());
         mygroupReference.child(sm.getTime()).setValue(m);*/

    }



    public static String getTimeInFormat(long timeInMillis)
    {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTimeInMillis(timeInMillis);
        SimpleDateFormat dateFormat = new SimpleDateFormat(
                "dd/MM/yyyy hh:mm:ss.SSS");
        String ts = dateFormat.format(cal1.getTime()).toString();
        return ts;
    }

    public void Restart() {

        Intent i = new Intent(ChatActivity.this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(i);

    }


    public void Logout() {
        SharedPreferences myPreferences;
        SharedPreferences.Editor myEditor;
        myPreferences = getApplicationContext().getSharedPreferences("phone.txt", MODE_PRIVATE);
        myEditor = myPreferences.edit();

        myEditor.remove("phone");
        myEditor.remove("name");
        myEditor.commit();

        Restart();
    }


    private void goToSettings() {
        Intent myAppSettings = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName()));


        myAppSettings.addCategory(Intent.CATEGORY_DEFAULT);
        myAppSettings.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivityForResult(myAppSettings, 12);
    }


    @Override
    protected void onResume() {
        super.onResume();
        isActivityRunning=true;
        isActivityFinished=false;
        InternetReceiver.setConnectivityReceiverListener(this);

        InternetReceiver.setProviderChangedListener(this);
        LocalReceiver.setLocationChangedListener(this);
        checkProvider();
        InternetReceiver.isConnected(this);


        long timeInMillis = System.currentTimeMillis();
        Toast.makeText(this, ""+getTimeInFormat(timeInMillis), Toast.LENGTH_SHORT).show();
        onlinetsLong=timeInMillis;
        receiver=new LocalReceiver();
        IntentFilter intentFilter = new IntentFilter(
                Constants.Location_Service_Broadcast_Action);
        LocalBroadcastManager.getInstance(this).registerReceiver(receiver,intentFilter);


    }

    @Override
    protected void onPause() {
        super.onPause();
        isActivityRunning=false;
        LocalBroadcastManager.getInstance(this).unregisterReceiver(receiver);
    }
    public void startService(){
        if(isnetConnected && isProviderEnabled) {
            Intent i = new Intent(ChatActivity.this, MyLocationService.class);

            startService(i);
            Log.d("data","service started..............");
        }
    }

    public void stopService(){
        Intent i=new Intent(ChatActivity.this, MyLocationService.class);
        stopService(i);
        Log.d("data","service stopped..............");
    }

    private boolean isServiceRunning() {
        ActivityManager manager = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)){
            //Toast.makeText(this, ""+service.service.getClassName(), Toast.LENGTH_SHORT).show();

            if(service.service.getClassName().equals("com.example.injarapu.projectapp1.services.MyLocationService"))
            {
                Toast.makeText(this, ""+service.service.getClassName(), Toast.LENGTH_SHORT).show();
                return  true;
            }
        }
        return false;
    }

    public void checkProvider(){
        isServiceRunning=isServiceRunning();
        Log.d("data serviec","is()1   "+isServiceRunning);
        if(myLocationManager.isProviderEnabled(LocationManager.GPS_PROVIDER))
        {
            Log.d("data serviec","is()2   "+isServiceRunning);
            if(alert.isShowing()){
                alert.cancel();
            }
            isProviderEnabled=true;

            if(!isServiceRunning && isnetConnected){
                Log.d("data serviec","is()3   "+isServiceRunning);
                startService();
            }
        }else{

            isProviderEnabled=false;
            alert.show();
            if(isServiceRunning){
                stopService();
            }

        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        isActivityFinished=true;
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {

        if(isConnected){
            snackbar.setText("connected");
            snackbar.setDuration(Snackbar.LENGTH_SHORT);
            snackbar.show();

        }else {
            snackbar.setText("no internet connection");
            snackbar.setDuration(Snackbar.LENGTH_INDEFINITE);
            snackbar.show();
        }
        isnetConnected=isConnected;
    }

    @Override
    public void onProviderChanged() {
        checkProvider();
    }

    @Override
    public void onLocationChanged(Location location) {
        this.location=location;
    }
}
