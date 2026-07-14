package com.geniusbgv.bgv.activity;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.adapter.CheckAdapter;
import com.geniusbgv.bgv.model.CheckModel;
import com.geniusbgv.bgv.utility.AppData;
import com.geniusbgv.bgv.utility.PrefManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class CheckingActivity extends AppCompatActivity {
    RecyclerView rvItem;
    ArrayList<CheckModel> itemList = new ArrayList<>();
    ImageView imgBack, imgHome;
    String candId;
    CheckAdapter cAdapter;
    LinearLayout llMain, llLoader, llAgain, llNoData;
    ImageView imgTryAgain;
    AlertDialog alert1;
    String clientId;
    EditText etRemarks;
    PrefManager prefManager;
    String remarks="";
    String Remarks;
    CheckModel cModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checking);
        initialize();
        getCheckList();
        onClick();
    }

    private void initialize() {
        prefManager = new PrefManager(getApplicationContext());
        rvItem = (RecyclerView) findViewById(R.id.rvItem);
        LinearLayoutManager layoutManager
                = new LinearLayoutManager(CheckingActivity.this, LinearLayoutManager.VERTICAL, false);
        rvItem.setLayoutManager(layoutManager);
        imgHome = (ImageView) findViewById(R.id.imgHome);
        imgBack = (ImageView) findViewById(R.id.imgBack);
        llMain = (LinearLayout) findViewById(R.id.llMain);
        llLoader = (LinearLayout) findViewById(R.id.llLoader);
        llAgain = (LinearLayout) findViewById(R.id.llAgain);
        llNoData = (LinearLayout) findViewById(R.id.llNoData);
        imgTryAgain = (ImageView) findViewById(R.id.imgTryAgain);
        candId = getIntent().getStringExtra("candidateid");
        //clientId = prefManager.getsaveClintId();
        String canName=getIntent().getStringExtra("canname");
       // Toast.makeText(getApplicationContext(),canName,Toast.LENGTH_LONG).show();
        prefManager.saveCandName(canName);
        prefManager.saveCandId(candId);

    }

    private void getCheckList() {
        String localUrl= AppData.localUrl+"ManageVerification/" + candId;
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ManageVerification/" + candId;
        Log.d("checkList", surl);
        llLoader.setVisibility(View.VISIBLE);
        llMain.setVisibility(View.GONE);
        llAgain.setVisibility(View.GONE);
        llNoData.setVisibility(View.GONE);
        Log.d("clint", "1");

        StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("responseLogin", response);


                        itemList.clear();


                        try {
                            JSONObject job1 = new JSONObject(response);
                            Log.e("response12", "@@@@@@" + job1);
                            String responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {
                                //      Toast.makeText(getApplicationContext(), responseText, Toast.LENGTH_LONG).show();
                                JSONArray responseData = job1.optJSONArray("responseData");
                                for (int i = 0; i < responseData.length(); i++) {
                                    JSONObject obj = responseData.getJSONObject(i);
                                    String CandidateID = obj.optString("CandidateID");
                                    String JobCardID = obj.optString("JobCardID");
                                    String VerificationType = obj.optString("VerificationType");
                                    String FullFileName = obj.optString("FullFileName");
                                    String DocumentType = obj.optString("DocumentType");
                                    String FeedbackFlag = obj.optString("FeedbackFlag");
                                    String DocStatus = obj.optString("DocStatus");
                                    Remarks = obj.optString("Remarks");
                                    cModel = new CheckModel(CandidateID, JobCardID, VerificationType, FullFileName, DocumentType, FeedbackFlag, DocStatus, Remarks);
                                    itemList.add(cModel);


                                }


                                Log.d("dgfghf", Remarks);
                                if (responseData.length() > 0) {
                                    llLoader.setVisibility(View.GONE);
                                    llMain.setVisibility(View.VISIBLE);
                                    llAgain.setVisibility(View.GONE);
                                    llNoData.setVisibility(View.GONE);
                                    setAdapter();
                                } else {
                                    llLoader.setVisibility(View.GONE);
                                    llMain.setVisibility(View.GONE);
                                    llAgain.setVisibility(View.GONE);
                                    llNoData.setVisibility(View.VISIBLE);
                                }


                            } else {
                                Toast.makeText(getApplicationContext(), responseText, Toast.LENGTH_LONG).show();


                            }

                            // boolean _status = job1.getBoolean("status");


                        } catch (JSONException e) {
                            e.printStackTrace();

                            //Toast.makeText(SalaryActivity.this, "Volly Error", Toast.LENGTH_LONG).show();
                        }

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                llLoader.setVisibility(View.GONE);
                llMain.setVisibility(View.GONE);
                llAgain.setVisibility(View.VISIBLE);

                // Toast.makeText(SalaryActivity.this, "volly 2" + error.toString(), Toast.LENGTH_LONG).show();

                Log.e("ert", error.toString());
            }
        }) {

        };
        RequestQueue requestQueue = Volley.newRequestQueue(CheckingActivity.this);
        requestQueue.add(stringRequest);
    }

    private void setAdapter() {
        cAdapter = new CheckAdapter(itemList, CheckingActivity.this);
        rvItem.setAdapter(cAdapter);
    }

    public void openOutBrowser(int postion) {
        String outimage = "";
        outimage = "https://products.geniusconsultant.com/GenBGC/BGC_UL_File/" + itemList.get(postion).getFullFileName();
        Uri uri = Uri.parse(outimage); // missing 'http://' will cause crashed
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        if (!outimage.equals("")) {
            startActivity(intent);
        } else {

        }
    }

    public void openDialog() {
        alert1.dismiss();
    }

    public void closeDialog(int pos) {
        if (itemList.get(pos).getVerificationType().equals("Residential Check")){
            remarks=itemList.get(pos).getRemarks();
        }

        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(CheckingActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.insufficient_dialog, null);
        dialogBuilder.setView(dialogView);
        etRemarks = (EditText) dialogView.findViewById(R.id.etRemarks);
        etRemarks.setText(remarks);

        ImageView imgCancel = (ImageView) dialogView.findViewById(R.id.imgCancel);
        imgCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alert1.dismiss();
            }
        });
        Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);
        if (!remarks.equals("")){
            btnOk.setVisibility(View.GONE);
            etRemarks.setEnabled(false);
        }else {
            btnOk.setVisibility(View.VISIBLE);
            etRemarks.setEnabled(true);
        }
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (etRemarks.getText().toString().length() > 0) {
                    issuePostFunction();
                    alert1.dismiss();
                } else {
                    etRemarks.requestFocus();
                    etRemarks.setError("Please enter remarks");
                }

            }
        });
        alert1 = dialogBuilder.create();
        alert1.setCancelable(true);
        Window window = alert1.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alert1.show();
    }

    private void onClick() {
        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        imgHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CheckingActivity.this, UserDashBoardActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }


    public void issuePostFunction() {
        String url = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ManageInsuffNew?";
        String loaclurl="http://172.16.0.219//DemoAPI/api/ManageInsuffNew?";
        String surl = url + "candidateid=" + candId  + "&VerificationType=Residential-Check&docstat=Insufficient" + "&ReasonForAllotmentToVendor=" + etRemarks.getText().toString().replace(" ", "-") + "&LoginId=" + prefManager.getLoginId();
        Log.d("issueInput", surl);
        final ProgressDialog progressBar = new ProgressDialog(this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("responseLogin", response);

                        progressBar.dismiss();


                        try {
                            JSONObject job1 = new JSONObject(response);
                            Log.e("response12", "@@@@@@" + job1);
                            String responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {
                                // Toast.makeText(getApplicationContext(),responseText,Toast.LENGTH_LONG).show();

                                getCheckList();


                            } else {

                                Toast.makeText(getApplicationContext(), "NOT", Toast.LENGTH_LONG).show();
                            }

                            // boolean _status = job1.getBoolean("status");


                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(CheckingActivity.this, "Volly Error", Toast.LENGTH_LONG).show();
                        }

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progressBar.dismiss();

                Toast.makeText(CheckingActivity.this, "volly 2" + error.toString(), Toast.LENGTH_LONG).show();

                Log.e("ert", error.toString());
            }
        }) {

        };
        RequestQueue requestQueue = Volley.newRequestQueue(CheckingActivity.this);
        requestQueue.add(stringRequest);

    }
}
