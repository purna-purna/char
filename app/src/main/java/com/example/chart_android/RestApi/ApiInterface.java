package com.example.chart_android.RestApi;

import com.example.chart_android.Models.ModelQRPackageInfo;
import com.example.chart_android.Models.Model_Basic_info_post;
import com.example.chart_android.Models.Model_BloodSugar;
import com.example.chart_android.Models.Model_BptestResult;
import com.example.chart_android.Models.Model_CommonResponse;
import com.example.chart_android.Models.Model_Consent_ImageVerification;
import com.example.chart_android.Models.Model_Country;
import com.example.chart_android.Models.Model_DiagnosisFields;
import com.example.chart_android.Models.Model_DiagnosisTest;
import com.example.chart_android.Models.Model_Diagnosis_Cardio_Test;
import com.example.chart_android.Models.Model_Diagnosis_Details;
import com.example.chart_android.Models.Model_Diagnosis_History;
import com.example.chart_android.Models.Model_Diagnosis_Info;
import com.example.chart_android.Models.Model_Diagnosis_JoinInfo;
import com.example.chart_android.Models.Model_Diagnosis_List;
import com.example.chart_android.Models.Model_Diagnosis_Post;
import com.example.chart_android.Models.Model_Diagnosis_details_post;
import com.example.chart_android.Models.Model_Ecg_Test;
import com.example.chart_android.Models.Model_ExtendedSession;
import com.example.chart_android.Models.Model_FilterDiagnosisDetailsReport;
import com.example.chart_android.Models.Model_Filter_DiagnosisReport;
import com.example.chart_android.Models.Model_GetDiagnosisParameter;
import com.example.chart_android.Models.Model_GetQrcode;
import com.example.chart_android.Models.Model_Langauge;
import com.example.chart_android.Models.Model_LanguageTranslate;
import com.example.chart_android.Models.Model_LoginUserDetails;
import com.example.chart_android.Models.Model_PatientEnroll_Post;
import com.example.chart_android.Models.Model_PatientEnrollment;
import com.example.chart_android.Models.Model_PatientEnrollment_List;
import com.example.chart_android.Models.Model_Patient_Basic_Information;
import com.example.chart_android.Models.Model_Patient_ConsentPost;
import com.example.chart_android.Models.Model_Patient_Diagnosis_Basic_info;
import com.example.chart_android.Models.Model_Patient_EnrollPost;
import com.example.chart_android.Models.Model_Patient_Enrolled_List_Details;
import com.example.chart_android.Models.Model_Patient_Questionaries;
import com.example.chart_android.Models.Model_SendLoginUserDetails;
import com.example.chart_android.Models.Model_SendOtp;
import com.example.chart_android.Models.Model_SentQrcode;
import com.example.chart_android.Models.Model_SentUserOtp;
import com.example.chart_android.Models.Model_Spiro_Pre_Test;
import com.example.chart_android.Models.Model_StateList;
import com.example.chart_android.Models.Model_Urine_Test;
import com.example.chart_android.Models.Model_User_Gender;
import com.example.chart_android.Models.Model_User_Title;
import com.example.chart_android.Models.Model_Userdetails;
import com.example.chart_android.Models.Model_VerifyOtp;
import com.example.chart_android.Models.Model_VitalZDevice;
import com.example.chart_android.Models.Model_VitalZDeviceGetInfo;
import com.example.chart_android.Models.Model_health_outcome_calculator;
import com.example.chart_android.Models.Model_program_questionaries;
import com.example.chart_android.Models.Model_temp_diagnosis_details;
import com.google.gson.JsonObject;

import java.util.ArrayList;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiInterface {

    // @FormUrlEncoded
    @POST("translate")
    Call<ArrayList<Model_LanguageTranslate>> getTranslater(@Header("x-rapidapi-key") String x_rapidapi_key,
                                                           @Header("x-rapidapi-host") String x_rapidapi_host,
                                                           @Query("to") String to, @Query("api-version") String api_version,
                                                           @Query("from") String from, @Body ArrayList<Model_Langauge> model_langauge);

    @POST("/api/v1/login")
    Call<Model_LoginUserDetails> SendUserLogin(@Body Model_SendLoginUserDetails model_sendLoginUserDetails);

    @POST("/api/v1/verify-otp/{patient_id}")
    Call<Model_VerifyOtp> SendOtpToRegistrerNo(@Header("Authorization") String authorization,
                                               @Body Model_SendOtp model_sendOtp, @Path("patient_id") String patient_id);

    @POST("/api/v1/send-otp/{patient_id}")
    Call<Model_VerifyOtp> SentAfterUserPatientEnrolledComplete(@Header("Authorization") String authorization,
                                                               @Body Model_SentUserOtp model_sendOtp, @Path("patient_id") String patient_id);

    @POST("/api/v1/patient-enrollment")
    Call<Model_Patient_EnrollPost> Patient_Enrollment(@Header("Authorization") String authorization,
                                                      @Body Model_PatientEnrollment model_patientEnrollment);

    @GET("/api/v1/user-title")
    Call<Model_User_Title> User_Title();

    @GET("/api/v1/gender-title")
    Call<Model_User_Gender> User_Gender();

    @GET("/api/v1/country")
    Call<Model_Country> GetCountryList();

    @GET("/api/v1/state/{country_id}")
    Call<Model_StateList> GetStateList(@Path("country_id") String country_id);

    @GET("/api/v1/city/{district_id}")
    Call<Model_StateList> GetCityList(@Path("district_id") String district_id);

    @GET("/api/v1/district/{state_id}")
    Call<Model_StateList> GetDistrictList(@Path("state_id") String state_id);

    @GET("/api/v1/healthcare-program")
    Call<Model_PatientEnrollment_List> PatientEnrollmentProgramList(@Header("Authorization") String authorization);

    @POST("/api/v1/consent-approval-denial")
    Call<Model_CommonResponse> PatentConsentDetails(@Header("Authorization") String authorization, @Body Model_Patient_ConsentPost model_patient_consentPost);

    @GET("/api/v1/user")
    Call<Model_Userdetails> UserDetails(@Header("Authorization") String authorization);

    @Multipart
    @POST("/api/v1/image-verification-user")
    Call<Model_CommonResponse> SendOtpSelfieToServer(@Header("Authorization") String authorization,
                                                     @Part("verification_type") RequestBody verification_type,
                                                     @Part MultipartBody.Part image);
//    Call<Model_CommonResponse> SendOtpSelfieToServer(@Header("Authorization") String authorization,
//                                                     @Body Model_Consent_ImageVerification model_consent_imageVerification);

    @GET("/api/v1/diagnosis/test")
    Call<Model_DiagnosisTest> GetDiagnosisTest();

    @POST("/api/v1/diagnosis/basic-information-field")
    Call<Model_DiagnosisFields> GetDiagnosisFields(@Header("Authorization") String authorization,
                                                   @Body Model_Diagnosis_Info model_diagnosis_info);

    @POST("/api/v1/qr-check")
    Call<Model_GetQrcode> SendQRCodeStatusToServer(@Body Model_SentQrcode model_sentQrcode);

    @POST("/api/v1/reagent-validation")
    Call<Model_GetQrcode> QRReagentValidation(@Body ModelQRPackageInfo packageInfo);

    @POST("/api/v1/reagent-usage-confirmation")
    Call<Model_GetQrcode> QRReagentConfirm(@Header("Authorization") String authorization, @Body ModelQRPackageInfo packageInfo);

    @Multipart
    @POST("/api/v1/upload-documents/enrollment")
    Call<Model_CommonResponse> SendDocumentsToServer(@Header("Authorization") String authorization,
                                                     @Part("patient_id") RequestBody patient_id,
                                                     @Part MultipartBody.Part photograph,
                                                     @Part MultipartBody.Part back_photo_id,
                                                     @Part MultipartBody.Part front_photo_id,
                                                     @Part MultipartBody.Part address_proof,
                                                     @Part MultipartBody.Part medical_license);

    // when user click the parent diagnosis at the time pass id to this api for diaglog
    //@GET("/api/v1/diagnosis/parameter/{ID}") - Deprecated
    @GET("/api/v1/diagnosis/form-data/{ID}")
    Call<Model_GetDiagnosisParameter> GetDiagnosisParameter(@Path("ID") String id); // when user click the blood pressure like after shown test

    @POST("/api/v1/patient-enrolled-list/authorized")
    Call<Model_Patient_Enrolled_List_Details> GetPatient_Enrolled_List(@Header("Authorization") String authorization,
                                                                       @Body Model_PatientEnroll_Post model_patientEnroll_post);

    @POST("/api/v1/diagnosis-list/authorized")
    Call<Model_Diagnosis_History> GetPatientDiagnosisList(@Header("Authorization") String authorization,
                                                          @Body Model_Diagnosis_List model_diagnosis_list);

    @POST("/api/v1/diagnosis-details")
    Call<Model_Diagnosis_Details> GetDiagnosisDetails(@Header("Authorization") String authorization,
                                                      @Body Model_Diagnosis_details_post model_diagnosis_details);

    // temporary api
    @POST("/api/v1/temp-diagnosis-details")
    Call<Model_temp_diagnosis_details> GetDiagnosisDetailsTemp(@Header("Authorization") String authorization,
                                                               @Body Model_Diagnosis_details_post model_diagnosis_details);

    @POST("/api/v1/diagnosis/patient-basic-information")
    Call<Model_Patient_Basic_Information> GetDiagnosisPatient_BasicInfo(@Header("Authorization") String authorization,
                                                                        @Body Model_Patient_Diagnosis_Basic_info model_patient_diagnosis_info);

    @Multipart
    @POST("/api/v1/diagnosis")
    Call<Model_Diagnosis_Post> SentDiagnosisToServer(@Header("Authorization") String authorization,
                                                     @Part MultipartBody form_data,
                                                     @Part("patient_id") RequestBody patient_id,
                                                     @Part("notes") RequestBody notes,
                                                     @Part MultipartBody.Part document_data);


   /* @Multipart
    @POST("/api/v1/diagnosis")
    Call<Model_Diagnosis_Post> SentDiagnosisToServer(@Header("Authorization") String authorization,
                                                     @Part("form_data[][form_id]") RequestBody form_id,
                                                     @Part("form_data[][field_data][][parameter_id]") RequestBody parameter_id,
                                                     @Part("form_data[][field_data][][unit_id]") RequestBody unit_id,
                                                     @Part("form_data[][field_data][][value]") RequestBody value,
                                                     @Part("patient_id") RequestBody patient_id,
                                                     @Part("notes") RequestBody notes,
                                                     @Part MultipartBody.Part document_data);*/

    @POST("/api/v1/temp-diagnosis")
    Call<Model_Diagnosis_Post> SendDiagnosisData(@Header("Authorization") String authorization,
                                                 @Body Model_Diagnosis_JoinInfo form_data_new);

/*
    @POST("/api/v1/diagnosis")
    Call<Model_Diagnosis_Post> SentDiagnosisToServer(@Header("Authorization") String authorization,
                                                     @Part("patient_id") RequestBody patient_id,
                                                     @Part("notes") RequestBody notes,
                                                     @Part MultipartBody.Part document_data);
*/


    @POST("/api/v1/vitalz-connection")
    Call<Model_VitalZDeviceGetInfo> ConnectVitalZDevice(@Header("Authorization") String authorization,
                                                        @Body Model_VitalZDevice model_vitalZDevice);

    @POST("/api/v1/diagnosis/basic-information")
    Call<Model_CommonResponse> SendBasicInfoFieldToServer(@Header("Authorization") String authorization,
                                                          @Body Model_Basic_info_post model_basic_info_post);

    @GET("healthe/bp")
    Call<Model_BptestResult> GetTestResultData();

    @GET("healthe/glucose")
    Call<Model_BloodSugar> GetBloodSugar();

    @GET("healthe/cardio")
    Call<Model_Diagnosis_Cardio_Test> GetCardioTest();

    @GET("healthe/omni/{calibration_text}")
    Call<JsonObject> Get_Omni_Test(@Path("calibration_text") String calibrationString);

    @GET("healthe/spiro_pre")
    Call<Model_Spiro_Pre_Test> GetSpiro_Pre_Test();

    @GET("healthe/ecg")
    Call<Model_Ecg_Test> GetECGTest();

    @GET("healthe/urine")
    Call<Model_Urine_Test> GetUrineTest();

    @GET("/api/v1/program-questionnaire/{program_id}")
    Call<Model_program_questionaries> GetProgram_Questionaries(@Path("program_id") String program_id);

    @POST("/api/v1/patient-questionnaire")
    Call<Model_CommonResponse> SendPatientQuestionaries(@Header("Authorization") String authorization,
                                                        @Body Model_Patient_Questionaries model_patient_questionaries);

    @POST("/api/v1/temp-filter-diagnosis-details")
    Call<Model_FilterDiagnosisDetailsReport> FilterDiagosisDetails(@Header("Authorization") String authorization,
                                                                   @Body Model_Filter_DiagnosisReport model_filter_diagnosisReport);

    @POST("/api/v1/extend-session")
    Call<Model_ExtendedSession> User_requesttoextend_session(@Header("Authorization") String authorization);

    // 5th march
    @POST("/api/v1/health-outcome-calculator/{diagnosis_id}")
    Call<Model_health_outcome_calculator> Health_OutCome_Calculator_(@Header("Authorization") String authorization,
                                                                    @Path("diagnosis_id") String diagnosis_id);


    @POST("/api/v1/health-outcome-calculator/{diagnosis_id}")
    Call<Model_health_outcome_calculator> Health_OutCome_Calculator(@Header("Authorization") String authorization,
                                                @Path("diagnosis_id") String diagnosis_id);

}
