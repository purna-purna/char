package com.example.chart_android.Fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.example.chart_android.Activity.Activity_Dashboard;
import com.example.chart_android.R;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.NetworkUtils;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.tabs.TabLayout;
import com.mannan.translateapi.Language;
import com.mannan.translateapi.TranslateAPI;

import java.util.ArrayList;
import java.util.List;

public class Fragment_PatientEnrollment_Tab extends Fragment {
    public static TabLayout tabLayout;
    public static ViewPager viewPager;

    private Toolbar toolbar;
    private TextView text_header;

    public static int[] IstabSelectedIcons = {
            R.drawable.tab_one_blue,
            R.drawable.tab_two_blue,
            R.drawable.tab_three_blue};

    public static int[] IstabUnSelectedIcons = {
            R.drawable.tab_one_grey,
            R.drawable.tab_two_grey,
            R.drawable.tab_three_grey};

    public static int[] IsOpenFirstTimeTab = {
            R.drawable.tab_one_blue,
            R.drawable.tab_two_grey,
            R.drawable.tab_three_grey};

    public static int[] IsFilledTab = {
            R.drawable.tab_one_green,
            R.drawable.tab_two_green,
            R.drawable.tab_three_green};

    private String str_patientInfo = "", str_ContactInfo = "", str_UploadDocument = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_patientenrollment_tab, null);

        toolbar = ((Activity_Dashboard) getActivity()).findViewById(R.id.toolbar);
        text_header = ((Activity_Dashboard) getActivity()).findViewById(R.id.text_header);

        viewPager = (ViewPager) view.findViewById(R.id.viewPager_patientenrll);
        tabLayout = (TabLayout) view.findViewById(R.id.tab_layout_patient_enrll);

        if (!NetworkUtils.isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
            text_header.setText("Patient Enrollment");
            setupViewPager(viewPager,"Patient Information","Contact Information","Upload Documents");
            tabLayout.setupWithViewPager(viewPager);
            setupTabIcons();
        } else {
            text_header.setText("Patient Enrollment");
            setupViewPager(viewPager,"Patient Information","Contact Information","Upload Documents");
            tabLayout.setupWithViewPager(viewPager);
            setupTabIcons();
            // wothout connect this translator
            //TranslatePatientEnroll();
        }

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int tPosition = tab.getPosition();
                if (tPosition == 0) {
                    tabLayout.getTabAt(0).setIcon(IstabSelectedIcons[0]);
                    tabLayout.getTabAt(1).setIcon(IstabUnSelectedIcons[1]);
                    tabLayout.getTabAt(2).setIcon(IstabUnSelectedIcons[2]);
                    tabLayout.getTabAt(0).setIcon(IsFilledTab[0]);
                }
                if (tPosition == 1) {
                    tabLayout.getTabAt(1).setIcon(IstabSelectedIcons[1]);
                    tabLayout.getTabAt(0).setIcon(IstabUnSelectedIcons[0]);
                    tabLayout.getTabAt(2).setIcon(IstabUnSelectedIcons[2]);
                }
                if (tPosition == 2) {
                    tabLayout.getTabAt(2).setIcon(IstabSelectedIcons[2]);
                    tabLayout.getTabAt(0).setIcon(IstabUnSelectedIcons[0]);
                    tabLayout.getTabAt(1).setIcon(IstabUnSelectedIcons[1]);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });

        return view;
    }

    private void setupTabIcons() {
        tabLayout.getTabAt(0).setIcon(IsOpenFirstTimeTab[0]);
        tabLayout.getTabAt(1).setIcon(IsOpenFirstTimeTab[1]);
        tabLayout.getTabAt(2).setIcon(IsOpenFirstTimeTab[2]);
    }

    private void setupViewPager(ViewPager viewPager, String patientInfo, String contactInfo, String uploadDocument) {
        PatientEnrollmentAdapter adapter = new PatientEnrollmentAdapter(getActivity().getSupportFragmentManager());
        adapter.addFragment(new Fragment_Patient_Information(), patientInfo);
        adapter.addFragment(new Fragment_Patient_ContactInfo(), contactInfo);
        adapter.addFragment(new Fragment_DocumentsUpload(), uploadDocument);
        viewPager.setAdapter(adapter);
    }

    public class PatientEnrollmentAdapter extends FragmentStatePagerAdapter {
        private final List<Fragment> mFragmentList = new ArrayList<>();
        private final List<String> mFragmentTitleList = new ArrayList<>();

        public PatientEnrollmentAdapter(FragmentManager fm) {
            super(fm);
        }

        @Override
        public Fragment getItem(int position) {
            return mFragmentList.get(position);
        }

        @Override
        public int getCount() {
            return mFragmentList.size();
        }

        public void addFragment(Fragment fragment, String title) {
            mFragmentList.add(fragment);
            mFragmentTitleList.add(title);
        }

        @Override
        public CharSequence getPageTitle(int position) {
            return mFragmentTitleList.get(position);
        }
    }

    // language translator
    private void TranslatePatientEnroll() {
        TranslateAPI translateAPI = new TranslateAPI(Language.AUTO_DETECT, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(getActivity()),
                "Patient Information,Contact Information,Upload Documents,Patient Enrollment");

        translateAPI.setTranslateListener(new TranslateAPI.TranslateListener() {
            @Override
            public void onSuccess(String translatedText) {
                Log.i("EnrollTranslator :", translatedText);
                String strSplit[] = translatedText.split("[\\、,.]");
                str_patientInfo = strSplit[0];
                str_ContactInfo = strSplit[1];
                str_UploadDocument = strSplit[2];

                setupViewPager(viewPager,str_patientInfo,str_ContactInfo,str_UploadDocument);
                tabLayout.setupWithViewPager(viewPager);
                setupTabIcons();

                if (strSplit[3] != null) {
                    text_header.setText(strSplit[3]);
                }

            }

            @Override
            public void onFailure(String ErrorText) {

            }
        });
    }

}
