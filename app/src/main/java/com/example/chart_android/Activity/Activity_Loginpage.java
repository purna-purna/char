package com.example.chart_android.Activity;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;

import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.example.chart_android.BroadCast.ConnectivityReceiver;
import com.example.chart_android.Models.Model_Langauge;
import com.example.chart_android.Models.Model_LanguageTranslate;
import com.example.chart_android.Models.Model_LoginCredentials;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_SendLoginUserDetails;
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

import java.util.ArrayList;

import es.dmoral.toasty.Toasty;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Activity_Loginpage extends Activity implements View.OnClickListener, ConnectivityReceiver.ConnectivityReceiverListener {

    private EditText edt_name, edt_password, edt_accesscode;
    private TextView txt_forgot, txt_login_header;
    private Button btn_login;
    String str_username, str_password, str_accesscode, str_entuname, str_entpswd, str_acccode, str_forgotpswd;
    ApiInterface api_service_new;

    ImageView show_pass_btn, show_access_btn;
    LinearLayout layout_network_hide;

    ConnectivityReceiver connectivityReceiver;
    private boolean isConnected;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loginpage);

        InitialView();

        connectivityReceiver = new ConnectivityReceiver();
        //checkConnection();
    }

    private void InitialView() {
        edt_name = (EditText) findViewById(R.id.edt_name);
        edt_password = (EditText) findViewById(R.id.edt_password);
        edt_accesscode = (EditText) findViewById(R.id.edt_accesscode);
        txt_login_header = (TextView) findViewById(R.id.txt_login_header);
        txt_forgot = (TextView) findViewById(R.id.txt_forgot);
        btn_login = (Button) findViewById(R.id.btn_login);
        layout_network_hide = findViewById(R.id.layout_network_hide);

        txt_forgot.setPaintFlags(txt_forgot.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        btn_login.setOnClickListener(this);
        txt_forgot.setOnClickListener(this);

        show_pass_btn = findViewById(R.id.show_pass_btn);
        show_access_btn = findViewById(R.id.show_access_btn);
        show_pass_btn.setOnClickListener(this);
        show_access_btn.setOnClickListener(this);

        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
        } else {
            // IsTraslator("Login,Username,Password,Access Code,Forgot Password,please enter username,please enter password, please enter accesscode");
            TranslateLoginPage();
        }

    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btn_login) {
            str_username = edt_name.getText().toString().trim();
            str_password = edt_password.getText().toString().trim();
            str_accesscode = edt_accesscode.getText().toString().trim();

            if (str_username == null || str_username.isEmpty()) {
                if (str_entuname != null) {
                    Toast.makeText(this, str_entuname, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Please enter username", Toast.LENGTH_SHORT).show();
                }
            } else if (str_password == null || str_password.isEmpty()) {
                if (str_entpswd != null) {
                    Toast.makeText(this, str_entpswd, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Please enter password", Toast.LENGTH_SHORT).show();
                }
            } else if (str_accesscode == null || str_accesscode.isEmpty()) {
                if (str_acccode != null) {
                    Toast.makeText(this, str_acccode, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Please enter access code", Toast.LENGTH_SHORT).show();
                }
            } else {
                if (NetworkUtils.isNetworkAvailable(this)) {
                    Model_SendLoginUserDetails model_sendLoginUserDetails
                            = new Model_SendLoginUserDetails(str_username, str_password, Integer.parseInt(str_accesscode));

                    SendLoginUserDetailsToServer(model_sendLoginUserDetails);
                } else {
                    Toast.makeText(this, getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
                }
            }
        } else if (v.getId() == R.id.txt_forgot) {
            //Toast.makeText(this, "Forgot password link successfully send to the register email", Toast.LENGTH_SHORT).show();
            if (str_forgotpswd != null && !str_forgotpswd.isEmpty()) {
                Toast.makeText(this, str_forgotpswd, Toast.LENGTH_SHORT).show();
            }
        } else if (v.getId() == R.id.show_pass_btn) {
            if (edt_password.getTransformationMethod().equals(PasswordTransformationMethod.getInstance())) {
                show_pass_btn.setImageResource(R.drawable.ic_show_eye);
                //Show Password
                edt_password.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            } else {
                show_pass_btn.setImageResource(R.drawable.ic_hide_eye);
                //Hide Password
                edt_password.setTransformationMethod(PasswordTransformationMethod.getInstance());
            }
        } else if (v.getId() == R.id.show_access_btn) {
            if (edt_accesscode.getTransformationMethod().equals(PasswordTransformationMethod.getInstance())) {
                show_access_btn.setImageResource(R.drawable.ic_show_eye);
                //Show Password
                edt_accesscode.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            } else {
                show_access_btn.setImageResource(R.drawable.ic_hide_eye);
                //Hide Password
                edt_accesscode.setTransformationMethod(PasswordTransformationMethod.getInstance());
            }
        }
    }
    public void InsertUserToDB(UserDetails userDetails) {
        DBHelper.getInstance(this).AddUser(userDetails);
    }

    private void IsTraslator(String LoginDetails) {
        ArrayList<Model_Langauge> model_langauge = new ArrayList<Model_Langauge>();
        Model_Langauge modelLangauge = new Model_Langauge();
        modelLangauge.setText(LoginDetails);
        model_langauge.add(modelLangauge);
        //Log.i("SelectedLan :", SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(this));
        GetTranslateApi(model_langauge, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(this));

        Gson gson1 = new Gson();
        String json1 = gson1.toJson(model_langauge);
        Log.i("Response", json1);
    }

    private void GetTranslateApi(ArrayList<Model_Langauge> model_langauge, final String str_lan) {
        final ProgressDialog pDialog = new ProgressDialog(Activity_Loginpage.this);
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
                    Log.i("Response__", res.toString() + " " + res.get(0).getTranslations().get(0).getText());
                    String str_translate = res.get(0).getTranslations().get(0).getText();
                    if (str_lan.equals("ja")) {
                        String strSplit[] = str_translate.split("、");
                        String str_login = strSplit[0];
                        String str_username = strSplit[1];
                        String str_password = strSplit[2];
                        String str_accesscode = strSplit[3];
                        str_forgotpswd = strSplit[4];
                        str_entuname = strSplit[5];
                        str_entpswd = strSplit[6];
                        str_acccode = strSplit[7];

                        txt_login_header.setText("" + str_login);
                        txt_forgot.setText("" + str_forgotpswd);
                        btn_login.setText("" + str_login);
                        edt_name.setHint("" + str_username);
                        edt_password.setHint("" + str_password);
                        edt_accesscode.setHint("" + str_accesscode);
                    } else {
                        String strSplit[] = str_translate.split(",");
                        String str_login = strSplit[0];
                        String str_username = strSplit[1];
                        String str_password = strSplit[2];
                        String str_accesscode = strSplit[3];
                        str_forgotpswd = strSplit[4];
                        str_entuname = strSplit[5];
                        str_entpswd = strSplit[6];
                        str_acccode = strSplit[7];

                        txt_login_header.setText("" + str_login);
                        txt_forgot.setText("" + str_forgotpswd);
                        btn_login.setText("" + str_login);
                        edt_name.setHint("" + str_username);
                        edt_password.setHint("" + str_password);
                        edt_accesscode.setHint("" + str_accesscode);
                    }
                }
            }

            @Override
            public void onFailure(Call<ArrayList<Model_LanguageTranslate>> call, Throwable t) {
                Log.i("Response++ ", t.getMessage());
                //  Toast.makeText(Activity_Loginpage.this, "Failed :" + t.getMessage(), Toast.LENGTH_SHORT).show();
                pDialog.dismiss();
            }
        });

    }

    private void SendLoginUserDetailsToServer(final Model_SendLoginUserDetails loginUserDetails) {
        final ProgressDialog pDialog = new ProgressDialog(Activity_Loginpage.this);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_LoginUserDetails> Logincall = api_service_new.SendUserLogin(loginUserDetails);
        Logincall.enqueue(new Callback<Model_LoginUserDetails>() {
            @Override
            public void onResponse(Call<Model_LoginUserDetails> call, Response<Model_LoginUserDetails> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    String message = response.body().getMessage();
                    String token = response.body().getToken();
                    if (status == 200) {
                        pDialog.dismiss();

                        UserDetails details = new UserDetails(str_username, str_password, str_accesscode);
                        InsertUserToDB(details);

                        //Session manage
                        Model_LoginCredentials loginResult = new Model_LoginCredentials(str_username, str_password, str_accesscode);

                        Constant.model_loginCredentials = loginResult;

                        SharedPreferenceFactory.getSharedPreference().SendUserInfo(Activity_Loginpage.this, loginUserDetails); // recall the login api purpose of resend otp
                        //SharedPreferenceFactory.getSharedPreference().saveUserLogin(Activity_Loginpage.this, loginResult);

                        Model_LoginUserDetails.Data userDetails = response.body().getData();
                        SharedPreferenceFactory.getSharedPreference().SaveUserDetails(Activity_Loginpage.this, response.body());

                        Log.i("userDetails :", userDetails.getFirst_name() + " " + userDetails.getLast_name());
                        Toast.makeText(Activity_Loginpage.this, message, Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(Activity_Loginpage.this, Activity_OtpVerification.class);
                        Bundle bundle = new Bundle();
                        bundle.putParcelable("userdata", loginUserDetails);
                        intent.putExtras(bundle);
                        startActivity(intent);
                        finish();
                    } else if (status == 400) {
                        pDialog.dismiss();
                        Toast.makeText(Activity_Loginpage.this, message, Toast.LENGTH_SHORT).show();
                    } else if (status == 500) {
                        pDialog.dismiss();
                        Toast.makeText(Activity_Loginpage.this, "Internal server error", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                    if (response.code() == 400) {
                        Toast.makeText(Activity_Loginpage.this, "Required Field Missing", Toast.LENGTH_SHORT).show();
                    } else if (response.code() == 500) {
                        pDialog.dismiss();
                        Toast.makeText(Activity_Loginpage.this, "Internal server error", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<Model_LoginUserDetails> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(Activity_Loginpage.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // final language translator
    private void TranslateLoginPage() {
        TranslateAPI translateAPI = new TranslateAPI(Language.AUTO_DETECT, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(this),
                "Login, Username, Password, Access Code, Forgot Password, please enter username, please enter password, please enter access code");

        translateAPI.setTranslateListener(new TranslateAPI.TranslateListener() {
            @Override
            public void onSuccess(String translatedText) {
                Log.i("Translator :", translatedText);

                String strSplit[] = translatedText.split("[\\、,.]");
                String str_login = strSplit[0];
                String str_username = strSplit[1];
                String str_password = strSplit[2];
                String str_accesscode = strSplit[3];
                str_forgotpswd = strSplit[4];
                str_entuname = strSplit[5];
                str_entpswd = strSplit[6];
                str_acccode = strSplit[7];

                txt_login_header.setText("" + str_login);
                txt_forgot.setText("" + str_forgotpswd);
                btn_login.setText("" + str_login);
                edt_name.setHint("" + str_username);
                edt_password.setHint("" + str_password);
                edt_accesscode.setHint("" + str_accesscode);
            }

            @Override
            public void onFailure(String ErrorText) {

            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        ConnectivityReceiver.isInternetConnected(Activity_Loginpage.this, connectivityReceiver);
    }

    @Override
    protected void onStop() {
        super.onStop();
        unregisterReceiver(connectivityReceiver);
    }

    private void checkConnection() {
        isConnected = ConnectivityReceiver.isConnected();
        if (isConnected) {
            // layout_network_hide.setVisibility(View.GONE);
            Toasty.success(this, "WiFi/Mobile Networks Connected!",
                    Toast.LENGTH_SHORT, true).show();
        } else {
            // layout_network_hide.setVisibility(View.VISIBLE);
            Toasty.error(this, "Ooops! No WiFi/Mobile Networks Connected!",
                    Toast.LENGTH_SHORT, true).show();
        }
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        checkConnection();
    }

}
