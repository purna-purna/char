package com.example.chart_android.Fragment;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Environment;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chart_android.Activity.ActivityDiagnosisCheckListPage;
import com.example.chart_android.Activity.Activity_Dashboard;
import com.example.chart_android.Adapter.Adapter_Patient_DiagnosisForm;
import com.example.chart_android.Adapter.Adapter_Patient_DiagnosisView;
import com.example.chart_android.Adapter.Adapter_Patient_Diagnosis_1;
import com.example.chart_android.Models.Field_Data_New;
import com.example.chart_android.Models.Form_Data_New;
import com.example.chart_android.Models.Model_Basic_General_iInfo;
import com.example.chart_android.Models.Model_Basic_info_post;
import com.example.chart_android.Models.Model_CommonResponse;
import com.example.chart_android.Models.Model_DiagnosisFields;
import com.example.chart_android.Models.Model_DiagnosisTest;
import com.example.chart_android.Models.Model_Diagnosis_Info;
import com.example.chart_android.Models.Model_Diagnosis_JoinInfo;
import com.example.chart_android.Models.Model_Diagnosis_Post;
import com.example.chart_android.Models.Model_GetDiagnosisParameter;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_Patient_EnrollPost;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiClient;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.Constant;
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
import java.util.ArrayList;
import java.util.Date;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static com.example.chart_android.Adapter.Adapter_Patient_Diagnosis_1.generalIInfo;

public class Fragment_Patient_Diagnosis extends Fragment implements CompoundButton.OnCheckedChangeListener,
        View.OnClickListener {

    private RecyclerView MRecycler, recy_view, rcy_patient_child_diagnosis;

    private Adapter_Patient_Diagnosis_1 adapter_patient_diagnosis_1;
    private Adapter_Patient_DiagnosisView adapter_patient_diagnosis_2;

    private Button btn_basic_submit, btn_basic_submit_new, btn_submit_all_test;
    private ImageView img_tick, img_click_anim, adapter_image;
    private LinearLayout layout_childview;

    private Toolbar toolbar;
    private TextView text_header;
    private SwitchCompat measurement_system;

    private ApiInterface api_service_new;
    private ArrayList<Model_DiagnosisTest.Data> data;
    private ArrayList<Model_DiagnosisFields.Data> dataField;
    private Model_GetDiagnosisParameter.BasicData basicData;
    private ArrayList<Model_GetDiagnosisParameter.FormDdata> formDdata;
    private Model_Diagnosis_Post.Diagnosis_Data diagnosis_data;
    private Adapter_Patient_DiagnosisForm adapter_patient_childDiagnosis;
    private static final int CAMERA_REQUEST = 1888;

    private String str_captureImagePath = "";
    Bitmap photo;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_patient_diagnosis_1, null);
        InitView(root);
        return root;
    }

    private void InitView(View view) {
        //Clearing for fresh start of selecting diagnosis items from grid
        Constant.form_Title.clear();
        Constant.enableFetchForIds.clear();
        System.out.println("::::::: BEFORE ADDING HER" + Constant.enableFetchForIds.size());

        toolbar = getActivity().findViewById(R.id.toolbar);
        text_header = getActivity().findViewById(R.id.text_header);

        measurement_system = view.findViewById(R.id.measurement_system);
        btn_basic_submit = view.findViewById(R.id.btn_basic_submit);
        btn_basic_submit_new = view.findViewById(R.id.btn_basic_submit_new);
        btn_submit_all_test = view.findViewById(R.id.btn_submit_all_test);
        img_tick = view.findViewById(R.id.img_tick);
        img_click_anim = view.findViewById(R.id.img_click_anim);
        layout_childview = view.findViewById(R.id.layout_childview);

        measurement_system.setOnCheckedChangeListener(this);
        btn_basic_submit_new.setVisibility(View.GONE);

        MRecycler = (RecyclerView) view.findViewById(R.id.rcy_patient_diagnosis_1);
        recy_view = (RecyclerView) view.findViewById(R.id.recy_view);
        rcy_patient_child_diagnosis = (RecyclerView) view.findViewById(R.id.rcy_patient_child_diagnosis);
        // MRecycler.setVisibility(View.GONE);

        GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 3, GridLayoutManager.VERTICAL, false);
        //gridLayoutManager.setOrientation(LinearLayoutManager.VERTICAL); // set Horizontal Orientation
        MRecycler.setLayoutManager(gridLayoutManager);

        GridLayoutManager gridLayoutManager_ = new GridLayoutManager(getActivity(), 3, GridLayoutManager.VERTICAL, false);
        recy_view.setLayoutManager(gridLayoutManager_);

        rcy_patient_child_diagnosis.setLayoutManager(new LinearLayoutManager(getActivity()));

        Model_LoginUserDetails userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(getActivity());
        Model_Diagnosis_Info model_diagnosis_info = new Model_Diagnosis_Info(1);
        TestDiagnosis();
        if (!userDetails.getToken().isEmpty()) {
            DiagnosisFields(userDetails.getToken(), model_diagnosis_info);
        }

        btn_basic_submit_new.setOnClickListener(this);
        btn_submit_all_test.setOnClickListener(this);

        if (!NetworkUtils.isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
            text_header.setText("Patient Diagnosis");
        } else {
            // without connect translator
            text_header.setText("Patient Diagnosis");
            TranslateDiagnosis();
        }
    }

    private void DiagnosisFields(String token, Model_Diagnosis_Info model_diagnosis_info) {
        final ProgressDialog pDialog = new ProgressDialog(getActivity());
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_DiagnosisFields> call = api_service_new.GetDiagnosisFields("Bearer " + token, model_diagnosis_info);
        call.enqueue(new Callback<Model_DiagnosisFields>() {
            @Override
            public void onResponse(Call<Model_DiagnosisFields> call, Response<Model_DiagnosisFields> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        pDialog.dismiss();
                        dataField = response.body().getData();
                        ArrayList<Model_Basic_General_iInfo> model_basic_general_iInfo = new ArrayList<Model_Basic_General_iInfo>();
                        for (int i = 0; i < dataField.size(); i++) {
                            Model_Basic_General_iInfo obj = new Model_Basic_General_iInfo();
                            obj.setUnit_id(dataField.get(i).getUNIT_ID());
                            obj.setParameter_id(dataField.get(i).getPARAMETER_ID());
                            obj.setValue(0);
                            model_basic_general_iInfo.add(obj);
                        }
                        Constant.model_basic_info_post.setPatient_id(dataField.get(0).getID());
                        Constant.model_basic_info_post.setGeneral_info(model_basic_general_iInfo);
                        adapter_patient_diagnosis_1 = new Adapter_Patient_Diagnosis_1(getActivity(), dataField, MRecycler, btn_basic_submit, img_tick, img_click_anim);
                        MRecycler.setAdapter(adapter_patient_diagnosis_1);
                        adapter_patient_diagnosis_1.notifyDataSetChanged();
                    } else if (status == 400) {
                        pDialog.dismiss();

                    } else if (status == 401) {
                        pDialog.dismiss();
                    }

                }
            }

            @Override
            public void onFailure(Call<Model_DiagnosisFields> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }

    private void TestDiagnosis() {
        final ProgressDialog pDialog = new ProgressDialog(getActivity());
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_DiagnosisTest> diagnosisTestCall = api_service_new.GetDiagnosisTest();
        diagnosisTestCall.enqueue(new Callback<Model_DiagnosisTest>() {
            @Override
            public void onResponse(Call<Model_DiagnosisTest> call, Response<Model_DiagnosisTest> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        pDialog.dismiss();
                        data = response.body().getData();

                        adapter_patient_diagnosis_2 = new Adapter_Patient_DiagnosisView(getActivity(), data);
                        recy_view.setAdapter(adapter_patient_diagnosis_2);
                        adapter_patient_diagnosis_2.notifyDataSetChanged();

                        adapter_patient_diagnosis_2.setCallBackListner(new Adapter_Patient_DiagnosisView.AddChildId() {
                            @Override
                            public void onAddID(String id, String name) {
                                //PatientChildDiagnosisView(id);
                                Intent intent = new Intent(getContext(), ActivityDiagnosisCheckListPage.class);
                                intent.putExtra("diagnosis_name", name);
                                intent.putExtra("diagnosis_id", id);
                                startActivity(intent);
                            }
                        });

                    } else if (status == 400) {
                        pDialog.dismiss();
                    } else if (status == 401) {
                        pDialog.dismiss();
                    }
                }
            }

            @Override
            public void onFailure(Call<Model_DiagnosisTest> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        if(buttonView.getId() == R.id.measurement_system) {
            Log.i("switch_compat", isChecked + "");
        }
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btn_basic_submit_new) {
            img_tick.setImageResource(R.drawable.tick_consent);
            Model_LoginUserDetails userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(getActivity());
            SendBasicInfoDetailsToServer(userDetails.getToken());
        } else if (v.getId() == R.id.btn_submit_all_test) {
            // when user going take all test finally submit here
            img_tick.setImageResource(R.drawable.tick_consent);

            Model_LoginUserDetails userdetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(getActivity());
            if (userdetails.getToken() != null) {
                if (Constant.form_Title != null) {
                    Model_Diagnosis_JoinInfo info = new Model_Diagnosis_JoinInfo();
                    Model_Patient_EnrollPost.Patient_Data patient_data = SharedPreferenceFactory.getSharedPreference().GetPatientEnrollDetails(getActivity());
                    info.setPatient_id(patient_data.getPatient_id());
                    info.setNotes("");
                    ArrayList<Form_Data_New> obj_formdata_list = new ArrayList<>();

                    ArrayList<Field_Data_New> fieldData_new = new ArrayList<>();
                    for (int j = 0; j < generalIInfo.size(); j++) {
                        Field_Data_New dataNew = new Field_Data_New();
                        dataNew.setParameter_id(String.valueOf(generalIInfo.get(j).getParameter_id()));
                        dataNew.setUnit_id(String.valueOf(generalIInfo.get(j).getUnit_id()));
                        dataNew.setValue(String.valueOf(generalIInfo.get(j).getValue()));
                        fieldData_new.add(dataNew);
                    }
                    Form_Data_New lformNew = new Form_Data_New();
                    lformNew.setField_data(fieldData_new);
                    lformNew.setForm_id("1");
                    obj_formdata_list.add(lformNew);

                    for (int index = 0; index < Constant.form_Title.size(); index++) {
                        Form_Data_New form_data_new = new Form_Data_New();
                        form_data_new.setForm_id(String.valueOf(Constant.form_Title.get(index).getFORM_ID()));
                        ArrayList<Field_Data_New> fieldDataNews = new ArrayList<>();
                        for (int i = 0; i < Constant.form_Title.get(index).getFIELDS().size(); i++) {
                            Field_Data_New field_data_new = new Field_Data_New();
                            field_data_new.setParameter_id(String.valueOf(Constant.form_Title.get(index).getFIELDS().get(i).getPARAMETER_ID()));
                            field_data_new.setUnit_id(String.valueOf(Constant.form_Title.get(index).getFIELDS().get(i).getUNIT_ID()));
                            field_data_new.setValue(Constant.form_Title.get(index).getFIELDS().get(i).getStr_edt());
                            fieldDataNews.add(field_data_new);
                        }
                        form_data_new.setField_data(fieldDataNews);
                        obj_formdata_list.add(form_data_new);
                    }

                    info.setForm_data(obj_formdata_list);
                    SendDiagnosisDetailsToServer(userdetails.getToken(), info); // old api json array
                    Gson gson = new Gson();
                    String str = gson.toJson(info, Model_Diagnosis_JoinInfo.class);
                    Log.i("Submit_Diagnosis :", str);

                    //SendDiagnosisTest(userdetails.getToken(), patient_data.getPatient_id(), obj_formdata_list, str_captureImagePath);
                }
            }
        }
    }

    private void SendBasicInfoDetailsToServer(String token) {
        final ProgressDialog pDialog = new ProgressDialog(getActivity());
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_CommonResponse> call = api_service_new.SendBasicInfoFieldToServer("Bearer " + token,
                Constant.model_basic_info_post);
        call.enqueue(new Callback<Model_CommonResponse>() {
            @Override
            public void onResponse(Call<Model_CommonResponse> call, Response<Model_CommonResponse> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    String msg = response.body().getMessage();
                    if (status == 200) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), msg, Toast.LENGTH_SHORT).show();
                        Constant.model_basic_info_post = new Model_Basic_info_post();
                    } else if (status == 400) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), msg, Toast.LENGTH_SHORT).show();
                    } else if (status == 401) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), msg, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<Model_CommonResponse> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // final language translator
    private void TranslateDiagnosis() {
        TranslateAPI translateAPI = new TranslateAPI(Language.AUTO_DETECT, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(getActivity()),
                "Patient Diagnosis, Basic Information, Measurement system, Submit");

        translateAPI.setTranslateListener(new TranslateAPI.TranslateListener() {
            @Override
            public void onSuccess(String translatedText) {
                Log.i("DiagnosisTrans :", translatedText);

                String strSplit[] = translatedText.split("[\\、,.]");

                if (strSplit[0] != null) {
                    text_header.setText("" + strSplit[0]);
                }
                measurement_system.setText("" + strSplit[2]);
                btn_basic_submit_new.setText("" + strSplit[3]);
            }

            @Override
            public void onFailure(String ErrorText) {

            }
        });
    }

    private void refreshPage() {
        if (Constant.form_Title.size() > 0) {
            layout_childview.setVisibility(View.VISIBLE);
            if (adapter_patient_childDiagnosis != null) {
                adapter_patient_childDiagnosis.notifyDataSetChanged();
            } else {
                adapter_patient_childDiagnosis = new Adapter_Patient_DiagnosisForm(getActivity(),
                        Constant.form_Title, new Adapter_Patient_DiagnosisForm.AddPhotoView() {
                    @Override
                    public void onAddImageNew(ImageView imageView) {
                        try {
                            CapturedPhoto(); // capture test graph
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                        Intent photointent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
                        startActivityForResult(photointent, CAMERA_REQUEST);
                        adapter_image = new ImageView(getActivity());
                        adapter_image = imageView;
                    }
                });
                rcy_patient_child_diagnosis.setAdapter(adapter_patient_childDiagnosis);
            }
        }
    }

    // child view creating dynamic
    private void PatientChildDiagnosisView(final String id) {
        final ProgressDialog pDialog = new ProgressDialog(getActivity());
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_GetDiagnosisParameter> diagnosischild = api_service_new.GetDiagnosisParameter(id);
        diagnosischild.enqueue(new Callback<Model_GetDiagnosisParameter>() {
            @Override
            public void onResponse(Call<Model_GetDiagnosisParameter> call, Response<Model_GetDiagnosisParameter> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        pDialog.dismiss();
                        layout_childview.setVisibility(View.VISIBLE);

                        basicData = response.body().getBasic_data();
                        formDdata = response.body().getForm_data();

                        // Constant.diagnosis_subDivision_Name.add(basicData.getDIAGNOSIS_SUB_DIVISION_NAME());
//                        boolean isFalg = false;
//                        if (!Constant.form_Title.isEmpty()) {
//                            for (int i = 0; i < Constant.form_Title.size(); i++) {
//                                if (Constant.form_Title.get(i).getFORM_ID() == formDdata.get(0).getFORM_ID()) {
//                                    isFalg = true;
//                                }
//                            }
//                        } else {
//                            isFalg = true;
//                            Model_GetDiagnosisParameter.FormDdata formDdata1 = formDdata.get(0);
//                            Constant.form_Title.add(formDdata1);
//                        }

                        for (int i = 0; i < formDdata.size(); i++) {
                            Constant.form_Title.add(formDdata.get(i));
                        }

//                        if (!isFalg) {
//                            Model_GetDiagnosisParameter.FormDdata formDdata1 = formDdata.get(0);
//                            Constant.form_Title.add(formDdata1);
//                        }

                        ArrayList<Model_GetDiagnosisParameter.FormDdata> ldata = new ArrayList<>();
                        ldata.addAll(Constant.form_Title);

                        adapter_patient_childDiagnosis = new Adapter_Patient_DiagnosisForm(getActivity(),
                                ldata, new Adapter_Patient_DiagnosisForm.AddPhotoView() {
                            @Override
                            public void onAddImageNew(ImageView imageView) {
                                try {
                                    CapturedPhoto(); // capture test graph
                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                                Intent photointent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
                                startActivityForResult(photointent, CAMERA_REQUEST);
                                adapter_image = new ImageView(getActivity());
                                adapter_image = imageView;
                            }
                        });
                        rcy_patient_child_diagnosis.setAdapter(adapter_patient_childDiagnosis);
                    } else if (status == 400) {
                        pDialog.dismiss();
                        Toast.makeText(getContext(), "Unable to process your request", Toast.LENGTH_SHORT).show();
                    } else if (status == 401) {
                        pDialog.dismiss();
                        Toast.makeText(getContext(), "Unable to process your request", Toast.LENGTH_SHORT).show();
                    } else if (status == 500) {
                        pDialog.dismiss();
                        Toast.makeText(getContext(), "Internal Server", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<Model_GetDiagnosisParameter> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(getContext(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // submit All test info
    private void SendDiagnosisDetailsToServer(String token, Model_Diagnosis_JoinInfo info) {
        final ProgressDialog pDialog = new ProgressDialog(getActivity());
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_Diagnosis_Post> call = api_service_new.SendDiagnosisData("Bearer " + token,
                info);
        call.enqueue(new Callback<Model_Diagnosis_Post>() {
            @Override
            public void onResponse(Call<Model_Diagnosis_Post> call, Response<Model_Diagnosis_Post> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        pDialog.dismiss();
                        diagnosis_data = response.body().getDiagnosis_data();
                        Constant.array_form = new ArrayList<>();
                        Constant.form_data_new = new Form_Data_New();
                        Constant.form_Title = new ArrayList<>();
                        Constant.diagnosis_subDivision_Name = new ArrayList<>();
                        Constant.diagnosisTitle = new ArrayList<>();
                        Constant.str_basic_Data = new ArrayList<>();

                        // once all test details submit then move to report page
                        if (diagnosis_data.getDiagnosis_id() != null) {
                            FragmentManager manager = getActivity().getSupportFragmentManager();
                            FragmentTransaction transaction = manager.beginTransaction();
                            Fragment_Diagnosis_TestReportPrint fragment = new Fragment_Diagnosis_TestReportPrint();
                            Bundle bundle = new Bundle();
                            bundle.putString("DiagnosisId", diagnosis_data.getDiagnosis_id());
                            fragment.setArguments(bundle);
                            transaction.replace(R.id.contain, fragment).commit();
                        }

                        Toast.makeText(getActivity(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    } else if (status == 400) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    } else if (status == 401) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                    if (response.code() == 400) {
                        Toast.makeText(getActivity(), "Required Field Missing", Toast.LENGTH_SHORT).show();
                    }

                }
            }

            @Override
            public void onFailure(Call<Model_Diagnosis_Post> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void SendDiagnosisTest(String token, String patientId, ArrayList<Form_Data_New> form_data_news,
                                   String strImagePath) {
        MediaType mediaType = MediaType.parse("text/plain");

        MultipartBody.Builder builder = new MultipartBody.Builder();
        builder.setType(MultipartBody.FORM);

        for (int i = 0; i < form_data_news.size(); i++) {
            builder.addFormDataPart("form_data[][form_id]", form_data_news.get(i).getForm_id());
            for (int index = 0; index < form_data_news.get(i).getField_data().size(); index++) {
                builder.addFormDataPart("form_data[][field_data][][parameter_id]", form_data_news.get(i).getField_data().get(index).getParameter_id());
                builder.addFormDataPart("form_data[][field_data][][unit_id]", form_data_news.get(i).getField_data().get(index).getUnit_id());
                builder.addFormDataPart("form_data[][field_data][][value]", form_data_news.get(i).getField_data().get(index).getValue());
            }
            //builder.build();
        }
        MultipartBody requestBody = builder.build();

        File file = new File(strImagePath);

        RequestBody requestFile =
                RequestBody.create(MediaType.parse("multipart/form-data"), file);
        MultipartBody.Part body1 =
                MultipartBody.Part.createFormData("document_data", file.getName(), requestFile);
        RequestBody PatientId = RequestBody.create(MultipartBody.FORM, patientId);
        RequestBody notes = RequestBody.create(MultipartBody.FORM, "");

        final ProgressDialog pDialog = new ProgressDialog(getActivity());
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_Diagnosis_Post> call = api_service_new.SentDiagnosisToServer("Bearer " + token,
                requestBody, PatientId, notes, body1);
        call.enqueue(new Callback<Model_Diagnosis_Post>() {
            @Override
            public void onResponse(Call<Model_Diagnosis_Post> call, Response<Model_Diagnosis_Post> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        pDialog.dismiss();
                    } else if (status == 400) {
                        pDialog.dismiss();
                    } else if (status == 401) {
                        pDialog.dismiss();
                    }
                } else {
                    pDialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<Model_Diagnosis_Post> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // capture image from back camera
    private File CapturedPhoto() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String imageFileName = timeStamp;
        File storageDir = getActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".png", storageDir);
        str_captureImagePath = image.getAbsolutePath();
        return image;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CAMERA_REQUEST && resultCode == Activity.RESULT_OK) {
            photo = (Bitmap) data.getExtras().get("data");
            adapter_image.setImageBitmap(photo);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            photo.compress(Bitmap.CompressFormat.PNG, 25, baos);
            byte[] imageBytes = baos.toByteArray();
            String encodedImage = Base64.encodeToString(imageBytes, Base64.DEFAULT);
            Log.i("DiagnosisImage", encodedImage);
            writeData(str_captureImagePath, imageBytes);
            // callBackListener.GetImage(str_captureImagePath);
        }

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

    public interface AddImageViewGetting {
        public void GetImage(String strecg);
    }

    @Override
    public void onResume() {
        super.onResume();
        //When any changes in happened in FormList addition or removal or enableFetch button, this refreshes
        refreshPage();
    }
}

