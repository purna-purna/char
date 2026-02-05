package com.example.chart_android.Activity;

import android.Manifest;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.chart_android.Models.Model_GetQrcode;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_SentQrcode;
import com.example.chart_android.Models.Model_VitalZDevice;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiClient;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.Constant;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.zxing.Result;

import me.dm7.barcodescanner.zxing.ZXingScannerView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static androidx.constraintlayout.widget.Constraints.TAG;

import java.io.IOException;

public class Activity_EachTestQRCode extends Activity implements ZXingScannerView.ResultHandler, View.OnClickListener {
    private ZXingScannerView mScannerView;
    private final int MY_PERMISSIONS_REQUEST_USE_CAMERA = 0x00AF;
    private ImageView img_close;
    private ApiInterface api_service_new;
    private TextView txt_tittle;
    private String strTestName = "";
    private String calibrationString;
    private Model_SentQrcode model_sentQrcode;
    int formId = -1;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_code);
        mScannerView = (ZXingScannerView) findViewById(R.id.scanner_fragment);
        img_close = (ImageView) findViewById(R.id.img_close);
        txt_tittle = (TextView) findViewById(R.id.txt_tittle);
        img_close.setOnClickListener(this);
        checkCameraPermission();
        formId = getIntent().getIntExtra("formId", -1);
        strTestName = getIntent().getStringExtra("test_name");
        if (strTestName != null) {
            txt_tittle.setText("Scan qr code of " + strTestName + " test consumable");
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
        startScanning();
    }

    void startScanning() {
        calibrationString = null;
        mScannerView.setResultHandler(this); // Register ourselves as a handler for scan results.
        mScannerView.startCamera();
    }

    void stopScanning() {
        mScannerView.stopCamera();
    }

    @Override
    public void handleResult(Result rawResult) {
        // Do s like to resume scanning, call this method below:
        //        mScannerView.something with the result here
        Log.v(TAG, rawResult.getText()); // Prints scan results
        Log.v(TAG, rawResult.getBarcodeFormat().toString()); // Prints the scan format (qrcode, pdf417 etc.)
        mScannerView.stopCamera();
        try {
            JsonObject qrData = (JsonObject) new JsonParser().parse(rawResult.getText());
            if (qrData.has("package_id") && qrData.has("product_code")) {
                if (qrData.has("calibration_string") && !qrData.get("calibration_string").getAsString().isEmpty()) {
                    calibrationString = qrData.get("calibration_string").getAsString();
                }
                model_sentQrcode = new Model_SentQrcode(rawResult.getText());
                SendQRcodeStatusToServer();
            } else {
                _showDialog(Activity_EachTestQRCode.this, "Invalid QR Code, Please try again", true);
            }
        } catch (Exception e) {
            _showDialog(Activity_EachTestQRCode.this, "Invalid QR Code, Please try again", true);
        }

    }

    @Override
    public void onClick(View v) {
        if(v.getId() == R.id.img_close) {
            finish();
        }
    }

//    @Override
//    public void onBackPressed() {
//        super.onBackPressed();
//        Constant.isEnableFetch = "isEnableFetch";
//        SharedPreferenceFactory.getSharedPreference().clearAll(this);
//        finish();
//    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        //SharedPreferenceFactory.getSharedPreference().clearAll(this);
    }

    private void SendQRcodeStatusToServer() {
        final ProgressDialog pDialog = new ProgressDialog(Activity_EachTestQRCode.this);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_GetQrcode> model_getQrcodeCall = api_service_new.QRReagentValidation(model_sentQrcode.getPackageInfo());
        model_getQrcodeCall.enqueue(new Callback<Model_GetQrcode>() {
            @Override
            public void onResponse(Call<Model_GetQrcode> call, Response<Model_GetQrcode> response) {
                if (pDialog != null && pDialog.isShowing()) {
                    pDialog.dismiss();
                }
                int status = response.code();
                if (status == 200) {
                    mScannerView.stopCamera();
                    mScannerView.setVisibility(View.GONE);
                    Toast.makeText(Activity_EachTestQRCode.this, "QR Code Scanned Successfully.", Toast.LENGTH_SHORT).show();
                    Model_GetQrcode.Data model_getQrcode = response.body().getData();
                    VitalZDeviceSuccessAlert(model_getQrcode);
                } else if (status == 403 || status == 404) {
                    try {
                        String error = response.errorBody().string();
                        JsonObject oError = (JsonObject) new JsonParser().parse(error);
                        error = oError.get("message").getAsString();
                        _showDialog(Activity_EachTestQRCode.this, error, true);
                    } catch (IOException e) {
                        e.printStackTrace();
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
                pDialog.dismiss();
                Toast.makeText(Activity_EachTestQRCode.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    void _showDialog(Context context, String message, final Boolean shouldRetry) {
        android.app.AlertDialog.Builder builder1 = new android.app.AlertDialog.Builder(context);
        builder1.setMessage(message);
        builder1.setCancelable(false);
        builder1.setNeutralButton(
                "OK",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();
                        if (shouldRetry) {
                            stopScanning();
                            startScanning();
                        } else {
                            onBackPressed();
                        }
                    }
                });

        android.app.AlertDialog alert11 = builder1.create();
        alert11.show();
    }

    private void ReagentConfirm() {
        final ProgressDialog pDialog = new ProgressDialog(Activity_EachTestQRCode.this);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        final Model_LoginUserDetails userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(Activity_EachTestQRCode.this);
        Call<Model_GetQrcode> model_getQrcodeCall = api_service_new.QRReagentConfirm(userDetails.getToken(), model_sentQrcode.getPackageInfo());
        model_getQrcodeCall.enqueue(new Callback<Model_GetQrcode>() {
            @Override
            public void onResponse(Call<Model_GetQrcode> call, Response<Model_GetQrcode> response) {
                if (pDialog != null && pDialog.isShowing()) {
                    pDialog.dismiss();
                }
                int status = response.code();
                System.out.println("::::::: CHECKING FORM ID" + formId);
                if (status == 200) {
                    if(formId!=-1) {
                        Constant.enableFetchForIds.add(formId);
                        System.out.println("::::::: ADDING HER" + Constant.enableFetchForIds.size());
                        Constant.calibrationStringMap.put(formId, calibrationString);
                    }
                    finish();
                } else if (status == 403 || status == 404) {
                    try {
                        String error = response.errorBody().string();
                        JsonObject oError = (JsonObject) new JsonParser().parse(error);
                        error = oError.get("message").getAsString();
                        _showDialog(Activity_EachTestQRCode.this, error, true);
                    } catch (IOException e) {
                        e.printStackTrace();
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
                pDialog.dismiss();
                Toast.makeText(Activity_EachTestQRCode.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // alert
    private void VitalZDeviceSuccessAlert(Model_GetQrcode.Data data) {
        LayoutInflater li = LayoutInflater.from(Activity_EachTestQRCode.this);
        View promptsView = li.inflate(R.layout.layout_vitalz_device_alert, null);
        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(Activity_EachTestQRCode.this);
        alertDialogBuilder.setView(promptsView);
        final AlertDialog alertDialog = alertDialogBuilder.create();
        alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.WHITE));

        ImageView img_close = promptsView.findViewById(R.id.img_close);
        TextView tv_heading_text_new = promptsView.findViewById(R.id.tv_heading_text_new);
        tv_heading_text_new.setText("QR Code Scan");
        TextView txt_batchno = promptsView.findViewById(R.id.txt_batchno);
        TextView txt_batch_no = promptsView.findViewById(R.id.txt_batch_no);
        TextView txt_lotno = promptsView.findViewById(R.id.txt_lotno);
        TextView txt_lot_no = promptsView.findViewById(R.id.txt_lot_no);
        TextView txt_expirydate = promptsView.findViewById(R.id.txt_expirydate);
        TextView txt_expiry_date = promptsView.findViewById(R.id.txt_expiry_date);
        TextView txt_consumable_name = promptsView.findViewById(R.id.txt_consumable_name);
        TextView txt_consumable_name_ = promptsView.findViewById(R.id.txt_consumable_name_);

        if (data != null) {
            txt_batchno.setText("Batch No");
            txt_batch_no.setText(" : " + data.getBATCH_NO());
            txt_lotno.setText("Lot No");
            txt_lot_no.setText(" : " + data.getLOT_NUMBER());
            txt_expirydate.setText("Expiry Date");
            txt_expiry_date.setText(" : " + data.getEXPIRY_DATE());
            txt_consumable_name.setText("Name");
            //txt_consumable_name_.setText(" : " + data.getNAME());
            if (strTestName != null) {
                txt_consumable_name_.setText(" : " + strTestName);
            }
        }

        if (calibrationString == null) {
            promptsView.findViewById(R.id.btn_initiate_test).setVisibility(View.GONE);
            promptsView.findViewById(R.id.btn_scan_Qr).setVisibility(View.GONE);
        }

        promptsView.findViewById(R.id.btn_initiate_test).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();
                ReagentConfirm();
            }
        });

        promptsView.findViewById(R.id.btn_scan_Qr).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();
                stopScanning();
                startScanning();

            }
        });

        img_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (calibrationString == null) {
                    if(formId!=-1) {
                        Constant.enableFetchForIds.add(formId);
                    }
                }
                alertDialog.dismiss();
                finish();
            }
        });

        Window window = alertDialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();
        wlp.gravity = Gravity.CENTER;
        wlp.flags &= ~WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setAttributes(wlp);

        alertDialog.show();
    }

}
