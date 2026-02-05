package com.example.chart_android.Models;

public class Model_Diagnosis_Post {
    public int status;
    public String message;
    public Diagnosis_Data diagnosis_data;

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Diagnosis_Data getDiagnosis_data() {
        return diagnosis_data;
    }

    public void setDiagnosis_data(Diagnosis_Data diagnosis_data) {
        this.diagnosis_data = diagnosis_data;
    }

    public class Diagnosis_Data {

        public String diagnosis_id;

        public String getDiagnosis_id() {
            return diagnosis_id;
        }

        public void setDiagnosis_id(String diagnosis_id) {
            this.diagnosis_id = diagnosis_id;
        }

    }
}
