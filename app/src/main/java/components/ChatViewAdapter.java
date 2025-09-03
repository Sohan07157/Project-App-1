package components;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.support.annotation.NonNull;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.ViewSwitcher;

import com.example.injarapu.projectapp1.R;
import com.example.injarapu.projectapp1.SingleLocationMapsActivity;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Calendar;

/**
 * Created by Injarapu on 21/4/2018.
 */

public class ChatViewAdapter extends ArrayAdapter<SingleMsgData> {

    Context context;
    int resource;
    int isme;
    ViewSwitcher viewSwitcher;
    LayoutInflater layoutInflater;
    SharedPreferences myContactpreference;

    public ChatViewAdapter(@NonNull Context context, int resource, SharedPreferences myContactpreference) {
        super(context, resource);
        this.context=context;
        this.myContactpreference=myContactpreference;
    }


    @NonNull
    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {

        layoutInflater=(LayoutInflater) getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);


        if(convertView==null) {
            convertView = layoutInflater.inflate(R.layout.singl_message_layout, parent, false);

        }

        Log.d("d",""+getItem(position).getIsme());

        TextView phone=(TextView)convertView.findViewById(R.id.txtmsgnumber);
        TextView msg=(TextView)convertView.findViewById(R.id.txtmsg);
        TextView txtlocation=(TextView)convertView.findViewById(R.id.txtmsglocation);
        TextView time=(TextView)convertView.findViewById(R.id.txtmsgtime);

        TextView txtadmin=(TextView)convertView.findViewById(R.id.txtmsgadmin);

        SingleMsgData msgData=getItem(position);

        isme=getItem(position).getIsme();

        if(isme==0 ||isme==10){

            phone.setText(getItem(position).getPhone());
            msg.setText(getItem(position).getMsg());
            time.setText(getItem(position).getTime());
            txtlocation.setText("location :\n"+getItem(position).getLat()+"\n"+getItem(position).getLon());

            txtlocation.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent in=new Intent(context, SingleLocationMapsActivity.class);
                    in.putExtra("msg", (Serializable) getItem(position));
                    context.startActivity(in);
                }
            });

        }else{
            txtadmin.setText(getItem(position).getAction());
            Log.d("data act",position+"..............."+getItem(position).getAction());
        }


        if(isme==0 || isme==10){



            if(isme==0){


                phone.setVisibility(View.GONE);

                Log.d("data lst","listview click listenet.."+msgData.getTime() +"............"+msgData.getIsme()+".................."+msgData.getPhone());
            }else  if(isme==10){
                if(myContactpreference.contains(msgData.getPhone()))
                {
                    String name=myContactpreference.getString(msgData.getPhone(),"");
                    phone.setText(name);
                    phone.setVisibility(View.VISIBLE);

                    Log.d("data lst","listview click listenet.............."+msgData.getIsme()+".................."+msgData.getPhone());

                }
                else {

                }
            }


        }else {

        }


        setalign(isme,convertView,position);
        if(isme==0 ||isme==10) {
            ChatViewAdapter.ViewUpdateThread viewUpdateThread=new ChatViewAdapter.ViewUpdateThread(time,phone,getItem(position));
            viewUpdateThread.start();

        }
        else{

        }
        return convertView;
    }

    public void setalign(int isme,View v,int position){

        RelativeLayout layout=(RelativeLayout)v.findViewById(R.id.relative);
        LinearLayout linearLayout=(LinearLayout)v.findViewById(R.id.linear);
        LinearLayout linearadmin=(LinearLayout)v.findViewById(R.id.linearadmin);




        if(isme==0){

            linearLayout.setBackgroundResource(R.drawable.right_bubble);
            layout.setGravity(Gravity.RIGHT);
            layout.setPadding(150,2,10,2);
            linearLayout.setVisibility(View.VISIBLE);
            linearadmin.setVisibility(View.GONE);
        }else if(isme==10) {

            linearLayout.setBackgroundResource(R.drawable.left_bubble);
            layout.setGravity(Gravity.LEFT);
            layout.setPadding(10,2,150,2);
            linearLayout.setVisibility(View.VISIBLE);
            linearadmin.setVisibility(View.GONE);
        }else{
            linearLayout.setVisibility(View.GONE);
            linearadmin.setVisibility(View.VISIBLE);
            layout.setPadding(5,2,5,2);
            layout.setGravity(Gravity.NO_GRAVITY);

        }
    }


    @Override
    public void add(SingleMsgData SingleMsgData) {
        super.add(SingleMsgData);
    }

    class ViewUpdateThread extends Thread{


        TextView txtTime;
        TextView txtPhone;
        SingleMsgData msgData;

        String t;
        int i;

        public ViewUpdateThread(TextView txtTime, TextView txtPhone, SingleMsgData msgData) {
            this.txtTime = txtTime;
            this.txtPhone = txtPhone;
            this.msgData = msgData;
        }

        @Override
        public void run() {

            timechange();
            phoneChange();


        }
        public void phoneChange(){

            if(msgData.getIsme()==0 || msgData.getIsme()==10){



                if(msgData.getIsme()==0){



                    Handler handler=new Handler(Looper.getMainLooper());
                    handler.post(new Runnable() {
                        @Override
                        public void run() {

                            txtPhone.setVisibility(View.GONE);
                            SingleMsgData m=msgData;
                            Log.d("data lst","listview click listenet.."+m.getTime() +"............"+m.getIsme()+".................."+m.getPhone());
                        }
                    });
                }else  if(msgData.getIsme()==10){
                    if(myContactpreference.contains(msgData.getPhone()))
                    {
                        final String name=myContactpreference.getString(msgData.getPhone(),"");
                        Handler handler=new Handler(Looper.getMainLooper());
                        handler.post(new Runnable() {
                            @Override
                            public void run() {

                                txtPhone.setText(name);
                                txtPhone.setVisibility(View.VISIBLE);
                                SingleMsgData m=msgData;
                                Log.d("data lst","listview click listenet.............."+m.getIsme()+".................."+m.getPhone());
                            }
                        });
                    }
                }


            }else {

            }
        }

        public void timechange(){
            t=getTimeInFormat(Long.parseLong(msgData.getTime()));

            Handler handler=new Handler(Looper.getMainLooper());
            handler.post(new Runnable() {
                @Override
                public void run() {

                    txtTime.setText(t);
                }
            });
        }
    }

    public String getTimedelay(long msgsenderTime,long msgReceiverTime){
        long time=msgReceiverTime-msgsenderTime;
        Log.d("da diff",msgsenderTime+"....."+msgReceiverTime);
        String diff=time+"";
        return diff;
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
