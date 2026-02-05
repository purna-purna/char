package com.example.chart_android.Models;

import java.util.ArrayList;

public class Model_Diagnosis_History {
    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public ArrayList<Data> getData() {
        return data;
    }

    public void setData(ArrayList<Data> data) {
        this.data = data;
    }

    public int status;
    public ArrayList<Data> data;

    public class Data {
        public int getDIAGNOSIS_ID() {
            return DIAGNOSIS_ID;
        }

        public void setDIAGNOSIS_ID(int DIAGNOSIS_ID) {
            this.DIAGNOSIS_ID = DIAGNOSIS_ID;
        }

        public int getPATIENT_ID() {
            return PATIENT_ID;
        }

        public void setPATIENT_ID(int PATIENT_ID) {
            this.PATIENT_ID = PATIENT_ID;
        }

        public String getPATIENT_FIRST_NAME() {
            return PATIENT_FIRST_NAME;
        }

        public void setPATIENT_FIRST_NAME(String PATIENT_FIRST_NAME) {
            this.PATIENT_FIRST_NAME = PATIENT_FIRST_NAME;
        }

        public String getPATIENT_LAST_NAME() {
            return PATIENT_LAST_NAME;
        }

        public void setPATIENT_LAST_NAME(String PATIENT_LAST_NAME) {
            this.PATIENT_LAST_NAME = PATIENT_LAST_NAME;
        }

        public String getCREATED_AT() {
            return CREATED_AT;
        }

        public void setCREATED_AT(String CREATED_AT) {
            this.CREATED_AT = CREATED_AT;
        }

        public String getDIAGNOSIS_TITLE() {
            return DIAGNOSIS_TITLE;
        }

        public void setDIAGNOSIS_TITLE(String DIAGNOSIS_TITLE) {
            this.DIAGNOSIS_TITLE = DIAGNOSIS_TITLE;
        }

        public String getDIAGNOSIS_LOCATION() {
            return DIAGNOSIS_LOCATION;
        }

        public void setDIAGNOSIS_LOCATION(String DIAGNOSIS_LOCATION) {
            this.DIAGNOSIS_LOCATION = DIAGNOSIS_LOCATION;
        }

        public int DIAGNOSIS_ID;
        public int PATIENT_ID;
        public String PATIENT_FIRST_NAME;
        public String PATIENT_LAST_NAME;
        public String CREATED_AT;
        public String DIAGNOSIS_TITLE;
        public String DIAGNOSIS_LOCATION;

    }

}
