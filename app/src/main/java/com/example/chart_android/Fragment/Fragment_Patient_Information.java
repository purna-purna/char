package com.example.chart_android.Fragment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.chart_android.Activity.Activity_Loginpage;
import com.example.chart_android.Adapter.CustomSpinnerAdapter;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_PatientEnrollment;
import com.example.chart_android.Models.Model_PatientEnrollment_List;
import com.example.chart_android.Models.Model_User_Gender;
import com.example.chart_android.Models.Model_User_Title;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiClient;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.Constant;
import com.example.chart_android.Utils.NetworkUtils;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapsInitializer;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.api.net.PlacesClient;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.AutocompleteActivity;
import com.google.android.libraries.places.widget.AutocompleteSupportFragment;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;
import com.mannan.translateapi.Language;
import com.mannan.translateapi.TranslateAPI;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static com.example.chart_android.Fragment.Fragment_PatientEnrollment_Tab.IstabSelectedIcons;
import static com.example.chart_android.Fragment.Fragment_PatientEnrollment_Tab.IstabUnSelectedIcons;
import static com.example.chart_android.Fragment.Fragment_PatientEnrollment_Tab.tabLayout;
import static com.example.chart_android.Fragment.Fragment_PatientEnrollment_Tab.viewPager;

public class Fragment_Patient_Information extends Fragment implements View.OnClickListener, OnMapReadyCallback {

    private EditText edt_patient_firstname, edt_patient_lastname, edt_patient_fathername,
            edt_patient_email, edt_patient_age, edt_patient_dateofbirth,
            edt_patient_organizationname, edt_patient_address;
    private TextView txt_patient_title, txt_patient_firstname, txt_patient_lastname, txt_patient_fathername,
            txt_patient_gender, txt_patient_email, txt_patient_age, txt_patient_dob, txt_patient_organizationname,
            txt_patient_program, txt_patient_address, patient_info, txt_step;
    private Button btn_patient_enrll_next;
    private Spinner spn_patient_gender, spn_patient_title, spn_patient_programenroll;
    private LinearLayout layout_spn, layout_spn_title, layout_spn_patient_programenroll;

    private int mYear, mMonth, mDay, mHour, mMinute;

    boolean isFlag = false;
    String spn_gender_id = "", spn_title = "", spn_Penroll = "";
    int spn_genderId = 0, spn_titleId = 0, spn_PEnrollId = 0;
    private static int AUTOCOMPLETE_REQUEST_CODE = 1;
    private int PERMISSIONS_REQUEST_ACCESS_FINE_LOCATION = 2;
    private FusedLocationProviderClient fusedLocationProviderClient;
    private Location lastKnownLocation;
    private LatLng defaultLocation;
    private float DEFAULT_ZOOM = 2f;
    private GoogleMap map;
    private String TAG = this.getClass().getCanonicalName();

    ApiInterface api_service_new;

    ArrayList<Model_User_Title.Data> model_user_titles;
    ArrayList<Model_User_Gender.Gender_Data> gender_data;
    ArrayList<Model_PatientEnrollment_List.Data> dataArrayList;

    ArrayList<String> user_title = new ArrayList();
    ArrayList<Integer> user_titleId = new ArrayList();
    ArrayList<String> user_gender = new ArrayList();
    ArrayList<Integer> user_genderId = new ArrayList();

    ArrayList<String> programEnroll = new ArrayList();
    ArrayList<Integer> programEnrollId = new ArrayList();
    Context mcontext;

    String str_date;
    int Useryear;
    int flags[] = {R.drawable.ic_male_new, R.drawable.ic_female_new, R.drawable.ic_others_new};

    private RadioGroup radiogroup_gender;
    private RadioButton radio_male, radio_female, radio_other;
    View view;
    private boolean locationPermissionGranted = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_patient_information, null);

        if (!NetworkUtils.isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
        } else {
            TranslatePatientEnroll();
        }

        Constant.PatienId = "";

        txt_step = view.findViewById(R.id.txt_step);
        patient_info = view.findViewById(R.id.patient_info);
        txt_patient_title = view.findViewById(R.id.txt_patient_title);
        spn_patient_title = view.findViewById(R.id.spn_patient_title);
        layout_spn_title = view.findViewById(R.id.layout_spn_title);
        layout_spn_patient_programenroll = view.findViewById(R.id.layout_spn_patient_programenroll);

        txt_patient_firstname = view.findViewById(R.id.txt_patient_firstname);
        edt_patient_firstname = view.findViewById(R.id.edt_patient_firstname);

        txt_patient_lastname = view.findViewById(R.id.txt_patient_lastname);
        edt_patient_lastname = view.findViewById(R.id.edt_patient_lastname);

        txt_patient_fathername = view.findViewById(R.id.txt_patient_fathername);
        edt_patient_fathername = view.findViewById(R.id.edt_patient_fathername);

        txt_patient_gender = view.findViewById(R.id.txt_patient_gender);
        // spn_patient_gender = view.findViewById(R.id.spn_patient_gender);
        //layout_spn = view.findViewById(R.id.layout_spn);

        radiogroup_gender = view.findViewById(R.id.radiogroup_gender);
        radiogroup_gender.clearCheck();
        radio_male = view.findViewById(R.id.radio_male);
        radio_female = view.findViewById(R.id.radio_female);
        radio_other = view.findViewById(R.id.radio_other);

        radiogroup_gender.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.radio_male) {
                    spn_gender_id = "1";
                } else if (checkedId == R.id.radio_female) {
                    spn_gender_id = "2";
                } else if (checkedId == R.id.radio_other) {
                    spn_gender_id = "3";
                }
            }
        });

        txt_patient_email = view.findViewById(R.id.txt_patient_email);
        edt_patient_email = view.findViewById(R.id.edt_patient_email);

        txt_patient_age = view.findViewById(R.id.txt_patient_age);
        edt_patient_age = view.findViewById(R.id.edt_patient_age);

        txt_patient_dob = view.findViewById(R.id.txt_patient_dob);
        edt_patient_dateofbirth = view.findViewById(R.id.edt_patient_dateofbirth);

        txt_patient_organizationname = view.findViewById(R.id.txt_patient_organizationname);
        edt_patient_organizationname = view.findViewById(R.id.edt_patient_organizationname);

        txt_patient_program = view.findViewById(R.id.txt_patient_program);
        spn_patient_programenroll = view.findViewById(R.id.spn_patient_programenroll);

        txt_patient_address = view.findViewById(R.id.txt_patient_address);
        edt_patient_address = view.findViewById(R.id.edt_patient_address);

        btn_patient_enrll_next = view.findViewById(R.id.btn_patient_enrll_next);

        btn_patient_enrll_next.setOnClickListener(this);

        spn_patient_title.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                spn_title = spn_patient_title.getSelectedItem().toString();
                spn_titleId = user_titleId.get(position);
                Log.i("Spn ", spn_title + " " + spn_titleId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

       /* spn_patient_gender.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                spn_genderId = user_genderId.get(position);
                Log.i("Spn_gender :", String.valueOf(spn_genderId));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });*/

        spn_patient_programenroll.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                spn_Penroll = spn_patient_programenroll.getSelectedItem().toString();
                spn_PEnrollId = programEnrollId.get(position);
                Log.i("Spn_enroll :", spn_Penroll + " " + spn_PEnrollId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        edt_patient_age.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s != null && s.length() < 3) {
                    Log.i("bText :", s.toString() + " " + s.length());
                    str_date = s.toString();
                }

            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        edt_patient_dateofbirth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final Calendar c = Calendar.getInstance();
                mYear = c.get(Calendar.YEAR);
                mMonth = c.get(Calendar.MONTH);
                mDay = c.get(Calendar.DAY_OF_MONTH);

                if (str_date != null) {
                    Useryear = mYear - Integer.parseInt(str_date);

                    final DatePickerDialog datePickerDialog = new DatePickerDialog(getActivity(),
                            new DatePickerDialog.OnDateSetListener() {

                                @Override
                                public void onDateSet(DatePicker view, int year,
                                                      int monthOfYear, int dayOfMonth) {

                                    edt_patient_dateofbirth.setText(year + "-" + (monthOfYear + 1) + "-" + dayOfMonth);
                                    //GetCurrentTime();
                                }
                            }, Useryear, mMonth, mDay);
                    // datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
                    datePickerDialog.getDatePicker().setMaxDate(new Date().getTime());
                    datePickerDialog.show();
                    // Calendar calendar = Calendar.getInstance();//get the current day
                    //datePicker.setMaxDate(calendar.getTimeInMillis());//set the current day as the max date
                }
            }
        });

        GetUserTitle();
        GetUserGender();

        Model_LoginUserDetails userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(getActivity());
        if (userDetails.getToken() != null) {
            GetProgramEnrollmentApi(userDetails.getToken());
        }

        view.findViewById(R.id.btnPickLocation).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                List<Place.Field> fields = Arrays.asList(Place.Field.ID, Place.Field.NAME, Place.Field.LAT_LNG);
                Intent intent = new Autocomplete.IntentBuilder(AutocompleteActivityMode.FULLSCREEN, fields)
                        .build(mcontext);
                startActivityForResult(intent, AUTOCOMPLETE_REQUEST_CODE);
            }
        });

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mcontext = getActivity();

        // Initialize the SDK
        Places.initialize(mcontext, "AIzaSyAsCTOLjazMCA0WGIXwLYTKibE5TUReq3w");

        // Create a new PlacesClient instance
        PlacesClient placesClient = Places.createClient(mcontext);

        // Set the fields to specify which types of place data to return.
        List<Place.Field> fields = Arrays.asList(Place.Field.ID, Place.Field.NAME);

        // Construct a FusedLocationProviderClient.
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(mcontext);

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);


        Log.d(this.getClass().getName(), placesClient.toString());
    }

    private void getDeviceLocation() {
        /*
         * Get the best and most recent location of the device, which may be null in rare
         * cases when a location is not available.
         */
        try {
            if (locationPermissionGranted) {
                Task<Location> locationResult = fusedLocationProviderClient.getLastLocation();
                locationResult.addOnCompleteListener(new OnCompleteListener<Location>() {
                    @Override
                    public void onComplete(@NonNull Task<Location> task) {
                        if (task.isSuccessful()) {
                            // Set the map's camera position to the current location of the device.
                            lastKnownLocation = task.getResult();
                            if (lastKnownLocation != null) {
                                map.moveCamera(CameraUpdateFactory.newLatLngZoom(
                                        new LatLng(lastKnownLocation.getLatitude(),
                                                lastKnownLocation.getLongitude()), 16));
                            }
                        } else {
                            Log.d(TAG, "Current location is null. Using defaults.");
                            Log.e(TAG, "Exception: %s", task.getException());
                            map.moveCamera(CameraUpdateFactory
                                    .newLatLngZoom(defaultLocation, DEFAULT_ZOOM));
                            map.getUiSettings().setMyLocationButtonEnabled(false);
                        }
                    }
                });
            }
        } catch (SecurityException e)  {
            Log.e("Exception: %s", e.getMessage(), e);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        if (requestCode == AUTOCOMPLETE_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK) {
                Place place = Autocomplete.getPlaceFromIntent(data);
                Log.i(TAG, "Place: " + place.getName() + ", " + place.getId() + place.getLatLng());
                edt_patient_address.setText(place.getAddress());
                LatLng newLocation = place.getLatLng();
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(
                        new LatLng(newLocation.latitude,
                                newLocation.longitude), 16));
            } else if (resultCode == AutocompleteActivity.RESULT_ERROR) {
                // TODO: Handle the error.
                Status status = Autocomplete.getStatusFromIntent(data);
                Log.i(TAG, status.getStatusMessage());
            } else if (resultCode == Activity.RESULT_CANCELED) {
                // The user canceled the operation.
            }
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void getLocationPermission() {
        /*
         * Request location permission, so that we can get the location of the
         * device. The result of the permission request is handled by a callback,
         * onRequestPermissionsResult.
         */
        if (ContextCompat.checkSelfPermission(mcontext,
                android.Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            locationPermissionGranted = true;
        } else {
            ActivityCompat.requestPermissions((Activity) mcontext,
                    new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION},
                    PERMISSIONS_REQUEST_ACCESS_FINE_LOCATION);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        locationPermissionGranted = false;
        if (requestCode == PERMISSIONS_REQUEST_ACCESS_FINE_LOCATION) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                locationPermissionGranted = true;
            }
        } else {
            super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
        updateLocationUI();
    }



    private void updateLocationUI() {
        if (map == null) {
            return;
        }
        try {
            if (locationPermissionGranted) {
                map.setMyLocationEnabled(true);
                map.getUiSettings().setMyLocationButtonEnabled(true);
            } else {
                map.setMyLocationEnabled(false);
                map.getUiSettings().setMyLocationButtonEnabled(false);
                lastKnownLocation = null;
                getLocationPermission();
            }
        } catch (SecurityException e)  {
            Log.e("Exception: %s", e.getMessage());
        }
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btn_patient_enrll_next) {
            if (spn_title == null) {
                Toast.makeText(getActivity(), "Please select the title", Toast.LENGTH_SHORT).show();
            } else {
                txt_patient_title.setTextColor(getResources().getColor(R.color.color_black));
                layout_spn_title.setBackground(getResources().getDrawable(R.drawable.edt_patient_selected));
                int padding = getResources().getDimensionPixelOffset(R.dimen.margin_top);
                layout_spn_title.setPadding(padding, padding, padding, padding);
            }
            if (edt_patient_firstname.getText().toString().trim().length() == 0) {
                Log.v("Failed", "Fname");
                isFlag = true;
                requestFocus(edt_patient_firstname);
                IsSelectedEditTextField(edt_patient_firstname, txt_patient_firstname, "First name should not empty", "");
            } else {
                Log.v("Success", "Fname");
                isFlag = false;
                IsSelectedEditTextField(edt_patient_firstname, txt_patient_firstname, "Success", "");
            }

            if (edt_patient_lastname.getText().toString().trim().length() == 0) {
                Log.v("Failed", "LName");
                isFlag = true;
                requestFocus(edt_patient_lastname);
                IsSelectedEditTextField(edt_patient_lastname, txt_patient_lastname, "Last name should not empty", "");
            } else {
                Log.v("Success", "LName");
                isFlag = false;
                IsSelectedEditTextField(edt_patient_lastname, txt_patient_lastname, "Success", "");
            }

            if (!spn_gender_id.equalsIgnoreCase("1") && !spn_gender_id.equalsIgnoreCase("2") && !spn_gender_id.equalsIgnoreCase("3")) {
                isFlag = true;
                txt_patient_gender.setTextColor(getResources().getColor(R.color.color_red));
            } else {
                isFlag = false;
                txt_patient_gender.setTextColor(getResources().getColor(R.color.color_black));
            }

            if (edt_patient_age.getText().toString().trim().length() == 0) {
                Log.v("Failed", "Age");
                isFlag = true;
                requestFocus(edt_patient_age);
                IsSelectedEditTextField(edt_patient_age, txt_patient_age, "Age should not empty", "");
            } else {
                Log.v("Success", "Age");
                isFlag = false;
                IsSelectedEditTextField(edt_patient_age, txt_patient_age, "Success", "");
            }

            if (edt_patient_dateofbirth.getText().toString().trim().length() == 0) {
                Log.v("Failed", "DOB");
                isFlag = true;
                requestFocus(edt_patient_dateofbirth);
                IsSelectedEditTextField(edt_patient_dateofbirth, txt_patient_dob, "Date of Birth should not empty", "dob");
            } else {
                Log.v("Success", "DOB");
                isFlag = false;
                IsSelectedEditTextField(edt_patient_dateofbirth, txt_patient_dob, "Success", "dob");
            }

            if (spn_Penroll == null) {
                Toast.makeText(getActivity(), "Please select the program enrolled", Toast.LENGTH_SHORT).show();
            } else {
                txt_patient_program.setTextColor(getResources().getColor(R.color.color_black));
                layout_spn_patient_programenroll.setBackground(getResources().getDrawable(R.drawable.edt_patient_selected));
                int padding = getResources().getDimensionPixelOffset(R.dimen.margin_top);
                layout_spn_patient_programenroll.setPadding(padding, padding, padding, padding);
            }

            if (edt_patient_address.getText().toString().trim().length() == 0) {
                Log.v("Failed", "Address");
                isFlag = true;
                requestFocus(edt_patient_address);
                IsSelectedEditTextField(edt_patient_address, txt_patient_address, "Address should not empty", "");
            } else {
                Log.v("Success", "Address");
                isFlag = false;
                IsSelectedEditTextField(edt_patient_address, txt_patient_address, "Success", "");
            }

            if (isFlag == false) {
                if (edt_patient_email.getText().toString().length() > 0) {
                    if (emailValidator(edt_patient_email.getText().toString().trim())) {
                        spn_genderId = Integer.parseInt(spn_gender_id);
                        Constant.str_titleId = spn_titleId;
                        Constant.str_fname = edt_patient_firstname.getText().toString();
                        Constant.str_lname = edt_patient_lastname.getText().toString();
                        Constant.str_fatherName = edt_patient_fathername.getText().toString();
                        Constant.str_genderId = spn_genderId;
                        Constant.str_email = edt_patient_email.getText().toString();
                        Constant.str_dob = edt_patient_dateofbirth.getText().toString();
                        Constant.str_progranEnId = spn_PEnrollId;
                        Constant.str_address_1 = edt_patient_address.getText().toString();
                        Constant.IsFilledTabOrnot = "onetab";

                        tabLayout.getTabAt(1).select();
                        viewPager.setCurrentItem(1);
                        tabLayout.getTabAt(1).setIcon(IstabSelectedIcons[1]);
                        tabLayout.getTabAt(0).setIcon(IstabUnSelectedIcons[0]);
                        tabLayout.getTabAt(2).setIcon(IstabUnSelectedIcons[2]);
                    } else {
                        IsSelectedEditTextField(edt_patient_email, txt_patient_email, "Email should not empty", "");
                    }
                }
            }
        }
    }

    private void IsSelectedEditTextField(EditText editWidget, TextView textView, String strMsge, String strDate) {
        if (strMsge.equals("Success")) {
            Log.v("Success ", strMsge);
            textView.setTextColor(getResources().getColor(R.color.color_black));
            editWidget.setBackground(getResources().getDrawable(R.drawable.edt_patient_selected));
            int padding = getResources().getDimensionPixelOffset(R.dimen.margin_top);
            editWidget.setPadding(padding, padding, padding, padding);
            Drawable img = editWidget.getContext().getResources().getDrawable(R.drawable.ic_success);
            if (strDate.equals("dob")) {
                Drawable img1 = editWidget.getContext().getResources().getDrawable(R.drawable.ic_calender);
                editWidget.setCompoundDrawablesWithIntrinsicBounds(img1, null, img, null);
            } else {
                editWidget.setCompoundDrawablesWithIntrinsicBounds(null, null, img, null);
            }

        } else {
            editWidget.setError(strMsge);
            editWidget.requestFocus();
            textView.setTextColor(getResources().getColor(R.color.color_red));
            editWidget.setBackground(getResources().getDrawable(R.drawable.edt_patient_unselected));
            int padding = getResources().getDimensionPixelOffset(R.dimen.margin_top);
            editWidget.setPadding(padding, padding, padding, padding);
        }
    }

    private void GetCurrentTime() {
        final Calendar c = Calendar.getInstance();
        mHour = c.get(Calendar.HOUR_OF_DAY);
        mMinute = c.get(Calendar.MINUTE);

        // Launch Time Picker Dialog
        TimePickerDialog timePickerDialog = new TimePickerDialog(getActivity(),
                new TimePickerDialog.OnTimeSetListener() {

                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay,
                                          int minute) {

                        // edt_patient_dateofbirth.setText(hourOfDay + ":" + minute);
                    }
                }, mHour, mMinute, false);
        timePickerDialog.show();
    }

    public boolean emailValidator(String email) {
        Pattern pattern;
        Matcher matcher;
        final String EMAIL_PATTERN = "^[_A-Za-z0-9-]+(\\.[_A-Za-z0-9-]+)*@[A-Za-z0-9]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$";
        pattern = Pattern.compile(EMAIL_PATTERN);
        matcher = pattern.matcher(email);
        return matcher.matches();
    }

    private void requestFocus(View view) {
        if (view.requestFocus()) {
            getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
    }

    /**
     * User Title
     **/
    private void GetUserTitle() {
        final ProgressDialog pDialog = new ProgressDialog(getActivity());
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_User_Title> apicall = api_service_new.User_Title();
        apicall.enqueue(new Callback<Model_User_Title>() {
            @Override
            public void onResponse(Call<Model_User_Title> call, Response<Model_User_Title> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        pDialog.dismiss();
                        model_user_titles = response.body().getData();
                        user_title.clear();
                        user_titleId.clear();
                        Log.i("UserTitle :", model_user_titles.get(0).TITLE);
                        for (Model_User_Title.Data data : model_user_titles) {
                            user_title.add(data.getTITLE());
                            user_titleId.add(data.getID());
                        }
                        if (user_title != null && user_titleId != null) {
                            ArrayAdapter dataAdapter = new ArrayAdapter(mcontext, android.R.layout.simple_spinner_item, user_title);
                            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spn_patient_title.setAdapter(dataAdapter);
                        }
                    } else if (status == 400) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), getResources().getString(R.string.error_status), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                    Toast.makeText(getActivity(), getResources().getString(R.string.error_status), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Model_User_Title> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }

    /**
     * User Gender's
     **/
    private void GetUserGender() {
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_User_Gender> userGenderCall = api_service_new.User_Gender();
        userGenderCall.enqueue(new Callback<Model_User_Gender>() {
            @Override
            public void onResponse(Call<Model_User_Gender> call, Response<Model_User_Gender> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        gender_data = response.body().getGender_data();
                        user_gender.clear();
                        user_genderId.clear();
                        for (Model_User_Gender.Gender_Data data : gender_data) {
                            user_gender.add(data.getGENDER());
                            user_genderId.add(data.getID());
                        }
                        if (user_gender != null && user_genderId != null) {
                            /*ArrayAdapter dataAdapter = new ArrayAdapter(mcontext, android.R.layout.simple_spinner_item, user_gender);
                            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spn_patient_gender.setAdapter(dataAdapter);*/

                            // CustomSpinnerAdapter customSpinnerAdapter = new CustomSpinnerAdapter(getActivity(), flags, user_gender);
                            // spn_patient_gender.setAdapter(customSpinnerAdapter);
                        }
                    } else if (status == 400) {
                        Toast.makeText(getActivity(), getResources().getString(R.string.error_status), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getActivity(), getResources().getString(R.string.error_status), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Model_User_Gender> call, Throwable t) {
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Patient enrollment list
     **/
    private void GetProgramEnrollmentApi(String token) {
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_PatientEnrollment_List> enrollment = api_service_new.PatientEnrollmentProgramList("Bearer " + token);
        enrollment.enqueue(new Callback<Model_PatientEnrollment_List>() {
            @Override
            public void onResponse(Call<Model_PatientEnrollment_List> call, Response<Model_PatientEnrollment_List> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        dataArrayList = response.body().getData();
                        programEnroll.clear();
                        programEnrollId.clear();
                        for (Model_PatientEnrollment_List.Data data : dataArrayList) {
                            programEnroll.add(data.getNAME());
                            programEnrollId.add(data.getID());
                        }
                        if (programEnroll != null && programEnrollId != null) {
                            ArrayAdapter dataAdapter = new ArrayAdapter(mcontext, android.R.layout.simple_spinner_item, programEnroll);
                            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spn_patient_programenroll.setAdapter(dataAdapter);
                        }
                    } else if (status == 400) {
                        Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.error_status), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    if (getActivity() != null) {
                        Toast.makeText(getActivity(), getActivity().getResources().getString(R.string.error_status), Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<Model_PatientEnrollment_List> call, Throwable t) {
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // language translator
    private void TranslatePatientEnroll() {
        TranslateAPI translateAPI = new TranslateAPI(Language.AUTO_DETECT, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(getActivity()),
                "Step, Patient Information, Title, First Name, Last Name, Father/Spouse Name, Gender, Email, Age, Date of Birth, Program Enrolled, Address, Next");

        translateAPI.setTranslateListener(new TranslateAPI.TranslateListener() {
            @Override
            public void onSuccess(String translatedText) {
                String strSplit[] = translatedText.split("[\\、,.]");
                Log.i("Enroll", translatedText);

                txt_step.setText(strSplit[0]);
                patient_info.setText(strSplit[1]);
                txt_patient_title.setText(strSplit[2] + " * ");
                txt_patient_firstname.setText(strSplit[3] + " * ");
                txt_patient_lastname.setText(strSplit[4] + " * ");
                txt_patient_fathername.setText(strSplit[5]);
                txt_patient_gender.setText(strSplit[6] + " * ");
                txt_patient_email.setText(strSplit[7]);
                txt_patient_age.setText(strSplit[8] + " * ");
                txt_patient_dob.setText(strSplit[9]);
                txt_patient_program.setText(strSplit[10] + " * ");
                txt_patient_address.setText(strSplit[11] + " * ");
                btn_patient_enrll_next.setText(strSplit[12]);
            }

            @Override
            public void onFailure(String ErrorText) {

            }
        });
    }


    @Override
    public void onMapReady(GoogleMap googleMap) {
        this.map = googleMap;

        // Disable dragging
        map.getUiSettings().setScrollGesturesEnabled(false);

        Log.d(TAG, "onMapReady");

        // Turn on the My Location layer and the related control on the map.
        updateLocationUI();

        // Get the current location of the device and set the position of the map.
        getDeviceLocation();
    }
}
