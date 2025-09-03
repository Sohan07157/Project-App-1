package com.example.injarapu.projectapp1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.w3c.dom.Text;

import components.DetailClass;

public class MainActivity extends AppCompatActivity {



    SharedPreferences myPreferences;
    SharedPreferences.Editor myEditor;

    EditText edtphone,edtname;
    Button btnRegister;


    FirebaseDatabase myphoneDatabase;
    DatabaseReference mygpnReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        myPreferences= getApplicationContext().getSharedPreferences("phone.txt", MODE_PRIVATE);
        myEditor=myPreferences.edit();


        if(myPreferences.getString("phone",null)!= null){
            String name=myPreferences.getString("name",null);
            Toast.makeText(this, "login as "+name, Toast.LENGTH_SHORT).show();
            IntentToChat();
        }else{

        }
        edtname=(EditText)findViewById(R.id.edtname);
        edtphone=(EditText)findViewById(R.id.edtphn);
        btnRegister=(Button)findViewById(R.id.btnreg);

        myphoneDatabase=FirebaseDatabase.getInstance();
//        myphoneDatabase.setPersistenceEnabled(true);
        mygpnReference=myphoneDatabase.getReference("gpn");


        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String name,phone;
                name=edtname.getText().toString();
                phone=edtphone.getText().toString();

                DetailClass mydetails=new DetailClass(phone,name);


                mygpnReference.child(name).setValue((String)phone);

                myEditor.putString("phone",phone);
                myEditor.putString("name",name);
                myEditor.commit();

                IntentToChat();


            }
        });


    }



    public void IntentToChat(){
        Intent i=new Intent(MainActivity.this,ChatActivity.class);
        startActivity(i);
    }
}
