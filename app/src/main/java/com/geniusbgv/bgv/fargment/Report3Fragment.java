package com.geniusbgv.bgv.fargment;


import android.app.ProgressDialog;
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
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.activity.CandidateDashboardActivity;
import com.geniusbgv.bgv.activity.ResiDancialFeedBackReportActivity;
import com.geniusbgv.bgv.utility.AppData;
import com.geniusbgv.bgv.utility.PrefManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;



/**
 * A simple {@link Fragment} subclass.
 */
public class Report3Fragment extends Fragment {


    View view;
    PrefManager prefManager;
    FrameLayout fl1, fl2, fl3, fl4, fl5;
    TextView tvA1, tvA2, tvLat1, tvLong1, tvLat2, tvLong2, tvA3, tvLat3, tvLong3, tvA4, tvLat4, tvLong4, tvA5, tvLat5, tvLong5;
    int MY_SOCKET_TIMEOUT_MS = 40000;
    ImageView imgPic1, imgPic2, imgPic3, imgPic4, imgPic5;
    LinearLayout llImg2, llImg3, llImg4, llImg5;
    AlertDialog alert1;
    LinearLayout llSubmit;
    String p_address;;
    String canId;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_report3, container, false);
        initialize();
        getResidanceList();
        onClick();
        return view;
    }

    private void initialize() {
        prefManager = new PrefManager(getContext());
        imgPic1 = (ImageView) view.findViewById(R.id.imgPic1);
        imgPic2 = (ImageView) view.findViewById(R.id.imgPic2);
        imgPic3 = (ImageView) view.findViewById(R.id.imgPic3);
        imgPic4 = (ImageView) view.findViewById(R.id.imgPic4);
        imgPic5 = (ImageView) view.findViewById(R.id.imgPic5);

        llImg2 = (LinearLayout) view.findViewById(R.id.llImg2);
        llImg3 = (LinearLayout) view.findViewById(R.id.llImg3);
        llImg4 = (LinearLayout) view.findViewById(R.id.llImg4);
        llImg5 = (LinearLayout) view.findViewById(R.id.llImg5);


        fl1 = (FrameLayout) view.findViewById(R.id.fl1);
        tvA1 = (TextView) view.findViewById(R.id.tvA1);
        fl2 = (FrameLayout) view.findViewById(R.id.fl2);
        tvA2 = (TextView) view.findViewById(R.id.tvA2);
        fl3 = (FrameLayout) view.findViewById(R.id.fl3);
        tvA3 = (TextView) view.findViewById(R.id.tvA3);
        fl4 = (FrameLayout) view.findViewById(R.id.fl4);
        tvA4 = (TextView) view.findViewById(R.id.tvA4);
        fl5 = (FrameLayout) view.findViewById(R.id.fl5);
        tvA5 = (TextView) view.findViewById(R.id.tvA5);
        tvLat1 = (TextView) view.findViewById(R.id.tvLat1);
        tvLong1 = (TextView) view.findViewById(R.id.tvLong1);
        tvLat2 = (TextView) view.findViewById(R.id.tvLat2);
        tvLong2 = (TextView) view.findViewById(R.id.tvLong2);
        tvLat3 = (TextView) view.findViewById(R.id.tvLat3);
        tvLong3 = (TextView) view.findViewById(R.id.tvLong3);
        tvLat4 = (TextView) view.findViewById(R.id.tvLat4);
        tvLong4 = (TextView) view.findViewById(R.id.tvLong4);
        tvLat5 = (TextView) view.findViewById(R.id.tvLat5);
        tvLong5 = (TextView) view.findViewById(R.id.tvLong5);
        llSubmit=(LinearLayout)view.findViewById(R.id.llSubmit);

        // llSubmit = (LinearLayout) findViewById(R.id.llSubmit);
        if (prefManager.getUserRole().equals("candidate")){
            canId=prefManager.getUserId();
        }else {
            canId=prefManager.getCandCandId();
        }

    }


    private void getResidanceList() {
        String localurl= AppData.localUrl+"ManageResidentialFeedBackGet?candidateId="+prefManager.getCandCandId()+"&address_type=Permanent%20Address";

        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ManageResidentialFeedBackGet?candidateId="+canId+"&address_type=Permanent%20Address";
        Log.d("residancelist", surl);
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
                                for (int i = 0; i == 0; i++) {
                                    JSONObject obj = responseData.getJSONObject(i);
                                    String img_1 = obj.optString("img_1");
                                    Log.d("img_1", img_1);





                                    if (!img_1.equals("")) {
                                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                        fl1.setVisibility(View.VISIBLE);
                                        byte[] imageBytes = baos.toByteArray();
                                        imageBytes = Base64.decode(img_1, Base64.DEFAULT);
                                        Bitmap image1 = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                                        imgPic1.setImageBitmap(image1);
                                    } else {
                                        imgPic1.setImageResource(R.drawable.noimage);
                                    }


                                    String img_2 = obj.optString("img_2");
                                    if (!img_2.equals("")) {
                                        fl2.setVisibility(View.VISIBLE);
                                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                        byte[] imageBytes = baos.toByteArray();
                                        imageBytes = Base64.decode(img_2, Base64.DEFAULT);
                                        Bitmap image2 = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                                        imgPic2.setImageBitmap(image2);
                                        llImg2.setVisibility(View.VISIBLE);
                                    } else {
                                        imgPic2.setImageResource(R.drawable.noimage);
                                        llImg2.setVisibility(View.GONE);
                                    }

                                    String img_3 = obj.optString("img_3");
                                    if (!img_3.equals("")) {
                                        fl3.setVisibility(View.VISIBLE);
                                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                        byte[] imageBytes = baos.toByteArray();
                                        imageBytes = Base64.decode(img_3, Base64.DEFAULT);
                                        Bitmap image3 = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                                        imgPic3.setImageBitmap(image3);
                                        llImg3.setVisibility(View.VISIBLE);
                                    } else {
                                        imgPic3.setImageResource(R.drawable.noimage);
                                        llImg3.setVisibility(View.GONE);
                                    }


                                    String img_4 = obj.optString("img_4");
                                    if (!img_4.equals("")) {
                                        fl4.setVisibility(View.VISIBLE);
                                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                        byte[] imageBytes = baos.toByteArray();
                                        imageBytes = Base64.decode(img_4, Base64.DEFAULT);
                                        Bitmap image4 = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                                        imgPic4.setImageBitmap(image4);
                                        llImg4.setVisibility(View.VISIBLE);
                                    } else {
                                        imgPic4.setImageResource(R.drawable.noimage);
                                        llImg4.setVisibility(View.GONE);
                                    }

                                    String img_5 = obj.optString("img_5");
                                    if (!img_5.equals("")) {
                                        fl5.setVisibility(View.VISIBLE);
                                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                        byte[] imageBytes = baos.toByteArray();
                                        imageBytes = Base64.decode(img_5, Base64.DEFAULT);
                                        Bitmap image5 = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                                        imgPic5.setImageBitmap(image5);
                                        llImg5.setVisibility(View.VISIBLE);
                                    } else {
                                        imgPic5.setImageResource(R.drawable.noimage);
                                        llImg5.setVisibility(View.GONE);
                                    }

                                    String address = obj.optString("address").replace("\\\\\\n", "");
                                    Log.d("address", address);
                                    String serverLat = obj.optString("latitude");
                                    String serverLong = obj.optString("longitude");


                                    String Currentaddress = "Location: " + address;


                                    String currentLat = serverLat;


                                    String currentLong = serverLong;


                                    Log.d("currentlat", currentLat);
                                    tvA1.setText(Currentaddress);
                                    tvA2.setText(Currentaddress);
                                    tvA3.setText(Currentaddress);
                                    tvA4.setText(Currentaddress);
                                    tvA5.setText(Currentaddress);
                                    tvLat1.setText(currentLat);
                                    tvLong1.setText(currentLong);
                                    tvLat2.setText(currentLat);
                                    tvLong2.setText(currentLong);
                                    tvLat3.setText(currentLat);
                                    tvLong3.setText(currentLong);
                                    tvLat4.setText(currentLat);
                                    tvLong4.setText(currentLong);
                                    tvLat5.setText(currentLat);
                                    tvLong5.setText(currentLong);
                                    p_address=obj.optString("p_address");


                                }


                            } else {
                                imgPic1.setImageResource(R.drawable.noimage);
                                imgPic2.setImageResource(R.drawable.noimage);
                                imgPic3.setImageResource(R.drawable.noimage);
                                imgPic4.setImageResource(R.drawable.noimage);
                                imgPic5.setImageResource(R.drawable.noimage);
                                llImg2.setVisibility(View.GONE);
                                llImg3.setVisibility(View.GONE);
                                llImg4.setVisibility(View.GONE);
                                llImg5.setVisibility(View.GONE);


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
                showInternetAlert();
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

    private void showInternetAlert() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(getContext(), R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.slowinternet_dialog, null);
        dialogBuilder.setView(dialogView);
        Button btnTry = (Button) dialogView.findViewById(R.id.btnTry);
        btnTry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                alert1.dismiss();
                getResidanceList();
            }
        });
        alert1 = dialogBuilder.create();
        alert1.setCancelable(true);
        Window window = alert1.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alert1.show();
    }

    private void onClick(){
        llSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (p_address.equals("Y")) {
                    ((ResiDancialFeedBackReportActivity) getActivity()).loadPresentAddFragment();
                }else {
                    if (prefManager.getUserRole().equals("candidate")){
                        Intent intent=new Intent(getContext(), CandidateDashboardActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                    }else {
                        ((ResiDancialFeedBackReportActivity) getActivity()).load2ndFragment();
                    }
                }

            }
        });
    }

}
