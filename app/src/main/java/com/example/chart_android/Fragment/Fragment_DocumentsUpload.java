package com.example.chart_android.Fragment;

import android.Manifest;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.chart_android.Models.Model_CommonResponse;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_Patient_EnrollPost;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiClient;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.Constant;
import com.example.chart_android.Utils.NetworkUtils;
import com.mannan.translateapi.Language;
import com.mannan.translateapi.TranslateAPI;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static android.app.Activity.RESULT_OK;
import static com.example.chart_android.Fragment.Fragment_ConsentProviderInformation.Utility.MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE;
import static com.example.chart_android.Fragment.Fragment_PatientEnrollment_Tab.IsFilledTab;
import static com.example.chart_android.Fragment.Fragment_PatientEnrollment_Tab.IstabSelectedIcons;
import static com.example.chart_android.Fragment.Fragment_PatientEnrollment_Tab.tabLayout;
import static com.example.chart_android.Fragment.Fragment_PatientEnrollment_Tab.viewPager;

public class Fragment_DocumentsUpload extends Fragment implements View.OnClickListener {
    private ImageView img_ic_card, img_capture_photo, img_address_card_back, img_address_card;
    private TextView btn_upload_submit, txt_step, txt_upload_documet;
    private LinearLayout layout_id_card, layout_caputure_proof, layout_address_proof_front, layout_address_proof_back;

    private Spinner spn_ic_card, spn_address_id;
    String str_IdCardimagePath, str_captureImagePath, str_FrontimagePath, str_BackimagePath,
            str_patientId, encodedImage;
    public static int choice;
    private ApiInterface api_service_new;
    private Model_Patient_EnrollPost.Patient_Data patient_data;
    private static final int CAMERA_REQUEST = 1888;

    private ArrayList str_photoID = new ArrayList(Arrays.asList("Select ID Proof", "Aadhar Card", "Electoral Identity", "Employee ID / Staff ID", "Passport", "Driving License", "Health Cards"));
    private ArrayList str_addressProof = new ArrayList(Arrays.asList("Select Address Proof", "Aadhar Card", "Electoral Identity", "Employee ID / Staff ID", "Passport", "Driving License", "Health Cards"));

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_documentupload_new, null);

        initView(root);

        /*if (!NetworkUtils.isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
            ArrayAdapter dataAdapter = new ArrayAdapter(getActivity(), android.R.layout.simple_spinner_item, str_photoID);
            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spn_ic_card.setAdapter(dataAdapter);

            ArrayAdapter address_adapter = new ArrayAdapter(getActivity(), android.R.layout.simple_spinner_item, str_addressProof);
            address_adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spn_address_id.setAdapter(dataAdapter);
        } else {
            // without working translator

        }*/

        if (!NetworkUtils.isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
        } else {
            TranslatePatientUpload();
        }

        return root;
    }

    private void initView(View root) {

        spn_ic_card = root.findViewById(R.id.spn_ic_card);
        spn_address_id = root.findViewById(R.id.spn_address_id);
        img_address_card_back = root.findViewById(R.id.img_address_card_back);
        img_address_card = root.findViewById(R.id.img_address_card);
        img_capture_photo = root.findViewById(R.id.img_capture_photo);
        img_ic_card = root.findViewById(R.id.img_ic_card);
        layout_id_card = root.findViewById(R.id.layout_id_card);
        layout_caputure_proof = root.findViewById(R.id.layout_caputure_proof);
        layout_address_proof_front = root.findViewById(R.id.layout_address_proof_fron);
        layout_address_proof_back = root.findViewById(R.id.layout_address_proof_back);
        txt_step = root.findViewById(R.id.txt_step);
        txt_upload_documet = root.findViewById(R.id.txt_upload_documet);
        btn_upload_submit = root.findViewById(R.id.btn_upload_submit);

        layout_id_card.setOnClickListener(this);
        layout_caputure_proof.setOnClickListener(this);
        layout_address_proof_front.setOnClickListener(this);
        layout_address_proof_back.setOnClickListener(this);
        btn_upload_submit.setOnClickListener(this);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (Constant.IsFilledTabTwo.equals("TabTwo")) {
                    Constant.IsFilledTabTwo = "";
                    viewPager.setCurrentItem(2);
                    tabLayout.getTabAt(2).setIcon(IstabSelectedIcons[2]);
                    tabLayout.getTabAt(1).setIcon(IsFilledTab[1]);
                    tabLayout.getTabAt(0).setIcon(IsFilledTab[0]);
                }
            }
        }, 100);

        choice = 0;
        patient_data = SharedPreferenceFactory.getSharedPreference().GetPatientEnrollDetails(getActivity());
        if (patient_data != null) {
            str_patientId = patient_data.getPatient_id();
            Constant.PatienId = str_patientId;
        }

        ArrayAdapter dataAdapter = new ArrayAdapter(getActivity(), android.R.layout.simple_spinner_item, str_photoID);
        dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spn_ic_card.setAdapter(dataAdapter);

        ArrayAdapter address_adapter = new ArrayAdapter(getActivity(), android.R.layout.simple_spinner_item, str_addressProof);
        address_adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spn_address_id.setAdapter(address_adapter);

        spn_ic_card.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        spn_address_id.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

    }

    private void onSubmitComplete() {
        SharedPreferenceFactory.getSharedPreference().SetFirstTimeQuickEnroll(getActivity(), "IsPatientFirstTimeCreate");
        FragmentManager fm = getActivity().getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.replace(R.id.contain, new Fragment_PatientConsent_Tab(), "PatientConsent_Tab").commit();
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btn_upload_submit) {
            if (str_FrontimagePath == null && str_BackimagePath == null) {
                //continue
            } else if (str_FrontimagePath != null) {
                Toast.makeText(getActivity(), "Please take back Id proof", Toast.LENGTH_SHORT).show();
                return;
            } else if (str_BackimagePath != null) {
                Toast.makeText(getActivity(), "Please take front Id proof", Toast.LENGTH_SHORT).show();
                return;
            }

            Model_LoginUserDetails userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(getActivity());

            str_patientId = Constant.PatienId;
            Log.i("Upload_Id :", str_patientId);

            if (str_patientId != null) {
                if (str_IdCardimagePath != null || str_captureImagePath != null || (str_FrontimagePath != null && str_BackimagePath != null)) {
                    UploadImageAndDocumentToServer(userDetails.getToken(), str_patientId, str_IdCardimagePath, str_captureImagePath,
                            str_FrontimagePath, str_BackimagePath, "");
                } else {
                    onSubmitComplete();
                }
            }
        } else if (v.getId() == R.id.layout_id_card) {
            choice = 1;
            try {
                createIDCardFile(); // id card proof
            } catch (IOException e) {
                e.printStackTrace();
            }
            Intent cameraIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
            startActivityForResult(cameraIntent, CAMERA_REQUEST);
        } else if (v.getId() == R.id.layout_caputure_proof) {
            choice = 2;
            //requestRead();
            try {
                CapturedPhoto(); // capture proof
            } catch (IOException e) {
                e.printStackTrace();
            }
            Intent photointent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
            startActivityForResult(photointent, CAMERA_REQUEST);
        } else if (v.getId() == R.id.layout_address_proof_fron) {
            choice = 3;
            try {
                FrontImageFile(); // address proof front
            } catch (IOException e) {
                e.printStackTrace();
            }
            Intent frontimage = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
            startActivityForResult(frontimage, CAMERA_REQUEST);
        } else if (v.getId() == R.id.layout_address_proof_back) {
            choice = 4;
            try {
                BackImageFile(); // address proof back
            } catch (IOException e) {
                e.printStackTrace();
            }
            Intent backimage = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
            startActivityForResult(backimage, CAMERA_REQUEST);
        }
    }

    private File createIDCardFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String imageFileName = timeStamp;
        File storageDir = getActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".png", storageDir);
        str_IdCardimagePath = image.getAbsolutePath();
        return image;
    }

    // captured image
    private File CapturedPhoto() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String imageFileName = timeStamp;
        File storageDir = getActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".png", storageDir);
        str_captureImagePath = image.getAbsolutePath();
        return image;
    }

    // front image
    private File FrontImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String imageFileName = timeStamp;
        File storageDir = getActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".png", storageDir);
        str_FrontimagePath = image.getAbsolutePath();
        return image;
    }

    // back image
    private File BackImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String imageFileName = timeStamp;
        File storageDir = getActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".png", storageDir);
        str_BackimagePath = image.getAbsolutePath();
        return image;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CAMERA_REQUEST && resultCode == Activity.RESULT_OK) {
            if (choice == 1) {
                Bitmap photo = (Bitmap) data.getExtras().get("data");
                img_ic_card.setImageBitmap(photo);
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                photo.compress(Bitmap.CompressFormat.PNG, 25, baos);
                byte[] imageBytes = baos.toByteArray();
                encodedImage = Base64.encodeToString(imageBytes, Base64.DEFAULT);
                System.out.println("UploadCapture :" + encodedImage);
                writeData(str_IdCardimagePath, imageBytes);
            } else if (choice == 2) {
                Bitmap photo = (Bitmap) data.getExtras().get("data");
                img_capture_photo.setImageBitmap(photo);
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                photo.compress(Bitmap.CompressFormat.PNG, 25, baos);
                byte[] imageBytes = baos.toByteArray();
                writeCapturedImage(str_captureImagePath, imageBytes);
            } else if (choice == 3) {
                Bitmap photo = (Bitmap) data.getExtras().get("data");
                img_address_card.setImageBitmap(photo);
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                photo.compress(Bitmap.CompressFormat.PNG, 25, baos);
                byte[] imageBytes = baos.toByteArray();
                WriteFrontImage(str_FrontimagePath, imageBytes);
            } else if (choice == 4) {
                Bitmap photo = (Bitmap) data.getExtras().get("data");
                img_address_card_back.setImageBitmap(photo);
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                photo.compress(Bitmap.CompressFormat.PNG, 25, baos);
                byte[] imageBytes = baos.toByteArray();
                WriteBackImage(str_BackimagePath, imageBytes);
            }
        }

    }

    // Id Card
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

    // captured image
    public void writeCapturedImage(String filePath, byte[] imageBytes) {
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

    // Front image
    private void WriteFrontImage(String filePath, byte[] imageBytes) {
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

    // Back image
    private void WriteBackImage(String filePath, byte[] imageBytes) {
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

    private void UploadImageAndDocumentToServer(String token, final String patient_id,
                                                String str_selfieimage_path, String str_captureImagePath,
                                                String str_BackimagePath, String str_FrontimagePath,
                                                String str_MedicalimagePath) {

        final File file = new File(str_selfieimage_path);
        File file3 = null;
        File file1 = null;
        File file2 = null;
        File file4 = null;

        MultipartBody.Part body1 = null;
        MultipartBody.Part body2 = null;
        MultipartBody.Part body3 = null;
        MultipartBody.Part body4 = null;

        RequestBody requestFile =
                RequestBody.Companion.create(file, MediaType.parse("multipart/form-data"));

        // MultipartBody.Part is used to send also the actual file name
        MultipartBody.Part body = MultipartBody.Part.createFormData("photograph", file.getName(), requestFile);

        if (str_captureImagePath != null) {
            file3 = new File(str_captureImagePath);
            body3 = MultipartBody.Part.createFormData("address_proof", file3.getName(), requestFile);
        }

        if (str_BackimagePath != null) {
            file1 = new File(str_BackimagePath);
            body1 = MultipartBody.Part.createFormData("back_photo_id", file1.getName(), requestFile);
        }

        if (str_FrontimagePath != null) {
            file2 = new File(str_FrontimagePath);
            body2 = MultipartBody.Part.createFormData("front_photo_id", file2.getName(), requestFile);
        }

        if (str_MedicalimagePath != null) {
            file4 = new File(str_MedicalimagePath);
            body4 = MultipartBody.Part.createFormData("medical_license", file4.getName(), requestFile);
        }

        final ProgressDialog pDialog = new ProgressDialog(getActivity());
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        RequestBody namePart = RequestBody.create(MultipartBody.FORM, patient_id);

        Call<Model_CommonResponse> call_upload = api_service_new.SendDocumentsToServer
                ("Bearer " + token, namePart, body, body1, body2, body3, body4);
        final File refFile1 = file1;
        final File refFile2 = file2;
        final File refFile3 = file3;
        final File refFile4 = file4;

        call_upload.enqueue(new Callback<Model_CommonResponse>() {
            @Override
            public void onResponse(Call<Model_CommonResponse> call, Response<Model_CommonResponse> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    String msg = response.body().getMessage();
                    if (status == 200) {
                        pDialog.dismiss();
                        // if file is already presented then we have to delete it.
                        if (file.exists()) {
                            file.delete();
                        }
                        if (refFile1!=null && refFile1.exists()) {
                            refFile1.delete();
                        }
                        if (refFile2!=null && refFile2.exists()) {
                            refFile2.delete();
                        }
                        if (refFile3!=null && refFile3.exists()) {
                            refFile3.delete();
                        }
                        if (refFile4!=null && refFile4.exists()) {
                            refFile4.delete();
                        }
                        Toast.makeText(getActivity(), msg, Toast.LENGTH_SHORT).show();
                        onSubmitComplete();
                    } else if (status == 400) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), msg, Toast.LENGTH_SHORT).show();
                    } else if (status == 401) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), msg, Toast.LENGTH_SHORT).show();
                    } else if (status == 500) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), msg, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                    Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Model_CommonResponse> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // language translator
    private void TranslatePatientUpload() {
        TranslateAPI translateAPI = new TranslateAPI(Language.AUTO_DETECT, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(getActivity()),
                "Step, Upload Documents, Submit");

        translateAPI.setTranslateListener(new TranslateAPI.TranslateListener() {
            @Override
            public void onSuccess(String translatedText) {
                String strSplit[] = translatedText.split("[\\、,.]");

                txt_step.setText(strSplit[0]);
                txt_upload_documet.setText(strSplit[1]);
                btn_upload_submit.setText(strSplit[2]);
            }

            @Override
            public void onFailure(String ErrorText) {

            }
        });
    }

}
