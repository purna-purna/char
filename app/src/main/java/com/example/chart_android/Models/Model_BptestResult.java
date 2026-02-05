package com.example.chart_android.Models;

public class Model_BptestResult {
    public BPTest getBP() {
        return BP;
    }

    public void setBP(BPTest BP) {
        this.BP = BP;
    }

    public BPTest BP;

    public class BPTest {
        public String getPTND_SYSTOLIC() {
            return PTND_SYSTOLIC;
        }

        public void setPTND_SYSTOLIC(String PTND_SYSTOLIC) {
            this.PTND_SYSTOLIC = PTND_SYSTOLIC;
        }

        public String getPTND_DIASTOLIC() {
            return PTND_DIASTOLIC;
        }

        public void setPTND_DIASTOLIC(String PTND_DIASTOLIC) {
            this.PTND_DIASTOLIC = PTND_DIASTOLIC;
        }

        public String getPTND_HEARTRATE() {
            return PTND_HEARTRATE;
        }

        public void setPTND_HEARTRATE(String PTND_HEARTRATE) {
            this.PTND_HEARTRATE = PTND_HEARTRATE;
        }

        public String getPTND_BP_DEVICEID() {
            return PTND_BP_DEVICEID;
        }

        public void setPTND_BP_DEVICEID(String PTND_BP_DEVICEID) {
            this.PTND_BP_DEVICEID = PTND_BP_DEVICEID;
        }

        public String PTND_SYSTOLIC;
        public String PTND_DIASTOLIC;
        public String PTND_HEARTRATE;
        public String PTND_BP_DEVICEID;
    }
}
