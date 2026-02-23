package com.example.todoapp;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

import java.io.InputStream;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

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

            // Настройка SSL для самоподписанного сертификата
            try {
                X509TrustManager trustManager = createTrustManager(context);
                SSLContext sslContext = createSslContext(trustManager);
                clientBuilder.sslSocketFactory(sslContext.getSocketFactory(), trustManager);
                clientBuilder.hostnameVerifier((hostname, session) -> true);
            } catch (Exception e) {
                e.printStackTrace();
            }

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

    private static X509TrustManager createTrustManager(Context context) throws Exception {
        CertificateFactory cf = CertificateFactory.getInstance("X.509");
        InputStream caInput = context.getResources().openRawResource(R.raw.my_ca);
        X509Certificate caCert = (X509Certificate) cf.generateCertificate(caInput);
        caInput.close();

        final X509Certificate finalCaCert = caCert;
        return new X509TrustManager() {
            @Override
            public void checkClientTrusted(X509Certificate[] chain, String authType) {
                // не используется
            }

            @Override
            public void checkServerTrusted(X509Certificate[] chain, String authType)
                    throws java.security.cert.CertificateException {
                if (chain == null || chain.length == 0) {
                    throw new java.security.cert.CertificateException("No certificates");
                }
                if (!finalCaCert.equals(chain[0])) {
                    throw new java.security.cert.CertificateException("Untrusted certificate");
                }
            }

            @Override
            public X509Certificate[] getAcceptedIssuers() {
                return new X509Certificate[]{finalCaCert};
            }
        };
    }

    private static SSLContext createSslContext(X509TrustManager trustManager) throws Exception {
        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, new TrustManager[]{trustManager}, null);
        return sslContext;
    }
}