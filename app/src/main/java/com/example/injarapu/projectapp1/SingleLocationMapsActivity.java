package com.example.injarapu.projectapp1;

import android.content.Context;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.support.design.widget.Snackbar;
import android.support.v4.app.FragmentActivity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;

import java.text.SimpleDateFormat;
import java.util.Calendar;

import components.InternetReceiver;
import components.PointClass;
import components.SingleMsgData;
import components.myUtilityClass;
public class SingleLocationMapsActivity extends FragmentActivity implements OnMapReadyCallback, InternetReceiver.ConnectivityReceiverListener {

    private GoogleMap mMap;
    SingleMsgData clickeddata;


    InternetReceiver myreceiver;

    boolean isDataConnected=false;

    Snackbar snackbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_single_location_maps);


        Bundle b=getIntent().getExtras();
        clickeddata=(SingleMsgData) b.getSerializable("msg");

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        snackbar=Snackbar.make(findViewById(R.id.map) , "No internet connection!",Snackbar.LENGTH_INDEFINITE);
        TextView t=(TextView) snackbar.getView().findViewById(android.support.design.R.id.snackbar_text);
        t.setTextColor(Color.YELLOW);
    }


    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Add a marker in Sydney and move the camera
        LatLng s = new LatLng(Double.parseDouble(clickeddata.getLat()),Double.parseDouble(clickeddata.getLon()));
        Bitmap markerbitmap=drawMarker(new PointClass(clickeddata.getLat(),clickeddata.getLon(),clickeddata.getTime(),""),clickeddata.getPhone());
        mMap.addMarker(new MarkerOptions().position(s).title("").icon(BitmapDescriptorFactory.fromBitmap(markerbitmap)));
        mMap.moveCamera(CameraUpdateFactory.newLatLng(s));
        LatLngBounds.Builder mybuilder=new LatLngBounds.Builder();
        LatLngBounds mybounds;
        mybuilder.include(s);
        mybounds=mybuilder.build();
        CameraUpdate cu = CameraUpdateFactory.newLatLngZoom(s,15);
        mMap.animateCamera(cu);
    }






    public Bitmap drawMarker(PointClass p, String name){
        View view= ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.marker_layout, null);;

        TextView txtmarkerspeed=(TextView) view.findViewById(R.id.txtmarkerspeed);
/*
        float speed1=Float.valueOf(p.getSpeed()) *(18/5);*/
        txtmarkerspeed.setText("");
        TextView txtmarkerphone=(TextView) view.findViewById(R.id.txtmarkerphone);
        txtmarkerphone.setText(name);
        TextView txtmarkertime=(TextView) view.findViewById(R.id.txtmarkertime);

        String time=new myUtilityClass().getTimeInFormat(Long.parseLong(p.getpointTime()));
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
        ProjectApp1.activityNumber=5;
        myreceiver=new InternetReceiver();
        IntentFilter filter=new IntentFilter();
        filter.addAction("android.net.conn.CONNECTIVITY_CHANGE");

        myreceiver.setConnectivityReceiverListener(this);

        check();

        this.registerReceiver(myreceiver,filter);
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(myreceiver);
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        if(isConnected){

        }else {
            Toast.makeText(this, " your internet connection is gone", Toast.LENGTH_SHORT).show();
        }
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
}
