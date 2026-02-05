package com.example.chart_android.Fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chart_android.Activity.Activity_Dashboard;
import com.example.chart_android.Adapter.Adapter_Dashboard;
import com.example.chart_android.BroadCast.ConnectivityReceiver;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.Constant;
import com.example.chart_android.Utils.NetworkUtils;
import com.mannan.translateapi.Language;
import com.mannan.translateapi.TranslateAPI;

import java.util.ArrayList;
import java.util.Arrays;

public class DashboardFragment extends Fragment {

    private RecyclerView recyclerView;

    ArrayList personNames = new ArrayList<>(Arrays.asList("Patient Enrolment", "Healthcare Management", "Nursing", "Elderly Care"
            , "Dental Care", "Physiotherapy", "Wellness Services", "Medical Services"));
    ArrayList personImages = new ArrayList<>(Arrays.asList(R.drawable.patient_enrollment, R.drawable.health_care_management,
            R.drawable.nursing, R.drawable.elderly_care, R.drawable.img_dentist,
            R.drawable.physiotherapy, R.drawable.wellnes_services, R.drawable.medical_services));

    ArrayList names = new ArrayList();

    private Toolbar toolbar;
    private TextView text_header;

    String str_convert = "Patient Enrolment,Diagnosis,Healthcare Management,Nursing,Elderly Care,Dental Care,Physiotherapy, Wellness Services,Medical Services";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_dashboard, null);

        toolbar = ((Activity_Dashboard) getActivity()).findViewById(R.id.toolbar);
        text_header = ((Activity_Dashboard) getActivity()).findViewById(R.id.text_header);

        recyclerView = (RecyclerView) root.findViewById(R.id.recy_dashboard);

        GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 2, GridLayoutManager.VERTICAL, false);
        //gridLayoutManager.setOrientation(LinearLayoutManager.VERTICAL); // set Horizontal Orientation
        recyclerView.setLayoutManager(gridLayoutManager);
        recyclerView.setNestedScrollingEnabled(false);

        if (!NetworkUtils.isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
            text_header.setText("DashBoard");
            Adapter_Dashboard customAdapter = new Adapter_Dashboard(getActivity(), personNames, personImages);
            recyclerView.setAdapter(customAdapter);
        } else {
            // without working translator call this
            text_header.setText("DashBoard");
            Adapter_Dashboard customAdapter = new Adapter_Dashboard(getActivity(), personNames, personImages);
            recyclerView.setAdapter(customAdapter);

            TranslateLoginPage(personNames);
            TranslateDashboard();
        }

        Constant.IsFilledTabOrnot = "";
        Constant.IsFilledTabTwo = "";
        Constant.paramPrintTest.clear();

        return root;
    }

    // final language translator
    private void TranslateDashboard() {
        TranslateAPI translateAPI = new TranslateAPI(Language.AUTO_DETECT, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(getActivity()),
                "DashBoard");

        translateAPI.setTranslateListener(new TranslateAPI.TranslateListener() {
            @Override
            public void onSuccess(String translatedText) {
                String strSplit[] = translatedText.split("[\\、,]");
                text_header.setText("" + strSplit[0]);
            }

            @Override
            public void onFailure(String ErrorText) {

            }
        });
    }

    // final language translator
    private void TranslateLoginPage(ArrayList name) {
        TranslateAPI translateAPI = new TranslateAPI(Language.AUTO_DETECT, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(getActivity()),
                String.join("|", name));

        translateAPI.setTranslateListener(new TranslateAPI.TranslateListener() {
            @Override
            public void onSuccess(String translatedText) {
                Log.i("DashboardTranslator :", translatedText);
                String strSplit[] = translatedText.split("[\\、|.]");
                names.clear();
                for (int i = 0; i < strSplit.length; i++) {
                    names.add(strSplit[i].toString());
                }

                Adapter_Dashboard customAdapter = new Adapter_Dashboard(getActivity(), names, personImages);
                recyclerView.setAdapter(customAdapter);

            }

            @Override
            public void onFailure(String ErrorText) {

            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
    }

}
