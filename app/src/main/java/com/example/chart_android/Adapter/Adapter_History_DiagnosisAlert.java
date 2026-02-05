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
import androidx.recyclerview.widget.RecyclerView;

import com.example.chart_android.Models.Model_Diagnosis_History;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_temp_diagnosis_details;
import com.example.chart_android.R;
import com.example.chart_android.Storage.SharedPreferenceFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;

public class Adapter_History_DiagnosisAlert extends RecyclerView.Adapter<Adapter_History_DiagnosisAlert.MyViewHolder> {

    private Context context;
    private ArrayList<Model_temp_diagnosis_details.Data.DATA.ParamUnitData> dataList;
    private ArrayList<Model_temp_diagnosis_details.Data.DATA> dataArrayList;
    private Model_temp_diagnosis_details.Data data;
    private ImageView print_diagnosis;

    BluetoothAdapter mBluetoothAdapter;
    BluetoothDevice mmDevice;
    BluetoothSocket mmSocket;
    OutputStream mmOutputStream;
    InputStream mmInputStream;
    Thread workerThread;

    byte[] readBuffer;
    int readBufferPosition;
    volatile boolean stopWorker;

    public Adapter_History_DiagnosisAlert(Context context, ArrayList<Model_temp_diagnosis_details.Data.DATA.ParamUnitData> dataList,
                                          ArrayList<Model_temp_diagnosis_details.Data.DATA> dataArrayList,
                                          Model_temp_diagnosis_details.Data data,
                                          ImageView print_diagnosis) {
        this.context = context;
        this.dataList = dataList;
        this.dataArrayList = dataArrayList;
        this.data = data;
        this.print_diagnosis = print_diagnosis;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_user_alertdialog, parent, false);
        MyViewHolder vh = new MyViewHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, final int position) {

        if (dataArrayList != null) {
            for (int i = 0; i < dataArrayList.size(); i++) {
                holder.tv_heading_text.setText("  " + dataArrayList.get(i).getTITLE());
                holder.txt_diagnosis_title.setText("Diagnosis Title");
                holder.txt_diagnosistitle.setText(" : " + dataArrayList.get(i).getTITLE());
            }
        }

        if (data != null) {
            holder.txt_create_at.setText("Created At");
            holder.txt_createat.setText(" : " + data.getCREATED_AT());
        }

        if (dataList != null) {
            holder.txt_diagnosis_id.setText("Value");
            holder.txtid.setText(" : " + dataList.get(position).getVALUE());
            holder.txt_patient_id.setText("Parameter");
            holder.txt_ptientid.setText(" : " + dataList.get(position).getPARAMETER());
            holder.txt_patient_name.setText("Unit");
            holder.txt_ptientname.setText(" : " + dataList.get(position).getUNIT());
        }

        print_diagnosis.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    findBT();
                    openBT();
                    if (dataList != null) {
                        sendData(dataList, dataArrayList, data, position);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });

    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        private TextView txt_diagnosis_id, txtid, txt_patient_id, txt_ptientid, txt_patient_name,
                txt_ptientname, txt_create_at, txt_createat, txt_diagnosis_title, txt_diagnosistitle, txt_diagnosis_location,
                txt_diagnosislocation, tv_heading_text;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            tv_heading_text = itemView.findViewById(R.id.tv_heading_text_new);

            txt_diagnosis_id = itemView.findViewById(R.id.txt_diagnosis_id);
            txtid = itemView.findViewById(R.id.txt_id);
            txt_patient_id = itemView.findViewById(R.id.txt_patient_id);
            txt_ptientid = itemView.findViewById(R.id.txt_ptientid);
            txt_patient_name = itemView.findViewById(R.id.txt_patient_name);
            txt_ptientname = itemView.findViewById(R.id.txt_ptientname);
            txt_create_at = itemView.findViewById(R.id.txt_create_at);
            txt_createat = itemView.findViewById(R.id.txt_createat);
            txt_diagnosis_title = itemView.findViewById(R.id.txt_diagnosis_title);
            txt_diagnosistitle = itemView.findViewById(R.id.txt_diagnosistitle);
            txt_diagnosis_location = itemView.findViewById(R.id.txt_diagnosis_location);
            txt_diagnosislocation = itemView.findViewById(R.id.txt_diagnosislocation);
        }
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

            //  Toast.makeText(context, "Bluetooth device found.", Toast.LENGTH_SHORT).show();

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

            if (mmOutputStream == null) {
                mmSocket = mmDevice.createRfcommSocketToServiceRecord(uuid);
                mmSocket.connect();
                mmOutputStream = mmSocket.getOutputStream();
                mmInputStream = mmSocket.getInputStream();

                beginListenForData();
            }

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
   private void sendData(ArrayList<Model_temp_diagnosis_details.Data.DATA.ParamUnitData> model_diagnosis_history,
                  ArrayList<Model_temp_diagnosis_details.Data.DATA> dataArrayList,
                  Model_temp_diagnosis_details.Data data, int position) throws IOException {
        try {
            String str_Title = "";
            for (int index = 0; index < dataArrayList.size(); index++) {
                str_Title = dataArrayList.get(index).getTITLE();
            }

            Model_LoginUserDetails userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(context);
            String strName = "         *****" + userDetails.getData().getOrganization_name() + "*****";
            mmOutputStream.write(strName.getBytes());
            for (int i = 0; i < model_diagnosis_history.size(); i++) {
                String msg = "\n" +
                        "\n" +
                        "Value : " + model_diagnosis_history.get(i).getVALUE()
                        + "\n" + "Parameter : " + model_diagnosis_history.get(i).getPARAMETER()
                        + "\n" + "Unit : " + model_diagnosis_history.get(i).getUNIT()
                        + "\n" + "Created At : " + data.getCREATED_AT()
                        + "\n" + "Diagnosis Title : " + str_Title;
                msg += "\n";

                Log.i("PrintData :", msg);
                mmOutputStream = mmSocket.getOutputStream();
                mmOutputStream.write(msg.getBytes());
            }

            // tell the user data were sent
            //Toast.makeText(context, "Data sent.", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
