package com.example.chart_android.Fragment;

import android.app.ProgressDialog;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.chart_android.Models.Model_CommonResponse;
import com.example.chart_android.Models.Model_Country;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_PatientEnrollment;
import com.example.chart_android.Models.Model_Patient_EnrollPost;
import com.example.chart_android.Models.Model_StateList;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiClient;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.Constant;
import com.example.chart_android.Utils.NetworkUtils;
import com.google.gson.Gson;
import com.mannan.translateapi.Language;
import com.mannan.translateapi.TranslateAPI;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static com.example.chart_android.Fragment.Fragment_PatientEnrollment_Tab.IsFilledTab;
import static com.example.chart_android.Fragment.Fragment_PatientEnrollment_Tab.IstabSelectedIcons;
import static com.example.chart_android.Fragment.Fragment_PatientEnrollment_Tab.IstabUnSelectedIcons;
import static com.example.chart_android.Fragment.Fragment_PatientEnrollment_Tab.tabLayout;
import static com.example.chart_android.Fragment.Fragment_PatientEnrollment_Tab.viewPager;
import static com.example.chart_android.Utils.Constant.str_address_1;
import static com.example.chart_android.Utils.Constant.str_dob;
import static com.example.chart_android.Utils.Constant.str_email;
import static com.example.chart_android.Utils.Constant.str_fatherName;
import static com.example.chart_android.Utils.Constant.str_fname;
import static com.example.chart_android.Utils.Constant.str_genderId;
import static com.example.chart_android.Utils.Constant.str_lname;
import static com.example.chart_android.Utils.Constant.str_progranEnId;
import static com.example.chart_android.Utils.Constant.str_titleId;

public class Fragment_Patient_ContactInfo extends Fragment implements View.OnClickListener {

    private TextView txt_patient_country, txt_patient_state, txt_patient_district, txt_patient_city,
            txt_patient_pincode, txt_patient_mobileno, txt_patient_alternate_mobileno, txt_patient_enrollment_remarks,
            txt_contactinfo, txt_step;

    private Spinner spn_patient_country, spn_patient_state, spn_patient_district, spn_patient_city;

    private EditText edt_patient_pincode, edt_patient_mobileno, edt_patient_alernate_mobileno, edt_patient_enrllomentremarks;

    private LinearLayout layout_spn_country, layout_spn_state, layout_spn_district, layout_spn_city;

    private Button btn_patient_enrll_rest, btn_patient_enrll_next;

    ApiInterface api_service_new;

    ArrayList<Model_Country.Data> model_countries;
    ArrayList<Model_StateList.Data> model_stateList;
    ArrayList<Model_StateList.Data> model_districtList;
    ArrayList<Model_StateList.Data> model_cityList;
    ArrayList<String> countryName = new ArrayList<>();
    ArrayList<Integer> countryId = new ArrayList<>();
    ArrayList<String> stateName = new ArrayList<>();
    ArrayList<Integer> stateId = new ArrayList<>();
    ArrayList<String> cityname = new ArrayList<>();
    ArrayList<Integer> cityId = new ArrayList<>();
    ArrayList<String> districtname = new ArrayList<>();
    ArrayList<Integer> districtId = new ArrayList<>();

    String spn_country = "", spn_state = "", spn_district = "", spn_cityName = "";
    int spn_countryNameId = 0, spn_stateId = 0, spn_districtId = 0, spn_cityId = 0;

    boolean isFlag = false;

    Model_Patient_EnrollPost.Patient_Data patient_data;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_patient_contactinformation, null);

        if (!NetworkUtils.isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
        } else {
            TranslatePatientContact();
        }

        InitView(root);

        return root;
    }

    private void InitView(View root) {

        txt_step = root.findViewById(R.id.txt_step);
        txt_contactinfo = root.findViewById(R.id.txt_contactinfo);
        txt_patient_country = root.findViewById(R.id.txt_patient_country);
        spn_patient_country = root.findViewById(R.id.spn_patient_country);

        txt_patient_state = root.findViewById(R.id.txt_patient_state);
        spn_patient_state = root.findViewById(R.id.spn_patient_state);

        txt_patient_district = root.findViewById(R.id.txt_patient_district);
        spn_patient_district = root.findViewById(R.id.spn_patient_district);

        txt_patient_city = root.findViewById(R.id.txt_patient_city);
        spn_patient_city = root.findViewById(R.id.spn_patient_city);

        txt_patient_pincode = root.findViewById(R.id.txt_patient_pincode);
        edt_patient_pincode = root.findViewById(R.id.edt_patient_pincode);

        txt_patient_mobileno = root.findViewById(R.id.txt_patient_mobileno);
        edt_patient_mobileno = root.findViewById(R.id.edt_patient_mobileno);

        txt_patient_alternate_mobileno = root.findViewById(R.id.txt_patient_alternate_mobileno);
        edt_patient_alernate_mobileno = root.findViewById(R.id.edt_patient_alernate_mobileno);

        txt_patient_enrollment_remarks = root.findViewById(R.id.txt_patient_enrollment_remarks);
        edt_patient_enrllomentremarks = root.findViewById(R.id.edt_patient_enrllomentremarks);

        btn_patient_enrll_rest = root.findViewById(R.id.btn_patient_enrll_rest);
        btn_patient_enrll_next = root.findViewById(R.id.btn_patient_enrllcontact_next);

        layout_spn_country = root.findViewById(R.id.layout_spn_country);
        layout_spn_state = root.findViewById(R.id.layout_spn_state);
        layout_spn_district = root.findViewById(R.id.layout_spn_district);
        layout_spn_city = root.findViewById(R.id.layout_spn_city);

        btn_patient_enrll_rest.setOnClickListener(this);
        btn_patient_enrll_next.setOnClickListener(this);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (Constant.IsFilledTabOrnot.equals("onetab")) {
                    Log.v("Changed", Constant.IsFilledTabOrnot);
                    Constant.IsFilledTabOrnot = "";
                    viewPager.setCurrentItem(1);
                    tabLayout.getTabAt(1).setIcon(IstabSelectedIcons[1]);
                    tabLayout.getTabAt(0).setIcon(IsFilledTab[0]);
                    tabLayout.getTabAt(2).setIcon(IstabUnSelectedIcons[2]);
                }
            }
        }, 100);

        GetCountryListApi();

        spn_patient_country.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                spn_country = spn_patient_country.getSelectedItem().toString();
                spn_countryNameId = countryId.get(position);
                Log.i("Spn_country ", spn_country + " " + spn_countryNameId);
                GetStateListApi(String.valueOf(spn_countryNameId));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        spn_patient_state.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                spn_state = spn_patient_state.getSelectedItem().toString();
                spn_stateId = stateId.get(position);
                Log.i("Spn_state ", spn_state + " " + spn_stateId);
                GetDistrictListApi(String.valueOf(spn_stateId));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        spn_patient_district.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                spn_district = spn_patient_district.getSelectedItem().toString();
                spn_districtId = districtId.get(position);
                Log.i("Spn_district ", spn_district + " " + spn_districtId);
                GetCityListApi(String.valueOf(spn_districtId));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        spn_patient_city.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                spn_cityName = spn_patient_city.getSelectedItem().toString();
                spn_cityId = cityId.get(position);
                Log.i("Spn_city ", spn_cityName + " " + spn_cityId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btn_patient_enrll_rest) {
            edt_patient_mobileno.setText("");
            edt_patient_pincode.setText("");
            edt_patient_alernate_mobileno.setText("");
            edt_patient_enrllomentremarks.setText("");
            Toast.makeText(getActivity(), "Rest Successfully.", Toast.LENGTH_SHORT).show();
        } else if (v.getId() == R.id.btn_patient_enrllcontact_next) {
            if (spn_country != null) {
                txt_patient_country.setTextColor(getResources().getColor(R.color.color_black));
                layout_spn_country.setBackground(getResources().getDrawable(R.drawable.edt_patient_selected));
                int padding = getResources().getDimensionPixelOffset(R.dimen.margin_top);
                layout_spn_country.setPadding(padding, padding, padding, padding);
            } else {
                Toast.makeText(getActivity(), "Please select the country", Toast.LENGTH_SHORT).show();
            }

            if (spn_state != null) {
                txt_patient_state.setTextColor(getResources().getColor(R.color.color_black));
                layout_spn_state.setBackground(getResources().getDrawable(R.drawable.edt_patient_selected));
                int padding = getResources().getDimensionPixelOffset(R.dimen.margin_top);
                layout_spn_state.setPadding(padding, padding, padding, padding);
            } else {
                Toast.makeText(getActivity(), "Please select the state", Toast.LENGTH_SHORT).show();
            }

            if (spn_district != null) {
                txt_patient_district.setTextColor(getResources().getColor(R.color.color_black));
                layout_spn_district.setBackground(getResources().getDrawable(R.drawable.edt_patient_selected));
                int padding = getResources().getDimensionPixelOffset(R.dimen.margin_top);
                layout_spn_district.setPadding(padding, padding, padding, padding);
            } else {
                Toast.makeText(getActivity(), "Please select the district", Toast.LENGTH_SHORT).show();
            }

            if (spn_cityName != null) {
                txt_patient_city.setTextColor(getResources().getColor(R.color.color_black));
                layout_spn_city.setBackground(getResources().getDrawable(R.drawable.edt_patient_selected));
                int padding = getResources().getDimensionPixelOffset(R.dimen.margin_top);
                layout_spn_city.setPadding(padding, padding, padding, padding);
            } else {
                Toast.makeText(getActivity(), "Please select the city", Toast.LENGTH_SHORT).show();
            }

            if (edt_patient_pincode.getText().toString().trim().length() == 0 || edt_patient_pincode.getText().toString().isEmpty()) {
                isFlag = true;
                IsSelectedEditTextField(edt_patient_pincode, txt_patient_pincode, "Pincode should not empty");
            } else if (edt_patient_pincode.getText().toString().trim().length() < 6) {
                isFlag = true;
                IsSelectedEditTextField(edt_patient_pincode, txt_patient_pincode, "Please enter 6 digit pin code");
            } else {
                isFlag = false;
                IsSelectedEditTextField(edt_patient_pincode, txt_patient_pincode, "Success");
            }

            if (edt_patient_mobileno.getText().toString().trim().length() == 0 || edt_patient_mobileno.getText().toString().isEmpty()) {
                isFlag = true;
                IsSelectedEditTextField(edt_patient_mobileno, txt_patient_mobileno, "Mobile number should not empty");
            } else if (edt_patient_mobileno.getText().toString().length() < 10) {
                isFlag = true;
                IsSelectedEditTextField(edt_patient_mobileno, txt_patient_mobileno, "Please enter 10 digit mobile number");
            } else {
                isFlag = false;
                IsSelectedEditTextField(edt_patient_mobileno, txt_patient_mobileno, "Success");
            }

            if (!isFlag) {
                Model_LoginUserDetails userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(getActivity());

                String pincode = edt_patient_pincode.getText().toString();
                String mobile = edt_patient_mobileno.getText().toString();
                String altermobile = edt_patient_alernate_mobileno.getText().toString();

                Model_PatientEnrollment model_patientEnrollment = new Model_PatientEnrollment();
                model_patientEnrollment.setTitle_id(str_titleId);
                model_patientEnrollment.setFirst_name(str_fname);
                model_patientEnrollment.setLast_name(str_lname);
                model_patientEnrollment.setFather_spouse_name(str_fatherName);
                model_patientEnrollment.setGender_id(str_genderId);
                model_patientEnrollment.setEmail(str_email);
                model_patientEnrollment.setDob(str_dob);
                model_patientEnrollment.setProgram_enrolled_id(str_progranEnId);
                model_patientEnrollment.setAddress_1(str_address_1);
                model_patientEnrollment.setAddress_2("");
                model_patientEnrollment.setState_id(spn_stateId);
                model_patientEnrollment.setDistrict_id(spn_districtId);
                model_patientEnrollment.setCity_id(spn_cityId);
                model_patientEnrollment.setPincode(Integer.parseInt(pincode));
                model_patientEnrollment.setMobile(Long.parseLong(mobile));

                if (!altermobile.isEmpty()) {
                    model_patientEnrollment.setAlternative_no(Long.parseLong(altermobile));
                } else {
                    model_patientEnrollment.setAlternative_no(0);
                }

                model_patientEnrollment.setLandmark("");

                model_patientEnrollment.setRemark(edt_patient_enrllomentremarks.getText().toString());

                Gson gson = new Gson();
                String str_gson = gson.toJson(model_patientEnrollment);
                Log.i("Patient_Enroll :", str_gson);
                SendPatientEnrollmentApi(userDetails.getToken(), model_patientEnrollment);
            }

        } else {
            // Do nothing or your logic here
        }
    }

    private void IsSelectedEditTextField(EditText editWidget, TextView textView, String strMsge) {
        if (strMsge.equals("Success")) {
            textView.setTextColor(getResources().getColor(R.color.color_black));
            editWidget.setBackground(getResources().getDrawable(R.drawable.edt_patient_selected));
            int padding = getResources().getDimensionPixelOffset(R.dimen.margin_top);
            editWidget.setPadding(padding, padding, padding, padding);
            Drawable img = editWidget.getContext().getResources().getDrawable(R.drawable.ic_success);
            editWidget.setCompoundDrawablesWithIntrinsicBounds(null, null, img, null);
        } else {
            editWidget.setError(strMsge);
            editWidget.requestFocus();
            textView.setTextColor(getResources().getColor(R.color.color_red));
            editWidget.setBackground(getResources().getDrawable(R.drawable.edt_patient_unselected));
            int padding = getResources().getDimensionPixelOffset(R.dimen.margin_top);
            editWidget.setPadding(padding, padding, padding, padding);
        }
    }

    /**
     * Country Api
     **/
    private void GetCountryListApi() {
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_Country> model_countryCall = api_service_new.GetCountryList();
        model_countryCall.enqueue(new Callback<Model_Country>() {
            @Override
            public void onResponse(Call<Model_Country> call, Response<Model_Country> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        model_countries = response.body().getData();
                        for (Model_Country.Data data : model_countries) {
                            countryName.add(data.getNAME());
                            countryId.add(data.getID());
                        }
                        if (countryName.size() > 0) {
                            if(getActivity() != null){
                                ArrayAdapter dataAdapter = new ArrayAdapter(getActivity(), android.R.layout.simple_spinner_item, countryName);
                                dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                                spn_patient_country.setAdapter(dataAdapter);
                            }
                        }
                    } else if (status == 400) {
                     //   Toast.makeText(getActivity(), getResources().getString(R.string.error_status), Toast.LENGTH_SHORT).show();
                    }
                } else {
                   // Toast.makeText(getActivity(), getResources().getString(R.string.error_status), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Model_Country> call, Throwable t) {
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * State Api
     **/
    private void GetStateListApi(String countryId) {
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_StateList> model_countryCall = api_service_new.GetStateList(countryId);
        model_countryCall.enqueue(new Callback<Model_StateList>() {
            @Override
            public void onResponse(Call<Model_StateList> call, Response<Model_StateList> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        model_stateList = response.body().getData();
                        for (Model_StateList.Data data : model_stateList) {
                            stateName.add(data.getNAME());
                            stateId.add(data.getID());
                        }
                        if (stateName.size() > 0) {
                            ArrayAdapter dataAdapter = new ArrayAdapter(getActivity(), android.R.layout.simple_spinner_item, stateName);
                            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spn_patient_state.setAdapter(dataAdapter);
                        }
                    } else if (status == 400) {
                       // Toast.makeText(getActivity(), getResources().getString(R.string.error_status), Toast.LENGTH_SHORT).show();
                    }
                } else {
                   // Toast.makeText(getActivity(), getResources().getString(R.string.error_status), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Model_StateList> call, Throwable t) {
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * City Api
     **/
    private void GetCityListApi(String districtId) {
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_StateList> model_countryCall = api_service_new.GetCityList(districtId);
        model_countryCall.enqueue(new Callback<Model_StateList>() {
            @Override
            public void onResponse(Call<Model_StateList> call, Response<Model_StateList> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        cityname.clear();
                        cityId.clear();
                        model_cityList = response.body().getData();
                        for (Model_StateList.Data data : model_cityList) {
                            cityname.add(data.getNAME());
                            cityId.add(data.getID());
                        }
                        if (cityname.size() > 0) {
                            ArrayAdapter dataAdapter = new ArrayAdapter(getActivity(), android.R.layout.simple_spinner_item, cityname);
                            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spn_patient_city.setAdapter(dataAdapter);
                        }
                    } else if (status == 400) {
                       // Toast.makeText(getActivity(), getResources().getString(R.string.error_status), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    //Toast.makeText(getActivity(), getResources().getString(R.string.error_status), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Model_StateList> call, Throwable t) {
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * District Api
     **/
    private void GetDistrictListApi(String str_stateId) {
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_StateList> model_countryCall = api_service_new.GetDistrictList(str_stateId);
        model_countryCall.enqueue(new Callback<Model_StateList>() {
            @Override
            public void onResponse(Call<Model_StateList> call, Response<Model_StateList> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        model_districtList = response.body().getData();
                        districtname.clear();
                        districtId.clear();

                        for (Model_StateList.Data data : model_districtList) {
                            districtname.add(data.getNAME());
                            districtId.add(data.getID());
                        }
                        ArrayAdapter adapter;
                        adapter = (ArrayAdapter) spn_patient_district.getAdapter();
                        if(adapter != null) {
                            adapter.notifyDataSetChanged();
                        } else {
                            adapter = new ArrayAdapter(getActivity(), android.R.layout.simple_spinner_item, districtname);
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spn_patient_district.setAdapter(adapter);
                        }
                    } else if (status == 400) {
                        //Toast.makeText(getActivity(), getResources().getString(R.string.error_status), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getActivity(), getResources().getString(R.string.error_status), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Model_StateList> call, Throwable t) {
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void SendPatientEnrollmentApi(String token, Model_PatientEnrollment model_patientEnrollment) {
        final ProgressDialog pDialog = new ProgressDialog(getActivity());
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_Patient_EnrollPost> call = api_service_new.Patient_Enrollment("Bearer " + token, model_patientEnrollment);
        call.enqueue(new Callback<Model_Patient_EnrollPost>() {
            @Override
            public void onResponse(Call<Model_Patient_EnrollPost> call, Response<Model_Patient_EnrollPost> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        pDialog.dismiss();
                        patient_data = response.body().getPatient_data();
                        Constant.PatienId = patient_data.getPatient_id();
                        SharedPreferenceFactory.getSharedPreference().SavePatientEnrollmentDetails(getActivity(), patient_data);
                        Toast.makeText(getActivity(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                        Log.v("Changed_info", Constant.IsFilledTabOrnot);
                        Constant.IsFilledTabTwo = "TabTwo";
                        viewPager.setCurrentItem(2);
                        tabLayout.getTabAt(2).setIcon(IstabSelectedIcons[2]);
                        tabLayout.getTabAt(1).setIcon(IsFilledTab[1]);
                        tabLayout.getTabAt(0).setIcon(IsFilledTab[0]);
                    } else if (status == 400) {
                        pDialog.dismiss();
                        Log.i("eroor :", "400");
                        Toast.makeText(getActivity(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    } else if (status == 401) {
                        Toast.makeText(getActivity(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                    Log.i("eroor :", "500");
                    Toast.makeText(getActivity(), getResources().getString(R.string.error_status), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Model_Patient_EnrollPost> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // language translator
    private void TranslatePatientContact() {
        TranslateAPI translateAPI = new TranslateAPI(Language.AUTO_DETECT, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(getActivity()),
                "Step, Contact Information, Country, State, District, City, Pincode, Mobile Number, Alternate Number, Enrollment Remarks, Reset, Next");

        translateAPI.setTranslateListener(new TranslateAPI.TranslateListener() {
            @Override
            public void onSuccess(String translatedText) {
                String strSplit[] = translatedText.split("[\\、,.]");
                Log.i("ContactEnroll", translatedText);

                txt_step.setText(strSplit[0]);
                txt_contactinfo.setText(strSplit[1]);
                txt_patient_country.setText(strSplit[2] + "*");
                txt_patient_state.setText(strSplit[3] + "*");
                txt_patient_district.setText(strSplit[4] + "*");
                txt_patient_city.setText(strSplit[5] + "*");
                txt_patient_pincode.setText(strSplit[6] + "*");
                txt_patient_mobileno.setText(strSplit[7] + "*");
                txt_patient_alternate_mobileno.setText(strSplit[8]);
                txt_patient_enrollment_remarks.setText(strSplit[9]);
                btn_patient_enrll_rest.setText(strSplit[10]);
                btn_patient_enrll_next.setText(strSplit[11]);
            }

            @Override
            public void onFailure(String ErrorText) {

            }
        });
    }


}
