package components;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;
import android.widget.Toast;

import com.example.injarapu.projectapp1.MapsActivity;
import com.example.injarapu.projectapp1.services.MyLocationService;

/**
 * Created by Injarapu on 11/2/2018.
 */

public class InternetReceiver extends BroadcastReceiver {

    public static ConnectivityReceiverListener connectivityReceiverListener;
    public static ProviderChangedListener providerChangedListener;

    Context context;
    @Override
    public void onReceive(Context context, Intent intent) {
        this.context=context;
        //Toast.makeText(context, ""+intent.getAction(), Toast.LENGTH_SHORT).show();
        String ActionString=intent.getAction();

        if(ActionString.equals("android.location.PROVIDERS_CHANGED")){
            if (providerChangedListener != null) {
                providerChangedListener.onProviderChanged();
            }
        }else {
            isConnected(context);
        }

    }

    public static void setProviderChangedListener(ProviderChangedListener providerChangedListener) {
        InternetReceiver.providerChangedListener = providerChangedListener;
    }

    public static void isConnected(Context context){
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        boolean isConnected = activeNetwork != null
                && activeNetwork.isConnectedOrConnecting();
        //Toast.makeText(context, "from receiver    "+isConnected, Toast.LENGTH_SHORT).show();
        if (connectivityReceiverListener != null) {
            connectivityReceiverListener.onNetworkConnectionChanged(isConnected);
        }

    }

    public static void setConnectivityReceiverListener(ConnectivityReceiverListener connectivityReceiverListener) {
        InternetReceiver.connectivityReceiverListener = connectivityReceiverListener;
    }

    public interface ConnectivityReceiverListener {
        void onNetworkConnectionChanged(boolean isConnected);
    }
    public interface ProviderChangedListener{
        void onProviderChanged();
    }

}
