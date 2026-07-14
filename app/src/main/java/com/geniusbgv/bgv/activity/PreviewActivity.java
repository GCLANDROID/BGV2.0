package com.geniusbgv.bgv.activity;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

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
import com.geniusbgv.bgv.databinding.ActivityPreviewBinding;
import com.geniusbgv.bgv.utility.Api;
import com.geniusbgv.bgv.utility.AppData;
import com.geniusbgv.bgv.utility.GPSTracker;
import com.geniusbgv.bgv.utility.PrefManager;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.android.play.core.review.ReviewInfo;
import com.google.android.play.core.review.ReviewManager;
import com.google.android.play.core.review.ReviewManagerFactory;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class PreviewActivity extends AppCompatActivity {
    private static final String TAG = "PreviewActivity";
   ActivityPreviewBinding binding;
    PrefManager preference;
    String imageLink,docName;
    GPSTracker gps;
    Double latitude,longitude;
    AlertDialog alerDialog1;
    private ReviewManager reviewManager;
    int addressTypeID;
    LinearLayout llIndicatorSupportingDoc,llIndicatorDoc,llIndicatorHome,llIndicatorSelfie;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding= DataBindingUtil.setContentView(this,R.layout.activity_preview);
        initView();
        getPreview();

    }

    private void initView(){
        preference=new PrefManager(PreviewActivity.this);
        addressTypeID=getIntent().getIntExtra("addressTypeID",0);
        reviewManager = ReviewManagerFactory.create(this);
        gps = new GPSTracker(getApplicationContext());

        if (gps.canGetLocation()) {
            latitude = gps.getLatitude();
            longitude = gps.getLongitude();
        } else {

        }

        /*binding.tvAdharLatLng.setText(latitude+"/"+longitude);
        binding.tvSelfieLatLng.setText(latitude+"/"+longitude);
        binding.tvHouseLatLng.setText(latitude+"/"+longitude);
        binding.tvIdProofLatLng.setText(latitude+"/"+longitude);*/

        Date d = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
        String currentDateTimeString = sdf.format(d);

        Date dof = Calendar.getInstance().getTime();


        SimpleDateFormat df = new SimpleDateFormat("dd-MMM-yyyy");
        String formattedDate = df.format(dof);

       String date = formattedDate + "-" + currentDateTimeString;
       /*binding.tvSelfieDate.setText(date);
       binding.tvHouseDate.setText(date);
       binding.tvIdProofDate.setText(date);
       binding.tvAdharDate.setText(date);*/

       RateApp(PreviewActivity.this);

       //binding.btnEdit.setOnClickListener(new View.OnClickListener() {
       binding.llEdit.setOnClickListener(new View.OnClickListener() {
           @Override
           public void onClick(View v) {
               Intent intent=new Intent(PreviewActivity.this,AddressVerficationDocActivity.class);
               intent.putExtra("edit","1");
               intent.putExtra("addressTypeID",addressTypeID);
               startActivity(intent);
               finish();
           }
       });

       //binding.btnSubmit.setOnClickListener(new View.OnClickListener() {
       binding.llSubmit.setOnClickListener(new View.OnClickListener() {
           @Override
           public void onClick(View v) {
               finalSubmit();
           }
       });

    }


    private void getPreview() {
        String localurl= AppData.localUrl+"ManageResidentialFeedBackGet/ResidentialFeedBackGetv2?candidateId="+preference.getCandidateId()+"&type="+addressTypeID;
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ManageResidentialFeedBackGet/ResidentialFeedBackGetv2?candidateId="+preference.getCandidateId()+"&type="+addressTypeID;
        Log.d("residancelist", localurl);
        final ProgressDialog progressBar = new ProgressDialog(PreviewActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        Log.d("clint", "1");

        Log.e(TAG, "getPreview: addressTypeID: "+addressTypeID);

        AndroidNetworking.get(Api.sResidentialFeedBackGetV2)
                .addQueryParameter("CandidateId", preference.getLoginId())
                .addQueryParameter("type", String.valueOf(addressTypeID))
                .addHeaders("Authorization", "Bearer "+preference.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        progressBar.dismiss();
                        try {
                            Log.e(TAG, "RESIDENTIAL_FEEDBACK_GET_V2: "+response.toString(4));
                            JSONObject job1 = response;
                            //Log.e("response12", "@@@@@@" + job1);
                            String responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {
                                getDoc();
                                JSONArray responseData = job1.optJSONArray("responseData");
                                for (int i = 0; i < responseData.length(); i++) {
                                    JSONObject obj = responseData.getJSONObject(0);
                                    String address = obj.optString("address");
                                    Log.d("ccuu", address);
                                    binding.tvCanAddress.setText(address);

                                    String periodofsaty_from = obj.optString("periodofsaty_from");

                                    String periodofsaty_to = obj.optString("periodofsaty_to");
                                    binding.tvPeriod.setText("From: "+periodofsaty_from+" "+"To: "+periodofsaty_to);
                                    String residencetype = obj.optString("residencetype");
                                    binding.tvResidence.setText(residencetype);


                                    String policestation = obj.optString("policestation");
                                    binding.tvPolice.setText(policestation);

                                    String IDProofType = obj.optString("IDProofType");
                                    binding.tvIDProof.setText(IDProofType);

                                    String verifiersignaturefile = obj.optString("verifiersignaturefile");
                                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                    byte[] imageBytes = baos.toByteArray();
                                    imageBytes = Base64.decode(verifiersignaturefile, Base64.DEFAULT);
                                    Bitmap decodedImage = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                                    //binding.imgSign.setImageBitmap(decodedImage);

                                    String verifiername = obj.optString("verifiername");
                                    binding.tvVeriFierName.setText(verifiername);
                                    binding.tvCanName.setText(preference.getCandName());

                                    String verifieraddress = obj.optString("verifieraddress");
                                    ;
                                    binding.tvVerifierAddr.setText(verifieraddress);

                                    String verifiercontactno = obj.optString("verifiercontactno");
                                    binding.tvVerContact.setText(verifiercontactno);

                                    String candidaterelationship = obj.optString("candidaterelationship");
                                    binding.tvRealation.setText(candidaterelationship);


                                    String candidatecontactno = obj.optString("candidatecontactno");
                                    binding.tvContact.setText(candidatecontactno);

                                    //comments
                                    String comments = obj.optString("comments");
                                    binding.tvComments.setText(comments);
                                }
                            } else {}

                        } catch (JSONException e) {
                            e.printStackTrace();
                            //Toast.makeText(SalaryActivity.this, "Volly Error", Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressBar.dismiss();
                        Toast.makeText(PreviewActivity.this, "Something went to wrong, please try again", Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "RESIDENTIAL_FEEDBACK_GET_V2_onError: "+anError);
                    }
                });












        /*StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("responseLogin", response);
                        progressBar.dismiss();

                        try {
                            JSONObject job1 = new JSONObject(response);
                            Log.e("response12", "RESIDENTIAL_FEEDBACK_GET_V1: " + job1);
                            String responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {
                                getDoc();

                                JSONArray responseData = job1.optJSONArray("responseData");
                                for (int i = 0; i < responseData.length(); i++) {
                                    JSONObject obj = responseData.getJSONObject(0);
                                    String address = obj.optString("address");
                                    Log.d("ccuu", address);
                                    binding.tvCanAddress.setText(address);

                                    String periodofsaty_from = obj.optString("periodofsaty_from");

                                    String periodofsaty_to = obj.optString("periodofsaty_to");
                                    binding.tvPeriod.setText("From: "+periodofsaty_from+" "+"To: "+periodofsaty_to);
                                    String residencetype = obj.optString("residencetype");
                                    binding.tvResidence.setText(residencetype);


                                    String policestation = obj.optString("policestation");
                                    binding.tvPolice.setText(policestation);

                                    String IDProofType = obj.optString("IDProofType");
                                    binding.tvIDProof.setText(IDProofType);

                                    String verifiersignaturefile = obj.optString("verifiersignaturefile");
                                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                    byte[] imageBytes = baos.toByteArray();
                                    imageBytes = Base64.decode(verifiersignaturefile, Base64.DEFAULT);
                                    Bitmap decodedImage = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                                    binding.imgSign.setImageBitmap(decodedImage);

                                    String verifiername = obj.optString("verifiername");
                                    binding.tvVeriFierName.setText(verifiername);
                                    binding.tvCanName.setText(preference.getCandName());

                                    String verifieraddress = obj.optString("verifieraddress");
                                    ;
                                    binding.tvVerifierAddr.setText(verifieraddress);

                                    String verifiercontactno = obj.optString("verifiercontactno");
                                    binding.tvVerContact.setText(verifiercontactno);

                                    String candidaterelationship = obj.optString("candidaterelationship");
                                    binding.tvRealation.setText(candidaterelationship);


                                    String candidatecontactno = obj.optString("candidatecontactno");
                                    binding.tvContact.setText(candidatecontactno);








                                }


                            } else {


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
        RequestQueue requestQueue = Volley.newRequestQueue(PreviewActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                1000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));*/

    }


    private void getDoc() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ResidentialDocs/GetAddressDocsV2?CandidateId="+preference.getCandidateId()+"&type="+addressTypeID;
        //Log.d("residancelist", localURL);
        final ProgressDialog progressBar1 = new ProgressDialog(PreviewActivity.this);
        progressBar1.setCancelable(false);//you can cancel it by pressing back button
        progressBar1.setMessage("Loading...");
        progressBar1.show();
        Log.d("clint", "1");

        AndroidNetworking.get(Api.sGetAddressDocsV2)
                .addQueryParameter("CandidateId", preference.getLoginId())
                .addQueryParameter("type", String.valueOf(addressTypeID))
                .addHeaders("Authorization", "Bearer "+preference.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.e(TAG, "GET_ADDRESS_DOCS: "+response);
                        progressBar1.dismiss();

                        JSONObject job1 = response;
                        //Log.e("response12", "@@@@@@" + job1);
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            getaddressFromAPI();

                            JSONArray responseData=job1.optJSONArray("responseData");
                            for (int i=0;i<responseData.length();i++){
                                JSONObject docObj=responseData.optJSONObject(i);
                                imageLink=docObj.optString("img_1");
                                docName=docObj.optString("img_1_name");
                                if (docName.equals("Selfie Image")){
                                    /*Picasso.get().load(imageLink).error(R.drawable.noimage).into(binding.imgSelfie);
                                    binding.llSelfie.setVisibility(View.VISIBLE);*/
                                    binding.llIndicatorSelfie.setVisibility(View.VISIBLE);

                                }else if (docName.equals("House Image")){
                                    /*Picasso.get().load(imageLink).error(R.drawable.noimage).into(binding.imgHouse);
                                    binding.llHouse.setVisibility(View.VISIBLE);*/
                                    binding.llIndicatorHome.setVisibility(View.VISIBLE);
                                }else if (docName.equals("Addressproof Image")){
                                    /*Picasso.get().load(imageLink).error(R.drawable.noimage).into(binding.imgIdProof);
                                    binding.llIDproof.setVisibility(View.VISIBLE);*/
                                    binding.llIndicatorDoc.setVisibility(View.VISIBLE);
                                }else if (docName.equals("Aadhar Image")){
                                    /*Picasso.get().load(imageLink).error(R.drawable.noimage).into(binding.imgAdhar);
                                    binding.llAadhar.setVisibility(View.VISIBLE);*/
                                    binding.llIndicatorSupportingDoc.setVisibility(View.VISIBLE);
                                }
                            }
                        } else {}
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressBar1.dismiss();
                        Log.e(TAG, "GET_ADDRESS_DOCS_onError: "+anError);
                    }
                });













        /*StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("responseLogin", response);
                        progressBar1.dismiss();

                        try {
                            JSONObject job1 = new JSONObject(response);
                            Log.e("response12", "@@@@@@" + job1);
                            String responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {
                                getaddressFromAPI();

                                JSONArray responseData=job1.optJSONArray("responseData");
                                for (int i=0;i<responseData.length();i++){
                                    JSONObject docObj=responseData.optJSONObject(i);
                                    imageLink=docObj.optString("img_1");
                                    docName=docObj.optString("img_1_name");
                                    if (docName.equals("Selfie Image")){
                                        Picasso.with(PreviewActivity.this).load(imageLink).error(R.drawable.noimage).into(binding.imgSelfie);
                                        binding.llSelfie.setVisibility(View.VISIBLE);

                                    }else if (docName.equals("House Image")){
                                        Picasso.with(PreviewActivity.this).load(imageLink).error(R.drawable.noimage).into(binding.imgHouse);
                                        binding.llHouse.setVisibility(View.VISIBLE);

                                    }else if (docName.equals("Addressproof Image")){
                                        Picasso.with(PreviewActivity.this).load(imageLink).error(R.drawable.noimage).into(binding.imgIdProof);
                                        binding.llIDproof.setVisibility(View.VISIBLE);

                                    }else if (docName.equals("Aadhar Image")){
                                        Picasso.with(PreviewActivity.this).load(imageLink).error(R.drawable.noimage).into(binding.imgAdhar);
                                        binding.llAadhar.setVisibility(View.VISIBLE);
                                    }
                                }
                            } else {}
                        } catch (JSONException e) {
                            e.printStackTrace();
                            //Toast.makeText(SalaryActivity.this, "Volly Error", Toast.LENGTH_LONG).show();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progressBar1.dismiss();
                // Toast.makeText(SalaryActivity.this, "volly 2" + error.toString(), Toast.LENGTH_LONG).show();
                Log.e("ert", error.toString());
            }
        }) {

        };
        RequestQueue requestQueue = Volley.newRequestQueue(PreviewActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));*/

    }

    private void getaddressFromAPI() {

        String surl = "https://maps.googleapis.com/maps/api/geocode/json?latlng="+latitude+","+longitude+"&key=AIzaSyDCGq6ATOPRUtO9Wxs2ProsuPUiQFMwsho";
        Log.d("residancelist", surl);
        final ProgressDialog progressBar = new ProgressDialog(PreviewActivity.this);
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
                            String status = job1.optString("status");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (status.equalsIgnoreCase("OK")) {
                                JSONArray results=job1.optJSONArray("results");
                                for (int i=0;i<results.length();i++){
                                    JSONObject object=results.optJSONObject(i);
                                    String formatted_address=object.optString("formatted_address");

                                    JSONArray types=object.optJSONArray("types");
                                    for (int j=0;j<types.length();j++){
                                        if (types.get(j).equals("postal_code")){
                                            /*binding.tvSelfieLocation.setText(formatted_address);
                                            binding.tvHouseLocation.setText(formatted_address);
                                            binding.tvIdProofLocation.setText(formatted_address);
                                            binding.tvAdharLocation.setText(formatted_address);*/


                                        }
                                    }
                                }







                            } else {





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
        RequestQueue requestQueue = Volley.newRequestQueue(PreviewActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

    }

    private void finalSubmit() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ResidentialDocs/CheckAddressDocs?CandidateId="+preference.getCandidateId();
        Log.d("residancelist", surl);
        final ProgressDialog progressBar = new ProgressDialog(PreviewActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        Log.d("clint", "1");


        AndroidNetworking.get(Api.sCheckAddressDocs)
                .addQueryParameter("CandidateId", preference.getLoginId())
                .addHeaders("Authorization", "Bearer "+preference.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.e(TAG, "CHECK_ADDRESS_DOCS: "+response);
                        progressBar.dismiss();
                        JSONObject job1 = response;
                        //Log.e("response12", "@@@@@@" + job1);
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            finalMail();
                        } else {
                            Toast.makeText(getApplicationContext(),"It seems Mandatory Document(s) Not Uploded Yet",Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressBar.dismiss();
                        Log.e(TAG, "GET_ADDRESS_DOCS_onError: "+anError);
                    }
                });





        /*StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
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
                                finalMail();

                            } else {

                                Toast.makeText(getApplicationContext(),"It seems Mandatory Document(s) Not Uploded Yet",Toast.LENGTH_LONG).show();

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
        RequestQueue requestQueue = Volley.newRequestQueue(PreviewActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));*/

    }

    private void finalMail() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ResidentialDocs/FInalnMail?CandidateId="+preference.getCandidateId();
        Log.d("residancelist", surl);
        final ProgressDialog progressBar = new ProgressDialog(PreviewActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        Log.d("clint", "1");

        AndroidNetworking.get(Api.sFinaInMail)
                .addQueryParameter("CandidateId", preference.getLoginId())
                .addHeaders("Authorization", "Bearer "+preference.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.e(TAG, "FINAL_MAIL: "+response);
                        progressBar.dismiss();
                        JSONObject job1 = response;
                        //Log.e("response12", "@@@@@@" + job1);
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            successAlert();
                        } else {
                            Toast.makeText(getApplicationContext(),"It seems Three Mandatory Document(s) Not Uploded Yet",Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressBar.dismiss();
                        Log.e(TAG, "FINAL_MAIL_onError: "+anError);
                    }
                });



       /* StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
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
                                successAlert();


                            } else {

                                Toast.makeText(getApplicationContext(),"It seems Three Mandatory Document(s) Not Uploded Yet",Toast.LENGTH_LONG).show();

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
        RequestQueue requestQueue = Volley.newRequestQueue(PreviewActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));*/

    }

    private void successAlert() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(PreviewActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.succes_alert, null);
        dialogBuilder.setView(dialogView);
        LinearLayout llAddMore = (LinearLayout) dialogView.findViewById(R.id.llAddMore);
        llAddMore.setVisibility(View.GONE);
        TextView tvYes = (TextView) dialogView.findViewById(R.id.tvYes);
        TextView tvNo = (TextView) dialogView.findViewById(R.id.tvNo);


        tvNo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(PreviewActivity.this, SuccessActivity.class);
                startActivity(intent);
                finish();
                preference.saveCIFFlag("2");
            }
        });
        TextView tvSucces = (TextView) dialogView.findViewById(R.id.tvSucces);
        tvSucces.setText(preference.getCandName()+", Your Feedback Details have been Submitted Successfully ");
        LinearLayout llContinue=(LinearLayout)dialogView.findViewById(R.id.llContinue);

        llContinue.setVisibility(View.VISIBLE);
        llAddMore.setVisibility(View.GONE);
        llContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alerDialog1.dismiss();
                Intent intent=new Intent(getApplicationContext(),CandidateDashboardActivity.class);
                startActivity(intent);
                finish();
            }
        });


        alerDialog1 = dialogBuilder.create();
        alerDialog1.setCancelable(true);
        Window window = alerDialog1.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alerDialog1.show();
    }

    public void RateApp(final Context mContext) {
        try {
            final ReviewManager manager = ReviewManagerFactory.create(mContext);
            manager.requestReviewFlow().addOnCompleteListener(new OnCompleteListener<ReviewInfo>() {
                @Override
                public void onComplete(@NonNull Task<ReviewInfo> task) {
                    if(task.isSuccessful()){
                        ReviewInfo reviewInfo = task.getResult();
                        manager.launchReviewFlow((Activity) mContext, reviewInfo).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(Exception e) {
                               //  Toast.makeText(mContext, "Rating Failed", Toast.LENGTH_SHORT).show();
                            }
                        }).addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {
                                // Toast.makeText(mContext, "Review Completed, Thank You!", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }

                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(Exception e) {
                    //  Toast.makeText(mContext, "In-App Request Failed", Toast.LENGTH_SHORT).show();
                }
            });
        } catch (ActivityNotFoundException e) {
            e.printStackTrace();
        }
    }
}
