package com.example.chart_android.Adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chart_android.Models.Model_GetDiagnosisParameter;
import com.example.chart_android.R;
import com.example.chart_android.Utils.Constant;

import java.util.ArrayList;
import java.util.HashSet;

public class Adapter_Patient_DiagnosisForm extends RecyclerView.Adapter<Adapter_Patient_DiagnosisForm.MyViewHolder> {
    private Context context;
    private ArrayList<Model_GetDiagnosisParameter.FormDdata.Fields> arrayListField;
    //private Model_GetDiagnosisParameter.BasicData basicData;
    private ArrayList<Model_GetDiagnosisParameter.FormDdata> formDdata;

    private String strFormId, vitalZKey;

    private AddPhotoView addPhotoView;

//    public Adapter_Patient_DiagnosisForm(Context context,
//                                         Model_GetDiagnosisParameter.BasicData basicData,
//                                         ArrayList<Model_GetDiagnosisParameter.FormDdata> formDdata,
//                                         AddPhotoView addPhotoView) {

    public Adapter_Patient_DiagnosisForm(Context context,
                                         ArrayList<Model_GetDiagnosisParameter.FormDdata> formDdata,
                                         AddPhotoView addPhotoView) {
        this.context = context;
        this.formDdata = formDdata;
//        for (int index = 0; index < formDdata.size(); index++) {
//            Constant.diagnosis_subDivision_Name.add(basicData.getDIAGNOSIS_SUB_DIVISION_NAME());
//            Constant.diagnosisTitle.add(basicData.getNAME());
//        }
        this.addPhotoView = addPhotoView;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_patient_child_diagnosis_title, parent, false);
        MyViewHolder vh = new MyViewHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {

        arrayListField = formDdata.get(position).getFIELDS();

        strFormId = String.valueOf(formDdata.get(0).getFORM_ID());
        if (formDdata.get(0).getVITALZ_WEB_SERVICE() != null) {
            vitalZKey = formDdata.get(0).getVITALZ_WEB_SERVICE();
        }

        holder.txt_blood_heading.setText("" + formDdata.get(position).getTITLE());

        holder.recy_child_form.setHasFixedSize(true);
        holder.recy_child_form.setLayoutManager(new LinearLayoutManager(context));

        Adapter_Patient_Diagnosis_ChildForm adapter = new
                Adapter_Patient_Diagnosis_ChildForm(context, arrayListField,
                //basicData,
                strFormId, position,
//                Constant.diagnosis_subDivision_Name.get(position),
//                Constant.diagnosisTitle.get(position),
                new Adapter_Patient_Diagnosis_ChildForm.AddPhoto() {
            @Override
            public void onAddImage(ImageView imageView) {
                addPhotoView.onAddImageNew(imageView);
            }
        });
        holder.recy_child_form.setAdapter(adapter);
        adapter.notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return formDdata.size();
    }


    public class MyViewHolder extends RecyclerView.ViewHolder {
        private TextView txt_blood_heading;
        private RecyclerView recy_child_form;
        private LinearLayout linear;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            txt_blood_heading = itemView.findViewById(R.id.txt_blood_heading);
            recy_child_form = itemView.findViewById(R.id.recy_child_form);
            linear = itemView.findViewById(R.id.linear);
        }
    }

    public interface AddPhotoView {
        void onAddImageNew(ImageView imageView);
    }

}
