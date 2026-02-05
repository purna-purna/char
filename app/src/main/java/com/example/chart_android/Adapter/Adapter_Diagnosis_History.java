package com.example.chart_android.Adapter;

import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.ParcelUuid;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chart_android.Models.Model_Diagnosis_Detail_DB;
import com.example.chart_android.Models.Model_Diagnosis_Details;
import com.example.chart_android.Models.Model_Diagnosis_History;
import com.example.chart_android.Models.Model_Diagnosis_details_post;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_Patient_Basic_Information;
import com.example.chart_android.Models.Model_Patient_Basic_Information_Db;
import com.example.chart_android.Models.Model_Patient_Diagnosis_Basic_info;
import com.example.chart_android.Models.Model_temp_diagnosis_details;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiClient;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.DBHelper;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Storage.UserDetails;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Adapter_Diagnosis_History extends RecyclerView.Adapter<Adapter_Diagnosis_History.MyViewHolder> {
    private Context context;
    private ArrayList<Model_Diagnosis_History.Data> model_diagnosis_history;
    BluetoothAdapter mBluetoothAdapter;
    BluetoothDevice mmDevice;
    BluetoothSocket mmSocket;
    OutputStream mmOutputStream;
    InputStream mmInputStream;
    Thread workerThread;

    byte[] readBuffer;
    int readBufferPosition;
    volatile boolean stopWorker;
    private ApiInterface api_service_new;
    Model_Diagnosis_Details.Data diagnosisDetailsList;
    ArrayList<Model_Diagnosis_Details.Data.CHART_T_DB_PATIENT_MASTER_DIAGNOSIS> CHART_T_DB_PATIENT_MASTER_DIAGNOSIS;
    ArrayList<Model_Diagnosis_Details.Data.CHART_T_DB_PATIENT_DIAGNOSIS> CHART_T_DB_PATIENT_DIAGNOSIS;
    ArrayList<Model_Diagnosis_Details.Data.CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETERS> CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETERS;
    ArrayList<Model_Diagnosis_Details.Data.CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETER_UNITS> CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETER_UNITS;
    ArrayList<Model_Patient_Basic_Information.Data> patient_basic_info;

    Model_temp_diagnosis_details.Data data;
    ArrayList<Model_temp_diagnosis_details.Data.DATA> getData;
    ArrayList<Model_temp_diagnosis_details.Data.DATA.ParamUnitData> paramUnitData;

    public Adapter_Diagnosis_History(Context context, ArrayList<Model_Diagnosis_History.Data> model_diagnosis_history) {
        this.context = context;
        this.model_diagnosis_history = model_diagnosis_history;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_diagnosis_history_list, parent, false);
        MyViewHolder vh = new MyViewHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, final int position) {

        holder.txt_Diagnosis_parent_parameter.setText("Diagnosis Parent Parameter :");
        holder.txt_diagnosis_region.setText("Diagnosis Region :");
        holder.txt_enrolldate.setText("Conducted On Enrolled Date :");

        if (model_diagnosis_history != null) {
            if (model_diagnosis_history.get(position).getDIAGNOSIS_TITLE().isEmpty()
                    || !model_diagnosis_history.get(position).getDIAGNOSIS_TITLE().equalsIgnoreCase("")
                    || model_diagnosis_history.get(position).getDIAGNOSIS_TITLE() != null) {
                holder.txt_name.setText("" + model_diagnosis_history.get(position).getDIAGNOSIS_TITLE());
            }
            if (!model_diagnosis_history.get(position).getDIAGNOSIS_LOCATION().isEmpty() ||
                    !model_diagnosis_history.get(position).getDIAGNOSIS_LOCATION().equalsIgnoreCase("")
                    || model_diagnosis_history.get(position).getDIAGNOSIS_LOCATION() != null) {
                holder.txt_region.setText("" + model_diagnosis_history.get(position).getDIAGNOSIS_LOCATION());
            }
            if (!model_diagnosis_history.get(position).getCREATED_AT().isEmpty() ||
                    !model_diagnosis_history.get(position).getCREATED_AT().equalsIgnoreCase("")
                    || model_diagnosis_history.get(position).getCREATED_AT() != null) {
                try {
                    String ldate = model_diagnosis_history.get(position).getCREATED_AT();
                    String str[] = ldate.split("[\\.]");
                    String str_y = str[0];
                    String strymd[] = str_y.split("T");
                    String str_ymd = strymd[0];
                    String str_time = strymd[1];
                    holder.txt_date.setText(" : " + str_ymd + " " + str_time);
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        }

        holder.img_user_click_print.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    findBT();
                    openBT();
                    if (model_diagnosis_history != null) {
                        sendData(model_diagnosis_history, position);
                    }
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        });

        holder.img_enrll_user.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (model_diagnosis_history != null) {
                    Model_LoginUserDetails userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(context);
                    Model_Diagnosis_details_post post = new Model_Diagnosis_details_post(model_diagnosis_history.get(position).getDIAGNOSIS_ID(),
                            model_diagnosis_history.get(position).getPATIENT_ID());

                    Model_Patient_Diagnosis_Basic_info info = new Model_Patient_Diagnosis_Basic_info(model_diagnosis_history.get(position).getPATIENT_ID());
                    //GetDiagnosisListDataGetFromServer(userDetails.getToken(), post); // diagnosis api
                    GetDiagnosisListDetails(userDetails.getToken(), post); // Temporay diagnosis api
                    GetPatientBasicInformation(userDetails.getToken(), info); // patient info api
                }
            }
        });

        holder.card_view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });

    }

    @Override
    public int getItemCount() {
        return model_diagnosis_history.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        private TextView txt_Diagnosis_parent_parameter, txt_name, txt_diagnosis_region, txt_region,
                txt_enrolldate, txt_date;
        private ImageView img_user_click_print, img_diagnosis, img_enrll_user;
        private CardView card_view;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            txt_Diagnosis_parent_parameter = itemView.findViewById(R.id.txt_Diagnosis_parent_parameter);
            txt_name = itemView.findViewById(R.id.txt_name);
            txt_diagnosis_region = itemView.findViewById(R.id.txt_diagnosis_region);
            txt_region = itemView.findViewById(R.id.txt_region);
            txt_enrolldate = itemView.findViewById(R.id.txt_enrolldate);
            txt_date = itemView.findViewById(R.id.txt_date);

            img_enrll_user = itemView.findViewById(R.id.img_enrll_user);
            img_user_click_print = itemView.findViewById(R.id.img_user_click_print);
            img_diagnosis = itemView.findViewById(R.id.img_diagnosis);
            card_view = itemView.findViewById(R.id.card_view);
        }
    }

    private void GetDiagnosisListDataGetFromServer(String token, Model_Diagnosis_details_post details_post) {
        final ProgressDialog pDialog = new ProgressDialog(context);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_Diagnosis_Details> detailsCall = api_service_new.GetDiagnosisDetails("Bearer " + token, details_post);
        detailsCall.enqueue(new Callback<Model_Diagnosis_Details>() {
            @Override
            public void onResponse(Call<Model_Diagnosis_Details> call, Response<Model_Diagnosis_Details> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        pDialog.dismiss();
                        diagnosisDetailsList = response.body().getData();
                        /*CHART_T_DB_PATIENT_MASTER_DIAGNOSIS = diagnosisDetailsList.getCHART_T_DB_PATIENT_MASTER_DIAGNOSIS();
                        CHART_T_DB_PATIENT_DIAGNOSIS = diagnosisDetailsList.getCHART_T_DB_PATIENT_DIAGNOSIS();
                        CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETERS = diagnosisDetailsList.getCHART_T_DB_PATIENT_DIAGNOSIS_PARAMETERS();
                        CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETER_UNITS  = diagnosisDetailsList.getCHART_T_DB_PATIENT_DIAGNOSIS_PARAMETER_UNITS();
                        Model_Diagnosis_Detail_DB  diagnosisInfo = new Model_Diagnosis_Detail_DB();

                        for(Model_Diagnosis_Details.Data.CHART_T_DB_PATIENT_MASTER_DIAGNOSIS data: CHART_T_DB_PATIENT_MASTER_DIAGNOSIS){
                            diagnosisInfo.setID(data.getID());
                            diagnosisInfo.setPATIENT_ID(data.getPATIENT_ID());
                            diagnosisInfo.setNOTE(data.getNOTE());
                        }

                        for(Model_Diagnosis_Details.Data.CHART_T_DB_PATIENT_DIAGNOSIS strinfo :CHART_T_DB_PATIENT_DIAGNOSIS){
                            diagnosisInfo.setPATIENT_DIAGNOSIS_ID(strinfo.getID());
                            diagnosisInfo.setPATIENT_MASTER_DIAGNOSIS_ID(strinfo.getPATIENT_MASTER_DIAGNOSIS_ID());
                            diagnosisInfo.setDIAGNOSIS_FORM_ID(strinfo.getDIAGNOSIS_FORM_ID());
                        }

                        for(Model_Diagnosis_Details.Data.CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETERS str_data : CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETERS){
                            diagnosisInfo.setPATIENT_DIAGNOSIS_PARAMETER_ID(str_data.getID());
                            diagnosisInfo.setPATIENT_DIAGNOSIS_PARAMETER_ID_(str_data.getPATIENT_DIAGNOSIS_ID());
                            diagnosisInfo.setPARAMETER_ID(str_data.getPARAMETER_ID());
                            diagnosisInfo.setINPUT_VALUE(str_data.getINPUT_VALUE());
                        }

                        for(Model_Diagnosis_Details.Data.CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETER_UNITS ldata : CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETER_UNITS){
                            diagnosisInfo.setPATIENT_DIAGNOSIS_UNIT_ID(ldata.getID());
                            diagnosisInfo.setPATIENT_DIAGNOSIS_UNIT_ID(ldata.getPATIENT_DIAGNOSIS_PARAMETER_ID());
                            diagnosisInfo.setPARAMETER_UNIT_ID(ldata.getPARAMETER_UNIT_ID());
                        }

                        if(diagnosisInfo !=null) {
                            InsertDiagnosisDetailsToDB(diagnosisInfo);
                        }*/

                    } else if (status == 400) {
                        pDialog.dismiss();
                    } else if (status == 401) {
                        pDialog.dismiss();
                    }
                }
            }

            @Override
            public void onFailure(Call<Model_Diagnosis_Details> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(context, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // temporary solution
    private void GetDiagnosisListDetails(String token, Model_Diagnosis_details_post details_post) {
        final ProgressDialog pDialog = new ProgressDialog(context);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_temp_diagnosis_details> call = api_service_new.GetDiagnosisDetailsTemp("Bearer " + token, details_post);
        call.enqueue(new Callback<Model_temp_diagnosis_details>() {
            @Override
            public void onResponse(Call<Model_temp_diagnosis_details> call, Response<Model_temp_diagnosis_details> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        pDialog.dismiss();
                        data = response.body().getData();
                        getData = data.getDATA();
                        ViewUserAlert(data,getData);
                    } else if (status == 400) {
                        pDialog.dismiss();
                    }
                }
            }

            @Override
            public void onFailure(Call<Model_temp_diagnosis_details> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(context, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }

    public void InsertDiagnosisDetailsToDB(Model_Diagnosis_Detail_DB diagnosisInfo) {
        DBHelper.getInstance(context).StoredDiagnosisDetails(diagnosisInfo);
    }

    private void GetPatientBasicInformation(String token, Model_Patient_Diagnosis_Basic_info model_patient_diagnosis_info) {
        final ProgressDialog pDialog = new ProgressDialog(context);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_Patient_Basic_Information> call = api_service_new.GetDiagnosisPatient_BasicInfo("Bearer " + token, model_patient_diagnosis_info);
        call.enqueue(new Callback<Model_Patient_Basic_Information>() {
            @Override
            public void onResponse(Call<Model_Patient_Basic_Information> call, Response<Model_Patient_Basic_Information> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        pDialog.dismiss();
                        patient_basic_info = response.body().getData();
                        Model_Patient_Basic_Information_Db info = new Model_Patient_Basic_Information_Db();
                        for (Model_Patient_Basic_Information.Data data : patient_basic_info) {
                            info.setID(data.getID());
                            info.setPARAMETER_ID(data.getPARAMETER_ID());
                            info.setPARAMETER_UNIT_ID(data.getPARAMETER_UNIT_ID());
                            info.setINPUT_VALUE(data.getINPUT_VALUE());
                        }

                        if (info != null) {
                            InsertPatientBasicInfoToDB(info);
                        }

                    } else if (status == 400) {
                        pDialog.dismiss();
                    } else if (status == 401) {
                        pDialog.dismiss();
                    } else if (status == 500) {
                        pDialog.dismiss();
                        Toast.makeText(context, "Internal Server Error", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<Model_Patient_Basic_Information> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(context, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void InsertPatientBasicInfoToDB(Model_Patient_Basic_Information_Db model_patient_basic_information_db) {
        DBHelper.getInstance(context).StoredPatientBasicInfo(model_patient_basic_information_db);
    }

    private void ViewUserAlert(Model_temp_diagnosis_details.Data data,
                               ArrayList<Model_temp_diagnosis_details.Data.DATA> dataList) {
        LayoutInflater li = LayoutInflater.from(context);
        View promptsView = li.inflate(R.layout.layout_diagnosis_history_popup_recy, null);
        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
        alertDialogBuilder.setView(promptsView);
        final AlertDialog alertDialog = alertDialogBuilder.create();
        alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.WHITE));

        ImageView img_close = promptsView.findViewById(R.id.img_close);
        ImageView print_diagnosis = promptsView.findViewById(R.id.print_diagnosis);
        RecyclerView recyclerView = promptsView.findViewById(R.id.rcy_popup_);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(context));

        for(int i=0;i<dataList.size();i++){
            paramUnitData = dataList.get(i).getParamUnitData();

            Adapter_History_DiagnosisAlert adapter_history_diagnosisAlert = new Adapter_History_DiagnosisAlert(context,paramUnitData,
                    dataList, data, print_diagnosis);
            recyclerView.setAdapter(adapter_history_diagnosisAlert);
            adapter_history_diagnosisAlert.notifyDataSetChanged();
        }

        img_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();
            }
        });

        Window window = alertDialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();
        wlp.gravity = Gravity.CENTER;
        wlp.flags &= ~WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setAttributes(wlp);

        alertDialog.show();
    }

    // this will find a bluetooth printer device
    private void findBT() {

        try {
            mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

            if (mBluetoothAdapter == null) {
                Toast.makeText(context, "No bluetooth adapter available", Toast.LENGTH_SHORT).show();
            }

            if (!mBluetoothAdapter.isEnabled()) {
                Intent enableBluetooth = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                ((AppCompatActivity) context).startActivityForResult(enableBluetooth, 0);
            }

            Set<BluetoothDevice> pairedDevices = mBluetoothAdapter.getBondedDevices();

            if (pairedDevices.size() > 0) {
                ArrayList<BluetoothDevice> deviceList = new ArrayList<>();
                for (BluetoothDevice device : pairedDevices) {
                    deviceList.add(device);
                   // Log.i("DeviceName :", device.getName());
                    for (int i = 0; i < deviceList.size(); i++) {
                        if (device.getName().equals(deviceList.get(i).getName())) {
                            mmDevice = device;
                            break;
                        }
                    }

                }
            }

            Toast.makeText(context, "Bluetooth device found.", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openBT() throws IOException {
        try {

            BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
            Method getUuidsMethod = BluetoothAdapter.class.getDeclaredMethod("getUuids", null);
            ParcelUuid[] uuids = (ParcelUuid[]) getUuidsMethod.invoke(adapter, null);
            Log.i("BluetoothDeviceId :", uuids.toString());

            // Standard SerialPortService ID
            UUID uuid = UUID.fromString("0001101-0000-1000-8000-00805F9B34FB");
            mmSocket = mmDevice.createRfcommSocketToServiceRecord(uuid);
            mmSocket.connect();
            mmOutputStream = mmSocket.getOutputStream();
            mmInputStream = mmSocket.getInputStream();

            beginListenForData();

            Toast.makeText(context, "Bluetooth Opened", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /*
     * after opening a connection to bluetooth printer device,
     * we have to listen and check if a data were sent to be printed.
     */
    private void beginListenForData() {
        try {
            final Handler handler = new Handler();

            // this is the ASCII code for a newline character
            final byte delimiter = 10;

            stopWorker = false;
            readBufferPosition = 0;
            readBuffer = new byte[1024];

            workerThread = new Thread(new Runnable() {
                public void run() {

                    while (!Thread.currentThread().isInterrupted() && !stopWorker) {

                        try {

                            int bytesAvailable = mmInputStream.available();

                            if (bytesAvailable > 0) {

                                byte[] packetBytes = new byte[bytesAvailable];
                                mmInputStream.read(packetBytes);

                                for (int i = 0; i < bytesAvailable; i++) {

                                    byte b = packetBytes[i];
                                    if (b == delimiter) {

                                        byte[] encodedBytes = new byte[readBufferPosition];
                                        System.arraycopy(
                                                readBuffer, 0,
                                                encodedBytes, 0,
                                                encodedBytes.length
                                        );

                                        // specify US-ASCII encoding
                                        final String data = new String(encodedBytes, "US-ASCII");
                                        readBufferPosition = 0;

                                        // tell the user data were sent to bluetooth printer device
                                        handler.post(new Runnable() {
                                            public void run() {
                                                Toast.makeText(context, data, Toast.LENGTH_SHORT).show();
                                            }
                                        });

                                    } else {
                                        readBuffer[readBufferPosition++] = b;
                                    }
                                }
                            }

                        } catch (IOException ex) {
                            stopWorker = true;
                        }

                    }
                }
            });

            workerThread.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // this will send text data to be printed by the bluetooth printer
    void sendData(ArrayList<Model_Diagnosis_History.Data> model_diagnosis_history, int position) throws IOException {
        try {

            // the text typed by the user
            String msg = model_diagnosis_history.get(position).getDIAGNOSIS_TITLE()
                    + " " + model_diagnosis_history.get(position).getCREATED_AT()
                    + " " + model_diagnosis_history.get(position).getPATIENT_FIRST_NAME()
                    + " " + model_diagnosis_history.get(position).getPATIENT_LAST_NAME()
                    + " " + model_diagnosis_history.get(position).getDIAGNOSIS_ID();
            msg += "\n";

            mmOutputStream.write(msg.getBytes());

            // tell the user data were sent
            Toast.makeText(context, "Data sent.", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
