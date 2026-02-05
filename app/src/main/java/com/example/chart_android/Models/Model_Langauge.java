package com.example.chart_android.Models;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Model_Langauge {

    @SerializedName("Text")
    @Expose
    public String Text;

    public String getText() {
        return Text;
    }

    public void setText(String text) {
        Text = text;
    }

}
