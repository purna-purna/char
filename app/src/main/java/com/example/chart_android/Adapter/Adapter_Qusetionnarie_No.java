package com.example.chart_android.Adapter;

import android.content.Context;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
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
import com.example.chart_android.Models.Model_Question_NoData;
import com.example.chart_android.R;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.Constant;

import java.util.ArrayList;

public class Adapter_Qusetionnarie_No extends RecyclerView.Adapter<Adapter_Qusetionnarie_No.ViewHolder> {
    private Context context;
    private ArrayList<Model_Question_NoData> model_question_noData;

    private ArrayList<String> strId = new ArrayList<>();
    private ArrayList<String> strAnswer = new ArrayList<>();

    private AddQuestionNo addQuestionNo;

    public void setAddQuestionNo(AddQuestionNo addQuestionNo) {
        this.addQuestionNo = addQuestionNo;
    }

    public Adapter_Qusetionnarie_No(Context context, ArrayList<Model_Question_NoData> model_question_noData) {
        this.context = context;
        this.model_question_noData = model_question_noData;

        for (int i = 0; i < model_question_noData.size(); i++) {
            if (model_question_noData.get(i).getStrId() != null) {
                strId.add(model_question_noData.get(i).getStrId());
                strAnswer.add(model_question_noData.get(i).getStrAnswer());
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
        holder.txt_question_yes.setText(""+model_question_noData.get(position).getQUESTION());

        if(model_question_noData.get(position).getINPUT_TYPE().equalsIgnoreCase("date")){
            holder.edt_childview.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_CLASS_TEXT);
        }else if(model_question_noData.get(position).getINPUT_TYPE().equalsIgnoreCase("textarea")){
            holder.edt_childview.setInputType(InputType.TYPE_CLASS_TEXT);
        }else if(model_question_noData.get(position).getINPUT_TYPE().equalsIgnoreCase("boolean")){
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
                    strId.set(position, String.valueOf(model_question_noData.get(position).getID()));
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
        return model_question_noData.size();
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
       //     Constant.questionAnswers.add(obj);
        }
        model_patient_questionaries.setModel_question_answers(list);

        addQuestionNo.AddQuestionNoList(model_patient_questionaries);
    }

    public interface AddQuestionNo {
        void AddQuestionNoList(Model_Patient_Questionaries model_patient_questionaries);
    }

}
