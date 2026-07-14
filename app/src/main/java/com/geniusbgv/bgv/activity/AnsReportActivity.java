package com.geniusbgv.bgv.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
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
import com.geniusbgv.bgv.adapter.AnsReportAdapter;
import com.geniusbgv.bgv.model.AnsReportModule;
import com.geniusbgv.bgv.utility.PrefManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class AnsReportActivity extends AppCompatActivity {
    ArrayList<AnsReportModule> itemList = new ArrayList<>();
    RecyclerView rvItem;
    PrefManager pref;
    LinearLayout llLoader, llMain, llNoData;
    int MY_SOCKET_TIMEOUT_MS=180000;
    String grpId;
    ImageView imgcancel;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.activity_ans_report);
        this.setFinishOnTouchOutside(false);
        initialize();
        getReportList();
        onClick();
    }

    private void initialize(){
        pref = new PrefManager(AnsReportActivity.this);
        rvItem = (RecyclerView) findViewById(R.id.rvItem);
        LinearLayoutManager layoutManager
                = new LinearLayoutManager(AnsReportActivity.this, LinearLayoutManager.VERTICAL, false);
        rvItem.setLayoutManager(layoutManager);
        llMain=(LinearLayout)findViewById(R.id.llMain);
        llLoader=(LinearLayout)findViewById(R.id.llLoader);
        grpId=getIntent().getStringExtra("grpId");
        imgcancel=(ImageView)findViewById(R.id.imgcancel);
    }


    private void getReportList() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ManageClientFeedbackGet/GetFeedbackAnswerReport?answerID="+grpId;
        Log.d("ansurl", surl);
        llLoader.setVisibility(View.VISIBLE);
        llMain.setVisibility(View.GONE);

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
                                //Toast.makeText(getApplicationContext(),responseText,Toast.LENGTH_LONG).show();
                                JSONArray responseData = job1.optJSONArray("responseData");
                                for (int i = 0; i < responseData.length(); i++) {
                                    JSONObject obj = responseData.getJSONObject(i);
                                    String Question=obj.optString("Question");
                                    String Rate=obj.optString("Rate");

                                    AnsReportModule cmodule = new AnsReportModule(Question,Rate);
                                    itemList.add(cmodule);

                                }
                                llLoader.setVisibility(View.GONE);
                                llMain.setVisibility(View.VISIBLE);

                                rvItem.setVisibility(View.VISIBLE);
                                AnsReportAdapter cAdapter = new AnsReportAdapter(itemList);
                                rvItem.setAdapter(cAdapter);


                            } else {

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
        RequestQueue requestQueue = Volley.newRequestQueue(AnsReportActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                MY_SOCKET_TIMEOUT_MS,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


    }

    private void onClick(){
        imgcancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}
