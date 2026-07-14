package com.geniusbgv.bgv.fargment;


import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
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
import com.geniusbgv.bgv.activity.AddressVerficationDocActivity;
import com.geniusbgv.bgv.utility.PrefManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * A simple {@link Fragment} subclass.
 */
public class Form2Fragment extends Fragment {


    View view;
    LinearLayout llSubmit;
    EditText etUserName;
    EditText etFatherName,etFatherProfession,etMotherName,etMotherProfession,etSpouseName,etSpouseProfession,etBrotherName,etBrotherProfession,etSisterName,etSisterProfession,etSonName,etSonProfession,etDaughterName,etDaughterProfession,etComment;
    PrefManager prefManager;
    TextView tvDate;
    int MY_SOCKET_TIMEOUT_MS=40000;
    AlertDialog alert1;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view= inflater.inflate(R.layout.fragment_form2, container, false);
        initialize();
        getResidanceList();
        onClick();
        return view;
    }

    private void initialize(){
        prefManager=new PrefManager(getContext());
        llSubmit=(LinearLayout)view.findViewById(R.id.llSubmit);
        etFatherName=(EditText)view.findViewById(R.id.etFatherName);
        etFatherProfession=(EditText)view.findViewById(R.id.etFatherProfession);
        etMotherName=(EditText)view.findViewById(R.id.etMotherName);
        etMotherProfession=(EditText)view.findViewById(R.id.etMotherProfession);
        etSpouseName=(EditText)view.findViewById(R.id.etSpouseName);
        etSpouseProfession=(EditText)view.findViewById(R.id.etSpouseProfession);
        etBrotherName=(EditText)view.findViewById(R.id.etBrotherName);
        etBrotherProfession=(EditText)view.findViewById(R.id.etBrotherProfession);
        etSisterName=(EditText)view.findViewById(R.id.etSisterName);
        etSisterProfession=(EditText)view.findViewById(R.id.etSisterProfession);
        etSonName=(EditText)view.findViewById(R.id.etSonName);
        etSonProfession=(EditText)view.findViewById(R.id.etSonProfession);
        etDaughterName=(EditText)view.findViewById(R.id.etDaughterName);
        etDaughterProfession=(EditText)view.findViewById(R.id.etDaughterProfession);
        etComment=(EditText)view.findViewById(R.id.etComment);
        etUserName=(EditText)view.findViewById(R.id.etUserName);
        etUserName.setEnabled(false);
        etUserName.setText(prefManager.getUserId());
        tvDate=(TextView)view.findViewById(R.id.tvDate);
        Date d = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a");
        String currentDateTimeString = sdf.format(d);

        Date dof = Calendar.getInstance().getTime();

        SimpleDateFormat df = new SimpleDateFormat("dd-MMM-yyyy");
        String formattedDate = df.format(dof);

        String date = formattedDate + "  " + currentDateTimeString;
        tvDate.setText(date);


    }

    private void onClick(){
        llSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(getContext(), AddressVerficationDocActivity.class);
                intent.putExtra("fathername",etFatherName.getText().toString());
                intent.putExtra("fatherprofession",etFatherProfession.getText().toString());
                intent.putExtra("mothername",etMotherName.getText().toString());
                intent.putExtra("motherprofession",etMotherProfession.getText().toString());
                intent.putExtra("spousename",etSpouseName.getText().toString());
                intent.putExtra("spouseprofession",etSpouseProfession.getText().toString());
                intent.putExtra("brothername",etBrotherName.getText().toString());
                intent.putExtra("brotherprofession",etBrotherProfession.getText().toString());
                intent.putExtra("sistername",etSisterName.getText().toString());
                intent.putExtra("sisterprofession",etSisterProfession.getText().toString());
                intent.putExtra("sonname",etSonName.getText().toString());
                intent.putExtra("sonprofession",etSonProfession.getText().toString());
                intent.putExtra("daughtername",etDaughterName.getText().toString());
                intent.putExtra("daughterprofession",etDaughterProfession.getText().toString());
                intent.putExtra("comment",etComment.getText().toString());
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);


            }
        });
    }


    private void getResidanceList() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ManageResidentialFeedBackGet/"+prefManager.getCandCandId();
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
                                    etFatherName.setText(fathers_name);

                                    String mothers_name=obj.optString("mothers_name");
                                    etMotherName.setText(mothers_name);

                                    String brothers_name=obj.optString("brothers_name");
                                    etBrotherName.setText(brothers_name);

                                    String sisters_name=obj.optString("sisters_name");
                                    etSisterName.setText(sisters_name);

                                    String spouse_name=obj.getString("spouse_name");
                                    Log.d("spouse_name",spouse_name);
                                    etSpouseName.setText(spouse_name);

                                    String son_daughter_name1=obj.optString("son_daughter_name1");
                                    etSonName.setText(son_daughter_name1);

                                    String son_daughter_name2=obj.optString("son_daughter_name2");
                                    etDaughterName.setText(son_daughter_name2);

                                    String fathers_prof=obj.optString("fathers_prof");
                                    etFatherProfession.setText(fathers_prof);

                                    String mothers_prof=obj.optString("mothers_prof");
                                    etMotherProfession.setText(mothers_prof);

                                    String brothers_prof=obj.optString("brothers_prof");
                                    etBrotherProfession.setText(brothers_prof);

                                    String sisters_prof=obj.optString("sisters_prof");
                                    etSisterProfession.setText(sisters_prof);

                                    String spouse_prof=obj.optString("spouse_prof");
                                    etSpouseProfession.setText(spouse_prof);

                                    String son_daughter_prof1=obj.optString("son_daughter_prof1");
                                    etSonProfession.setText(son_daughter_prof1);

                                    String son_daughter_prof2=obj.optString("son_daughter_prof2");
                                    etDaughterProfession.setText(son_daughter_prof2);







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
