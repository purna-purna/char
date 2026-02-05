package com.example.chart_android.Fragment;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.hardware.Camera;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.SyncStateContract;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.example.chart_android.Activity.Activity_Dashboard;
import com.example.chart_android.Activity.Activity_OtpVerification;
import com.example.chart_android.Models.Model_CommonResponse;
import com.example.chart_android.Models.Model_Consent_ImageVerification;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_Patient_EnrollPost;
import com.example.chart_android.Models.Model_SendOtp;
import com.example.chart_android.Models.Model_SentUserOtp;
import com.example.chart_android.Models.Model_Userdetails;
import com.example.chart_android.Models.Model_VerifyOtp;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiClient;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.Constant;
import com.example.chart_android.Utils.NetworkUtils;
import com.goodiebag.pinview.Pinview;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static android.Manifest.permission.READ_EXTERNAL_STORAGE;
import static android.Manifest.permission.WRITE_EXTERNAL_STORAGE;
import static android.app.Activity.RESULT_OK;
import static com.example.chart_android.Fragment.Fragment_PatientConsent_Tab.IsFilledTab;
import static com.example.chart_android.Fragment.Fragment_PatientConsent_Tab.IstabSelectedIcons;
import static com.example.chart_android.Fragment.Fragment_PatientConsent_Tab.IstabUnSelectedIcons;
import static com.example.chart_android.Fragment.Fragment_PatientConsent_Tab.tabLayout;
import static com.example.chart_android.Fragment.Fragment_PatientConsent_Tab.viewPager;

public class Fragment_ConsentProviderInformation extends Fragment implements View.OnClickListener {

    private Button btn_consent_confirm, btn_consent_cancel;
    private TextView txt_consent_provider_registration, txt_consent_provider_name, txt_patientconsent_contactno,
            txt_consent_provider_patientid, txt_consent_patient_name,
            txt_patientconsent_crtldiagnosis, txt_patientconsent_hriskscrore, txt_consent_resend_otp,
            btn_submit_consent_selfie, btn_submit_consent_otp, txt_consent_otp_mobileno, txt_step, txt_confirmation,
            txt_otp_verification, txt_photoverification, txt_consent_receive_not, txt_consent_clicktoupload;
    private Pinview edt_consent_otp;
    private LinearLayout layout_consent_self_image;
    private ImageView image_consent_self, img_otp_tick;

    String str_mobile_number = "";

    String encodedImage = "", str_imagePath = "";
    String userChoosenTask, three_image, str_patientId = "", str_patientName = "",
            str_providerName = "", str_registrationId = "", str_contactNo = "";

    private static final int MY_CAMERA_PERMISSION_CODE = 100;
    private static final int CAMERA_REQUEST = 1888;

    private static final int REQUEST_CAMERAIMAGE_CROP = 1000;
    private static final int PERMISSION_REQUEST_CODE = 200;
    Uri imageUri;

    Model_Patient_EnrollPost.Patient_Data patient_data;
    Model_Userdetails.UserData userData;
    Model_LoginUserDetails userDetails;
    ApiInterface api_service_new;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_consent_providerinfo, null);

        InitView(root);

        if (!NetworkUtils.isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
        } else {
            TranslateOtp();
        }

        return root;
    }

    private void InitView(View view) {
        txt_consent_provider_registration = view.findViewById(R.id.txt_consent_provider_registration);
        txt_consent_provider_name = view.findViewById(R.id.txt_consent_provider_name);
        txt_patientconsent_contactno = view.findViewById(R.id.txt_patientconsent_contactno);
        txt_consent_provider_patientid = view.findViewById(R.id.txt_consent_provider_patientid);
        txt_consent_patient_name = view.findViewById(R.id.txt_consent_patient_name);
        txt_patientconsent_crtldiagnosis = view.findViewById(R.id.txt_patientconsent_crtldiagnosis);
        txt_patientconsent_hriskscrore = view.findViewById(R.id.txt_patientconsent_hriskscrore);
        txt_consent_otp_mobileno = view.findViewById(R.id.txt_consent_otp_mobileno);
        btn_submit_consent_otp = view.findViewById(R.id.btn_submit_consent_otp);
        txt_consent_resend_otp = view.findViewById(R.id.txt_consent_resend_otp);

        txt_step = view.findViewById(R.id.txt_step);
        txt_confirmation = view.findViewById(R.id.txt_confirmation);
        txt_otp_verification = view.findViewById(R.id.txt_otp_verification);
        txt_photoverification = view.findViewById(R.id.txt_photoverification);
        txt_consent_receive_not = view.findViewById(R.id.txt_consent_receive_not);
        txt_consent_clicktoupload = view.findViewById(R.id.txt_consent_clicktoupload);
        btn_submit_consent_selfie = view.findViewById(R.id.btn_submit_consent_selfie);

        edt_consent_otp = view.findViewById(R.id.edt_consent_otp);
        layout_consent_self_image = view.findViewById(R.id.layout_consent_self_image);
        image_consent_self = view.findViewById(R.id.image_consent_self);
        img_otp_tick = view.findViewById(R.id.img_otp_tick);
        img_otp_tick.setImageResource(R.drawable.ic_empty_green);

        btn_consent_confirm = view.findViewById(R.id.btn_consent_confirm);
        btn_consent_cancel = view.findViewById(R.id.btn_consent_cancel);

        btn_submit_consent_otp.setVisibility(View.GONE);
        btn_submit_consent_selfie.setVisibility(View.GONE);

        btn_consent_confirm.setOnClickListener(this);
        btn_consent_cancel.setOnClickListener(this);
        btn_submit_consent_otp.setOnClickListener(this);
        txt_consent_resend_otp.setOnClickListener(this);
        btn_submit_consent_selfie.setOnClickListener(this);
        layout_consent_self_image.setOnClickListener(this);

        //test
        txt_patientconsent_crtldiagnosis.setText(": Normal");
        txt_patientconsent_hriskscrore.setText(": 8");

        edt_consent_otp.setPinViewEventListener(new Pinview.PinViewEventListener() {
            @Override
            public void onDataEntered(Pinview pinview, boolean fromUser) {
                edt_consent_otp.getValue();
                edt_consent_otp.requestPinEntryFocus();
                btn_submit_consent_otp.setVisibility(View.VISIBLE);
                img_otp_tick.setImageResource(R.drawable.tick_consent);
            }
        });

        patient_data = SharedPreferenceFactory.getSharedPreference().GetPatientEnrollDetails(getActivity());
        userData = SharedPreferenceFactory.getSharedPreference().GetUserDetailsInfo(getActivity());
        if (patient_data != null) {
            str_contactNo = patient_data.getMobile_number();
            str_patientName = patient_data.getFirst_name() + " " + patient_data.getLast_name();
            str_patientId = patient_data.getPatient_id();
            if (!str_patientName.isEmpty() || str_patientName != null) {
                txt_consent_patient_name.setText(": " + str_patientName);
            } else {
                txt_consent_patient_name.setText(": XXXX");
            }
            if (!str_patientId.isEmpty() || str_patientId != null) {
                txt_consent_provider_patientid.setText(": " + str_patientId);
            } else {
                txt_consent_provider_patientid.setText(": None");
            }
            if (!str_contactNo.isEmpty() || str_contactNo != null) {
                txt_patientconsent_contactno.setText(": " + str_contactNo);
            } else {
                txt_patientconsent_contactno.setText(": 1234567890");
            }
        } else {
            txt_consent_patient_name.setText(": XXXX");
            txt_consent_provider_patientid.setText(": None");
            txt_patientconsent_contactno.setText(": 1234567890");
        }

        if (userData != null) {
            str_providerName = userData.getFirst_name() + " " + userData.getLast_name();
            str_registrationId = userData.getRegistration_id();

            if (!str_registrationId.isEmpty() || str_registrationId != null) {
                txt_consent_provider_registration.setText(": " + str_registrationId);
            } else {
                txt_consent_provider_registration.setText(": 121145");
            }

            if (!str_providerName.isEmpty() || str_providerName != null) {
                txt_consent_provider_name.setText(": " + str_providerName);
            } else {
                txt_consent_provider_name.setText(": ABC");
            }
        } else {
            txt_consent_provider_registration.setText(": 121145");
            txt_consent_provider_name.setText(": ABC");
        }

        if (!str_contactNo.isEmpty()) {
            Log.i("Consent_Mobile :", str_contactNo);
            txt_consent_otp_mobileno.setText("" + str_contactNo);
            /*String[] strArray = str_contactNo.split("");

            try {
                String firstlast_digit = strArray[1] + "" + strArray[2] + "XXXXX" + strArray[8] + "" + strArray[9] + "" + strArray[10];
                txt_consent_otp_mobileno.setText("Please enter the OTP sent to the mobile" + " +91-" + firstlast_digit);
            } catch (Exception e) {
                e.printStackTrace();
            }*/

        }


        userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(getActivity());
        Model_SentUserOtp model_sentUserOtp = new Model_SentUserOtp(2);
        if (!userDetails.getToken().isEmpty() && !str_patientId.isEmpty()) {
            AfterPatientEnrollmentSendOtpToEndUser(userDetails.getToken(), model_sentUserOtp, str_patientId);
        }
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btn_submit_consent_otp) {
            OTPValidation();
        } else if (v.getId() == R.id.txt_consent_resend_otp) {
            OTPValidation();
        } else if (v.getId() == R.id.btn_submit_consent_selfie) {
            userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(getActivity());
            if (!userDetails.getToken().isEmpty() && !str_imagePath.isEmpty()) {
            /* Model_Consent_ImageVerification img = new Model_Consent_ImageVerification();
            img.setVerification_type(2);
            img.setImage(encodedImage);*/
                SendSelfieimageToServer(userDetails.getToken(), str_imagePath, "2");
            } else {
                Toast.makeText(getActivity(), "Please take selfie to submit", Toast.LENGTH_SHORT).show();
            }
        } else if (v.getId() == R.id.layout_consent_self_image) {
            try {
                createSelfieImage();
            } catch (IOException e) {
                e.printStackTrace();
            }
            if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.CAMERA}, MY_CAMERA_PERMISSION_CODE);
            } else {
                Intent cameraIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
                startActivityForResult(cameraIntent, CAMERA_REQUEST);
                //showCameraGallery("Profile");
            }
        } else if (v.getId() == R.id.btn_consent_confirm) {
            // Do nothing or your logic here
        } else if (v.getId() == R.id.btn_consent_cancel) {
            // Do nothing or your logic here
        }
    }

    private void OTPValidation() {
        // otp verify btn
        String str_otp = edt_consent_otp.getValue();
        if (str_otp.isEmpty()) {
            Toast.makeText(getActivity(), "OTP should not empty", Toast.LENGTH_SHORT).show();
        } else if (str_otp.length() < 4) {
            Toast.makeText(getActivity(), "Enter 4 digits otp", Toast.LENGTH_SHORT).show();
        } else {
            userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(getActivity());
            Model_SendOtp model_sendOtp = new Model_SendOtp(2, Integer.parseInt(str_otp));// if user send consent otp means otp type 2
            if (userDetails.getData().getMobile_number() != null && !str_patientId.isEmpty()) {
               // Log.i("UserToken :", userDetails.getToken());
                SendOtpApi(model_sendOtp, userDetails.getToken(), str_patientId);
            }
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
                Log.i("OTP_MESSSGE>>", message);

                Pattern p = Pattern.compile("\\d+");
                Matcher m = p.matcher(message);
                while (m.find()) {
                    if (!m.group().isEmpty()) {
                        edt_consent_otp.setValue("" + m.group());
                        btn_submit_consent_otp.setVisibility(View.VISIBLE);
                        img_otp_tick.setImageResource(R.drawable.tick_consent);
                    }
                }

            }
        }
    };

    @Override
    public void onResume() {
        super.onResume();
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(receiver, new IntentFilter("otp"));
    }

    @Override
    public void onPause() {
        super.onPause();
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(receiver);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == MY_CAMERA_PERMISSION_CODE) {
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(getActivity(), "camera permission granted", Toast.LENGTH_LONG).show();
                Intent cameraIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
                startActivityForResult(cameraIntent, CAMERA_REQUEST);
                /*Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                    intent.putExtra("android.intent.extras.CAMERA_FACING", android.hardware.Camera.CameraInfo.CAMERA_FACING_FRONT);
                    intent.putExtra("android.intent.extras.LENS_FACING_FRONT", 1);
                    intent.putExtra("android.intent.extra.USE_FRONT_CAMERA", true);
                } else {
                    intent.putExtra("android.intent.extras.CAMERA_FACING", 1);
                }
                startActivityForResult(intent, 100);*/
            } else {
                Toast.makeText(getActivity(), "camera permission denied", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CAMERA_REQUEST && resultCode == Activity.RESULT_OK) {
            Bitmap photo = (Bitmap) data.getExtras().get("data");
            image_consent_self.setImageBitmap(photo);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            photo.compress(Bitmap.CompressFormat.PNG, 25, baos);
            byte[] imageBytes = baos.toByteArray();
            encodedImage = Base64.encodeToString(imageBytes, Base64.DEFAULT);
            System.out.println("Converter_img :" + encodedImage);
            writeData(str_imagePath, imageBytes);
        }

    }

    private File createSelfieImage() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String imageFileName = timeStamp;
        File storageDir = getActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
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

    //popup window
    private void showCameraGallery(String image) {
        LayoutInflater li = LayoutInflater.from(getActivity());
        View promptsView = li.inflate(R.layout.camera_gallery_popup, null);
        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(getActivity());
        alertDialogBuilder.setView(promptsView);
        final AlertDialog alertDialog = alertDialogBuilder.create();
        alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        TextView tv_heading_text = promptsView.findViewById(R.id.tv_heading_text);
        ImageView gallery_click = promptsView.findViewById(R.id.imageview_gallery);
        ImageView camera_click = promptsView.findViewById(R.id.imageview_camera);
        three_image = image;
        tv_heading_text.setText("Selfie Photo");

        Window window = alertDialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();
        wlp.gravity = Gravity.CENTER;
        wlp.flags &= ~WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setAttributes(wlp);

        alertDialog.show();

        gallery_click.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean result = Utility.checkPermission(getActivity());
                userChoosenTask = "Choose from Library";
                if (result)
                    // galleryIntent(image);
                    alertDialog.dismiss();


            }
        });
        camera_click.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.N)
            @Override
            public void onClick(View v) {
                if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_DENIED) {
                    requestPermission();
                } else {
                    Intent cameraIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
                    startActivityForResult(cameraIntent, CAMERA_REQUEST);

                    /*Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                        intent.putExtra("android.intent.extras.CAMERA_FACING", android.hardware.Camera.CameraInfo.CAMERA_FACING_FRONT);
                        intent.putExtra("android.intent.extras.LENS_FACING_FRONT", 1);
                        intent.putExtra("android.intent.extra.USE_FRONT_CAMERA", true);
                    } else {
                        intent.putExtra("android.intent.extras.CAMERA_FACING", 1);
                    }
                    startActivityForResult(intent, 100);*/
                    alertDialog.dismiss();
                }
            }
        });
    }

    public static class Utility {
        public static final int MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE = 123;

        @TargetApi(Build.VERSION_CODES.JELLY_BEAN)
        public static boolean checkPermission(final Context context) {
            int currentAPIVersion = Build.VERSION.SDK_INT;
            if (currentAPIVersion >= android.os.Build.VERSION_CODES.M) {
                if (ContextCompat.checkSelfPermission(context, READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    if (ActivityCompat.shouldShowRequestPermissionRationale((Activity) context, READ_EXTERNAL_STORAGE)) {
                        androidx.appcompat.app.AlertDialog.Builder alertBuilder = new androidx.appcompat.app.AlertDialog.Builder(context);
                        alertBuilder.setCancelable(true);
                        alertBuilder.setTitle("Permission necessary");
                        alertBuilder.setMessage("External storage permission is necessary");
                        alertBuilder.setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                            @TargetApi(Build.VERSION_CODES.JELLY_BEAN)
                            public void onClick(DialogInterface dialog, int which) {
                                ActivityCompat.requestPermissions((Activity) context, new String[]{READ_EXTERNAL_STORAGE}, MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE);
                            }
                        });
                        androidx.appcompat.app.AlertDialog alert = alertBuilder.create();
                        alert.show();
                    } else {
                        ActivityCompat.requestPermissions((Activity) context, new String[]{READ_EXTERNAL_STORAGE}, MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE);
                    }
                    return false;
                } else {
                    return true;
                }
            } else {
                return true;
            }
        }
    }

    private void requestPermission() {
        ActivityCompat.requestPermissions(getActivity(),
                new String[]{android.Manifest.permission.CAMERA, WRITE_EXTERNAL_STORAGE, READ_EXTERNAL_STORAGE,
                }, PERMISSION_REQUEST_CODE);
    }

    private void AfterPatientEnrollmentSendOtpToEndUser(String token, Model_SentUserOtp model_sentUserOtp, String str_patientId) {
        final ProgressDialog pDialog = new ProgressDialog(getActivity());
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_VerifyOtp> otpCall = api_service_new.SentAfterUserPatientEnrolledComplete("Bearer " + token, model_sentUserOtp, str_patientId);
        otpCall.enqueue(new Callback<Model_VerifyOtp>() {
            @Override
            public void onResponse(Call<Model_VerifyOtp> call, Response<Model_VerifyOtp> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    String msg = response.body().getMessage();
                    if (status == 200) {
                        pDialog.dismiss();
                        //Toast.makeText(getActivity(), msg, Toast.LENGTH_SHORT).show();
                    } else if (status == 400) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), msg, Toast.LENGTH_SHORT).show();
                    } else if (status == 401) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), msg, Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<Model_VerifyOtp> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void SendOtpApi(Model_SendOtp model_sendOtp, String token, String str_patientId) {
        final ProgressDialog pDialog = new ProgressDialog(getActivity());
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_VerifyOtp> stringCall = api_service_new.SendOtpToRegistrerNo("Bearer " + token, model_sendOtp, str_patientId);
        stringCall.enqueue(new Callback<Model_VerifyOtp>() {
            @Override
            public void onResponse(Call<Model_VerifyOtp> call, Response<Model_VerifyOtp> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                        btn_submit_consent_selfie.setVisibility(View.VISIBLE);

                    } else if (status == 400) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    } else if (status == 401) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                    if (response.code() == 401) {
                        Toast.makeText(getActivity(), "OTP does not match with the one sent", Toast.LENGTH_SHORT).show();
                    }
                    Log.i("Failed :", "Failed");
                }
            }

            @Override
            public void onFailure(Call<Model_VerifyOtp> call, Throwable t) {
                pDialog.dismiss();
                Log.i("Failed :", t.getMessage());
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void SendSelfieimageToServer(String token, String str_selfieimage_path, String verification_type) {
        File file = new File(str_selfieimage_path);
        RequestBody requestFile =
                RequestBody.create(MediaType.parse("multipart/form-data"), file);
        // MultipartBody.Part is used to send also the actual file name
        MultipartBody.Part body =
                MultipartBody.Part.createFormData("image", file.getName(), requestFile);

        RequestBody verifyType = RequestBody.create(MultipartBody.FORM, verification_type);

        final ProgressDialog pDialog = new ProgressDialog(getActivity());
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_CommonResponse> call_otp = api_service_new.SendOtpSelfieToServer("Bearer " + token,
                verifyType, body);
        call_otp.enqueue(new Callback<Model_CommonResponse>() {
            @Override
            public void onResponse(Call<Model_CommonResponse> call, Response<Model_CommonResponse> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                        // here ask one alert dialog for do you want quick enrolled yes means going to diagnosis, no means going to questionaries

                        if (SharedPreferenceFactory.getSharedPreference().GetFirstTimeQuickEnroll(getActivity()).
                                equalsIgnoreCase("IsPatientFirstTimeCreate")) {
                            NavigateToDiagosisOrQuestionariesAlert();
                        } else if (SharedPreferenceFactory.getSharedPreference().GetFirstTimeQuickEnroll(getActivity())
                                .equalsIgnoreCase("IsAlreadyCreated")) {
                           /* FragmentManager f = getActivity().getSupportFragmentManager();
                            FragmentTransaction f_t = f.beginTransaction();
                            f_t.replace(R.id.contain, new Fragment_Patient_Diagnosis(), "Patient Diagnosis").commit();*/
                            FragmentManager f = getActivity().getSupportFragmentManager();
                            FragmentTransaction f_t = f.beginTransaction();
                            f_t.replace(R.id.contain, new Fragment_Questionaries(), "Patient Questionaries").commit();
                        }

                    } else if (status == 400) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    } else if (status == 401) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                    Toast.makeText(getActivity(), getResources().getString(R.string.error_status), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Model_CommonResponse> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void NavigateToDiagosisOrQuestionariesAlert() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setMessage("Do you want to quick enrolled!").setTitle("Patient Enrolled")

                .setCancelable(false)
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                       // SharedPreferenceFactory.getSharedPreference().SetFirstTimeQuickEnroll(getActivity(), "PatientNotChooseQuestionnarie");
                        Intent intent = new Intent(getActivity(), Activity_Dashboard.class);
                        startActivity(intent);
                        getActivity().finish();
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        //  Action for 'NO' Button
                       // SharedPreferenceFactory.getSharedPreference().SetFirstTimeQuickEnroll(getActivity(), "IsPatientFirstTimeCreate");
                        dialog.cancel();
                        FragmentManager f = getActivity().getSupportFragmentManager();
                        FragmentTransaction f_t = f.beginTransaction();
                        f_t.replace(R.id.contain, new Fragment_Questionaries(), "Patient Questionaries").commit();
                    }
                });

        AlertDialog alert = builder.create();
        alert.setTitle("Patient Enrolled");
        alert.show();
    }

    // translator
    private void TranslateOtp() {
        TranslateAPI translateAPI = new TranslateAPI(Language.AUTO_DETECT, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(getActivity()),
                "Step, Confirmation, OTP Verification, Please enter the OTP sent to the mobile, Verify now, Did't receive any code,RESEND NEW OTP CODE,Photo Verification,Click to upload image, Submit");

        translateAPI.setTranslateListener(new TranslateAPI.TranslateListener() {
            @Override
            public void onSuccess(String translatedText) {
                Log.i("ConsentTranslator>> :", translatedText);

                String strSplit[] = translatedText.split("[\\、,.]");
                txt_step.setText("" + strSplit[0]);
                txt_confirmation.setText("" + strSplit[1]);
                txt_otp_verification.setText("" + strSplit[2]);
                txt_consent_otp_mobileno.setText("" + strSplit[3]);
                btn_submit_consent_otp.setText("" + strSplit[4]);
                txt_consent_receive_not.setText("" + strSplit[5]);
                txt_consent_resend_otp.setText("" + strSplit[6]);
                txt_photoverification.setText("" + strSplit[7]);
                txt_consent_clicktoupload.setText("" + strSplit[8]);
                btn_submit_consent_selfie.setText("" + strSplit[9]);
            }

            @Override
            public void onFailure(String ErrorText) {

            }
        });
    }

}

