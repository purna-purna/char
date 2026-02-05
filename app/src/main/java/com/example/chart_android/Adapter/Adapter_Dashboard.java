package com.example.chart_android.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chart_android.Fragment.Fragment_PatientConsent_Tab;
import com.example.chart_android.Fragment.Fragment_PatientEnrollment_Tab;
import com.example.chart_android.Fragment.Fragment_Patient_Diagnosis;
import com.example.chart_android.Fragment.Fragment_Patient_Enrolled;
import com.example.chart_android.Fragment.Fragment_Questionaries;
import com.example.chart_android.Fragment.SecondFragment;
import com.example.chart_android.R;

import java.util.ArrayList;

public class Adapter_Dashboard extends RecyclerView.Adapter<Adapter_Dashboard.MyViewHolder> {

    Context context;
    ArrayList personNames;
    ArrayList personImages;

    public Adapter_Dashboard(Context context, ArrayList personNames, ArrayList personImages) {
        this.context = context;
        this.personNames = personNames;
        this.personImages = personImages;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.child_dashboard, parent, false);
        MyViewHolder vh = new MyViewHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, final int position) {

        holder.txt_tittle.setText(personNames.get(position).toString().replaceAll("[\\p{Ps}\\p{Pe}]",""));
        holder.img_view.setImageResource((Integer) personImages.get(position));
        holder.dashboard_cardview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (position == 0) {
                    FragmentManager fm = ((AppCompatActivity) context).getSupportFragmentManager();
                    FragmentTransaction ft = fm.beginTransaction();
                    ft.replace(R.id.contain, new Fragment_PatientEnrollment_Tab()).addToBackStack(null).commit();
                } else if (position == 1) {
                   /* FragmentManager fm = ((AppCompatActivity) context).getSupportFragmentManager();
                    FragmentTransaction ft = fm.beginTransaction();
                    ft.replace(R.id.contain, new Fragment_Patient_Diagnosis()).addToBackStack(null).commit();*/
                    FragmentManager fm = ((AppCompatActivity) context).getSupportFragmentManager();
                    FragmentTransaction ft = fm.beginTransaction();
                    ft.replace(R.id.contain, new Fragment_Patient_Enrolled()).addToBackStack(null).commit();
                } else if (position == 2) {
                    FragmentManager fm = ((AppCompatActivity) context).getSupportFragmentManager();
                    FragmentTransaction ft = fm.beginTransaction();
                    ft.replace(R.id.contain, new SecondFragment()).addToBackStack(null).commit();
                } else if (position == 3) {
                    FragmentManager fm = ((AppCompatActivity) context).getSupportFragmentManager();
                    FragmentTransaction ft = fm.beginTransaction();
                    ft.replace(R.id.contain, new SecondFragment()).addToBackStack(null).commit();
                }else if(position == 4){
                    FragmentManager fm = ((AppCompatActivity) context).getSupportFragmentManager();
                    FragmentTransaction ft = fm.beginTransaction();
                    ft.replace(R.id.contain, new SecondFragment()).addToBackStack(null).commit();
                }

            }
        });

    }

    @Override
    public int getItemCount() {
        return personNames.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        private TextView txt_tittle;
        private ImageView img_view;
        private LinearLayout dashboard_cardview;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            txt_tittle = (TextView) itemView.findViewById(R.id.txt_tittle);
            img_view = (ImageView) itemView.findViewById(R.id.img_view);
            dashboard_cardview = (LinearLayout) itemView.findViewById(R.id.dashboard_cardview);
        }
    }

}
