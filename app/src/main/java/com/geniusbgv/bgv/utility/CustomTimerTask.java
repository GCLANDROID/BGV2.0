package com.geniusbgv.bgv.utility;

import android.content.Context;
import android.os.Handler;
import android.util.Log;

import java.util.TimerTask;

public class CustomTimerTask  extends TimerTask {
    private Context context;
    private Handler mHandler = new Handler();

    public CustomTimerTask(Context con) {
        this.context = con;
    }



    @Override
    public void run() {
        new Thread(new Runnable() {

            public void run() {

                mHandler.post(new Runnable() {
                    public void run() {
                        Log.d("PRINT","0000");

                    }
                });
            }
        }).start();

    }
}
