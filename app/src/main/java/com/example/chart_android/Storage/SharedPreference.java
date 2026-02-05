package com.example.chart_android.Storage;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import android.util.Log;

import com.example.chart_android.Models.Model_LoginCredentials;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_Patient_EnrollPost;
import com.example.chart_android.Models.Model_SendLoginUserDetails;
import com.example.chart_android.Models.Model_Userdetails;
import com.example.chart_android.Models.Model_VitalZDeviceGetInfo;
import com.google.gson.Gson;

public class SharedPreference {

    private static final String PREF_NAME = "ChartPref";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_LANGUAGE = "Language";
    private static final String KEY_FIRSTANDLASTNAME = "firstlastname";
    private static final String KEY_PATIENTENROLL = "patientenroll";
    private static final String KEY_USERDETAILS = "userdetails";
    private static final String KEY_VALIDATEUSER = "userLoginOrNot";
    private static final String KEY_VITALZDEVICE = "VitalZdevice";
    private static final String KEY_FIRST_TIME_ASKENROLL = "QuickEnroll";

    public void saveUserLogin(Context context, Model_LoginCredentials loginCredentials) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        Gson gson = new Gson();
        String userStr = gson.toJson(loginCredentials, Model_LoginCredentials.class);

        editor.putString(KEY_USERNAME, userStr);
        editor.apply();
        editor.commit();
    }

    public void saveVitalDevice(Context context, Model_VitalZDeviceGetInfo info) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        Gson gson = new Gson();
        String userStr = gson.toJson(info, Model_VitalZDeviceGetInfo.class);
        editor.putString(KEY_USERNAME, userStr);
        editor.apply();
        editor.commit();
    }

    public Model_LoginCredentials getUserLogin(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String userStr = sharedPreferences.getString(KEY_USERNAME, null);

        Gson gson = new Gson();
        return gson.fromJson(userStr, Model_LoginCredentials.class);
    }

    public void saveUserSelectedLanguage(Context context, String strLan) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_LANGUAGE, strLan);
        editor.apply();
        editor.commit();
    }

    public String getSelectedLanguage(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sharedPreferences.getString(KEY_LANGUAGE, null);
    }

    public void SaveUserDetails(Context context, Model_LoginUserDetails userDetails) {
        SharedPreferences preference = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preference.edit();
        Gson gson = new Gson();
        String userStr = gson.toJson(userDetails, Model_LoginUserDetails.class);

        editor.putString(KEY_FIRSTANDLASTNAME, userStr);
        editor.apply();
        editor.commit();
    }

    public Model_LoginUserDetails GetUserDetails(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String userStr = sharedPreferences.getString(KEY_FIRSTANDLASTNAME, null);

        Gson gson = new Gson();
        return gson.fromJson(userStr, Model_LoginUserDetails.class);
    }

    public void SavePatientEnrollmentDetails(Context context, Model_Patient_EnrollPost.Patient_Data patient_data) {
        SharedPreferences preference = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preference.edit();
        Gson gson = new Gson();
        String userStr = gson.toJson(patient_data, Model_Patient_EnrollPost.Patient_Data.class);

        editor.putString(KEY_PATIENTENROLL, userStr);
        editor.apply();
        editor.commit();
    }

    public Model_Patient_EnrollPost.Patient_Data GetPatientEnrollDetails(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String userStr = sharedPreferences.getString(KEY_PATIENTENROLL, null);

        Gson gson = new Gson();
        return gson.fromJson(userStr, Model_Patient_EnrollPost.Patient_Data.class);
    }

    // user details stored while getting them details to patient enroll & consent screen
    public void SaveUserDetailsInfo(Context context, Model_Userdetails.UserData userData) {
        SharedPreferences preference = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preference.edit();
        Gson gson = new Gson();
        String userStr = gson.toJson(userData, Model_Userdetails.UserData.class);

        editor.putString(KEY_USERDETAILS, userStr);
        editor.apply();
        editor.commit();
    }

    public Model_Userdetails.UserData GetUserDetailsInfo(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String userStr = sharedPreferences.getString(KEY_USERDETAILS, null);

        Gson gson = new Gson();
        return gson.fromJson(userStr, Model_Userdetails.UserData.class);
    }

    // test recall the login api while user click the resend otp
    public void SendUserInfo(Context context, Model_SendLoginUserDetails loginUserDetails) {
        SharedPreferences preference = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preference.edit();
        Gson gson = new Gson();
        String userStr = gson.toJson(loginUserDetails, Model_SendLoginUserDetails.class);

        editor.putString(KEY_VALIDATEUSER, userStr);
        editor.apply();
        editor.commit();
    }

    // test recall the login api while user click the resend otp
    public Model_SendLoginUserDetails GetUserInfo(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String userStr = sharedPreferences.getString(KEY_VALIDATEUSER, null);

        Gson gson = new Gson();
        return gson.fromJson(userStr, Model_SendLoginUserDetails.class);
    }

    public void saveVitalDevice(Context context, Model_VitalZDeviceGetInfo.Data data) {
        SharedPreferences preference = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preference.edit();
        Gson gson = new Gson();
        String userStr = gson.toJson(data, Model_VitalZDeviceGetInfo.Data.class);
        editor.putString(KEY_VITALZDEVICE, userStr);
        editor.apply();
        editor.commit();
    }

    public Model_VitalZDeviceGetInfo.Data getVitalZDevice(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String userStr = sharedPreferences.getString(KEY_VITALZDEVICE, null);

        Gson gson = new Gson();
        return gson.fromJson(userStr, Model_VitalZDeviceGetInfo.Data.class);
    }

    public void SetFirstTimeQuickEnroll(Context context, String isEnroll) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_FIRST_TIME_ASKENROLL, isEnroll);
        editor.apply();
        editor.commit();
    }

    public String GetFirstTimeQuickEnroll(Context context){
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sharedPreferences.getString(KEY_FIRST_TIME_ASKENROLL, null);
    }

    public void clearAll(Context context) {
        Log.i("sharedPref", "clearAll");
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        editor.remove(KEY_USERNAME);
        editor.remove(KEY_VALIDATEUSER);
        editor.apply();
        editor.commit();
    }

}
