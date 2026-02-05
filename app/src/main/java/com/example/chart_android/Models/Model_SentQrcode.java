package com.example.chart_android.Models;

import com.google.gson.Gson;
import com.google.gson.JsonParser;

public class Model_SentQrcode {
    public String code;

    public Model_SentQrcode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public ModelQRPackageInfo getPackageInfo() {
        Gson gson = new Gson();
        return gson.fromJson(this.code, ModelQRPackageInfo.class);
    }

    public void setCode(String code) {
        this.code = code;
    }
}


