package com.example.chart_android.Fragment;

import android.app.ProgressDialog;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chart_android.Adapter.Adapter_PopupDiagnosis;
import com.example.chart_android.Models.Field_Data_New;
import com.example.chart_android.Models.Form_Data_New;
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
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.HashSet;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Fragment_DiagnosisListView extends Fragment {

    private RecyclerView rcy_popup;
    private Adapter_PopupDiagnosis recyadapter;

    private ApiInterface api_service_new;

    private Model_GetDiagnosisParameter.BasicData basicData;
    private ArrayList<Model_GetDiagnosisParameter.FormDdata> formDdata;
    private ArrayList<Model_GetDiagnosisParameter.FormDdata.Fields> arrayListField;
    private ImageView image_circle, img_close;
    private TextView txt_blood_heading, btn_initiate_test, btn_fetch_test, btn_submit, btn_save;
    private String VitalZKey = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.layout_recyclerview_popup, null);
        initView(root);
        return root;
    }

    private void initView(View root) {
        image_circle = root.findViewById(R.id.image_circle);
        img_close = root.findViewById(R.id.img_close);
        txt_blood_heading = root.findViewById(R.id.txt_blood_heading);
        btn_initiate_test = root.findViewById(R.id.btn_initiate_test);
        btn_fetch_test = root.findViewById(R.id.btn_fetch_test);
        btn_submit = root.findViewById(R.id.btn_submit);
        btn_save = root.findViewById(R.id.btn_save);
        rcy_popup = root.findViewById(R.id.rcy_popup);
        rcy_popup.setHasFixedSize(true);
        rcy_popup.setLayoutManager(new LinearLayoutManager(getActivity()));

        Bundle bundle = getArguments();
        String strId = bundle.getString("diagnosisId");
        int str_va = bundle.getInt("position");
        Log.i("DiagnosisId :", strId);
        if (strId != null) {
            GetUserDiagnosisParameter(strId, str_va);
        }

        btn_save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SaveDetails(); //save diagnosis details
            }
        });

    }

    public void GetUserDiagnosisParameter(final String id, final int position) {
        final ProgressDialog pDialog = new ProgressDialog(getActivity());
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_GetDiagnosisParameter> model_getDiagnosisParameterCall = api_service_new.GetDiagnosisParameter(id);
        model_getDiagnosisParameterCall.enqueue(new Callback<Model_GetDiagnosisParameter>() {
            @Override
            public void onResponse(Call<Model_GetDiagnosisParameter> call, Response<Model_GetDiagnosisParameter> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        pDialog.dismiss();
                        basicData = response.body().getBasic_data();
                        formDdata = response.body().getForm_data();
                        arrayListField = formDdata.get(0).getFIELDS();
                        txt_blood_heading.setText("" + formDdata.get(0).getTITLE());
                        VitalZKey = formDdata.get(0).getVITALZ_WEB_SERVICE();
                        String formId = String.valueOf(formDdata.get(0).getFORM_ID());
                        if (arrayListField != null) {
                            recyadapter = new Adapter_PopupDiagnosis(getActivity(),
                                    arrayListField, btn_initiate_test, btn_fetch_test
                                    , btn_submit, basicData, id, formDdata, position, VitalZKey, formId, new Adapter_PopupDiagnosis.OnItemClickListener() {
                                @Override
                                public void onItemClick(Form_Data_New form_data_new) {

                                }
                            });
                            rcy_popup.setAdapter(recyadapter);
                            recyadapter.notifyDataSetChanged();
                        }

                    }
                } else {
                    pDialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<Model_GetDiagnosisParameter> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void SaveDetails() {
        Model_LoginUserDetails userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(getActivity());
        if (userDetails.getToken() != null) {
            if (Constant.form_data_new != null) {
                Model_Diagnosis_JoinInfo info = new Model_Diagnosis_JoinInfo();
                Model_Patient_EnrollPost.Patient_Data patient_data = SharedPreferenceFactory.getSharedPreference().GetPatientEnrollDetails(getActivity());
                if (patient_data != null) {
                    ArrayList<Form_Data_New> formDataNews = new ArrayList<>();
                    info.setPatient_id(patient_data.getPatient_id());
                    info.setNotes("");
                    formDataNews.addAll(Constant.array_form);
                    HashSet hashSet = new HashSet();
                    hashSet.addAll(formDataNews);
                    formDataNews.clear();
                    formDataNews.addAll(hashSet);
                    info.setForm_data(formDataNews);
                    if (info != null) {
                        SendDiagnosisDetailsToServer(userDetails.getToken(), info);
                        Gson gson = new Gson();
                        String str = gson.toJson(info, Model_Diagnosis_JoinInfo.class);
                        Log.i("Diagnosis :", str);
                    }
                }

            }
        }

    }

    // submit button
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
                        Constant.array_form = new ArrayList<>();
                        Constant.form_data_new = new Form_Data_New();
                        Toast.makeText(getActivity(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                        FragmentManager fm = getActivity().getSupportFragmentManager();
                        FragmentTransaction ft = fm.beginTransaction();
                        ft.replace(R.id.contain, new Fragment_Patient_Diagnosis(),"Patient Diagnosis").commit();
                    } else if (status == 400) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    } else if (status == 401) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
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


}
