package com.example.chart_android.Models;

import java.util.ArrayList;

public class Model_Patient_Enrolled_List_Details {

    public Model_Patient_Enrolled_List_Details() {

    }

    public int status;
    public ArrayList<Data> data;

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public ArrayList<Data> getData() {
        return data;
    }

    public void setData(ArrayList<Data> data) {
        this.data = data;
    }

    public static class Data {

        public int getPATIENT_ID() {
            return PATIENT_ID;
        }

        public void setPATIENT_ID(int PATIENT_ID) {
            this.PATIENT_ID = PATIENT_ID;
        }

        public String getTITLE() {
            return TITLE;
        }

        public void setTITLE(String TITLE) {
            this.TITLE = TITLE;
        }

        public String getFIRST_NAME() {
            return FIRST_NAME;
        }

        public void setFIRST_NAME(String FIRST_NAME) {
            this.FIRST_NAME = FIRST_NAME;
        }

        public String getLAST_NAME() {
            return LAST_NAME;
        }

        public void setLAST_NAME(String LAST_NAME) {
            this.LAST_NAME = LAST_NAME;
        }

        public String getMOBILE() {
            return MOBILE;
        }

        public void setMOBILE(String MOBILE) {
            this.MOBILE = MOBILE;
        }

        public String getGENDER() {
            return GENDER;
        }

        public void setGENDER(String GENDER) {
            this.GENDER = GENDER;
        }

        public String getFATHER_SPOUSE_NAME() {
            return FATHER_SPOUSE_NAME;
        }

        public void setFATHER_SPOUSE_NAME(String FATHER_SPOUSE_NAME) {
            this.FATHER_SPOUSE_NAME = FATHER_SPOUSE_NAME;
        }

        public String getDOB() {
            return DOB;
        }

        public void setDOB(String DOB) {
            this.DOB = DOB;
        }

        public String getPINCODE() {
            return PINCODE;
        }

        public void setPINCODE(String PINCODE) {
            this.PINCODE = PINCODE;
        }

        public String getPROGRAM_ENROLLED() {
            return PROGRAM_ENROLLED;
        }

        public void setPROGRAM_ENROLLED(String PROGRAM_ENROLLED) {
            this.PROGRAM_ENROLLED = PROGRAM_ENROLLED;
        }

        public String getADDRESS_1() {
            return ADDRESS_1;
        }

        public void setADDRESS_1(String ADDRESS_1) {
            this.ADDRESS_1 = ADDRESS_1;
        }

        public String getADDRESS_2() {
            return ADDRESS_2;
        }

        public void setADDRESS_2(String ADDRESS_2) {
            this.ADDRESS_2 = ADDRESS_2;
        }

        public String getCREATED_AT() {
            return CREATED_AT;
        }

        public void setCREATED_AT(String CREATED_AT) {
            this.CREATED_AT = CREATED_AT;
        }

        public String getPROFILE_IMAGE() {
            return PROFILE_IMAGE;
        }

        public void setPROFILE_IMAGE(String PROFILE_IMAGE) {
            this.PROFILE_IMAGE = PROFILE_IMAGE;
        }

        public String getCOUNTRY() {
            return COUNTRY;
        }

        public void setCOUNTRY(String COUNTRY) {
            this.COUNTRY = COUNTRY;
        }

        public String getSTATE() {
            return STATE;
        }

        public void setSTATE(String STATE) {
            this.STATE = STATE;
        }

        public String getDISTRICT() {
            return DISTRICT;
        }

        public void setDISTRICT(String DISTRICT) {
            this.DISTRICT = DISTRICT;
        }

        public String getCITY() {
            return CITY;
        }

        public void setCITY(String CITY) {
            this.CITY = CITY;
        }

        public int getREGISTRATION_ID() {
            return REGISTRATION_ID;
        }

        public void setREGISTRATION_ID(int REGISTRATION_ID) {
            this.REGISTRATION_ID = REGISTRATION_ID;
        }

        public int PATIENT_ID;
        public String TITLE;
        public String FIRST_NAME;
        public String LAST_NAME;
        public String MOBILE;
        public String GENDER;
        public String FATHER_SPOUSE_NAME;
        public String DOB;
        public String PINCODE;
        public String PROGRAM_ENROLLED;
        public String ADDRESS_1;
        public String ADDRESS_2;
        public String CREATED_AT;
        public int REGISTRATION_ID;
        public String PROFILE_IMAGE;
        public String COUNTRY;
        public String STATE;
        public String DISTRICT;
        public String CITY;
    }
}
