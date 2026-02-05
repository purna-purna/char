package com.example.chart_android.Models;

public class Model_ExtendedSession {
    public int status;
    public String message;
    public String token;
    public String expiry_at;

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getExpiry_at() {
        return expiry_at;
    }

    public void setExpiry_at(String expiry_at) {
        this.expiry_at = expiry_at;
    }
}
