package com.example.injarapu.projectapp1;

import android.*;
import android.Manifest;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.design.widget.Snackbar;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.Toolbar;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.security.Provider;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import components.InternetReceiver;

public class GpsActivity extends AppCompatActivity implements InternetReceiver.ConnectivityReceiverListener, InternetReceiver.ProviderChangedListener,LocationListener {

    Button btnloc;
    LocationManager myLocationManager;
    Snackbar snackbar;

    AlertDialog alert;
    AlertDialog permissonAlert;
    AlertDialog closeAlert;

    boolean isnetConnected;

    static final int MyGpsFineLocationRequestCode = 123;

    final long time=1;
    final float distance=1;

    Location location;

    @SuppressLint("ResourceAsColor")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gps);

        btnloc = (Button) findViewById(R.id.btnlocation);


        myLocationManager = (LocationManager) this.getSystemService(Context.LOCATION_SERVICE);

        snackbar = Snackbar
                .make(findViewById(R.id.btnlocation), "hello there", Snackbar.LENGTH_LONG);

        //snackbar.setDuration(Snackbar.LENGTH_INDEFINITE);

        InternetReceiver.setConnectivityReceiverListener(this);

        InternetReceiver.setProviderChangedListener(this);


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


        permissonAlert=new AlertDialog.Builder(this).setTitle("Permission is denied")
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


        closeAlert=new AlertDialog.Builder(this).setTitle("EXIT")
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



        btnloc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                getLatlong();


            }
        });


    }



    private void goToSettings() {
        Intent myAppSettings = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName()));

        myAppSettings.addCategory(Intent.CATEGORY_DEFAULT);
        myAppSettings.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivityForResult(myAppSettings, 12);
    }

    public void getLatlong() {


        if (ActivityCompat.checkSelfPermission(GpsActivity.this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.ACCESS_FINE_LOCATION)) {
                AlertDialog.Builder alertBuilder = new AlertDialog.Builder(this);
                alertBuilder.setCancelable(true);
                alertBuilder.setTitle("Permission necessary");
                alertBuilder.setMessage("location permission is necessary !!!");
                alertBuilder.setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                    @TargetApi(Build.VERSION_CODES.JELLY_BEAN)
                    public void onClick(DialogInterface dialog, int which) {
                        ActivityCompat.requestPermissions(GpsActivity.this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, MyGpsFineLocationRequestCode);
                    }
                });
                AlertDialog alert = alertBuilder.create();
                alert.show();
            } else {

                Toast.makeText(this, "if in pre....", Toast.LENGTH_SHORT).show();
                ActivityCompat.requestPermissions(GpsActivity.this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, MyGpsFineLocationRequestCode);
            }
            return;

        } else {


            if (isnetConnected) {

                location = myLocationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);


                if (location == null) {
                    myLocationManager.requestLocationUpdates(
                            LocationManager.GPS_PROVIDER, time,
                            distance, this);
                    if (myLocationManager != null) {
                        location = myLocationManager
                                .getLastKnownLocation(LocationManager.GPS_PROVIDER);

                    }
                }
                if (location != null) {
                    String lat = String.valueOf(location.getLatitude());
                    String lon = String.valueOf(location.getLongitude());
                    Toast.makeText(GpsActivity.this, lat + "\n" + lon, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "check your internet connection......", Toast.LENGTH_SHORT).show();
                }

            }
        }
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case MyGpsFineLocationRequestCode:
                Toast.makeText(this, "on permission req result...", Toast.LENGTH_SHORT).show();
                if (grantResults.length > 0
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {



                } else {

                    permissonAlert.show();

                }
                return;

        }

    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch(requestCode){
            case 12:

                break;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkProvider();
        InternetReceiver.isConnected(this);
        checkPermission();


    }

    @Override
    protected void onPause() {
        super.onPause();
        myLocationManager.removeUpdates(this);
    }

    public void checkProvider(){
        if(myLocationManager.isProviderEnabled(LocationManager.GPS_PROVIDER))
        {
            if(alert.isShowing()){
                alert.cancel();
            }
            isnetConnected=true;
        }else{
            isnetConnected=false;
            alert.show();

        }
    }


    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {

        if(isConnected){
            snackbar.setText("connected");
            snackbar.setDuration(Snackbar.LENGTH_LONG);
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
        Location oLocation=this.location;
        Location nLocation=location;
        long di=nLocation.getTime()-oLocation.getTime();

        di=di/1000;
        float distanse=oLocation.distanceTo(nLocation);
        long sp=(long)(((long)distanse)/di);



        this.location=location;

        Toast.makeText(this, di+"\n"+distanse+"\nspeed:    "+ sp+"\notime:    "+getTimeInFormat(oLocation.getTime())+"\nn time:  "+
                nLocation.getTime()+"\nospeed:   "+oLocation.getSpeed()+"\n nspeed   :"+nLocation.getSpeed(), Toast.LENGTH_LONG).show();
    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {

    }

    @Override
    public void onProviderEnabled(String provider) {

    }

    @Override
    public void onProviderDisabled(String provider) {

    }


    public void checkPermission(){
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(this, android.Manifest.permission.ACCESS_FINE_LOCATION)) {
                AlertDialog.Builder alertBuilder = new AlertDialog.Builder(this);
                alertBuilder.setCancelable(true);
                alertBuilder.setTitle("Permission necessary");
                alertBuilder.setMessage("location permission is necessary !!!");
                alertBuilder.setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                    @TargetApi(Build.VERSION_CODES.JELLY_BEAN)
                    public void onClick(DialogInterface dialog, int which) {
                        ActivityCompat.requestPermissions(GpsActivity.this, new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, MyGpsFineLocationRequestCode);
                    }
                });
                AlertDialog alert = alertBuilder.create();
                alert.show();
            } else {

                Toast.makeText(this, "if in pre....", Toast.LENGTH_SHORT).show();
                ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, MyGpsFineLocationRequestCode);
            }
            return;

        } else {
            myLocationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER, 10*1000,
                    0, this);
            location=myLocationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
        }

    }
    public static double distance(double lat1, double lng1, double lat2, double lng2) {
        double earthRadius = 6371000; //meters
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double dist = (double) (earthRadius * c);

        return dist;
    }
}














    /*public boolean checkPermission()
    {

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_CALENDAR) != PackageManager.PERMISSION_GRANTED) {
            if (ActivityCompat.shouldShowRequestPermissionRationale( this, Manifest.permission.WRITE_CALENDAR)) {
                AlertDialog.Builder alertBuilder = new AlertDialog.Builder(this);
                alertBuilder.setCancelable(true);
                alertBuilder.setTitle("Permission necessary");
                alertBuilder.setMessage("Write calendar permission is necessary to write event!!!");
                alertBuilder.setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                    @TargetApi(Build.VERSION_CODES.JELLY_BEAN)
                    public void onClick(DialogInterface dialog, int which) {
                        ActivityCompat.requestPermissions(GpsActivity.this, new String[]{Manifest.permission.WRITE_CALENDAR}, MyGpsFineLocationRequestCode);
                    }
                });
                AlertDialog alert = alertBuilder.create();
                alert.show();
            } else {
                ActivityCompat.requestPermissions(GpsActivity.this, new String[]{Manifest.permission.WRITE_CALENDAR}, MyGpsFineLocationRequestCode);
            }
            return false;
        } else {
            return true;
        }
    }
    */


    /*public static double distance(double lat1, double lng1, double lat2, double lng2) {
        double earthRadius = 6371000; //meters
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double dist = (double) (earthRadius * c);

        return dist;
    }
*/