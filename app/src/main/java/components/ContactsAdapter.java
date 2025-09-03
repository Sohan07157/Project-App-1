package components;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.view.LayoutInflater;
import android.widget.ArrayAdapter;
import com.example.injarapu.projectapp1.R;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
/**
 * Created by Injarapu on 23/4/2018.
 */

public class ContactsAdapter extends ArrayAdapter<ContactClass> {
    LayoutInflater layoutInflater;
    Context context;

    boolean b;

    public ContactsAdapter(Context context,boolean b){
        super(context, R.layout.single_contact_layout);
        this.context=context;
        this.b=b;
    }


    @Override
    public int getCount() {
        return super.getCount();
    }



    @NonNull
    @Override
    public View getView(final int position, @Nullable View convertView, @NonNull ViewGroup parent) {


        layoutInflater=(LayoutInflater) getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);


        if(convertView==null) {
            convertView = layoutInflater.inflate(R.layout.single_contact_layout, parent, false);

        }

        TextView nametxt=(TextView)convertView.findViewById(R.id.txtname);
        TextView phonetxt=(TextView)convertView.findViewById(R.id.txtnumber);
        CheckBox chkselect=(CheckBox)convertView.findViewById(R.id.chklist);




        nametxt.setText(getItem(position).getName());
        phonetxt.setText(getItem(position).getPhone());
        chkselect.setChecked(getItem(position).isSelected());

        chkselect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(getItem(position).isSelected())
                {
                    getItem(position).setSelected(false);
                }
                else{
                    getItem(position).setSelected(true);
                }
            }
        });
        if(!b){
            chkselect.setVisibility(View.GONE);
        }

        return convertView;
    }

    @Override
    public void add(ContactClass object) {
        super.add(object);
    }

    @Override
    public void clear() {
        super.clear();
    }


}
