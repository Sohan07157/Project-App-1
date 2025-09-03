package components;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Message;
import android.provider.ContactsContract;
import android.util.Log;

import com.example.injarapu.projectapp1.AddMembersActivity;
import com.example.injarapu.projectapp1.ContactsActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;

/**
 * Created by Injarapu on 24/4/2018.
 */

public class ContactsThread extends Thread {
    Context context;
    Cursor c;

    ContactClass temp;

    int i=0;

    boolean loading=true;



    boolean fromonline;

    int activity_number=0;

    SharedPreferences myContactPreference;

    public ContactsThread(Context context,Cursor c,boolean fromOnline,int activity_number,SharedPreferences myContactPreference){

        this.c=c;
        this.context=context;

        this.myContactPreference=myContactPreference;

        this.activity_number=activity_number;
        this.fromonline=fromOnline;

    }

    @Override
    public void run() {

        if (loading) {
            if ((c != null ? c.getCount() : 0) > 0) {


                //tempcontactdisplay(c);
                while (!c.isAfterLast()) {
                    getList();
                    break;
                }
                if (c.isAfterLast()) {
                    c.close();

                }


            }


        }
    }

    public  void getList(){


        while (c.moveToNext()) {





            String id, name, phone;

            id = c.getString(c.getColumnIndex(ContactsContract.Contacts._ID));
            name = c.getString(c.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME));


            if (c.getInt(c.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER)) > 0) {

                String[] pProjection = {ContactsContract.CommonDataKinds.Phone.NUMBER};
                Cursor phonecursor = context.getContentResolver().query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, pProjection, ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = ?",
                        new String[]{id}, null);
                //tempshownumber(phonecursor);


                while(phonecursor.moveToNext()){
                    phone=phonecursor.getString(phonecursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER));
                    temp = new ContactClass(name, phone);

                    if(fromonline) {
                        new verifyThread(temp,activity_number).start();
                    }else {


                        new VerifyPreference(activity_number,temp,myContactPreference).start();
                    }
                }

                phonecursor.close();






                // adapter.add(temp);

            }


        }

        if(c.isAfterLast()){


            loading=false;
            Message msg = Message.obtain();

            if (temp!=null){
                msg.arg1=10;
                msg.obj=temp;
            }else{
                msg.arg1=5;
                msg.obj="";
            }

            if(activity_number==10) {
                ContactsActivity.myHandler.sendMessage(msg);
            }else if(activity_number==20){
                AddMembersActivity.myHandler.sendMessage(msg);
            }
        }

    }



}
class verifyThread extends  Thread {
    DatabaseReference myRegReference;
    boolean b = false;
    ContactClass contactClass;
    String tempPhone;
    FirebaseDatabase database;
    HashMap<String, String> myHash;

    int activity_number;

    public verifyThread(ContactClass contactClass,int activity_number) {

        this.contactClass = contactClass;
        myHash = new HashMap<>();
        this.activity_number=activity_number;
    }

    @Override
    public void run() {
        //verifyPhone(contactClass.getPhone());

        tempPhone = contactClass.getPhone();
        //Log.d("da con", tempPhone);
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

            if (tempPhone.length() == 13) {
                verifyPhone(tempPhone, contactClass);

            }
        }

    }


    public void verifyPhone(final String phn, final ContactClass contactClass) {

        try {

            database = FirebaseDatabase.getInstance();
            myRegReference = database.getReference("Registered");

            myRegReference.child(phn).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {

                    // Log.d("data sn",dataSnapshot.toString());


                    if (dataSnapshot.hasChild("name")) {

                        String memberName = (String) dataSnapshot.child("name").getValue();
                        String memberPhone = phn;
                        //nameHashMap.put(memberPhone,memberName);
                        b = true;
                        Log.d("data", "contain" + memberName + memberPhone);

                    } else {
                        b = false;
                        //Log.d("data","not contain"+phn);
                    }
                    Message isRegisteredmsg = Message.obtain();

                    if (b) {

                        contactClass.setCrtPhone(phn);

                        isRegisteredmsg.arg1 = 20;
                        isRegisteredmsg.obj = (Object) contactClass;
                    } else {

                        isRegisteredmsg.arg1 = 30;
                        isRegisteredmsg.obj = (Object) contactClass;
                    }


                    if(activity_number==10){

                        ContactsActivity.myHandler.sendMessage(isRegisteredmsg);
                    }

                    myRegReference.removeEventListener(this);
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {
                    // Log.d("d1","...");
                }
            });
            //Log.d("d","...");

        } catch (Exception e) {
            b = false;

            e.printStackTrace();
        }
    }
}