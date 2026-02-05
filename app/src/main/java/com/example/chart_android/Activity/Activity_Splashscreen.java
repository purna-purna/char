package com.example.chart_android.Activity;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.example.chart_android.Models.Model_LoginCredentials;
import com.example.chart_android.R;
import com.example.chart_android.Storage.PrefManager;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.nabinbhandari.android.permissions.PermissionHandler;
import com.nabinbhandari.android.permissions.Permissions;

import java.util.ArrayList;

import pl.droidsonroids.gif.GifImageView;

public class Activity_Splashscreen extends Activity {
    private ImageView splash_img;
    private GifImageView splash_img1;
    private TextView txt_tittle;

    protected int splashTime = 2500;
    PrefManager prefManager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splashscreen);

        //      splash_img = (ImageView)findViewById(R.id.splash_img);
        splash_img1 = (GifImageView) findViewById(R.id.gifImage);
        //    txt_tittle = (TextView) findViewById(R.id.txt_tittle);

      /*  Animation myFadeInAnimation = AnimationUtils.loadAnimation(this, R.anim.splash_fadout);
        splash_img.startAnimation(myFadeInAnimation);

        Animation animFadeout = AnimationUtils.loadAnimation(getApplicationContext(),
                R.anim.downtoup);
        txt_tittle.startAnimation(animFadeout);

        RotateAnimation rotate = new RotateAnimation(0f, 720f, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        rotate.setDuration(2000);
        rotate.setInterpolator(new LinearInterpolator());
        splash_img.startAnimation(rotate);
*/
       runtimePermission();
    }

    private void runtimePermission() {
        try {
            String[] permissions = {Manifest.permission.READ_SMS,
                    Manifest.permission.RECEIVE_SMS,Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE
            ,Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE};
            Permissions.check(this, permissions, null, null, new PermissionHandler() {
                @Override
                public void onGranted() {
                    // do your task.
                    //moveToConcernedActivity(); // old
                    int secondsDelayed = 2;
                    new Handler().postDelayed(new Runnable() {
                        public void run() {
                            moveToRegisterActivity();
                        }
                    }, secondsDelayed * splashTime);
                }

                @Override
                public void onDenied(Context context, ArrayList<String> deniedPermissions) {
                    super.onDenied(context, deniedPermissions);
                    finish();
                }
            });
        } catch (Exception e) {

        }
    }

    private void moveToRegisterActivity() {
        boolean result = checkUserExists();
        prefManager = new PrefManager(this);
        Intent intent;
        if (result) {
            // intent = new Intent(Activity_Splashscreen.this, Introduction_PatientScreen.class);
            intent = new Intent(Activity_Splashscreen.this, Activity_Dashboard.class);
        } else {
            if (!prefManager.isFirstTimeLaunch()) {
                 intent = new Intent(this, Activity_Loginpage.class);
            } else {
                intent = new Intent(this, Activity_WelcomeIntroPage.class);
            }
        }
        // intent = new Intent(this, Activity_QRCode_Scan.class);
        overridePendingTransition(R.anim.open_start, R.anim.open_end);
        //intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }

    private boolean checkUserExists() {
        Model_LoginCredentials loginResult_via_user = SharedPreferenceFactory.getSharedPreference().getUserLogin(this);
        return loginResult_via_user != null;
    }

}
