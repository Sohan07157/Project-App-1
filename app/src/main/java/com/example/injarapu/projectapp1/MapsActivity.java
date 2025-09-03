package com.example.injarapu.projectapp1;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.ActivityManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.v4.app.ActivityCompat;
import android.support.v4.app.FragmentActivity;
import android.os.Bundle;
import android.support.v4.content.LocalBroadcastManager;
import android.support.v7.app.AlertDialog;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.PopupMenu;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.example.injarapu.projectapp1.services.MyLocationService;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;

import components.Constants;
import components.InternetReceiver;
import components.LocalReceiver;
import components.PointClass;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback, InternetReceiver.ConnectivityReceiverListener, InternetReceiver.ProviderChangedListener,LocalReceiver.LocationChangedListener {

    private GoogleMap mMap;
    CameraUpdate cu;
    FirebaseDatabase mymapDatabase;
    LatLngBounds.Builder mybuilder;
    LatLngBounds mybounds;
    DatabaseReference myMapReference;

    HashMap<String,PointClass> hashMap;
    HashMap<String,Marker> markerHashMap;













    String myphone;
    Marker myMarker;

    int myfirstlocation;

    LocationManager myLocationManager;

    Button btnchat;


    AlertDialog alert;


    boolean isnetConnected=false;
    boolean isProviderEnabled=false;

    Location location;
    Switch monitoringswitch;

    PopupMenu popup;
    LocalReceiver receiver;

    SharedPreferences mySwitchPreferences;
    SharedPreferences.Editor mySwitchPreferenceEditor;

    @SuppressLint("ResourceAsColor")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);
        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        final SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
        myfirstlocation=0;
        myLocationManager = (LocationManager) this.getSystemService(Context.LOCATION_SERVICE);
        myphone= FirebaseAuth.getInstance().getCurrentUser().getPhoneNumber();

        btnchat=(Button)findViewById(R.id.btnchat);
        btnchat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                popup= new PopupMenu(MapsActivity.this, v);
                popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    public boolean onMenuItemClick(MenuItem item) {

                        switch (item.getItemId()){
                            case R.id.mnuchat:

                                Intent i=new Intent(MapsActivity.this,ChatActivity.class);
                                startActivity(i);
                                break;
                        }

                        return true;
                    }
                });

                popup.inflate(R.menu.chatmenu);

                popup.show();

            }
        });

        hashMap=new HashMap<String, PointClass>();
        markerHashMap=new HashMap<String, Marker>();

        mymapDatabase = FirebaseDatabase.getInstance();
        myMapReference = mymapDatabase.getReference("maps");
        myMapReference.keepSynced(true);


         mybuilder= new LatLngBounds.Builder();

         monitoringswitch=(Switch)findViewById(R.id.switchmap);
         monitoringswitch.setChecked(MyLocationService.ismonitoringon);
         monitoringswitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
             @Override
             public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                 Log.d("data",""+isChecked);

                 MyLocationService.ismonitoringon=isChecked;

             }
         });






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




    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        hashMap.clear();
        myMapReference.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(DataSnapshot dataSnapshot, String s) {


                String key = dataSnapshot.getKey();
                if (!key.contains(myphone)) {
                    PointClass tempPointClass = new PointClass(dataSnapshot.child("latitude").getValue().toString(), dataSnapshot.child("longitude").getValue().toString(), dataSnapshot.child("pointTime").getValue().toString(),dataSnapshot.child("speed").getValue().toString());

//                    Toast.makeText(MapsActivity.this, "\n" + key, Toast.LENGTH_SHORT).show();

                    hashMap.put(key, tempPointClass);

                    changed(tempPointClass, key, 0);

                }
            }

            @Override
            public void onChildChanged(DataSnapshot dataSnapshot, String s) {

                String key= dataSnapshot.getKey();
                if (!key.contains(myphone)) {
                    PointClass tempPointClass = new PointClass(dataSnapshot.child("latitude").getValue().toString(), dataSnapshot.child("longitude").getValue().toString(), dataSnapshot.child("pointTime").getValue().toString(),dataSnapshot.child("speed").getValue().toString());
                    if (hashMap.containsKey(key)) {

                        hashMap.remove(key);
                        hashMap.put(key, tempPointClass);
                        markerHashMap.get(key).remove();
                        markerHashMap.remove(key);
                        changed(tempPointClass, key, 1);
                    }
                }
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


    //    mMap.animateCamera(cu);


    }
    public void changed(PointClass p,String name,int i){
        LatLng tempLatLng = new LatLng(Double.parseDouble(p.getlatitude()), Double.parseDouble(p.getlongitude()));


        Bitmap markerbitmap=drawMarker(p,name);



        Marker m=mMap.addMarker(new MarkerOptions().position(tempLatLng).title(name).icon(BitmapDescriptorFactory.fromBitmap(markerbitmap)));

        markerHashMap.put(name,m);

        mybuilder.include(tempLatLng);
        mybounds = mybuilder.build();

        cu = CameraUpdateFactory.newLatLngBounds(mybounds, 700, 700, 5);
        if(i==0) {
            mMap.animateCamera(cu);
        }
        if(i==5){
            mybuilder.include(tempLatLng);
            if(myMarker==null){

            }else{
                myMarker.remove();
            }
            myMarker=m;
        }
    }





    public Bitmap drawMarker(PointClass p, String name){
        View view= ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.marker_layout, null);;

        TextView txtmarkerspeed=(TextView) view.findViewById(R.id.txtmarkerspeed);
        float speed1=Float.valueOf(p.getSpeed()) *(18/5);
        txtmarkerspeed.setText(""+speed1);
        TextView txtmarkerphone=(TextView) view.findViewById(R.id.txtmarkerphone);
        txtmarkerphone.setText(name);
        TextView txtmarkertime=(TextView) view.findViewById(R.id.txtmarkertime);

        String time=getTimeInFormat(Long.parseLong(p.getpointTime()));
        String da=time.substring(0,10);
        String ti=time.substring(11);
        txtmarkertime.setText(da+"\n"+ti);


        view.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        view.layout(0, 0, view.getMeasuredWidth(), view.getMeasuredHeight());
        view.buildDrawingCache();
        Bitmap returnedBitmap = Bitmap.createBitmap(view.getMeasuredWidth(), view.getMeasuredHeight(),
                Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(returnedBitmap);
        canvas.drawColor(Color.WHITE, PorterDuff.Mode.SRC_IN);
        Drawable drawable = view.getBackground();
        if (drawable != null)
            drawable.draw(canvas);
        view.draw(canvas);
        return returnedBitmap;

    }




    @Override
    protected void onResume() {
        super.onResume();

        ProjectApp1.activityNumber=4;
        InternetReceiver.setConnectivityReceiverListener(this);

        InternetReceiver.setProviderChangedListener(this);
        LocalReceiver.setLocationChangedListener(this);

        check();

        receiver=new LocalReceiver();
        IntentFilter intentFilter = new IntentFilter(
                Constants.Location_Service_Broadcast_Action);
        LocalBroadcastManager.getInstance(this).registerReceiver(receiver,intentFilter);
    }

    @Override
    protected void onPause() {
        super.onPause();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(receiver);

    }


    public void check(){
        boolean b=isServiceRunning();
        ConnectivityManager cm = (ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        boolean isConnected = activeNetwork != null
                && activeNetwork.isConnectedOrConnecting();
        boolean isproviderEnabled=myLocationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        if( isproviderEnabled && isConnected)
        {
            if(!b){
                startService();
            }
            if(alert.isShowing()){
                alert.cancel();
            }
        }else{
            if(b){
                stopService();
            }

            if(!isConnected){
                Toast.makeText(this, "check your internet", Toast.LENGTH_SHORT).show();
            }
            if(!isproviderEnabled){
                alert.show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        InternetReceiver.setConnectivityReceiverListener(null);

        InternetReceiver.setProviderChangedListener(null);
        if(MyLocationService.ismonitoringon){

        }else{
            Intent i=new Intent(MapsActivity.this, MyLocationService.class);
            stopService(i);
            Toast.makeText(this, "stopping service", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        check();
    }

    @Override
    public void onProviderChanged() {

        /*checkProvider();*/
        check();
    }
    public void startService(){

        if(isnetConnected && isProviderEnabled) {
            Intent i = new Intent(MapsActivity.this, MyLocationService.class);

            startService(i);
            Log.d("data","service started");
        }
    }

    public void stopService(){
        Intent i=new Intent(MapsActivity.this, MyLocationService.class);
        stopService(i);
        Log.d("data","service stopped");
    }


    public String getTimeInFormat(long timeInMillis)
    {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTimeInMillis(timeInMillis);
        SimpleDateFormat dateFormat = new SimpleDateFormat(
                "dd/MM/yyyy hh:mm:ss a");
        String ts = dateFormat.format(cal1.getTime()).toString();
        return ts;
    }

    @Override
    public void onLocationChanged(Location location) {

        this.location=location;
        PointClass p=new PointClass(String.valueOf(location.getLatitude()),String.valueOf
                (location.getLongitude()),String.valueOf(location.getTime()),String.valueOf(location.getSpeed()));



        changed(p,myphone,5);


    }
}
