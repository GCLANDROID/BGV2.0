package com.geniusbgv.bgv.fargment;


import android.app.ProgressDialog;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;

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
import com.geniusbgv.bgv.activity.ResiDancialFeedBackReportActivity;
import com.geniusbgv.bgv.utility.AppData;
import com.geniusbgv.bgv.utility.PrefManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class Report2Fragment extends Fragment {
    View view;
    LinearLayout llSubmit;
    EditText etUserName;
    EditText etFatherName,etFatherProfession,etMotherName,etMotherProfession,etSpouseName,etSpouseProfession,etBrotherName,etBrotherProfession,etSisterName,etSisterProfession,etSonName,etSonProfession,etDaughterName,etDaughterProfession,etComment;
    PrefManager prefManager;
    int MY_SOCKET_TIMEOUT_MS=40000;
    AlertDialog alert1;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view= inflater.inflate(R.layout.fragment_report2, container, false);
        initialize();
        getResidanceList();
        onClick();
        return view;
    }

    private void initialize(){
        prefManager=new PrefManager(getContext());
        llSubmit=(LinearLayout)view.findViewById(R.id.llSubmit);

        etFatherName=(EditText)view.findViewById(R.id.etFatherName);
        etFatherName.setEnabled(false);

        etFatherProfession=(EditText)view.findViewById(R.id.etFatherProfession);
        etFatherProfession.setEnabled(false);

        etMotherName=(EditText)view.findViewById(R.id.etMotherName);
        etMotherName.setEnabled(false);

        etMotherProfession=(EditText)view.findViewById(R.id.etMotherProfession);
        etMotherProfession.setEnabled(false);

        etSpouseName=(EditText)view.findViewById(R.id.etSpouseName);
        etSpouseName.setEnabled(false);

        etSpouseProfession=(EditText)view.findViewById(R.id.etSpouseProfession);
        etSpouseProfession.setEnabled(false);

        etBrotherName=(EditText)view.findViewById(R.id.etBrotherName);
        etBrotherName.setEnabled(false);

        etBrotherProfession=(EditText)view.findViewById(R.id.etBrotherProfession);
        etBrotherProfession.setEnabled(false);

        etSisterName=(EditText)view.findViewById(R.id.etSisterName);
        etSisterName.setEnabled(false);

        etSisterProfession=(EditText)view.findViewById(R.id.etSisterProfession);
        etSisterProfession.setEnabled(false);

        etSonName=(EditText)view.findViewById(R.id.etSonName);
        etSonName.setEnabled(false);

        etSonProfession=(EditText)view.findViewById(R.id.etSonProfession);
        etSonProfession.setEnabled(false);

        etDaughterName=(EditText)view.findViewById(R.id.etDaughterName);
        etDaughterName.setEnabled(false);

        etDaughterProfession=(EditText)view.findViewById(R.id.etDaughterProfession);
        etDaughterProfession.setEnabled(false);

        etComment=(EditText)view.findViewById(R.id.etComment);
        etComment.setEnabled(false);





    }


    private void getResidanceList() {
        String localurl= AppData.localUrl+"ManageResidentialFeedBackGet?candidateId="+prefManager.getCandCandId()+"&address_type=Present%20Address";
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ManageResidentialFeedBackGet?candidateId="+prefManager.getCandCandId()+"&address_type=Present%20Address";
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
                                for (int i = 0; i < responseData.length(); i++) {
                                    JSONObject obj = responseData.getJSONObject(i);
                                    String fathers_name=obj.optString("fathers_name");
                                    if (fathers_name.equals("")){
                                        etFatherName.setText("NA");
                                    }else {
                                        etFatherName.setText(fathers_name);
                                    }

                                    String mothers_name=obj.optString("mothers_name");
                                    if (mothers_name.equals("")){
                                        etMotherName.setText("NA");
                                    }else {
                                        etMotherName.setText(mothers_name);
                                    }


                                    String brothers_name=obj.optString("brothers_name");
                                    if (brothers_name.equals("")){
                                        etBrotherName.setText("NA");
                                    }else {
                                        etBrotherName.setText(brothers_name);
                                    }


                                    String sisters_name=obj.optString("sisters_name");
                                    if (sisters_name.equals("")){
                                        etSisterName.setText("NA");
                                    }else {
                                        etSisterName.setText(sisters_name);
                                    }


                                    String spouse_name=obj.getString("spouse_name");
                                    Log.d("spouse_name",spouse_name);
                                    if (spouse_name.equals("")){
                                        etSpouseName.setText("NA");
                                    }else {
                                        etSpouseName.setText(spouse_name);
                                    }


                                    String son_daughter_name1=obj.optString("son_daughter_name1");
                                    if (son_daughter_name1.equals("")){
                                        etSonName.setText("NA");
                                    }else {
                                        etSonName.setText(son_daughter_name1);
                                    }


                                    String son_daughter_name2=obj.optString("son_daughter_name2");
                                    if (son_daughter_name2.equals("")){
                                        etDaughterName.setText("NA");
                                    }else {
                                        etDaughterName.setText(son_daughter_name2);
                                    }


                                    String fathers_prof=obj.optString("fathers_prof");
                                    if (fathers_prof.equals("")){
                                        etFatherProfession.setText("NA");
                                    }else {
                                        etFatherProfession.setText(fathers_prof);
                                    }


                                    String mothers_prof=obj.optString("mothers_prof");
                                    if (mothers_prof.equals("")){
                                        etMotherProfession.setText("NA");
                                    }else {
                                        etMotherProfession.setText(mothers_prof);
                                    }


                                    String brothers_prof=obj.optString("brothers_prof");
                                    if (brothers_prof.equals("")){
                                        etBrotherProfession.setText("NA");
                                    }else {
                                        etBrotherProfession.setText(brothers_prof);
                                    }


                                    String sisters_prof=obj.optString("sisters_prof");
                                    if (sisters_prof.equals("")){
                                        etSisterProfession.setText("NA");
                                    }else {
                                        etSisterProfession.setText(sisters_prof);
                                    }


                                    String spouse_prof=obj.optString("spouse_prof");
                                    if (spouse_prof.equals("")){
                                        etSpouseProfession.setText("NA");
                                    }else {
                                        etSpouseProfession.setText(spouse_prof);
                                    }


                                    String son_daughter_prof1=obj.optString("son_daughter_prof1");
                                    if (son_daughter_prof1.equals("")){
                                        etSonProfession.setText("NA");
                                    }else {
                                        etSonProfession.setText(son_daughter_prof1);
                                    }


                                    String son_daughter_prof2=obj.optString("son_daughter_prof2");
                                    if (son_daughter_prof2.equals("")){
                                        etDaughterProfession.setText("NA");
                                    }else {
                                        etDaughterProfession.setText(son_daughter_prof2);
                                    }








                                }


                            } else {

                                etFatherName.setText("");
                                etFatherProfession.setText("");
                                etMotherName.setText("");
                                etMotherProfession.setText("");
                                etSpouseName.setText("");
                                etSpouseProfession.setText("");
                                etBrotherName.setText("");
                                etBrotherProfession.setText("");
                                etSisterName.setText("");
                                etSisterProfession.setText("");
                                etSonName.setText("");
                                etSonProfession.setText("");
                                etDaughterName.setText("");
                                etDaughterProfession.setText("");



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

    private void onClick(){
        llSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((ResiDancialFeedBackReportActivity) getActivity()).loadPoliticalFragment();
            }
        });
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


}
