package com.example.injarapu.projectapp1;

import android.app.ActivityManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.provider.Settings;
import android.support.design.widget.Snackbar;
import android.support.v4.app.FragmentActivity;
import android.os.Bundle;
import android.support.v4.content.LocalBroadcastManager;
import android.support.v7.app.AlertDialog;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CompoundButton;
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
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;

import components.Constants;
import components.InternetReceiver;
import components.LocalReceiver;
import components.PointClass;
import components.SingleGroupNameData;
import components.myUtilityClass;

public class GroupMapsActivity extends FragmentActivity implements OnMapReadyCallback, InternetReceiver.ConnectivityReceiverListener, InternetReceiver.ProviderChangedListener,LocalReceiver.LocationChangedListener {

    private GoogleMap mMap;
    CameraUpdate cu;
    FirebaseDatabase mymapDatabase;
    LatLngBounds.Builder mybuilder;
    LatLngBounds mybounds;
    DatabaseReference myMapReference;

    HashMap<String, PointClass> hashMap;
    HashMap<String, Marker> markerHashMap;


    String myphone;
    Marker myMarker;

    int myfirstlocation;

    LocationManager myLocationManager;


    AlertDialog alert;
    AlertDialog permissonAlert;
    AlertDialog closeAlert;

    boolean isProviderEnabled;

    Location location;
    Switch monitoringswitch;

    LocalReceiver receiver;

    ChildEventListener memberEventListener = null;

    String GroupId;
    boolean GroupStatus;
    String InActiveStatusTime;
    String InActiveGroupName;

    HashMap<String, SingleGroupNameData> myMemHashMap;
    HashMap<String, ValueEventListener> myListenerHashmap;


    SharedPreferences mySwitchPreferences;
    SharedPreferences.Editor mySwitchPreferenceEditor;

    FirebaseDatabase myphoneDatabase;
    DatabaseReference mygroupReference;


    InternetReceiver myreceiver;

    boolean isDataConnected = false;

    Snackbar snackbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_maps);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        Bundle b = getIntent().getExtras();
        GroupId = b.getString("groupid");
        GroupStatus = b.getBoolean("status");
        if (!GroupStatus) {
            InActiveStatusTime = b.getString("inactivetime");
            InActiveGroupName = b.getString("inactivegroupname");

        }
        myphoneDatabase = FirebaseDatabase.getInstance();
        mygroupReference = myphoneDatabase.getReference("Group");
        myMemHashMap = new HashMap<>();
        myListenerHashmap = new HashMap<>();

        mySwitchPreferences = getSharedPreferences("switchpreference", MODE_PRIVATE);
        mySwitchPreferenceEditor = mySwitchPreferences.edit();

        if (mySwitchPreferences.contains("isswitchedon")) {

        } else {
            mySwitchPreferenceEditor.putString("isswitchedon", "no");
            mySwitchPreferenceEditor.commit();
        }
        String preferencevalue = mySwitchPreferences.getString("isswitchedon", "def");

        if (preferencevalue.equals("no")) {
            MyLocationService.ismonitoringon = false;
        } else if (preferencevalue.equals("yes")) {
            MyLocationService.ismonitoringon = true;
        } else {
            MyLocationService.ismonitoringon = false;

        }
        Toast.makeText(this, "" + preferencevalue, Toast.LENGTH_SHORT).show();


        myfirstlocation = 0;
        myLocationManager = (LocationManager) this.getSystemService(Context.LOCATION_SERVICE);
        myphone = FirebaseAuth.getInstance().getCurrentUser().getPhoneNumber();

        hashMap = new HashMap<String, PointClass>();
        markerHashMap = new HashMap<String, Marker>();

        mymapDatabase = FirebaseDatabase.getInstance();
        myMapReference = mymapDatabase.getReference("maps");
        myMapReference.keepSynced(true);


        mybuilder = new LatLngBounds.Builder();


        monitoringswitch = (Switch) findViewById(R.id.gswitchmap);
        monitoringswitch.setChecked(MyLocationService.ismonitoringon);
        monitoringswitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                Log.d("data", "" + isChecked);

                MyLocationService.ismonitoringon = isChecked;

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
        snackbar=Snackbar.make(findViewById(R.id.groupmaplayout) , "No internet connection!",Snackbar.LENGTH_INDEFINITE);
        TextView t=(TextView) snackbar.getView().findViewById(android.support.design.R.id.snackbar_text);
        t.setTextColor(Color.YELLOW);



    }



    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        hashMap.clear();

        //listen for all members


        mygroupReference.child(GroupId).child("members").addChildEventListener(new ChildEventListener() {

            @Override
            public void onChildAdded(DataSnapshot dataSnapshot, String s) {
                memberEventListener = this;
                String mphone = dataSnapshot.getKey();

                Log.d("log",mphone+",..................mem...map.......");

                if (mphone.equals(myphone)) {

                } else {
                    eachMemberListener(mphone);

                }

            }

            @Override
            public void onChildChanged(DataSnapshot dataSnapshot, String s) {

            }

            @Override
            public void onChildRemoved(DataSnapshot dataSnapshot) {
                String rphone = dataSnapshot.getKey();
                String rname = (String) dataSnapshot.child("name").getValue();
                String rtime = (String) dataSnapshot.child("time").getValue();
                if (myMemHashMap.containsKey(rphone)) {

                    myMemHashMap.remove(rphone);
                }

                if (rphone.equals(myphone)) {
                    GroupStatus = Constants.group_status_InActive;
                    InActiveStatusTime = rtime;
                    InActiveGroupName = rname;
                    ReloadScreen();
                }
            }

            @Override
            public void onChildMoved(DataSnapshot dataSnapshot, String s) {

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });


    }

    public void ReloadScreen() {

    }

    public void eachMemberListener(final String phone) {
        myMapReference.child(phone).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {


                if (dataSnapshot.getValue() == null) {

                } else {

                    String lat = (String) dataSnapshot.child("latitude").getValue();
                    String lon = (String) dataSnapshot.child("longitude").getValue();
                    String pointTime = (String) dataSnapshot.child("pointTime").getValue();
                    String speed = (String) dataSnapshot.child("speed").getValue();
                    PointClass p = new PointClass(lat, lon, pointTime, speed);

                    if (hashMap.containsKey(phone)) {
                        hashMap.remove(phone);
                        hashMap.put(phone, p);
                        markerHashMap.get(phone).remove();
                        markerHashMap.remove(phone);
                        changed(p, phone, 1);

                    } else {
                        hashMap.put(phone, p);
                        changed(p, phone, 0);
                    }


                }


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
    }

    public Bitmap drawMarker(PointClass p, String name) {
        View view = ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.marker_layout, null);
        ;

        TextView txtmarkerspeed = (TextView) view.findViewById(R.id.txtmarkerspeed);
        float speed1 = Float.valueOf(p.getSpeed()) * (18 / 5);
        txtmarkerspeed.setText("" + speed1);
        TextView txtmarkerphone = (TextView) view.findViewById(R.id.txtmarkerphone);
        txtmarkerphone.setText(name);
        TextView txtmarkertime = (TextView) view.findViewById(R.id.txtmarkertime);

        String time = getTimeInFormat(Long.parseLong(p.getpointTime()));
        String da = time.substring(0, 10);
        String ti = time.substring(11);
        txtmarkertime.setText(da + "\n" + ti);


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

    protected void onResume() {
        super.onResume();

        ProjectApp1.activityNumber = 4;
        InternetReceiver.setConnectivityReceiverListener(this);

        InternetReceiver.setProviderChangedListener(this);
        LocalReceiver.setLocationChangedListener(this);
        check();
        InternetReceiver.isConnected(this);

        myreceiver = new InternetReceiver();
        IntentFilter filter = new IntentFilter();
        filter.addAction("android.net.conn.CONNECTIVITY_CHANGE");
        filter.addAction("android.location.PROVIDERS_CHANGED");


        myreceiver.setConnectivityReceiverListener(this);

        myreceiver.setProviderChangedListener(this);
        this.registerReceiver(myreceiver, filter);

        receiver = new LocalReceiver();
        IntentFilter intentFilter = new IntentFilter(
                Constants.Location_Service_Broadcast_Action);
        LocalBroadcastManager.getInstance(this).registerReceiver(receiver, intentFilter);
    }


    public void startService() {

        if (isDataConnected && isProviderEnabled) {
            Intent i = new Intent(GroupMapsActivity.this, MyLocationService.class);

            startService(i);
            Log.d("data", "service started");
        }
    }

    public void stopService() {
        Intent i = new Intent(GroupMapsActivity.this, MyLocationService.class);
        stopService(i);
        Log.d("data", "service stopped");
    }

    @Override
    protected void onPause() {
        super.onPause();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(receiver);

        unregisterReceiver(myreceiver);

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        InternetReceiver.setConnectivityReceiverListener(null);

        InternetReceiver.setProviderChangedListener(null);

        if (memberEventListener != null) {
            mygroupReference.child(GroupId).child("members").removeEventListener(memberEventListener);
            Log.d("data", "info _   destroyed for mem");
        }
    }


    private void goToSettings() {
        Intent myAppSettings = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName()));

        myAppSettings.addCategory(Intent.CATEGORY_DEFAULT);
        myAppSettings.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivityForResult(myAppSettings, 12);
    }

    public String getTimeInFormat(long timeInMillis) {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTimeInMillis(timeInMillis);
        SimpleDateFormat dateFormat = new SimpleDateFormat(
                "dd/MM/yyyy hh:mm:ss a");
        String ts = dateFormat.format(cal1.getTime()).toString();
        return ts;
    }

    public void changed(PointClass p, String name, int i) {
        LatLng tempLatLng = new LatLng(Double.parseDouble(p.getlatitude()), Double.parseDouble(p.getlongitude()));


        Bitmap markerbitmap = drawMarker(p, name);


        Marker m = mMap.addMarker(new MarkerOptions().position(tempLatLng).title(name).icon(BitmapDescriptorFactory.fromBitmap(markerbitmap)));

        markerHashMap.put(name, m);

        mybuilder.include(tempLatLng);
        mybounds = mybuilder.build();

        cu = CameraUpdateFactory.newLatLngBounds(mybounds, 700, 700, 5);
        if (i == 0) {
            mMap.animateCamera(cu);
        }
        if (i == 5) {
            mybuilder.include(tempLatLng);
            if (myMarker == null) {

            } else {
                myMarker.remove();
            }
            myMarker = m;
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

    @Override
    public void onLocationChanged(Location location) {
        this.location = location;
        PointClass p = new PointClass(String.valueOf(location.getLatitude()), String.valueOf
                (location.getLongitude()), String.valueOf(location.getTime()), String.valueOf(location.getSpeed()));

        changed(p, myphone, 5);

        if(snackbar.isShown()&& isDataConnected){
            snackbar.dismiss();
        }


    }

    public void check() {
        boolean b = new myUtilityClass().isServiceRunning(this);
        boolean isproviderEnabled = myLocationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        isDataConnected = new myUtilityClass().isDataConnected(this);


        if (isDataConnected) {
        } else {
            snackbar.setText("No internet connection!");
            snackbar.setDuration(Snackbar.LENGTH_INDEFINITE);
            snackbar.show();
        }
        if (isproviderEnabled) {
            if (alert.isShowing()) {
                alert.cancel();
            }
            isProviderEnabled = true;

        } else {
            isProviderEnabled = false;
            alert.show();


        }

        if (isproviderEnabled && isDataConnected) {

            if (!b) {
                startService();
                snackbar.setText("Getting your location..");
                snackbar.setDuration(Snackbar.LENGTH_INDEFINITE);
                snackbar.show();
            }
        } else {
            if (b) {
                stopService();
            }

        }
    }

}
