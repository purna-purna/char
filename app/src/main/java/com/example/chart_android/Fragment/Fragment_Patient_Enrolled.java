package com.example.chart_android.Fragment;

import android.app.ProgressDialog;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chart_android.Activity.Activity_Dashboard;
import com.example.chart_android.Adapter.Adapter_Patient_EnrolledList;
import com.example.chart_android.Adapter.TestAdapter;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_PatientEnroll_Post;
import com.example.chart_android.Models.Model_Patient_Enrolled_List_Details;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiClient;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.PaginationScrollListener;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Fragment_Patient_Enrolled extends Fragment {
    private RecyclerView rcy_patient_enrolled_list;
    private EditText edt_search;
    private Button btn_filter;
    private ApiInterface api_service_new;
    private Adapter_Patient_EnrolledList adapter_patient_enrolledList;
    private ArrayList<Model_Patient_Enrolled_List_Details.Data> dataArraryList;
    private Toolbar toolbar;
    private TextView text_header;

    private TestAdapter testAdapter;
    private static final int PAGE_START = 1;
    private boolean isLoading = false;
    private boolean isLastPage = false;
    // limiting to 5 for this tutorial, since total pages in actual API is very large. Feel free to modify.
    private int TOTAL_PAGES = 5;
    private int currentPage = PAGE_START;
    LinearLayoutManager linearLayoutManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_patient_enrolled, null);

        InitView(view);

        return view;
    }

    private void InitView(View view) {

        toolbar = ((Activity_Dashboard) getActivity()).findViewById(R.id.toolbar);
        text_header = ((Activity_Dashboard) getActivity()).findViewById(R.id.text_header);

        text_header.setText("Patient Enrolled");

        edt_search = view.findViewById(R.id.edt_search);
        rcy_patient_enrolled_list = view.findViewById(R.id.rcy_patient_enrolled_list);

        edt_search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence s, int i, int i1, int i2) {
                if (adapter_patient_enrolledList != null) {
                    adapter_patient_enrolledList.getFilter().filter(s);
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });

//        testAdapter = new TestAdapter(getActivity());

        rcy_patient_enrolled_list.setHasFixedSize(true);
        rcy_patient_enrolled_list.setLayoutManager(new LinearLayoutManager(getActivity()));

        Model_LoginUserDetails userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(getActivity());
        Model_PatientEnroll_Post model_diagnosis_info = new Model_PatientEnroll_Post(1, 5);
        if (!userDetails.getToken().isEmpty()) {
            GetPatientEnrolledList(userDetails.getToken(), model_diagnosis_info);
        }

        /*rcy_patient_enrolled_list.addOnScrollListener(new PaginationScrollListener(linearLayoutManager) {
            @Override
            protected void loadMoreItems() {
                isLoading = true;
                currentPage += 1;

                // mocking network delay for API call
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        loadNextPage();
                    }
                }, 1000);

            }

            @Override
            public int getTotalPageCount() {
                return TOTAL_PAGES;
            }

            @Override
            public boolean isLastPage() {
                return isLastPage;
            }

            @Override
            public boolean isLoading() {
                return isLoading;
            }

        });*/

    }

    private void GetPatientEnrolledList(String token, Model_PatientEnroll_Post enrollPost) {
        final ProgressDialog pDialog = new ProgressDialog(getActivity());
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_Patient_Enrolled_List_Details> call_patientEnrll = api_service_new.GetPatient_Enrolled_List("Bearer " + token, enrollPost);
        call_patientEnrll.enqueue(new Callback<Model_Patient_Enrolled_List_Details>() {
            @Override
            public void onResponse(Call<Model_Patient_Enrolled_List_Details> call, Response<Model_Patient_Enrolled_List_Details> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        pDialog.dismiss();

                        dataArraryList = response.body().getData();
                        adapter_patient_enrolledList = new Adapter_Patient_EnrolledList(getActivity(), dataArraryList);
                        rcy_patient_enrolled_list.setAdapter(adapter_patient_enrolledList);
                        adapter_patient_enrolledList.notifyDataSetChanged();

                        /*testAdapter = new TestAdapter(getActivity(), dataArraryList);
                        rcy_patient_enrolled_list.setAdapter(testAdapter);
                        testAdapter.notifyDataSetChanged();*/

                        /*testAdapter.addAll(dataArraryList);

                        if (currentPage <= TOTAL_PAGES) testAdapter.addLoadingFooter();
                        else isLastPage = true;
*/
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
            public void onFailure(Call<Model_Patient_Enrolled_List_Details> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

}
