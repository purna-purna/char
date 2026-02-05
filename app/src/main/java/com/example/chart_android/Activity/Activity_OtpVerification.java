package com.example.chart_android.Activity;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.example.chart_android.Models.Model_Langauge;
import com.example.chart_android.Models.Model_LanguageTranslate;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_SendLoginUserDetails;
import com.example.chart_android.Models.Model_SendOtp;
import com.example.chart_android.Models.Model_VerifyOtp;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiClient;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.NetworkUtils;
import com.goodiebag.pinview.Pinview;
import com.google.gson.Gson;
import com.mannan.translateapi.Language;
import com.mannan.translateapi.TranslateAPI;

import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Activity_OtpVerification extends Activity implements View.OnClickListener {
    private ProgressDialog progressBarDialog = null;
    private TextView txt_resend_otp, txt_verification_code, txt_expire_otp_time, txt_mobile_field, txt_otp_code, txt_receive_not;
    private TextView btn_submit_otp;
    private ImageView iv_back, toolheader;
    private Pinview edt_otp;

    String local_otp, str_mobile_number = "9677971863";
    String str_verificationcodeSent, str_verifycode, str_verifynow, str_didnotreceiver, str_resendotp, str_otpnotEmpty, str_fourdigitotp;

    private CountDownTimer countDownTimer;
    String min, sec;
    ApiInterface api_service_new;

    Model_SendLoginUserDetails model_sendLoginUserDetails;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp_verification);

        txt_resend_otp = (TextView) findViewById(R.id.txt_resend_otp);
        txt_verification_code = (TextView) findViewById(R.id.txt_verification_code);
        toolheader = (ImageView) findViewById(R.id.toolheader);
        txt_expire_otp_time = (TextView) findViewById(R.id.txt_expire_otp_time);
        txt_otp_code = (TextView) findViewById(R.id.txt_otp_code);
        txt_mobile_field = (TextView) findViewById(R.id.txt_mobile_field);
        txt_receive_not = (TextView) findViewById(R.id.txt_receive_not);
        iv_back = (ImageView) findViewById(R.id.iv_back);
        edt_otp = (Pinview) findViewById(R.id.edt_otp);
        edt_otp.setTextColor(Color.BLACK);
        edt_otp.showCursor(true);
        btn_submit_otp = (TextView) findViewById(R.id.btn_submit_otp);
        btn_submit_otp.setVisibility(View.GONE);

        //String resendotp = "<font color=#ff669900> Not Received? </font> <font color=#c0c0c0> <b> RESEND </b></font>";
        //txt_resend_otp.setText(Html.fromHtml(resendotp));

        // txt_resend_otp.setEnabled(false);

        btn_submit_otp.setOnClickListener(this);
        txt_resend_otp.setOnClickListener(this);
        iv_back.setOnClickListener(this);

        CountDownTimer();

        edt_otp.setPinViewEventListener(new Pinview.PinViewEventListener() {
            @Override
            public void onDataEntered(Pinview pinview, boolean fromUser) {
                edt_otp.getValue();
                edt_otp.requestPinEntryFocus();
                btn_submit_otp.setVisibility(View.VISIBLE);
            }
        });


        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
        } else {
            //IsTraslator("Verification code,Please enter the verification code sent to,Verify now,Didn't receive any code,RESEND NEW OTP CODE,OTP should not empty,Enter 4 digits otp");
            TranslateLoginPage();
        }

        model_sendLoginUserDetails = SharedPreferenceFactory.getSharedPreference().GetUserInfo(Activity_OtpVerification.this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.btn_submit_otp) {
            String str_otp = edt_otp.getValue();

            if (str_otp.isEmpty()) {
                if (!str_otpnotEmpty.isEmpty()) {
                    Toast.makeText(this, str_otpnotEmpty, Toast.LENGTH_SHORT).show();
                }
            } else if (str_otp.length() < 4) {
                if (!str_fourdigitotp.isEmpty()) {
                    Toast.makeText(this, str_fourdigitotp, Toast.LENGTH_SHORT).show();
                }
            } else {
                if (!NetworkUtils.isNetworkAvailable(this)) {
                    Toast.makeText(this, getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
                } else {
                    Model_LoginUserDetails userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(this);
                    Model_SendOtp model_sendOtp = new Model_SendOtp(1, Integer.parseInt(str_otp));

                    if (userDetails.getData().getMobile_number() != null) {
                        SendOtpApi(model_sendOtp, userDetails.getToken());
                    }
                }
            }
        } else if (id == R.id.txt_resend_otp) {
            if (NetworkUtils.isNetworkAvailable(this)) {
                if (!edt_otp.getValue().isEmpty()) {
                    edt_otp.clearValue();
                }
                if (model_sendLoginUserDetails != null) {
                    ResendOtp(model_sendLoginUserDetails);
                }
            }
        } else if (id == R.id.iv_back) {
            Intent intent = new Intent(this, Activity_Loginpage.class);
            overridePendingTransition(R.anim.open_start, R.anim.open_end);
            startActivity(intent);
            finish();
        }
    }

    private BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction().equalsIgnoreCase("otp")) {
                final String message = intent.getStringExtra("message");
               /* final String sender = intent.getStringExtra("Sender");
                final String body_name = intent.getStringExtra("body_name");
              */
                Log.i("OTP_MESSSGE", message);

                Pattern p = Pattern.compile("\\d+");
                Matcher m = p.matcher(message);
                while (m.find()) {

                    if (!m.group().isEmpty()) {
                        edt_otp.setValue("" + m.group());
                        btn_submit_otp.setVisibility(View.VISIBLE);
                        if (countDownTimer != null) {
                            countDownTimer.cancel();
                            countDownTimer = null;
                        }

                    }
                    local_otp = m.group();
                }

            }
        }
    };

    @Override
    protected void onResume() {
        super.onResume();
        LocalBroadcastManager.getInstance(this).registerReceiver(receiver, new IntentFilter("otp"));
    }

    @Override
    protected void onPause() {
        super.onPause();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(receiver);
    }

    private void CountDownTimer() {
        countDownTimer = new CountDownTimer(1000 * 60, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int minutes = (int) ((millisUntilFinished / (1000 * 60)) % 60);
                int seconds = (int) (millisUntilFinished / 1000) % 60;

                min = String.valueOf(minutes);
                sec = String.valueOf(seconds);
                if (!min.isEmpty() && !sec.isEmpty()) {
                    txt_otp_code.setText(" " /*+ minutes + ":" + " "*/ + seconds + " Sec");
                    Log.i("Sec :", minutes + " " + seconds);
                    if (minutes == 0 && seconds == 1) {
                        EnableResendOption();
                    }
                } else {
                    txt_otp_code.setText("00:00");
                }

            }

            @Override
            public void onFinish() {
                // after finishing we will implement
                if (countDownTimer != null) {
                    countDownTimer.cancel();
                    countDownTimer = null;
                }
            }
        }.start();
    }

    private void EnableResendOption() {
        //String resendotp = "<font color=#ff669900> Not Received? </font> <font color=#2B65EC> <b> RESEND </b></font>";
        //txt_resend_otp.setText(Html.fromHtml(resendotp));
        txt_resend_otp.setEnabled(true);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.open_start, R.anim.open_end);
        Intent intent = new Intent(this, Activity_Loginpage.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // SharedPreferenceFactory.getSharedPreference().clearAll(this);
    }

    private void IsTraslator(String LoginDetails) {
        ArrayList<Model_Langauge> model_langauge = new ArrayList<Model_Langauge>();
        Model_Langauge modelLangauge = new Model_Langauge();
        modelLangauge.setText(LoginDetails);
        model_langauge.add(modelLangauge);
        GetTranslateApi(model_langauge, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(this));

        Gson gson1 = new Gson();
        String json1 = gson1.toJson(model_langauge);
        Log.i("Response>> ", json1);
    }

    private void GetTranslateApi(ArrayList<Model_Langauge> model_langauge, final String str_lan) {
        final ProgressDialog pDialog = new ProgressDialog(Activity_OtpVerification.this);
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
                    String strSplit[] = str_translate.split(",");
                    str_verifycode = strSplit[0];
                    str_verificationcodeSent = strSplit[1];
                    str_verifynow = strSplit[2];
                    str_didnotreceiver = strSplit[3];
                    str_resendotp = strSplit[4];
                    str_otpnotEmpty = strSplit[5];
                    str_fourdigitotp = strSplit[6];

                    txt_verification_code.setText("" + str_verifycode);
                    btn_submit_otp.setText("" + str_verifynow);
                    txt_receive_not.setText("" + str_didnotreceiver);
                    txt_resend_otp.setText("" + str_resendotp);

                    if (!str_mobile_number.isEmpty()) {
                        String[] strArray = str_mobile_number.split("");

                        try {
                            String firstlast_digit = strArray[1] + "" + strArray[2] + "XXXXX" + strArray[8] + "" + strArray[9] + "" + strArray[10];
                            if (!str_verificationcodeSent.isEmpty()) {
                                txt_mobile_field.setText("" + str_verificationcodeSent + " +91-" + firstlast_digit);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                }
            }

            @Override
            public void onFailure(Call<ArrayList<Model_LanguageTranslate>> call, Throwable t) {
                Log.i("Response++ ", t.getMessage());
                // Toast.makeText(Activity_OtpVerification.this, "Failed :" + t.getMessage(), Toast.LENGTH_SHORT).show();
                pDialog.dismiss();
            }
        });

    }

    private void SendOtpApi(Model_SendOtp model_sendOtp, String token) {
        final ProgressDialog pDialog = new ProgressDialog(Activity_OtpVerification.this);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_VerifyOtp> stringCall = api_service_new.SendOtpToRegistrerNo("Bearer " + token, model_sendOtp, "");
        stringCall.enqueue(new Callback<Model_VerifyOtp>() {
            @Override
            public void onResponse(Call<Model_VerifyOtp> call, Response<Model_VerifyOtp> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        pDialog.dismiss();
                        Toast.makeText(Activity_OtpVerification.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                        overridePendingTransition(R.anim.open_start, R.anim.open_end);
                        Intent intent = new Intent(getApplicationContext(), Activity_UserSelfie.class);
                        startActivity(intent);
                        finish();
                    } else if (status == 400) {
                        pDialog.dismiss();
                        Toast.makeText(Activity_OtpVerification.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    } else if (status == 401) {
                        pDialog.dismiss();
                        Toast.makeText(Activity_OtpVerification.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                    Toast.makeText(Activity_OtpVerification.this, "Internal server error", Toast.LENGTH_SHORT).show();
                    Log.i("Failed :", "Failed");
                }
            }

            @Override
            public void onFailure(Call<Model_VerifyOtp> call, Throwable t) {
                pDialog.dismiss();
                Log.i("Failed :", t.getMessage());
                Toast.makeText(Activity_OtpVerification.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void ResendOtp(Model_SendLoginUserDetails loginUserDetails) {
        final ProgressDialog pDialog = new ProgressDialog(Activity_OtpVerification.this);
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
                    } else if (status == 401) {
                        pDialog.dismiss();
                    } else if (status == 400) {
                        pDialog.dismiss();
                    }
                } else {
                    pDialog.dismiss();
                    Toast.makeText(Activity_OtpVerification.this, "Internal server error", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Model_LoginUserDetails> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(Activity_OtpVerification.this, "" + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // final language translator api
    private void TranslateLoginPage() {
        TranslateAPI translateAPI = new TranslateAPI(Language.AUTO_DETECT, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(this),
                "Verification code,Please enter the verification code sent to,Verify now,Didn't receive any code,RESEND NEW OTP CODE,OTP should not empty,Enter 4 digits otp");

        translateAPI.setTranslateListener(new TranslateAPI.TranslateListener() {
            @Override
            public void onSuccess(String translatedText) {
                Log.i("OtpTranslator :", translatedText);

                String strSplit[] = translatedText.split("[\\、,]");
                str_verifycode = strSplit[0];
                str_verificationcodeSent = strSplit[1];
                str_verifynow = strSplit[2];
                str_didnotreceiver = strSplit[3];
                str_resendotp = strSplit[4];
                str_otpnotEmpty = strSplit[5];
                str_fourdigitotp = strSplit[6];

                txt_verification_code.setText("" + str_verifycode);
                btn_submit_otp.setText("" + str_verifynow);
                txt_receive_not.setText("" + str_didnotreceiver);
                txt_resend_otp.setText("" + str_resendotp);

                if (!str_mobile_number.isEmpty()) {
                    String[] strArray = str_mobile_number.split("");

                    try {
                        String firstlast_digit = strArray[0] + "" + strArray[1] + "XXXXX" + strArray[7] + "" + strArray[8] + "" + strArray[9];
                        if (!str_verificationcodeSent.isEmpty()) {
                            txt_mobile_field.setText("" + str_verificationcodeSent + " +91-" + firstlast_digit);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(String ErrorText) {

            }
        });
    }

}
