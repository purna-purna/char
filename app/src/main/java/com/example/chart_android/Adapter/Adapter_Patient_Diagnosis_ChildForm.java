package com.example.chart_android.Adapter;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.os.Environment;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chart_android.Activity.Activity_EachTestQRCode;
import com.example.chart_android.Activity.IPHelper;
import com.example.chart_android.Fragment.Fragment_Patient_Diagnosis;
import com.example.chart_android.Models.Field_Data_New;
import com.example.chart_android.Models.Form_Data_New;
import com.example.chart_android.Models.Model_BloodSugar;
import com.example.chart_android.Models.Model_BptestResult;
import com.example.chart_android.Models.Model_Diagnosis_Cardio_Test;
import com.example.chart_android.Models.Model_Ecg_Test;
import com.example.chart_android.Models.Model_GetDiagnosisParameter;
import com.example.chart_android.Models.Model_Spiro_Pre_Test;
import com.example.chart_android.Models.Model_Urine_Test;
import com.example.chart_android.Models.Model_VitalZDeviceGetInfo;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiClient;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.Constant;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.InetAddress;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import kotlin.properties.ObservableProperty;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

import static com.example.chart_android.Utils.Constant.form_data_new;


public class Adapter_Patient_Diagnosis_ChildForm extends RecyclerView.Adapter<Adapter_Patient_Diagnosis_ChildForm.ViewHolder> {
    private Context context;
    private ArrayList<Model_GetDiagnosisParameter.FormDdata.Fields> arrayListField;
    //private Model_GetDiagnosisParameter.BasicData basicData;

    public ArrayList<String> str_data = new ArrayList<>();
    private ApiInterface api_service_new;

    private String PTND_SYSTOLIC, PTND_DIASTOLIC, PTND_HEARTRATE, PTND_BP_DEVICEID,
            PTND_RANDOMBLOODSUGAR, PTND_GLUCOSE_RANDOM_DEVICEID, PTND_GLUCOSE_FASTING_DEVICEID;

    private String strFormId;
    private int pos = 0;
    //private String subDivisionName = "", strTestName;
    private static final int CAMERA_REQUEST = 1888;
    private String str_captureImagePath = "";

    private AddPhoto callBackListener;

//    public Adapter_Patient_Diagnosis_ChildForm(Context context,
//                                               ArrayList<Model_GetDiagnosisParameter.FormDdata.Fields> arrayListField,
//                                               Model_GetDiagnosisParameter.BasicData basicData,
//                                               String strFormId,
//                                               int pos, String subDivisionName,
//                                               String strTestName, AddPhoto callBackListener) {

    public Adapter_Patient_Diagnosis_ChildForm(Context context,
                                               ArrayList<Model_GetDiagnosisParameter.FormDdata.Fields> arrayListField,
                                               String strFormId,
                                               int pos, AddPhoto callBackListener) {
        this.context = context;
        this.arrayListField = arrayListField;
        //this.basicData = basicData;
        this.strFormId = strFormId;
        str_data = new ArrayList<>();
        this.pos = pos;
        //this.subDivisionName = subDivisionName;
        //this.strTestName = strTestName;
        for (int i = 0; i < arrayListField.size(); i++) {
            if (arrayListField.get(i).getStr_edt() != null) {
                str_data.add(arrayListField.get(i).getStr_edt());
            } else {
                str_data.add("");
            }
        }

        this.callBackListener = callBackListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_patient_child_diagnosis, parent, false);
        ViewHolder vh = new ViewHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder holder, final int position) {

        if (arrayListField != null) {
            if (!"".equals(arrayListField.get(position).getUNIT()) && arrayListField.get(position).getUNIT() != null) {
                holder.txt_blood_systolic.setText("" + arrayListField.get(position).getPARAMETER() + "(" + arrayListField.get(position).getUNIT() + ")");
            } else {
                holder.txt_blood_systolic.setText("" + arrayListField.get(position).getPARAMETER());
            }

            // edit fied condition
            if (arrayListField.get(position).getFIELD_TYPE().equalsIgnoreCase("numeric")) {
                holder.edt_blood_systolic.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
                // Log.i("InputType_numeric :", arrayListField.get(position).getFIELD_TYPE());
            } else if (arrayListField.get(position).getFIELD_TYPE().equalsIgnoreCase("decimal")) {
                holder.edt_blood_systolic.setInputType(InputType.TYPE_NUMBER_FLAG_DECIMAL);
                // Log.i("InputType_decimel :", arrayListField.get(position).getFIELD_TYPE());
            } else if (arrayListField.get(position).getFIELD_TYPE().equalsIgnoreCase("textarea")
                    || arrayListField.get(position).getFIELD_TYPE().equalsIgnoreCase("alphanumeric")) {
                holder.edt_blood_systolic.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                // Log.i("InputType_alpha :", arrayListField.get(position).getFIELD_TYPE());
            } else if (arrayListField.get(position).getFIELD_TYPE().equalsIgnoreCase("file")) {
                holder.txt_blood_systolic.setVisibility(View.GONE);
                holder.edt_blood_systolic.setVisibility(View.GONE);
                holder.layout_graph_visible.setVisibility(View.VISIBLE);
                // when patient click the ecg graph image then it should take browse option
                holder.layout_graph_visible.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        callBackListener.onAddImage(holder.image_ecg_graph);
                        //holder.edt_blood_systolic.setVisibility(View.GONE);
                    }
                });

            } else {
                holder.layout_graph_visible.setVisibility(View.GONE);
            }

            holder.txt_ecg_graph.setText("Click To Upload " + arrayListField.get(position).getPARAMETER());
        }

        if (position == arrayListField.size() - 1) {
            holder.layout_button.setVisibility(View.VISIBLE);
        } else {
            holder.layout_button.setVisibility(View.GONE);
        }

        holder.edt_blood_systolic.setText("" + str_data.get(position));

//        if (subDivisionName != null) {
//            if (subDivisionName.equalsIgnoreCase("Bio Chemical")) {
        if (Constant.form_Title.get(pos).getTITLE().equalsIgnoreCase("Blood Pressure") ||
                Constant.form_Title.get(pos).getTITLE().equalsIgnoreCase("Pre Lungs") ||
                Constant.form_Title.get(pos).getTITLE().equalsIgnoreCase("") ||
                Constant.form_Title.get(pos).getTITLE().equalsIgnoreCase("Cardio") ||
                Constant.form_Title.get(pos).getTITLE().equalsIgnoreCase("Oncological Tests")) {

            // when the initiate test is disable means just enable the fetch result
            holder.btn_fetch_test.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (Constant.form_Title != null) {
                        if (Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE() == null) {
                            OmniTest(holder, Constant.form_Title.get(pos));
                        } else if (Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE().equalsIgnoreCase("healthe/bp")) {
                            BloodPressureTest(position, holder);
                            // Log.i("BloodPressure_Test :", Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE());
                        } else if (Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE().equalsIgnoreCase("healthe/glucose")) {
                            BloodSugarTest(position, holder);
                            // Log.i("BloodSugar_Test :", Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE());
                        } else if (Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE().equals("healthe/cardio")) {
                            CardioTest(position, holder);
                            // Log.i("Cardio_Test :", Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE());
                        } else if (Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE().equals("healthe/spiro_pre")) {
                            SpiroTest(position, holder);
                            // Log.i("Spiro_Test :", Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE());
                        } else if (Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE().equals("healthe/ecg")) {
                            ECGTest(holder);
                            // Log.i("ECG_Test :", Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE());
                        } else if (Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE().equals("healthe/urine")) {
                            UrineTest(holder);
                            // Log.i("Urine_Test :", Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE());
                        }
                    }
                }
            });

            holder.btn_initiate_test.setBackground(context.getResources().getDrawable(R.drawable.btn_initiate_test_shape));
            LinearLayout.LayoutParams param = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT);
            param.weight = .75f;
            param.setMargins(0, 0, 10, 0);
            holder.btn_initiate_test.setLayoutParams(param);
            holder.btn_initiate_test.setPadding(10, 10, 10, 10);

        } else {
            // when user is bio chemical means enable the initiate test but disable the fetch result button
            holder.btn_fetch_test.setBackground(context.getResources().getDrawable(R.drawable.btn_initiate_test_shape));
            LinearLayout.LayoutParams param = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT);
            param.weight = .75f;
            param.setMargins(0, 0, 10, 0);
            holder.btn_fetch_test.setLayoutParams(param);
            holder.btn_fetch_test.setPadding(10, 10, 10, 10);

            holder.btn_initiate_test.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(context, Activity_EachTestQRCode.class);
                    intent.putExtra("formId", Constant.form_Title.get(pos).getFORM_ID());
                    intent.putExtra("test_name", Constant.form_Title.get(pos).getTITLE());
                    context.startActivity(intent);
                }
            });
        }
        /*}*/

        System.out.println("::::::: AFTER ADDING REFRESHING " + Constant.enableFetchForIds.size());
        // test if user is go to qr code then return back to here then enable the fetch result button
        if (Constant.enableFetchForIds.contains(Constant.form_Title.get(pos).getFORM_ID())) {
            // Constant.isEnableFetch = "";
            holder.btn_fetch_test.setBackground(context.getResources().getDrawable(R.drawable.btn_diagnosis_shape));
            LinearLayout.LayoutParams param = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT);
            param.weight = .75f;
            param.setMargins(0, 0, 10, 0);
            holder.btn_fetch_test.setLayoutParams(param);
            holder.btn_fetch_test.setPadding(10, 10, 10, 10);

            holder.btn_initiate_test.setBackground(context.getResources().getDrawable(R.drawable.btn_initiate_test_shape));
            LinearLayout.LayoutParams param_ = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT);
            param_.weight = .75f;
            param_.setMargins(0, 0, 10, 0);
            holder.btn_initiate_test.setLayoutParams(param_);
            holder.btn_initiate_test.setPadding(10, 10, 10, 10);

            holder.btn_fetch_test.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (Constant.form_Title != null) {
                        if (Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE() == null) {
                            OmniTest(holder, Constant.form_Title.get(pos));
                        } else if (Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE().equalsIgnoreCase("healthe/bp")) {
                            BloodPressureTest(position, holder);
                            // Log.i("BloodPressure_Test :", Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE());
                        } else if (Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE().equalsIgnoreCase("healthe/glucose")) {
                            BloodSugarTest(position, holder);
                            // Log.i("BloodSugar_Test :", Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE());
                        } else if (Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE().equals("healthe/cardio")) {
                            CardioTest(position, holder);
                            // Log.i("Cardio_Test :", Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE());
                        } else if (Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE().equals("healthe/spiro_pre")) {
                            SpiroTest(position, holder);
                            // Log.i("Spiro_Test :", Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE());
                        } else if (Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE().equals("healthe/ecg")) {
                            ECGTest(holder);
                            // Log.i("ECG_Test :", Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE());
                        } else if (Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE().equals("healthe/urine")) {
                            UrineTest(holder);
                            // Log.i("Urine_Test :", Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE());
                        } else if (Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE().equals("healthe/urine")) {
                            UrineTest(holder);
                            // Log.i("Urine_Test :", Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE());
                        } else if (Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE().equals("healthe/urine")) {
                            UrineTest(holder);
                            // Log.i("Urine_Test :", Constant.form_Title.get(pos).getVITALZ_WEB_SERVICE());
                        }
                    }
                }
            });
        }

        holder.edt_blood_systolic.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {

                    str_data.set(position, holder.edt_blood_systolic.getText().toString());

                    ValueAdding(strFormId, str_data);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

    }

    @Override
    public int getItemCount() {
        return arrayListField.size();
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private TextView txt_blood_systolic, btn_initiate_test, btn_fetch_test;
        private EditText edt_blood_systolic;
        private LinearLayout layout_button, layout_graph_visible;
        private TextView txt_ecg_graph;
        private ImageView image_ecg_graph;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txt_blood_systolic = itemView.findViewById(R.id.txt_blood_systolic);
            btn_initiate_test = itemView.findViewById(R.id.btn_initiate_test);
            btn_fetch_test = itemView.findViewById(R.id.btn_fetch_test);
            edt_blood_systolic = itemView.findViewById(R.id.edt_blood_systolic);
            layout_button = itemView.findViewById(R.id.layout_button);
            layout_graph_visible = itemView.findViewById(R.id.layout_graph_visible);
            txt_ecg_graph = itemView.findViewById(R.id.txt_ecg_graph);
            image_ecg_graph = itemView.findViewById(R.id.image_ecg_graph);
        }
    }

    Retrofit _getTestApi() {
        Model_VitalZDeviceGetInfo.Data device = SharedPreferenceFactory.getSharedPreference().getVitalZDevice(context);
        String host = device.getIP_ADDRESS().trim();
        int port = device.getPORT();
        return ApiClient.getTestApi("http://" + host + ":" + port);
    }

    void setStatusIP() {
        WifiManager wifiManager = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        WifiConfiguration wifiConf = IPHelper.getCurrentWiFiConfiguration(context.getApplicationContext());

        try {
            setStaticIpConfiguration(wifiManager, wifiConf,
                    InetAddress.getByName("192.168.0.100"),
                    24,
                    InetAddress.getByName("10.0.0.2"),
                    new InetAddress[]{InetAddress.getByName("10.0.0.3"), InetAddress.getByName("10.0.0.4")});

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    public static void setStaticIpConfiguration(WifiManager manager, WifiConfiguration config, InetAddress ipAddress, int prefixLength, InetAddress gateway, InetAddress[] dns) throws ClassNotFoundException, IllegalAccessException, IllegalArgumentException, InvocationTargetException, NoSuchMethodException, NoSuchFieldException, InstantiationException, InvocationTargetException {
        // First set up IpAssignment to STATIC.
        Object ipAssignment = IPHelper.getEnumValue("android.net.IpConfiguration$IpAssignment", "STATIC");
        IPHelper.callMethod(config, "setIpAssignment", new String[]{"android.net.IpConfiguration$IpAssignment"}, new Object[]{ipAssignment});

        // Then set properties in StaticIpConfiguration.
        Object staticIpConfig = IPHelper.newInstance("android.net.StaticIpConfiguration");
        Object linkAddress = IPHelper.newInstance("android.net.LinkAddress", new Class<?>[]{InetAddress.class, int.class}, new Object[]{ipAddress, prefixLength});

        IPHelper.setField(staticIpConfig, "ipAddress", linkAddress);
        IPHelper.setField(staticIpConfig, "gateway", gateway);
        IPHelper.getField(staticIpConfig, "dnsServers", ArrayList.class).clear();
        for (int i = 0; i < dns.length; i++)
            IPHelper.getField(staticIpConfig, "dnsServers", ArrayList.class).add(dns[i]);

        IPHelper.callMethod(config, "setStaticIpConfiguration", new String[]{"android.net.StaticIpConfiguration"}, new Object[]{staticIpConfig});

        int netId = manager.updateNetwork(config);
        boolean result = netId != -1;
        if (result) {
            boolean isDisconnected = manager.disconnect();
            boolean configSaved = manager.saveConfiguration();
            boolean isEnabled = manager.enableNetwork(config.networkId, true);
            boolean isReconnected = manager.reconnect();
        }
    }

    /**
     * Omni Test Result
     **/
    private void OmniTest(final ViewHolder holder, Model_GetDiagnosisParameter.FormDdata form) {
        //Testing
//        JsonObject apiResponseRaw = new JsonParser().parse("{\"HB\": {\"HB_HB\": \"10\"}}").getAsJsonObject();
//        try {
//            if (Constant.calibrationString.equals("HB_1_10.01_-5.19")) {
//                String hb = apiResponseRaw.get("HB").getAsJsonObject().get("HB_HB").getAsString();
//                str_data.set(0, hb);
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        if (str_data.size() > 0) {
//            ValueAdding(strFormId, str_data);
//            notifyDataSetChanged();
//        }

        final ProgressDialog pDialog = new ProgressDialog(context);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = _getTestApi().create(ApiInterface.class);
        final String calibrationString = Constant.calibrationStringMap.get(form.getFORM_ID());

        List<String> arrayList = Arrays.asList(
                "C_W_TSH_0_|1_0.93_-0.07:0.25:1_0.1_21.97|0",
                "C_W_NTPRO_0_|1_0.0165_1.43|0",
                "C_W_HCV_0|0_1_1_1|0",
                "C_W_BG_0|0_1_1_1|0",
                "C_W_FRT_0_|1_0.16_4.68:0.37:1_0.03_30.84|0",
                "C_W_CRP_0_|1_0.77_2.7:0.133:1_0.34_11.62|0",
                "C_W_HIV_0|0_1_1_1|0",
                "C_W_HBsAg_0|0_1_1_1|0",
                "C_W_Malaria_0|0_1_1_1|0",
                "C_W_S_typhi_0|0_1_1_1|0",
                "C_W_PSA_0|0_1_1_1|0"
        );

        String uri;
        if(calibrationString.equals("L_W_Hb_120;1_10.01_-5.19;0")) {
            uri = "Hb/"+ calibrationString;
        }else if(calibrationString.equals("C_W_TSH_30;1_0.0136_0.046;0")) {
            uri = "TSH/"+ calibrationString;
        }else if(calibrationString.equals("C_W_DD_30;1_0.00005_0.0003;0")) {
            uri = "D-Dimer/"+ calibrationString;
        }else if(calibrationString.equals("C_W_DD_30;1_0.00005_0.0003;0")) {
            uri = "D-Dimer/"+ calibrationString;
        }else if(arrayList.contains(calibrationString)) {
            uri = "kit/"+ calibrationString;
        }else {
            //if(calibrationString.equals("CC_C_W_CC_30;0_1_1_1;0"))
            uri = "CC/" + calibrationString;
        }

        Call<JsonObject> call = api_service_new.Get_Omni_Test(uri);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful()) {
                    if (response.code() == 200) {
                        pDialog.dismiss();

                        holder.btn_initiate_test.setBackground(context.getResources().getDrawable(R.drawable.btn_initiate_test_shape));
                        LinearLayout.LayoutParams param_ = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT);
                        param_.weight = .75f;
                        param_.setMargins(0, 0, 10, 0);
                        holder.btn_initiate_test.setLayoutParams(param_);
                        holder.btn_initiate_test.setPadding(10, 10, 10, 10);
                        JsonObject apiResponseRaw = response.body();
                        try {
                            if (calibrationString.equals("L_W_Hb_120;1_10.01_-5.19;0")) {
                                String hb = apiResponseRaw.get("HB").getAsJsonObject().get("HB_HB").getAsString();
                                str_data.set(0, hb);
                            }else if (calibrationString.equals("C_W_TSH_30;1_0.0136_0.046;0")) {
                                String hb = apiResponseRaw.get("TSH").getAsJsonObject().get("TSH_TSH").getAsString();
                                str_data.set(0, hb);
                            }else if (calibrationString.equals("C_W_DD_30;1_0.00005_0.0003;0")) {
                                String hb = apiResponseRaw.get("DDIMER").getAsJsonObject().get("D_DIMER").getAsString();
                                str_data.set(0, hb);
                            }else if (calibrationString.equals("CC_C_W_CC_30;0_1_1_1;0")) {
                                JsonObject obj = apiResponseRaw.get("CC").getAsJsonObject();
                                str_data.set(0, obj.get("CC_CKMB").getAsString());
                                str_data.set(1, obj.get("CC_MYOGLOBIN").getAsString());
                                str_data.set(2, obj.get("CC_TnI").getAsString());
                            }else if (calibrationString.equals("CRP_2_0.016_0.0025")) {
                                String hb = apiResponseRaw.get("CRP").getAsJsonObject().get("CRP_CRP").getAsString();
                                str_data.set(0, hb);
                            }else if (calibrationString.equals("PCT_1_1_2")) {
                                String hb = apiResponseRaw.get("PCT").getAsJsonObject().get("PCT_PCT").getAsString();
                                str_data.set(0, hb);
                            }else if (arrayList.contains(calibrationString)) {
                                // Extract the test key from calibrationString, e.g., "C_W_TSH_..." → "TSH"
                                String[] parts = calibrationString.split("_");
                                String testKey = parts.length >= 3 ? parts[2] : null;
                                if (testKey != null && apiResponseRaw.has(testKey)) {
                                    JsonObject innerObject = apiResponseRaw.getAsJsonObject(testKey);
                                    if (innerObject.has(testKey)) {
                                        String resultValue = innerObject.get(testKey).getAsString();
                                        str_data.set(0, resultValue);
                                    } else {
                                        System.out.println("Inner object missing key: " + testKey);
                                    }
                                } else {
                                    System.out.println("apiResponseRaw missing key: " + testKey);
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        if (str_data.size() > 0) {
                            ValueAdding(strFormId, str_data);
                            notifyDataSetChanged();
                        }
                    } else if (response.code() == 400) {
                        pDialog.dismiss();
                        Toast.makeText(context, "Bad Request", Toast.LENGTH_SHORT).show();
                    } else if (response.code() == 401) {
                        pDialog.dismiss();
                        Toast.makeText(context, "Unauthorized Error", Toast.LENGTH_SHORT).show();
                    } else if (response.code() == 500) {
                        pDialog.dismiss();
                        Toast.makeText(context, "Internal Server Error", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(context, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Blood Pressure
     **/
    private void BloodPressureTest(final int position, final ViewHolder holder) {
        final ProgressDialog pDialog = new ProgressDialog(context);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = _getTestApi().create(ApiInterface.class);
        Call<Model_BptestResult> call = api_service_new.GetTestResultData();
        call.enqueue(new Callback<Model_BptestResult>() {
            @Override
            public void onResponse(Call<Model_BptestResult> call, Response<Model_BptestResult> response) {
                if (response.isSuccessful()) {
                    if (response.code() == 200) {
                        pDialog.dismiss();

                        holder.btn_initiate_test.setBackground(context.getResources().getDrawable(R.drawable.btn_initiate_test_shape));
                        LinearLayout.LayoutParams param_ = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT);
                        param_.weight = .75f;
                        param_.setMargins(0, 0, 10, 0);
                        holder.btn_initiate_test.setLayoutParams(param_);
                        holder.btn_initiate_test.setPadding(10, 10, 10, 10);

                        Model_BptestResult.BPTest bp = response.body().getBP();
                        PTND_SYSTOLIC = bp.getPTND_SYSTOLIC();
                        PTND_DIASTOLIC = bp.getPTND_DIASTOLIC();
                        PTND_HEARTRATE = bp.getPTND_HEARTRATE();
                        PTND_BP_DEVICEID = bp.getPTND_BP_DEVICEID();
                        if (!PTND_SYSTOLIC.isEmpty()) {
                            str_data.set(0, PTND_SYSTOLIC);
                            str_data.set(1, PTND_DIASTOLIC);
                            ValueAdding(strFormId, str_data);
                            notifyDataSetChanged();
                        }
                    } else if (response.code() == 400) {
                        pDialog.dismiss();
                        Toast.makeText(context, "Bad Request", Toast.LENGTH_SHORT).show();
                    } else if (response.code() == 401) {
                        pDialog.dismiss();
                        Toast.makeText(context, "Unauthorized Error", Toast.LENGTH_SHORT).show();
                    } else if (response.code() == 500) {
                        pDialog.dismiss();
                        Toast.makeText(context, "Internal Server Error", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<Model_BptestResult> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(context, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Blood sugar
     **/
    private void BloodSugarTest(final int position, final ViewHolder holder) {
        final ProgressDialog pDialog = new ProgressDialog(context);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = _getTestApi().create(ApiInterface.class);
        Call<Model_BloodSugar> call = api_service_new.GetBloodSugar();
        call.enqueue(new Callback<Model_BloodSugar>() {
            @Override
            public void onResponse(Call<Model_BloodSugar> call, Response<Model_BloodSugar> response) {
                if (response.isSuccessful()) {
                    if (response.code() == 200) {
                        pDialog.dismiss();

                        holder.btn_initiate_test.setBackground(context.getResources().getDrawable(R.drawable.btn_initiate_test_shape));
                        LinearLayout.LayoutParams param_ = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT);
                        param_.weight = .75f;
                        param_.setMargins(0, 0, 10, 0);
                        holder.btn_initiate_test.setLayoutParams(param_);
                        holder.btn_initiate_test.setPadding(10, 10, 10, 10);

                        Model_BloodSugar.GLUCOSE_Data glucose_data = response.body().getGLUCOSE();
                        PTND_RANDOMBLOODSUGAR = glucose_data.getPTND_RANDOMBLOODSUGAR();
                        PTND_GLUCOSE_RANDOM_DEVICEID = glucose_data.getPTND_GLUCOSE_RANDOM_DEVICEID();
                        PTND_GLUCOSE_FASTING_DEVICEID = glucose_data.getPTND_GLUCOSE_FASTING_DEVICEID();
                        if (!PTND_RANDOMBLOODSUGAR.isEmpty()) {
                            str_data.set(0, PTND_RANDOMBLOODSUGAR);
                            ValueAdding(strFormId, str_data);
                            notifyDataSetChanged();
                        }
                    } else if (response.code() == 400) {
                        pDialog.dismiss();
                        Toast.makeText(context, "Bad Request", Toast.LENGTH_SHORT).show();
                    } else if (response.code() == 401) {
                        pDialog.dismiss();
                        Toast.makeText(context, "Unauthorized Error", Toast.LENGTH_SHORT).show();
                    } else if (response.code() == 500) {
                        pDialog.dismiss();
                        Toast.makeText(context, "Internal Server Error", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<Model_BloodSugar> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(context, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Cardio Test
     */
    private void CardioTest(final int position, final ViewHolder holder) {
        final ProgressDialog pDialog = new ProgressDialog(context);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = _getTestApi().create(ApiInterface.class);
        Call<Model_Diagnosis_Cardio_Test> call = api_service_new.GetCardioTest();
        call.enqueue(new Callback<Model_Diagnosis_Cardio_Test>() {
            @Override
            public void onResponse(Call<Model_Diagnosis_Cardio_Test> call, Response<Model_Diagnosis_Cardio_Test> response) {
                if (response.isSuccessful()) {
                    if (response.code() == 200) {
                        pDialog.dismiss();
                        holder.btn_initiate_test.setBackground(context.getResources().getDrawable(R.drawable.btn_initiate_test_shape));
                        LinearLayout.LayoutParams param_ = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT);
                        param_.weight = .75f;
                        param_.setMargins(0, 0, 10, 0);
                        holder.btn_initiate_test.setLayoutParams(param_);
                        holder.btn_initiate_test.setPadding(10, 10, 10, 10);

                        Model_Diagnosis_Cardio_Test.Cardio cardio_test = response.body().getCARDIO();
                        if (cardio_test != null) {
                            String totalcholesterol = cardio_test.getPTND_TOTALCHOLESTEROL();
                            String hdccholestrol = cardio_test.getPTND_HDLCHOLESTEROL();
                            String trigly = cardio_test.getPTND_TRIGLYCERIDES();
                            String ldlch = cardio_test.getPTND_LDLCHOLESTEROL();
                            String PTND_TOTCHOLESTEROLBYHDLRATIO = cardio_test.getPTND_TOTCHOLESTEROLBYHDLRATIO();
                            int trgly = Integer.parseInt(trigly);
                            int vldl = (trgly / 5);
                            if (!totalcholesterol.isEmpty() && !hdccholestrol.isEmpty() && !trigly.isEmpty() && !ldlch.isEmpty()
                                    && !PTND_TOTCHOLESTEROLBYHDLRATIO.isEmpty()) {

                                str_data.set(0, totalcholesterol);
                                str_data.set(1, hdccholestrol);
                                str_data.set(2, trigly);
                                str_data.set(3, ldlch);
                                str_data.set(4, PTND_TOTCHOLESTEROLBYHDLRATIO);
                                str_data.set(5, String.valueOf(vldl));

                                ValueAdding(strFormId, str_data);
                                notifyDataSetChanged();
                            }
                        }
                    } else if (response.code() == 400) {
                        pDialog.dismiss();
                    } else if (response.code() == 401) {
                        pDialog.dismiss();
                    } else if (response.code() == 500) {
                        pDialog.dismiss();
                        Toast.makeText(context, "Internal server error", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<Model_Diagnosis_Cardio_Test> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(context, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }

    /**
     * Spiro test
     */
    private void SpiroTest(final int position, final ViewHolder holder) {
        final ProgressDialog pDialog = new ProgressDialog(context);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = _getTestApi().create(ApiInterface.class);
        Call<Model_Spiro_Pre_Test> preTestCall = api_service_new.GetSpiro_Pre_Test();
        preTestCall.enqueue(new Callback<Model_Spiro_Pre_Test>() {
            @Override
            public void onResponse(Call<Model_Spiro_Pre_Test> call, Response<Model_Spiro_Pre_Test> response) {
                if (response.isSuccessful()) {
                    if (response.code() == 200) {
                        pDialog.dismiss();
                        holder.btn_initiate_test.setBackground(context.getResources().getDrawable(R.drawable.btn_initiate_test_shape));
                        LinearLayout.LayoutParams param_ = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT);
                        param_.weight = .75f;
                        param_.setMargins(0, 0, 10, 0);
                        holder.btn_initiate_test.setLayoutParams(param_);
                        holder.btn_initiate_test.setPadding(10, 10, 10, 10);

                        Model_Spiro_Pre_Test.SPIRO_PRE_Test pre_test = response.body().getSPIRO_PRE();
                        if (pre_test != null) {
                            String pre_fvc = pre_test.getPTND_PRE_FVC();
                            String pre_fev_5 = pre_test.getPTND_PRE_FEV_5();
                            String pre_fev_1 = pre_test.getPTND_PRE_FEV1();
                            String pre_fev_3 = pre_test.getPTND_PRE_FEV3();
                            String pre_fev6 = pre_test.getPTND_PRE_FEV6();
                            String pre_pefr = pre_test.getPTND_PRE_PFER();
                            String pre_fef_25 = pre_test.getPTND_PRE_FEF25_75();
                            String pre_fef_75 = pre_test.getPTND_PRE_FEF75_85();
                            String pre_fef_2 = pre_test.getPTND_PRE_FEF_2_1_2();
                            String pre_fef25 = pre_test.getPTND_PRE_FEF_25();
                            String pre_svc = pre_test.getPTND_PRE_SVC();
                            String pre_erv = pre_test.getPTND_PRE_ERV();
                            String pre_irv = pre_test.getPTND_PRE_IRV();
                            String pre_ve = pre_test.getPTND_PRE_VE();
                            String pre_rf = pre_test.getPTND_PRE_RF();
                            String pre_ti = pre_test.getPTND_PRE_TI();
                            String pre_te = pre_test.getPTND_PRE_TE();
                            String pre_vt = pre_test.getPTND_PRE_VT();
                            String pre_vt_ti = pre_test.getPTND_PRE_VT_TI();
                            String pre_ti_ttot = pre_test.getPTND_PRE_TI_TTOT();
                            String pre_ic = pre_test.getPTND_PRE_IC();
                            String pre_mvv = pre_test.getPTND_PRE_MVV();
                            String pre_mrf = pre_test.getPTND_PRE_MRF();
                            String pre_mvt = pre_test.getPTND_PRE_MVT();
                            String pre_te_ti = pre_test.getPTND_PRE_TE_TI();
                            String pre_tl1 = pre_test.getPTND_PRE_TI1();
                            String pre_te1 = pre_test.getPTND_PRE_TE1();
                            String pre_deviceId = pre_test.getPTND_SPIRO_PRE_DEVICEID();
                            str_data.set(0, pre_fvc);
                            str_data.set(1, pre_fev_5);
                            str_data.set(2, pre_fev_1);
                            str_data.set(3, pre_fev_3);
                            str_data.set(4, pre_fev6);
                            str_data.set(5, pre_pefr);
                            str_data.set(6, pre_fef_25);
                            str_data.set(7, pre_fef_75);
                            str_data.set(8, pre_fef_2);
                            str_data.set(9, pre_fef25);
                            str_data.set(10, pre_svc);
                            str_data.set(11, pre_erv);
                            str_data.set(12, pre_irv);
                            str_data.set(13, pre_ve);
                            str_data.set(14, pre_rf);
                            str_data.set(15, pre_ti);
                            str_data.set(16, pre_te);
                            str_data.set(17, pre_vt);
                            str_data.set(18, pre_vt_ti);
                            str_data.set(19, pre_ti_ttot);
                            str_data.set(20, pre_ic);
                            str_data.set(21, pre_mvv);
                            str_data.set(22, pre_mrf);
                            str_data.set(23, pre_mvt);
                            str_data.set(24, pre_te_ti);
                            str_data.set(25, pre_tl1);
                            str_data.set(26, pre_te1);
                            // str_data.set(27, pre_deviceId); // this id only send to server not user view

                            ValueAdding(strFormId, str_data);
                            notifyDataSetChanged();
                        }
                    } else if (response.code() == 400) {
                        pDialog.dismiss();
                    } else if (response.code() == 401) {
                        pDialog.dismiss();
                    } else if (response.code() == 500) {
                        pDialog.dismiss();
                        Toast.makeText(context, "Internal server error", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<Model_Spiro_Pre_Test> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(context, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /*
     * ECG Test
     */
    private void ECGTest(final ViewHolder holder) {
        final ProgressDialog pDialog = new ProgressDialog(context);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = _getTestApi().create(ApiInterface.class);
        Call<Model_Ecg_Test> ecgtest = api_service_new.GetECGTest();
        ecgtest.enqueue(new Callback<Model_Ecg_Test>() {
            @Override
            public void onResponse(Call<Model_Ecg_Test> call, Response<Model_Ecg_Test> response) {
                if (response.isSuccessful()) {
                    if (response.code() == 200) {
                        pDialog.dismiss();
                        holder.btn_initiate_test.setBackground(context.getResources().getDrawable(R.drawable.btn_initiate_test_shape));
                        LinearLayout.LayoutParams param_ = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT);
                        param_.weight = .75f;
                        param_.setMargins(0, 0, 10, 0);
                        holder.btn_initiate_test.setLayoutParams(param_);
                        holder.btn_initiate_test.setPadding(10, 10, 10, 10);

                        Model_Ecg_Test.ECG_Test ecg_test = response.body().getECG();
                        if (ecg_test != null) {
                            String qrs_wave = ecg_test.getPTND_QRS_WAVE();
                            String qt_rr = ecg_test.getPTND_QT_RR();
                            String qtc = ecg_test.getPTND_QTC();
                            String pq = ecg_test.getPTND_PQ();
                            String heart_rate = ecg_test.getPTND_HEARTRATE();
                            String anaysis_1 = ecg_test.getPTND_ANALYSIS1();
                            String t_wave = ecg_test.getPTND_T_WAVE();
                            String ptnd_p = ecg_test.getPTND_P();
                            String analysis_3 = ecg_test.getPTND_ANALYSIS3();
                            String analysis_2 = ecg_test.getPTND_ANALYSIS2();
                            String p_wave = ecg_test.getPTND_P_WAVE();
                            String ptnd_qrs = ecg_test.getPTND_QRS();
                            String ptnd_qt = ecg_test.getPTND_QT();
                            String ptnd_qt_qtc = ecg_test.getPTND_QT_QTC();

                            str_data.set(0, "");
                            str_data.set(1, "");
                            str_data.set(2, ptnd_qrs);
                            str_data.set(3, pq);
                            str_data.set(4, ptnd_qt);
                            str_data.set(5, qtc);
                            str_data.set(6, ptnd_qt_qtc);
                            str_data.set(7, qt_rr);
                            str_data.set(8, t_wave);
                            str_data.set(9, p_wave);
                            str_data.set(10, heart_rate);
                            str_data.set(11, qrs_wave);
                            str_data.set(12, ptnd_p); //heart_rate
                            str_data.set(13, anaysis_1);
                            str_data.set(14, analysis_2);
                            str_data.set(15, analysis_3);

                            ValueAdding(strFormId, str_data);
                            notifyDataSetChanged();
                        }
                    } else if (response.code() == 400) {
                        pDialog.dismiss();
                    } else if (response.code() == 401) {
                        pDialog.dismiss();
                    } else if (response.code() == 500) {
                        pDialog.dismiss();
                    }
                } else {
                    pDialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<Model_Ecg_Test> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(context, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }

    /**
     * Urine Test
     */
    private void UrineTest(final ViewHolder holder) {
        final ProgressDialog pDialog = new ProgressDialog(context);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = _getTestApi().create(ApiInterface.class);
        Call<Model_Urine_Test> urinetest = api_service_new.GetUrineTest();
        urinetest.enqueue(new Callback<Model_Urine_Test>() {
            @Override
            public void onResponse(Call<Model_Urine_Test> call, Response<Model_Urine_Test> response) {
                if (response.isSuccessful()) {
                    if (response.code() == 200) {
                        pDialog.dismiss();
                        holder.btn_initiate_test.setBackground(context.getResources().getDrawable(R.drawable.btn_initiate_test_shape));
                        LinearLayout.LayoutParams param_ = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT);
                        param_.weight = .75f;
                        param_.setMargins(0, 0, 10, 0);
                        holder.btn_initiate_test.setLayoutParams(param_);
                        holder.btn_initiate_test.setPadding(10, 10, 10, 10);

                        Model_Urine_Test.URINE_Test urine_test = response.body().getURINE();
                        if (urine_test != null) {
                            String ptnd_blood = urine_test.getPTND_BLOOD();
                            String ptnd_bilirubin = urine_test.getPTND_BILIRUBIN();
                            String ptnd_urobilinogen = urine_test.getPTND_UROBILINOGEN();
                            String ptnd_ketones = urine_test.getPTND_KETONES();
                            String ptnd_protein = urine_test.getPTND_PROTEIN();
                            String ptnd_nitrite = urine_test.getPTND_NITRITE();
                            String ptnd_urineglucose = urine_test.getPTND_URINEGLUCOSE();
                            String ptnd_ph_value = urine_test.getPTND_PH_VALUE();
                            String ptnd_density = urine_test.getPTND_DENSITY();
                            String ptnd_lencocytes = urine_test.getPTND_LENCOCYTES();
                            String ptnd_color = urine_test.getPTND_COLOR();
                            String clarity = urine_test.getPTND_CLARITY();
                            String ptnd_urine_deviceid = urine_test.getPTND_URINE_DEVICEID();

                            str_data.set(0, ptnd_urineglucose);
                            str_data.set(1, ptnd_ketones);
                            str_data.set(2, ptnd_protein);
                            str_data.set(3, ptnd_blood);
                            str_data.set(4, ptnd_lencocytes);
                            str_data.set(5, ptnd_nitrite);
                            str_data.set(6, ptnd_density);
                            str_data.set(7, ptnd_ph_value);
                            str_data.set(8, ptnd_bilirubin);
                            str_data.set(9, ptnd_urobilinogen);
                            str_data.set(10, ptnd_color);
                            str_data.set(11, clarity);
                            ValueAdding(strFormId, str_data);
                            notifyDataSetChanged();
                        }
                    } else if (response.code() == 400) {
                        pDialog.dismiss();
                    } else if (response.code() == 401) {
                        pDialog.dismiss();
                    } else if (response.code() == 500) {
                        pDialog.dismiss();
                    }
                } else {
                    pDialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<Model_Urine_Test> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(context, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }

    private void ValueAdding(String str_formId, ArrayList<String> str_data) {
        ArrayList<Model_GetDiagnosisParameter.FormDdata.Fields> obj = new ArrayList<>();
        for (int index = 0; index < arrayListField.size(); index++) {
            Model_GetDiagnosisParameter.FormDdata.Fields fields = new Model_GetDiagnosisParameter.FormDdata.Fields();
            fields.setPARAMETER(arrayListField.get(index).getPARAMETER());
            if (arrayListField.get(index).getUNIT() == null) {
                fields.setUNIT("");
            } else {
                fields.setUNIT(arrayListField.get(index).getUNIT());
            }
            // fields.setUNIT(arrayListField.get(index).getUNIT());
            fields.setIS_REQUIRED(arrayListField.get(index).getIS_REQUIRED());
            fields.setFIELD_TYPE(arrayListField.get(index).getFIELD_TYPE());
            fields.setPARAMETER_ID(arrayListField.get(index).getPARAMETER_ID());
            if (arrayListField.get(index).getUNIT_ID() == null) {
                fields.setUNIT_ID("");
            } else {
                fields.setUNIT_ID(arrayListField.get(index).getUNIT_ID());
            }
            fields.setVITALZ_FETCH_KEY(arrayListField.get(index).getVITALZ_FETCH_KEY());
            fields.setStr_edt(str_data.get(index));
            obj.add(fields);
        }
        ArrayList<Model_GetDiagnosisParameter.FormDdata> form_Title = new ArrayList<>();
        for (int i = 0; i < Constant.form_Title.size(); i++) {
            Model_GetDiagnosisParameter.FormDdata formDdata = Constant.form_Title.get(i);
            if (pos == i) {
                formDdata.setFIELDS(obj);
                form_Title.add(formDdata);
            } else {
                form_Title.add(formDdata);
            }
        }
        Constant.form_Title.clear();
        Constant.form_Title.addAll(form_Title);
    }

    public interface AddPhoto {
        void onAddImage(ImageView imageView);
    }

}
