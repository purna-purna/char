package com.example.chart_android.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.chart_android.R;

import java.util.ArrayList;

public class CustomSpinnerAdapter extends BaseAdapter {
    Context context;
    int flags[];
    ArrayList<String> user_gender;

    public CustomSpinnerAdapter(Context applicationContext, int flags[], ArrayList<String> user_gender) {
        this.context = applicationContext;
        this.flags = flags;
        this.user_gender = user_gender;
    }

    @Override
    public int getCount() {
        return user_gender.size();
    }

    @Override
    public Object getItem(int position) {
        return null;
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.custom_spinner_adapter, parent, false);
        ImageView icon = (ImageView) view.findViewById(R.id.imageView);
        TextView names = (TextView) view.findViewById(R.id.textView);
        icon.setImageResource(flags[position]);
        names.setText(user_gender.get(position));
        return view;
    }
}
