package components;

import android.content.SharedPreferences;
import android.os.Message;
import android.util.Log;

import com.example.injarapu.projectapp1.AddMembersActivity;
import com.example.injarapu.projectapp1.ContactsActivity;

import java.util.HashMap;

/**
 * Created by Injarapu on 24/4/2018.
 */

public class VerifyPreference extends Thread {

    int activity_number;
    ContactClass contactClass;
    SharedPreferences myContactPreference;

    public static HashMap<String,String> myhash;

    public VerifyPreference(int activity_number, ContactClass contactClass, SharedPreferences myContactPreference) {
        this.activity_number = activity_number;
        this.contactClass = contactClass;
        this.myContactPreference = myContactPreference;
    }

    @Override
    public void run() {
        testMyPreference();
    }

    public void testMyPreference( ) {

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
                    if(myhash.containsKey(tempPhone)){



                    }else{

                        contactClass.setCrtPhone(tempPhone);

                        Message msg = Message.obtain();
                        msg.arg1=50;
                        msg.obj=contactClass;
                        //return 0;
                        if(activity_number==10) {
                            ContactsActivity.myHandler.sendMessage(msg);
                        }else if(activity_number==20){
                            AddMembersActivity.myHandler.sendMessage(msg);
                        }

                        myhash.put(tempPhone,"");
                        Log.d("da myh",myhash.toString());
                    }


                }else{
                    //return 1;
                    Message msg = Message.obtain();
                    msg.arg1=60;
                    msg.obj=contactClass;
                    //return 0;
                    if(activity_number==10) {
                        ContactsActivity.myHandler.sendMessage(msg);
                        Log.d("my hh",tempPhone);
                    }else if(activity_number==20){
                        AddMembersActivity.myHandler.sendMessage(msg);
                    }
                }
            }

        }
    }
    public String getCorrectPhone(String old) {
        String tempPhone = old;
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

            return tempPhone;
        }
        return "";
    }
}
