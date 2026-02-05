package com.example.chart_android.Adapter;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.ParcelUuid;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chart_android.Models.Model_FilterDiagnosisDetailsReport;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_temp_diagnosis_details;
import com.example.chart_android.R;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.Constant;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;

public class Adapter_DiagnosisViewReport extends RecyclerView.Adapter<Adapter_DiagnosisViewReport.ViewHolder> {

    private Context context;
    private ArrayList<Model_FilterDiagnosisDetailsReport.DataReport.DATA.ParamUnitData> paramUnitData;
    private ArrayList<Model_FilterDiagnosisDetailsReport.DataReport.DATA> dataReports;
    private Model_FilterDiagnosisDetailsReport.DataReport data;
    private ImageView print_diagnosis;

    public Adapter_DiagnosisViewReport(Context context,
                                       ArrayList<Model_FilterDiagnosisDetailsReport.DataReport.DATA> dataReports,
                                       Model_FilterDiagnosisDetailsReport.DataReport data,
                                       ImageView print_diagnosis) {
        this.context = context;
        this.dataReports = dataReports;
        this.data = data;
        this.print_diagnosis = print_diagnosis;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_child_viewreport_data, parent, false);
        ViewHolder vh = new ViewHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, final int position) {

        paramUnitData = dataReports.get(position).getParamUnitData();

        if (dataReports != null) {
            holder.tv_heading_text.setText("" + dataReports.get(position).getTITLE());
        }

        holder.rcy_report.setHasFixedSize(true);
        holder.rcy_report.setLayoutManager(new LinearLayoutManager(context));

        Constant.ldata = dataReports;

        Adapter_Diagnosis_ChildViewReport adapter_diagnosis_childViewReport =
                new Adapter_Diagnosis_ChildViewReport(context, paramUnitData, data, dataReports, print_diagnosis);
        holder.rcy_report.setAdapter(adapter_diagnosis_childViewReport);

    }

    @Override
    public int getItemCount() {
        return dataReports.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private TextView tv_heading_text;
        private RecyclerView rcy_report;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tv_heading_text = itemView.findViewById(R.id.tv_heading_text_new);
            rcy_report = itemView.findViewById(R.id.rcy_report);
        }
    }

}
