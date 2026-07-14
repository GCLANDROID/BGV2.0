package com.geniusbgv.bgv.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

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
import com.geniusbgv.bgv.adapter.CandidateListAdapter;
import com.geniusbgv.bgv.model.CandidatelistModel;
import com.geniusbgv.bgv.utility.AppData;
import com.geniusbgv.bgv.utility.PrefManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class CandidateActivity extends AppCompatActivity {
    RecyclerView rvItem;
    ArrayList<CandidatelistModel> itemList = new ArrayList<>();
    ImageView imgBack, imgHome;
    String clintId;
    CandidateListAdapter cAdapter;
    EditText etSearch;
    LinearLayout llMain, llLoader, llAgain, llNoData;
    ImageView imgTryAgain;
    PrefManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_candidate);
        initialize();
        getCandidtaelist();
        onClick();
    }

    private void initialize() {
        prefManager=new PrefManager(getApplicationContext());
        rvItem = (RecyclerView) findViewById(R.id.rvItem);
        LinearLayoutManager layoutManager
                = new LinearLayoutManager(CandidateActivity.this, LinearLayoutManager.VERTICAL, false);
        rvItem.setLayoutManager(layoutManager);
       // rvItem.addOnItemTouchListener(new RecyclerItemClickListener(CandidateActivity.this, CandidateActivity.this));
        imgHome = (ImageView) findViewById(R.id.imgHome);
        imgBack = (ImageView) findViewById(R.id.imgBack);
        //clintId = getIntent().getStringExtra("clintid");
        prefManager.saveClintId(clintId);
        etSearch = (EditText) findViewById(R.id.etSearch);

        llMain = (LinearLayout) findViewById(R.id.llMain);
        llLoader = (LinearLayout) findViewById(R.id.llLoader);
        llAgain = (LinearLayout) findViewById(R.id.llAgain);
        imgTryAgain = (ImageView) findViewById(R.id.imgTryAgain);
        llNoData = (LinearLayout) findViewById(R.id.llNoData);
       // String canme=getIntent().getStringExtra("clintname");
       // Toast.makeText(getApplicationContext(),clintId,Toast.LENGTH_LONG).show();
    }

    private void getCandidtaelist() {
        String locaUrl= AppData.localUrl+ "ManageCandidate/GetCandidate/demoOpUser";
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ManageCandidate/GetCandidate/" + prefManager.getUserId();
        Log.d("candidiatelist", surl);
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

                        try {
                            JSONObject job1 = new JSONObject(response);
                            Log.e("response12", "@@@@@@" + job1);
                            String responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {

                                JSONArray responseData = job1.optJSONArray("responseData");
                                for (int i = 0; i < responseData.length(); i++) {
                                    JSONObject obj = responseData.getJSONObject(i);
                                    String CandidateName = obj.optString("CandidateName");
                                    String CandidateID = obj.optString("CandidateID");
                                    String flag=obj.optString("flag");
                                    String ClientName=obj.optString("ClientName");
                                    CandidatelistModel cmodel = new CandidatelistModel(CandidateName, CandidateID,flag,ClientName);
                                    itemList.add(cmodel);

                                }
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
        RequestQueue requestQueue = Volley.newRequestQueue(CandidateActivity.this);
        requestQueue.add(stringRequest);

    }

    private void setAdapter() {
        cAdapter = new CandidateListAdapter(itemList, CandidateActivity.this);
        rvItem.setAdapter(cAdapter);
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
                Intent intent = new Intent(CandidateActivity.this, UserDashBoardActivity.class);
                startActivity(intent);
                finish();
            }
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                filter(s.toString());
            }
        });

    }


    void filter(String text) {
        ArrayList<CandidatelistModel> temp = new ArrayList();
        for (CandidatelistModel d : itemList) {
            //or use .equal(text) with you want equal match
            //use .toLowerCase() for better matches
            if (d.getCandidateName().toLowerCase().contains(text.toLowerCase())) {
                temp.add(d);
            }
        }
        //update recyclerview
        cAdapter.updateList(temp);
    }


}
