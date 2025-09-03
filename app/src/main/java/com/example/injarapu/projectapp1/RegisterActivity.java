package com.example.injarapu.projectapp1;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.location.LocationManager;
import android.support.annotation.NonNull;
import android.support.design.widget.Snackbar;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.concurrent.TimeUnit;

import components.InternetReceiver;
import components.myUtilityClass;

public class RegisterActivity extends AppCompatActivity implements InternetReceiver.ConnectivityReceiverListener{

    EditText edtphn,edtname,edtotp;
    Button btnverify,btnback;
    FirebaseUser myUser;
    String Phone,name;

    ProgressDialog myDialog;
    String myID;
    PhoneAuthProvider.ForceResendingToken mytoken;
    PhoneAuthCredential credential;
    FirebaseAuth mauth;
    FirebaseDatabase myRegistereddatabase;
    DatabaseReference myRegReference;

    InternetReceiver myreceiver;

    boolean isDataConnected=false;

    Snackbar snackbar;

    boolean b;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        edtphn=(EditText)findViewById(R.id.edtregphn);
        edtname=(EditText)findViewById(R.id.edtregname);
        edtotp=(EditText)findViewById(R.id.edtregotp);
        mauth=FirebaseAuth.getInstance();
        mauth.setLanguageCode("fr");
        btnverify=(Button)findViewById(R.id.btnverify);
        btnback=(Button)findViewById(R.id.btnback);
        myDialog=new ProgressDialog(this);


        myUser=FirebaseAuth.getInstance().getCurrentUser();
        edtotp.setVisibility(View.GONE);

        myRegistereddatabase=FirebaseDatabase.getInstance();
        myRegReference=myRegistereddatabase.getReference("Registered");

        snackbar=Snackbar.make(findViewById(R.id.register_layout) , "No internet connection!",Snackbar.LENGTH_INDEFINITE);
        TextView t=(TextView) snackbar.getView().findViewById(android.support.design.R.id.snackbar_text);
        t.setTextColor(Color.YELLOW);

        if(myUser!= null){
            IntentTo(0);
        }



        btnback.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {


                edtphn.setVisibility(View.VISIBLE);
                edtname.setVisibility(View.VISIBLE);
                edtotp.setVisibility(View.GONE);
                btnback.setVisibility(View.GONE);
                btnverify.setText("verify");

            }
        });

        btnverify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if(isDataConnected){
                    if (btnverify.getText().equals("verify")) {
                        if (edtphn.getText().length() == 10) {
                            edtphn.setVisibility(View.GONE);
                            edtname.setVisibility(View.GONE);
                            edtotp.setVisibility(View.VISIBLE);
                            btnback.setVisibility(View.VISIBLE);
                            btnverify.setText("confirm");

                            verifyPhone();
                        } else {
                            Toast.makeText(RegisterActivity.this, "invalid phone number", Toast.LENGTH_SHORT).show();
                        }

                    }else {

                        myDialog.setMessage("processing...");
                        myDialog.setCancelable(false);
                        myDialog.show();
                        try {

                            if(edtotp.getText().length()!=6){
                                Toast.makeText(RegisterActivity.this, "invalid otp length", Toast.LENGTH_SHORT).show();
                                myDialog.cancel();
                            }
                            else {
                                credential = PhoneAuthProvider.getCredential(myID, edtotp.getText().toString());
                                if (credential != null) {
                                    SignIn(credential);
                                } else {
                                    myDialog.cancel();
                                    Toast.makeText(RegisterActivity.this, "you entered otp is incorrect", Toast.LENGTH_SHORT).show();
                                }
                            }
                        }catch (Exception e){
                            Toast.makeText(RegisterActivity.this, "you entered otp is incorrect", Toast.LENGTH_SHORT).show();
                        }

                    }
                }else{


                }



            }
        });



    }



    private void verifyPhone(){

        Phone=edtphn.getText().toString();
        name=edtname.getText().toString();

        PhoneAuthProvider.getInstance().verifyPhoneNumber("+91"+edtphn.getText().toString(), 60, TimeUnit.SECONDS, this,
                new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                    @Override
                    public void onVerificationCompleted(PhoneAuthCredential phoneAuthCredential) {

                        SignIn(phoneAuthCredential);
                    }

                    @Override
                    public void onVerificationFailed(FirebaseException e) {
                        Toast.makeText(RegisterActivity.this, "error in verification", Toast.LENGTH_SHORT).show();
                        e.printStackTrace();
                    }

                    @Override
                    public void onCodeSent(String s, PhoneAuthProvider.ForceResendingToken forceResendingToken) {
                        super.onCodeSent(s, forceResendingToken);
                        Toast.makeText(RegisterActivity.this, "code sent", Toast.LENGTH_SHORT).show();
                        myID=s;
                        mytoken=forceResendingToken;
                        //Toast.makeText(RegisterActivity.this, s+"\n"+mytoken.toString(), Toast.LENGTH_SHORT).show();

                    }
                }
        );
    }

    public void SignIn(PhoneAuthCredential credential){

        mauth.signInWithCredential(credential).addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if(task.isSuccessful()){
                    myDialog.cancel();
                    Toast.makeText(RegisterActivity.this, "login successful", Toast.LENGTH_SHORT).show();
                    FirebaseUser user=task.getResult().getUser();
                    IntentTo(10);
                }else{
                    myDialog.cancel();
                }
            }
        });
    }
    public void IntentTo(int i){
        if(i==10){
            SharedPreferences mypreference=getApplicationContext().getSharedPreferences("phone.txt", MODE_PRIVATE);
            Phone=FirebaseAuth.getInstance().getCurrentUser().getPhoneNumber();
            mypreference.edit().putString("phone", Phone)
                    .putString("name",name).commit();

            InsertToDataBase(name);

        }

        Intent in=new Intent(RegisterActivity.this,ChatListActivity.class);
         //Intent in=new Intent(RegisterActivity.this,MapsActivity.class);
        in.putExtra("value",i);
        startActivity(in);
        finish();
    }

    public void InsertToDataBase(final String name){
        myRegReference.child(Phone).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                if(dataSnapshot.hasChild("name")){
                    b=true;

                }else{
                    b=false;
                }
                if (b==false){
                    myRegReference.child(Phone).child("name").setValue(name);
                }

           }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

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
}
