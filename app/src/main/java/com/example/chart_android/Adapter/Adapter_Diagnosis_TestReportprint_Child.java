package com.example.chart_android.Adapter;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.ParcelUuid;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.RecyclerView;

import com.dantsu.escposprinter.connection.DeviceConnection;
import com.example.chart_android.Fragment.Fragment_DoctorRefer;
import com.example.chart_android.Fragment.Fragment_PatientEnrollment_Tab;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_Patient_EnrollPost;
import com.example.chart_android.Models.Model_temp_diagnosis_details;
import com.example.chart_android.R;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.Constant;
import com.example.chart_android.Utils.Printer.AsyncBluetoothEscPosPrint;
import com.example.chart_android.Utils.Printer.AsyncEscPosPrinter;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class Adapter_Diagnosis_TestReportprint_Child extends RecyclerView.Adapter<Adapter_Diagnosis_TestReportprint_Child.ViewHolder> {

    private Context context;
    private ArrayList<Model_temp_diagnosis_details.Data.DATA.ParamUnitData> paramUnitData;
    private Model_temp_diagnosis_details.Data data;
    private ArrayList<Model_temp_diagnosis_details.Data.DATA> dataArrayList;
    int pos;
    private ImageView print_diagnosis, refer_doctor;

    BluetoothAdapter mBluetoothAdapter;
    BluetoothDevice mmDevice;
    BluetoothSocket mmSocket;
    OutputStream mmOutputStream;
    InputStream mmInputStream;
    Thread workerThread;

    byte[] readBuffer;
    int readBufferPosition;
    volatile boolean stopWorker;

    private ProgressDialog mDialog;

    public Adapter_Diagnosis_TestReportprint_Child(Context context,
                                                   ArrayList<Model_temp_diagnosis_details.Data.DATA.ParamUnitData> paramUnitData,
                                                   Model_temp_diagnosis_details.Data data,
                                                   ArrayList<Model_temp_diagnosis_details.Data.DATA> dataArrayList,
                                                   int pos, ImageView print_diagnosis, ImageView refer_doctor) {
        this.context = context;
        this.paramUnitData = paramUnitData;
        this.data = data;
        this.dataArrayList = dataArrayList;
        this.pos = pos;
        this.print_diagnosis = print_diagnosis;
        this.refer_doctor = refer_doctor;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_user_alertdialog, parent, false);
        ViewHolder vh = new ViewHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, final int position) {

        if (dataArrayList != null) {
            holder.tv_heading_text.setText("  " + dataArrayList.get(pos).getTITLE());
            holder.txt_diagnosis_title.setText("Diagnosis Title");
            holder.txt_diagnosistitle.setText(" : " + dataArrayList.get(pos).getTITLE());
        }

        if (data != null) {
            holder.txt_create_at.setText("Created At");
            try {
                String ldate = data.getCREATED_AT();
                String str[] = ldate.split("[\\.]");
                String str_y = str[0];
                String strymd[] = str_y.split("T");
                String str_ymd = strymd[0];
                String str_time = strymd[1];
                holder.txt_createat.setText(" : " + str_ymd + " " + str_time);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (paramUnitData != null) {
            holder.txt_diagnosis_id.setText("Value");
            holder.txtid.setText(" : " + paramUnitData.get(position).getVALUE());
            holder.txt_patient_id.setText("Parameter");
            holder.txt_ptientid.setText(" : " + paramUnitData.get(position).getPARAMETER());
            holder.txt_patient_name.setText("Unit");
            holder.txt_ptientname.setText(" : " + paramUnitData.get(position).getUNIT());
        }

        //print and doctor refer function
        print_diagnosis.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    findBT();
                    openBT();
                    if (dataArrayList != null) {
                        Constant.paramPrintTest = dataArrayList;
                        sendData(dataArrayList);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });

        refer_doctor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Constant.paramPrintTest.clear();
                FragmentManager fm = ((AppCompatActivity) context).getSupportFragmentManager();
                FragmentTransaction ft = fm.beginTransaction();
                ft.replace(R.id.contain, new Fragment_DoctorRefer()).commit();
            }
        });

    }

    @Override
    public int getItemCount() {
        return paramUnitData.size();
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private TextView txt_diagnosis_id, txtid, txt_patient_id, txt_ptientid, txt_patient_name,
                txt_ptientname, txt_create_at, txt_createat, txt_diagnosis_title, txt_diagnosistitle, txt_diagnosis_location,
                txt_diagnosislocation, tv_heading_text;

        public ViewHolder(@NonNull View itemView) {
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

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openBT() throws IOException {
        try {

            BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
            Method getUuidsMethod = BluetoothAdapter.class.getDeclaredMethod("getUuids", null);
            ParcelUuid[] uuids = (ParcelUuid[]) getUuidsMethod.invoke(adapter, null);
            // Log.i("BluetoothDeviceId :", uuids.toString());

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

            LoadPage task = new LoadPage(context);
            task.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void ClosedBluetooth() throws IOException {
        try {
            stopWorker = true;
            mmOutputStream.close();
            mmInputStream.close();
            mmSocket.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // this will send text data to be printed by the bluetooth printer
    private void sendData(ArrayList<Model_temp_diagnosis_details.Data.DATA> ldata) throws IOException {

        try {
            String str_Title = "";
            Model_LoginUserDetails userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(context);
            // String strName = "---------------" + userDetails.getData().getOrganization_name() + "--------------";
            String strName = "--------" + "CHART Techno solutions Pvt limited." + "--------";
            mmOutputStream.write(strName.getBytes());
            String strInstantReport = "               Instant Diagnosis Report               ";
            String esymbol = "================================================";

            mmOutputStream.write(strInstantReport.getBytes());
            mmOutputStream.write(esymbol.getBytes());

            Model_Patient_EnrollPost.Patient_Data patient_data = SharedPreferenceFactory.getSharedPreference().GetPatientEnrollDetails(context);

            String registration_id = patient_data.getRegistration_id();
            String patientId = patient_data.getPatient_id();
            String strfirstname = patient_data.getFirst_name();
            String str_lastname = patient_data.getLast_name();
            String str_mobileNo = patient_data.getMobile_number();
            Date c = Calendar.getInstance().getTime();
            SimpleDateFormat df = new SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault());
            String formattedDate = df.format(c);
            String symbol = "================================================";

            char str_fname = strfirstname.toString().charAt(0);
            char str_lname = str_lastname.toString().charAt(0);

            String str_userDetail = "\n" +
                    "Regn Id " + "   : " + registration_id + "\n" +
                    "User Name " + " : " + str_fname + "" + str_lname + "" + patientId + "\n" +
                    "First Name " + ": " + strfirstname + "\n" +
                    "Last Name " + " : " + str_lastname + "\n" +
                    "Mobile No " + " : " + str_mobileNo + "\n" +
                    "Date " + "      : " + formattedDate + "\n";

            mmOutputStream.write(str_userDetail.getBytes());
            mmOutputStream.write(symbol.getBytes());

            String str_healthoutcome_calculatio ="\n" +
                    "BMI " + "          : " + Constant.str_data.getBMI() + "\n" +
                    "BMI OUTCOME " + "  : " + Constant.str_data.getBMI_OUTCOME() + "\n" +
                    "BAI " +  "   : " + Constant.str_data.getBAI() + "\n" +
                    "BAI OUTCOME " + "  : " + Constant.str_data.getBAI_OUTCOME() + "\n" +
                    "WHTR " + "         : " + Constant.str_data.getWHTR() + "\n" +
                    "WHTR OUTCOME " + " : " + Constant.str_data.getWHTR_OUTCOME() + "\n";
            mmOutputStream.write(str_healthoutcome_calculatio.getBytes());

            for (int index = 0; index < ldata.size(); index++) {
                str_Title = "<b>" + ldata.get(index).getTITLE() + "</b>";
                String strTitle = "\n" + "-------------- " + Html.fromHtml(str_Title) + " -------------" + "\n";
                mmOutputStream.write(strTitle.getBytes());
                //Log.i("LTitle :", str_Title);

                for (int i = 0; i < ldata.get(index).getParamUnitData().size(); i++) {
                    //  Log.i("All_Test_Info :", ldata.get(index).getParamUnitData().get(i).getVALUE());
                    String msg = "", str_value = "-", str_unit = "-", str_fromRange = "-", str_ToRange = "-";
                    if (ldata.get(index).getParamUnitData().get(i).getVALUE() != null &&
                            !ldata.get(index).getParamUnitData().get(i).getVALUE().trim().equalsIgnoreCase("0")
                            && !ldata.get(index).getParamUnitData().get(i).getVALUE().trim().equalsIgnoreCase("")) {
                        str_value = ldata.get(index).getParamUnitData().get(i).getVALUE();
                    } /*else {
                        str_value = "-";
                    }*/

                    if (!ldata.get(index).getParamUnitData().get(i).getUNIT().trim().equalsIgnoreCase("")) {
                        str_unit = ldata.get(index).getParamUnitData().get(i).getUNIT();
                    }

                    if (!ldata.get(index).getParamUnitData().get(i).getFROM_RANGE().trim().equalsIgnoreCase("0")) {
                        str_fromRange = ldata.get(index).getParamUnitData().get(i).getFROM_RANGE();
                    }

                    if (!ldata.get(index).getParamUnitData().get(i).getTO_RANGE().trim().equalsIgnoreCase("0")) {
                        str_ToRange = ldata.get(index).getParamUnitData().get(i).getTO_RANGE();
                    }

                    // str value is null same time general parameter will come "-" symbol rest of all not come to that.
                    if (ldata.get(index).getTITLE().equalsIgnoreCase("General")
                            && str_value.trim().equalsIgnoreCase("-")) {
                        msg =
                                "\n" + "* " + ldata.get(index).getParamUnitData().get(i).getPARAMETER() + " : " + str_value + " " + str_unit;
                    } else {

                        if (!str_fromRange.trim().equalsIgnoreCase("-")
                                && !str_value.trim().equalsIgnoreCase("-")) {
                            msg =
                                    "\n" + "* " + ldata.get(index).getParamUnitData().get(i).getPARAMETER() + " : " + str_value + " " + "(" + str_unit + ")"
                                            + "\n" + " (Normal Range  :" + " " + str_fromRange + " - " + str_ToRange + " " + str_unit + ")";
                        } else {
                            if (!str_value.trim().equalsIgnoreCase("-")) {
                                msg =
                                        "\n" + "* " + ldata.get(index).getParamUnitData().get(i).getPARAMETER() + " : " + str_value + " " + str_unit;
                            }
                     /*   msg =
                                    "\n" + "* " + ldata.get(index).getParamUnitData().get(i).getPARAMETER() + " : " + str_value + " " + str_unit;
                */
                        }

                    }
                    msg += "";
                    //mmOutputStream = mmSocket.getOutputStream();
                    mmOutputStream.write(msg.getBytes());
                }

            }

            String str_reslut = "\n" +
                    "\n" +
                    "* All results are to be clinically correlated *"
                    + "\n"
                    + "\n";
            mmOutputStream.write(str_reslut.getBytes());

            // disclaimer print for finish all test info
            String disclaimer = "Disclaimer :";
            String str_disclaimerBold = "<b>" + disclaimer + "</b> ";
            String str_disclaimer = "\n" +
                    "\n" + Html.fromHtml(str_disclaimerBold)
                    + "\n"
                    + "\n"
                    + "\n" + "The results/test report generated may vary from one test to another and are only for information purpose and same must not be substituted as a medical advice. The above results/test reports are not guaranteed. Users are advised to undergo in-depth consultation with concerned Medical Professional. The results/test reports generated are calculated results and are believed to be accurate. The General Health and Therapeutic Area-wise risk analysis are performed by computer Algorithms. Users are advised not to draw any conclusions on the basis of the above results/test reports and are advised to check with a Medical Professional before undertaking/changing any medication, diet-plan or strenuous exercise. " + userDetails.getData().getOrganization_name() + ",its directors, employees, agents, representatives, nurses, staff, etc. take no liability, responsibility, accountability for the accuracy of the report.";
            mmOutputStream.write(str_disclaimer.getBytes());

            String tc = "\n" +
                    "\n" +
                    "\n" +
                    "*T&C Applicable for all tests/screening performed. Please Refer To " + Html.fromHtml("<u>www.charttechnosolutions.com/terms & conditions or www.vitalz-x.com/terms & conditions.</u>") +
                    "\n" +
                    "\n" +
                    "\n" +
                    "\n" + "                       Authorized Signatory\n";

            mmOutputStream.write(tc.getBytes());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // asyntask loading
    private class LoadPage extends AsyncTask<String, Integer, String> {
        private Context ctx;

        public LoadPage(Context context) {
            ctx = context;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            mDialog = new ProgressDialog(ctx);
            mDialog.setMessage("Printer is connected...");
            mDialog.setCancelable(false);
            mDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
            mDialog.show();
        }

        @Override
        protected String doInBackground(String... urls) {
            int indx = 0;
            try {
                while (indx < 100) {
                    indx += 5;
                    publishProgress(indx);
                    Thread.sleep(700);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        protected void onProgressUpdate(Integer... progress) {
            mDialog.setProgress(progress[0]);
        }

        @Override
        protected void onPostExecute(String result) {
            mDialog.dismiss();
            Toast.makeText(context, "Congratulation ! Your test result is printed !", Toast.LENGTH_SHORT).show();
        }
    }

    // test
    @SuppressLint("SimpleDateFormat")
    private AsyncEscPosPrinter getAsyncEscPosPrinter(DeviceConnection printerConnection,
                                                     ArrayList<Model_temp_diagnosis_details.Data.DATA> dataArrayList,
                                                     Model_temp_diagnosis_details.Data data, int position) throws IOException {

        AsyncEscPosPrinter printer = new AsyncEscPosPrinter(printerConnection, 203, 48f, 32);
        StringBuilder msg = new StringBuilder();
        String str_Title = "";
        Model_LoginUserDetails userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(context);
        String strName = "---------------" + userDetails.getData().getOrganization_name() + "---------------";
        // mmOutputStream.write(strName.getBytes());

        String strInstantReport = "             Instant Screening Report            ";
        String esymbol = "================================================";

        // mmOutputStream.write(strInstantReport.getBytes());
        // mmOutputStream.write(esymbol.getBytes());

        Model_Patient_EnrollPost.Patient_Data patient_data = SharedPreferenceFactory.getSharedPreference().GetPatientEnrollDetails(context);

        String registration_id = patient_data.getRegistration_id();
        String patientId = patient_data.getPatient_id();
        String strfirstname = patient_data.getFirst_name();
        String str_lastname = patient_data.getLast_name();
        String str_mobileNo = patient_data.getMobile_number();
        Date c = Calendar.getInstance().getTime();
        SimpleDateFormat df = new SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault());
        String formattedDate = df.format(c);
        String symbol = "==============================================";

        char str_fname = strfirstname.toString().charAt(0);
        char str_lname = str_lastname.toString().charAt(0);

        String str_userDetail = "Regn Id " + " : " + registration_id + "\n" +
                "User Name " + " : " + str_fname + "" + str_lname + "" + patientId + "\n" +
                "First Name " + " : " + strfirstname + "\n" +
                "Last Name " + " : " + str_lastname + "\n" +
                "Mobile No " + " : " + str_mobileNo + "\n" +
                "Date " + " : " + formattedDate + "\n";

        //mmOutputStream.write(str_userDetail.getBytes());
        //mmOutputStream.write(symbol.getBytes());

        for (int index = 0; index < dataArrayList.size(); index++) {
            str_Title = dataArrayList.get(index).getTITLE();
            for (int i = 0; i < dataArrayList.get(index).getParamUnitData().size(); i++) {
                Log.i("Test_report :", dataArrayList.get(index).getParamUnitData().get(i).getPARAMETER());
                String msg_1 = "\n" +
                        "\n"
                        + "\n" + dataArrayList.get(index).getParamUnitData().get(i).getPARAMETER() + " : " + dataArrayList.get(index).getParamUnitData().get(i).getVALUE() + " : " + dataArrayList.get(index).getParamUnitData().get(i).getUNIT();

                msg.append(msg_1 + "\n");

                // mmOutputStream = mmSocket.getOutputStream();
                // mmOutputStream.write(msg.getBytes());

            }

        }

        String str_reslut = "\n" +
                "\n" +
                "* All results are to be clinically correlated *";
        // mmOutputStream.write(str_reslut.getBytes());

        // disclaimer print for finish all test info
        String disclaimer = "Disclaimer :";
        String str_disclaimerBold = "<b>" + disclaimer + "</b> ";
        String str_disclaimer = "\n" +
                "\n" + Html.fromHtml(str_disclaimerBold)
                + "\n"
                + "\n"
                + "\n" + "The results/test report generated may vary from one test to another and are only for information purpose and same must not be substituted as a medical advice. The above results/test reports are not guaranteed. Users are advised to undergo in-depth consultation with concerned Medical Professional. The results/test reports generated are calculated results and are believed to be accurate. The General Health and Therapeutic Area-wise risk analysis are performed by computer Algorithms. Users are advised not to draw any conclusions on the basis of the above results/test reports and are advised to check with a Medical Professional before undertaking/changing any medication, diet-plan or strenuous exercise. " + userDetails.getData().getOrganization_name() + ",its directors, employees, agents, representatives, nurses, staff, etc. take no liability, responsibility, accountability for the accuracy of the report.";
        // mmOutputStream.write(str_disclaimer.getBytes());

        String tc = "\n" +
                "\n" +
                "\n" +
                "*T&C Applicable for all tests/screening performed. Please Refer To " + Html.fromHtml("<u>www.charttechnosolutions.com/terms & conditions or www.vitalz-x.com/terms & conditions</u>") +
                "\n" + "                       Authorized Signatory\n";

        String str_msge = msg.toString();

        return printer.setTextToPrint(strName + "" + strInstantReport + "" + esymbol + "" + str_userDetail + "" + symbol + "" + str_Title + "" + str_msge + "" + str_reslut + "" + str_disclaimer + "" + tc);
    }


}
