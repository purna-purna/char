package com.example.chart_android.Models;

public class Model_health_outcome_calculator {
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

    public int status;
    public String message;
    public Data data;
    public class Data{
        public int BMI;
        public String BMI_OUTCOME;
        public String BAI;
        public String BAI_OUTCOME;
        public int WHTR;
        public String WHTR_OUTCOME;

        public int getBMI() {
            return BMI;
        }

        public void setBMI(int BMI) {
            this.BMI = BMI;
        }

        public String getBMI_OUTCOME() {
            return BMI_OUTCOME;
        }

        public void setBMI_OUTCOME(String BMI_OUTCOME) {
            this.BMI_OUTCOME = BMI_OUTCOME;
        }

        public String getBAI() {
            return BAI;
        }

        public void setBAI(String BAI) {
            this.BAI = BAI;
        }

        public String getBAI_OUTCOME() {
            return BAI_OUTCOME;
        }

        public void setBAI_OUTCOME(String BAI_OUTCOME) {
            this.BAI_OUTCOME = BAI_OUTCOME;
        }

        public int getWHTR() {
            return WHTR;
        }

        public void setWHTR(int WHTR) {
            this.WHTR = WHTR;
        }

        public String getWHTR_OUTCOME() {
            return WHTR_OUTCOME;
        }

        public void setWHTR_OUTCOME(String WHTR_OUTCOME) {
            this.WHTR_OUTCOME = WHTR_OUTCOME;
        }

     }

}
