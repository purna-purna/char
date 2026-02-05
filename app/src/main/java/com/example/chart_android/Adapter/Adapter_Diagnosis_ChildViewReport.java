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
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chart_android.Models.Model_FilterDiagnosisDetailsReport;
import com.example.chart_android.Models.Model_LoginUserDetails;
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

public class Adapter_Diagnosis_ChildViewReport extends RecyclerView.Adapter<Adapter_Diagnosis_ChildViewReport.ViewHolder> {
    private Context context;
    private ArrayList<Model_FilterDiagnosisDetailsReport.DataReport.DATA.ParamUnitData> paramUnitData;
    private Model_FilterDiagnosisDetailsReport.DataReport data;
    private ArrayList<Model_FilterDiagnosisDetailsReport.DataReport.DATA> dataList;

    BluetoothAdapter mBluetoothAdapter;
    BluetoothDevice mmDevice;
    BluetoothSocket mmSocket;
    OutputStream mmOutputStream;
    InputStream mmInputStream;
    Thread workerThread;

    byte[] readBuffer;
    int readBufferPosition;
    volatile boolean stopWorker;
    private ImageView print_diagnosis;

    public Adapter_Diagnosis_ChildViewReport(Context context,
                                             ArrayList<Model_FilterDiagnosisDetailsReport.DataReport.DATA.ParamUnitData> paramUnitData,
                                             Model_FilterDiagnosisDetailsReport.DataReport data,
                                             ArrayList<Model_FilterDiagnosisDetailsReport.DataReport.DATA> dataList,
                                             ImageView print_diagnosis) {
        this.context = context;
        this.paramUnitData = paramUnitData;
        this.data = data;
        this.dataList = dataList;
        this.print_diagnosis = print_diagnosis;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_child_diagnosis_viewreport, parent, false);
        ViewHolder vh = new ViewHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder holder, final int position) {

        if (paramUnitData != null) {
            holder.txt_id.setText("" + paramUnitData.get(position).getVALUE());
            holder.txt_ptientid.setText("" + paramUnitData.get(position).getPARAMETER());
            holder.txt_ptientname.setText("" + paramUnitData.get(position).getUNIT());
            holder.txt_createat.setText("" + data.getCREATED_AT());
        }

        print_diagnosis.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    findBT();
                    openBT();
                    if (Constant.ldata != null) {
                        sendData(Constant.ldata, position);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });

    }

    @Override
    public int getItemCount() {
        return paramUnitData.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private TextView txt_id, txt_ptientid, txt_ptientname, txt_createat;
        private CardView card_view;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txt_id = itemView.findViewById(R.id.txt_id);
            txt_ptientid = itemView.findViewById(R.id.txt_ptientid);
            txt_ptientname = itemView.findViewById(R.id.txt_ptientname);
            txt_createat = itemView.findViewById(R.id.txt_createat);
            card_view = itemView.findViewById(R.id.card_view);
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
    private void sendData(ArrayList<Model_FilterDiagnosisDetailsReport.DataReport.DATA> ldata,
                          int position) throws IOException {

        try {
            String str_Title = "";
            Model_LoginUserDetails userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(context);
            String strName = "         *****" + userDetails.getData().getOrganization_name() + "*****";
            mmOutputStream.write(strName.getBytes());
            Log.i("ldatainfo :", ldata.get(0).getTITLE());
            for (int i = 0; i < ldata.size(); i++) {
                str_Title = ldata.get(i).getTITLE();
                for (int j = 0; j < ldata.get(i).getParamUnitData().size(); j++) {
                    String msg = "\n" +
                            "\n" +
                            "Value : " + ldata.get(i).getParamUnitData().get(j).getVALUE()
                            + "\n" + "Parameter : " + ldata.get(i).getParamUnitData().get(j).getPARAMETER()
                            + "\n" + "Unit : " + ldata.get(i).getParamUnitData().get(j).getUNIT()
                            + "\n" + "Created At : " + data.getCREATED_AT()
                            + "\n" + "Diagnosis Title : " + str_Title;
                    msg += "\n";

                    Log.i("PrintData :", msg);
                    mmOutputStream = mmSocket.getOutputStream();
                    if(mmOutputStream != null) {
                        if(msg !=null) {
                            mmOutputStream.write(msg.getBytes());
                        }
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
