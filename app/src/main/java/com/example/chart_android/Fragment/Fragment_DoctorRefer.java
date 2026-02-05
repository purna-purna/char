package com.example.chart_android.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chart_android.Activity.Activity_Dashboard;
import com.example.chart_android.Adapter.Adapter_ReferDoctor;
import com.example.chart_android.Models.Model_DoctorList;
import com.example.chart_android.R;
import com.example.chart_android.Utils.Constant;


public class Fragment_DoctorRefer extends Fragment implements View.OnClickListener {
    private EditText edt_doctorname, edt_doctor_speciality;
    private TextView btn_doctor_search, btn_doctor_close, txt_previous, txt_next,
            txt_1, txt_2, txt_3, txt_4, txt_5, txt_6;
    private Toolbar toolbar;
    private TextView text_header;
    private RecyclerView rcy_doctor_refer;
    private Adapter_ReferDoctor adapter_referDoctor;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_doctor_refer, null);
        InitView(root);
        return root;
    }

    private void InitView(View root) {
        toolbar = ((Activity_Dashboard) getActivity()).findViewById(R.id.toolbar);
        text_header = ((Activity_Dashboard) getActivity()).findViewById(R.id.text_header);

        text_header.setText("Refer To Doctor");

        txt_1 = root.findViewById(R.id.txt_1);
        txt_2 = root.findViewById(R.id.txt_2);
        txt_3 = root.findViewById(R.id.txt_3);
        txt_4 = root.findViewById(R.id.txt_4);
        txt_5 = root.findViewById(R.id.txt_5);

        txt_1.setBackground(getActivity().getResources().getDrawable(R.drawable.btn_txt_next));
        LinearLayout.LayoutParams param = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT);
        param.weight = .75f;
        param.setMargins(5, 0, 5, 0);
        txt_1.setLayoutParams(param);
        txt_1.setPadding(10, 10, 10, 10);
        txt_1.setTextColor(getActivity().getResources().getColor(R.color.color_white));

        Model_DoctorList[] mydoctorList = new Model_DoctorList[]{
                new Model_DoctorList("Satya Prakash Kolusu", "General Physician", "D.No. 4-1-1227, KING KOTI ROAD,ABIDS, HYDERABAD"),
                new Model_DoctorList("Jayaraj", "Pulmonogist", "1-5-36/B, NEAR SHIVA TEMPLE, MASAB TANK, HYDERABAD"),
                new Model_DoctorList("Uma Shankar P", "ENT", "3-12-58/2, RAMANTHAPUR, GANESH NAGAR (OPP ROAD TO TV STUDIO) HYDERABAD"),
                new Model_DoctorList("Ravi Shankar", "Orthopedic", "6-3-247/22/B/1, DWARAPURI COLONY, NEAR SAIBABA TEMPLE, PANJAGUTTA, HYDERABAD"),
                new Model_DoctorList("Bhavna ", "Neurologist", "1-1-216, SURARAM X-ROADS, JEEDIMETLA, VENKATRAMA COLONY, HYDERABAD"),
                new Model_DoctorList("Ramila", "General Physician", "#145, DWARAKAPURI COLONY, PANJAGUTTA, HYDERABAD\n"),
                new Model_DoctorList("Rajesh ", "General Physician", "PLOT NO.4, MYTHRI VIHAR, AMEERPET, HYDERABAD"),
                new Model_DoctorList("Sudhakar", "Cardiologist", "STREET 3, NEAR RAM MEDICALS, KUKATPALLY, HYDERABAD"),
                new Model_DoctorList("Virchand", "General Physician", "STREET 1, RAILWAY STATION ROAD, BHOIGUDA, HYDERABAD"),
                new Model_DoctorList("Ramana Rao", "General Physician", " JAMAI OSMANIA ROAD, NEAR GANDHI STATUE, HYDERABAD"),
                new Model_DoctorList("Girish", "Orthopedic", "RAJ BHAVAN ROAD, SOMAJIGUDA, HYDERABAD"),
                new Model_DoctorList(" Ahmed Pasha", "General Physician", "STREET 4, HIMAYATNAGAR, HYDERABAD"),
                new Model_DoctorList("Balwendar Singh", "Diabetologist", "NARAYANAGUDA, HYDERABAD"),
                new Model_DoctorList(" Armaan Kumar", "General Physician", "#189, STREET 4, ARTS COLLEGE, SECUNDERABAD, HYDERABAD"),
                new Model_DoctorList("Arthi Singhal", "General Physician", "STREET 1, MALKAJGIRI, HYDERABAD"),
                new Model_DoctorList("Santosh Kumar", "General Physician", "NEAR VEGETABLE MARKET, ALWAL, HYDERABAD"),
        };

        edt_doctorname = root.findViewById(R.id.edt_doctorname);
        edt_doctor_speciality = root.findViewById(R.id.edt_doctor_speciality);
        btn_doctor_search = root.findViewById(R.id.btn_doctor_search);
        btn_doctor_close = root.findViewById(R.id.btn_doctor_close);
        txt_previous = root.findViewById(R.id.txt_previous);
        txt_next = root.findViewById(R.id.txt_next);
        rcy_doctor_refer = root.findViewById(R.id.rcy_doctor_refer);

        rcy_doctor_refer.setHasFixedSize(true);
        rcy_doctor_refer.setLayoutManager(new LinearLayoutManager(getActivity()));

        adapter_referDoctor = new Adapter_ReferDoctor(getActivity(), mydoctorList);
        rcy_doctor_refer.setAdapter(adapter_referDoctor);

        btn_doctor_close.setOnClickListener(this);
        btn_doctor_search.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btn_doctor_search) {
            // Add the relevant functionality for doctor search here
        } else if (v.getId() == R.id.btn_doctor_close) {
            Constant.IsPatientEnrolList = "isPatientEnrollList";
            FragmentManager fm = getActivity().getSupportFragmentManager();
            FragmentTransaction ft = fm.beginTransaction();
            ft.replace(R.id.contain, new DashboardFragment()).commit();
        }
    }

}
