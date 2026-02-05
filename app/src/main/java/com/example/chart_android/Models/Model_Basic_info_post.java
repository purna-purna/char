package com.example.chart_android.Models;

import java.util.ArrayList;

public class Model_Basic_info_post {

    public int patient_id;
    public ArrayList<Model_Basic_General_iInfo> general_info;

    public int getPatient_id() {
        return patient_id;
    }

    public void setPatient_id(int patient_id) {
        this.patient_id = patient_id;
    }

    public ArrayList<Model_Basic_General_iInfo> getGeneral_info() {
        return general_info;
    }

    public void setGeneral_info(ArrayList<Model_Basic_General_iInfo> general_info) {
        this.general_info = general_info;
    }

}
