package com.example.chart_android.Models;

import java.util.ArrayList;

public class Model_Patient_Basic_Information {
    public int status;
    ArrayList<Data> data;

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
        public int PARAMETER_ID;
        public int PARAMETER_UNIT_ID;
        public String INPUT_VALUE;

        public int getID() {
            return ID;
        }

        public void setID(int ID) {
            this.ID = ID;
        }

        public int getPARAMETER_ID() {
            return PARAMETER_ID;
        }

        public void setPARAMETER_ID(int PARAMETER_ID) {
            this.PARAMETER_ID = PARAMETER_ID;
        }

        public int getPARAMETER_UNIT_ID() {
            return PARAMETER_UNIT_ID;
        }

        public void setPARAMETER_UNIT_ID(int PARAMETER_UNIT_ID) {
            this.PARAMETER_UNIT_ID = PARAMETER_UNIT_ID;
        }

        public String getINPUT_VALUE() {
            return INPUT_VALUE;
        }

        public void setINPUT_VALUE(String INPUT_VALUE) {
            this.INPUT_VALUE = INPUT_VALUE;
        }

    }
}
