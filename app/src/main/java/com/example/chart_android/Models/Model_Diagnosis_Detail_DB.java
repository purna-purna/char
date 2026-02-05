package com.example.chart_android.Models;

public class Model_Diagnosis_Detail_DB {
    public static final String DIAGNOSIS_TABLE_NAME = "diagnosis_details";
    public static final String COLUMN_ID = "ID";
    public static final String COLUMN_PATIENT_ID = "PATIENT_ID";
    public static final String COLUMN_NOTE = "NOTE";
    public static final String COLUMN_PATIENT_DIAGNOSIS_ID = "PATIENT_DIAGNOSIS_ID";
    public static final String COLUMN_PATIENT_MASTER_DIAGNOSIS_ID = "PATIENT_MASTER_DIAGNOSIS_ID";
    public static final String COLUMN_DIAGNOSIS_FORM_ID = "DIAGNOSIS_FORM_ID";
    public static final String COLUMN_PATIENT_DIAGNOSIS_PARAMETER_ID = "PATIENT_DIAGNOSIS_PARAMETER_ID";
    public static final String COLUMN_PATIENT_DIAGNOSIS_PARAMETER_ID_ = "PATIENT_DIAGNOSIS_PARAMETER_ID_";
    public static final String COLUMN_PARAMETER_ID = "PARAMETER_ID";
    public static final String COLUMN_INPUT_VALUE = "INPUT_VALUE";
    public static final String COLUMN_PATIENT_DIAGNOSIS_UNIT_ID = "PATIENT_DIAGNOSIS_UNIT_ID";
    public static final String COLUMN_PATIENT_DIAGNOSIS_PARAMETER_UNIT_ID = "PATIENT_DIAGNOSIS_PARAMETER_UNIT_ID";
    public static final String COLUMN_PARAMETER_UNIT_ID = "PARAMETER_UNIT_ID";

    private int ID;
    private int PATIENT_ID;
    private String NOTE;
    private int PATIENT_DIAGNOSIS_ID;
    private int PATIENT_MASTER_DIAGNOSIS_ID;
    private int DIAGNOSIS_FORM_ID;
    private int PATIENT_DIAGNOSIS_PARAMETER_ID;
    private int PATIENT_DIAGNOSIS_PARAMETER_ID_;
    private int PARAMETER_ID;
    private String INPUT_VALUE;
    private int PATIENT_DIAGNOSIS_UNIT_ID;
    private int PATIENT_DIAGNOSIS_PARAMETER_UNIT_ID;
    private int PARAMETER_UNIT_ID;

    public Model_Diagnosis_Detail_DB() {
        //Empty constructor
    }

    public static String getDiagnosisTableName() {
        return DIAGNOSIS_TABLE_NAME;
    }

    public static String getColumnId() {
        return COLUMN_ID;
    }

    public static String getColumnPatientId() {
        return COLUMN_PATIENT_ID;
    }

    public static String getColumnNote() {
        return COLUMN_NOTE;
    }

    public static String getColumnPatientDiagnosisId() {
        return COLUMN_PATIENT_DIAGNOSIS_ID;
    }

    public static String getColumnPatientMasterDiagnosisId() {
        return COLUMN_PATIENT_MASTER_DIAGNOSIS_ID;
    }

    public static String getColumnDiagnosisFormId() {
        return COLUMN_DIAGNOSIS_FORM_ID;
    }

    public static String getColumnPatientDiagnosisParameterId() {
        return COLUMN_PATIENT_DIAGNOSIS_PARAMETER_ID;
    }

    public static String getColumnParameterId() {
        return COLUMN_PARAMETER_ID;
    }

    public static String getColumnInputValue() {
        return COLUMN_INPUT_VALUE;
    }

    public static String getColumnPatientDiagnosisUnitId() {
        return COLUMN_PATIENT_DIAGNOSIS_UNIT_ID;
    }

    public static String getColumnPatientDiagnosisParameterUnitId() {
        return COLUMN_PATIENT_DIAGNOSIS_PARAMETER_UNIT_ID;
    }

    public static String getColumnParameterUnitId() {
        return COLUMN_PARAMETER_UNIT_ID;
    }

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

    public int getPATIENT_DIAGNOSIS_ID() {
        return PATIENT_DIAGNOSIS_ID;
    }

    public void setPATIENT_DIAGNOSIS_ID(int PATIENT_DIAGNOSIS_ID) {
        this.PATIENT_DIAGNOSIS_ID = PATIENT_DIAGNOSIS_ID;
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

    public int getPATIENT_DIAGNOSIS_PARAMETER_ID() {
        return PATIENT_DIAGNOSIS_PARAMETER_ID;
    }

    public void setPATIENT_DIAGNOSIS_PARAMETER_ID(int PATIENT_DIAGNOSIS_PARAMETER_ID) {
        this.PATIENT_DIAGNOSIS_PARAMETER_ID = PATIENT_DIAGNOSIS_PARAMETER_ID;
    }

    public int getPATIENT_DIAGNOSIS_PARAMETER_ID_() {
        return PATIENT_DIAGNOSIS_PARAMETER_ID_;
    }

    public void setPATIENT_DIAGNOSIS_PARAMETER_ID_(int PATIENT_DIAGNOSIS_PARAMETER_ID_) {
        this.PATIENT_DIAGNOSIS_PARAMETER_ID_ = PATIENT_DIAGNOSIS_PARAMETER_ID_;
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

    public int getPATIENT_DIAGNOSIS_UNIT_ID() {
        return PATIENT_DIAGNOSIS_UNIT_ID;
    }

    public void setPATIENT_DIAGNOSIS_UNIT_ID(int PATIENT_DIAGNOSIS_UNIT_ID) {
        this.PATIENT_DIAGNOSIS_UNIT_ID = PATIENT_DIAGNOSIS_UNIT_ID;
    }

    public int getPATIENT_DIAGNOSIS_PARAMETER_UNIT_ID() {
        return PATIENT_DIAGNOSIS_PARAMETER_UNIT_ID;
    }

    public void setPATIENT_DIAGNOSIS_PARAMETER_UNIT_ID(int PATIENT_DIAGNOSIS_PARAMETER_UNIT_ID) {
        this.PATIENT_DIAGNOSIS_PARAMETER_UNIT_ID = PATIENT_DIAGNOSIS_PARAMETER_UNIT_ID;
    }

    public int getPARAMETER_UNIT_ID() {
        return PARAMETER_UNIT_ID;
    }

    public void setPARAMETER_UNIT_ID(int PARAMETER_UNIT_ID) {
        this.PARAMETER_UNIT_ID = PARAMETER_UNIT_ID;
    }

    public static String getCreateDiagosisTable() {
        return CREATE_DIAGOSIS_TABLE;
    }

    public Model_Diagnosis_Detail_DB(int ID, int PATIENT_ID, String NOTE, int PATIENT_DIAGNOSIS_ID, int PATIENT_MASTER_DIAGNOSIS_ID, int DIAGNOSIS_FORM_ID,
                                     int PATIENT_DIAGNOSIS_PARAMETER_ID, int PATIENT_DIAGNOSIS_PARAMETER_ID_, int PARAMETER_ID, String INPUT_VALUE, int PATIENT_DIAGNOSIS_UNIT_ID, int PATIENT_DIAGNOSIS_PARAMETER_UNIT_ID, int PARAMETER_UNIT_ID) {
        this.ID = ID;
        this.PATIENT_ID = PATIENT_ID;
        this.NOTE = NOTE;
        this.PATIENT_DIAGNOSIS_ID = PATIENT_DIAGNOSIS_ID;
        this.PATIENT_MASTER_DIAGNOSIS_ID = PATIENT_MASTER_DIAGNOSIS_ID;
        this.DIAGNOSIS_FORM_ID = DIAGNOSIS_FORM_ID;
        this.PATIENT_DIAGNOSIS_PARAMETER_ID = PATIENT_DIAGNOSIS_PARAMETER_ID;
        this.PATIENT_DIAGNOSIS_PARAMETER_ID_ = PATIENT_DIAGNOSIS_PARAMETER_ID_;
        this.PARAMETER_ID = PARAMETER_ID;
        this.INPUT_VALUE = INPUT_VALUE;
        this.PATIENT_DIAGNOSIS_UNIT_ID = PATIENT_DIAGNOSIS_UNIT_ID;
        this.PATIENT_DIAGNOSIS_PARAMETER_UNIT_ID = PATIENT_DIAGNOSIS_PARAMETER_UNIT_ID;
        this.PARAMETER_UNIT_ID = PARAMETER_UNIT_ID;
    }

    public static final String CREATE_DIAGOSIS_TABLE = "CREATE TABLE " + DIAGNOSIS_TABLE_NAME + "("
            + COLUMN_ID + " INTEGER,"
            + COLUMN_PATIENT_ID + " INTEGER,"
            + COLUMN_NOTE + " TEXT,"
            + COLUMN_PATIENT_DIAGNOSIS_ID + " INTEGER,"
            + COLUMN_PATIENT_MASTER_DIAGNOSIS_ID + " INTEGER,"
            + COLUMN_DIAGNOSIS_FORM_ID + " INTEGER,"
            + COLUMN_PATIENT_DIAGNOSIS_PARAMETER_ID + " INTEGER,"
            + COLUMN_PATIENT_DIAGNOSIS_PARAMETER_ID_ + " INTEGER,"
            + COLUMN_PARAMETER_ID + " INTEGER,"
            + COLUMN_INPUT_VALUE + " TEXT,"
            + COLUMN_PATIENT_DIAGNOSIS_UNIT_ID + " INTEGER,"
            + COLUMN_PATIENT_DIAGNOSIS_PARAMETER_UNIT_ID + " INTEGER,"
            + COLUMN_PARAMETER_UNIT_ID + " INTEGER"
            + ")";


}
