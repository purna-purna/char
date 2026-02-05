package com.example.chart_android.Utils;

import com.example.chart_android.Models.Field_Data_New;
import com.example.chart_android.Models.Form_Data_New;
import com.example.chart_android.Models.Model_Basic_info_post;
import com.example.chart_android.Models.Model_Diagnosis_JoinInfo;
import com.example.chart_android.Models.Model_FilterDiagnosisDetailsReport;
import com.example.chart_android.Models.Model_GetDiagnosisParameter;
import com.example.chart_android.Models.Model_LoginCredentials;
import com.example.chart_android.Models.Model_Question_Answer;
import com.example.chart_android.Models.Model_health_outcome_calculator;
import com.example.chart_android.Models.Model_temp_diagnosis_details;

import java.util.ArrayList;
import java.util.HashMap;

public class Constant {
    public static String IsFilledTabOrnot = "";
    public static String IsFilledTabTwo = "";
    public static final String TAG = "Health Care";
    public static int str_titleId = 0;
    public static String str_fname = "";
    public static String str_lname = "";
    public static String str_fatherName = "";
    public static String str_address_1 ="";
    public static int str_genderId = 0;
    public static String str_email ="";
    public static String str_dob;
    public static int str_progranEnId=0;
    public static String childIcon = "";

    public static Model_LoginCredentials model_loginCredentials;

    public static ArrayList<Model_GetDiagnosisParameter.FormDdata> model_diagnosis_joinInfo;
    public ArrayList<Field_Data_New> arrayList_field;
    public static ArrayList<String> valueList = new ArrayList<>();
    public static ArrayList<String> parameterList = new ArrayList<>();
    public static ArrayList<String> UnitList = new ArrayList<>();
    public static Model_Diagnosis_JoinInfo diagnosis_joinInfo = new Model_Diagnosis_JoinInfo();
    public static Model_Basic_info_post model_basic_info_post = new Model_Basic_info_post();

    public static Form_Data_New form_data_new = new Form_Data_New();
    public static ArrayList<Form_Data_New> array_form = new ArrayList<>();

    public static String PatienId="";

    public static ArrayList<Model_FilterDiagnosisDetailsReport.DataReport.DATA> ldata;

    public static ArrayList<Model_GetDiagnosisParameter.FormDdata.Fields> fieldsArrayList = new ArrayList<>();
    public static ArrayList<Model_GetDiagnosisParameter.FormDdata> form_Title = new ArrayList<>();

    public static ArrayList<String> diagnosis_subDivision_Name = new ArrayList<>();
    public static ArrayList<String> diagnosisTitle = new ArrayList<>();

    public static String IsPatientEnrolList="";

    public static ArrayList<Integer> enableFetchForIds = new ArrayList();
    public static HashMap<Integer, String> calibrationStringMap = new HashMap();

    //basic info details stored
    public static ArrayList<String> str_basic_Data = new ArrayList<>();

    public static ArrayList<Model_temp_diagnosis_details.Data.DATA> paramPrintTest = new ArrayList<>();

    //questionnarie
    public static ArrayList<Model_Question_Answer> questionAnswers = new ArrayList();

    public static Model_health_outcome_calculator.Data str_data;

}
