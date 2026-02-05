package com.example.chart_android.Models;

public class Model_Diagnosis_List {
    public String getPage() {
        return page;
    }

    public void setPage(String page) {
        this.page = page;
    }

    public String getLimit() {
        return limit;
    }

    public void setLimit(String limit) {
        this.limit = limit;
    }

    public int getPatient_id() {
        return patient_id;
    }

    public void setPatient_id(int patient_id) {
        this.patient_id = patient_id;
    }

    public Model_Diagnosis_List(String page, String limit, int patient_id) {
        this.page = page;
        this.limit = limit;
        this.patient_id = patient_id;
    }

    public String page;
    public String limit;
    public int patient_id;

}
