package com.example.chart_android.Adapter;

import android.content.Context;
import android.graphics.Paint;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.chart_android.Models.Form_Data_New;
import com.example.chart_android.Models.Model_Basic_General_iInfo;
import com.example.chart_android.Models.Model_DiagnosisFields;
import com.example.chart_android.R;
import com.example.chart_android.Utils.Constant;

import java.util.ArrayList;

public class Adapter_Patient_Diagnosis_1 extends RecyclerView.Adapter<Adapter_Patient_Diagnosis_1.MyViewHolder> {
    private Context mcontext;
    private ArrayList<Model_DiagnosisFields.Data> dataField;
    private RecyclerView recyclerView;
    private Button btn_basic_submit;
    private ImageView img_tick, img_click_anim;

    public static ArrayList<Model_Basic_General_iInfo> generalIInfo = new ArrayList<Model_Basic_General_iInfo>();

    boolean isFlag = false;

    public Adapter_Patient_Diagnosis_1(Context mcontext, ArrayList<Model_DiagnosisFields.Data> dataField,
                                       RecyclerView recyclerView, Button btn_basic_submit,
                                       ImageView img_tick, ImageView img_click_anim) {
        this.mcontext = mcontext;
        this.dataField = dataField;
        this.recyclerView = recyclerView;
        this.btn_basic_submit = btn_basic_submit;
        this.img_tick = img_tick;
        this.img_click_anim = img_click_anim;
        generalIInfo = Constant.model_basic_info_post.getGeneral_info();
        for (int i = 0; i < dataField.size(); i++) {
            Constant.str_basic_Data.add("");
        }
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {//adapter_patient_diagnosis_1
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_patient_diagnosis_1, parent, false);
        MyViewHolder vh = new MyViewHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder holder, final int position) {

        holder.txt_height.setText("" + dataField.get(position).getPARAMETER());

        holder.txt_premetername.setText("" + dataField.get(position).getUNIT());

        if (Constant.str_basic_Data.size() > 0) {
            holder.edt_centimetre.setText("" + Constant.str_basic_Data.get(position));
        }

        Glide.with(mcontext)
                .load(dataField.get(position).getICON())
                .placeholder(R.drawable.healthe_app) //placeholder
                .error(R.drawable.healthe_app) //error
                .into(holder.img_height);

        img_click_anim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.i("IsClick :", "IsClicked");
                if (!isFlag) {
                    isFlag = true;
                    img_click_anim.setImageResource(R.drawable.ic_up_arrow);
                    img_click_anim.setImageResource(R.drawable.ic_down_arrow);
                    recyclerView.setVisibility(View.GONE);
                    notifyDataSetChanged();
                } else {
                    isFlag = false;
                    img_click_anim.setImageResource(R.drawable.ic_down_arrow);
                    img_click_anim.setImageResource(R.drawable.ic_up_arrow);
                    recyclerView.setVisibility(View.VISIBLE);
                    notifyDataSetChanged();
                }

            }
        });

        holder.edt_centimetre.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {
                    Model_Basic_General_iInfo obj = new Model_Basic_General_iInfo();
                    obj.setParameter_id(dataField.get(position).getPARAMETER_ID());
                    obj.setUnit_id(dataField.get(position).getUNIT_ID());
                    try {
                        obj.setValue(Integer.parseInt(holder.edt_centimetre.getText().toString()));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    generalIInfo.set(position, obj);
                    Constant.model_basic_info_post.setGeneral_info(generalIInfo);
                    Constant.str_basic_Data.set(position, holder.edt_centimetre.getText().toString());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

    }

    @Override
    public int getItemCount() {
        return dataField.size();
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        private ImageView img_height;
        private TextView txt_height, txt_premetername;
        private EditText edt_centimetre;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            txt_premetername = (TextView) itemView.findViewById(R.id.txt_premetername);
            txt_height = (TextView) itemView.findViewById(R.id.txt_height);
            edt_centimetre = (EditText) itemView.findViewById(R.id.edt_centimetre);
            img_height = itemView.findViewById(R.id.img_height);

        }
    }

}
