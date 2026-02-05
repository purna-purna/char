package com.example.chart_android.Models;

public class Model_BloodSugar {
    public GLUCOSE_Data getGLUCOSE() {
        return GLUCOSE;
    }

    public void setGLUCOSE(GLUCOSE_Data GLUCOSE) {
        this.GLUCOSE = GLUCOSE;
    }

    public GLUCOSE_Data GLUCOSE;

    public class GLUCOSE_Data{
        public String getPTND_RANDOMBLOODSUGAR() {
            return PTND_RANDOMBLOODSUGAR;
        }

        public void setPTND_RANDOMBLOODSUGAR(String PTND_RANDOMBLOODSUGAR) {
            this.PTND_RANDOMBLOODSUGAR = PTND_RANDOMBLOODSUGAR;
        }

        public String getPTND_GLUCOSE_RANDOM_DEVICEID() {
            return PTND_GLUCOSE_RANDOM_DEVICEID;
        }

        public void setPTND_GLUCOSE_RANDOM_DEVICEID(String PTND_GLUCOSE_RANDOM_DEVICEID) {
            this.PTND_GLUCOSE_RANDOM_DEVICEID = PTND_GLUCOSE_RANDOM_DEVICEID;
        }

        public String getPTND_GLUCOSE_FASTING_DEVICEID() {
            return PTND_GLUCOSE_FASTING_DEVICEID;
        }

        public void setPTND_GLUCOSE_FASTING_DEVICEID(String PTND_GLUCOSE_FASTING_DEVICEID) {
            this.PTND_GLUCOSE_FASTING_DEVICEID = PTND_GLUCOSE_FASTING_DEVICEID;
        }

        public String PTND_RANDOMBLOODSUGAR;
        public String PTND_GLUCOSE_RANDOM_DEVICEID;
        public String PTND_GLUCOSE_FASTING_DEVICEID;

    }
}
