package com.example.chart_android.Models;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;

public class Model_LanguageTranslate {

    @SerializedName("translations")
    @Expose
    public ArrayList<Model_Translations> translations;

    public ArrayList<Model_Translations> getTranslations() {
        return translations;
    }

    public void setTranslations(ArrayList<Model_Translations> translations) {
        this.translations = translations;
    }

}
