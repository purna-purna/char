package com.example.chart_android.Storage;

public class SharedPreferenceFactory {

    private static SharedPreference sharedPreference;

    public static SharedPreference getSharedPreference() {
        if(sharedPreference == null) {
            sharedPreference = new SharedPreference();
        }
        return sharedPreference;
    }
}
