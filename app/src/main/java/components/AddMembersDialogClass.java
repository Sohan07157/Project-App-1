package components;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyboardShortcutGroup;
import android.view.Menu;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.injarapu.projectapp1.R;

import java.util.List;

/**
 * Created by Injarapu on 21/4/2018.
 */

public class AddMembersDialogClass extends Dialog implements View.OnClickListener {


    Context context;
    EditText edtphone;
    TextView txtErrMsg;
    Button btnAdd,btnCancle;

    public CustomDialogListener myDialogListener;

    public CustomDialogListener getMyDialogListener() {
        return myDialogListener;
    }

    public void setMyDialogListener(CustomDialogListener myDialogListener) {
        this.myDialogListener = myDialogListener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.add_members_dialog);
        edtphone=(EditText)findViewById(R.id.edtdialogphn);
        txtErrMsg=(TextView)findViewById(R.id.txtdialogerrormsg);
        btnAdd=(Button)findViewById(R.id.btndialogadd);
        btnCancle=(Button)findViewById(R.id.btndialogcancle);

        btnAdd.setOnClickListener(this);
        btnCancle.setOnClickListener(this);
        btnAdd.setClickable(false);

        edtphone.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(s.length()<10){
                    txtErrMsg.setVisibility(View.GONE);
                    btnAdd.setClickable(false);
                }
                else if(s.length()==10){
                    String phn=edtphone.getText().toString();
                   myDialogListener.onTextChanged("+91"+phn);
                }

            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    public void setTxtErrMsgVisibility(boolean b){
        if(b) {
            txtErrMsg.setVisibility(View.VISIBLE);
        }else{
            txtErrMsg.setVisibility(View.GONE);
        }
    }
    public void setTxtErrMsg(String msg){
        txtErrMsg.setText(msg);
    }
    public void setBtnAddClickable(boolean b){
        btnAdd.setClickable(b);
    }


    public AddMembersDialogClass(@NonNull Context context) {
        super(context);
        this.context=context;
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()){
            case R.id.btndialogadd:

                Log.d("data di","added");
                String phone=edtphone.getText().toString();
                myDialogListener.onAddButtonClickListener(v,"+91"+phone);
                break;
            case R.id.btndialogcancle:

                dismiss();
                break;
            default :
                    break;
        }
    }

    @Override
    public void onProvideKeyboardShortcuts(List<KeyboardShortcutGroup> data, @Nullable Menu menu, int deviceId) {

    }

    public interface CustomDialogListener{
        void onAddButtonClickListener(View v,String phone);
        void onTextChanged(String s);

    }
}
