package com.example.chart_android.Adapter;

import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chart_android.Fragment.DashboardFragment;
import com.example.chart_android.Models.Model_DoctorList;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.R;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.Constant;

public class Adapter_ReferDoctor extends RecyclerView.Adapter<Adapter_ReferDoctor.ViewHolder> {
    private Context context;
    private Model_DoctorList[] mydoctorList;

    public Adapter_ReferDoctor(Context context, Model_DoctorList[] mydoctorList) {
        this.context = context;
        this.mydoctorList = mydoctorList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_referdcotor, parent, false);
        ViewHolder vh = new ViewHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final Model_DoctorList model_doctorList = mydoctorList[position];

        if(position %2 == 0){
            holder.layout_backgroud.setBackgroundColor(context.getResources().getColor(R.color.color_platinum_grey));
        }else{
            holder.layout_backgroud.setBackgroundColor(context.getResources().getColor(R.color.color_white));
        }

        holder.txt_doctor_name.setText("Doctor Name :" + model_doctorList.getDoctorName());
        holder.txt_speciality.setText("Speciality :" + model_doctorList.getSpeciality());
        holder.txt_doctor_address.setText("Address :" + model_doctorList.getAddress());
        holder.txt_refer_doctor.setPaintFlags(holder.txt_refer_doctor.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        holder.txt_refer_doctor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Model_LoginUserDetails userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(context);
                Doctor_ReferAlert(userDetails.getData().getOrganization_name(), model_doctorList.getDoctorName());
            }
        });

    }

    @Override
    public int getItemCount() {
        return mydoctorList.length;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private TextView txt_doctor_name, txt_speciality, txt_doctor_address, txt_refer_doctor;
        private View view_line;
        private LinearLayout layout_backgroud;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txt_doctor_name = itemView.findViewById(R.id.txt_doctor_name);
            txt_speciality = itemView.findViewById(R.id.txt_speciality);
            txt_doctor_address = itemView.findViewById(R.id.txt_doctor_address);
            txt_refer_doctor = itemView.findViewById(R.id.txt_refer_doctor);
            view_line = itemView.findViewById(R.id.view_line);
            layout_backgroud = itemView.findViewById(R.id.layout_backgroud);
        }
    }

    private void Doctor_ReferAlert(String str_organizationName, String msg) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setMessage("Patient 'Test Data' is Referred To Doctor "+"'"+msg+"'"+"\n"+"Page is under construction").setTitle(str_organizationName)

                .setCancelable(false)
                .setPositiveButton("", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {

                    }
                })
                .setNegativeButton("OK", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        //  Action for 'NO' Button
                        dialog.cancel();
                        Constant.IsPatientEnrolList = "isPatientEnrollList";
                        FragmentManager fm = ((AppCompatActivity) context).getSupportFragmentManager();
                        FragmentTransaction ft = fm.beginTransaction();
                        ft.replace(R.id.contain, new DashboardFragment()).commit();
                    }
                });

        AlertDialog alert = builder.create();
        alert.show();
    }

}
