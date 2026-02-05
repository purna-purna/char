package com.example.chart_android.Activity;

import android.app.Activity;
import android.graphics.Paint;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.example.chart_android.R;
import com.example.chart_android.Storage.DBHelper;
import com.example.chart_android.Storage.UserDetails;

import java.util.List;

public class Activity_PatientEnrollment extends Activity {

    private TextView text_forgot;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_enrollment);

        text_forgot = (TextView) findViewById(R.id.txt_forgot);
        text_forgot.setPaintFlags(text_forgot.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        DBHelper dbHelper = new DBHelper(this);
        List<UserDetails> userDetails = dbHelper.getUsers("");
        if (userDetails.size() > 0) {
            for (UserDetails details : userDetails) {
                String username = details.getUsername();
                Log.i("Patient_Data :", username);
            }
        }
    }

}
