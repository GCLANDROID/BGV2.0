package com.geniusbgv.bgv.activity;

import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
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
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.RoomDatabase.AppDatabase;
import com.geniusbgv.bgv.activity.cifform.BGCCheckActivity;
import com.geniusbgv.bgv.activity.cifform.EducationalInformation;
import com.geniusbgv.bgv.activity.cifform.EmploymentHistoryActivity;
import com.geniusbgv.bgv.activity.cifform.FamilyMemberDetailsActivity;
import com.geniusbgv.bgv.activity.cifform.PersonalInformationActivity;
import com.geniusbgv.bgv.activity.cifform.RefrenceCheck;
import com.geniusbgv.bgv.model.CIF_Option_Model;
import com.geniusbgv.bgv.utility.Api;
import com.geniusbgv.bgv.utility.AppData;
import com.geniusbgv.bgv.utility.PrefManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class CandidateDashboardActivity extends AppCompatActivity {
    private static final String TAG = "CandidateDashboardActiv";
    private static final String MY_TAG = "Candidate_Dashboard";
    PrefManager prefManager;
    String devId;
    TextView tvGreeting, tvEmployeeName, tvLoginDateTime;
    ImageView imgLogOut;
    String versionchecking, version;
    AlertDialog alertDialog;
    LinearLayout llCIF, llResendtial;
    LinearLayout llMain, llTutorial;
    String cifCode;
    String userChoosenTask1;
    String CIFflag;
    AppDatabase appDatabase;
    List<CIF_Option_Model> cifOptionList;
    ArrayList<String> CIF_CheckList=new ArrayList<>();
    ConstraintLayout clAddressVerification,clBGCFrom;
    TextView txtCandidateID;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(R.layout.activity_candidate_dashboard);
        initView();
        onClick();
        getCheck();
    }

    private void initView() {
        prefManager = new PrefManager(CandidateDashboardActivity.this);
        appDatabase = AppDatabase.getDatabaseInstance(this);
        clAddressVerification = findViewById(R.id.clAddressVerification);
        clBGCFrom = findViewById(R.id.clBGCFrom);
        txtCandidateID = findViewById(R.id.txtCandidateID);
        //llResendtial = (LinearLayout) findViewById(R.id.llResendtial);
        /*if (getIntent().getStringExtra("CIFflag") != null) {
            CIFflag = getIntent().getStringExtra("CIFflag");
        } else {
            CIFflag = "0";
        }*/

        //llCIF = (LinearLayout) findViewById(R.id.llCIF);
        /*if (CIFflag.equals("1")){
            llCIF.setVisibility(View.VISIBLE);
        }else {
            llCIF.setVisibility(View.GONE);
        }*/
        if (prefManager.getCIF_Flag().equals("1")) {
            clAddressVerification.setVisibility(View.VISIBLE);
        } else {
            clAddressVerification.setVisibility(View.GONE);
        }

        devId = UUID.randomUUID().toString();

        tvGreeting = (TextView) findViewById(R.id.tvGreeting);
        Calendar c = Calendar.getInstance();
        int timeOfDay = c.get(Calendar.HOUR_OF_DAY);

        if (timeOfDay >= 0 && timeOfDay < 12) {
            tvGreeting.setText("Good Morning,");
        } else if (timeOfDay >= 12 && timeOfDay < 16) {
            tvGreeting.setText("Good Afternoon,");
        } else if (timeOfDay >= 16 && timeOfDay < 21) {
            tvGreeting.setText("Good Evening,");
        } else if (timeOfDay >= 21 && timeOfDay < 24) {

            tvGreeting.setText("Good Evening,");
        }
        tvEmployeeName = (TextView) findViewById(R.id.tvEmployeeName);
        tvEmployeeName.setText(prefManager.getEmpName());
        txtCandidateID.setText("ID: "+ prefManager.getUserId());
        prefManager.saveCandName(tvEmployeeName.getText().toString());
        Date d = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a");
        String currentDateTimeString = sdf.format(d);

        Date dof = Calendar.getInstance().getTime();
        System.out.println("Current time => " + c);

        SimpleDateFormat df = new SimpleDateFormat("dd-MMM-yyyy");
        String formattedDate = df.format(dof);

        String date = formattedDate + "  " + currentDateTimeString;


        tvLoginDateTime = (TextView) findViewById(R.id.tvLoginDateTime);

        imgLogOut = (ImageView) findViewById(R.id.imgLogOut);

        try {
            PackageInfo pInfo = getApplicationContext().getPackageManager().getPackageInfo(getPackageName(), 0);
            version = pInfo.versionName.concat("");
            int verCode = pInfo.versionCode;
            Log.d("sddk", version);
            Log.d("sdkl", String.valueOf(verCode));
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }


        //tvLoginDateTime.setText("Application Version: " + version);


        llMain = (LinearLayout) findViewById(R.id.llMain);

        //llTutorial = (LinearLayout) findViewById(R.id.llTutorial);

    }

    private void onClick() {
        /*imgLogOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CandidateDashboardActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
                prefManager.saveDocSubmitFlag("0");
            }
        });*/
        //llResendtial.setOnClickListener(new View.OnClickListener() {
        clAddressVerification.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.e(TAG, "onClick: called");
                upDstecheckforVerfication();
            }
        });

       /* llTutorial.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), VideoViewActivity.class);
                startActivity(i);
            }
        });*/
        //llCIF.setOnClickListener(new View.OnClickListener() {
        clBGCFrom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                upDstecheckforCIF();

            }
        });

    }


    public void versionCheck() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageJobcard?id1=APIVersion";
        Log.d("inputCheck", surl);
        final ProgressDialog progressBar = new ProgressDialog(this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("responseLogin", response);
                        if (!isFinishing() && !isDestroyed()
                                && progressBar != null && progressBar.isShowing()) {
                            progressBar.dismiss();
                        }
                        candidate_details();
                        try {
                            JSONObject job1 = new JSONObject(response);
                            Log.e("response12", "@@@@@@" + job1);
                            String responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {
                                JSONArray responseData = job1.optJSONArray("responseData");
                                versionchecking = responseData.toString().replace("[", "").replace("]", "").replace("\"", " ").replace(" ", "");
                                Log.d("versionchecking", versionchecking);
                            } else {


                            }
                            // boolean _status = job1.getBoolean("status");
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(CandidateDashboardActivity.this, "Volly Error", Toast.LENGTH_LONG).show();
                        }

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progressBar.dismiss();
                Toast.makeText(CandidateDashboardActivity.this, "volly 2" + error.toString(), Toast.LENGTH_LONG).show();
                Log.e("ert", error.toString());
            }
        }) {

        };
        RequestQueue requestQueue = Volley.newRequestQueue(CandidateDashboardActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                900000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
    }

    private void upDateAlert() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(CandidateDashboardActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.dialog_update_alert, null);
        dialogBuilder.setView(dialogView);
        TextView tvAttenDate = (TextView) dialogView.findViewById(R.id.tvAttenDate);
        tvAttenDate.setText("New update available");
        Button btnSkip = (Button) dialogView.findViewById(R.id.btnSkip);

        Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Uri uri = Uri.parse("market://details?id=" + getApplicationContext().getPackageName());
                Intent goToMarket = new Intent(Intent.ACTION_VIEW, uri);
                // To count with Play market backstack, After pressing back button,
                // to taken back to our application, we need to add following flags to intent.
                goToMarket.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY |
                        Intent.FLAG_ACTIVITY_NEW_DOCUMENT |
                        Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
                try {
                    startActivity(goToMarket);
                } catch (ActivityNotFoundException e) {
                    startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse("http://play.google.com/store/apps/details?id=" + getApplicationContext().getPackageName())));
                }
                alertDialog.dismiss();
            }
        });


        alertDialog = dialogBuilder.create();
        alertDialog.setCancelable(false);
        Window window = alertDialog.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alertDialog.show();
    }


    private void candidate_details() {
        final ProgressDialog progressDialog = new ProgressDialog(CandidateDashboardActivity.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        AndroidNetworking.get(Api.sCandidateDetails)
                .addQueryParameter("id", prefManager.getLoginId())
                .addHeaders("Authorization", "Bearer " + prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.e(MY_TAG, "CANDIDATE_DETAILS: " + response.toString(4));
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        progressDialog.dismiss();
                        try {
                            JSONObject ob = response;
                            JSONArray ar = ob.getJSONArray("responseData");

                            JSONObject ob1 = ar.getJSONObject(0);
                            String CandidateID = ob1.optString("CandidateID");
                            prefManager.saveCandidateId(CandidateID);
                            CIFIntent(CandidateID);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "onError: " + anError);
                        progressDialog.dismiss();
                    }
                });







        /*String url = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageLogin/CandidateDetails/" + prefManager.getUserId();
        Log.d("cnadidateURL", url);
        final ProgressDialog progressDialog = new ProgressDialog(CandidateDashboardActivity.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();
        StringRequest sr = new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Log.i("response", response);
                    progressDialog.dismiss();
                    JSONObject ob = new JSONObject(response);
                    JSONArray ar = ob.getJSONArray("responseData");

                    JSONObject ob1 = ar.getJSONObject(0);
                    String CandidateID = ob1.optString("CandidateID");
                    prefManager.saveCandidateId(CandidateID);
                    CIFIntent(CandidateID);


                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progressDialog.dismiss();
                Toast.makeText(CandidateDashboardActivity.this, "Server Error", Toast.LENGTH_SHORT).show();
            }
        });
        Volley.newRequestQueue(getApplicationContext()).add(sr);*/
    }

    private void CIFIntent(String canID) {
        String url = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIF/GetCIFSteps?CandidateID=" + canID;
        Log.d("CIFUrl", url);
        final ProgressDialog progressDialog = new ProgressDialog(CandidateDashboardActivity.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        AndroidNetworking.get(Api.sCIFSteps)
                .addQueryParameter("CandidateID", prefManager.getLoginId())
                .addHeaders("Authorization", "Bearer " + prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.e(MY_TAG, "CIF_STEPS: " + response.toString(4));
                            progressDialog.dismiss();
                            JSONObject ob = response;
                            String responseCode = ob.optString("responseCode");
                            cifCode = responseCode;
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "CIF_STEPS_anError: " + anError);
                        progressDialog.dismiss();
                    }
                });



        /*StringRequest sr = new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Log.i("response", response);
                    progressDialog.dismiss();
                    JSONObject ob = new JSONObject(response);
                    String responseCode = ob.optString("responseCode");
                    cifCode = responseCode;

                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progressDialog.dismiss();
                Toast.makeText(CandidateDashboardActivity.this, "Server Error", Toast.LENGTH_SHORT).show();
            }
        });
        Volley.newRequestQueue(getApplicationContext()).add(sr);*/
    }

    private void reLoginDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        //builder.setMessage(R.string.dialog_message).setTitle(R.string.dialog_title);

        //Setting message manually and performing action on button click
        builder.setMessage("Congratulation ! CIF Form has been saved successfully. Do you Edit the CIF Form?")
                .setCancelable(false)
                .setNegativeButton("NO", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                       /* Intent intent = new Intent(CandidateDashboardActivity.this, LoginActivity.class);
                        startActivity(intent);
                        finish();*/
                        dialog.dismiss();
                    }
                })
                .setPositiveButton("YES", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        reset();

                    }
                });

        //Creating dialog box
        AlertDialog alert = builder.create();
        //Setting the title manually
        alert.setTitle("Congratulation");
        alert.show();
    }


    private void reset() {
       /*CharSequence[] items = getCIFOption().toArray(new CharSequence[0]);
        if (items.length == 0){
            items = new CharSequence[]{"Edit Personal Information", "Edit Education Information",
                    "Edit Employment Information", "Edit Reference Information", "Edit Other Documents Information"};
        }*/
        CharSequence[] items = CIF_CheckList.toArray(new CharSequence[0]);
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(CandidateDashboardActivity.this);
        builder.setTitle("Edit Information");
        CharSequence[] finalItems = items;
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int item) {
                boolean result = FamilyMemberDetailsActivity.Utility.checkPermission(CandidateDashboardActivity.this);
                if (finalItems[item].equals("Edit Personal Information")) {

                    Intent intent = new Intent(CandidateDashboardActivity.this, PersonalInformationActivity.class);
                    intent.putExtra("from","popup");
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    prefManager.saveCIFFlag("1");
                    AppData.editflag = 1;

                } else if (finalItems[item].equals("Edit Education Information")) {


                    Intent intent = new Intent(CandidateDashboardActivity.this, EducationalInformation.class);
                    intent.putExtra("from","popup");
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    prefManager.saveCIFFlag("1");
                    AppData.editflag = 1;


                    //filetaker1();
                } else if (finalItems[item].equals("Edit Employment Information")) {

                    Intent intent = new Intent(CandidateDashboardActivity.this, EmploymentHistoryActivity.class);
                    intent.putExtra("from","popup");
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    prefManager.saveCIFFlag("1");
                    AppData.editflag = 1;


                } else if (finalItems[item].equals("Edit Reference Information")) {

                    Intent intent = new Intent(CandidateDashboardActivity.this, RefrenceCheck.class);
                    intent.putExtra("from","popup");
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    prefManager.saveCIFFlag("1");
                    AppData.editflag=1;


                } else if (finalItems[item].equals("Edit Other Documents Information")){
                    Intent intent = new Intent(CandidateDashboardActivity.this, BGCCheckActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    prefManager.saveCIFFlag("1");
                    AppData.editflag=1;
                }//
            }
        });
        builder.show();

    }

    private void upDstecheckforCIF() {
        if (version.equals(versionchecking)) {
            if (cifCode.equals("1")) {
                Log.e(TAG, "upDstecheckforCIF: " + 1);
                Intent intent = new Intent(CandidateDashboardActivity.this, EducationalInformation.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                prefManager.saveCIFFlag("1");
            } else if (cifCode.equals("2")) {
                Log.e(TAG, "upDstecheckforCIF: " + 2);
                Intent intent = new Intent(CandidateDashboardActivity.this, EducationalInformation.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                prefManager.saveCIFFlag("1");
            } else if (cifCode.equals("3")) {
                Log.e(TAG, "upDstecheckforCIF: " + 3);
                Intent intent = new Intent(CandidateDashboardActivity.this, EmploymentHistoryActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                prefManager.saveCIFFlag("1");
            } else if (cifCode.equals("4")) {
                Log.e(TAG, "upDstecheckforCIF: " + 4);
                //Dialog
                Intent intent = new Intent(CandidateDashboardActivity.this, RefrenceCheck.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                prefManager.saveCIFFlag("1");
            } else if (cifCode.equals("6")) {
                Log.e(TAG, "upDstecheckforCIF: " + 5);
                //Dialog
                reLoginDialog();
            } else if (cifCode.equals("-1")) {
                Log.e(TAG, "upDstecheckforCIF: " + 6);
                //Dialog
                Intent intent = new Intent(CandidateDashboardActivity.this, SuccessActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                prefManager.saveCIFFlag("1");
            } else {
                Log.e(TAG, "upDstecheckforCIF: " + 7);
                Intent intent = new Intent(CandidateDashboardActivity.this, PersonalInformationActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                prefManager.saveCIFFlag("1");
            }
        } else {
            upDateAlert();
        }
    }

    private void upDstecheckforVerfication() {
        Log.e(TAG, "upDstecheckforVerfication: ");
        if (version.equals(versionchecking)) {
            Intent intent = new Intent(CandidateDashboardActivity.this, AddressVerficationOptionActivity.class);
            //intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } else {
            upDateAlert();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        cifOptionList = appDatabase.CIFDao().getAllCIFOption();
        versionCheck();
    }

    private ArrayList<String> getCIFOption(){
        ArrayList<String> list = new ArrayList<>();
        for(CIF_Option_Model model: cifOptionList){
            list.add(model.optionName);
            Log.e(TAG, "getCIFOption: "+model.optionName);
        }
        return list;
    }

    private void getCheck(){
        final ProgressDialog progressDialog = new ProgressDialog(CandidateDashboardActivity.this);
        progressDialog.setMessage("Loading...");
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
                            progressDialog.dismiss();
                            Log.e(TAG, "GET_CHECK: " + response.toString(4));
                            JSONObject ob = response;
                            JSONArray responseData = ob.optJSONArray("responseData");
                            boolean responseStatus = ob.optBoolean("responseStatus");
                            if (responseStatus){
                                CIF_CheckList.add("Edit Personal Information");
                                for (int i=0;i<responseData.length();i++){
                                    JSONObject responseDataOBJ=responseData.getJSONObject(i);
                                    if (responseDataOBJ.optString("VerificationType").equalsIgnoreCase("Educational Check")){
                                        CIF_CheckList.add("Edit Education Information");
                                    } else if(responseDataOBJ.optString("VerificationType").equalsIgnoreCase("Professional Check")){
                                        CIF_CheckList.add("Edit Employment Information");
                                    } else if(responseDataOBJ.optString("VerificationType").equalsIgnoreCase("Reference Check")){
                                        CIF_CheckList.add("Edit Reference Information");
                                    }
                                }
                                CIF_CheckList.add("Edit Other Documents Information");
                            }
                        }catch (Exception e){}
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressDialog.dismiss();
                    }
                });
    }
}
