package com.example.chart_android.Models;

import java.util.ArrayList;

public class Model_FilterDiagnosisDetailsReport {
    public int status;
    public DataReport data;

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public DataReport getData() {
        return data;
    }

    public void setData(DataReport data) {
        this.data = data;
    }

    public class DataReport {
        public String CREATED_AT;
        public String NOTES;
        public ArrayList<DATA> DATA;

        public String getCREATED_AT() {
            return CREATED_AT;
        }

        public void setCREATED_AT(String CREATED_AT) {
            this.CREATED_AT = CREATED_AT;
        }

        public String getNOTES() {
            return NOTES;
        }

        public void setNOTES(String NOTES) {
            this.NOTES = NOTES;
        }

        public ArrayList<DataReport.DATA> getDATA() {
            return DATA;
        }

        public void setDATA(ArrayList<DataReport.DATA> DATA) {
            this.DATA = DATA;
        }

        public class DATA {
            public String TITLE;
            public ArrayList<ParamUnitData> paramUnitData;

            public String getTITLE() {
                return TITLE;
            }

            public void setTITLE(String TITLE) {
                this.TITLE = TITLE;
            }

            public ArrayList<ParamUnitData> getParamUnitData() {
                return paramUnitData;
            }

            public void setParamUnitData(ArrayList<ParamUnitData> paramUnitData) {
                this.paramUnitData = paramUnitData;
            }

            public class ParamUnitData {
                public String VALUE;
                public String PARAMETER;
                public String UNIT;
                public int FROM_RANGE;
                public int TO_RANGE;

                public String getVALUE() {
                    return VALUE;
                }

                public void setVALUE(String VALUE) {
                    this.VALUE = VALUE;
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

                public int getFROM_RANGE() {
                    return FROM_RANGE;
                }

                public void setFROM_RANGE(int FROM_RANGE) {
                    this.FROM_RANGE = FROM_RANGE;
                }

                public int getTO_RANGE() {
                    return TO_RANGE;
                }

                public void setTO_RANGE(int TO_RANGE) {
                    this.TO_RANGE = TO_RANGE;
                }

            }
        }
    }
}
