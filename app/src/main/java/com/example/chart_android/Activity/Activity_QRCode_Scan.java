package com.example.chart_android.Activity;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.chart_android.Models.ModelQRPackageInfo;
import com.example.chart_android.Models.Model_GetQrcode;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_SentQrcode;
import com.example.chart_android.Models.Model_VitalZDevice;
import com.example.chart_android.Models.Model_VitalZDeviceGetInfo;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiClient;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.Constant;
import com.example.chart_android.Utils.NetworkUtils;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.zxing.Result;
import com.mannan.translateapi.Language;
import com.mannan.translateapi.TranslateAPI;

import me.dm7.barcodescanner.zxing.ZXingScannerView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static androidx.constraintlayout.widget.Constraints.TAG;

import java.io.IOException;

public class Activity_QRCode_Scan extends Activity implements ZXingScannerView.ResultHandler, View.OnClickListener {
    private final int MY_PERMISSIONS_REQUEST_USE_CAMERA = 0x00AF;
    private ZXingScannerView mScannerView;
    private ImageView img_close;
    private ApiInterface api_service_new;
    private Model_VitalZDeviceGetInfo.Data model_vitalZDeviceGetInfo;
    private TextView txt_tittle, txt_area, txt_scann_start;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_code);
        mScannerView = (ZXingScannerView) findViewById(R.id.scanner_fragment);
        txt_area = (TextView) findViewById(R.id.txt_area);
        txt_tittle = (TextView) findViewById(R.id.txt_tittle);
        txt_scann_start = (TextView) findViewById(R.id.txt_scann_start);
        img_close = (ImageView) findViewById(R.id.img_close);
        img_close.setOnClickListener(this);
        checkCameraPermission();

        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
        } else {
            TranslateLoginPage();
        }

    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            Log.d(TAG, "Permission not available requesting permission");
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, MY_PERMISSIONS_REQUEST_USE_CAMERA);
        } else {
            Log.d(TAG, "Permission has already granted");
        }
    }


    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String permissions[], int[] grantResults) {
        switch (requestCode) {
            case MY_PERMISSIONS_REQUEST_USE_CAMERA: {
                // If request is cancelled, the result arrays are empty.
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Log.d(TAG, "permission was granted! Do your stuff");
                } else {
                    Log.d(TAG, "permission denied! Disable the function related with permission.");
                }
                return;
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        mScannerView.setResultHandler(this); // Register ourselves as a handler for scan results.
        mScannerView.startCamera();          // Start camera on resume
    }

    @Override
    public void onPause() {
        super.onPause();
        mScannerView.stopCamera();           // Stop camera on pause
    }

    @Override
    public void handleResult(Result rawResult) {
        // Do s like to resume scanning, call this method below:
        //        mScannerView.something with the result here
        Log.v(TAG, rawResult.getText()); // Prints scan results
        Log.v(TAG, rawResult.getBarcodeFormat().toString()); // Prints the scan format (qrcode, pdf417 etc.)

        mScannerView.stopCamera();
        Model_SentQrcode model_sentQrcode = new Model_SentQrcode(rawResult.getText());
        SendQRcodeStatusToServer(model_sentQrcode);
    }

    @Override
    public void onClick(View v) {
        if(v.getId() == R.id.img_close) {
            Intent intent_home = new Intent(getApplicationContext(), Introduction_PatientScreen.class);
            startActivity(intent_home);
            finish();
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        //SharedPreferenceFactory.getSharedPreference().clearAll(this);
        overridePendingTransition(R.anim.open_start, R.anim.open_end);
        Intent intent_home = new Intent(getApplicationContext(), Introduction_PatientScreen.class);
        startActivity(intent_home);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        //SharedPreferenceFactory.getSharedPreference().clearAll(this);
    }

    private void SendQRcodeStatusToServer(final Model_SentQrcode model_sentQrcode) {
        final ProgressDialog pDialog = new ProgressDialog(Activity_QRCode_Scan.this);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_GetQrcode> model_getQrcodeCall = api_service_new.SendQRCodeStatusToServer(model_sentQrcode);
        model_getQrcodeCall.enqueue(new Callback<Model_GetQrcode>() {
            @Override
            public void onResponse(Call<Model_GetQrcode> call, Response<Model_GetQrcode> response) {
                int status = response.code();
                if (status == 200) {
                    if (pDialog != null && pDialog.isShowing()) {
                        pDialog.dismiss();
                    }

                    try {
                        Model_LoginUserDetails userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(Activity_QRCode_Scan.this);
                        final JsonObject qrData = (JsonObject) new JsonParser().parse(model_sentQrcode.getCode());
                        if (qrData.has("vitalz_id")) {
                            Model_VitalZDevice model_vitalZDevice = new Model_VitalZDevice(qrData.get("vitalz_id").getAsString());
                            if (userDetails.getToken() != null) {
                                VitalZDeviceConnect(userDetails.getToken(), model_vitalZDevice);
                            }
                        } else {
                            _showDialog(Activity_QRCode_Scan.this, "Invalid QR Code, Please try again");
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                } else if (status == 403 || status == 404) {
                    try {
                        String error = response.errorBody().string();
                        JsonObject oError = (JsonObject) new JsonParser().parse(error);
                        error = oError.get("message").getAsString();
                        _showDialog(Activity_QRCode_Scan.this, error);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    if (pDialog != null && pDialog.isShowing()) {
                        pDialog.dismiss();
                    }
                } else if (status == 400) {
                    if (pDialog != null && pDialog.isShowing()) {
                        pDialog.dismiss();
                    }
                } else if (status == 401) {
                    if (pDialog != null && pDialog.isShowing()) {
                        pDialog.dismiss();
                    }
                }

            }

            @Override
            public void onFailure(Call<Model_GetQrcode> call, Throwable t) {
                if (pDialog != null && pDialog.isShowing()) {
                    pDialog.dismiss();
                }
                Toast.makeText(Activity_QRCode_Scan.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    void _showDialog(Context context, String message) {
        AlertDialog.Builder builder1 = new AlertDialog.Builder(context);
        builder1.setMessage(message);
        builder1.setCancelable(false);
        builder1.setNeutralButton(
                "OK",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();
                        onBackPressed();
                    }
                });

        AlertDialog alert11 = builder1.create();
        alert11.show();
    }

    // final language translator
    private void TranslateLoginPage() {
        TranslateAPI translateAPI = new TranslateAPI(Language.AUTO_DETECT, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(this),
                "Scan QR code of VitalZ-X, Place the QR code inside this area, Scanning will start automatically");

        translateAPI.setTranslateListener(new TranslateAPI.TranslateListener() {
            @Override
            public void onSuccess(String translatedText) {
                Log.i("QRCodeTranslator :", translatedText);
                String strSplit[] = translatedText.split("[\\、,]");
                txt_tittle.setText("" + strSplit[0]);
                txt_area.setText("" + strSplit[1]);
                txt_scann_start.setText("" + strSplit[2]);
            }

            @Override
            public void onFailure(String ErrorText) {

            }
        });
    }

    private void VitalZDeviceConnect(String token, Model_VitalZDevice vitalZId) {
        final ProgressDialog pDialog = new ProgressDialog(Activity_QRCode_Scan.this);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_VitalZDeviceGetInfo> call = api_service_new.ConnectVitalZDevice("Bearer " + token, vitalZId);
        call.enqueue(new Callback<Model_VitalZDeviceGetInfo>() {
            @Override
            public void onResponse(Call<Model_VitalZDeviceGetInfo> call, Response<Model_VitalZDeviceGetInfo> response) {
                //{"status":200,"message":"Details Retrieved Successfully","data":{"VITALZ_ID":"CHW202305VTLZ03","TABLET_ID":"HEALTHeTab110","MAC_ADDRESS":"","IP_ADDRESS":"192.168.127.110","PORT":9090,"PRINTER_ID":"","DOCKING_STATION_ID":"","MOTHERBOARD_ID":"","SPIRO_SEVICE_ID":"","HEMOGLOBIN":"","LIPID_DEVICE_ID":"","CREATININE_DEVICE_ID":"","GLUCOSE_DEVICE_ID":"","BP_DEVICE_ID":"","ECG_DEVICE_ID":"","URINE_DEVICE_ID":""}}
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        if (pDialog != null && pDialog.isShowing()) {
                            pDialog.dismiss();
                        }
                        model_vitalZDeviceGetInfo = response.body().getData();
                        if (Constant.model_loginCredentials != null) {
                            SharedPreferenceFactory.getSharedPreference().saveVitalDevice(Activity_QRCode_Scan.this, model_vitalZDeviceGetInfo);
                            SharedPreferenceFactory.getSharedPreference().saveUserLogin(Activity_QRCode_Scan.this, Constant.model_loginCredentials);
                            overridePendingTransition(R.anim.open_start, R.anim.open_end);
                            Intent intent_home = new Intent(getApplicationContext(), Activity_Dashboard.class);
                            startActivity(intent_home);
                            finish();
                        }

                    } else if (status == 400) {
                        if (pDialog != null && pDialog.isShowing()) {
                            pDialog.dismiss();
                        }
                    } else if (status == 401) {
                        if (pDialog != null && pDialog.isShowing()) {
                            pDialog.dismiss();
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<Model_VitalZDeviceGetInfo> call, Throwable t) {
                if (pDialog != null && pDialog.isShowing()) {
                    pDialog.dismiss();
                }
                Toast.makeText(Activity_QRCode_Scan.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }

}
