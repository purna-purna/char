package com.example.chart_android.Activity;

import android.Manifest;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.hardware.Camera;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.chart_android.Fragment.Fragment_ConsentProviderInformation;
import com.example.chart_android.Models.Model_CommonResponse;
import com.example.chart_android.Models.Model_Consent_ImageVerification;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiClient;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.NetworkUtils;
import com.google.gson.Gson;
import com.mannan.translateapi.Language;
import com.mannan.translateapi.TranslateAPI;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static android.Manifest.permission.READ_EXTERNAL_STORAGE;
import static android.Manifest.permission.WRITE_EXTERNAL_STORAGE;

public class Activity_UserSelfie extends Activity implements View.OnClickListener {

    private RelativeLayout layout_selfie;
    private TextView txt_selfie, btn_submit_selfie, txt_user_verification, txt_upload_request;
    private ImageView iv_back, img_selfie;

    Model_LoginUserDetails userDetails;
    String encodedImage, three_image, str_imagePath;
    ApiInterface api_service_new;
    private static final int PERMISSION_REQUEST_CODE = 200;
    private static final int CAMERA_REQUEST = 1888;
    private static final int MY_CAMERA_PERMISSION_CODE = 100;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp_userselfie);

        layout_selfie = findViewById(R.id.layout_selfie);
        txt_selfie = findViewById(R.id.txt_selfie);
        txt_user_verification = findViewById(R.id.txt_user_verification);
        txt_upload_request = findViewById(R.id.txt_upload_request);
        img_selfie = findViewById(R.id.img_selfie);
        btn_submit_selfie = findViewById(R.id.btn_submit_selfie);
        iv_back = findViewById(R.id.iv_back);
        layout_selfie.setOnClickListener(this);
        txt_selfie.setOnClickListener(this);
        btn_submit_selfie.setOnClickListener(this);
        iv_back.setOnClickListener(this);

        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
        } else {
            TranslateLoginPage();
            TranslateSubmit_Ja();
            TranslateSubmit_Ja_();
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btn_submit_selfie) {
            userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(this);
            if (str_imagePath!= null && !str_imagePath.isEmpty()
                    && !userDetails.getToken().isEmpty() && !encodedImage.isEmpty()) {
            /*Model_Consent_ImageVerification img = new Model_Consent_ImageVerification();
            img.setVerification_type(1);// first otp user selfie type 1
            img.setImage(encodedImage);*/
                SendUserSelfieToServer(userDetails.getToken(),"1", str_imagePath,encodedImage);
            } else {
                Toast.makeText(this, "Please take selfie to submit", Toast.LENGTH_SHORT).show();
            }
        } else if (v.getId() == R.id.iv_back) {
            Intent intent = new Intent(this, Activity_OtpVerification.class);
            overridePendingTransition(R.anim.open_start, R.anim.open_end);
            startActivity(intent);
            finish();
        } else if (v.getId() == R.id.layout_selfie) {
            try {
                createSelfieImage(); // id card proof
            } catch (IOException e) {
                e.printStackTrace();
            }
            SelfieCamera();
        } else if (v.getId() == R.id.txt_selfie) {
            try {
                createSelfieImage(); // id card proof
            } catch (IOException e) {
                e.printStackTrace();
            }
            SelfieCamera();
        }
    }

    private File createSelfieImage() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String imageFileName = timeStamp;
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".png", storageDir);
        str_imagePath = image.getAbsolutePath();
        return image;
    }

    public void writeData(String filePath, byte[] imageBytes) {
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(filePath);
            fileOutputStream.write(imageBytes);
            fileOutputStream.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private void SelfieCamera() {
        if (ActivityCompat.checkSelfPermission(Activity_UserSelfie.this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, MY_CAMERA_PERMISSION_CODE);
        } else {
            showCameraGallery("Profile");
        }
    }

    private void showCameraGallery(String image) {
        LayoutInflater li = LayoutInflater.from(Activity_UserSelfie.this);
        View promptsView = li.inflate(R.layout.popup_userselfie, null);
        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(Activity_UserSelfie.this);
        alertDialogBuilder.setView(promptsView);
        final AlertDialog alertDialog = alertDialogBuilder.create();
        alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        TextView tv_heading_text = promptsView.findViewById(R.id.tv_heading_text_new);
        ImageView camera_click = promptsView.findViewById(R.id.imageview_camera_new);
        three_image = image;
        tv_heading_text.setText("Selfie Photo");

        Window window = alertDialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();
        wlp.gravity = Gravity.CENTER;
        wlp.flags &= ~WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setAttributes(wlp);

        alertDialog.show();

        camera_click.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.N)
            @Override
            public void onClick(View v) {
                if (ContextCompat.checkSelfPermission(Activity_UserSelfie.this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_DENIED) {
                    requestPermission();
                } else {
                    /*Intent cameraIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
                    startActivityForResult(cameraIntent, CAMERA_REQUEST);*/
                    Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                        cameraIntent.putExtra("android.intent.extras.CAMERA_FACING", android.hardware.Camera.CameraInfo.CAMERA_FACING_FRONT);
                        cameraIntent.putExtra("android.intent.extras.LENS_FACING_FRONT", 1);
                        cameraIntent.putExtra("android.intent.extra.USE_FRONT_CAMERA", true);
                    } else {
                        cameraIntent.putExtra("android.intent.extras.CAMERA_FACING", 1);
                    }
                    startActivityForResult(cameraIntent, CAMERA_REQUEST);
                    alertDialog.dismiss();
                }
            }
        });
    }

    private void requestPermission() {
        ActivityCompat.requestPermissions(Activity_UserSelfie.this,
                new String[]{android.Manifest.permission.CAMERA, WRITE_EXTERNAL_STORAGE, READ_EXTERNAL_STORAGE,
                }, PERMISSION_REQUEST_CODE);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CAMERA_REQUEST && resultCode == Activity.RESULT_OK) {
            Bitmap photo = (Bitmap) data.getExtras().get("data");
            img_selfie.setImageBitmap(photo);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            photo.compress(Bitmap.CompressFormat.PNG, 25, baos);
            byte[] imageBytes = baos.toByteArray();
            encodedImage = Base64.encodeToString(imageBytes, Base64.DEFAULT);
            writeData(str_imagePath, imageBytes);
        }

    }

    private void SendUserSelfieToServer(String token, String verification_type,
                                        final String str_selfieimage_path, final String str_baseimg) {
        File file = new File(str_selfieimage_path);
        RequestBody requestFile =
                RequestBody.create(MediaType.parse("multipart/form-data"), file);
        // MultipartBody.Part is used to send also the actual file name
        MultipartBody.Part body =
                MultipartBody.Part.createFormData("image", file.getName(), requestFile);

        RequestBody namePart = RequestBody.create(MultipartBody.FORM, verification_type);

        final ProgressDialog pDialog = new ProgressDialog(this);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_CommonResponse> call_selfie = api_service_new.SendOtpSelfieToServer("Bearer " + token,
                namePart,body);
        call_selfie.enqueue(new Callback<Model_CommonResponse>() {
            @Override
            public void onResponse(Call<Model_CommonResponse> call, Response<Model_CommonResponse> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        pDialog.dismiss();
                        Toast.makeText(Activity_UserSelfie.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                        overridePendingTransition(R.anim.open_start, R.anim.open_end);
                        Intent intent_home = new Intent(getApplicationContext(), Introduction_PatientScreen.class);
                        intent_home.putExtra("str_image", str_baseimg);
                        startActivity(intent_home);
                        finish();
                    } else if (status == 400) {
                        pDialog.dismiss();
                        Toast.makeText(Activity_UserSelfie.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    } else if (status == 401) {
                        pDialog.dismiss();
                        Toast.makeText(Activity_UserSelfie.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                    Toast.makeText(Activity_UserSelfie.this, getResources().getString(R.string.error_status), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Model_CommonResponse> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(Activity_UserSelfie.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(this, Activity_OtpVerification.class);
        overridePendingTransition(R.anim.open_start, R.anim.open_end);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        //SharedPreferenceFactory.getSharedPreference().clearAll(this);
    }

    // final language translator
    private void TranslateLoginPage() {
        TranslateAPI translateAPI = new TranslateAPI(Language.AUTO_DETECT, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(this),
                "User Verification, Click to upload Selfie Image");

        translateAPI.setTranslateListener(new TranslateAPI.TranslateListener() {
            @Override
            public void onSuccess(String translatedText) {
                Log.i("SelfieTranslator :", translatedText);
                String strSplit[] = translatedText.split("[\\、,.]");
                String txt_verify = strSplit[0];
                String txt_clickimage = strSplit[1];

                txt_user_verification.setText("" + txt_verify);
                txt_selfie.setText("" + txt_clickimage);
            }

            @Override
            public void onFailure(String ErrorText) {

            }
        });
    }

    private void TranslateSubmit_Ja() {
        TranslateAPI translateAPI = new TranslateAPI(Language.AUTO_DETECT, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(this),
                "Submit");

        translateAPI.setTranslateListener(new TranslateAPI.TranslateListener() {
            @Override
            public void onSuccess(String translatedText) {
                String strSplit[] = translatedText.split("[\\、,.]");
                String txt_submit = strSplit[0];
                btn_submit_selfie.setText("" + txt_submit);
            }

            @Override
            public void onFailure(String ErrorText) {

            }
        });
    }

    private void TranslateSubmit_Ja_() {
        TranslateAPI translateAPI = new TranslateAPI(Language.AUTO_DETECT, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(this),
                "Please upload a live Selfie of the user who has logged in");

        translateAPI.setTranslateListener(new TranslateAPI.TranslateListener() {
            @Override
            public void onSuccess(String translatedText) {
                String strSplit[] = translatedText.split("[\\、,.]");
                String txt_upload = strSplit[0];
                txt_upload_request.setText("" + txt_upload);
            }

            @Override
            public void onFailure(String ErrorText) {

            }
        });
    }

}
