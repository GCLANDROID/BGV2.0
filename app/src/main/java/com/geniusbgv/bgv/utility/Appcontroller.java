package com.geniusbgv.bgv.utility;

import android.app.Application;
import android.os.StrictMode;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.ImageLoader;



public class Appcontroller extends Application {
    private RequestQueue mRequestQueue;
    private ImageLoader mImageLoader;

    private static Appcontroller mInstance;

    @Override
    public void onCreate() {
        super.onCreate();
        StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
        StrictMode.setVmPolicy(builder.build());
        mInstance = this;
    }

    public static synchronized Appcontroller getInstance() {
        return mInstance;
    }






}
