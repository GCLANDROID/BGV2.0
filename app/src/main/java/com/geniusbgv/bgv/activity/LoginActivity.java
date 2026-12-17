package com.geniusbgv.bgv.activity;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.os.Bundle;
import android.os.Handler;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.utility.Api;
import com.geniusbgv.bgv.utility.CreativePermission;
import com.geniusbgv.bgv.utility.NetworkConnectionCheck;
import com.geniusbgv.bgv.utility.PrefManager;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.PendingResult;
import com.google.android.gms.common.api.ResultCallback;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResult;
import com.google.android.gms.location.LocationSettingsStates;
import com.google.android.gms.location.LocationSettingsStatusCodes;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;


public class LoginActivity extends AppCompatActivity implements GoogleApiClient.ConnectionCallbacks, GoogleApiClient.OnConnectionFailedListener {
    private static final String TAG = "LoginActivity";
    LinearLayout llSignIn, llPermission, llWelcome, llLogin, llGivePermission, llSign;
    AlertDialog alertDialog, alert1, alert2;
    EditText etUserId, etPassword;
    String responseText;
    String UserRoleID;
    ImageView imgVisible, imginVisible;
    PrefManager prefManager;
    TextView tvGreeting;
    CheckBox ckRemember;
    String UserBranchID;
    private static final int PERMISSION_ALL = 100;
    private CreativePermission myPermission;
    private NetworkConnectionCheck connectionCheck;
    GoogleApiClient googleApiClient;
    TextView tvQRcode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        try {
            intialize();
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        onClick();
    }

    private void intialize() throws UnsupportedEncodingException {
        prefManager = new PrefManager(getApplicationContext());
        llSignIn = (LinearLayout) findViewById(R.id.llSignIn);
        etUserId = (EditText) findViewById(R.id.etUserId);
        etPassword = (EditText) findViewById(R.id.etPassword);
        imginVisible = (ImageView) findViewById(R.id.imginVisible);
        imgVisible = (ImageView) findViewById(R.id.imgVisible);
        prefManager.saveIntenTFlag("1");
        ckRemember = (CheckBox) findViewById(R.id.ckRemember);
        myPermission = new CreativePermission(this, PERMISSION_ALL);
        connectionCheck = new NetworkConnectionCheck(this);
        Log.d("checkflag", prefManager.getcheckflag());
        prefManager.saveIntenTFlag("2");
        llLogin = (LinearLayout) findViewById(R.id.llLogin);
        llWelcome = (LinearLayout) findViewById(R.id.llWelcome);
        llPermission = (LinearLayout) findViewById(R.id.llPermission);
        llGivePermission = (LinearLayout) findViewById(R.id.llGivePermission);
        llSign = (LinearLayout) findViewById(R.id.llSign);
        tvQRcode = (TextView) findViewById(R.id.tvQRcode);
        CheckPermission();
    }

    private void onClick() {
        /*tvQRcode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this,QRCodeScannerActivity.class);
                startActivity(intent);
                finish();
            }
        });*/
        llSign.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                llWelcome.setVisibility(View.GONE);
                llLogin.setVisibility(View.VISIBLE);
            }
        });

        ckRemember.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    prefManager.savecheckflag("1");


                } else {

                }
            }
        });

        if (prefManager.getcheckflag().equals("1")) {
            ckRemember.setChecked(true);
            etPassword.setText(prefManager.getPassWord());
            etUserId.setText(prefManager.getUserId());
        } else {
            ckRemember.setChecked(false);
            etPassword.setText("");
            etUserId.setText("");
        }

        llGivePermission.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CheckPermission();
            }
        });


        llSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (etUserId.getText().toString().length() > 0) {
                    if (etPassword.getText().toString().length() > 0) {
                        try {
                            loginFunction();
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }

                    } else {
                        etPassword.setError("Please enter Password");
                        etPassword.requestFocus();
                    }
                } else {
                    etUserId.setError("Please enter User ID");
                    etUserId.requestFocus();
                }
            }
        });

        imgVisible.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imginVisible.setVisibility(View.VISIBLE);
                imgVisible.setVisibility(View.GONE);
                etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            }
        });

        imginVisible.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imgVisible.setVisibility(View.VISIBLE);
                imginVisible.setVisibility(View.GONE);
                etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());

            }
        });

    }

    public void loginFunction(){
        final ProgressDialog progressBar = new ProgressDialog(this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();

        Log.e(TAG, "username: "+etUserId.getText().toString()
                +"\npassword: "+etPassword.getText().toString());
        AndroidNetworking.post(Api.sManageLogin)
                .addBodyParameter("username", etUserId.getText().toString())
                .addBodyParameter("password", etPassword.getText().toString())
                .addBodyParameter("grant_type", "password")
                //.addHeaders("Content-Type: application/x-www-form-urlencoded")
                .setTag("test")
                .setPriority(Priority.MEDIUM)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.e(TAG, "LOGIN: "+response);
                        progressBar.dismiss();
                        if (response.has("access_token")) {
                            Log.e(TAG, "onResponse: SUCCESS");
                            JSONObject job = response;
                            String access_token = job.optString("access_token");
                            String token_type = job.optString("token_type");
                            String expires_in = job.optString("expires_in");
                            String SecureID = job.optString("SecurID");
                            String issued = job.optString(".issued");
                            String expires = job.optString(".expires");
                            prefManager.saveSecureId(SecureID);
                            prefManager.saveAccessToken(access_token);
                            prefManager.saveUserId(etUserId.getText().toString().trim());
                            prefManager.savePassWord(etPassword.getText().toString().trim());
                            getPostLogin();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressBar.dismiss();
                        Log.e(TAG, "LOGIN_error: "+anError.getErrorBody());
                        try {
                            JSONObject jobError = new JSONObject(anError.getErrorBody());
                            if (jobError.has("error_description")){
                                Toast.makeText(LoginActivity.this, jobError.getString("error_description"), Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(LoginActivity.this, "Network issue, please try after some time", Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    }
                });
    }

    private void getPostLogin() {
        final ProgressDialog progressBar = new ProgressDialog(this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();

        AndroidNetworking.get(Api.sPostLogin)
                .addQueryParameter("id1", prefManager.getSecureId())
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.e(TAG, "POST_LOGIN: "+response.toString(4));
                            JSONObject job1 = response;
                            progressBar.dismiss();
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {
                                JSONArray responseData = job1.optJSONArray("responseData");
                                for (int i = 0; i < responseData.length(); i++) {
                                    JSONObject obj = responseData.getJSONObject(i);
                                    String LoginId = obj.optString("LoginId");
                                    prefManager.saveLoginId(LoginId);
                                    String UserFullName = obj.optString("UserFullName");
                                    prefManager.saveEmpName(UserFullName);
                                    String UserLastLogin = obj.optString("UserLastLogin");
                                    prefManager.saveLoginTime(UserLastLogin);
                                    UserBranchID = obj.optString("UserBranchID");
                                    UserRoleID = obj.optString("UserRoleID").toLowerCase();
                                    boolean IsFirstLogin = obj.optBoolean("IsFirstLogin");
                                    //prefManager.saveUserId(etUserId.getText().toString());
                                    //prefManager.savePassWord(etPassword.getText().toString());
                                    prefManager.saveUserRole(UserRoleID);

                                    cifCheck(etUserId.getText().toString());
                                }
                            } else {
                                Log.e(TAG, "POST_LOGIN: failed");
                            }
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressBar.dismiss();
                        Log.e(TAG, "POST_LOGIN_onError: "+anError);
                    }
                });
    }


    /*public void loginFunction() throws UnsupportedEncodingException {
        byte[] data = etPassword.getText().toString().getBytes("UTF-8");
        String base64 = Base64.encodeToString(data, Base64.DEFAULT);
        Log.d("arupghosh", base64);
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ManageLogin?id1=" + etUserId.getText().toString() + "&id2=" + base64;
        Log.d("inputLogin", surl);
        final ProgressDialog progressBar = new ProgressDialog(this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("inputLogin", response);

                        progressBar.dismiss();


                        try {
                            JSONObject job1 = new JSONObject(response);
                            Log.e("response12", "@@@@@@" + job1);
                            responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {
                                // Toast.makeText(getApplicationContext(),responseText,Toast.LENGTH_LONG).show();

                                JSONArray responseData = job1.optJSONArray("responseData");
                                for (int i = 0; i < responseData.length(); i++) {
                                    JSONObject obj = responseData.getJSONObject(i);
                                    String LoginId = obj.optString("LoginId");
                                    prefManager.saveLoginId(LoginId);
                                    String UserFullName = obj.optString("UserFullName");
                                    prefManager.saveEmpName(UserFullName);
                                    String UserLastLogin = obj.optString("UserLastLogin");
                                    prefManager.saveLoginTime(UserLastLogin);
                                    UserBranchID = obj.optString("UserBranchID");
                                    UserRoleID = obj.optString("UserRoleID").toLowerCase();
                                    boolean IsFirstLogin = obj.optBoolean("IsFirstLogin");
                                    prefManager.saveUserId(etUserId.getText().toString());
                                    prefManager.savePassWord(etPassword.getText().toString());
                                    prefManager.saveUserRole(UserRoleID);
                                }

                                if (UserRoleID.equals("operationaluser")) {
                                    Intent intent = new Intent(LoginActivity.this, UserDashBoardActivity.class);
                                    startActivity(intent);
                                    finish();
                                } else if (UserRoleID.equals("client")) {
                                    Intent intent = new Intent(LoginActivity.this, ClientDashBoardActivity.class);
                                    intent.putExtra("role", UserRoleID);
                                    startActivity(intent);
                                    finish();
                                } else if (UserRoleID.equals("candidate")) {
                                    cifCheck(etUserId.getText().toString());
                                }
                            } else {
                                shoeDialog();

                            }

                            // boolean _status = job1.getBoolean("status");


                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(LoginActivity.this, "Volly Error", Toast.LENGTH_LONG).show();
                        }

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progressBar.dismiss();

                Toast.makeText(LoginActivity.this, "volly 2" + error.toString(), Toast.LENGTH_LONG).show();
                showAlert();
                Log.e("ert", error.toString());
            }
        }) {

        };
        RequestQueue requestQueue = Volley.newRequestQueue(LoginActivity.this);
        requestQueue.add(stringRequest);
    }*/


    private void shoeDialog() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(LoginActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.credential_dialog, null);
        dialogBuilder.setView(dialogView);
        TextView tvResponse = (TextView) dialogView.findViewById(R.id.tvResponse);
        tvResponse.setText(responseText);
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

    private void showAlert() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(LoginActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.slowinternet_dialog, null);
        dialogBuilder.setView(dialogView);
        Button btnTry = (Button) dialogView.findViewById(R.id.btnTry);
        btnTry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    loginFunction();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                alert1.dismiss();


            }
        });
        alert1 = dialogBuilder.create();
        alert1.setCancelable(true);
        Window window = alert1.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alert1.show();
    }

    private void ppAlert() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(LoginActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.pp_dialog, null);
        dialogBuilder.setView(dialogView);

        final Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                alert2.dismiss();
                try {
                    loginFunction();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }, 2000);

        alert2 = dialogBuilder.create();
        alert2.setCancelable(true);
        Window window = alert2.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alert2.show();
    }

    private void showSplash() {

        llPermission.setVisibility(View.GONE);
        llWelcome.setVisibility(View.GONE);


    }


    private void CheckPermission() {
        if (!myPermission.hasPermissions()) {
            myPermission.reqPermisions();
        } else {
            setup();
        }

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_ALL) {
            setup();

        } else {
            finish();
        }
    }

    private void setup() {
        if (connectionCheck.isGPSEnabled()) {
            if (connectionCheck.isNetworkAvailable()) {
                showSplash();
            } else {
                connectionCheck.getNetworkActiveAlert().show();
            }

        } else {
            turnGPSOn();
        }
    }

    private void turnGPSOn() {
        if (googleApiClient == null) {
            googleApiClient = new GoogleApiClient.Builder(this)
                    .addApi(LocationServices.API).addConnectionCallbacks(this)
                    .addOnConnectionFailedListener(LoginActivity.this).build();
            googleApiClient.connect();
            LocationRequest locationRequest = LocationRequest.create();
            locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
            locationRequest.setInterval(30 * 1000);
            locationRequest.setFastestInterval(5 * 1000);
            LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder()
                    .addLocationRequest(locationRequest);

            // **************************
            builder.setAlwaysShow(true); // this is the key ingredient
            // **************************

            PendingResult<LocationSettingsResult> result = LocationServices.SettingsApi
                    .checkLocationSettings(googleApiClient, builder.build());
            result.setResultCallback(new ResultCallback<LocationSettingsResult>() {
                @Override
                public void onResult(LocationSettingsResult result) {
                    final Status status = result.getStatus();
                    final LocationSettingsStates state = result
                            .getLocationSettingsStates();
                    switch (status.getStatusCode()) {
                        case LocationSettingsStatusCodes.SUCCESS:
                            showSplash();
                            break;
                        case LocationSettingsStatusCodes.RESOLUTION_REQUIRED:
                            try {
                                try {
                                    status.startResolutionForResult(LoginActivity.this, 1000);
                                } catch (IntentSender.SendIntentException e) {
                                    // Ignore the error.
                                }
                            } catch (Exception e) {
                                // Ignore the error.
                            }
                            break;
                        case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:

                            break;
                    }
                }
            });
        }
    }


    @Override
    public void onConnected(@Nullable Bundle bundle) {

    }

    @Override
    public void onConnectionSuspended(int i) {

    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1000) {
            if (resultCode == Activity.RESULT_OK) {
                String result = data.getStringExtra("result");
                showSplash();
            }
            if (resultCode == Activity.RESULT_CANCELED) {
                //Write your code if there's no result
                finish();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

    }


    public void cifCheck(String canID) {
        Log.e(TAG, "cifCheck: called");
        final ProgressDialog progressBar = new ProgressDialog(this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();

        AndroidNetworking.get(Api.sGetCIFList)
                .addQueryParameter("id", prefManager.getLoginId())
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.e(TAG, "CIF_CHECK: "+response);
                        JSONObject job1 = response;
                        progressBar.dismiss();
                        Log.e("response12", "@@@@@@" + job1);
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");

                        JSONObject responseData = job1.optJSONObject("responseData");
                        String CIFflag = responseData.optString("flag");
                        prefManager.saveCIF_Flag(CIFflag);
                        LOAchecking(UserRoleID,CIFflag);

                    }

                    @Override
                    public void onError(ANError anError) {
                        progressBar.dismiss();
                        Log.e(TAG, "CIF_CHECK_onError: "+anError);
                    }
                });
    }

    private void LOAchecking(String UserRoleID,String CIFflag  ) {
        final ProgressDialog progressBar = new ProgressDialog(LoginActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        String getLoginId =  prefManager.getLoginId();
        Log.e(TAG, "LOAchecking: "+ getLoginId);
        String Token = prefManager.getAccessToken();
        Log.e(TAG, "LOAchecking: "+Token);
        AndroidNetworking.get(Api.sIsConsent)
                .addQueryParameter("id", prefManager.getLoginId())
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {

                        progressBar.dismiss();
                        JSONObject job1 = response;
                        Log.e("response12", "@@@@@@" + job1);
                        String responseText = job1.optString("responseText");
                        String responseData = job1.optString("responseData");
                        prefManager.saveConsentText(responseData);
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            Intent intent = new Intent(LoginActivity.this, CandidateDashboardActivity.class);
                            intent.putExtra("role", UserRoleID);
                            intent.putExtra("CIFflag",CIFflag);
                            startActivity(intent);
                            finish();
                        } else {
                            Intent intent = new Intent(LoginActivity.this, LOAActivity.class);
                            intent.putExtra("role", UserRoleID);
                            intent.putExtra("CIFflag",CIFflag);
                            startActivity(intent);
                            finish();
                        }

                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "onError: "+anError);
                        progressBar.dismiss();
                    }
                });


/*
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ManageCandidate/IsConsent/" + prefManager.getUserId();
        Log.d("residancelist", surl);
        final ProgressDialog progressBar = new ProgressDialog(CandidateDashboardActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        Log.d("clint", "1");

        StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("responseLogin", response);
                        progressBar.dismiss();
                        candidate_details();

                        try {
                            JSONObject job1 = new JSONObject(response);
                            Log.e("response12", "@@@@@@" + job1);
                            String responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {

                                llLOA.setVisibility(View.GONE);
                                llMain.setVisibility(View.VISIBLE);


                            } else {
                                llLOA.setVisibility(View.VISIBLE);
                                llMain.setVisibility(View.GONE);


                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                            //Toast.makeText(SalaryActivity.this, "Volly Error", Toast.LENGTH_LONG).show();
                        }

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progressBar.dismiss();

                // Toast.makeText(SalaryActivity.this, "volly 2" + error.toString(), Toast.LENGTH_LONG).show();
                Log.e("ert", error.toString());

            }
        }) {

        };
        RequestQueue requestQueue = Volley.newRequestQueue(CandidateDashboardActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));*/

    }


}
