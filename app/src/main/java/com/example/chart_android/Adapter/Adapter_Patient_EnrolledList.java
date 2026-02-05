package com.example.chart_android.Adapter;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.chart_android.Fragment.Fragment_Diagnosis_History;
import com.example.chart_android.Fragment.Fragment_PatientEnrollment_Tab;
import com.example.chart_android.Models.Model_Patient_EnrollPost;
import com.example.chart_android.Models.Model_Patient_Enrolled_List_Details;
import com.example.chart_android.R;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.Constant;
import com.example.chart_android.Utils.DateTime;
import com.google.gson.Gson;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.TimeZone;

import de.hdodenhof.circleimageview.CircleImageView;

public class Adapter_Patient_EnrolledList extends RecyclerView.Adapter<Adapter_Patient_EnrolledList.MyViewHolder> implements Filterable {
    private Context context;
    private ArrayList<Model_Patient_Enrolled_List_Details.Data> dataArraryList;
    private ArrayList<Model_Patient_Enrolled_List_Details.Data> filteredList;
    private ItemFilter filter;

    public Adapter_Patient_EnrolledList(Context context, ArrayList<Model_Patient_Enrolled_List_Details.Data> dataArraryList) {
        this.context = context;
        this.dataArraryList = dataArraryList;
        this.filteredList = dataArraryList;
        this.filter = new ItemFilter();

    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_patient_enrollment_list, parent, false);
        MyViewHolder vh = new MyViewHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, final int position) {
        final Model_Patient_Enrolled_List_Details.Data element = filteredList.get(position);
        holder.txt_patient_id.setText("Patient ID");
        holder.txt_patient_name.setText("Name");
        holder.txt_patient_address.setText("Address");
        holder.txt_patient_mobileno.setText("Mobile Number");
        holder.txt_patient_enroilldate.setText("Enrolled Date");

        holder.txt_patientid.setText(" : " + element.getPATIENT_ID());
        holder.txt_name.setText(" : " + element.getFIRST_NAME() + " " + element.getLAST_NAME());
        holder.txt_address.setText(" : " + element.getADDRESS_1());
        holder.txt_mobileno.setText(" : " + element.getMOBILE());
        try {
            String ldate = element.getCREATED_AT();
            String str[] = ldate.split("[\\.]");
            String str_y = str[0];
            String strymd[] = str_y.split("T");
            String str_ymd = strymd[0];
            String str_time = strymd[1];
            holder.txt_enrolldate.setText(" : " + str_ymd + " " + str_time);
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (element.getPROFILE_IMAGE() != null) {
            Glide.with(context)
                    .load(element.getPROFILE_IMAGE())
                    .placeholder(R.drawable.healthe_app) //placeholder
                    .error(R.drawable.healthe_app) //error
                    .into(holder.img_enrll_user);
        }

        holder.card_view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Model_Patient_EnrollPost model_patient_enrollPost = new Model_Patient_EnrollPost();
                model_patient_enrollPost.setMessage("Patient Added Successfully");
                model_patient_enrollPost.setStatus(200);
                Model_Patient_EnrollPost.Patient_Data patient_data = model_patient_enrollPost.new Patient_Data();
                patient_data.setPatient_id(String.valueOf(element.getPATIENT_ID()));
                patient_data.setFirst_name(element.getFIRST_NAME());
                patient_data.setLast_name(element.getLAST_NAME());
                patient_data.setMobile_number(element.getMOBILE());
                patient_data.setRegistration_id(String.valueOf(element.getREGISTRATION_ID()));
                model_patient_enrollPost.setPatient_data(patient_data);
                SharedPreferenceFactory.getSharedPreference().SavePatientEnrollmentDetails(context, model_patient_enrollPost.getPatient_data());

                FragmentManager fm = ((AppCompatActivity) context).getSupportFragmentManager();
                FragmentTransaction ft = fm.beginTransaction();
                Fragment_Diagnosis_History fragment = new Fragment_Diagnosis_History();
                Bundle bundle = new Bundle();
                bundle.putString("patient_id", String.valueOf(element.getPATIENT_ID()));
                bundle.putString("patient_fname", element.getFIRST_NAME());
                bundle.putString("patient_lname", element.getLAST_NAME());
                bundle.putString("programenrll", element.getPROGRAM_ENROLLED());
                fragment.setArguments(bundle);
                ft.replace(R.id.contain, fragment).addToBackStack(null).commit();
            }
        });

    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    @Override
    public Filter getFilter() {
        return filter;
    }

    private class ItemFilter extends Filter {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            FilterResults results = new FilterResults();
            if (constraint != null && constraint.length() > 0) {
                ArrayList<Model_Patient_Enrolled_List_Details.Data> filteredItems = new ArrayList<>();
                for (Model_Patient_Enrolled_List_Details.Data item : dataArraryList) {
                    final String textToSearch = constraint.toString().toLowerCase();
                    final String name = item.getFIRST_NAME() + " " + item.getLAST_NAME();
                    final String patientId = item.getPATIENT_ID() + "";
                    if (name.toLowerCase().contains(textToSearch) || item.getMOBILE().contains(textToSearch) ||
                            patientId.contains(textToSearch)) {
                        filteredItems.add(item);
                    }
                }
                results.count = filteredItems.size();
                results.values = filteredItems;
            } else {
                results.count = dataArraryList.size();
                results.values = dataArraryList;
            }
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            filteredList = (ArrayList<Model_Patient_Enrolled_List_Details.Data>) results.values;
            notifyDataSetChanged();
        }
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        private TextView txt_patient_id, txt_patientid, txt_patient_name, txt_name, txt_patient_address, txt_address, txt_patient_mobileno,
                txt_mobileno, txt_patient_enroilldate, txt_enrolldate;
        private CircleImageView img_enrll_user;
        private CardView card_view;
        private ImageView img_user_click;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            txt_patient_id = itemView.findViewById(R.id.txt_patient_id);
            txt_patientid = itemView.findViewById(R.id.txt_patientid);
            txt_patient_name = itemView.findViewById(R.id.txt_patient_name);
            txt_name = itemView.findViewById(R.id.txt_name);
            txt_patient_address = itemView.findViewById(R.id.txt_patient_address);
            txt_address = itemView.findViewById(R.id.txt_address);
            txt_patient_mobileno = itemView.findViewById(R.id.txt_patient_mobileno);
            txt_mobileno = itemView.findViewById(R.id.txt_mobileno);
            txt_patient_enroilldate = itemView.findViewById(R.id.txt_patient_enroilldate);
            txt_enrolldate = itemView.findViewById(R.id.txt_enrolldate);

            img_enrll_user = itemView.findViewById(R.id.img_enrll_user);
            img_user_click = itemView.findViewById(R.id.img_user_click);
            card_view = itemView.findViewById(R.id.card_view);
        }
    }

}
