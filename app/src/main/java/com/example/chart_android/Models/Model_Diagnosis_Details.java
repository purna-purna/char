package com.example.chart_android.Models;

import java.util.ArrayList;

public class Model_Diagnosis_Details {

    public int status;
    public Data data;

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public class Data {
        ArrayList<CHART_T_DB_PATIENT_MASTER_DIAGNOSIS> CHART_T_DB_PATIENT_MASTER_DIAGNOSIS;
        ArrayList<CHART_T_DB_PATIENT_DIAGNOSIS> CHART_T_DB_PATIENT_DIAGNOSIS;
        ArrayList<CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETERS> CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETERS;
        ArrayList<CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETER_UNITS> CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETER_UNITS;

        public ArrayList<Data.CHART_T_DB_PATIENT_MASTER_DIAGNOSIS> getCHART_T_DB_PATIENT_MASTER_DIAGNOSIS() {
            return CHART_T_DB_PATIENT_MASTER_DIAGNOSIS;
        }

        public void setCHART_T_DB_PATIENT_MASTER_DIAGNOSIS(ArrayList<Data.CHART_T_DB_PATIENT_MASTER_DIAGNOSIS> CHART_T_DB_PATIENT_MASTER_DIAGNOSIS) {
            this.CHART_T_DB_PATIENT_MASTER_DIAGNOSIS = CHART_T_DB_PATIENT_MASTER_DIAGNOSIS;
        }

        public ArrayList<Data.CHART_T_DB_PATIENT_DIAGNOSIS> getCHART_T_DB_PATIENT_DIAGNOSIS() {
            return CHART_T_DB_PATIENT_DIAGNOSIS;
        }

        public void setCHART_T_DB_PATIENT_DIAGNOSIS(ArrayList<Data.CHART_T_DB_PATIENT_DIAGNOSIS> CHART_T_DB_PATIENT_DIAGNOSIS) {
            this.CHART_T_DB_PATIENT_DIAGNOSIS = CHART_T_DB_PATIENT_DIAGNOSIS;
        }

        public ArrayList<Data.CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETERS> getCHART_T_DB_PATIENT_DIAGNOSIS_PARAMETERS() {
            return CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETERS;
        }

        public void setCHART_T_DB_PATIENT_DIAGNOSIS_PARAMETERS(ArrayList<Data.CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETERS> CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETERS) {
            this.CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETERS = CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETERS;
        }

        public ArrayList<Data.CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETER_UNITS> getCHART_T_DB_PATIENT_DIAGNOSIS_PARAMETER_UNITS() {
            return CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETER_UNITS;
        }

        public void setCHART_T_DB_PATIENT_DIAGNOSIS_PARAMETER_UNITS(ArrayList<Data.CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETER_UNITS> CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETER_UNITS) {
            this.CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETER_UNITS = CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETER_UNITS;
        }

        public class CHART_T_DB_PATIENT_MASTER_DIAGNOSIS {
            public int ID;
            public int PATIENT_ID;
            public String NOTE;

            public int getID() {
                return ID;
            }

            public void setID(int ID) {
                this.ID = ID;
            }

            public int getPATIENT_ID() {
                return PATIENT_ID;
            }

            public void setPATIENT_ID(int PATIENT_ID) {
                this.PATIENT_ID = PATIENT_ID;
            }

            public String getNOTE() {
                return NOTE;
            }

            public void setNOTE(String NOTE) {
                this.NOTE = NOTE;
            }

        }

        public class CHART_T_DB_PATIENT_DIAGNOSIS {
            public int ID;
            public int PATIENT_MASTER_DIAGNOSIS_ID;
            public int DIAGNOSIS_FORM_ID;

            public int getID() {
                return ID;
            }

            public void setID(int ID) {
                this.ID = ID;
            }

            public int getPATIENT_MASTER_DIAGNOSIS_ID() {
                return PATIENT_MASTER_DIAGNOSIS_ID;
            }

            public void setPATIENT_MASTER_DIAGNOSIS_ID(int PATIENT_MASTER_DIAGNOSIS_ID) {
                this.PATIENT_MASTER_DIAGNOSIS_ID = PATIENT_MASTER_DIAGNOSIS_ID;
            }

            public int getDIAGNOSIS_FORM_ID() {
                return DIAGNOSIS_FORM_ID;
            }

            public void setDIAGNOSIS_FORM_ID(int DIAGNOSIS_FORM_ID) {
                this.DIAGNOSIS_FORM_ID = DIAGNOSIS_FORM_ID;
            }

        }

        public class CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETERS {
            public int ID;
            public int PATIENT_DIAGNOSIS_ID;
            public int PARAMETER_ID;
            public String INPUT_VALUE;

            public int getID() {
                return ID;
            }

            public void setID(int ID) {
                this.ID = ID;
            }

            public int getPATIENT_DIAGNOSIS_ID() {
                return PATIENT_DIAGNOSIS_ID;
            }

            public void setPATIENT_DIAGNOSIS_ID(int PATIENT_DIAGNOSIS_ID) {
                this.PATIENT_DIAGNOSIS_ID = PATIENT_DIAGNOSIS_ID;
            }

            public int getPARAMETER_ID() {
                return PARAMETER_ID;
            }

            public void setPARAMETER_ID(int PARAMETER_ID) {
                this.PARAMETER_ID = PARAMETER_ID;
            }

            public String getINPUT_VALUE() {
                return INPUT_VALUE;
            }

            public void setINPUT_VALUE(String INPUT_VALUE) {
                this.INPUT_VALUE = INPUT_VALUE;
            }

        }

        public class CHART_T_DB_PATIENT_DIAGNOSIS_PARAMETER_UNITS {
            public int ID;
            public int PATIENT_DIAGNOSIS_PARAMETER_ID;
            public int PARAMETER_UNIT_ID;

            public int getID() {
                return ID;
            }

            public void setID(int ID) {
                this.ID = ID;
            }

            public int getPATIENT_DIAGNOSIS_PARAMETER_ID() {
                return PATIENT_DIAGNOSIS_PARAMETER_ID;
            }

            public void setPATIENT_DIAGNOSIS_PARAMETER_ID(int PATIENT_DIAGNOSIS_PARAMETER_ID) {
                this.PATIENT_DIAGNOSIS_PARAMETER_ID = PATIENT_DIAGNOSIS_PARAMETER_ID;
            }

            public int getPARAMETER_UNIT_ID() {
                return PARAMETER_UNIT_ID;
            }

            public void setPARAMETER_UNIT_ID(int PARAMETER_UNIT_ID) {
                this.PARAMETER_UNIT_ID = PARAMETER_UNIT_ID;
            }

        }

    }

}
