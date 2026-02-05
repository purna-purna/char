package com.example.chart_android.Models;

public class Model_VitalZDeviceGetInfo {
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
        public String getVITALZ_ID() {
            return VITALZ_ID;
        }

        public void setVITALZ_ID(String VITALZ_ID) {
            this.VITALZ_ID = VITALZ_ID;
        }

        public String getTABLET_ID() {
            return TABLET_ID;
        }

        public void setTABLET_ID(String TABLET_ID) {
            this.TABLET_ID = TABLET_ID;
        }

        public String getMAC_ADDRESS() {
            return MAC_ADDRESS;
        }

        public void setMAC_ADDRESS(String MAC_ADDRESS) {
            this.MAC_ADDRESS = MAC_ADDRESS;
        }

        public String getIP_ADDRESS() {
            return IP_ADDRESS;
        }

        public void setIP_ADDRESS(String IP_ADDRESS) {
            this.IP_ADDRESS = IP_ADDRESS;
        }

        public int getPORT() {
            return PORT;
        }

        public void setPORT(int PORT) {
            this.PORT = PORT;
        }

        public String getPRINTER_ID() {
            return PRINTER_ID;
        }

        public void setPRINTER_ID(String PRINTER_ID) {
            this.PRINTER_ID = PRINTER_ID;
        }

        public String getDOCKING_STATION_ID() {
            return DOCKING_STATION_ID;
        }

        public void setDOCKING_STATION_ID(String DOCKING_STATION_ID) {
            this.DOCKING_STATION_ID = DOCKING_STATION_ID;
        }

        public String getMOTHERBOARD_ID() {
            return MOTHERBOARD_ID;
        }

        public void setMOTHERBOARD_ID(String MOTHERBOARD_ID) {
            this.MOTHERBOARD_ID = MOTHERBOARD_ID;
        }

        public String getSPIRO_SEVICE_ID() {
            return SPIRO_SEVICE_ID;
        }

        public void setSPIRO_SEVICE_ID(String SPIRO_SEVICE_ID) {
            this.SPIRO_SEVICE_ID = SPIRO_SEVICE_ID;
        }

        public String getHEMOGLOBIN() {
            return HEMOGLOBIN;
        }

        public void setHEMOGLOBIN(String HEMOGLOBIN) {
            this.HEMOGLOBIN = HEMOGLOBIN;
        }

        public String getLIPID_DEVICE_ID() {
            return LIPID_DEVICE_ID;
        }

        public void setLIPID_DEVICE_ID(String LIPID_DEVICE_ID) {
            this.LIPID_DEVICE_ID = LIPID_DEVICE_ID;
        }

        public String getCREATININE_DEVICE_ID() {
            return CREATININE_DEVICE_ID;
        }

        public void setCREATININE_DEVICE_ID(String CREATININE_DEVICE_ID) {
            this.CREATININE_DEVICE_ID = CREATININE_DEVICE_ID;
        }

        public String getGLUCOSE_DEVICE_ID() {
            return GLUCOSE_DEVICE_ID;
        }

        public void setGLUCOSE_DEVICE_ID(String GLUCOSE_DEVICE_ID) {
            this.GLUCOSE_DEVICE_ID = GLUCOSE_DEVICE_ID;
        }

        public String getBP_DEVICE_ID() {
            return BP_DEVICE_ID;
        }

        public void setBP_DEVICE_ID(String BP_DEVICE_ID) {
            this.BP_DEVICE_ID = BP_DEVICE_ID;
        }

        public String getECG_DEVICE_ID() {
            return ECG_DEVICE_ID;
        }

        public void setECG_DEVICE_ID(String ECG_DEVICE_ID) {
            this.ECG_DEVICE_ID = ECG_DEVICE_ID;
        }

        public String getURINE_DEVICE_ID() {
            return URINE_DEVICE_ID;
        }

        public void setURINE_DEVICE_ID(String URINE_DEVICE_ID) {
            this.URINE_DEVICE_ID = URINE_DEVICE_ID;
        }

        public String VITALZ_ID;
        public String TABLET_ID;
        public String MAC_ADDRESS;
        public String IP_ADDRESS;
        public int PORT;
        public String PRINTER_ID;
        public String DOCKING_STATION_ID;
        public String MOTHERBOARD_ID;
        public String SPIRO_SEVICE_ID;
        public String HEMOGLOBIN;
        public String LIPID_DEVICE_ID;
        public String CREATININE_DEVICE_ID;
        public String GLUCOSE_DEVICE_ID;
        public String BP_DEVICE_ID;
        public String ECG_DEVICE_ID;
        public String URINE_DEVICE_ID;
    }
}
