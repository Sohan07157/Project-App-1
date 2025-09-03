package com.example.injarapu.projectapp1;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.support.design.widget.Snackbar;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.lang.reflect.Array;
import java.util.HashMap;
import java.util.List;

import components.AddMembersDialogClass;
import components.Constants;
import components.ContactClass;
import components.GroupListAdapter;
import components.InternetReceiver;
import components.SingleGroupNameData;
import components.myUtilityClass;

public class Group_Info_Activity extends AppCompatActivity implements InternetReceiver.ConnectivityReceiverListener  {


    String GroupId;
    boolean GroupStatus;
    String InActiveStatusTime;
    String InActiveGroupName;

    Menu menu;

    TextView txtGroupName,txtGroupCreatedDate,txtNoOfParticipants;
    Button btnExitGroup;

    ListView lstmembers;
    ArrayAdapter<SingleGroupNameData> arrAdapter;
    ImageButton imgEditGroupName;

    FirebaseDatabase myphoneDatabase;
    DatabaseReference mygroupReference;
    DatabaseReference myRegReference;
    DatabaseReference myNotificationReference;

    long timeInMillis;
    String timeinMillisString;


    String GroupName,admin,myPhone;
    int NumOfParticipants;

    boolean ismeAdmin;

    HashMap<String,Object> myTimeHashMap;


    AlertDialog alertRemoveMember;

    ValueEventListener groupNameEventListener,adminEventListener;
    ChildEventListener memberEventListener=null;


    HashMap<String,SingleGroupNameData> myMemHashMap;
    HashMap<String,String> nameHashMap;

    String memberPhone;
    String memberName;
    boolean b;
    Handler handler;
    int myPosition=100;
    int adminPosition=100;

    InternetReceiver myreceiver;

    boolean isDataConnected=false;

    Snackbar snackbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_info);

        Bundle b=getIntent().getExtras();
        GroupId=b.getString("groupid");
        GroupStatus=b.getBoolean("status");
        if(!GroupStatus){
            InActiveStatusTime=b.getString("inactivetime");
            InActiveGroupName=b.getString("inactivegroupname");

        }

        setActionBar("Group Info");
        snackbar=Snackbar.make(findViewById(R.id.groupinfolayout) , "No internet connection!",Snackbar.LENGTH_INDEFINITE);
        TextView t=(TextView) snackbar.getView().findViewById(android.support.design.R.id.snackbar_text);
        t.setTextColor(Color.YELLOW);

        myMemHashMap=new HashMap<>();
        nameHashMap=new HashMap<>();
        //Toast.makeText(this, GroupStatus+"", Toast.LENGTH_SHORT).show();

        txtGroupName=(TextView)findViewById(R.id.txtinfoGroupName);
        txtGroupCreatedDate=(TextView)findViewById(R.id.txtinfoDate);
        txtNoOfParticipants=(TextView)findViewById(R.id.txtinfoNoOfParticipants);
        btnExitGroup=(Button) findViewById(R.id.btninfoExit);

        lstmembers=(ListView)findViewById(R.id.lstmembers);
        arrAdapter=new GroupListAdapter(this,R.layout.single_groupname_layout, Constants.single_groupname_mode_member);
        lstmembers.setAdapter(arrAdapter);
        arrAdapter.notifyDataSetChanged();

        imgEditGroupName=(ImageButton)findViewById(R.id.imgbtninfoEdit);

        myPhone= FirebaseAuth.getInstance().getCurrentUser().getPhoneNumber();

        myphoneDatabase=FirebaseDatabase.getInstance();
        mygroupReference=myphoneDatabase.getReference("Group");
        myRegReference=myphoneDatabase.getReference("Registered");
        myNotificationReference=myphoneDatabase.getReference("Notification");


        imgEditGroupName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //dialog box for changing name

                if(isDataConnected) {

                    if (GroupStatus == Constants.group_status_Active) {


                        final EditText edtgroupName = new EditText(Group_Info_Activity.this);
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                        edtgroupName.setLayoutParams(lp);

                        AlertDialog.Builder builder = new AlertDialog.Builder(Group_Info_Activity.this);
                        builder.setCancelable(true)
                                .setTitle("Enter Group Name")
                                .setView(edtgroupName)
                                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                    public void onClick(final DialogInterface dialog, final int id) {
                                        String changedGroupName = edtgroupName.getText().toString();

                                        changeGroupNAme(changedGroupName);


                                    }
                                })
                                .setNegativeButton("Cancle", new DialogInterface.OnClickListener() {
                                    public void onClick(final DialogInterface dialog, final int id) {
                                        dialog.cancel();
                                    }
                                });
                        AlertDialog nameDialog = builder.create();
                        nameDialog.show();


                    } else {
                        AlertDialog.Builder builder = new AlertDialog.Builder(Group_Info_Activity.this);
                        builder.setCancelable(true)
                                .setMessage("you aren't a participant")
                                .setTitle("Unable to update the group name")
                                .setNegativeButton("Ok", new DialogInterface.OnClickListener() {
                                    public void onClick(final DialogInterface dialog, final int id) {
                                        dialog.cancel();
                                    }

                                });
                        builder.create().show();
                    }
                }else {
                    Toast.makeText(Group_Info_Activity.this, "check your internet connetuon", Toast.LENGTH_SHORT).show();
                }
            }
        });




        lstmembers.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, final int position, long id) {



                if(ismeAdmin){
                    if(isDataConnected) {
                        if (position == 0) {
                            //add participant dialog box
                            //Toast.makeText(Group_Info_Activity.this, "addd", Toast.LENGTH_SHORT).show();
                            addParticipants();

                        } else {
                            if (arrAdapter.getItem(position).isAdmin()) {
                                //Toast.makeText(Group_Info_Activity.this, "reove meeee", Toast.LENGTH_SHORT).show();

                            } else {
                                //dialog box for remove participant
                                String[] items = new String[]{"Remove Participants", "Make admin"};

                                Toast.makeText(Group_Info_Activity.this, "remove", Toast.LENGTH_SHORT).show();
                                final SingleGroupNameData removedata = arrAdapter.getItem(position);
                                AlertDialog.Builder builder = new AlertDialog.Builder(Group_Info_Activity.this);
                                builder.setCancelable(true).setTitle("select")
                                        .setItems(items, new DialogInterface.OnClickListener() {
                                            @Override
                                            public void onClick(DialogInterface dialog, int which) {
                                                switch (which) {
                                                    case 0:
                                                        RemoveFromGroup(position);
                                                        break;
                                                    case 1:
                                                        MakeAdmin(position);
                                                        break;
                                                }
                                            }
                                        });
                                alertRemoveMember = builder.create();
                                alertRemoveMember.show();


                            }

                        }
                    }else {
                        Toast.makeText(Group_Info_Activity.this, "check your intenet connection", Toast.LENGTH_SHORT).show();
                    }
                }else{
                    // nothing doing
                }
            }
        });

        btnExitGroup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(btnExitGroup.getText().equals("EXIT GROUP")){
                    if(ismeAdmin){
                        Toast.makeText(Group_Info_Activity.this, "you are admin to this group\nto exit from group make someone as admin", Toast.LENGTH_SHORT).show();
                    }else {

                        AlertDialog.Builder builder = new AlertDialog.Builder(Group_Info_Activity.this);
                        builder.setMessage(" do you want to exit from this group ?")
                                .setCancelable(true)
                                .setTitle("Exit")
                                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                                    public void onClick(final DialogInterface dialog, final int id) {
                                        Exit(myPhone,"left",myPhone);
                                        dialog.cancel();



                                    }
                                })
                                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                                    public void onClick(final DialogInterface dialog, final int id) {
                                        dialog.cancel();
                                    }
                                });
                        builder.create().show();
                    }
                }else{
                    //Delete this group
                    AlertDialog.Builder builder = new AlertDialog.Builder(Group_Info_Activity.this);
                    builder.setMessage(" do you want to delete all messages from this group ?")
                            .setCancelable(true)
                            .setTitle("Delete")
                            .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                                public void onClick(final DialogInterface dialog, final int id) {
                                    myNotificationReference.child(myPhone).child("groups").child(GroupId).setValue(null);
                                    IntentToStart();
                                }
                            })
                            .setNegativeButton("No", new DialogInterface.OnClickListener() {
                                public void onClick(final DialogInterface dialog, final int id) {
                                    dialog.cancel();
                                }
                            });
                    builder.create().show();
                }



            }

        });



        StartApp();
    }

    public void StartApp(){
        if(GroupStatus==Constants.group_status_Active){

            mygroupReference.child(GroupId).child("groupname").addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    GroupName=(String) dataSnapshot.getValue();
                    txtGroupName.setText(GroupName);
                    imgEditGroupName.setClickable(true);
                    Toast.makeText(Group_Info_Activity.this, "changed groupname  in info", Toast.LENGTH_SHORT).show();
                    groupNameEventListener=this;
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {

                }
            });

            mygroupReference.child(GroupId).child("admin").addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    String localadmin = (String) dataSnapshot.getValue();
                    adminEventListener = this;
                    if (myMemHashMap.containsKey(admin)) {
                        // previous admin
                        arrAdapter.getItem(arrAdapter.getPosition(myMemHashMap.get(admin))).setAdmin(false);
                        // present admin
                        adminPosition=arrAdapter.getPosition(myMemHashMap.get(localadmin));
                        arrAdapter.getItem(adminPosition).setAdmin(true);

                        arrAdapter.notifyDataSetChanged();
                    }
                    if (localadmin.equals(myPhone)) {
                        ismeAdmin = true;
                        SingleGroupNameData mytempData = new SingleGroupNameData("Add Participants", null, true);
                        mytempData.setYou(true);
                        arrAdapter.insert(mytempData, 0);
                        myPosition=myPosition+1;
                        //setListViewHeightBasedOnChildren(lstmembers);
                    }else {
                        ismeAdmin=false;
                    }

                    admin=localadmin;
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {

                }
            });


            mygroupReference.child(GroupId).child("members").addChildEventListener(new ChildEventListener() {

                @Override
                public void onChildAdded(DataSnapshot dataSnapshot, String s) {

                    memberEventListener=this;

                    String mphone=dataSnapshot.getKey();
                    String mname=(String) dataSnapshot.child("name").getValue();
                    String mtime=(String) dataSnapshot.child("time").getValue();

                    if(ismeAdmin && dataSnapshot.getKey().equals(myPhone)){
                        SingleGroupNameData tempData=new SingleGroupNameData(mphone,mname,true);
                        arrAdapter.add(tempData);

                        tempData.setMemTime(mtime);
                        myPosition=arrAdapter.getPosition(tempData);
                        adminPosition=myPosition;

                        myMemHashMap.put(mphone,tempData);

                    }else {
                        if(mphone.equals(admin)){
                            SingleGroupNameData tempData=new SingleGroupNameData(mphone,mname,true);
                            arrAdapter.add(tempData);
                            tempData.setMemTime(mtime);
                            adminPosition=arrAdapter.getPosition(tempData);
                            myMemHashMap.put(mphone,tempData);
                        }else if (mphone.equals(myPhone)){
                            SingleGroupNameData tempData=new SingleGroupNameData(mphone,mname,false);
                            tempData.setYou(true);

                            arrAdapter.add(tempData);
                            tempData.setMemTime(mtime);
                            myPosition=arrAdapter.getPosition(tempData);
                            myMemHashMap.put(mphone,tempData);
                        }else {
                            SingleGroupNameData tempData=new SingleGroupNameData(mphone,mname,false);
                            tempData.setYou(false);
                            arrAdapter.add(tempData);
                            tempData.setMemTime(mtime);
                            myMemHashMap.put(mphone,tempData);
                        }
                    }
                    //setListViewHeightBasedOnChildren(lstmembers);

                    txtNoOfParticipants.setText(myMemHashMap.size()+" Participants:");

                }

                @Override
                public void onChildChanged(DataSnapshot dataSnapshot, String s) {

                }

                @Override
                public void onChildRemoved(DataSnapshot dataSnapshot) {
                    String rphone=dataSnapshot.getKey();
                    String rname=(String) dataSnapshot.child("name").getValue();
                    String rtime=(String) dataSnapshot.child("time").getValue();
                    if(myMemHashMap.containsKey(rphone)){

                        if(myPosition>arrAdapter.getPosition(myMemHashMap.get(rphone))){
                            myPosition--;
                        }
                        arrAdapter.remove(myMemHashMap.get(rphone));
                        myMemHashMap.remove(rphone);
                    }
                    //setListViewHeightBasedOnChildren(lstmembers);

                    if(rphone.equals(myPhone)){
                        GroupStatus=Constants.group_status_InActive;
                        InActiveStatusTime=rtime;
                        InActiveGroupName=rname;
                        ReloadScreen();
                    }
                }

                @Override
                public void onChildMoved(DataSnapshot dataSnapshot, String s) {

                }

                @Override
                public void onCancelled(DatabaseError databaseError) {

                }
            });


        }else {

            txtGroupName.setText(InActiveGroupName);
            txtNoOfParticipants.setText("Participants :\n\n Unable to see them \n\n because you are't a participant");
            arrAdapter.clear();
            myMemHashMap.clear();
            arrAdapter.notifyDataSetChanged();
        }



        if(GroupStatus==Constants.group_status_Active) {
            btnExitGroup.setText("EXIT GROUP");
        }else{
            btnExitGroup.setText("Delete group");

        }

    }
    public void IntentToAddMembers(){
        Intent in=new Intent(Group_Info_Activity.this,AddMembersActivity.class);
        in.putExtra("addmode",10);
        in.putExtra("hashmap",myMemHashMap);
        startActivityForResult(in,100);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode){
            case 100:
                Log.d("data" ,"100.....................................................100");
                if(resultCode== Activity.RESULT_OK){

                    Bundle b=data.getExtras();

                    int re=(int)b.get("result");
                    if(re==10){
                        List<ContactClass> my=(List<ContactClass>)b.getSerializable("list");
                        addToGroupFromResult(my);
                    }
                }else {

                }
                break;
        }
    }

    public void addToGroupFromResult(List<ContactClass> my){

        ProgressDialog p=new ProgressDialog(this);
        p.setTitle("adding to group.....");
        p.setCancelable(false);
        p.show();
        for(ContactClass myclass : my){
            AddSingleMemberToGroup(myclass.getCrtPhone());

        }
        p.cancel();
    }

    public void addParticipants(){
        String[] items=new String[]{"add by contacts","Add by mannual"};

        AlertDialog.Builder builder = new AlertDialog.Builder(Group_Info_Activity.this);
        builder.setCancelable(true).setTitle("select")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switch (which){
                            case 0:
                                IntentToAddMembers();
                                break;
                            case 1:
                                addParticipantsByMannual();
                                break;
                        }
                    }
                });
        alertRemoveMember = builder.create();
        alertRemoveMember.show();
    }

    public void addParticipantsByMannual(){

        final AddMembersDialogClass addMembersDialog=new AddMembersDialogClass(Group_Info_Activity.this);


        handler=new Handler(Looper.getMainLooper()){
            @Override
            public void handleMessage(Message msg) {
                int i=msg.arg1;

                if(i==10){
                    // is register msg
                    boolean isRegisterd=(boolean)msg.obj;
                    if(isRegisterd){
                        addMembersDialog.setBtnAddClickable(true);
                        addMembersDialog.setTxtErrMsg(getString(R.string.Error_msg_If_True));
                    }else{
                        addMembersDialog.setTxtErrMsg(getString(R.string.Error_msg_If_False));

                    }
                    addMembersDialog.setTxtErrMsgVisibility(true);
                }
            }

        };



        AddMembersDialogClass.CustomDialogListener dialogListener=new AddMembersDialogClass.CustomDialogListener() {
            @Override
            public void onAddButtonClickListener(View v,String phone) {

                AddSingleMemberToGroup(phone);

                addMembersDialog.dismiss();

                SingleGroupNameData tempData=new SingleGroupNameData(phone,nameHashMap.get(phone),false);
                tempData.setYou(false);
                //arrAdapter.add(tempData);

            }
            @Override
            public void onTextChanged(String phone) {
                Log.d("data ha",myMemHashMap.toString());
                if(myMemHashMap.containsKey(phone)){
                    addMembersDialog.setTxtErrMsg("already added to the List");
                    addMembersDialog.setTxtErrMsgVisibility(true);
                }else{
                    verifyPhone(phone);
                }
            }
        };
        addMembersDialog.setMyDialogListener(dialogListener);
        addMembersDialog.show();

    }

    public void AddSingleMemberToGroup(String phone){
        timeInMillis = System.currentTimeMillis();
        timeinMillisString = Long.toString(timeInMillis);

        mygroupReference.child(GroupId).child("chat").child(timeinMillisString).child("1").child("added").child(phone).setValue(admin);
        mygroupReference.child(GroupId).child("lastmsg").setValue(timeinMillisString);

        HashMap<String,Object> tempHashMap=new HashMap<>();
        tempHashMap.put("name",nameHashMap.get(phone));
        tempHashMap.put("time",timeinMillisString);
        mygroupReference.child(GroupId).child("members").child(phone).setValue(tempHashMap);

        HashMap<String, Object> temp1 = new HashMap<>();
        temp1.put("groupid", GroupId);
        temp1.put("phone", admin);
        myNotificationReference.child(phone).child("notification").child(timeinMillisString).child("1").child("added").setValue(temp1);


        HashMap<String, Object> group = new HashMap<>();
        group.put("time", timeinMillisString);
        HashMap<String, Object> subgroup = new HashMap<>();

        HashMap<String, Object> temp4 = new HashMap<>();
        temp4.put("status","active");

        subgroup.put("1",temp4);
        group.put("status",subgroup);
        myNotificationReference.child(phone).child("groups").child(GroupId).setValue(group);
    }

    public void ReloadScreen(){
        if(groupNameEventListener!=null) {
            mygroupReference.child(GroupId).child("groupname").removeEventListener(groupNameEventListener);
            groupNameEventListener=null;
        }
        if(memberEventListener!=null){
            mygroupReference.child(GroupId).child("members").removeEventListener(memberEventListener);
            memberEventListener=null;
        }
        if(adminEventListener!=null){
            mygroupReference.child(GroupId).child("admin").removeEventListener(adminEventListener);
            adminEventListener=null;
        }
        StartApp();

    }

    public void IntentToStart(){
        Intent in=new Intent(Group_Info_Activity.this,ChatListActivity.class);
        //Intent in=new Intent(RegisterActivity.this,MapsActivity.class);
        in.putExtra("value",0);
        in.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(in);
        Group_Info_Activity.this.finish();
    }

    public void Exit(String phone,String mode,String adminphone){
        mygroupReference.child(GroupId).child("members").child(phone).setValue(null);
        timeInMillis = System.currentTimeMillis();
        timeinMillisString = Long.toString(timeInMillis);
        mygroupReference.child(GroupId).child("chat").child(timeinMillisString).child("1").child(mode).child(phone).setValue(adminphone);
        mygroupReference.child(GroupId).child("lastmsg").setValue(timeinMillisString);
        HashMap<String,Object> temp=new HashMap<>();
        temp.put("groupid",GroupId);
        temp.put("phone",adminphone);
        myNotificationReference.child(phone).child("notification").child(timeinMillisString).child("1").child(mode).setValue(temp);
        HashMap<String,Object> temp2=new HashMap<>();
        temp2.put("status","inactive");
        temp2.put("time",timeinMillisString);
        temp2.put("groupname",GroupName);
        myNotificationReference.child(phone).child("groups").child(GroupId).child("status").setValue(null);
        myNotificationReference.child(phone).child("groups").child(GroupId).child("status").child("2").setValue(temp2);

        if(adminphone.equals(phone)){
            GroupStatus=Constants.group_status_InActive;
            InActiveStatusTime=timeinMillisString;
            InActiveGroupName=GroupName;
            ReloadScreen();
        }


    }

    public void changeGroupNAme(String name){
        mygroupReference.child(GroupId).child("groupname").setValue(name);
    }




    public void RemoveFromGroup(final int position){

        AlertDialog.Builder builder = new AlertDialog.Builder(Group_Info_Activity.this);
        builder.setMessage(" do you want to remove ?")
                .setCancelable(true)
                .setTitle("Remove Participant")
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    public void onClick(final DialogInterface dialog, final int id) {
                        SingleGroupNameData temp=arrAdapter.getItem(position);

                        //myMemHashMap.remove(temp.getMemPhone());

                        Exit(temp.getMemPhone(),"removed",myPhone);

                        //arrAdapter.remove(temp);
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    public void onClick(final DialogInterface dialog, final int id) {

                    }
                });

        builder.create().show();

    }


    public void MakeAdmin(final int position){
        AlertDialog.Builder builder = new AlertDialog.Builder(Group_Info_Activity.this);
        builder.setMessage("to make others as admin , you will no longer be a admin to this group")
                .setCancelable(true)
                .setTitle("Make Admin")
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    public void onClick(final DialogInterface dialog, final int id) {
                        changeAdmin(position);
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    public void onClick(final DialogInterface dialog, final int id) {
                        dialog.dismiss();
                    }
                });
        builder.create().show();
    }

    public void changeAdmin(int position){
        timeInMillis = System.currentTimeMillis();
        timeinMillisString = Long.toString(timeInMillis);

        arrAdapter.getItem(position).setAdmin(true);
        SingleGroupNameData tempItem=arrAdapter.getItem(position);
        tempItem.setAdmin(true);
        arrAdapter.getItem(myPosition).setAdmin(false);
        arrAdapter.notifyDataSetChanged();
        mygroupReference.child(GroupId).child("admin").setValue(tempItem.getMemPhone());

        mygroupReference.child(GroupId).child("chat").child(timeinMillisString).child("1").child("changedadmin").child(tempItem.getMemPhone()).setValue(admin);
        mygroupReference.child(GroupId).child("lastmsg").setValue(timeinMillisString);

        HashMap<String, Object> temp1 = new HashMap<>();
        temp1.put("groupid", GroupId);
        temp1.put("phone", admin);
        myNotificationReference.child(tempItem.getMemPhone()).child("notification").child(timeinMillisString).child("1").child("added").setValue(temp1);


        arrAdapter.remove(arrAdapter.getItem(0));
        //setListViewHeightBasedOnChildren(lstmembers);

        myPosition--;
        admin=tempItem.getMemPhone();

    }

    public static void setListViewHeightBasedOnChildren(ListView listView) {
        ListAdapter listAdapter = listView.getAdapter();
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

    @Override
    protected void onResume() {
        super.onResume();
        ProjectApp1.activityNumber=3;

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
    protected void onDestroy() {
        super.onDestroy();
        if(groupNameEventListener!=null) {
            mygroupReference.child(GroupId).child("groupname").removeEventListener(groupNameEventListener);
            Log.d("data","info _   destroyed");
        }
        if(memberEventListener!=null){
            mygroupReference.child(GroupId).child("members").removeEventListener(memberEventListener);
            Log.d("data","info _   destroyed for mem");
        }
        if(adminEventListener!=null){
            mygroupReference.child(GroupId).child("admin").removeEventListener(adminEventListener);
        }
    }


    public void verifyPhone(final String phn){

        try{

            myRegReference.child(phn).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {

                    Log.d("data sn",dataSnapshot.toString());

                    if(dataSnapshot.hasChild("name")){

                        memberName= (String) dataSnapshot.child("name").getValue();
                        memberPhone=phn;
                        nameHashMap.put(memberPhone,memberName);
                        b=true;
                        Log.d("data","contain"+memberName+memberPhone);

                    }else{
                        b=false;
                        Log.d("data","not contain"+phn);
                    }
                    Message isRegisteredmsg=handler.obtainMessage();
                    isRegisteredmsg.obj=b;
                    isRegisteredmsg.arg1=10;

                    handler.sendMessage(isRegisteredmsg);
                    myRegReference.removeEventListener(this);
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {

                }
            });

        }catch (Exception e){
            b=false;

            e.printStackTrace();
        }
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        check();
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

    public void setActionBar(String heading) {

        ActionBar actionBar = getSupportActionBar();

        actionBar.setHomeButtonEnabled(true);
        actionBar.setDisplayHomeAsUpEnabled(true);

        actionBar.setTitle(heading);
        actionBar.show();

    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()){
            case android.R.id.home:
                finish();
                break;
        }
        return super.onOptionsItemSelected(item);
    }
}