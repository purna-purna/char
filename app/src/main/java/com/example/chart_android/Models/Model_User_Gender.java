package com.example.chart_android.Models;

import java.util.ArrayList;

public class Model_User_Gender {

    public int status;
    ArrayList<Gender_Data> gender_data;

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public ArrayList<Gender_Data> getGender_data() {
        return gender_data;
    }

    public void setGender_data(ArrayList<Gender_Data> gender_data) {
        this.gender_data = gender_data;
    }

    public class Gender_Data {
        public int ID;
        public String GENDER;

        public int getID() {
            return ID;
        }

        public void setID(int ID) {
            this.ID = ID;
        }

        public String getGENDER() {
            return GENDER;
        }

        public void setGENDER(String GENDER) {
            this.GENDER = GENDER;
        }

    }
}
