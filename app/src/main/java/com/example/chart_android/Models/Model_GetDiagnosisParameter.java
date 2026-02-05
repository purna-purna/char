package com.example.chart_android.Models;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.ArrayList;

public class Model_GetDiagnosisParameter implements Parcelable {
    public int status;
    public BasicData basic_data;
    public ArrayList<FormMasterData> form_master_data;

    protected Model_GetDiagnosisParameter(Parcel in) {
        status = in.readInt();
    }

    public static final Creator<Model_GetDiagnosisParameter> CREATOR = new Creator<Model_GetDiagnosisParameter>() {
        @Override
        public Model_GetDiagnosisParameter createFromParcel(Parcel in) {
            return new Model_GetDiagnosisParameter(in);
        }

        @Override
        public Model_GetDiagnosisParameter[] newArray(int size) {
            return new Model_GetDiagnosisParameter[size];
        }
    };

    public ArrayList<FormMasterData> getform_master_data() {
        return form_master_data;
    }

    public void setform_master_data(ArrayList<FormMasterData> form_master_data) {
        this.form_master_data = form_master_data;
    }

    public ArrayList<FormDdata> getForm_data() {
        return form_data;
    }

    public void setForm_data(ArrayList<FormDdata> form_data) {
        this.form_data = form_data;
    }

    public ArrayList<FormDdata> form_data;

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public BasicData getBasic_data() {
        return basic_data;
    }

    public void setBasic_data(BasicData basic_data) {
        this.basic_data = basic_data;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(status);
    }

    public class BasicData {
        public String NAME;
        public int ID;
        public String ICON;
        public int DIAGNOSIS_SUB_DIVISION_ID;
        public String DIAGNOSIS_SUB_DIVISION_NAME;

        public String getNAME() {
            return NAME;
        }

        public void setNAME(String NAME) {
            this.NAME = NAME;
        }

        public int getID() {
            return ID;
        }

        public void setID(int ID) {
            this.ID = ID;
        }

        public String getICON() {
            return ICON;
        }

        public void setICON(String ICON) {
            this.ICON = ICON;
        }

        public int getDIAGNOSIS_SUB_DIVISION_ID() {
            return DIAGNOSIS_SUB_DIVISION_ID;
        }

        public void setDIAGNOSIS_SUB_DIVISION_ID(int DIAGNOSIS_SUB_DIVISION_ID) {
            this.DIAGNOSIS_SUB_DIVISION_ID = DIAGNOSIS_SUB_DIVISION_ID;
        }

        public String getDIAGNOSIS_SUB_DIVISION_NAME() {
            return DIAGNOSIS_SUB_DIVISION_NAME;
        }

        public void setDIAGNOSIS_SUB_DIVISION_NAME(String DIAGNOSIS_SUB_DIVISION_NAME) {
            this.DIAGNOSIS_SUB_DIVISION_NAME = DIAGNOSIS_SUB_DIVISION_NAME;
        }
    }

    public static class FormMasterData {
        public int FORM_TYPE_ID;
        public int FORM_MASTER_ID;
        public String TITLE;
        public String FORM_TYPE;
        public ArrayList<FormDdata> form_data;

        public int getFORM_TYPE_ID() {
            return FORM_TYPE_ID;
        }

        public int getFORM_MASTER_ID() {
            return FORM_MASTER_ID;
        }

        public String getTITLE() {
            return TITLE;
        }

        public String getFORM_TYPE() {
            return FORM_TYPE;
        }

        public ArrayList<FormDdata> getform_data() {
            return form_data;
        }


        public void setFORM_TYPE_ID(int value) {
            this.FORM_TYPE_ID = value;
        }

        public void setFORM_MASTER_ID(int FORM_MASTER_ID) {
            this.FORM_MASTER_ID = FORM_MASTER_ID;
        }

        public void setTITLE(String TITLE) {
            this.TITLE = TITLE;
        }

        public void setFORM_TYPE(String FORM_TYPE) {
            this.FORM_TYPE = FORM_TYPE;
        }

        public void setform_data(ArrayList<FormDdata> form_data) {
            this.form_data = form_data;
        }
    }

    public static class FormDdata {
        public int FORM_ID;
        public String TITLE;
        public String VITALZ_WEB_SERVICE;
        public ArrayList<Fields> FIELDS;
        public ArrayList<DocumentData> DOCUMENT_DATA;
        public boolean selected = false;

        public String getVITALZ_WEB_SERVICE() {
            return VITALZ_WEB_SERVICE;
        }

        public void setVITALZ_WEB_SERVICE(String VITALZ_WEB_SERVICE) {
            this.VITALZ_WEB_SERVICE = VITALZ_WEB_SERVICE;
        }

        public int getFORM_ID() {
            return FORM_ID;
        }

        public void setFORM_ID(int FORM_ID) {
            this.FORM_ID = FORM_ID;
        }

        public String getTITLE() {
            return TITLE;
        }

        public void setTITLE(String TITLE) {
            this.TITLE = TITLE;
        }

        public ArrayList<Fields> getFIELDS() {
            return FIELDS;
        }

        public void setFIELDS(ArrayList<Fields> FIELDS) {
            this.FIELDS = FIELDS;
        }

        public ArrayList<DocumentData> getDOCUMENT_DATA() {
            return DOCUMENT_DATA;
        }

        public void setDOCUMENT_DATA(ArrayList<DocumentData> DOCUMENT_DATA) {
            this.DOCUMENT_DATA = DOCUMENT_DATA;
        }

        public static class Fields implements Parcelable{
            public String PARAMETER;
            public String UNIT;
            public int IS_REQUIRED;
            public String FIELD_TYPE;
            public int PARAMETER_ID;
            public String UNIT_ID;
            public String VITALZ_FETCH_KEY;
            public int DIAGNOSIS_PARAMETER_ID;
            public String str_edt;
            public ArrayList<OPTIONSName> OPTIONS;

            public Fields(){

            }
            public Fields(Parcel in) {
                PARAMETER = in.readString();
                UNIT = in.readString();
                IS_REQUIRED = in.readInt();
                FIELD_TYPE = in.readString();
                PARAMETER_ID = in.readInt();
                UNIT_ID = in.readString();
                VITALZ_FETCH_KEY = in.readString();
                str_edt = in.readString();
                DIAGNOSIS_PARAMETER_ID = in.readInt();
            }

            public final Creator<Fields> CREATOR = new Creator<Fields>() {
                @Override
                public Fields createFromParcel(Parcel in) {
                    return new Fields(in);
                }

                @Override
                public Fields[] newArray(int size) {
                    return new Fields[size];
                }
            };

            public String getStr_edt() {
                return str_edt;
            }

            public void setStr_edt(String str_edt) {
                this.str_edt = str_edt;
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

            public int getIS_REQUIRED() {
                return IS_REQUIRED;
            }

            public void setIS_REQUIRED(int IS_REQUIRED) {
                this.IS_REQUIRED = IS_REQUIRED;
            }

            public String getFIELD_TYPE() {
                return FIELD_TYPE;
            }

            public void setFIELD_TYPE(String FIELD_TYPE) {
                this.FIELD_TYPE = FIELD_TYPE;
            }

            public int getPARAMETER_ID() {
                return PARAMETER_ID;
            }

            public void setPARAMETER_ID(int PARAMETER_ID) {
                this.PARAMETER_ID = PARAMETER_ID;
            }

            public String getUNIT_ID() {
                return UNIT_ID;
            }

            public void setUNIT_ID(String UNIT_ID) {
                this.UNIT_ID = UNIT_ID;
            }

            public String getVITALZ_FETCH_KEY() {
                return VITALZ_FETCH_KEY;
            }

            public void setVITALZ_FETCH_KEY(String VITALZ_FETCH_KEY) {
                this.VITALZ_FETCH_KEY = VITALZ_FETCH_KEY;
            }

            public int getDIAGNOSIS_PARAMETER_ID() {
                return DIAGNOSIS_PARAMETER_ID;
            }

            public void setDIAGNOSIS_PARAMETER_ID(int DIAGNOSIS_PARAMETER_ID) {
                this.DIAGNOSIS_PARAMETER_ID = DIAGNOSIS_PARAMETER_ID;
            }

            public ArrayList<OPTIONSName> getOPTIONS() {
                return OPTIONS;
            }

            public void setOPTIONS(ArrayList<OPTIONSName> OPTIONS) {
                this.OPTIONS = OPTIONS;
            }

            @Override
            public int describeContents() {
                return 0;
            }

            @Override
            public void writeToParcel(Parcel dest, int flags) {
                dest.writeString(PARAMETER);
                dest.writeString(UNIT);
                dest.writeInt(IS_REQUIRED);
                dest.writeString(FIELD_TYPE);
                dest.writeInt(PARAMETER_ID);
                dest.writeString(UNIT_ID);
                dest.writeString(VITALZ_FETCH_KEY);
                dest.writeInt(DIAGNOSIS_PARAMETER_ID);
                dest.writeString(str_edt);
            }

            public class OPTIONSName {
                public String OPTION_NAME;
            }
        }

        public class DocumentData {
            public int DOCUMENT_ID;
            public String TITLE;

            public int getDOCUMENT_ID() {
                return DOCUMENT_ID;
            }

            public void setDOCUMENT_ID(int DOCUMENT_ID) {
                this.DOCUMENT_ID = DOCUMENT_ID;
            }

            public String getTITLE() {
                return TITLE;
            }

            public void setTITLE(String TITLE) {
                this.TITLE = TITLE;
            }

        }
    }

}
