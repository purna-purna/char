package com.example.chart_android.Models;

import java.util.ArrayList;

public class Form_Data_New {

    public String form_id;
    public ArrayList<Field_Data_New> field_data;

    public String getForm_id() {
        return form_id;
    }

    public void setForm_id(String form_id) {
        this.form_id = form_id;
    }

    public ArrayList<Field_Data_New> getField_data() {
        return field_data;
    }

    public void setField_data(ArrayList<Field_Data_New> field_data) {
        this.field_data = field_data;
    }

}

