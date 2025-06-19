package com.example.todoapp;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.concurrent.TimeUnit;

public class RetrofitClient {
    private static final String BASE_URL = "http://192.167.1.5:5131/api/";
    private static Retrofit retrofit = null;
    private static String authToken = null;

    // Установка токена (вызывать после успешного входа)
    public static void setAuthToken(String token) {
        authToken = token;
        retrofit = null; // Сбросить клиент для применения нового токена
    }

    public static ApiService getApiService() {
        if (retrofit == null) {
            // Логирование запросов
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient.Builder clientBuilder = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS);

            // Добавляем интерсептор для авторизации, если токен есть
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