package com.example.chart_android.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;

import com.example.chart_android.Activity.Activity_Dashboard;
import com.example.chart_android.R;
import com.google.android.material.appbar.AppBarLayout;

public class SecondFragment extends Fragment {

    private Toolbar toolbar;
    private TextView text_header;
    private AppBarLayout appBarLayout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_second, null);

        toolbar = ((Activity_Dashboard) getActivity()).findViewById(R.id.toolbar);
        text_header = ((Activity_Dashboard) getActivity()).findViewById(R.id.text_header);

       /* appBarLayout = ((Activity_Dashboard) getActivity()).findViewById(R.id.appbarlayout);
        appBarLayout.setMinimumHeight(200);

        toolbar.setMinimumHeight(250);*/
        text_header.setText("HEALTHe");

        return root;
    }
}
