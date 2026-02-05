package com.example.chart_android.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chart_android.Models.Model_temp_diagnosis_details;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiInterface;

import java.util.ArrayList;

public class Adapter_Diagnosis_TestReportprint extends RecyclerView.Adapter<Adapter_Diagnosis_TestReportprint.ViewHolder> {

    private Context context;
    private ArrayList<Model_temp_diagnosis_details.Data.DATA.ParamUnitData> paramUnitData;
    private Model_temp_diagnosis_details.Data data;
    private ArrayList<Model_temp_diagnosis_details.Data.DATA> dataArrayList;

    public Adapter_Diagnosis_TestReportprint(Context context, ArrayList<Model_temp_diagnosis_details.Data.DATA> getData,
                                             Model_temp_diagnosis_details.Data data) {
        this.context = context;
        this.dataArrayList = getData;
        this.data = data;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_diagnosis_test_report_title, parent, false);
        ViewHolder vh = new ViewHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        paramUnitData = dataArrayList.get(position).getParamUnitData();

        if (dataArrayList != null) {
            holder.txt_test_tiltle.setText("" + dataArrayList.get(position).getTITLE());
        }

        // last index visible
        /*if (position == dataArrayList.size() - 1) {
            holder.layout_visible.setVisibility(View.VISIBLE);
        } else {
            holder.layout_visible.setVisibility(View.GONE);
        }*/

        if(position== 0){
            holder.layout_visible.setVisibility(View.VISIBLE);
        }else {
            holder.layout_visible.setVisibility(View.GONE);
        }

        holder.rcy_test_report.setHasFixedSize(true);
        holder.rcy_test_report.setLayoutManager(new LinearLayoutManager(context));

        Adapter_Diagnosis_TestReportprint_Child adapter = new Adapter_Diagnosis_TestReportprint_Child
                (context, paramUnitData, data, dataArrayList, position, holder.print_diagnosis, holder.refer_doctor);
        holder.rcy_test_report.setAdapter(adapter);
        adapter.notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return dataArrayList.size();
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private TextView txt_test_tiltle;
        private RecyclerView rcy_test_report;
        private LinearLayout layout_visible;
        private ImageView print_diagnosis, refer_doctor;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txt_test_tiltle = (TextView) itemView.findViewById(R.id.txt_test_tiltle);
            rcy_test_report = (RecyclerView) itemView.findViewById(R.id.rcy_test_report);
            layout_visible = (LinearLayout) itemView.findViewById(R.id.layout_visible);
            print_diagnosis = (ImageView) itemView.findViewById(R.id.print_diagnosis);
            refer_doctor = (ImageView) itemView.findViewById(R.id.refer_doctor);
           }
    }
}

