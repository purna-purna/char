package com.example.chart_android.Models;

public class Model_Diagnosis_details_post {

    public int diagnosis_id;
    public int patient_id;

    public Model_Diagnosis_details_post(int diagnosis_id, int patient_id) {
        this.diagnosis_id = diagnosis_id;
        this.patient_id = patient_id;
    }

    public int getDiagnosis_id() {
        return diagnosis_id;
    }

    public void setDiagnosis_id(int diagnosis_id) {
        this.diagnosis_id = diagnosis_id;
    }

    public int getPatient_id() {
        return patient_id;
    }

    public void setPatient_id(int patient_id) {
        this.patient_id = patient_id;
    }

}
