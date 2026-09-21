package com.geniusbgv.bgv.activity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.utility.Api;
import com.geniusbgv.bgv.utility.PrefManager;

import org.json.JSONObject;


public class SuccessActivity extends AppCompatActivity implements View.OnClickListener {
    private static final String TAG = "SuccessActivity";
    Button btnOk;
    PrefManager prefManager;
    String flag;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(R.layout.activity_success);

        initializer();

    }

    private void initializer() {
        prefManager = new PrefManager(SuccessActivity.this);
        btnOk=(Button)findViewById(R.id.btnOk);
        btnOk.setOnClickListener(this);

    }


    @Override
    public void onClick(View v) {
            if (prefManager.getCIFFlag().equals("1")) {
                final_submission_check();
            }else {
                Intent intent = new Intent(SuccessActivity.this, CandidateDashboardActivity.class);
                startActivity(intent);
                finish();
            }
        }

    public void final_submission_check(){
        String url="https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIF/getCIFFinal?CandidateID="+prefManager.getCandidateId()+"&step=6";
        //String url="https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIF/getCIFFinal?CandidateID=CA00103806&step=6";
        final ProgressDialog progressDialog = new ProgressDialog(SuccessActivity.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        AndroidNetworking.get(Api.sGetCIF_Final)
                .addQueryParameter("CandidateID", prefManager.getLoginId())
                .addQueryParameter("step", "6")
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.e(TAG, "GET_CIF_FINAL_LIST: "+response);
                        progressDialog.dismiss();
                        try{
                            JSONObject ob = response;
                            boolean responseStatusob = ob.optBoolean("responseStatus");
                            Intent intent = new Intent(SuccessActivity.this, CandidateDashboardActivity.class);
                            startActivity(intent);
                            finish();
                        }catch(Exception e){
                            e.printStackTrace();
                        }

                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "GET_CIF_FINAL_LIST_onError: "+anError);
                        progressDialog.dismiss();
                    }
                });

        /*StringRequest sr=new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                Log.i("responsesuccess", response);
                progressDialog.dismiss();
                try{
                    JSONObject ob=new JSONObject(response);
                    boolean responseStatusob=ob.optBoolean("responseStatus");

                    Intent intent = new Intent(SuccessActivity.this, CandidateDashboardActivity.class);
                    startActivity(intent);
                    finish();

                }catch(Exception e){
                    e.printStackTrace();}


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.e("Error",error.getMessage());
            }
        });
        Volley.newRequestQueue(getApplicationContext()).add(sr);*/
    }
}