package com.example.chart_android.Activity;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_Userdetails;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiClient;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.NetworkUtils;
import com.mannan.translateapi.Language;
import com.mannan.translateapi.TranslateAPI;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Activity_SettingsInfo extends Activity implements View.OnClickListener {
    private CircleImageView img_nav_user;
    private TextView username, mobilenumber, organization_name, txt_selected_language;
    private LinearLayout layout_language;
    private ImageView iv_back, img_toolheader;
    private ApiInterface api_service_new;
    Model_Userdetails.UserData userData;
    Model_LoginUserDetails userDetails;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settinginfo);

        img_nav_user = (CircleImageView) findViewById(R.id.img_nav_user);
        username = (TextView) findViewById(R.id.username);
        mobilenumber = (TextView) findViewById(R.id.mobilenumber);
        organization_name = (TextView) findViewById(R.id.organization_name);
        txt_selected_language = (TextView) findViewById(R.id.txt_selected_language);
        layout_language = (LinearLayout) findViewById(R.id.layout_language);
        iv_back = (ImageView) findViewById(R.id.iv_back);
        img_toolheader = (ImageView) findViewById(R.id.toolheader);

        iv_back.setOnClickListener(this);
        layout_language.setOnClickListener(this);

        userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(Activity_SettingsInfo.this);
        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
        } else if (userDetails != null && userDetails.getToken() != null) {
            Log.i("User_token :", userDetails.getToken());
            GetUserDetailsApi(userDetails.getToken());
        }
    }

    // user details api
    public void GetUserDetailsApi(String token) {
        final ProgressDialog pDialog = new ProgressDialog(Activity_SettingsInfo.this);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_Userdetails> call = api_service_new.UserDetails("Bearer " + token);
        call.enqueue(new Callback<Model_Userdetails>() {
            @Override
            public void onResponse(Call<Model_Userdetails> call, Response<Model_Userdetails> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        pDialog.dismiss();
                        userData = response.body().getUser_data();
                        SharedPreferenceFactory.getSharedPreference().SaveUserDetailsInfo(Activity_SettingsInfo.this, userData);

                        String selectedLanguage = SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(Activity_SettingsInfo.this);
                        if(selectedLanguage == null || selectedLanguage.isEmpty()) {
                            selectedLanguage = "en";
                        }
                        // without work translator api
                        if (selectedLanguage.equals("hi")) {
                            txt_selected_language.setText("हिंदी");
                        } else if (selectedLanguage.equals("te")) {
                            txt_selected_language.setText("తెలుగు");
                        } else if (selectedLanguage.equals("kn")) {
                            txt_selected_language.setText("ಕನ್ನಡ");
                        } else if (selectedLanguage.equals("bn")) {
                            txt_selected_language.setText("বাংলা");
                        } else if (selectedLanguage.equals("ja")) {
                            txt_selected_language.setText("日本人");
                        } else if (selectedLanguage.equals("ur")) {
                            txt_selected_language.setText("اردو");
                        } else if (selectedLanguage.equals("ar")) {
                            txt_selected_language.setText("عربي");
                        }  else if (selectedLanguage.equals("ta")) {
                            txt_selected_language.setText("தமிழ்");
                        }  else if (selectedLanguage.equals("gu")) {
                            txt_selected_language.setText("ગુજરાતી");
                        }else {
                            txt_selected_language.setText("English");
                        }

                        username.setText("" + userData.getFirst_name() + " " + userData.getLast_name());
                        mobilenumber.setText("" + userData.getMobile_number());
                        organization_name.setText("" + userDetails.getData().getOrganization_name());

                        if (userData.getPhoto() != null) {
                            Glide.with(Activity_SettingsInfo.this)
                                    .load(userData.getPhoto())
                                    .placeholder(R.drawable.healthe_app)
                                    .error(R.drawable.healthe_app)
                                    .into(img_nav_user);
                        }

                        // if translator api work means
                       /* try {
                            if (userData != null) {
                                if (userData.getFirst_name() != null && userData.getLast_name() != null) {
                                    TranslateAPI translateAPI = new TranslateAPI(Language.AUTO_DETECT, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(Activity_SettingsInfo.this),
                                            userData.getFirst_name() + "," + userData.getLast_name() + "," + userDetails.getData().getOrganization_name());

                                    translateAPI.setTranslateListener(new TranslateAPI.TranslateListener() {
                                        @Override
                                        public void onSuccess(String translatedText) {
                                            String strSplit[] = translatedText.split("[\\、,・]");

                                            if (SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(Activity_SettingsInfo.this).equals("en")) {
                                                txt_selected_language.setText("English");
                                            } else if (SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(Activity_SettingsInfo.this).equals("hi")) {
                                                txt_selected_language.setText("हिंदी");
                                            } else if (SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(Activity_SettingsInfo.this).equals("te")) {
                                                txt_selected_language.setText("తెలుగు");
                                            } else if (SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(Activity_SettingsInfo.this).equals("kn")) {
                                                txt_selected_language.setText("ಕನ್ನಡ");
                                            } else if (SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(Activity_SettingsInfo.this).equals("bn")) {
                                                txt_selected_language.setText("বাংলা");
                                            } else if (SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(Activity_SettingsInfo.this).equals("ja")) {
                                                txt_selected_language.setText("日本人");
                                            } else {
                                                txt_selected_language.setText("English");
                                            }

                                            username.setText("" + strSplit[0] + " " + strSplit[1]);
                                            mobilenumber.setText("" + userData.getMobile_number());
                                            organization_name.setText("" + strSplit[2]);

                                            if (userData.getPhoto() != null) {
                                                Glide.with(Activity_SettingsInfo.this)
                                                        .load(userData.getPhoto())
                                                        .placeholder(R.drawable.healthe_app)
                                                        .error(R.drawable.healthe_app)
                                                        .into(img_nav_user);
                                            }
                                        }

                                        @Override
                                        public void onFailure(String ErrorText) {
                                            Log.i("Error :", ErrorText);

                                            if (SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(Activity_SettingsInfo.this).equals("en")) {
                                                txt_selected_language.setText("English");
                                            } else if (SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(Activity_SettingsInfo.this).equals("hi")) {
                                                txt_selected_language.setText("हिंदी");
                                            } else if (SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(Activity_SettingsInfo.this).equals("te")) {
                                                txt_selected_language.setText("తెలుగు");
                                            } else if (SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(Activity_SettingsInfo.this).equals("kn")) {
                                                txt_selected_language.setText("ಕನ್ನಡ");
                                            } else if (SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(Activity_SettingsInfo.this).equals("bn")) {
                                                txt_selected_language.setText("বাংলা");
                                            } else if (SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(Activity_SettingsInfo.this).equals("ja")) {
                                                txt_selected_language.setText("日本人");
                                            } else {
                                                txt_selected_language.setText("English");
                                            }

                                            username.setText("" + userData.getFirst_name() + " " + userData.getLast_name());
                                            mobilenumber.setText("" + userData.getMobile_number());
                                            organization_name.setText("" + userDetails.getData().getOrganization_name());

                                            if (userData.getPhoto() != null) {
                                                if (Activity_SettingsInfo.this != null) {
                                                    Glide.with(Activity_SettingsInfo.this)
                                                            .load(userData.getPhoto())
                                                            .placeholder(R.drawable.healthe_app)
                                                            .error(R.drawable.healthe_app)
                                                            .into(img_nav_user);
                                                }
                                            }
                                        }
                                    });
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }*/

                    } else if (status == 400) {
                        pDialog.dismiss();
                    }else if(status == 500){
                        pDialog.dismiss();
                        Toast.makeText(Activity_SettingsInfo.this, "Internal Server Error", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                    Toast.makeText(Activity_SettingsInfo.this, "Internal Server Error", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Model_Userdetails> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(Activity_SettingsInfo.this, "" + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(Activity_SettingsInfo.this, Activity_Dashboard.class);
        startActivity(intent);
        finish();
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.iv_back) {
            Intent intent = new Intent(Activity_SettingsInfo.this, Activity_Dashboard.class);
            startActivity(intent);
            finish();
        } else if (v.getId() == R.id.layout_language) {
            Intent language_intent = new Intent(Activity_SettingsInfo.this, Activity_MultiLangauge.class);
            language_intent.putExtra("IsLanguage", "IsLanguage");
            startActivity(language_intent);
            finish();
        }
    }

}
