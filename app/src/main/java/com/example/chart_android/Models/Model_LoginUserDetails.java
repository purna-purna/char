package com.example.chart_android.Models;

public class Model_LoginUserDetails {

    public Integer status;
    public String message;
    public String token;
    public String expiry_at;

    public Data data;

    public static class Data {

        private String first_name;
        private String last_name;
        private String mobile_number;
        private String organization_name;

        public String getFirst_name() {
            return first_name;
        }

        public String getMobile_number() {
            return mobile_number;
        }

        public void setMobile_number(String mobile_number) {
            this.mobile_number = mobile_number;
        }

        public void setFirst_name(String first_name) {
            this.first_name = first_name;
        }

        public String getLast_name() {
            return last_name;
        }

        public void setLast_name(String last_name) {
            this.last_name = last_name;
        }

        public String getOrganization_name() {
            return organization_name;
        }

        public void setOrganization_name(String organization_name) {
            this.organization_name = organization_name;
        }
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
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

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public String getExpiry_at() {
        return expiry_at;
    }

    public void setExpiry_at(String expiry_at) {
        this.expiry_at = expiry_at;
    }
}
