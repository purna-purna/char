package com.example.chart_android.Storage;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

import com.example.chart_android.Models.Model_Diagnosis_Detail_DB;
import com.example.chart_android.Models.Model_Patient_Basic_Information_Db;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {

    // Database Version
    private static final int DATABASE_VERSION = 3;

    // Database Name
    private static final String DATABASE_NAME = "HealthE_db";

    private static DBHelper instance;

    public DBHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    static public synchronized DBHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DBHelper(context);
        }
        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(UserDetails.CREATE_USER_TABLE);
        db.execSQL(Model_Diagnosis_Detail_DB.CREATE_DIAGOSIS_TABLE);
        db.execSQL(Model_Patient_Basic_Information_Db.CREATE_PATIENT_DIAGNOSIS_BAISCINFO_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older table if existed
        db.execSQL("DROP TABLE IF EXISTS " + UserDetails.USER_TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + Model_Diagnosis_Detail_DB.DIAGNOSIS_TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + Model_Patient_Basic_Information_Db.PATIENT_DIAGNOSIS_BASICINFO_TABLE_NAME);
        onCreate(db); // Once again create table
    }

    public void AddUser(UserDetails userDetails) {
        SQLiteDatabase db = this.getWritableDatabase();

        String username = userDetails.getUsername();
        String password = userDetails.getPassword();
        String accesscode = userDetails.getAccesscode();

        ContentValues value = new ContentValues();
        value.put(UserDetails.COLUMN_USERNAME, username);
        value.put(UserDetails.COLUMN_PASSWORD, password);
        value.put(UserDetails.COLUMN_ACCESSCODE, accesscode);
        long id = db.insert(UserDetails.USER_TABLE_NAME, null, value);
        db.close();
    }

    public List<UserDetails> getUsers(String strUname) {
        List<UserDetails> userDetails = new ArrayList<>();
        String selectQuery = ("SELECT * FROM " + UserDetails.USER_TABLE_NAME + " WHERE " + UserDetails.COLUMN_USERNAME + "='" + strUname + "'");
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            int count = cursor.getCount();
            Log.i("UserCount ", count + " ");
            do {
                UserDetails userDetail = new UserDetails();
                userDetail.setId(cursor.getInt(cursor.getColumnIndex(UserDetails.COLUMN_ID)));
                userDetail.setUsername(cursor.getString(cursor.getColumnIndex(UserDetails.COLUMN_USERNAME)));
                userDetail.setPassword(cursor.getString(cursor.getColumnIndex(UserDetails.COLUMN_PASSWORD)));
                userDetail.setAccesscode(cursor.getString(cursor.getColumnIndex(UserDetails.COLUMN_ACCESSCODE)));

                userDetails.add(userDetail);

            } while (cursor.moveToNext());
        }
        db.close();
        return userDetails;
    }

    public void deleteUser() {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(UserDetails.USER_TABLE_NAME, null, null);
        db.close();
    }

    // diagnosis details inserting
    public void StoredDiagnosisDetails(Model_Diagnosis_Detail_DB model_diagnosis_detail_db) {
        SQLiteDatabase db = this.getWritableDatabase();

        int id = model_diagnosis_detail_db.getID();
        int patientId = model_diagnosis_detail_db.getPATIENT_ID();
        String note = model_diagnosis_detail_db.getNOTE();
        int patient_diagnosisId = model_diagnosis_detail_db.getPATIENT_DIAGNOSIS_ID();
        int patient_masterdiagnosisId = model_diagnosis_detail_db.getPATIENT_MASTER_DIAGNOSIS_ID();
        int diagnosis_form_Id = model_diagnosis_detail_db.getDIAGNOSIS_FORM_ID();
        int patient_diagnosis_parameterId = model_diagnosis_detail_db.getPATIENT_DIAGNOSIS_PARAMETER_ID();
        int patient_diagnosis_parameterId_ = model_diagnosis_detail_db.getPATIENT_DIAGNOSIS_PARAMETER_ID_();
        int parameterId = model_diagnosis_detail_db.getPARAMETER_ID();
        String inputvalue = model_diagnosis_detail_db.getINPUT_VALUE();
        int patient_diagnosisUnitId = model_diagnosis_detail_db.getPATIENT_DIAGNOSIS_UNIT_ID();
        int patient_diagnosisParameterUnitId = model_diagnosis_detail_db.getPATIENT_DIAGNOSIS_PARAMETER_UNIT_ID();
        int parameterUnitId = model_diagnosis_detail_db.getPARAMETER_UNIT_ID();

        ContentValues value = new ContentValues();
        value.put(Model_Diagnosis_Detail_DB.COLUMN_ID, id);
        value.put(Model_Diagnosis_Detail_DB.COLUMN_PATIENT_ID, patientId);
        value.put(Model_Diagnosis_Detail_DB.COLUMN_NOTE, note);
        value.put(Model_Diagnosis_Detail_DB.COLUMN_PATIENT_DIAGNOSIS_ID, patient_diagnosisId);
        value.put(Model_Diagnosis_Detail_DB.COLUMN_PATIENT_MASTER_DIAGNOSIS_ID, patient_masterdiagnosisId);
        value.put(Model_Diagnosis_Detail_DB.COLUMN_DIAGNOSIS_FORM_ID, diagnosis_form_Id);
        value.put(Model_Diagnosis_Detail_DB.COLUMN_PATIENT_DIAGNOSIS_PARAMETER_ID, patient_diagnosis_parameterId);
        value.put(Model_Diagnosis_Detail_DB.COLUMN_PATIENT_DIAGNOSIS_PARAMETER_ID_, patient_diagnosis_parameterId_);
        value.put(Model_Diagnosis_Detail_DB.COLUMN_PARAMETER_ID, parameterId);
        value.put(Model_Diagnosis_Detail_DB.COLUMN_INPUT_VALUE, inputvalue);
        value.put(Model_Diagnosis_Detail_DB.COLUMN_PATIENT_DIAGNOSIS_UNIT_ID, patient_diagnosisUnitId);
        value.put(Model_Diagnosis_Detail_DB.COLUMN_PATIENT_DIAGNOSIS_PARAMETER_UNIT_ID, patient_diagnosisParameterUnitId);
        value.put(Model_Diagnosis_Detail_DB.COLUMN_PARAMETER_UNIT_ID, parameterUnitId);

        long diagnosisId = db.insert(Model_Diagnosis_Detail_DB.DIAGNOSIS_TABLE_NAME, null, value);
        db.close();
    }

    // diagnosis details fetching
    public List<Model_Diagnosis_Detail_DB> GetDiagosisDetailsList(String str_id) {
        List<Model_Diagnosis_Detail_DB> diagnosis_details = new ArrayList<>();
        String selectQuery = ("SELECT * FROM " + Model_Diagnosis_Detail_DB.DIAGNOSIS_TABLE_NAME + " WHERE " + Model_Diagnosis_Detail_DB.COLUMN_ID + "='" + str_id + "'");
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            int count = cursor.getCount();
            Log.i("Diagnosis_count ", count + " ");
            do {
                Model_Diagnosis_Detail_DB diagnosisInfo = new Model_Diagnosis_Detail_DB();
                diagnosisInfo.setID(cursor.getInt(cursor.getColumnIndex(Model_Diagnosis_Detail_DB.COLUMN_ID)));
                diagnosisInfo.setPATIENT_ID(cursor.getInt(cursor.getColumnIndex(Model_Diagnosis_Detail_DB.COLUMN_PATIENT_ID)));
                diagnosisInfo.setNOTE(cursor.getString(cursor.getColumnIndex(Model_Diagnosis_Detail_DB.COLUMN_NOTE)));
                diagnosisInfo.setPATIENT_DIAGNOSIS_ID(cursor.getInt(cursor.getColumnIndex(Model_Diagnosis_Detail_DB.COLUMN_PATIENT_DIAGNOSIS_ID)));
                diagnosisInfo.setPATIENT_MASTER_DIAGNOSIS_ID(cursor.getInt(cursor.getColumnIndex(Model_Diagnosis_Detail_DB.COLUMN_PATIENT_MASTER_DIAGNOSIS_ID)));
                diagnosisInfo.setDIAGNOSIS_FORM_ID(cursor.getInt(cursor.getColumnIndex(Model_Diagnosis_Detail_DB.COLUMN_DIAGNOSIS_FORM_ID)));
                diagnosisInfo.setPATIENT_DIAGNOSIS_PARAMETER_ID(cursor.getInt(cursor.getColumnIndex(Model_Diagnosis_Detail_DB.COLUMN_PATIENT_DIAGNOSIS_PARAMETER_ID)));
                diagnosisInfo.setPATIENT_DIAGNOSIS_PARAMETER_ID_(cursor.getInt(cursor.getColumnIndex(Model_Diagnosis_Detail_DB.COLUMN_PATIENT_DIAGNOSIS_PARAMETER_ID_)));
                diagnosisInfo.setPARAMETER_ID(cursor.getInt(cursor.getColumnIndex(Model_Diagnosis_Detail_DB.COLUMN_PARAMETER_ID)));
                diagnosisInfo.setINPUT_VALUE(cursor.getString(cursor.getColumnIndex(Model_Diagnosis_Detail_DB.COLUMN_INPUT_VALUE)));
                diagnosisInfo.setPATIENT_DIAGNOSIS_UNIT_ID(cursor.getInt(cursor.getColumnIndex(Model_Diagnosis_Detail_DB.COLUMN_PATIENT_DIAGNOSIS_UNIT_ID)));
                diagnosisInfo.setPATIENT_DIAGNOSIS_PARAMETER_UNIT_ID(cursor.getInt(cursor.getColumnIndex(Model_Diagnosis_Detail_DB.COLUMN_PATIENT_DIAGNOSIS_PARAMETER_UNIT_ID)));
                diagnosisInfo.setPARAMETER_UNIT_ID(cursor.getInt(cursor.getColumnIndex(Model_Diagnosis_Detail_DB.COLUMN_PARAMETER_UNIT_ID)));

                diagnosis_details.add(diagnosisInfo);

            } while (cursor.moveToNext());
        }
        db.close();
        return diagnosis_details;
    }

    // patient basic info
    public void StoredPatientBasicInfo(Model_Patient_Basic_Information_Db model_patient_basic_information_db) {
        SQLiteDatabase db = this.getWritableDatabase();

        int id = model_patient_basic_information_db.getID();
        int parameterId = model_patient_basic_information_db.getPARAMETER_ID();
        int patient_diagnosisId = model_patient_basic_information_db.getPARAMETER_UNIT_ID();
        String input_value = model_patient_basic_information_db.getINPUT_VALUE();

        ContentValues value = new ContentValues();
        value.put(Model_Patient_Basic_Information_Db.COLUMN_ID, id);
        value.put(Model_Patient_Basic_Information_Db.COLUMN_PARAMETER_ID, parameterId);
        value.put(Model_Patient_Basic_Information_Db.COLUMN_PARAMETER_UNIT_ID, input_value);
        value.put(Model_Patient_Basic_Information_Db.COLUMN_INPUT_VALUE, patient_diagnosisId);

        long patientbasicInfo = db.insert(Model_Patient_Basic_Information_Db.PATIENT_DIAGNOSIS_BASICINFO_TABLE_NAME, null, value);
        db.close();
    }

    public List<Model_Patient_Basic_Information_Db> GetPatientBasicInfoList(String id) {
        List<Model_Patient_Basic_Information_Db> informationDbs = new ArrayList<>();
        String selectQuery = ("SELECT * FROM " + Model_Patient_Basic_Information_Db.PATIENT_DIAGNOSIS_BASICINFO_TABLE_NAME + " WHERE " + Model_Patient_Basic_Information_Db.COLUMN_ID + "='" + id + "'");
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            int count = cursor.getCount();
            Log.i("Patient_basic_count ", count + " ");
            do {
                Model_Patient_Basic_Information_Db diagnosisInfo = new Model_Patient_Basic_Information_Db();
                diagnosisInfo.setID(cursor.getInt(cursor.getColumnIndex(Model_Patient_Basic_Information_Db.COLUMN_ID)));
                diagnosisInfo.setPARAMETER_ID(cursor.getInt(cursor.getColumnIndex(Model_Patient_Basic_Information_Db.COLUMN_PARAMETER_ID)));
                diagnosisInfo.setPARAMETER_UNIT_ID(cursor.getInt(cursor.getColumnIndex(Model_Patient_Basic_Information_Db.COLUMN_PARAMETER_UNIT_ID)));
                diagnosisInfo.setINPUT_VALUE(cursor.getString(cursor.getColumnIndex(Model_Patient_Basic_Information_Db.COLUMN_INPUT_VALUE)));

                informationDbs.add(diagnosisInfo);

            } while (cursor.moveToNext());
        }
        db.close();
        return informationDbs;
    }

}
