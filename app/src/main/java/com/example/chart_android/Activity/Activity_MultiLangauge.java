package com.example.chart_android.Activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chart_android.Adapter.Adapter_MultiLanguage;
import com.example.chart_android.R;
import com.example.chart_android.Storage.SharedPreferenceFactory;

import java.util.ArrayList;
import java.util.Arrays;

public class Activity_MultiLangauge extends Activity {

    private RecyclerView recy_language;
    private RelativeLayout layout_header;

    ArrayList str_Language = new ArrayList<>(Arrays.asList("English", "हिंदी","தமிழ்","ગુજરાતી","اردو","عربي","తెలుగు", "ಕನ್ನಡ", "বাংলা", "日本人"));
    ArrayList str_shot_lan = new ArrayList<>(Arrays.asList("en", "hi", "ta", "gu", "ur", "ar","te", "kn", "bn", "ja"));

    String lLangauge;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_multilanguage);

        try {
            lLangauge = getIntent().getStringExtra("IsLanguage");
            Log.i("lLangauge :", lLangauge);
        } catch (Exception e) {
            e.printStackTrace();
        }

        recy_language = findViewById(R.id.recy_language);
       /* GridLayoutManager gridLayoutManager = new GridLayoutManager(Activity_MultiLangauge.this, 2, GridLayoutManager.VERTICAL, false);
        recy_language.setLayoutManager(gridLayoutManager);*/
        recy_language.setHasFixedSize(true);
        recy_language.setLayoutManager(new LinearLayoutManager(Activity_MultiLangauge.this));

        Adapter_MultiLanguage customAdapter = new Adapter_MultiLanguage(Activity_MultiLangauge.this,
                str_Language, str_shot_lan, lLangauge);
        recy_language.setAdapter(customAdapter);
        customAdapter.notifyDataSetChanged();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        if (lLangauge.equals("IsLanguage")) {
            Intent intent = new Intent(Activity_MultiLangauge.this, Activity_SettingsInfo.class);
            startActivity(intent);
            finish();
        } else if (lLangauge.equals("IsFirstTime_Login")) {
            SharedPreferenceFactory.getSharedPreference().saveUserSelectedLanguage(Activity_MultiLangauge.this, "en");
            Intent intent = new Intent(Activity_MultiLangauge.this, Activity_Loginpage.class);
            startActivity(intent);
            finish();
        }

    }

}
