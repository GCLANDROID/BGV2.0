package com.geniusbgv.bgv.fargment;


import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.fragment.app.Fragment;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.activity.UserDashBoardActivity;
import com.geniusbgv.bgv.utility.AppData;
import com.geniusbgv.bgv.utility.PrefManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * A simple {@link Fragment} subclass.
 */
public class PoliticalFragment extends Fragment {


   View view;
    EditText et1,et2,et3,et4,et5,et6,et7;
    LinearLayout llSubmit;
    PrefManager prefManager;
    int MY_SOCKET_TIMEOUT_MS = 40000;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view= inflater.inflate(R.layout.fragment_political, container, false);
        initView();
        getResidanceList();
        onClick();
        return view;
    }

    private void initView(){
        prefManager=new PrefManager(getContext());
        et1=(EditText)view.findViewById(R.id.et1);
        et1.setEnabled(false);
        et2=(EditText)view.findViewById(R.id.et2);
        et2.setEnabled(false);
        et3=(EditText)view.findViewById(R.id.et3);
        et3.setEnabled(false);
        et4=(EditText)view.findViewById(R.id.et4);
        et4.setEnabled(false);
        et5=(EditText)view.findViewById(R.id.et5);
        et5.setEnabled(false);
        et6=(EditText)view.findViewById(R.id.et6);
        et6.setEnabled(false);
        et7=(EditText)view.findViewById(R.id.et7);
        et7.setEnabled(false);
        llSubmit=(LinearLayout)view.findViewById(R.id.llSubmit);


    }

    private void onClick(){
        llSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(getContext(), UserDashBoardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            }
        });
    }

    private void getResidanceList() {
        String localurl= AppData.localUrl+"ManageResidentialFeedBackGet?candidateId="+prefManager.getCandCandId()+"&address_type=Present%20Address";

        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ManageResidentialFeedBackGet?candidateId="+prefManager.getCandCandId()+"&address_type=Present%20Address";
        Log.d("nomineeurl", localurl);
        final ProgressDialog progressBar = new ProgressDialog(getContext());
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

                        try {
                            JSONObject job1 = new JSONObject(response);
                            Log.e("response12", "@@@@@@" + job1);
                            String responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {

                                JSONArray responseData = job1.optJSONArray("responseData");
                                for (int i = 0; i < responseData.length(); i++) {
                                    JSONObject obj = responseData.getJSONObject(i);
                                    String ActiveBearer=obj.optString("ActiveBearer");
                                    et1.setText(ActiveBearer);
                                    String SocialActivity=obj.optString("SocialActivity");
                                    et2.setText(SocialActivity);
                                    String LinkPolitical=obj.optString("LinkPolitical");
                                    et3.setText(LinkPolitical);
                                    String PolpartyHouse=obj.optString("PolpartyHouse");
                                    et4.setText(PolpartyHouse);
                                    String QuestionableActivity=obj.optString("QuestionableActivity");
                                    et5.setText(QuestionableActivity);
                                    String AuthorityAction=obj.optString("AuthorityAction");
                                    et6.setText(AuthorityAction);
                                    String PoliticalHistory=obj.optString("PoliticalHistory");
                                    et7.setText(PoliticalHistory);




                                }


                            } else {

                                et1.setText("");
                                et2.setText("");
                                et3.setText("");
                                et4.setText("");
                                et5.setText("");
                                et6.setText("");
                                et7.setText("");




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
        RequestQueue requestQueue = Volley.newRequestQueue(getContext());
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                MY_SOCKET_TIMEOUT_MS,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

    }



}
