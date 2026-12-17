package com.geniusbgv.bgv.ApplicationClass;

import android.app.Application;

import com.androidnetworking.AndroidNetworking;
import com.geniusbgv.bgv.utility.UnsafeOkHttpClient;

public class App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        AndroidNetworking.initialize(
                getApplicationContext(),
                UnsafeOkHttpClient.getUnsafeOkHttpClient());
    }
}
