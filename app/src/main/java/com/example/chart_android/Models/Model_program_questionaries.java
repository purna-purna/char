package com.example.chart_android.Models;

import java.util.ArrayList;

public class Model_program_questionaries {
    public int status;
    public String message;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    ArrayList<Model_Questionnarie_Data> data;

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public ArrayList<Model_Questionnarie_Data> getData() {
        return data;
    }

    public void setData(ArrayList<Model_Questionnarie_Data> data) {
        this.data = data;
    }

}
