package com.example.chart_android.Models;

public class Model_Diagnosis_Cardio_Test {
    public Cardio CARDIO;

    public Cardio getCARDIO() {
        return CARDIO;
    }

    public void setCARDIO(Cardio CARDIO) {
        this.CARDIO = CARDIO;
    }

    public class Cardio{
        public String PTND_TOTALCHOLESTEROL;
        public String PTND_HDLCHOLESTEROL;
        public String PTND_TRIGLYCERIDES;
        public String PTND_LDLCHOLESTEROL;
        public String PTND_TOTCHOLESTEROLBYHDLRATIO;
        public String PTND_CARDIO_DEVICEID;

        public String getPTND_TOTALCHOLESTEROL() {
            return PTND_TOTALCHOLESTEROL;
        }

        public void setPTND_TOTALCHOLESTEROL(String PTND_TOTALCHOLESTEROL) {
            this.PTND_TOTALCHOLESTEROL = PTND_TOTALCHOLESTEROL;
        }

        public String getPTND_HDLCHOLESTEROL() {
            return PTND_HDLCHOLESTEROL;
        }

        public void setPTND_HDLCHOLESTEROL(String PTND_HDLCHOLESTEROL) {
            this.PTND_HDLCHOLESTEROL = PTND_HDLCHOLESTEROL;
        }

        public String getPTND_TRIGLYCERIDES() {
            return PTND_TRIGLYCERIDES;
        }

        public void setPTND_TRIGLYCERIDES(String PTND_TRIGLYCERIDES) {
            this.PTND_TRIGLYCERIDES = PTND_TRIGLYCERIDES;
        }

        public String getPTND_LDLCHOLESTEROL() {
            return PTND_LDLCHOLESTEROL;
        }

        public void setPTND_LDLCHOLESTEROL(String PTND_LDLCHOLESTEROL) {
            this.PTND_LDLCHOLESTEROL = PTND_LDLCHOLESTEROL;
        }

        public String getPTND_TOTCHOLESTEROLBYHDLRATIO() {
            return PTND_TOTCHOLESTEROLBYHDLRATIO;
        }

        public void setPTND_TOTCHOLESTEROLBYHDLRATIO(String PTND_TOTCHOLESTEROLBYHDLRATIO) {
            this.PTND_TOTCHOLESTEROLBYHDLRATIO = PTND_TOTCHOLESTEROLBYHDLRATIO;
        }

        public String getPTND_CARDIO_DEVICEID() {
            return PTND_CARDIO_DEVICEID;
        }

        public void setPTND_CARDIO_DEVICEID(String PTND_CARDIO_DEVICEID) {
            this.PTND_CARDIO_DEVICEID = PTND_CARDIO_DEVICEID;
        }

    }

}
