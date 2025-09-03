package components;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.util.Log;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;

/**
 * Created by Injarapu on 14/3/2018.
 */

public class LocalReceiver extends BroadcastReceiver {

    public static LocationChangedListener locationChangedListener;

    public static ChildEventReceiverListener childEventReceiverListener;



    @Override
    public void onReceive(Context context, Intent intent) {

        if(intent.getAction().equals(Constants.Location_Service_Broadcast_Action)) {

            Location mylocation = (Location) intent.getExtras().getParcelable("loc");
            Log.d("data", "in receiver............." + mylocation.getLatitude());

            if (locationChangedListener != null) {
                locationChangedListener.onLocationChanged(mylocation);
            } else {
                Log.d("data", "null local.......listener");
            }
        }else{

        }
    }


    public interface LocationChangedListener
    {
        void onLocationChanged(Location location);
    }

    public static LocationChangedListener getLocationChangedListener() {
        return locationChangedListener;
    }

    public static void setLocationChangedListener(LocationChangedListener locationChangedListener) {
        LocalReceiver.locationChangedListener = locationChangedListener;
    }


    public interface ChildEventReceiverListener{
        void onChildAdded(DataSnapshot dataSnapshot, String s);
        void onChildChanged(DataSnapshot dataSnapshot, String s);
    }

    public static ChildEventReceiverListener getChildEventReceiverListener() {
        return childEventReceiverListener;
    }

    public static void setChildEventReceiverListener(ChildEventReceiverListener childEventReceiverListener) {
        LocalReceiver.childEventReceiverListener = childEventReceiverListener;
    }
}
