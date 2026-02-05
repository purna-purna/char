package com.example.chart_android.Fragment;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.chart_android.Activity.Activity_Dashboard;
import com.example.chart_android.Models.Model_CommonResponse;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_Patient_ConsentPost;
import com.example.chart_android.Models.Model_Patient_EnrollPost;
import com.example.chart_android.Models.Model_Userdetails;
import com.example.chart_android.R;
import com.example.chart_android.RestApi.ApiClient;
import com.example.chart_android.RestApi.ApiInterface;
import com.example.chart_android.Storage.SharedPreferenceFactory;
import com.example.chart_android.Utils.Constant;
import com.example.chart_android.Utils.NetworkUtils;
import com.google.gson.Gson;
import com.mannan.translateapi.Language;
import com.mannan.translateapi.TranslateAPI;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static com.example.chart_android.Fragment.Fragment_PatientConsent_Tab.IsFilledTab;
import static com.example.chart_android.Fragment.Fragment_PatientConsent_Tab.IstabSelectedIcons;
import static com.example.chart_android.Fragment.Fragment_PatientConsent_Tab.tabLayout;
import static com.example.chart_android.Fragment.Fragment_PatientConsent_Tab.viewPager;

public class Fragment_Consent_Informed extends Fragment implements View.OnClickListener {

    private Button btn_consentinformed_confirm, btn_consentinformed_cancel;
    private TextView txt_consent_content, txt_contactno, txt_name, txt_consent_provider_registration,
            txt_contactnumber, txt_uname, txt_registrationid, txt_information, txt_step;

    private Model_Patient_EnrollPost.Patient_Data patient_data;
    private ApiInterface api_service_new;
    private Model_LoginUserDetails userDetails;
    private String str_patientId = "", isUserIsConfirm, str_registrationId = "",
            str_contactNo = "", str_patientName = "", str_organization_Name = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_consent_informed, null);

        InitView(root);

        if (!NetworkUtils.isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), getResources().getString(R.string.network_error), Toast.LENGTH_SHORT).show();
        } else {
            // TranslateConsentInformed();
        }

        return root;
    }

    private void InitView(View view) {
        txt_consent_content = view.findViewById(R.id.txt_consent_content);
        txt_contactno = view.findViewById(R.id.txt_contactno);
        txt_name = view.findViewById(R.id.txt_name);
        txt_consent_provider_registration = view.findViewById(R.id.txt_consent_provider_registration);
        txt_contactnumber = view.findViewById(R.id.txt_contactnumber);
        txt_uname = view.findViewById(R.id.txt_uname);
        txt_registrationid = view.findViewById(R.id.txt_registrationid);
        txt_information = view.findViewById(R.id.txt_information);
        txt_step = view.findViewById(R.id.txt_step);

        btn_consentinformed_confirm = view.findViewById(R.id.btn_consentinformed_confirm);
        btn_consentinformed_cancel = view.findViewById(R.id.btn_consentinformed_cancel);

        btn_consentinformed_confirm.setOnClickListener(this);
        btn_consentinformed_cancel.setOnClickListener(this);

        patient_data = SharedPreferenceFactory.getSharedPreference().GetPatientEnrollDetails(getActivity());
        Model_LoginUserDetails userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(getActivity());

        if (patient_data != null || userDetails != null) {
            str_organization_Name = userDetails.getData().getOrganization_name();
            str_patientId = patient_data.getPatient_id();
            str_contactNo = patient_data.getMobile_number();
            str_patientName = patient_data.getFirst_name() + " " + patient_data.getLast_name();
            if (!str_patientName.isEmpty() || str_patientName != null) {
                txt_name.setText(": " + str_patientName);
                txt_consent_content.setText("\u2022" + str_organization_Name + " is pleased that you have chosen them for the screening procedure. As a person, you have the right to decline the Screening Procedure provided by " + str_organization_Name + " at any stage without prejudicing your future therapy. " + str_organization_Name + " and its technicians, nurses, etc., will endeavor to maintain your dignity and modesty at all times. In some circumstances, a degee of undress may be required but will be explained to you by your technician/nurse. If you wish, you are entitled to be accompanied during your Screening Procedure.\n"
                        + "\u2022" + " I declare that the information given by me during registration, enrollment and assessment with regard to the Medical History & other relevant Data related to my Health are true and correct.\n"
                        + "\u2022" + " I agree that I have advised my Technician at the time of the Screening procedure about anything that may affect my screening.\n"
                        + "\u2022" + " I agree that I have been given sufficient time during the overall screening process to elaborate my medical hostory and other relevant data related to my Health and that all the questions have been answered to my satisfaction and knowledge.\n"
                        + "\u2022" + " I have been explained in detail the risk and benefits of the procedure.tests being performed on me. I understand that there can be general medical risks with the procedures and the same have been explained to me. I am aware of the Benefits from the Procedure including increased awareness to some of the medical risks that I may come to know as a result of the Screening Procedure. The risks, benefits, alternatives and complicaitions of the Screening Procedure have been explained and my questions are answered. I, the patient/screened, or someone representing me, has approved the same.\n"
                        + "\u2022" + " I understand that all the Screening Procedures will be performed by qualified professionals who work within a defined scope of practice as defined by their relevant governing body.\n"
                        + "\u2022" + " I understand and give consent to the fact that the data collected, is entered into a database and analysed and that I agree not to restrict the use of/share any data or results that arise fro the analysis to any third parties for scientific purposes only.\n"
                        + "\u2022" + " I understand that I am required to inform my Doctor/Medical Professional of any changes to my health and medication in order to keep my medical records up to date.\n"
                        + "\u2022" + " I understand the procedure prescribed for the Screening. I also know that the practice of medicine, diagnosis, etc., is not an exact dcience, I also know that no guarantee can be made about the outcome.\n"
                        + "\u2022" + " I understand that the Technician/Nurse uses various devices, equipment or tools as a part of the procedure, and I give consent for the use of the same.\n"
                        + "\u2022" + " I understand that any accidental/consequential/incidental injury may be caused by or during any of such Screening procedures for any reason whatsoever, and the same cannot be constued as deliberate and no legal action can/will be taken against " + str_organization_Name + ", its associates and staffs or management.\n"
                        + "\u2022" + " I consent to the fact that there is every possibility for the tests to vary from one diagnosis conducted by a centre to the other diagnosis.\n"
                        + "\u2022" + " I consent to the fact that Diagnosis is not an exact science and if the results are erroneous or abnormal, I shall disclose the same to the Company and get a proper anaylsis done from another diagnostic centre associated with a Registered Medical Practitioner for my personal satisfaction.\n"
                        + "\u2022" + " I further understake that the company is not responsible for any presumtions and concusions I arrive at without propoer consultation with a Medical Practitioner/Specialist who is qualified to interpret such Diagnostic reports, Reporting units, and images, etc.");
            } else {
                txt_name.setText(": XXXX");
            }
            if (!str_contactNo.isEmpty() || str_contactNo != null) {
                txt_contactno.setText(": " + str_contactNo);
                Log.i("str_contactNo :", str_contactNo);
            } else {
                txt_contactno.setText(": 1234567890");
            }
        } else {
            txt_name.setText(": XXXX");
            txt_contactno.setText(": 1234567890");
        }

        if (patient_data != null) {
            str_registrationId = patient_data.getRegistration_id();
            Log.i("RegistrationId :", str_registrationId);
            if (!str_registrationId.isEmpty() || str_registrationId != null) {
                txt_consent_provider_registration.setText(": " + str_registrationId);
            } else {
                txt_consent_provider_registration.setText(": 121145");
            }
        } else {
            txt_consent_provider_registration.setText(": 121145");
        }

    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btn_consentinformed_confirm) {
            userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(getActivity());
            if (!userDetails.getToken().isEmpty() && !str_patientId.isEmpty()) {
                isUserIsConfirm = "IsUserConfirm";
                Model_Patient_ConsentPost consentPost = new Model_Patient_ConsentPost();
                consentPost.setConsent_for_id(Integer.parseInt(str_patientId));
                consentPost.setConsent_id(1); // now hardcoded
                consentPost.setIs_agree(1); // user agreed means 1
                AcceptConditions(userDetails.getToken(), consentPost, isUserIsConfirm);
            }
        } else if (v.getId() == R.id.btn_consentinformed_cancel) {
            userDetails = SharedPreferenceFactory.getSharedPreference().GetUserDetails(getActivity());
            if (!userDetails.getToken().isEmpty() && !str_patientId.isEmpty()) {
                isUserIsConfirm = "IsUserCancel";
                Model_Patient_ConsentPost consentPost = new Model_Patient_ConsentPost();
                consentPost.setConsent_for_id(Integer.parseInt(str_patientId));
                consentPost.setConsent_id(1); // now hardcoded
                consentPost.setIs_agree(0); // user agreed means 0
                AcceptConditions(userDetails.getToken(), consentPost, isUserIsConfirm);
            }
        } else {
            // Handle other cases or do nothing
        }
    }

    private void AcceptConditions(String token, Model_Patient_ConsentPost model_patient_consentPost, final String isClickedUser) {
        final ProgressDialog pDialog = new ProgressDialog(getActivity());
        pDialog.show();
        pDialog.setCancelable(false);
        pDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pDialog.setContentView(R.layout.progressdialog);
        api_service_new = ApiClient.getClient().create(ApiInterface.class);
        Call<Model_CommonResponse> call = api_service_new.PatentConsentDetails("Bearer " + token, model_patient_consentPost);
        call.enqueue(new Callback<Model_CommonResponse>() {
            @Override
            public void onResponse(Call<Model_CommonResponse> call, Response<Model_CommonResponse> response) {
                if (response.isSuccessful()) {
                    int status = response.body().getStatus();
                    String msg = response.body().getMessage();
                    if (status == 200) {
                        pDialog.dismiss();
                        if (isClickedUser.equalsIgnoreCase("IsUserConfirm")) {
                            Toast.makeText(getActivity(), msg, Toast.LENGTH_SHORT).show();
                            viewPager.setCurrentItem(1);
                            tabLayout.getTabAt(0).setIcon(IsFilledTab[0]);
                            tabLayout.getTabAt(1).setIcon(IstabSelectedIcons[1]);

                        } else {
                            Toast.makeText(getActivity(), msg, Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(getActivity(), Activity_Dashboard.class);
                            startActivity(intent);
                            getActivity().finish();
                        }
                    } else if (status == 400) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), msg, Toast.LENGTH_SHORT).show();
                    } else if (status == 401) {
                        pDialog.dismiss();
                        Toast.makeText(getActivity(), msg, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    pDialog.dismiss();
                    Toast.makeText(getActivity(), getResources().getString(R.string.error_status), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Model_CommonResponse> call, Throwable t) {
                pDialog.dismiss();
                Toast.makeText(getActivity(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }

    // final language translator
    private void TranslateConsentInformed() {
        TranslateAPI translateAPI = new TranslateAPI(Language.AUTO_DETECT, SharedPreferenceFactory.getSharedPreference().getSelectedLanguage(getActivity()),
                "Step, Information, Registration ID, Name, Contact Number, I Agree, Cancel" + "," + getActivity().getResources().getString(R.string.informed_consent_content));

        translateAPI.setTranslateListener(new TranslateAPI.TranslateListener() {
            @Override
            public void onSuccess(String translatedText) {
                Log.i("informedtrans :", translatedText);

                String strSplit[] = translatedText.split("[\\、,.]");
                txt_step.setText("" + strSplit[0]);
                txt_information.setText("" + strSplit[1]);
                txt_registrationid.setText("" + strSplit[2]);
                txt_uname.setText("" + strSplit[3]);
                txt_contactnumber.setText("" + strSplit[4]);
                btn_consentinformed_confirm.setText("" + strSplit[5]);
                btn_consentinformed_cancel.setText("" + strSplit[6]);
                txt_consent_content.setText("" + strSplit[7]);
            }

            @Override
            public void onFailure(String ErrorText) {

            }
        });
    }

}
