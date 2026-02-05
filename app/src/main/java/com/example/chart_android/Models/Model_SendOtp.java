package com.example.chart_android.Models;

public class Model_SendOtp {

    public int otp_type;
    public int otp;

    public Integer getOtp() {
        return otp;
    }

    public void setOtp(int otp) {
        this.otp = otp;
    }

    public Model_SendOtp(int otp_type, int otp) {
        this.otp_type = otp_type;
        this.otp = otp;
    }

    public Integer getOtp_type() {
        return otp_type;
    }

    public void setOtp_type(int otp_type) {
        this.otp_type = otp_type;
    }

}
