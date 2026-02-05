package com.example.chart_android.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.chart_android.Models.Model_DiagnosisTest;
import com.example.chart_android.R;

import java.util.ArrayList;

public class Adapter_Patient_DiagnosisView extends RecyclerView.Adapter<Adapter_Patient_DiagnosisView.MyViewHolder> {
    private Context context;
    private ArrayList<Model_DiagnosisTest.Data> data;

    private AddChildId callBackListener;

    public void setCallBackListner(AddChildId callBackListener) {
        this.callBackListener = callBackListener;
    }

    public Adapter_Patient_DiagnosisView(Context context, ArrayList<Model_DiagnosisTest.Data> data) {
        this.context = context;
        this.data = data;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_patient_diagnosis_2, parent, false);
        MyViewHolder vh = new MyViewHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, final int position) {

        holder.txt_name.setText("" + data.get(position).getNAME());
        Glide.with(context)
                .load(data.get(position).getICON())
                .placeholder(R.drawable.healthe_app) //placeholder
                .error(R.drawable.healthe_app) //error
                .into(holder.img_picture);

        holder.card_view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                callBackListener.onAddID(String.valueOf(data.get(position).getID()), data.get(position).getNAME());
            }
        });

    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        private TextView txt_name;
        private ImageView img_picture;
        private CardView card_view;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            txt_name = (TextView) itemView.findViewById(R.id.name);
            img_picture = (ImageView) itemView.findViewById(R.id.image);
            card_view = (CardView) itemView.findViewById(R.id.card_view);
        }
    }

    public interface AddChildId {
        void onAddID(String id, String name);
    }

}
