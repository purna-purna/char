package com.example.chart_android.Models;

import java.util.ArrayList;

public class Model_Patient_Questionaries {
    public String patient_id;
    public ArrayList<Model_Question_Answer> question_answer;

    public String getPatient_id() {
        return patient_id;
    }

    public void setPatient_id(String patient_id) {
        this.patient_id = patient_id;
    }

    public ArrayList<Model_Question_Answer> getModel_question_answers() {
        return question_answer;
    }

    public void setModel_question_answers(ArrayList<Model_Question_Answer> model_question_answers) {
        this.question_answer = model_question_answers;
    }

}
