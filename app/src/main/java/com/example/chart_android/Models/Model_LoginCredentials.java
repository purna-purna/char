package com.example.chart_android.Models;

public class Model_LoginCredentials {

    private String UserName;
    private String Password;
    private String AccessCode;

    public Model_LoginCredentials(String userName, String password, String accessCode) {
        UserName = userName;
        Password = password;
        AccessCode = accessCode;
    }

    public String getUserName() {
        return UserName;
    }

    public void setUserName(String userName) {
        UserName = userName;
    }

    public String getPassword() {
        return Password;
    }

    public void setPassword(String password) {
        Password = password;
    }

    public String getAccessCode() {
        return AccessCode;
    }

    public void setAccessCode(String accessCode) {
        AccessCode = accessCode;
    }
}
