package com.example.chart_android.Models;

import java.util.ArrayList;

public class Model_DiagnosisFields {
    public int status;
    public ArrayList<Data> data;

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

    public class Data {
        public int ID;
        public String PARAMETER;
        public String UNIT;
        public String ICON;
        public int PARAMETER_ID;
        public int UNIT_ID;
        public int IS_REQUIRED;
        public String INPUT_TYPE;

        public int getPARAMETER_ID() {
            return PARAMETER_ID;
        }

        public void setPARAMETER_ID(int PARAMETER_ID) {
            this.PARAMETER_ID = PARAMETER_ID;
        }

        public int getUNIT_ID() {
            return UNIT_ID;
        }

        public void setUNIT_ID(int UNIT_ID) {
            this.UNIT_ID = UNIT_ID;
        }

        public int getIS_REQUIRED() {
            return IS_REQUIRED;
        }

        public void setIS_REQUIRED(int IS_REQUIRED) {
            this.IS_REQUIRED = IS_REQUIRED;
        }

        public String getINPUT_TYPE() {
            return INPUT_TYPE;
        }

        public void setINPUT_TYPE(String INPUT_TYPE) {
            this.INPUT_TYPE = INPUT_TYPE;
        }

        public int getID() {
            return ID;
        }

        public void setID(int ID) {
            this.ID = ID;
        }

        public String getPARAMETER() {
            return PARAMETER;
        }

        public void setPARAMETER(String PARAMETER) {
            this.PARAMETER = PARAMETER;
        }

        public String getUNIT() {
            return UNIT;
        }

        public void setUNIT(String UNIT) {
            this.UNIT = UNIT;
        }

        public String getICON() {
            return ICON;
        }

        public void setICON(String ICON) {
            this.ICON = ICON;
        }
    }
}
