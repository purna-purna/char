package com.example.chart_android.Adapter;

import android.content.Context;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chart_android.Models.Model_Patient_EnrollPost;
import com.example.chart_android.Models.Model_Patient_Questionaries;
import com.example.chart_android.Models.Model_Question_Answer;
import com.example.chart_android.Models.Model_Question_YesData;
import com.example.chart_android.R;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.Constant;

import java.util.ArrayList;

public class Adapter_Questionnarie_Yes extends RecyclerView.Adapter<Adapter_Questionnarie_Yes.ViewHolder> {

    private Context context;
    private ArrayList<Model_Question_YesData> model_question_yesData;

    private AddQuestionYes addQuestionYes;

    public void setAddQuestionYes(AddQuestionYes addQuestionYes) {
        this.addQuestionYes = addQuestionYes;
    }

    private ArrayList<String> strId = new ArrayList<>();
    private ArrayList<String> strAnswer = new ArrayList<>();

    public Adapter_Questionnarie_Yes(Context context, ArrayList<Model_Question_YesData> model_question_yesData) {
        this.context = context;
        this.model_question_yesData = model_question_yesData;
        for (int i = 0; i < model_question_yesData.size(); i++) {
            if (model_question_yesData.get(i).getStrId() != null) {
                strId.add(model_question_yesData.get(i).getStrId());
                strAnswer.add(model_question_yesData.get(i).getStrAnswer());
            } else {
                strId.add("");
                strAnswer.add("");
            }
        }

    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_questionnarie_yes, parent, false);
        ViewHolder vh = new ViewHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder holder, final int position) {
        holder.txt_question_yes.setText("" + model_question_yesData.get(position).getQUESTION());

        if (model_question_yesData.get(position).getINPUT_TYPE().equalsIgnoreCase("date")) {
            holder.edt_childview.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_CLASS_TEXT);
        } else if (model_question_yesData.get(position).getINPUT_TYPE().equalsIgnoreCase("textarea")) {
            holder.edt_childview.setInputType(InputType.TYPE_CLASS_TEXT);
        } else if (model_question_yesData.get(position).getINPUT_TYPE().equalsIgnoreCase("boolean")) {
            holder.edt_childview.setInputType(InputType.TYPE_CLASS_TEXT);
        }

        holder.edt_childview.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {
                    strAnswer.set(position, holder.edt_childview.getText().toString());
                    strId.set(position, String.valueOf(model_question_yesData.get(position).getID()));
                    AddQuestionEntiredValue(strAnswer,strId);
                }

            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

    }

    @Override
    public int getItemCount() {
        return model_question_yesData.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private TextView txt_question_yes;
        private EditText edt_childview;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txt_question_yes = itemView.findViewById(R.id.txt_question_yes);
            edt_childview = itemView.findViewById(R.id.edt_childview);
        }
    }

    private void AddQuestionEntiredValue(ArrayList<String> strAnswer, ArrayList<String> strId) {
        Model_Patient_Questionaries model_patient_questionaries = new Model_Patient_Questionaries();
        Model_Patient_EnrollPost.Patient_Data patient_data = SharedPreferenceFactory.getSharedPreference().GetPatientEnrollDetails(context);
        model_patient_questionaries.setPatient_id(patient_data.getPatient_id());
        ArrayList<Model_Question_Answer> list = new ArrayList();
        for (int i=0;i<strAnswer.size();i++){
            Model_Question_Answer obj=new Model_Question_Answer();
            if(strId.get(i) !=null && !strId.get(i).isEmpty()){
                obj.setQuestion_id(Integer.parseInt(strId.get(i)));
            }else {
                obj.setQuestion_id(0);
            }
            obj.setAnswer(strAnswer.get(i));
            list.add(obj);
        }
        model_patient_questionaries.setModel_question_answers(list);

        addQuestionYes.AddQuestionYesList(model_patient_questionaries);
    }

    public interface AddQuestionYes {
        void AddQuestionYesList(Model_Patient_Questionaries model_patient_questionaries);
    }

}
