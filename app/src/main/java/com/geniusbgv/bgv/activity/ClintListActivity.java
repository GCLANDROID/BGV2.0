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
import com.geniusbgv.bgv.adapter.ClientListAdapter;
import com.geniusbgv.bgv.model.ClientModel;
import com.geniusbgv.bgv.utility.PrefManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class ClintListActivity extends AppCompatActivity {

    RecyclerView rvItem;
    ArrayList<ClientModel> itemList=new ArrayList<>();
    ImageView imgBack,imgHome;
    EditText etSearch;
    ClientListAdapter cAdapter;
    private String[] moviewList;
    public static ArrayList<ClientModel> array_sort;
    LinearLayout llMain,llLoader,llAgain;
    ImageView imgTryAgain;
    PrefManager prefManager;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clint_list);
        initialize();
        getClientList();
        onClick();
    }

    private void initialize(){
        prefManager=new PrefManager(getApplicationContext());
        rvItem=(RecyclerView)findViewById(R.id.rvItem);
        LinearLayoutManager layoutManager
                = new LinearLayoutManager(ClintListActivity.this, LinearLayoutManager.VERTICAL, false);
        rvItem.setLayoutManager(layoutManager);
        imgHome=(ImageView)findViewById(R.id.imgHome);
        imgBack=(ImageView)findViewById(R.id.imgBack);
        etSearch=(EditText)findViewById(R.id.etSearch);
        llMain=(LinearLayout)findViewById(R.id.llMain);
        llLoader=(LinearLayout)findViewById(R.id.llLoader);
        llAgain=(LinearLayout)findViewById(R.id.llAgain);
        imgTryAgain=(ImageView)findViewById(R.id.imgTryAgain);
    }


    private void getClientList(){

       String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ManageLogin/"+prefManager.getLoginId();
        Log.d("clientlist",surl);
        llLoader.setVisibility(View.VISIBLE);
        llMain.setVisibility(View.GONE);
        llAgain.setVisibility(View.GONE);
        Log.d("clint","1");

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
                                //      Toast.makeText(getApplicationContext(), responseText, Toast.LENGTH_LONG).show();
                                JSONArray responseData = job1.optJSONArray("responseData");
                                for (int i = 0; i < responseData.length(); i++) {
                                    JSONObject obj = responseData.getJSONObject(i);
                                    String ClientName=obj.optString("ClientName");
                                    String ClientID=obj.optString("ClientID");
                                    ClientModel cmodel=new ClientModel(ClientName,ClientID);
                                    itemList.add(cmodel);


                                }
                                llLoader.setVisibility(View.GONE);
                                llMain.setVisibility(View.VISIBLE);
                                llAgain.setVisibility(View.GONE);
                                setAdapeter();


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
        RequestQueue requestQueue = Volley.newRequestQueue(ClintListActivity.this);
        requestQueue.add(stringRequest);
    }

    private void setAdapeter(){
        cAdapter=new ClientListAdapter(itemList,getApplicationContext());
        rvItem.setAdapter(cAdapter);
    }




    private void onClick(){
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                filter(editable.toString());


                //after the change calling the method and passing the search input

            }
        });

        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        imgHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(ClintListActivity.this,UserDashBoardActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    void filter(String text) {
        ArrayList<ClientModel> temp = new ArrayList();
        for (ClientModel d : itemList) {
            //or use .equal(text) with you want equal match
            //use .toLowerCase() for better matches
            if (d.getClientName().toLowerCase() .contains(text.toLowerCase())) {
                temp.add(d);
            }
        }
        //update recyclerview
        cAdapter.updateList(temp);
    }





}
