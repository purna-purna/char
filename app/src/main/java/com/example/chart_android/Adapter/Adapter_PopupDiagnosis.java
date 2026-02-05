package com.example.chart_android.Adapter;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.Editable;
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
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chart_android.Activity.Activity_EachTestQRCode;
import com.example.chart_android.Models.EditModel;
import com.example.chart_android.Models.Field_Data_New;
import com.example.chart_android.Models.Form_Data_New;
import com.example.chart_android.Models.Model_BloodSugar;
import com.example.chart_android.Models.Model_BptestResult;
import com.example.chart_android.Models.Model_Diagnosis_Cardio_Test;
import com.example.chart_android.Models.Model_Diagnosis_JoinInfo;
import com.example.chart_android.Models.Model_Diagnosis_Post;
import com.example.chart_android.Models.Model_Ecg_Test;
import com.example.chart_android.Models.Model_GetDiagnosisParameter;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_Spiro_Pre_Test;
import com.example.chart_android.Models.Model_Urine_Test;
import com.example.chart_android.Models.Model_VitalZDevice;
import com.example.chart_android.Models.Model_VitalZDeviceGetInfo;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiClient;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.Constant;
import com.google.gson.Gson;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

import static com.example.chart_android.Utils.Constant.childIcon;
import static com.example.chart_android.Utils.Constant.form_data_new;

public class Adapter_PopupDiagnosis extends RecyclerView.Adapter<Adapter_PopupDiagnosis.MyViewHolder> {
    private Context context;
    private ArrayList<Model_GetDiagnosisParameter.FormDdata.Fields> arrayListField;
    private TextView txt_initiateTest, txt_fetch_test, txt_submit_test;
    private Model_GetDiagnosisParameter.BasicData basicData;
    public static ArrayList<EditModel> editModelArrayList = new ArrayList<>();
    private ArrayList<Model_GetDiagnosisParameter.FormDdata> formdata;
    private ApiInterface api_service_new;
    private Model_VitalZDeviceGetInfo.Data model_vitalZDeviceGetInfo;
    String patientId;
    int pos = 0;

    ArrayList<Field_Data_New> array_field_data = new ArrayList<>();
    private OnItemClickListener listener;

    public ArrayList<String> str_data = new ArrayList<>();

    private String VitalZKey, PTND_SYSTOLIC, PTND_DIASTOLIC, PTND_HEARTRATE, PTND_BP_DEVICEID,
            PTND_RANDOMBLOODSUGAR, PTND_GLUCOSE_RANDOM_DEVICEID, PTND_GLUCOSE_FASTING_DEVICEID;

    Field_Data_New field_data_new = new Field_Data_New();

    String str_formId;

    public Adapter_PopupDiagnosis(Context context, ArrayList<Model_GetDiagnosisParameter.FormDdata.Fields> arrayListField,
                                  TextView txt_initiateTest, TextView txt_fetch_test, TextView txt_submit_test,
                                  Model_GetDiagnosisParameter.BasicData basicData, String patientId,
                                  ArrayList<Model_GetDiagnosisParameter.FormDdata> formdatam, int pos, String VitalZKey,
                                  String formId,
                                  OnItemClickListener listener) {
        this.context = context;
        this.arrayListField = arrayListField;
        this.txt_initiateTest = txt_initiateTest;
        this.txt_fetch_test = txt_fetch_test;
        this.txt_submit_test = txt_submit_test;
        this.basicData = basicData;
        this.patientId = patientId;
        this.formdata = formdata;
        this.pos = pos;
        this.listener = listener;
        this.VitalZKey = VitalZKey;
        this.str_formId = formId;
        Form_Data_New obj = new Form_Data_New();
        ArrayList<Field_Data_New> ldata = new ArrayList<>();
        obj.setForm_id(str_formId);
        boolean isFalg = false;
        for (int s = 0; s < Constant.array_form.size(); s++) {
            if (Constant.array_form.get(s).getForm_id() == str_formId) {
                isFalg = true;
            }
        }

        for (int i = 0; i < arrayListField.size(); i++) {
            str_data.add("");
            if (!isFalg) {
                Field_Data_New mdata = new Field_Data_New();
                mdata.setValue("");
                mdata.setUnit_id(String.valueOf(arrayListField.get(i).getUNIT_ID()));
                mdata.setParameter_id(String.valueOf(arrayListField.get(i).getPARAMETER_ID()));
                ldata.add(mdata);
            }

        }
        if (!isFalg) {
            obj.setField_data(ldata);
            Constant.array_form.add(obj);
        }

    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_diagnosis_popup, parent, false);
        MyViewHolder vh = new MyViewHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder holder, final int position) {
        form_data_new.setForm_id(String.valueOf(0)); //static

        if (arrayListField != null) {
            if (arrayListField.get(position).getUNIT() != null) {
                holder.txt_blood_systolic.setText("" + arrayListField.get(position).getPARAMETER() + "(" + arrayListField.get(position).getUNIT() + ")");
            } else {
                holder.txt_blood_systolic.setText("" + arrayListField.get(position).getPARAMETER());
            }
        }

        holder.edt_blood_systolic.setText("" + str_data.get(position));

        txt_initiateTest.setVisibility(View.VISIBLE);
        //txt_submit_test.setVisibility(View.VISIBLE);

        if (basicData.getDIAGNOSIS_SUB_DIVISION_NAME() != null) {
            if (basicData.getDIAGNOSIS_SUB_DIVISION_NAME().equalsIgnoreCase("Bio Chemical")) {
                txt_initiateTest.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String str_value = holder.edt_blood_systolic.getText().toString();
                        if (str_value != null) {
                            Gson gson = new Gson();
                            String str_value_ = gson.toJson(editModelArrayList);
                            //Toast.makeText(context, "Success_initTest", Toast.LENGTH_SHORT).show();
                            Model_LoginUserDetails userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(context);
                            Model_VitalZDevice model_vitalZDevice = new Model_VitalZDevice("CHW201903VTLZ02");
                            VitalZDeviceSuccessAlert(model_vitalZDeviceGetInfo); // showing
                            //     VitalZDeviceConnect(userDetails.getToken(), model_vitalZDevice);
                            Intent intent = new Intent(context, Activity_EachTestQRCode.class);
                            context.startActivity(intent);
                        } else {
                            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

            } else {
                // txt_initiateTest.setVisibility(View.GONE);
                txt_initiateTest.setBackground(context.getResources().getDrawable(R.drawable.btn_initiate_test_shape));
                LinearLayout.LayoutParams param = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT);
                param.weight = .75f;
                param.setMargins(0, 0, 10, 0);
                txt_initiateTest.setLayoutParams(param);
                txt_initiateTest.setPadding(10, 10, 10, 10);
            }
        }

        txt_submit_test.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String str_value = holder.edt_blood_systolic.getText().toString();
                if (str_value != null) {
                    Gson gson = new Gson();
                    String str_value_ = gson.toJson(editModelArrayList);
                    Log.i("Done :", str_value_);

                    Model_LoginUserDetails userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(context);

                    if (patientId != null && formdata != null) {
                        String fromId = String.valueOf(formdata.get(0).getFORM_ID());
                        String parameterId = String.valueOf(arrayListField.get(position).getPARAMETER_ID());
                        String UnitId = String.valueOf(arrayListField.get(position).getUNIT_ID());
                        String Value = str_value;
                        // SendDiagnosisDetailsToServer(userDetails.getToken(), patientId, fromId, parameterId, UnitId, Value);
                    }

                } else {
                    Toast.makeText(context, "Please fill the all fields", Toast.LENGTH_SHORT).show();
                }
            }
        });

        txt_fetch_test.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (VitalZKey != null) {
                    if (VitalZKey.equalsIgnoreCase("healthe/bp")) {
                        TestHardWareMachineFetchResult(VitalZKey, holder.edt_blood_systolic, position);
                    } else if (VitalZKey.equalsIgnoreCase("healthe/glucose")) {
                        Log.i("Issue :", String.valueOf(position));
                        TestBloodSugarTest(VitalZKey, holder.edt_blood_systolic, position);
                    } else if (VitalZKey.equals("healthe/cardio")) {
                        GetCardioTest(VitalZKey, holder.edt_blood_systolic, position);
                    } else if (VitalZKey.equals("healthe/spiro_pre")) {
                        GetSpiro_Test(VitalZKey, holder.edt_blood_systolic, position);
                    } else if (VitalZKey.equals("healthe/ecg")) {
                        GetECGTest();
                    } else if (VitalZKey.equals("healthe/urine")) {
                        GetUrineTest();
                    }
                }
            }
        });

        holder.edt_blood_systolic.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {
                    field_data_new.setValue(holder.edt_blood_systolic.getText().toString());
                    field_data_new.setParameter_id(String.valueOf(arrayListField.get(position).getPARAMETER_ID()));
                    field_data_new.setUnit_id(String.valueOf(arrayListField.get(position).getUNIT_ID()));
                    // Constant.valueList.add(position, holder.edt_blood_systolic.getText().toString());
                    array_field_data.add(field_data_new);
                    //Log.i("Edt :", Constant.valueList.get(position));
                    form_data_new.setField_data(array_field_data);

                    str_data.set(position, holder.edt_blood_systolic.getText().toString());

                    ValueAdding(str_formId, str_data);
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

    public class MyViewHolder extends RecyclerView.ViewHolder {
        private ImageView image_circle, img_close;
        private TextView txt_blood_heading, txt_blood_systolic;
        private EditText edt_blood_systolic;

        public MyViewHolder(@NonNull View promptsView) {
            super(promptsView);
            image_circle = promptsView.findViewById(R.id.image_circle);
            img_close = promptsView.findViewById(R.id.img_close);
            txt_blood_systolic = promptsView.findViewById(R.id.txt_blood_systolic);
            edt_blood_systolic = promptsView.findViewById(R.id.edt_blood_systolic);

        }
    }

    private void VitalZDeviceConnect(String token, Model_VitalZDevice vitalZId) {
        final ProgressDialog pDialog = new ProgressDialog(context);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_VitalZDeviceGetInfo> call = api_service_new.ConnectVitalZDevice("Bearer " + token, vitalZId);
        call.enqueue(new Callback<Model_VitalZDeviceGetInfo>() {
            @Override
            public void onResponse(Call<Model_VitalZDeviceGetInfo> call, Response<Model_VitalZDeviceGetInfo> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        pDialog.dismiss();
                        model_vitalZDeviceGetInfo = response.body().getData();
                        VitalZDeviceSuccessAlert(model_vitalZDeviceGetInfo); // showing
                    } else if (status == 400) {
                        pDialog.dismiss();
                    } else if (status == 401) {
                        pDialog.dismiss();
                    }
                } else {
                    pDialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<Model_VitalZDeviceGetInfo> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(context, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }

    private void VitalZDeviceSuccessAlert(Model_VitalZDeviceGetInfo.Data model_vitalZDeviceGetInfo) {
        LayoutInflater li = LayoutInflater.from(context);
        View promptsView = li.inflate(R.layout.layout_vitalz_device_alert, null);
        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
        alertDialogBuilder.setView(promptsView);
        final AlertDialog alertDialog = alertDialogBuilder.create();
        alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.WHITE));

        ImageView img_close = promptsView.findViewById(R.id.img_close);
        TextView tv_heading_text_new = promptsView.findViewById(R.id.tv_heading_text_new);
        tv_heading_text_new.setText("Alert Message Card");
        TextView txt_batchno = promptsView.findViewById(R.id.txt_batchno);
        TextView txt_batch_no = promptsView.findViewById(R.id.txt_batch_no);
        TextView txt_lotno = promptsView.findViewById(R.id.txt_lotno);
        TextView txt_lot_no = promptsView.findViewById(R.id.txt_lot_no);
        TextView txt_expirydate = promptsView.findViewById(R.id.txt_expirydate);
        TextView txt_expiry_date = promptsView.findViewById(R.id.txt_expiry_date);

        if (model_vitalZDeviceGetInfo != null) {
            txt_batchno.setText("Batch No :");
            txt_batch_no.setText("");
            txt_lotno.setText("Lot No :");
            txt_lot_no.setText("");
            txt_expirydate.setText("Expiry Date : ");
            txt_expiry_date.setText("");
        }

        img_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();
            }
        });

    }

    Retrofit _getTestApi() {
        Model_VitalZDeviceGetInfo.Data device = SharedPreferenceFactory.getSharedPreference().getVitalZDevice(context);
        return ApiClient.getTestApi("http://" + device.getIP_ADDRESS() + ":" + device.getPORT());
    }

    private void TestHardWareMachineFetchResult(String vitalZKey, final EditText editText, final int position) {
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
                        Model_BptestResult.BPTest bp = response.body().getBP();
                        PTND_SYSTOLIC = bp.getPTND_SYSTOLIC();
                        PTND_DIASTOLIC = bp.getPTND_DIASTOLIC();
                        PTND_HEARTRATE = bp.getPTND_HEARTRATE();
                        PTND_BP_DEVICEID = bp.getPTND_BP_DEVICEID();
                        if (!PTND_SYSTOLIC.isEmpty()) {
                            field_data_new.setValue(PTND_SYSTOLIC);
                            field_data_new.setParameter_id(String.valueOf(arrayListField.get(position).getPARAMETER_ID()));
                            field_data_new.setUnit_id(String.valueOf(arrayListField.get(position).getUNIT_ID()));
                            array_field_data.add(field_data_new);
                            form_data_new.setField_data(array_field_data);
                            str_data.set(0, PTND_SYSTOLIC);
                            str_data.set(1, PTND_DIASTOLIC);
                            ValueAdding(str_formId, str_data);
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

    private void TestBloodSugarTest(String key, final EditText editText, final int position) {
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
                        Model_BloodSugar.GLUCOSE_Data glucose_data = response.body().getGLUCOSE();
                        PTND_RANDOMBLOODSUGAR = glucose_data.getPTND_RANDOMBLOODSUGAR();
                        PTND_GLUCOSE_RANDOM_DEVICEID = glucose_data.getPTND_GLUCOSE_RANDOM_DEVICEID();
                        PTND_GLUCOSE_FASTING_DEVICEID = glucose_data.getPTND_GLUCOSE_FASTING_DEVICEID();
                        if (!PTND_RANDOMBLOODSUGAR.isEmpty()) {
                            field_data_new.setValue(PTND_RANDOMBLOODSUGAR);
                            field_data_new.setParameter_id(String.valueOf(arrayListField.get(position).getPARAMETER_ID()));
                            field_data_new.setUnit_id(String.valueOf(arrayListField.get(position).getUNIT_ID()));
                            array_field_data.add(field_data_new);
                            form_data_new.setField_data(array_field_data);
                            str_data.set(0, PTND_RANDOMBLOODSUGAR);
                            ValueAdding(str_formId, str_data);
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

    private void GetCardioTest(String key, final EditText editText, final int position) {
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
                        Model_Diagnosis_Cardio_Test.Cardio cardio_test = response.body().getCARDIO();
                        String totalcholesterol = cardio_test.getPTND_TOTALCHOLESTEROL();
                        String hdccholestrol = cardio_test.getPTND_HDLCHOLESTEROL();
                        String trigly = cardio_test.getPTND_TRIGLYCERIDES();
                        String ldlch = cardio_test.getPTND_LDLCHOLESTEROL();
                        String PTND_TOTCHOLESTEROLBYHDLRATIO = cardio_test.getPTND_TOTCHOLESTEROLBYHDLRATIO();
                        int trgly = Integer.parseInt(trigly);
                        int vldl = (trgly / 5);
                        if (cardio_test != null) {
                            if (!totalcholesterol.isEmpty() && !hdccholestrol.isEmpty() && !trigly.isEmpty() && !ldlch.isEmpty()
                                    && !PTND_TOTCHOLESTEROLBYHDLRATIO.isEmpty()) {
                                str_data.set(0, totalcholesterol);
                                str_data.set(1, hdccholestrol);
                                str_data.set(2, trigly);
                                str_data.set(3, ldlch);
                                str_data.set(4, PTND_TOTCHOLESTEROLBYHDLRATIO);
                                str_data.set(5, String.valueOf(vldl));
                                ValueAdding(str_formId, str_data);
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

    private void GetSpiro_Test(String key, EditText editText, final int position) {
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
                            field_data_new.setValue(str_data.toString());
                            field_data_new.setParameter_id(String.valueOf(arrayListField.get(position).getPARAMETER_ID()));
                            field_data_new.setUnit_id(String.valueOf(arrayListField.get(position).getUNIT_ID()));
                            array_field_data.add(field_data_new);
                            form_data_new.setField_data(array_field_data);
                            ValueAdding(str_formId, str_data);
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

    private void GetECGTest() {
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
                            str_data.set(2, ptnd_p);
                            str_data.set(3, ptnd_qrs);
                            str_data.set(4, pq);
                            str_data.set(5, ptnd_qt);
                            str_data.set(6, qtc);
                            str_data.set(7, ptnd_qt_qtc);
                            str_data.set(8, p_wave);
                            str_data.set(9, qt_rr);
                            str_data.set(10, t_wave);
                            str_data.set(11, qrs_wave);
                            str_data.set(12, heart_rate);
                            str_data.set(13, anaysis_1);
                            str_data.set(14, analysis_2);
                            str_data.set(15, analysis_3);
                            ValueAdding(str_formId, str_data);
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

    private void GetUrineTest() {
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
                            ValueAdding(str_formId, str_data);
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

    public interface OnItemClickListener {
        void onItemClick(Form_Data_New form_data_new);
    }

    private void ValueAdding(String str_formId, ArrayList<String> str_data) {
        ArrayList<Field_Data_New> ldata = new ArrayList<>();
        for (int index = 0; index < Constant.array_form.size(); index++) {
            if (str_formId == Constant.array_form.get(index).getForm_id()) {
                for (int i = 0; i < Constant.array_form.get(index).getField_data().size(); i++) {
                    Field_Data_New obj = new Field_Data_New();
                    obj.setValue(str_data.get(i));
                    obj.setParameter_id(Constant.array_form.get(index).getField_data().get(i).getParameter_id());
                    if (Constant.array_form.get(index).getField_data().get(i).getUnit_id().equals("0")) {
                        obj.setUnit_id("");
                    } else {
                        obj.setUnit_id(Constant.array_form.get(index).getField_data().get(i).getUnit_id());
                    }
                    ldata.add(obj);
                }
                Form_Data_New obj1 = new Form_Data_New();
                obj1.setField_data(ldata);
                obj1.setForm_id(str_formId);
                Constant.array_form.set(index, obj1);
            }
        }

    }

}
