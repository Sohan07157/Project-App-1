package components;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.support.annotation.NonNull;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ViewSwitcher;

import com.example.injarapu.projectapp1.ChatActivity;
import com.example.injarapu.projectapp1.R;
import com.example.injarapu.projectapp1.SingleLocationMapsActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;

/**
 * Created by Injarapu on 28/1/2018.
 */

public class ListAdapter extends ArrayAdapter<single_msg_data> {

    Context context;
    int resource;
    boolean isme;
    ViewSwitcher viewSwitcher;
    LayoutInflater layoutInflater;



    public ListAdapter(Context context, int resource) {
        super(context, resource);
    }


    @NonNull
    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {

        layoutInflater=(LayoutInflater) getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);


        if(convertView==null) {
            convertView = layoutInflater.inflate(R.layout.singl_message_layout, parent, false);

        }


        TextView phone=(TextView)convertView.findViewById(R.id.txtmsgnumber);
        TextView msg=(TextView)convertView.findViewById(R.id.txtmsg);
        TextView txtlocation=(TextView)convertView.findViewById(R.id.txtmsglocation);

        TextView time=(TextView)convertView.findViewById(R.id.txtmsgtime);




        phone.setText(getItem(position).getPhone());
        msg.setText(getItem(position).getMsg());
        time.setText(getItem(position).getTime());
        txtlocation.setText("location\n"+getItem(position).getLat()+"\n"+getItem(position).getLon());

        txtlocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent in=new Intent(context, SingleLocationMapsActivity.class);
                //in.putExtra("msg",getItem(position));
                context.startActivity(in);
            }
        });




        setalign(getItem(position).isme,convertView,position);
        ViewUpdateThread viewUpdateThread=new ViewUpdateThread(getItem(position).getTime(),time);
        viewUpdateThread.start();
        return convertView;
    }

    public void setalign(boolean isme,View v,int position){
        RelativeLayout layout=(RelativeLayout)v.findViewById(R.id.relative);
        LinearLayout linearLayout=(LinearLayout)v.findViewById(R.id.linear);
        if(isme){
            linearLayout.setBackgroundResource(R.drawable.right_bubble);
            layout.setGravity(Gravity.RIGHT);
            layout.setPadding(150,2,10,2);
        }else {
            linearLayout.setBackgroundResource(R.drawable.left_bubble);
            layout.setGravity(Gravity.LEFT);
            layout.setPadding(10,2,150,2);

        }
    }


    @Override
    public void add(single_msg_data single_msg_data) {
        super.add(single_msg_data);
    }

    class ViewUpdateThread extends Thread{

        String mytime;
        TextView txttime;
        String t;

        public ViewUpdateThread(String  mytime, TextView txttime) {
            this.mytime=mytime;
            this.txttime=txttime;
        }

        @Override
        public void run() {



            t=getTimeInFormat(Long.parseLong(mytime));

            Handler handler=new Handler(Looper.getMainLooper());
            handler.post(new Runnable() {
                @Override
                public void run() {

                    txttime.setText(t);
                }
            });
        }
    }
    public String getTimeInFormat(long timeInMillis)
    {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTimeInMillis(timeInMillis);
        SimpleDateFormat dateFormat = new SimpleDateFormat(
                "dd/MM/yyyy hh:mm:ss.SSS a");
        String ts = dateFormat.format(cal1.getTime()).toString();
        return ts;
    }

}
