package com.example.injarapu.projectapp1;

import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Calendar;


public class FirebaseTestActivity extends AppCompatActivity {
    DatabaseReference myMapReference;
    FirebaseDatabase mymapDatabase;
    ListView listView;
    Button btnload,btnbefore;
    ArrayAdapter<String> arrayAdapter;



    int size=0;
    String LastKey,myLast;

    String FirstKey;

    DatabaseReference mygroupReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_firebase_test);


        listView=(ListView)findViewById(R.id.lstmap);
        btnload=(Button)findViewById(R.id.btnload);
        arrayAdapter=new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1);
        mymapDatabase = FirebaseDatabase.getInstance();
        myMapReference = mymapDatabase.getReference("maps");
        myMapReference.keepSynced(true);
        btnbefore=(Button)findViewById(R.id.btnbefore);

        listView.setAdapter(arrayAdapter);


        btnload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                de(5);
            }
        });

        btnbefore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                before(20);
            }
        });






     /*   myMapReference.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(DataSnapshot dataSnapshot, String s) {
                String key = dataSnapshot.getKey();
                String time=dataSnapshot.child("pointTime").getValue().toString();

                arrayAdapter.add(key+"\n"+time);
            }

            @Override
            public void onChildChanged(DataSnapshot dataSnapshot, String s) {

            }

            @Override
            public void onChildRemoved(DataSnapshot dataSnapshot) {

            }

            @Override
            public void onChildMoved(DataSnapshot dataSnapshot, String s) {

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });*/




        mygroupReference = mymapDatabase.getReference("groupchat");
        mygroupReference.keepSynced(true);





        mygroupReference.orderByValue().limitToFirst(1).addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(DataSnapshot dataSnapshot, String s) {
                FirstKey=dataSnapshot.getKey();
                Log.d("data first key",FirstKey);
                mygroupReference.removeEventListener(this);
            }

            @Override
            public void onChildChanged(DataSnapshot dataSnapshot, String s) {

            }

            @Override
            public void onChildRemoved(DataSnapshot dataSnapshot) {

            }

            @Override
            public void onChildMoved(DataSnapshot dataSnapshot, String s) {

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });







        /*mygroupReference.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(DataSnapshot dataSnapshot, String s) {
                String num[] = new String[3];

                int i = 0;
                String msgphone = null;
                String time = null;
                for (DataSnapshot temp : dataSnapshot.getChildren()) {


                    if (i == 0) {
                        msgphone = temp.getKey();
                        time = dataSnapshot.getKey();
                    }
                    num[i] = temp.getValue().toString();
                    i++;


                }


                arrayAdapter.add(msgphone+"\n"+getTimeInFormat(Long.parseLong(time))+"\n"+num[0]);

            }

            @Override
            public void onChildChanged(DataSnapshot dataSnapshot, String s) {

            }

            @Override
            public void onChildRemoved(DataSnapshot dataSnapshot) {

            }

            @Override
            public void onChildMoved(DataSnapshot dataSnapshot, String s) {

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });*/

    }


    public static String getTimeInFormat(long timeInMillis)
    {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTimeInMillis(timeInMillis);
        SimpleDateFormat dateFormat = new SimpleDateFormat(
                "dd/MM/yyyy hh:mm:ss a");
        String ts = dateFormat.format(cal1.getTime()).toString();
        return ts;
    }



    public void de(int i){




        mygroupReference.orderByKey().limitToLast(2).addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(DataSnapshot dataSnapshot, String s) {
                String num[] = new String[3];

                int i = 0;
                String msgphone = null;
                String time = null;
                for (DataSnapshot temp : dataSnapshot.getChildren()) {


                    if (i == 0) {
                        msgphone = temp.getKey();
                        time = dataSnapshot.getKey();
                    }
                    num[i] = temp.getValue().toString();
                    i++;


                }

                if(size==0){
                    LastKey=dataSnapshot.getKey();
                }

                size++;

                arrayAdapter.add(msgphone+"\n"+getTimeInFormat(Long.parseLong(time))+"\n"+num[0]);

            }

            @Override
            public void onChildChanged(DataSnapshot dataSnapshot, String s) {
                Toast.makeText(FirebaseTestActivity.this, "chaged..."+s, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onChildRemoved(DataSnapshot dataSnapshot) {
                Toast.makeText(FirebaseTestActivity.this, "removed...", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onChildMoved(DataSnapshot dataSnapshot, String s) {

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });


    }
    public void before(int n){
        size=0;
        mygroupReference.orderByKey().endAt(LastKey).limitToLast(20).addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(DataSnapshot dataSnapshot, String s) {
                String num[] = new String[3];

                int i = 0;
                String msgphone = null;
                String time = null;
                for (DataSnapshot temp : dataSnapshot.getChildren()) {


                    if (i == 0) {
                        msgphone = temp.getKey();
                        time = dataSnapshot.getKey();
                    }
                    num[i] = temp.getValue().toString();
                    i++;


                }

                if(size==0){
                    myLast=LastKey;
                    LastKey=dataSnapshot.getKey();
                    if(LastKey.equals(FirstKey)){
                        Log.d("data serach ......","finished");
                    }
                }

                if(dataSnapshot.getKey().equals(myLast)){

                }else{
                    arrayAdapter.insert(msgphone+"\n"+getTimeInFormat(Long.parseLong(time))+"\n"+num[0],size);
                }


                size++;


            }

            @Override
            public void onChildChanged(DataSnapshot dataSnapshot, String s) {

            }

            @Override
            public void onChildRemoved(DataSnapshot dataSnapshot) {

            }

            @Override
            public void onChildMoved(DataSnapshot dataSnapshot, String s) {

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
    }
}
