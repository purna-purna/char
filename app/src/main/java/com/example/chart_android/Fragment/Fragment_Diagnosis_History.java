package com.example.chart_android.Fragment;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chart_android.Activity.Activity_Dashboard;
import com.example.chart_android.Adapter.Adapter_DiagnosisViewReport;
import com.example.chart_android.Adapter.Adapter_Diagnosis_ChildViewReport;
import com.example.chart_android.Adapter.Adapter_Diagnosis_History;
import com.example.chart_android.Adapter.Adapter_History_DiagnosisAlert;
import com.example.chart_android.Models.Model_Diagnosis_History;
import com.example.chart_android.Models.Model_Diagnosis_List;
import com.example.chart_android.Models.Model_FilterDiagnosisDetailsReport;
import com.example.chart_android.Models.Model_Filter_DiagnosisReport;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_temp_diagnosis_details;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiClient;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.Constant;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Fragment_Diagnosis_History extends Fragment implements View.OnClickListener {
    private RecyclerView rcy_diagnosis_list;
    private ApiInterface api_service_new;
    private Toolbar toolbar;
    private TextView text_header, btn_add_diagnosis, txt_choose_date;
    private EditText edt_patient_regno, edt_patient_name, edt_programenrll,
            edt_lastvisit, edt_doctorname, edt_doctor_speciality, edt_date;

    private String str_patient_id, patient_fname, patient_lname, programenrll, str_date;
    private int mYear, mMonth, mDay;

    Model_LoginUserDetails userDetails;

    private Adapter_Diagnosis_History adapter_diagnosis_history;
    ArrayList<Model_Diagnosis_History.Data> model_diagnosis_history;

    Model_FilterDiagnosisDetailsReport.DataReport data;
    ArrayList<Model_FilterDiagnosisDetailsReport.DataReport.DATA> getData;
    ArrayList<Model_FilterDiagnosisDetailsReport.DataReport.DATA.ParamUnitData> paramUnitData;

    Adapter_DiagnosisViewReport adapter_diagnosisViewReport;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_diagnosis_history, null);

        InitView(view);

        return view;
    }

    private void InitView(View view) {
        toolbar = ((Activity_Dashboard) getActivity()).findViewById(R.id.toolbar);
        text_header = ((Activity_Dashboard) getActivity()).findViewById(R.id.text_header);

        text_header.setText("Patient Management");

        btn_add_diagnosis = view.findViewById(R.id.btn_add_diagnosis);
        txt_choose_date = view.findViewById(R.id.txt_choose_date);
        edt_patient_regno = view.findViewById(R.id.edt_patient_regno);
        edt_patient_name = view.findViewById(R.id.edt_patient_name);
        edt_programenrll = view.findViewById(R.id.edt_programenrll);
        edt_lastvisit = view.findViewById(R.id.edt_lastvisit);
        edt_doctorname = view.findViewById(R.id.edt_doctorname);
        edt_doctor_speciality = view.findViewById(R.id.edt_doctor_speciality);
        edt_date = view.findViewById(R.id.edt_date);

        rcy_diagnosis_list = view.findViewById(R.id.rcy_diagnosis_list);

        rcy_diagnosis_list.setHasFixedSize(true);
        rcy_diagnosis_list.setLayoutManager(new LinearLayoutManager(getActivity()));

        Bundle bundle = getArguments();
        str_patient_id = bundle.getString("patient_id");
        patient_fname = bundle.getString("patient_fname");
        patient_lname = bundle.getString("patient_lname");
        programenrll = bundle.getString("programenrll");

        if (str_patient_id != null) {
            edt_patient_regno.setText("" + str_patient_id);
            edt_patient_regno.setFocusable(false);
            edt_patient_regno.setEnabled(false);
        }

        if (patient_fname != null && patient_lname != null) {
            edt_patient_name.setText("" + patient_fname + " " + patient_lname);
            edt_patient_name.setFocusable(false);
            edt_patient_name.setEnabled(false);
        }

        if (programenrll != null) {
            edt_programenrll.setText("" + programenrll);
            edt_programenrll.setFocusable(false);
            edt_programenrll.setEnabled(false);
        }

        int str_Id = Integer.parseInt(str_patient_id);
        userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(getActivity());
        Model_Diagnosis_List model_diagnosis_info = new Model_Diagnosis_List("", "", str_Id);
        if (!userDetails.getToken().isEmpty() && model_diagnosis_info != null) {
            GetDiagnosisHistory(userDetails.getToken(), model_diagnosis_info);
            Log.i("patient_Id >> ", str_patient_id);
        }

        btn_add_diagnosis.setOnClickListener(this);
        txt_choose_date.setOnClickListener(this);
        edt_date.setOnClickListener(this);
    }

    private void GetDiagnosisHistory(String token, Model_Diagnosis_List model_diagnosis_list) {
        final ProgressDialog pDialog = new ProgressDialog(getActivity());
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_Diagnosis_History> model_diagnosis_historyCall = api_service_new.GetPatientDiagnosisList("Bearer " + token, model_diagnosis_list);
        model_diagnosis_historyCall.enqueue(new Callback<Model_Diagnosis_History>() {
            @Override
            public void onResponse(Call<Model_Diagnosis_History> call, Response<Model_Diagnosis_History> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        pDialog.dismiss();
                        model_diagnosis_history = response.body().getData();
                        adapter_diagnosis_history = new Adapter_Diagnosis_History(getActivity(), model_diagnosis_history);
                        rcy_diagnosis_list.setAdapter(adapter_diagnosis_history);
                        adapter_diagnosis_history.notifyDataSetChanged();

                        Gson gson1 = new Gson();
                        String json1 = gson1.toJson(model_diagnosis_history);
                        Log.i("Response>>> :", json1);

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
            public void onFailure(Call<Model_Diagnosis_History> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btn_add_diagnosis) {
            SharedPreferenceFactory.getSharedPreference().SetFirstTimeQuickEnroll(getActivity(), "IsAlreadyCreated");
            FragmentManager fm = getActivity().getSupportFragmentManager();
            FragmentTransaction ft = fm.beginTransaction();
            Fragment_PatientConsent_Tab fragment = new Fragment_PatientConsent_Tab();
            ft.replace(R.id.contain, fragment, "PatientConsent_Tab").commit();
        } else if (v.getId() == R.id.edt_date) {
            CalenderViewAlert();
        } else if (v.getId() == R.id.txt_choose_date) {
            if (str_date != null && userDetails.getToken() != null && str_patient_id != null) {
                int str_Id = Integer.parseInt(str_patient_id);
                Model_Filter_DiagnosisReport model_filter_diagnosisReport = new Model_Filter_DiagnosisReport();
                model_filter_diagnosisReport.setDate(str_date);
                model_filter_diagnosisReport.setPatient_id(str_Id); // pass patient id here
                ShowAllReportDetails(userDetails.getToken(), model_filter_diagnosisReport);
            }
        } else {
            // Handle other cases or do nothing
        }
    }

    private void CalenderViewAlert() {
        final Calendar c = Calendar.getInstance();
        mYear = c.get(Calendar.YEAR);
        mMonth = c.get(Calendar.MONTH);
        mDay = c.get(Calendar.DAY_OF_MONTH);

        final DatePickerDialog datePickerDialog = new DatePickerDialog(getActivity(),
                new DatePickerDialog.OnDateSetListener() {

                    @Override
                    public void onDateSet(DatePicker view, int year,
                                          int monthOfYear, int dayOfMonth) {

                        str_date = year + "-" + (monthOfYear + 1) + "-" + dayOfMonth;
                        if (str_date != null) {
                            edt_date.setText(str_date);
                        }
                    }
                }, mYear, mMonth, mDay);
        datePickerDialog.getDatePicker().setMaxDate(new Date().getTime());
        datePickerDialog.show();
        datePickerDialog.getDatePicker().setMaxDate(c.getTimeInMillis());
    }

    private void ShowAllReportDetails(String token, Model_Filter_DiagnosisReport model_filter_diagnosisReport) {
        final ProgressDialog pDialog = new ProgressDialog(getActivity());
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_FilterDiagnosisDetailsReport> call = api_service_new.FilterDiagosisDetails("Bearer " + token,
                model_filter_diagnosisReport);
        call.enqueue(new Callback<Model_FilterDiagnosisDetailsReport>() {
            @Override
            public void onResponse(Call<Model_FilterDiagnosisDetailsReport> call, Response<Model_FilterDiagnosisDetailsReport> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        pDialog.dismiss();
                        data = response.body().getData();
                        getData = data.getDATA();
                        DiagnosisReportViewAlert(data, getData);
                    } else if (status == 400) {
                        pDialog.dismiss();
                    } else if (status == 401) {
                        pDialog.dismiss();
                    } else if (status == 500) {
                        pDialog.dismiss();
                    }
                } else {
                    pDialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<Model_FilterDiagnosisDetailsReport> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void DiagnosisReportViewAlert(Model_FilterDiagnosisDetailsReport.DataReport data,
                                          ArrayList<Model_FilterDiagnosisDetailsReport.DataReport.DATA> dataList) {
        LayoutInflater li = LayoutInflater.from(getActivity());
        View promptsView = li.inflate(R.layout.layout_diagnosis_history_popup_recy, null);
        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(getActivity());
        alertDialogBuilder.setView(promptsView);
        final AlertDialog alertDialog = alertDialogBuilder.create();
        alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.WHITE));

        ImageView img_close = promptsView.findViewById(R.id.img_close);
        ImageView print_diagnosis = promptsView.findViewById(R.id.print_diagnosis);
        RecyclerView recyclerView = promptsView.findViewById(R.id.rcy_popup_);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        recyclerView.setNestedScrollingEnabled(false);

        adapter_diagnosisViewReport = new Adapter_DiagnosisViewReport(getActivity(),
                dataList, data, print_diagnosis);
        recyclerView.setAdapter(adapter_diagnosisViewReport);
        adapter_diagnosisViewReport.notifyDataSetChanged();

        img_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();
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
