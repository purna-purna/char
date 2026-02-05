package com.example.chart_android.Models;

import java.util.ArrayList;

public class Model_Diagnosis_JoinInfo {

    public String patient_id;
    public String notes;
    public ArrayList<Form_Data_New> form_data;

    public String getPatient_id() {
        return patient_id;
    }

    public void setPatient_id(String patient_id) {
        this.patient_id = patient_id;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public ArrayList<Form_Data_New> getForm_data() {
        return form_data;
    }

    public void setForm_data(ArrayList<Form_Data_New> form_data) {
        this.form_data = form_data;
    }

}


