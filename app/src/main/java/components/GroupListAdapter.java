package components;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.injarapu.projectapp1.ChatListActivity;
import com.example.injarapu.projectapp1.ProjectApp1;
import com.example.injarapu.projectapp1.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;

/**
 * Created by Injarapu on 16/4/2018.
 */

public class GroupListAdapter extends ArrayAdapter<SingleGroupNameData> {

    LayoutInflater layoutInflater;

    int Mode;
    LinearLayout linearMemberLayout;
    LinearLayout linearGroupLayout;

    public GroupListAdapter(@NonNull Context context, int resource,int Mode) {
        super(context, resource);
        this.Mode=Mode;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        layoutInflater=(LayoutInflater) getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);


        if(convertView==null) {
            convertView = layoutInflater.inflate(R.layout.single_groupname_layout, parent, false);

        }

        linearMemberLayout=(LinearLayout)convertView.findViewById(R.id.layoutMembers);
        linearGroupLayout=(LinearLayout)convertView.findViewById(R.id.layoutGroupName);

        switch(Mode){
            case Constants.single_groupname_mode_group:
                doOnGroup(convertView, position);
                break;


                case Constants.single_groupname_mode_member:
                    doOnMember(convertView,position);
                    break;
        }


        return convertView;
    }

    public void doOnMember(View convertView,int position){
        linearGroupLayout.setVisibility(View.GONE);
        linearMemberLayout.setVisibility(View.VISIBLE);
        TextView txtmemPhone=(TextView)convertView.findViewById(R.id.txtmemphn);
        TextView txtmemName=(TextView)convertView.findViewById(R.id.txtmemname);
        TextView txtmemadmin=(TextView)convertView.findViewById(R.id.txtmemadmin);
        SingleGroupNameData temp=getItem(position);




        txtmemPhone.setText(temp.getMemPhone());
        txtmemName.setText(temp.getMemName());
        if(temp.isAdmin()){
            txtmemadmin.setVisibility(View.VISIBLE);
        }else {
            txtmemadmin.setVisibility(View.GONE);

        }


        if(position==0&& temp.getMemPhone().contains("Add")){
            boolean b1=temp.isYou();
            boolean b2=temp.isAdmin();
            if(b1 && b2){
                txtmemadmin.setVisibility(View.GONE);
                //txtmemName.setVisibility(View.GONE);
                txtmemName.setText("");
            }else{
                if(b1){
                    txtmemPhone.setText("you\n"+temp.getMemPhone());
                }
                txtmemadmin.setVisibility(View.VISIBLE);
                txtmemName.setVisibility(View.VISIBLE);
                txtmemadmin.setVisibility(View.GONE);
            }

        }





    }

    public void doOnGroup(View convertView,int position){
        linearGroupLayout.setVisibility(View.VISIBLE);
        linearMemberLayout.setVisibility(View.GONE);
        TextView txtgroupName=(TextView) convertView.findViewById(R.id.sglname);
        TextView txtlastTime=(TextView)convertView.findViewById(R.id.sgltime);
        SingleGroupNameData temp=getItem(position);


        txtgroupName.setText(temp.getGroupName());
        txtlastTime.setText(getTimeInFormat(Long.parseLong(temp.getLastTime()))+"");

        LinearLayout linearcount=(LinearLayout)convertView.findViewById(R.id.sglcountlinear);

        if(temp.getCount() >0){
            TextView txtcount=(TextView)convertView.findViewById(R.id.sglNewmsgCount);
            txtcount.setText(temp.getCount()+"");
            linearcount.setVisibility(View.VISIBLE);
        }else {
            linearcount.setVisibility(View.GONE);
        }

    }



    public int[] getTotalmsgCount(){
        if(Mode==Constants.single_groupname_mode_group){
            int i=getCount();

            int totalmsgs=0;
            int totalgroups=0;
            for(int j=0;j<i;j++){

                SingleGroupNameData m=getItem(j);
                if(ProjectApp1.activityNumber==2 && ChatListActivity.IntendedGroupid.equals(m.getGroupid())){

                }else {
                    totalmsgs=totalmsgs+m.getCount();
                    if(m.getCount()>0){
                        totalgroups++;
                    }
                }

            }
            int a[]=new int[2];
            a[0]=totalmsgs;
            a[1]=totalgroups;
            return a;
        }
        return new int[0];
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
}
