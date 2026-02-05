package com.example.chart_android.Models;

public class Model_Patient_Basic_Information_Db {
    public static final String PATIENT_DIAGNOSIS_BASICINFO_TABLE_NAME = "Patient_Diagnosis_Basic_Info";
    public static final String COLUMN_ID = "ID";
    public static final String COLUMN_PARAMETER_ID = "PARAMETER_ID";
    public static final String COLUMN_PARAMETER_UNIT_ID = "PARAMETER_UNIT_ID";
    public static final String COLUMN_INPUT_VALUE = "INPUT_VALUE";

    private int ID;
    private int PARAMETER_ID;
    private int PARAMETER_UNIT_ID;
    private String INPUT_VALUE;

    public Model_Patient_Basic_Information_Db() {
    }

    public static String getPatientDiagnosisBasicinfoTableName() {
        return PATIENT_DIAGNOSIS_BASICINFO_TABLE_NAME;
    }

    public static String getColumnId() {
        return COLUMN_ID;
    }

    public static String getColumnParameterId() {
        return COLUMN_PARAMETER_ID;
    }

    public static String getColumnParameterUnitId() {
        return COLUMN_PARAMETER_UNIT_ID;
    }

    public static String getColumnInputValue() {
        return COLUMN_INPUT_VALUE;
    }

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

    public static String getCreatePatientDiagnosisBaiscinfoTable() {
        return CREATE_PATIENT_DIAGNOSIS_BAISCINFO_TABLE;
    }

    public static final String CREATE_PATIENT_DIAGNOSIS_BAISCINFO_TABLE = "CREATE TABLE " + PATIENT_DIAGNOSIS_BASICINFO_TABLE_NAME + "("
            + COLUMN_ID + " INTEGER,"
            + COLUMN_PARAMETER_ID + " INTEGER,"
            + COLUMN_PARAMETER_UNIT_ID + " INTEGER,"
            + COLUMN_INPUT_VALUE + " TEXT"
            + ")";


}
