package com.example.injarapu.projectapp1;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.support.v4.app.FragmentActivity;
import android.os.Bundle;
import android.support.v4.content.LocalBroadcastManager;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.injarapu.projectapp1.services.MyLocationService;


import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import components.Constants;
import components.LocalReceiver;


public class DemoMapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    LatLngBounds.Builder mybuilder;
    LatLngBounds mybounds;
    Marker myMarker;
    CameraUpdate cu;


    LocalReceiver receiver;
    Button btnstart,btnchk;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_demo_maps);
        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);




        mybuilder= new LatLngBounds.Builder();





        btnstart=(Button)findViewById(R.id.btnstart);
        btnstart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if(btnstart.getText().toString().equalsIgnoreCase("start")){
                    btnstart.setText("stop");
                    Intent i=new Intent(DemoMapsActivity.this, MyLocationService.class);

                    startService(i);

                }else{
                    btnstart.setText("start");
                    Intent i=new Intent(DemoMapsActivity.this, MyLocationService.class);
                    stopService(i);

                }

            }
        });


        btnchk=(Button)findViewById(R.id.btncheck);
        btnchk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(DemoMapsActivity.this, "from button click........"+isServiceRunning(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean isServiceRunning() {
        ActivityManager manager = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)){
            //Toast.makeText(this, ""+service.service.getClassName(), Toast.LENGTH_SHORT).show();

            if(service.service.getClassName().equals("services.MyLocationService"))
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



        View view= ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.marker_layout, null);;

        TextView txtspeed=(TextView) view.findViewById(R.id.txtmarkerspeed);
        txtspeed.setText("10");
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



        // Add a marker in Sydney and move the camera
        LatLng mylatlong = new LatLng(17.73172272,83.32497561);
        LatLng mylatlon = new LatLng(17.76172272,83.3297561);



        mMap.addMarker(new MarkerOptions().position(mylatlong).title("bh").icon(BitmapDescriptorFactory.fromBitmap(returnedBitmap)));
        Marker m=mMap.addMarker(new MarkerOptions().position(mylatlon).title("ch").icon(BitmapDescriptorFactory.fromBitmap(returnedBitmap)));
        mybuilder.include(mylatlong);
        mybuilder.include(mylatlon);
        mybounds = mybuilder.build();
        cu = CameraUpdateFactory.newLatLngBounds(mybounds, 500, 500, 5);
        mMap.animateCamera(cu);








    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

    }

    @Override
    protected void onResume() {
        super.onResume();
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
}
