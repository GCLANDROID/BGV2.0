package com.geniusbgv.bgv.activity.cifform;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.RoomDatabase.AppDatabase;
import com.geniusbgv.bgv.activity.CandidateDashboardActivity;
import com.geniusbgv.bgv.activity.SuccessActivity;
import com.geniusbgv.bgv.adapter.BGCCheckAdapter;
import com.geniusbgv.bgv.model.BGCChecksModel;
import com.geniusbgv.bgv.model.CIF_Option_Model;
import com.geniusbgv.bgv.utility.Api;
import com.geniusbgv.bgv.utility.PrefManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class BGCCheckActivity extends AppCompatActivity {
    private static final String TAG = "CIFDocumentActivity";
    ArrayList<BGCChecksModel>itemList=new ArrayList<>();
    PrefManager prefManager;
    RecyclerView rvItem;
    TextView tvSave,tvSkip;
    LinearLayout llEducation,lLEmployer,llRefernce;
    ImageView imgBack,imgHome;
    AppDatabase appDatabase;
    int allCheckDocumentCount=0;
    AlertDialog alertDialog;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(R.layout.activity_cifdocument);
        initView();
    }

    private void initView(){
        prefManager=new PrefManager(BGCCheckActivity.this);
        appDatabase = AppDatabase.getDatabaseInstance(this);
        llEducation=(LinearLayout)findViewById(R.id.llEducation);
        lLEmployer=(LinearLayout)findViewById(R.id.lLEmployer);
        llRefernce=(LinearLayout)findViewById(R.id.llRefernce);
        rvItem=(RecyclerView)findViewById(R.id.rvItem);
        RecyclerView.LayoutManager lm = new LinearLayoutManager(this);
        rvItem.setLayoutManager(lm);
        getCheck();
        tvSkip=(TextView) findViewById(R.id.tvSkip);
        tvSave=(TextView) findViewById(R.id.tvSave);
        imgBack = (ImageView) findViewById(R.id.imgBack);
        imgHome = (ImageView) findViewById(R.id.imgHome);
        tvSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (itemList.size() == allCheckDocumentCount){
                    appDatabase.CIFDao().insert(new CIF_Option_Model(7,"Edit Other Documents Information"));
                    Intent intent = new Intent(BGCCheckActivity.this, SuccessActivity.class);
                    intent.putExtra("flag", "1");
                    startActivity(intent);
                    finish();
                } else {
                    shoeDialog("Please ensure that at least one document is uploaded for each check.");
                }
            }
        });
        tvSkip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(BGCCheckActivity.this, SuccessActivity.class);
                intent.putExtra("flag", "1");
                startActivity(intent);
                finish();
            }
        });
        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
        imgHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(BGCCheckActivity.this, CandidateDashboardActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    public void getCheck() {
        final ProgressDialog progressDialog=new ProgressDialog(BGCCheckActivity.this);
        progressDialog.setMessage("Loading..");
        progressDialog.setCancelable(false);
        progressDialog.show();

        AndroidNetworking.get(Api.sVerificationTypeDropDown)
                .addQueryParameter("loginID", prefManager.getUserId())
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.e(TAG, "GET_EMPLOYMENT_HISTORY: "+response);
                            progressDialog.dismiss();
                            allCheckDocumentCount=0;
                            itemList.clear();
                            educationcheckAvailibity();
                            JSONObject ob = response;
                            JSONArray responseData = ob.optJSONArray("responseData");
                            boolean responseStatus = ob.optBoolean("responseStatus");
                            if (responseStatus){
                               for (int i=0;i<responseData.length();i++){
                                   JSONObject responseDataOBJ=responseData.getJSONObject(i);
                                   String VerificationType="";
                                   if (responseDataOBJ.optString("VerificationType").equals("Select Verification Type")){
                                       VerificationType = "Upload document by type:-";
                                   } else {
                                       VerificationType = responseDataOBJ.optString("VerificationType");
                                   }
                                   String VerificationID=responseDataOBJ.optString("VerificationID");
                                   if (responseDataOBJ.optString("VerificationType").equalsIgnoreCase("Educational Check")
                                           || responseDataOBJ.optString("VerificationType").equalsIgnoreCase("Professional Check")
                                           || responseDataOBJ.optString("VerificationType").equalsIgnoreCase("Reference Check")){
                                       continue;
                                   }
                                   String IsDocAvailable="";
                                   if (responseDataOBJ.has("IsDocAvailable")){
                                       IsDocAvailable = (responseDataOBJ.optString("IsDocAvailable").equals("null"))?"0":responseDataOBJ.optString("IsDocAvailable");
                                       allCheckDocumentCount += Integer.parseInt(IsDocAvailable);
                                   }
                                   BGCChecksModel checksModel=new BGCChecksModel();
                                   checksModel.setVerficationName(VerificationType);
                                   checksModel.setVerficationID(VerificationID);
                                   checksModel.setIsDocAvailable(IsDocAvailable);
                                   itemList.add(checksModel);
                               }
                               BGCCheckAdapter checkAdapter=new BGCCheckAdapter(itemList, BGCCheckActivity.this);
                               rvItem.setAdapter(checkAdapter);
                               allCheckDocumentCount++;
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "GET_EMPLOYMENT_HISTORY_onError: "+anError);
                        progressDialog.dismiss();
                    }
                });

    }


    private void educationcheckAvailibity() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/Case/CheckavAilable?ID=" + prefManager.getUserId() + "&Type=2";
        //String surl = Api.sCheckavAilable+"?ID=" + prefManager.getLoginId() + "&Type=2";
        Log.e(TAG, "surl: "+surl);
        final ProgressDialog progressBar = new ProgressDialog(BGCCheckActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        Log.d("clint", "1");
        String NEW_API = Api.sCheckavAilable+"?ID=" + prefManager.getLoginId() + "&Type=2";
        String token = prefManager.getAccessToken();

        Log.e(TAG, "checkAvailibity: NEW_API: "+NEW_API);
        Log.e(TAG, "checkAvailibity: token: "+token);

        AndroidNetworking.get(NEW_API)
                .addHeaders("Authorization", "Bearer "+token)
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.e(TAG, "CHECK_AVAILABLE_EDUCATION: " + response.toString(4));
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        employercheckAvailibity();
                        progressBar.dismiss();
                        JSONObject job1 = response;
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            llEducation.setVisibility(View.VISIBLE);

                        } else {
                            llEducation.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "CHECK_AVAILABLE_EDUCATION_onError: "+anError);
                        progressBar.dismiss();
                    }
                });





    }

    private void employercheckAvailibity() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/Case/CheckavAilable?ID=" + prefManager.getUserId() + "&Type=2";
        //String surl = Api.sCheckavAilable+"?ID=" + prefManager.getLoginId() + "&Type=2";
        Log.e(TAG, "surl: "+surl);
        final ProgressDialog progressBar = new ProgressDialog(BGCCheckActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        Log.d("clint", "1");
        String NEW_API = Api.sCheckavAilable+"?ID=" + prefManager.getLoginId() + "&Type=3";
        String token = prefManager.getAccessToken();

        Log.e(TAG, "checkAvailibity: NEW_API: "+NEW_API);
        Log.e(TAG, "checkAvailibity: token: "+token);

        AndroidNetworking.get(NEW_API)
                .addHeaders("Authorization", "Bearer "+token)
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.e(TAG, "CHECK_AVAILABLE_EDUCATION: " + response.toString(4));
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        referncecheckAvailibity();
                        progressBar.dismiss();
                        JSONObject job1 = response;
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            lLEmployer.setVisibility(View.VISIBLE);

                        } else {
                            lLEmployer.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "CHECK_AVAILABLE_EDUCATION_onError: "+anError);
                        progressBar.dismiss();
                    }
                });





    }

    private void referncecheckAvailibity() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/Case/CheckavAilable?ID=" + prefManager.getUserId() + "&Type=2";
        //String surl = Api.sCheckavAilable+"?ID=" + prefManager.getLoginId() + "&Type=2";
        Log.e(TAG, "surl: "+surl);
        final ProgressDialog progressBar = new ProgressDialog(BGCCheckActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        Log.d("clint", "1");
        String NEW_API = Api.sCheckavAilable+"?ID=" + prefManager.getLoginId() + "&Type=4";
        String token = prefManager.getAccessToken();

        Log.e(TAG, "checkAvailibity: NEW_API: "+NEW_API);
        Log.e(TAG, "checkAvailibity: token: "+token);

        AndroidNetworking.get(NEW_API)
                .addHeaders("Authorization", "Bearer "+token)
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.e(TAG, "CHECK_AVAILABLE_EDUCATION: " + response.toString(4));
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                        progressBar.dismiss();
                        JSONObject job1 = response;
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            llRefernce.setVisibility(View.VISIBLE);

                        } else {
                            llRefernce.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "CHECK_AVAILABLE_EDUCATION_onError: "+anError);
                        progressBar.dismiss();
                    }
                });
    }

    private void shoeDialog(String message) {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(BGCCheckActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.credential_dialog, null);
        dialogBuilder.setView(dialogView);
        TextView tvResponse = (TextView) dialogView.findViewById(R.id.tvResponse);
        tvResponse.setText(message);
        Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alertDialog.dismiss();
            }
        });
        alertDialog = dialogBuilder.create();
        alertDialog.setCancelable(true);
        Window window = alertDialog.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alertDialog.show();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        getCheck();
    }
}