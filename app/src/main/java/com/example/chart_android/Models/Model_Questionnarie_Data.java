package com.example.chart_android.Models;

import java.util.ArrayList;

public class Model_Questionnarie_Data {
    public int ID;
    public String QUESTION;
    public int IS_REQUIRED;
    public String INPUT_TYPE;
    public int CATEGORY_ID;
    public String QUESTION_CATEGORY;
    public String QUESTION_NEXT_YES;
    public String QUESTION_NEXT_NO;
    public boolean isExpand = false;
    public ArrayList<Model_Question_YesData> QUESTION_NEXT_YES_DATA;
    public ArrayList<Model_Question_NoData> QUESTION_NEXT_NO_DATA;

    public boolean isExpand() {
        return isExpand;
    }

    public void setExpand(boolean expand) {
        isExpand = expand;
    }

    public ArrayList<Model_Question_NoData> getQUESTION_NEXT_NO_DATA() {
        return QUESTION_NEXT_NO_DATA;
    }

    public void setQUESTION_NEXT_NO_DATA(ArrayList<Model_Question_NoData> QUESTION_NEXT_NO_DATA) {
        this.QUESTION_NEXT_NO_DATA = QUESTION_NEXT_NO_DATA;
    }

    public ArrayList<Model_Question_YesData> getQUESTION_NEXT_YES_DATA() {
        return QUESTION_NEXT_YES_DATA;
    }

    public void setQUESTION_NEXT_YES_DATA(ArrayList<Model_Question_YesData> QUESTION_NEXT_YES_DATA) {
        this.QUESTION_NEXT_YES_DATA = QUESTION_NEXT_YES_DATA;
    }

    public int getCATEGORY_ID() {
        return CATEGORY_ID;
    }

    public void setCATEGORY_ID(int CATEGORY_ID) {
        this.CATEGORY_ID = CATEGORY_ID;
    }

    public String getQUESTION_CATEGORY() {
        return QUESTION_CATEGORY;
    }

    public void setQUESTION_CATEGORY(String QUESTION_CATEGORY) {
        this.QUESTION_CATEGORY = QUESTION_CATEGORY;
    }

    public String getQUESTION_NEXT_YES() {
        return QUESTION_NEXT_YES;
    }

    public void setQUESTION_NEXT_YES(String QUESTION_NEXT_YES) {
        this.QUESTION_NEXT_YES = QUESTION_NEXT_YES;
    }

    public String getQUESTION_NEXT_NO() {
        return QUESTION_NEXT_NO;
    }

    public void setQUESTION_NEXT_NO(String QUESTION_NEXT_NO) {
        this.QUESTION_NEXT_NO = QUESTION_NEXT_NO;
    }

    public int getID() {
        return ID;
    }

    public void setID(int ID) {
        this.ID = ID;
    }

    public String getQUESTION() {
        return QUESTION;
    }

    public void setQUESTION(String QUESTION) {
        this.QUESTION = QUESTION;
    }

    public int getIS_REQUIRED() {
        return IS_REQUIRED;
    }

    public void setIS_REQUIRED(int IS_REQUIRED) {
        this.IS_REQUIRED = IS_REQUIRED;
    }

    public String getINPUT_TYPE() {
        return INPUT_TYPE;
    }

    public void setINPUT_TYPE(String INPUT_TYPE) {
        this.INPUT_TYPE = INPUT_TYPE;
    }

}
