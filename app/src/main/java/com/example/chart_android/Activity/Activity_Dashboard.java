package com.example.chart_android.Activity;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.core.view.MenuItemCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.bumptech.glide.Glide;
import com.example.chart_android.BroadCast.ConnectivityReceiver;
import com.example.chart_android.Fragment.DashboardFragment;
import com.example.chart_android.Fragment.Fragment_Patient_Enrolled;
import com.example.chart_android.Models.Model_ExtendedSession;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_Userdetails;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiClient;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.Constant;
import com.example.chart_android.Utils.MyApplication;
import com.example.chart_android.Utils.NetworkUtils;
import com.google.android.material.navigation.NavigationView;
import com.google.gson.Gson;
import com.mannan.translateapi.Language;
import com.mannan.translateapi.TranslateAPI;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Activity_Dashboard extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navView;
    private Toolbar toolbar;
    private TextView textCartItemCount, txt_nav_username, txt_nav_name;
    private ImageView img_nav_user;
    int mCartItemCount = 10;
    ApiInterface api_service_new;
    Model_Userdetails.UserData userData;
    Model_Userdetails.UserData userdata_;
    Menu menu;
    Model_LoginUserDetails userDetails;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        drawerLayout = findViewById(R.id.drawer_layout);

        navView = findViewById(R.id.nav_view);
        navView.setNavigationItemSelectedListener(this);

        navView.setItemIconTintList(null);

        View header = navView.getHeaderView(0);
        img_nav_user = header.findViewById(R.id.img_nav_user);
        txt_nav_name = header.findViewById(R.id.txt_nav_name);
        txt_nav_username = header.findViewById(R.id.txt_nav_username);

        menu = navView.getMenu();

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.navigation_drawer_open,
                R.string.navigation_drawer_close);

        toggle.getDrawerArrowDrawable().setColor(getResources().getColor(R.color.color_black));

        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        InitialFragment();

        userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(Activity_Dashboard.this);
        if (!NetworkUtils.isNetworkAvailable(this)) {
             Toast.makeText(this, getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
        } else if (userDetails != null && userDetails.getToken() != null) {
            GetUserDetailsApi(userDetails.getToken());
        }

        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
             ProfileHeader();
        } else {
            TranslateDashboard();
        }

    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        final MenuItem menuItem = menu.findItem(R.id.notification);
        MenuItemCompat.setActionView(menuItem, R.layout.actionbar_notification_badgelayout);
        RelativeLayout relativeLayout = (RelativeLayout) MenuItemCompat.getActionView(menuItem);
        textCartItemCount = (TextView) relativeLayout.findViewById(R.id.action_notification_count);
        textCartItemCount.setText("0");

        relativeLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onOptionsItemSelected(menuItem);
            }
        });

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.search) {
            Toast.makeText(this, "Clicked to Search", Toast.LENGTH_SHORT).show();
        } else if (item.getItemId() == R.id.notification) {
            Toast.makeText(this, "Clicked to Notification", Toast.LENGTH_SHORT).show();
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
        if (menuItem.getItemId() == R.id.nav_patient_enrll) {
            LoadingFragment(new DashboardFragment());
        } else if (menuItem.getItemId() == R.id.nav_profile) {
            LoadingFragment(new DashboardFragment());
        } else if (menuItem.getItemId() == R.id.nav_nursing) {
            LoadingFragment(new Fragment_Patient_Enrolled());
        } else if (menuItem.getItemId() == R.id.nav_elderly_care) {
            LoadingFragment(new DashboardFragment());
        } else if (menuItem.getItemId() == R.id.nav_health_care_management) {
            LoadingFragment(new DashboardFragment());
        } else if (menuItem.getItemId() == R.id.nav_settings) {
            //LoadingFragment(new DashboardFragment());
            Intent setting_intent = new Intent(Activity_Dashboard.this, Activity_SettingsInfo.class);
            startActivity(setting_intent);
            finish();
        } else if (menuItem.getItemId() == R.id.nav_logout) {
            SharedPreferenceFactory.getSharedPreference().clearAll(this);
            Activity_Dashboard.this.finish();
            overridePendingTransition(R.anim.open_start, R.anim.open_end);
            Intent intent = new Intent(Activity_Dashboard.this, Activity_Loginpage.class);
            startActivity(intent);
        } else if (menuItem.getItemId() == R.id.nav_session_request) {
            Model_LoginUserDetails userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(this);
            if (userDetails != null) {
                UserExtendingSession(userDetails.getToken());
            }
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    private void InitialFragment() {
        FragmentManager framnetM = this.getSupportFragmentManager();
        FragmentTransaction fragmentTr = framnetM.beginTransaction();
        fragmentTr.replace(R.id.contain, new DashboardFragment())
                .commit();
    }

    private Fragment LoadingFragment(Fragment fragment) {
        FragmentManager framnetM = this.getSupportFragmentManager();
        FragmentTransaction fragmentTr = framnetM.beginTransaction();
        fragmentTr.replace(R.id.contain, fragment).addToBackStack(null)
                .commit();
        return fragment;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else if (getFragmentManager().getBackStackEntryCount() != 0) {
            getFragmentManager().popBackStack();
            Log.i("BackPress", "BackPress");
        } else if (Constant.IsPatientEnrolList.equalsIgnoreCase("isPatientEnrollList")) {
            Constant.IsPatientEnrolList = "";
            finish();
        } else {
            super.onBackPressed();
        }
    }

    private void ProfileHeader() {
        try {
            userdata_ = SharedPreferenceFactory.getSharedPreference().GetUserDetailsInfo(Activity_Dashboard.this);
            if (userdata_ != null) {
                if (userdata_.getFirst_name() != null && userdata_.getLast_name() != null) {
                    txt_nav_username.setText(" " + userdata_.getFirst_name() + " " + userdata_.getLast_name());
                }
                if (userdata_.getMobile_number() != null) {
                    txt_nav_name.setText("" + userdata_.getMobile_number());
                }
                if (userdata_.getPhoto() != null) {
                    Glide.with(this)
                            .load(userdata_.getPhoto())
                            .placeholder(R.drawable.healthe_app)
                            .error(R.drawable.healthe_app)
                            .into(img_nav_user);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void GetUserDetailsApi(String token) {
        final ProgressDialog pDialog = new ProgressDialog(Activity_Dashboard.this);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_Userdetails> call = api_service_new.UserDetails("Bearer " + token);
        call.enqueue(new Callback<Model_Userdetails>() {
            @Override
            public void onResponse(Call<Model_Userdetails> call, Response<Model_Userdetails> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    if (status == 200) {
                        pDialog.dismiss();
                        userData = response.body().getUser_data();
                        SharedPreferenceFactory.getSharedPreference().SaveUserDetailsInfo(Activity_Dashboard.this, userData);

                        txt_nav_username.setText(" " + userData.getFirst_name() + " " + userData.getLast_name());
                        if (userData.getPhoto() != null) {
                            Glide.with(Activity_Dashboard.this)
                                    .load(userData.getPhoto())
                                    .placeholder(R.drawable.healthe_app)
                                    .error(R.drawable.healthe_app)
                                    .into(img_nav_user);
                        }

                        // without work translator
                      /*  try {
                            if (userData != null) {
                                if (userData.getFirst_name() != null && userData.getLast_name() != null) {
                                    TranslateAPI translateAPI = new TranslateAPI(Language.AUTO_DETECT, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(Activity_Dashboard.this),
                                            userData.getFirst_name() + "," + userData.getLast_name());

                                    translateAPI.setTranslateListener(new TranslateAPI.TranslateListener() {
                                        @Override
                                        public void onSuccess(String translatedText) {
                                            String strSplit[] = translatedText.split("[\\、,・]");
                                            txt_nav_username.setText(" " + strSplit[0] + " " + strSplit[1]);
                                            if (userData.getPhoto() != null) {
                                                Glide.with(Activity_Dashboard.this)
                                                        .load(userData.getPhoto())
                                                        .placeholder(R.drawable.healthe_app)
                                                        .error(R.drawable.healthe_app)
                                                        .into(img_nav_user);
                                            }
                                        }

                                        @Override
                                        public void onFailure(String ErrorText) {

                                        }
                                    });
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }*/

                    } else if (status == 400) {
                        pDialog.dismiss();
                    }else if(status == 500){
                        pDialog.dismiss();
                        Toast.makeText(Activity_Dashboard.this, "Internal Server Error", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                    //Toast.makeText(Activity_Dashboard.this, getResources().getString(R.string.error_status), Toast.LENGTH_SHORT).show();
                    Toast.makeText(Activity_Dashboard.this, "Internal Server Error", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Model_Userdetails> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(Activity_Dashboard.this, "" + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // final language translator
    private void TranslateDashboard() {
        TranslateAPI translateAPI = new TranslateAPI(Language.AUTO_DETECT, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(this),
                "DashBoard| Profile| Patient Enrolled| Device Details| Sync Details| Settings| Logout| Session Extend Request");

        translateAPI.setTranslateListener(new TranslateAPI.TranslateListener() {
            @Override
            public void onSuccess(String translatedText) {
                Log.i("Menu :", translatedText);
                String strSplit[] = translatedText.split("[\\、|・]");
                MenuItem nav_patient_enrll = menu.findItem(R.id.nav_patient_enrll);
                MenuItem nav_profile = menu.findItem(R.id.nav_profile);
                MenuItem nav_nursing = menu.findItem(R.id.nav_nursing);
                MenuItem nav_elderly_care = menu.findItem(R.id.nav_elderly_care);
                MenuItem nav_health_care_management = menu.findItem(R.id.nav_health_care_management);
                MenuItem nav_settings = menu.findItem(R.id.nav_settings);
                MenuItem nav_logout = menu.findItem(R.id.nav_logout);
                MenuItem nav_session_extend = menu.findItem(R.id.nav_session_request);
                nav_patient_enrll.setTitle("" + strSplit[0]);
                nav_profile.setTitle("" + strSplit[1]);
                nav_nursing.setTitle("" + strSplit[2]);
                nav_elderly_care.setTitle("" + strSplit[3]);
                nav_health_care_management.setTitle("" + strSplit[4]);
                nav_settings.setTitle("" + strSplit[5]);
                nav_logout.setTitle("" + strSplit[6]);
                nav_session_extend.setTitle("" + strSplit[7]);
            }

            @Override
            public void onFailure(String ErrorText) {

            }
        });
    }

    private void UserExtendingSession(String oldtoken) {
        final ProgressDialog pDialog = new ProgressDialog(Activity_Dashboard.this);
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_ExtendedSession> call = api_service_new.User_requesttoextend_session("Bearer " + oldtoken);
        call.enqueue(new Callback<Model_ExtendedSession>() {
            @Override
            public void onResponse(Call<Model_ExtendedSession> call, Response<Model_ExtendedSession> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    String msg = response.body().getMessage();
                    String newtoken = response.body().getToken();
                    String expiry_at = response.body().getExpiry_at();
                    if (status == 200) {
                        pDialog.dismiss();
                        Toast.makeText(Activity_Dashboard.this, msg, Toast.LENGTH_SHORT).show();
                        Model_LoginUserDetails model_loginUserDetails = new Model_LoginUserDetails();
                        model_loginUserDetails.setStatus(200);
                        model_loginUserDetails.setMessage(msg);
                        model_loginUserDetails.setToken(newtoken);
                        model_loginUserDetails.setExpiry_at(expiry_at);
                        Model_LoginUserDetails.Data data = new Model_LoginUserDetails.Data();
                        if (userDetails != null) {
                            data.setFirst_name(userDetails.getData().getFirst_name());
                            data.setLast_name(userDetails.getData().getLast_name());
                            data.setMobile_number(userDetails.getData().getMobile_number());
                            data.setOrganization_name(userDetails.getData().getOrganization_name());
                            model_loginUserDetails.setData(data);
                            Gson gson = new Gson();
                            String str = gson.toJson(model_loginUserDetails);
                            Log.i("Session_Extend :", str);
                            SharedPreferenceFactory.getSharedPreference().SaveUserDetails(Activity_Dashboard.this, model_loginUserDetails);
                        }

                    } else if (status == 400) {
                        pDialog.dismiss();
                        Toast.makeText(Activity_Dashboard.this, msg, Toast.LENGTH_SHORT).show();
                    } else if (status == 401) {
                        pDialog.dismiss();
                        Toast.makeText(Activity_Dashboard.this, msg, Toast.LENGTH_SHORT).show();
                    } else if (status == 500) {
                        pDialog.dismiss();
                        Toast.makeText(Activity_Dashboard.this, msg, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                    Toast.makeText(Activity_Dashboard.this, "Internal Server Error", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Model_ExtendedSession> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(Activity_Dashboard.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

}
