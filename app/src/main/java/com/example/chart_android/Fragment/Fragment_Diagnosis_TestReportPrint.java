package com.example.chart_android.Fragment;

import android.app.ProgressDialog;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chart_android.Activity.Activity_Dashboard;
import com.example.chart_android.Adapter.Adapter_Diagnosis_History;
import com.example.chart_android.Adapter.Adapter_Diagnosis_TestReportprint;
import com.example.chart_android.Models.Model_Diagnosis_History;
import com.example.chart_android.Models.Model_Diagnosis_List;
import com.example.chart_android.Models.Model_Diagnosis_details_post;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_Patient_EnrollPost;
import com.example.chart_android.Models.Model_health_outcome_calculator;
import com.example.chart_android.Models.Model_temp_diagnosis_details;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiClient;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.Constant;
import com.example.chart_android.Utils.NetworkUtils;
import com.google.gson.Gson;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Fragment_Diagnosis_TestReportPrint extends Fragment implements View.OnClickListener {
    private Toolbar toolbar;
    private TextView text_header;
    private ImageView refer_doctor, print_diagnosis;
    private EditText edt_patient_bmi, edt_patient_bmi_outcome, edt_bai,
            edt_bai_outcome, edt_whtr, edt_whtr_outcome;

    private RecyclerView rcy_testviewreport;
    private Adapter_Diagnosis_TestReportprint adapter_diagnosis_testReportprint;
    private ApiInterface api_service_new;
    private Model_temp_diagnosis_details.Data data;
    private ArrayList<Model_temp_diagnosis_details.Data.DATA> getData;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_diagnosis_testrepotprint, null);

        InitView(view);

        return view;
    }

    private void InitView(View root) {
        toolbar = ((Activity_Dashboard) getActivity()).findViewById(R.id.toolbar);
        text_header = ((Activity_Dashboard) getActivity()).findViewById(R.id.text_header);
        //refer_doctor = root.findViewById(R.id.refer_doctor);
        //print_diagnosis = root.findViewById(R.id.print_diagnosis);
        rcy_testviewreport = root.findViewById(R.id.rcy_testviewreport);
        rcy_testviewreport.setHasFixedSize(true);
        rcy_testviewreport.setLayoutManager(new LinearLayoutManager(getActivity()));
        rcy_testviewreport.setNestedScrollingEnabled(false);

        text_header.setText("Diagnosis Report");

        edt_patient_bmi = (EditText) root.findViewById(R.id.edt_patient_bmi);
        edt_patient_bmi_outcome = (EditText) root.findViewById(R.id.edt_patient_bmi_outcome);
        edt_bai = (EditText) root.findViewById(R.id.edt_bai);
        edt_bai_outcome = (EditText) root.findViewById(R.id.edt_bai_outcome);
        edt_whtr = (EditText) root.findViewById(R.id.edt_whtr);
        edt_whtr_outcome = (EditText) root.findViewById(R.id.edt_whtr_outcome);

        Bundle bundle = getArguments();
        String str_DiagnosisId = bundle.getString("DiagnosisId");
        Model_Patient_EnrollPost.Patient_Data patient_data = SharedPreferenceFactory.getSharedPreference().GetPatientEnrollDetails(getActivity());

        if (!NetworkUtils.isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
        } else {
            if (patient_data != null && str_DiagnosisId != null) {
                Log.i("TestReport :", patient_data.getPatient_id() + " " + str_DiagnosisId);
                Model_LoginUserDetails userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(getActivity());
                Model_Diagnosis_details_post post = new Model_Diagnosis_details_post(Integer.parseInt(str_DiagnosisId),
                        Integer.parseInt(patient_data.getPatient_id()));
                // outcome calculation
                GetOutComeCalculation(userDetails.getToken(),str_DiagnosisId);
                GetDisplayAllDiagnosisTestReport(userDetails.getToken(), post);
            } else {
                Toast.makeText(getActivity(), "Try again later!", Toast.LENGTH_SHORT).show();
            }
        }

        //print_diagnosis.setOnClickListener(this);
        //refer_doctor.setOnClickListener(this);
    }

    private void GetDisplayAllDiagnosisTestReport(String token, Model_Diagnosis_details_post model_diagnosis_list) {
        final ProgressDialog pDialog = new ProgressDialog(getActivity());
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_temp_diagnosis_details> call = api_service_new.GetDiagnosisDetailsTemp("Bearer " + token, model_diagnosis_list);
        call.enqueue(new Callback<Model_temp_diagnosis_details>() {
            @Override
            public void onResponse(Call<Model_temp_diagnosis_details> call, Response<Model_temp_diagnosis_details> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        pDialog.dismiss();
                        data = response.body().getData();
                        getData = data.getDATA();
                        adapter_diagnosis_testReportprint = new Adapter_Diagnosis_TestReportprint(getActivity(), getData, data);
                        rcy_testviewreport.setAdapter(adapter_diagnosis_testReportprint);
                        adapter_diagnosis_testReportprint.notifyDataSetChanged();

                    } else if (status == 400) {
                        pDialog.dismiss();
                    } else if (status == 500) {
                        pDialog.dismiss();
                    }
                } else {
                    pDialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<Model_temp_diagnosis_details> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }

    @Override
    public void onClick(View v) {

    }

    private void GetOutComeCalculation(String token, String diagnosisId) {
        final ProgressDialog pDialog = new ProgressDialog(getActivity());
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_health_outcome_calculator> call = api_service_new.Health_OutCome_Calculator("Bearer "+ token,diagnosisId);
        call.enqueue(new Callback<Model_health_outcome_calculator>() {
            @Override
            public void onResponse(Call<Model_health_outcome_calculator> call, Response<Model_health_outcome_calculator> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    String msg = response.body().getMessage();
                    if (status == 200) {
                        pDialog.dismiss();
                        Model_health_outcome_calculator.Data data = response.body().getData();
                        Constant.str_data = data;
                        edt_patient_bmi.setText(""+data.getBMI());
                        if(data.getBMI_OUTCOME()!=null || !data.getBMI_OUTCOME().isEmpty()) {
                            edt_patient_bmi_outcome.setText("" + data.getBMI_OUTCOME());
                        }else {
                            edt_patient_bmi_outcome.setText("-");
                        }
                        edt_bai.setText(""+data.getBAI());
                        if(data.getBAI_OUTCOME() !=null || !data.getBAI_OUTCOME().isEmpty()) {
                            edt_bai_outcome.setText("" + data.getBAI_OUTCOME());
                        }else{
                            edt_bai_outcome.setText("-");
                        }
                        edt_whtr.setText(""+data.getWHTR());
                        if(data.getWHTR_OUTCOME() != null || !data.getWHTR_OUTCOME().isEmpty()) {
                            edt_whtr_outcome.setText("" + data.getWHTR_OUTCOME());
                        }else {
                            edt_whtr_outcome.setText("-");
                        }
                    } else if (status == 400) {
                        pDialog.dismiss();
                    } else if (status == 500) {
                        pDialog.dismiss();
                    }
                } else {
                    pDialog.dismiss();

                }
            }

            @Override
            public void onFailure(Call<Model_health_outcome_calculator> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.i("Error :", t.getMessage());
            }
        });
    }

}
