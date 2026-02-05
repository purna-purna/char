package com.example.chart_android.Models;

public class Model_Question_NoData {
    public int ID;
    public String QUESTION;
    public int IS_REQUIRED;
    public String INPUT_TYPE;
    public String strId;
    public String strAnswer;

    public String getStrId() {
        return strId;
    }

    public void setStrId(String strId) {
        this.strId = strId;
    }

    public String getStrAnswer() {
        return strAnswer;
    }

    public void setStrAnswer(String strAnswer) {
        this.strAnswer = strAnswer;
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
