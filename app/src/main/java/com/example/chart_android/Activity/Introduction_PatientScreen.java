package com.example.chart_android.Activity;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.example.chart_android.Models.Model_Langauge;
import com.example.chart_android.Models.Model_LanguageTranslate;
import com.example.chart_android.Models.Model_LoginCredentials;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiClient;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.DBHelper;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Storage.UserDetails;
import com.example.chart_android.Utils.Constant;
import com.example.chart_android.Utils.NetworkUtils;
import com.google.gson.Gson;
import com.mannan.translateapi.Language;
import com.mannan.translateapi.TranslateAPI;
import com.skyfishjy.library.RippleBackground;

import java.util.ArrayList;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Introduction_PatientScreen extends Activity implements View.OnClickListener {

    private RippleBackground rippleBackground;
    private CircleImageView imageView;
    private TextView text_welcome_to_healthe, text_username;
    private ImageView iv_back;
    ApiInterface api_service_new;

    String username, str_welcome = "Welcome to HEALTHe";

    Handler handler;
    Runnable runnable;

    protected int splashTime = 7500;

    private String str_image;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intro_patientscreen);

        rippleBackground = (RippleBackground) findViewById(R.id.content);
        imageView = (CircleImageView) findViewById(R.id.centerImage);
        text_welcome_to_healthe = (TextView) findViewById(R.id.text_welcome_to_healthe);
        text_username = (TextView) findViewById(R.id.text_username);
        iv_back = findViewById(R.id.iv_back);

        rippleBackground.startRippleAnimation();

        text_welcome_to_healthe.setOnClickListener(this);
        iv_back.setOnClickListener(this);

        Model_LoginUserDetails loginResult_via_user = SharedPreferenceFactory.getSharedPreference().GetUserDetails(this);
        if (loginResult_via_user != null) {
            username = loginResult_via_user.getData().getFirst_name() + " " + loginResult_via_user.getData().getLast_name();
        }

        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
        } else {
            // IsTraslator(username + " , " + str_welcome);
            text_username.setText("" + username);
            TranslateLoginPage(str_welcome);
            Translator(username);
        }

        try {
            str_image = getIntent().getStringExtra("str_image");
            if (str_image != null) {
                byte[] decodedString = Base64.decode(str_image, Base64.DEFAULT);
                Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                imageView.setImageBitmap(decodedByte);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        //int secondsDelayed = 2;
        handler = new Handler();
        runnable = new Runnable() {
            @Override
            public void run() {
                AutoMomentActivity();
            }
        };
        handler.postDelayed(runnable, splashTime);

       /* handler.postDelayed(new Runnable() {
            public void run() {
                AutoMomentActivity();
            }
        }, secondsDelayed * splashTime);*/

    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.text_welcome_to_healthe) {
            AutoMomentActivity();
        } else if (id == R.id.iv_back) {
            handler.removeCallbacksAndMessages(null);
            overridePendingTransition(R.anim.open_start, R.anim.open_end);
            Intent intent_home = new Intent(getApplicationContext(), Activity_UserSelfie.class);
            startActivity(intent_home);
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        rippleBackground.startRippleAnimation();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.open_start, R.anim.open_end);
        Intent intent_home = new Intent(getApplicationContext(), Activity_UserSelfie.class);
        startActivity(intent_home);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // SharedPreferenceFactory.getSharedPreference().clearAll(this);
        rippleBackground.stopRippleAnimation();
    }

    private void AutoMomentActivity() {
        rippleBackground.stopRippleAnimation();
        if (!NetworkUtils.isNetworkAvailable(Introduction_PatientScreen.this)) {
            Toast.makeText(this, getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
        } else {
            handler.removeCallbacks(runnable);
            Intent intent = new Intent(Introduction_PatientScreen.this, Activity_QRCode_Scan.class);
            startActivity(intent);
            finishAffinity();
        }
    }

    private void IsTraslator(String LoginDetails) {
        ArrayList<Model_Langauge> model_langauge = new ArrayList<Model_Langauge>();
        Model_Langauge modelLangauge = new Model_Langauge();
        modelLangauge.setText(LoginDetails);
        model_langauge.add(modelLangauge);
        Log.i("SelectedLan :", SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(this));
        GetTranslateApi(model_langauge, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(this));

        Gson gson1 = new Gson();
        String json1 = gson1.toJson(model_langauge);
        Log.i("Response>> ", json1);
    }

    private void GetTranslateApi(ArrayList<Model_Langauge> model_langauge, final String str_lan) {
        final ProgressDialog pDialog = new ProgressDialog(Introduction_PatientScreen.this);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClientApi().create(ApiInterface.class);
        Call<ArrayList<Model_LanguageTranslate>> stringCall = api_service_new.getTranslater("a9c26328cdmshb66469061232d52p15d8bejsne09a509abf02",
                "microsoft-translator-text.p.rapidapi.com", str_lan, "3.0", "en", model_langauge);
        stringCall.enqueue(new Callback<ArrayList<Model_LanguageTranslate>>() {
            @Override
            public void onResponse(Call<ArrayList<Model_LanguageTranslate>> call, Response<ArrayList<Model_LanguageTranslate>> response) {
                if (response.isSuccessful()) {
                    pDialog.dismiss();
                    ArrayList<Model_LanguageTranslate> res = response.body();
                    Log.i("Response_welcome_", res.toString() + " " + res.get(0).getTranslations().get(0).getText());
                    String str_translate = res.get(0).getTranslations().get(0).getText();
                    if (str_lan.equals("ja")) {
                        String strSplit[] = str_translate.split("、");
                        text_username.setText("" + strSplit[0]);
                        text_welcome_to_healthe.setText("" + strSplit[1]);
                    } else if (str_lan.equals("te") || str_lan.equals("kn")) {
                        String strSplit[] = str_translate.split("-");
                        text_username.setText("" + strSplit[0]);
                        text_welcome_to_healthe.setText("" + strSplit[1]);
                    } else {
                        String strSplit[] = str_translate.split(",");
                        text_username.setText("" + strSplit[0]);
                        text_welcome_to_healthe.setText("" + strSplit[1]);
                    }
                }
            }

            @Override
            public void onFailure(Call<ArrayList<Model_LanguageTranslate>> call, Throwable t) {
                Log.i("Response++ ", t.getMessage());
                Toast.makeText(Introduction_PatientScreen.this, "Failed :" + t.getMessage(), Toast.LENGTH_SHORT).show();
                pDialog.dismiss();
            }
        });

    }

    // final language translator
    private void TranslateLoginPage(String name) {
        TranslateAPI translateAPI = new TranslateAPI(Language.AUTO_DETECT, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(this),
                name);

        translateAPI.setTranslateListener(new TranslateAPI.TranslateListener() {
            @Override
            public void onSuccess(String translatedText) {
                Log.i("WelcomeTranslator :", translatedText);
                String strSplit[] = translatedText.split("[\\、,.]");
                text_welcome_to_healthe.setText("" + strSplit[0]);
            }

            @Override
            public void onFailure(String ErrorText) {

            }
        });
    }

    private void Translator(String name) {
        TranslateAPI translateAPI = new TranslateAPI(Language.AUTO_DETECT, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(this),
                name);

        translateAPI.setTranslateListener(new TranslateAPI.TranslateListener() {
            @Override
            public void onSuccess(String translatedText) {
                String strSplit[] = translatedText.split("[\\、,.]");
                text_username.setText("" + strSplit[0]);
            }

            @Override
            public void onFailure(String ErrorText) {

            }
        });
    }

}

