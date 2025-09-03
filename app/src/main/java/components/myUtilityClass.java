package components;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Calendar;

import static android.content.Context.ACTIVITY_SERVICE;

/**
 * Created by Injarapu on 23/4/2018.
 */

public class myUtilityClass {

    public boolean isDataConnected(Context context){
        ConnectivityManager cm = (ConnectivityManager)context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        boolean isConnected = activeNetwork != null
                && activeNetwork.isConnectedOrConnecting();

        return isConnected;
    }

    public boolean isServiceRunning(Context context) {
        ActivityManager manager = (ActivityManager) context.getSystemService(ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)){
            //Toast.makeText(this, ""+service.service.getClassName(), Toast.LENGTH_SHORT).show();

            if(service.service.getClassName().equals("com.example.injarapu.projectapp1.services.MyLocationService"))
            {
                //Toast.makeText(context, ""+service.service.getClassName(), Toast.LENGTH_SHORT).show();
                return  true;
            }
        }
        return false;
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

    public String getTimeInFormatWithMillis(long timeInMillis)
    {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTimeInMillis(timeInMillis);
        SimpleDateFormat dateFormat = new SimpleDateFormat(
                "dd/MM/yyyy hh:mm:ss.SSS a");
        String ts = dateFormat.format(cal1.getTime()).toString();
        return ts;
    }

    public void goToSettings(Activity activity,String packageName) {
        Intent myAppSettings = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + packageName));

        myAppSettings.addCategory(Intent.CATEGORY_DEFAULT);
        myAppSettings.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        activity.startActivityForResult(myAppSettings, 12);
    }

    public int testMyPreference(ContactClass contactClass, SharedPreferences myContactPreference ) {

        String tempPhone = contactClass.getPhone();
        if (tempPhone.length() < 10) {

        } else {
            tempPhone = tempPhone.replace(" ", "");
            tempPhone = tempPhone.replace("-", "");
            tempPhone = tempPhone.replace("(", "");
            tempPhone = tempPhone.replace(")", "");

            if (tempPhone.contains("+91")) {

            } else {
                tempPhone = "+91" + tempPhone;
            }

            if(tempPhone.length()==13){
                if(myContactPreference.contains(tempPhone))
                {
                    return 0;
                }else{
                    return 1;
                }
            }

        }
        return 2;
    }

    public static void setListViewHeightBasedOnChildren(ListView listView) {
        android.widget.ListAdapter listAdapter = listView.getAdapter();
        if (listAdapter == null)
            return;

        int desiredWidth = View.MeasureSpec.makeMeasureSpec(listView.getWidth(), View.MeasureSpec.UNSPECIFIED);
        int totalHeight = 0;
        View view = null;
        for (int i = 0; i < listAdapter.getCount(); i++) {
            view = listAdapter.getView(i, view, listView);
            if (i == 0)
                view.setLayoutParams(new ViewGroup.LayoutParams(desiredWidth, ViewGroup.LayoutParams.WRAP_CONTENT));

            view.measure(desiredWidth, View.MeasureSpec.UNSPECIFIED);
            totalHeight += view.getMeasuredHeight();
        }
        ViewGroup.LayoutParams params = listView.getLayoutParams();
        params.height = totalHeight + (listView.getDividerHeight() * (listAdapter.getCount() - 1));
        listView.setLayoutParams(params);
    }

}
