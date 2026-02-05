package com.example.chart_android.Models;

public class Model_GetQrcode {
    public String message;
    public int status;
    public Data data;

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

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public class Data {
        public String NAME;
        public String MODEL_NUMBER;
        public String EXPIRY_DATE;
        public String DESCRIPTION;
        public String LOT_NUMBER;
        public String BATCH_NO;

        public String getNAME() {
            return NAME;
        }

        public void setNAME(String NAME) {
            this.NAME = NAME;
        }

        public String getMODEL_NUMBER() {
            return MODEL_NUMBER;
        }

        public void setMODEL_NUMBER(String MODEL_NUMBER) {
            this.MODEL_NUMBER = MODEL_NUMBER;
        }

        public String getEXPIRY_DATE() {
            return EXPIRY_DATE;
        }

        public void setEXPIRY_DATE(String EXPIRY_DATE) {
            this.EXPIRY_DATE = EXPIRY_DATE;
        }

        public String getDESCRIPTION() {
            return DESCRIPTION;
        }

        public void setDESCRIPTION(String DESCRIPTION) {
            this.DESCRIPTION = DESCRIPTION;
        }

        public String getLOT_NUMBER() {
            return LOT_NUMBER;
        }

        public void setLOT_NUMBER(String LOT_NUMBER) {
            this.LOT_NUMBER = LOT_NUMBER;
        }

        public String getBATCH_NO() {
            return BATCH_NO;
        }

        public void setBATCH_NO(String BATCH_NO) {
            this.BATCH_NO = BATCH_NO;
        }

    }

}
