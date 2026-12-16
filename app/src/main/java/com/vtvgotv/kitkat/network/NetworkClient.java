package com.vtvgotv.kitkat.network;

import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;

public class NetworkClient {
    private static NetworkClient instance;
    private final OkHttpClient client;

    private NetworkClient() {
        OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true);
        Tls12SocketFactory.enableTls12OnPreLollipop(builder);
        this.client = builder.build();
    }

    public static synchronized NetworkClient getInstance() {
        if (instance == null) {
            instance = new NetworkClient();
        }
        return instance;
    }

    public OkHttpClient getClient() {
        return client;
    }
}
