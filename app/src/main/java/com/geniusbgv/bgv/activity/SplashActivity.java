package com.geniusbgv.bgv.activity;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.geniusbgv.bgv.R;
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
import java.util.Calendar;


public class SplashActivity extends AppCompatActivity implements GoogleApiClient.ConnectionCallbacks, GoogleApiClient.OnConnectionFailedListener {

    private static final int PERMISSION_ALL = 100;
    private CreativePermission myPermission;
    private NetworkConnectionCheck connectionCheck;
    GoogleApiClient googleApiClient;
    PrefManager prefManager;
    String UserBranchID,UserRoleID,responseText;
    TextView txtAppVersion,txtYear;
    LinearLayout llGetStarted;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(R.layout.activity_splash);
        intialize();
        //CheckPermission();
    }

    private void intialize(){


        prefManager=new PrefManager(getApplicationContext());
        myPermission = new CreativePermission(this,PERMISSION_ALL);
        connectionCheck = new NetworkConnectionCheck(this);
        Log.d("checkflag",prefManager.getcheckflag());
        prefManager.saveIntenTFlag("2");
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        txtAppVersion = findViewById(R.id.txtAppVersion);
        txtYear = findViewById(R.id.txtYear);
        PackageInfo packageInfo = null;
        try {
            packageInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            String versionName = packageInfo.versionName;
            txtAppVersion.setText(" Version: "+versionName);
            String year = getString(R.string.copyright_sign)  + " " + currentYear;
            txtYear.setText(year);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        llGetStarted = findViewById(R.id.llGetStarted);
        llGetStarted.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(SplashActivity.this, TutorialActivity.class);
                intent.putExtra("role",UserRoleID);
                startActivity(intent);
                finish();
            }
        });
    }

    private void showSplash() {
        final Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (prefManager.getcheckflag().equals("1")) {
                    byte[] data = new byte[0];
                    try {
                        data = prefManager.getPassWord().getBytes("UTF-8");
                    } catch (UnsupportedEncodingException e) {
                        e.printStackTrace();
                    }
                    String base64 = Base64.encodeToString(data, Base64.DEFAULT);
                    Log.d("arupghosh", base64);
                    String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ManageLogin?id1=" + prefManager.getLoginId() + "&id2=" + base64;
                    Log.d("inputLogin", surl);

                    StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
                            new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d("responseLogin", response);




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
                                                prefManager.saveUserRole(UserRoleID);


                                            }

                                            if (UserRoleID.equals("operationaluser")) {
                                                Intent intent = new Intent(SplashActivity.this, UserDashBoardActivity.class);
                                                startActivity(intent);
                                                finish();
                                            } else if (UserRoleID.contains("client")){
                                                Intent intent = new Intent(SplashActivity.this, ClientDashBoardActivity.class);
                                                intent.putExtra("role",UserRoleID);
                                                startActivity(intent);
                                                finish();

                                            }else if (UserRoleID.contains("candidate")){
                                                Intent intent = new Intent(SplashActivity.this, CandidateDashboardActivity.class);
                                                intent.putExtra("role",UserRoleID);
                                                startActivity(intent);
                                                finish();

                                            }
                                        } else {
                                            startActivity(new Intent(SplashActivity.this, LoginDashboardActivity.class));
                                            finish();

                                        }

                                        // boolean _status = job1.getBoolean("status");


                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                        Toast.makeText(SplashActivity.this, "Volly Error", Toast.LENGTH_LONG).show();
                                    }

                                }
                            }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {


                            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
                            finish();
                        }
                    }) {

                    };
                    RequestQueue requestQueue = Volley.newRequestQueue(SplashActivity.this);
                    requestQueue.add(stringRequest);
                    stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                            900000,
                            DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                            DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
                }else {
                    startActivity(new Intent(SplashActivity.this, LoginDashboardActivity.class));
                    finish();
                }
            }
        }, 3000);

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

        if (checkPhonecalls()){
            if (cameraPermission()){
                if (checkLocationPermission()){
                    if (checkWriteExternalPermission()){
                        setup();
                    }else {
                        Toast.makeText(SplashActivity.this,"Storage Permission Denied",Toast.LENGTH_LONG).show();
                        finish();
                    }

                }else {
                    Toast.makeText(SplashActivity.this,"Location Permission Denied",Toast.LENGTH_LONG).show();
                    finish();
                }

            }else {
                Toast.makeText(SplashActivity.this,"Camera Permission Denied",Toast.LENGTH_LONG).show();
                finish();
            }



        }else {
            Toast.makeText(SplashActivity.this,"Phone State Permission Denied",Toast.LENGTH_LONG).show();
            finish();
        }
    }
    private void setup(){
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
                    .addOnConnectionFailedListener(SplashActivity.this).build();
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
                                    status.startResolutionForResult(SplashActivity.this, 1000);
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

    private boolean checkWriteExternalPermission()
    {
        String permission = Manifest.permission.WRITE_EXTERNAL_STORAGE;
        int res = checkCallingOrSelfPermission(permission);
        return (res == PackageManager.PERMISSION_GRANTED);
    }

    private boolean checkLocationPermission()
    {
        String permission = Manifest.permission.ACCESS_FINE_LOCATION;
        int res = checkCallingOrSelfPermission(permission);
        return (res == PackageManager.PERMISSION_GRANTED);
    }

    private boolean checkPhonecalls()
    {
        String permission = Manifest.permission.READ_PHONE_STATE;
        int res = checkCallingOrSelfPermission(permission);
        return (res == PackageManager.PERMISSION_GRANTED);
    }

    private boolean cameraPermission(){
        String permission = Manifest.permission.CAMERA;
        int res = checkCallingOrSelfPermission(permission);
        return (res == PackageManager.PERMISSION_GRANTED);
    }

}
