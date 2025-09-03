package com.example.injarapu.projectapp1.services;

import android.Manifest;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Process;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.LocalBroadcastManager;
import android.util.Log;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import components.Constants;
import components.PointClass;

public class MyLocationService extends Service implements LocationListener{


    LocationManager myLocationManager;
    Location location;
    Context context;

    public static boolean ismonitoringon=false;
    DatabaseReference myMapReference;
    String myphone;


    private Looper mServiceLooper;
    private MyLocationService.ServiceHandler mServiceHandler;

    public MyLocationService() {
    }

    @Override
    public IBinder onBind(Intent intent) {
        // TODO: Return the communication channel to the service.
        throw new UnsupportedOperationException("Not yet implemented");
    }
    @Override
    public void onCreate() {
        super.onCreate();
        Toast.makeText(this, "my service1 created", Toast.LENGTH_SHORT).show();
        myLocationManager = (LocationManager) this.getSystemService(Context.LOCATION_SERVICE);
        context=this;
        myphone= FirebaseAuth.getInstance().getCurrentUser().getPhoneNumber();
        myMapReference = FirebaseDatabase.getInstance().getReference("maps");
        myMapReference.keepSynced(true);

        HandlerThread thread = new HandlerThread("ServiceStartArguments",
                Process.THREAD_PRIORITY_BACKGROUND);
        thread.start();
        mServiceLooper = thread.getLooper();
        mServiceHandler = new MyLocationService.ServiceHandler(mServiceLooper,this);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Toast.makeText(this, "my service1 started", Toast.LENGTH_SHORT).show();
        Log.d("data","started");

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "permission is disabled", Toast.LENGTH_SHORT).show();

            //intent to permission request
        }
        else {
            Toast.makeText(context, "requesting location updates...", Toast.LENGTH_SHORT).show();
            myLocationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER, 3 * 1000,
                    0, this);

        }


        return START_STICKY;
    }





    private final class ServiceHandler extends Handler {
        Context context;
        public ServiceHandler(Looper looper,Context context) {
            super(looper);
            this.context=context;
        }
        @Override
        public void handleMessage(Message msg) {

            if(msg.arg1==0)
            {

            }
            else  if (msg.arg1==1){
                Location location= (Location) msg.obj;
                //Log.d("data", "handler    " + location.getLongitude() + "     " + location.getLatitude()+"    "+Thread.currentThread().getName());

                Intent localIntent =
                        new Intent(Constants.Location_Service_Broadcast_Action);
                localIntent.putExtra("loc",location);
                // Broadcasts the Intent to receivers in this app.
                LocalBroadcastManager.getInstance(context).sendBroadcast(localIntent);

                //send to database when monitoring is on
                if(ismonitoringon){
                    PointClass p=new PointClass(String.valueOf(location.getLatitude()),String.valueOf
                            (location.getLongitude()),String.valueOf(location.getTime()),String.valueOf(location.getSpeed()));
                    myMapReference.child(myphone).setValue(p);
                }


            }
        }
    }




    @Override
    public void onDestroy() {
        super.onDestroy();
        myLocationManager.removeUpdates(this);
        Log.d("data","destoryed");
        Toast.makeText(context, "my sevice1 destroyed...", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onLocationChanged(Location location) {
        Message msg = mServiceHandler.obtainMessage();
        msg.arg1 = 1;
        msg.obj=location;
        mServiceHandler.sendMessage(msg);
        // Log.d("data","msg............"+msg.toString());
        Log.d("data", "loc ch    " + location.getLongitude() + "     " + location.getLatitude()+"    "+Thread.currentThread().getName());
        Toast.makeText(this, "loc changed", Toast.LENGTH_SHORT).show();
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





}
