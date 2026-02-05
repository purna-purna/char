package com.example.chart_android.Models;

import java.util.ArrayList;

public class Model_Diagnosis_Parameter {
    public int status;
    public Basic_Data basic_data;
    ArrayList<Form_Data> form_data;

    public class Basic_Data {
        public String getNAME() {
            return NAME;
        }

        public void setNAME(String NAME) {
            this.NAME = NAME;
        }

        public int getID() {
            return ID;
        }

        public void setID(int ID) {
            this.ID = ID;
        }

        public String getICON() {
            return ICON;
        }

        public void setICON(String ICON) {
            this.ICON = ICON;
        }

        public int getDIAGNOSIS_SUB_DIVISION_ID() {
            return DIAGNOSIS_SUB_DIVISION_ID;
        }

        public void setDIAGNOSIS_SUB_DIVISION_ID(int DIAGNOSIS_SUB_DIVISION_ID) {
            this.DIAGNOSIS_SUB_DIVISION_ID = DIAGNOSIS_SUB_DIVISION_ID;
        }

        public String getDIAGNOSIS_SUB_DIVISION_NAME() {
            return DIAGNOSIS_SUB_DIVISION_NAME;
        }

        public void setDIAGNOSIS_SUB_DIVISION_NAME(String DIAGNOSIS_SUB_DIVISION_NAME) {
            this.DIAGNOSIS_SUB_DIVISION_NAME = DIAGNOSIS_SUB_DIVISION_NAME;
        }

        public String NAME;
        public int ID;
        public String ICON;
        public int DIAGNOSIS_SUB_DIVISION_ID;
        public String DIAGNOSIS_SUB_DIVISION_NAME;

    }

    public class Form_Data {
        public String TITLE;
        public String VITALZ_WEB_SERVICE;
        public int FORM_ID;
        ArrayList<FIELDS> FIELDS;

        public class FIELDS {
            public String PARAMETER;
            public String UNIT;
            public int IS_REQUIRED;
            public String FIELD_TYPE;
            public int PARAMETER_ID;
            public String UNIT_ID;
            public String VITALZ_FETCH_KEY;
            public class OPTIONS{

            }

        }
    }

}
