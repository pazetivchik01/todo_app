package com.example.todoapp;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    public static String BASE_URL = "";
    private static Retrofit retrofit = null;
    private static String authToken = null;

    public static void setAuthToken(String token) {
        authToken = token;
        retrofit = null;
    }

    public static boolean checkHost(Activity activity) {
        if (BASE_URL.isEmpty()) {
            SharedPreferences sp = activity.getApplicationContext().getSharedPreferences("ip", Context.MODE_PRIVATE);
            BASE_URL = sp.getString("host", "");
            return !BASE_URL.isEmpty();
        }
        return true;
    }

    public static void setBaseUrl(String newUrl) {
        if (!newUrl.equals(BASE_URL)) {
            BASE_URL = newUrl;
            retrofit = null;
        }
    }

    public static ApiService getApiService(Context context) {
        if (retrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient.Builder clientBuilder = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .connectTimeout(5, TimeUnit.SECONDS)
                    .readTimeout(5, TimeUnit.SECONDS)
                    .writeTimeout(5, TimeUnit.SECONDS);


            if (authToken != null && !authToken.isEmpty()) {
                clientBuilder.addInterceptor(new AuthInterceptor(authToken));
            }

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(clientBuilder.build())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(ApiService.class);
    }
}