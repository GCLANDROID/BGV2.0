package com.geniusbgv.bgv.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.adapter.ManageCaseAdapter;
import com.geniusbgv.bgv.model.ManageCaseModel;
import com.geniusbgv.bgv.utility.PrefManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class ManageCaseActivity extends AppCompatActivity {
    RecyclerView rvItem;
    ArrayList<ManageCaseModel>itemList=new ArrayList<>();
    LinearLayout llLoader,llMain,llNoData;
    PrefManager prefManager;
    ImageView imgBack,imgHome;
    String userRole;
    String surl;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_case);
        initView();
        getItem();
        onClick();
    }
    private void initView(){
        prefManager=new PrefManager(ManageCaseActivity.this);
        rvItem=(RecyclerView)findViewById(R.id.rvItem);
        LinearLayoutManager layoutManager
                = new LinearLayoutManager(ManageCaseActivity.this, LinearLayoutManager.VERTICAL, false);
        rvItem.setLayoutManager(layoutManager);

        llLoader=(LinearLayout)findViewById(R.id.llLoader);
        llMain=(LinearLayout)findViewById(R.id.llMain);
        llNoData=(LinearLayout)findViewById(R.id.llNoData);
        imgBack=(ImageView) findViewById(R.id.imgBack);
        imgHome=(ImageView) findViewById(R.id.imgHome);
        userRole=prefManager.getUserRole();

    }

    private void getItem(){
        if (userRole.equals("clientuseradmin")){
             surl="https://cloud.geniusconsultant.com/GeniusBGVAPI/API/Case/CandidateMaster?UserName="+prefManager.getLoginId();
        }else {
             surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIFDocumets/CandidateMaster?UserName="+prefManager.getLoginId();
        }

        Log.d("ansurl", surl);
        llLoader.setVisibility(View.VISIBLE);
        llMain.setVisibility(View.GONE);
        llNoData.setVisibility(View.GONE);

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
                            if (responseText.equals("Success")) {
                                //Toast.makeText(getApplicationContext(),responseText,Toast.LENGTH_LONG).show();
                                JSONArray responseData = job1.optJSONArray("responseData");
                                for (int i = 0; i < responseData.length(); i++) {
                                    JSONObject obj = responseData.getJSONObject(i);
                                    String FullName=obj.optString("FullName");
                                    String MobileNumber=obj.optString("MobileNumber");
                                    String Email=obj.optString("Email");
                                    String CaseDate=obj.optString("CaseDate");
                                    String CandidateID=obj.optString("CandidateID");
                                    String CompanyId=obj.optString("CompanyId");

                                    ManageCaseModel cmodule = new ManageCaseModel(CandidateID,FullName,MobileNumber,Email,CaseDate,CompanyId);
                                    itemList.add(cmodule);

                                }


                                    llLoader.setVisibility(View.GONE);
                                    llMain.setVisibility(View.VISIBLE);
                                    llNoData.setVisibility(View.GONE);
                                    ManageCaseAdapter mAdapter=new ManageCaseAdapter(itemList,ManageCaseActivity.this);
                                    rvItem.setAdapter(mAdapter);





                            } else {
                                llLoader.setVisibility(View.GONE);
                                llMain.setVisibility(View.GONE);
                                llNoData.setVisibility(View.VISIBLE);

                            }

                            // boolean _status = job1.getBoolean("status");


                        } catch (JSONException e) {
                            e.printStackTrace();
                            //  Toast.makeText(AnsReportActivity.this, "Volly Error", Toast.LENGTH_LONG).show();
                        }

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Toast.makeText(getApplicationContext(),"Slow internet connection",Toast.LENGTH_LONG).show();

                //   Toast.makeText(DocumentManageActivity.this, "volly 2"+error.toString(), Toast.LENGTH_LONG).show();
                Log.e("ert", error.toString());
            }
        }) {

        };
        RequestQueue requestQueue = Volley.newRequestQueue(ManageCaseActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                90000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));



    }

    private void onClick(){
        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        imgHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i=new Intent(ManageCaseActivity.this,ClientDashBoardActivity.class);
                startActivity(i);
                finish();
            }
        });
    }
}
