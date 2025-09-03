package com.example.injarapu.projectapp1;

import android.app.Application;
import android.widget.Toast;

import com.google.firebase.database.FirebaseDatabase;

/**
 * Created by Injarapu on 11/3/2018.
 */

public class ProjectApp1 extends Application {

    public static int activityNumber;

    @Override
    public void onCreate() {
        super.onCreate();
        FirebaseDatabase.getInstance().setPersistenceEnabled(true);

    }

}
