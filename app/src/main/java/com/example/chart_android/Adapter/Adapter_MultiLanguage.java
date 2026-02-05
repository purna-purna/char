package com.example.chart_android.Adapter;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chart_android.Activity.Activity_Dashboard;
import com.example.chart_android.Activity.Activity_Loginpage;
import com.example.chart_android.Activity.Activity_QRCode_Scan;
import com.example.chart_android.Activity.Activity_SettingsInfo;
import com.example.chart_android.Models.Model_Langauge;
import com.example.chart_android.Models.Model_LanguageTranslate;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiClient;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.google.gson.Gson;
import com.mannan.translateapi.Language;
import com.mannan.translateapi.TranslateAPI;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Adapter_MultiLanguage extends RecyclerView.Adapter<Adapter_MultiLanguage.MyViewHolder> {

    Context context;
    ArrayList str_language, str_shot_lan;

    String lLanguage = "";
    public int mSelectedItem = -1;
    char ch;
    int index;
    String IsFirstTimeOrChangeLAnguage;

    public Adapter_MultiLanguage(Context context, ArrayList str_language, ArrayList str_shot_lan
            , String IsFirstTimeOrChangeLAnguage) {
        this.context = context;
        this.str_language = str_language;
        this.str_shot_lan = str_shot_lan;
        this.IsFirstTimeOrChangeLAnguage = IsFirstTimeOrChangeLAnguage;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_translate_language, parent, false);
        MyViewHolder vh = new MyViewHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder holder, final int position) {

        // holder.txt_lang_tittle.setText(str_language.get(position).toString().charAt(0));
        ch = str_language.get(position).toString().charAt(0);
        Log.i("Data :", String.valueOf(ch));
        holder.txt_first_letter.setText("" + ch);
        holder.txt_lang_tittle.setText(str_language.get(position).toString());

        //holder.radioButton.setChecked(position == mSelectedItem);

        holder.layout_language.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                index = position;
                radioclick_method(holder.getAdapterPosition(), IsFirstTimeOrChangeLAnguage);
            }
        });

        if (index == position) {
            holder.txt_lang_tittle.setTextColor(context.getResources().getColor(R.color.color_darkblue));
            holder.txt_first_letter.setTextColor(context.getResources().getColor(R.color.color_darkblue));
        }

    }

    @Override
    public int getItemCount() {
        return str_language.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        private TextView txt_lang_tittle, txt_first_letter;
        private RadioButton radioButton;
        private LinearLayout layout_language;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            txt_lang_tittle = (TextView) itemView.findViewById(R.id.txt_lang_tittle);
            txt_first_letter = (TextView) itemView.findViewById(R.id.txt_first_letter);
            radioButton = (RadioButton) itemView.findViewById(R.id.radioButton);
            layout_language = (LinearLayout) itemView.findViewById(R.id.layout_language);

            View.OnClickListener clickListener = new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    radioclick_method(getAdapterPosition(), IsFirstTimeOrChangeLAnguage);
                }
            };
            itemView.setOnClickListener(clickListener);
            //radioButton.setOnClickListener(clickListener);
        }
    }

    private void radioclick_method(int adapterPosition, String IsFirstTimeOrChangeLAnguage) {
        mSelectedItem = adapterPosition;
        notifyDataSetChanged();
        lLanguage = str_shot_lan.get(mSelectedItem).toString();
        //  save user selected langauge
        Log.i("Saved_lan :", lLanguage);
        SharedPreferenceFactory.getSharedPreference().saveUserSelectedLanguage(context, lLanguage);
            if(IsFirstTimeOrChangeLAnguage.equals("IsLanguage")){
                Intent intent = new Intent(context, Activity_SettingsInfo.class);
                context.startActivity(intent);
                ((Activity) context).finish();
            }else if(IsFirstTimeOrChangeLAnguage.equals("IsFirstTime_Login")){
                Intent intent = new Intent(context, Activity_Loginpage.class);
                context.startActivity(intent);
                ((Activity) context).finish();
            }
    }

}
