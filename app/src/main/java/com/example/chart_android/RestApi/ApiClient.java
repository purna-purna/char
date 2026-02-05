package com.example.chart_android.RestApi;

import com.example.chart_android.BuildConfig;
import com.google.gson.Gson;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;



public class ApiClient {

    private static Retrofit retrofit = null;
    private static Retrofit retrofitapp = null;
    private static Retrofit retrofit_test = null;
    private static OkHttpClient client = null;
    public static Gson gson = new Gson();

    public static final String BASEAPI = "https://microsoft-translator-text.p.rapidapi.com/";

   // public static final String BASE_URL = "https://chart-backend.herokuapp.com";
   // public static final String BASE_URL = "http://13.233.70.135:3000";
    public static final String BASE_URL = BuildConfig.API_BASE_URL;

    public static final String Testresult = "http://192.168.127.100:9090";

    public static Retrofit getClient() {

        if (client == null) {
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.level(HttpLoggingInterceptor.Level.BODY);
            client = new OkHttpClient.Builder()
                    .addInterceptor(loggingInterceptor)
                    .connectTimeout(100, TimeUnit.SECONDS)
                    .readTimeout(100, TimeUnit.SECONDS).build();
        }

        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();
        }
        return retrofit;
    }

    public static Retrofit getClientApi() {

        if (retrofitapp == null) {
            retrofitapp = new Retrofit.Builder()
                    .baseUrl(BASEAPI)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofitapp;
    }

    public static Retrofit getTestApi(String uri) {
        if (client == null) {
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.level(HttpLoggingInterceptor.Level.BODY);
            client = new OkHttpClient.Builder()
                    .addInterceptor(loggingInterceptor)
                    .connectTimeout(45, TimeUnit.SECONDS)
                    .readTimeout(45, TimeUnit.SECONDS).build();
        }
        return new Retrofit.Builder()
                .baseUrl(uri)
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .build();
    }

}
