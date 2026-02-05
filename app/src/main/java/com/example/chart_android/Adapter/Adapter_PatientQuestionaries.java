package com.example.chart_android.Adapter;

import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chart_android.Fragment.Fragment_Patient_Diagnosis;
import com.example.chart_android.Models.Model_CommonResponse;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_Patient_EnrollPost;
import com.example.chart_android.Models.Model_Patient_Questionaries;
import com.example.chart_android.Models.Model_Question_Answer;
import com.example.chart_android.Models.Model_Question_NoData;
import com.example.chart_android.Models.Model_Question_YesData;
import com.example.chart_android.Models.Model_Questionnarie_Data;
import com.example.chart_android.Models.Model_program_questionaries;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiClient;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.Constant;
import com.example.chart_android.Utils.NetworkUtils;
import com.google.gson.Gson;
import com.mannan.translateapi.Language;
import com.mannan.translateapi.TranslateAPI;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Adapter_PatientQuestionaries extends RecyclerView.Adapter<Adapter_PatientQuestionaries.MyViewHolder> {
    private Context context;
    private ArrayList<Model_Questionnarie_Data> programList;
    private ArrayList<Model_Question_YesData> model_question_yesData;
    private ArrayList<Model_Question_NoData> model_question_noData;
    private ApiInterface api_service_new;
    private Button btn_reset, btn_save;
    private ArrayList<Model_Question_Answer> model_question_answers = new ArrayList<Model_Question_Answer>();
    private String isYesOrNo = "";
    private int id;

    Model_Patient_Questionaries model_patient_questionaries = new Model_Patient_Questionaries();
    Model_Patient_Questionaries model_test = new Model_Patient_Questionaries();

    // test
    ArrayList<String> strAnswer = new ArrayList<>();
    ArrayList<String> strId = new ArrayList<>();
    Model_Question_Answer obj=new Model_Question_Answer();

    public Adapter_PatientQuestionaries(Context context, ArrayList<Model_Questionnarie_Data> programList,
                                        Button btn_reset, Button btn_save) {
        this.context = context;
        this.programList = programList;
        this.btn_reset = btn_reset;
        this.btn_save = btn_save;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_questionaries, parent, false);
        MyViewHolder vh = new MyViewHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder holder, final int position) {

        if (programList != null) {
            if ("null".equalsIgnoreCase(programList.get(position).getQUESTION_NEXT_YES()) ||
                    "null".equalsIgnoreCase(programList.get(position).getQUESTION_NEXT_NO())) {
                // holder.edt_childview.setVisibility(View.GONE);
                holder.card_view.setVisibility(View.GONE);
            } else {
                holder.card_view.setVisibility(View.VISIBLE);
                holder.txt_questionaries.setText("" + programList.get(position).getQUESTION());
            }
        }

        holder.togglebutton_on_off.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {

                //  ArrayList<Model_Question_Answer> list = new ArrayList();
                Model_Patient_EnrollPost.Patient_Data patient_data = SharedPreferenceFactory.getSharedPreference().GetPatientEnrollDetails(context);
                if (isChecked) {
                    Log.i("Inside :", "Questionnaire_Yes");
                    holder.recy_edt_question_no.setVisibility(View.GONE);
                    holder.recy_edt_question_yes.setHasFixedSize(true);
                    holder.recy_edt_question_yes.setLayoutManager(new LinearLayoutManager(context));
                    holder.recy_edt_question_yes.setVisibility(View.VISIBLE);

                    model_question_yesData = programList.get(position).getQUESTION_NEXT_YES_DATA();
                    if (!model_question_yesData.isEmpty()) {
                        Adapter_Questionnarie_Yes adapter_questionnarie_yes = new Adapter_Questionnarie_Yes(context, model_question_yesData);
                        holder.recy_edt_question_yes.setAdapter(adapter_questionnarie_yes);
                        adapter_questionnarie_yes.setAddQuestionYes(new Adapter_Questionnarie_Yes.AddQuestionYes() {
                            @Override
                            public void AddQuestionYesList(Model_Patient_Questionaries model_question_yesData) {
                                // with child question array add
                                isYesOrNo = "Yes";
                                model_patient_questionaries = model_question_yesData;
                            }
                        });
                        // without child array question add
                        isYesOrNo = "Yes";
                    } else {
                        Log.i("Inside :", "Questionnaire_YesButNot");
                        isYesOrNo = "Yes";
                        model_patient_questionaries.setPatient_id(patient_data.getPatient_id());
                        obj.setAnswer(isYesOrNo);
                        obj.setQuestion_id(programList.get(position).getID());
                        model_question_answers.add(obj);
                        model_patient_questionaries.setModel_question_answers(model_question_answers);
                      //  Constant.questionAnswers.add(obj);
                    }
                } else {
                    holder.recy_edt_question_yes.setVisibility(View.GONE);
                    holder.recy_edt_question_no.setHasFixedSize(true);
                    holder.recy_edt_question_no.setLayoutManager(new LinearLayoutManager(context));
                    holder.recy_edt_question_no.setVisibility(View.VISIBLE);
                    Log.i("Inside :", "Questionnaire_No");
                    model_question_noData = programList.get(position).getQUESTION_NEXT_NO_DATA();
                    // Model_Patient_Questionaries questionaries_no = new Model_Patient_Questionaries();

                    if (!model_question_noData.isEmpty()) {
                        Adapter_Qusetionnarie_No adapter_qusetionnarie_no = new Adapter_Qusetionnarie_No(context,
                                model_question_noData);
                        holder.recy_edt_question_no.setAdapter(adapter_qusetionnarie_no);
                        isYesOrNo = "No";
                        adapter_qusetionnarie_no.setAddQuestionNo(new Adapter_Qusetionnarie_No.AddQuestionNo() {
                            @Override
                            public void AddQuestionNoList(Model_Patient_Questionaries mode_question_no) {
                                model_patient_questionaries = mode_question_no;
                            }
                        });
                    } else {
                        Log.i("Inside :", "Questionnaire_ButNo");
                        isYesOrNo = "No";
                        model_patient_questionaries.setPatient_id(patient_data.getPatient_id());
                        obj.setAnswer(isYesOrNo);
                        obj.setQuestion_id(programList.get(position).getID());
                        model_question_answers.add(obj);
                        model_patient_questionaries.setModel_question_answers(model_question_answers);
                       // Constant.questionAnswers.add(obj);
                    }

                }

                Log.i("After_Condition :", "After_Condition");
            }
        });

        if (!NetworkUtils.isNetworkAvailable(context)) {
            btn_save.setText("Save");
            btn_reset.setText("Reset");
        } else {
            TranslateQuestinnarie();
        }

        btn_save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Model_LoginUserDetails userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(context);
                Model_Patient_EnrollPost.Patient_Data patient_data = SharedPreferenceFactory.getSharedPreference().GetPatientEnrollDetails(context);

               // model_patient_questionaries.setPatient_id(patient_data.getPatient_id());
               // model_patient_questionaries.setModel_question_answers(Constant.questionAnswers);
                if (userDetails.getToken() != null && model_patient_questionaries != null) {
                    Gson gson = new Gson();
                    String str = gson.toJson(model_patient_questionaries, Model_Patient_Questionaries.class);
                    Log.i("Questionaries :", str);
                    SendPatientSelectedQuestionaries(userDetails.getToken(), model_patient_questionaries);
                } else {
                    Toast.makeText(context, "Please select any one question to continue", Toast.LENGTH_SHORT).show();
                }
                /* }*/

            }
        });

        btn_reset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                model_patient_questionaries = new Model_Patient_Questionaries();
                model_question_answers = new ArrayList<>();
            }
        });

    }

    @Override
    public int getItemCount() {
        return programList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        private TextView txt_questionaries;
        private CardView card_view;
        private ToggleButton togglebutton_on_off;
        //private EditText edt_childview;
        private RecyclerView recy_edt_question_yes, recy_edt_question_no;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            txt_questionaries = itemView.findViewById(R.id.txt_questionaries);
            card_view = itemView.findViewById(R.id.card_view);
            togglebutton_on_off = itemView.findViewById(R.id.togglebutton_on_off);
            //edt_childview = itemView.findViewById(R.id.edt_childview);
            recy_edt_question_yes = itemView.findViewById(R.id.recy_edt_question_yes);
            recy_edt_question_no = itemView.findViewById(R.id.recy_edt_question_no);
        }

    }

    private void SendPatientSelectedQuestionaries(String token,
                                                  Model_Patient_Questionaries model_patient_questionaries) {
        if(model_patient_questionaries.question_answer==null || model_patient_questionaries.question_answer.isEmpty()) {
            //Skipping
            FragmentManager fm = ((AppCompatActivity) context).getSupportFragmentManager();
            FragmentTransaction ft = fm.beginTransaction();
            ft.replace(R.id.contain, new Fragment_Patient_Diagnosis(), "Patient Diagnosis").commit();
            return;
        }

        final ProgressDialog pDialog = new ProgressDialog(context);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_CommonResponse> call = api_service_new.SendPatientQuestionaries("Bearer " + token, model_patient_questionaries);
        call.enqueue(new Callback<Model_CommonResponse>() {
            @Override
            public void onResponse(Call<Model_CommonResponse> call, Response<Model_CommonResponse> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    String msg = response.body().getMessage();
                    if (status == 200) {
                        pDialog.dismiss();
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                        FragmentManager fm = ((AppCompatActivity) context).getSupportFragmentManager();
                        FragmentTransaction ft = fm.beginTransaction();
                        ft.replace(R.id.contain, new Fragment_Patient_Diagnosis(), "Patient Diagnosis").commit();
                    } else if (status == 400) {
                        pDialog.dismiss();
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                    } else if (status == 401) {
                        pDialog.dismiss();
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                    } else if (status == 409) {
                        pDialog.dismiss();
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                    } else if (status == 500) {
                        pDialog.dismiss();
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                    if (response.code() == 409) {
                        Toast.makeText(context, "Questionnaire Already Added for the Patient", Toast.LENGTH_SHORT).show();
                        FragmentManager fm = ((AppCompatActivity) context).getSupportFragmentManager();
                        FragmentTransaction ft = fm.beginTransaction();
                        ft.replace(R.id.contain, new Fragment_Patient_Diagnosis(), "Patient Diagnosis").commit();
                    }
                }
            }

            @Override
            public void onFailure(Call<Model_CommonResponse> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(context, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // language translator
    private void TranslateQuestinnarie() {
        TranslateAPI translateAPI = new TranslateAPI(Language.AUTO_DETECT, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(context),
                "Reset, Save");

        translateAPI.setTranslateListener(new TranslateAPI.TranslateListener() {
            @Override
            public void onSuccess(String translatedText) {
                Log.i("QuestionnarieTrans :", translatedText);

                String strSplit[] = translatedText.split("[\\、,.]");
                btn_reset.setText(strSplit[0]);
                btn_save.setText(strSplit[1]);
            }

            @Override
            public void onFailure(String ErrorText) {

            }
        });
    }
}
