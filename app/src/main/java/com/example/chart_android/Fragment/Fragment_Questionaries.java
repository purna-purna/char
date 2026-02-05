package com.example.chart_android.Fragment;

import android.app.ProgressDialog;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chart_android.Activity.Activity_Dashboard;
import com.example.chart_android.Adapter.Adapter_PatientQuestionaries;
import com.example.chart_android.Models.Model_Patient_EnrollPost;
import com.example.chart_android.Models.Model_Questionnarie_Data;
import com.example.chart_android.Models.Model_program_questionaries;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiClient;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.Constant;
import com.example.chart_android.Utils.NetworkUtils;
import com.mannan.translateapi.Language;
import com.mannan.translateapi.TranslateAPI;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Fragment_Questionaries extends Fragment {
    private Toolbar toolbar;
    private TextView text_header;
    private RecyclerView rcy_questionaries;
    private Button btn_reset, btn_save;

    private ApiInterface api_service_new;
    private Adapter_PatientQuestionaries adapter_patientQuestionaries;
    private ArrayList<Model_Questionnarie_Data> programList;

    private Model_Patient_EnrollPost.Patient_Data patient_data;
    private String str_ProgramId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_questionaries, null);
        InitiateView(view);
        return view;
    }

    private void InitiateView(View view) {
        btn_save = view.findViewById(R.id.btn_save);
        btn_reset = view.findViewById(R.id.btn_reset);
        rcy_questionaries = view.findViewById(R.id.rcy_questionaries);
        rcy_questionaries.setHasFixedSize(true);
        rcy_questionaries.setLayoutManager(new LinearLayoutManager(getActivity()));

        toolbar = ((Activity_Dashboard) getActivity()).findViewById(R.id.toolbar);
        text_header = ((Activity_Dashboard) getActivity()).findViewById(R.id.text_header);

        if (!NetworkUtils.isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
            text_header.setText("Patient Questionnaire");
        }else {
            text_header.setText("Patient Questionnaire");
            //TranslateQuestinnarie();
        }

        patient_data = SharedPreferenceFactory.getSharedPreference().GetPatientEnrollDetails(getActivity());
       // str_ProgramId = String.valueOf(Constant.str_progranEnId);
        if (patient_data != null) {
            str_ProgramId = patient_data.getPatient_id();
            Log.i("ProgramId :", str_ProgramId);
            GetQuestionariesProgram(str_ProgramId);
        }

    }

    private void GetQuestionariesProgram(String programId) {
        final ProgressDialog pDialog = new ProgressDialog(getActivity());
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_program_questionaries> call = api_service_new.GetProgram_Questionaries(programId);
        call.enqueue(new Callback<Model_program_questionaries>() {
            @Override
            public void onResponse(Call<Model_program_questionaries> call, Response<Model_program_questionaries> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    String msg = response.body().getMessage();
                    if (status == 200) {
                        pDialog.dismiss();
                        programList = response.body().getData();
                        adapter_patientQuestionaries = new Adapter_PatientQuestionaries(getActivity(),
                                programList, btn_reset, btn_save);
                        rcy_questionaries.setAdapter(adapter_patientQuestionaries);
                        adapter_patientQuestionaries.notifyDataSetChanged();
                    } else if (status == 400) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), msg, Toast.LENGTH_SHORT).show();
                    } else if (status == 401) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), msg, Toast.LENGTH_SHORT).show();
                    } else if (status == 409) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), msg, Toast.LENGTH_SHORT).show();
                    } else if (status == 500) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), "Internal Server Error", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<Model_program_questionaries> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // final language translator
    private void TranslateQuestinnarie() {
        TranslateAPI translateAPI = new TranslateAPI(Language.AUTO_DETECT, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(getActivity()),
                "Patient Questionnaire");

        translateAPI.setTranslateListener(new TranslateAPI.TranslateListener() {
            @Override
            public void onSuccess(String translatedText) {
                Log.i("QuestionnarieTrans :", translatedText);

                String strSplit[] = translatedText.split("[\\、,.]");
                text_header.setText(strSplit[0]);
            }

            @Override
            public void onFailure(String ErrorText) {

            }
        });
    }

}
