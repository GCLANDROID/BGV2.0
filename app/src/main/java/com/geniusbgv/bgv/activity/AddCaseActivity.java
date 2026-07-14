package com.geniusbgv.bgv.activity;

import static java.util.Calendar.DAY_OF_MONTH;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Html;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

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
import com.androidnetworking.interfaces.UploadProgressListener;
import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.model.DeptSpinnerModel;
import com.geniusbgv.bgv.utility.PrefManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;

public class AddCaseActivity extends AppCompatActivity {
    TextView tvClinetName, tvClinetEmail, tvCandidateName, tvDOB, tvPhnNumber, tvEmail, tvFatherName;
    Button btnCIF;
    ArrayList<DeptSpinnerModel> modelClintList = new ArrayList<>();
    ArrayList<String> clintList = new ArrayList<>();
    PrefManager prefManager;
    Spinner spClintName;
    String clintId = "";
    EditText etClintEmail;
    ProgressDialog progress;
    String emailMandate, phnManadate;
    int mandateFlag = 0;
    String color, mob, email;
    ImageView imgCalendar;
    String dob="";
    TextView tvCDOB;
    String uidpwd;
    EditText etEmail,etPhn,etRemarks,etEmpId,etFatherName,etCanName;
    LinearLayout llPD;
    String clintName;
    AlertDialog alertDialog;
    String userRole;
    String surl;
    ImageView imgBack,imgHome;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_case);
        initView();
        setClintName();
        onClick();
    }

    private void initView() {
        prefManager = new PrefManager(AddCaseActivity.this);
        tvClinetName = (TextView) findViewById(R.id.tvClinetName);
        tvClinetEmail = (TextView) findViewById(R.id.tvClinetEmail);
        tvCandidateName = (TextView) findViewById(R.id.tvCandidateName);
        tvDOB = (TextView) findViewById(R.id.tvDOB);
        tvPhnNumber = (TextView) findViewById(R.id.tvPhnNumber);
        tvEmail = (TextView) findViewById(R.id.tvEmail);
        tvFatherName = (TextView) findViewById(R.id.tvFatherName);


        color = "<font color='#EE0000'>*</font>";

        String clintname = "Client Name:";
        tvClinetName.setText(Html.fromHtml(clintname + color));


        String clintemail = "Client Email:";
        tvClinetEmail.setText(Html.fromHtml(clintemail + color));

        String canName = "Candidate  Name:";
        tvCandidateName.setText(Html.fromHtml(canName + color));

        String dob = "Date of Birth:";
        tvDOB.setText(Html.fromHtml(dob + color));


        mob = "Candidate Mob No.:";
        email = "Candidate Email:";


        String father = "Father's Name:";
        tvFatherName.setText(Html.fromHtml(father + color));

        btnCIF = (Button) findViewById(R.id.btnCIF);
        spClintName = (Spinner) findViewById(R.id.spClintName);
        etClintEmail = (EditText) findViewById(R.id.etClintEmail);

        progress = new ProgressDialog(this);
        progress.setMessage("Loading....");
        progress.setCancelable(false);
        imgCalendar=(ImageView)findViewById(R.id.imgCalendar);
        tvCDOB=(TextView)findViewById(R.id.tvCDOB);
        etPhn=(EditText)findViewById(R.id.etPhn);
        etEmail=(EditText)findViewById(R.id.etEmail);

        etEmpId=(EditText)findViewById(R.id.etEmpId);
        etFatherName=(EditText)findViewById(R.id.etFatherName);
        etCanName=(EditText)findViewById(R.id.etCanName);
        etRemarks=(EditText)findViewById(R.id.etRemarks);

        llPD=(LinearLayout)findViewById(R.id.llPD);
        userRole=prefManager.getUserRole();

        imgBack=(ImageView)findViewById(R.id.imgBack);
        imgHome=(ImageView)findViewById(R.id.imgHome);


    }

    private void onClick() {
        btnCIF.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (mandateFlag==1){
                    forBothValidate();

                }else if (mandateFlag==2){
                    forEmailValidate();
                }else if (mandateFlag==3){
                    forPhnValidate();
                }else if (mandateFlag==4){
                    forBothValidate();
                }else {

                }
            }
        });
        spClintName.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (i > 0) {
                    clintId = modelClintList.get(i).getItemId();
                    setClintEmail();
                    clintName=modelClintList.get(i).getItemName();
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        imgCalendar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Calendar now = Calendar.getInstance();
                System.out.println("Current date : " + (now.get(Calendar.MONTH) + 1) + "-"
                        + now.get(Calendar.DATE) + "-" + now.get(Calendar.YEAR));

                now = Calendar.getInstance();
                now.add(Calendar.YEAR, -18);
                int dyear = now.get(Calendar.YEAR);
                final int dmonth = now.get(Calendar.MONTH);
                int dday = now.get(DAY_OF_MONTH);
                Calendar c1 = Calendar.getInstance();
                /*final int syear = year - 18;

                final int month1 = c1.get(Calendar.MONTH);
                final int sday1 = c1.get(DAY_OF_MONTH);*/


                final DatePickerDialog dialog = new DatePickerDialog(AddCaseActivity.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker datePicker, int y, int m, int d) {

                        int mm = (m + 1);
                        int s = (m + 1) + d + y;

                        dob = mm + "/" + d + "/" + y;

                        tvCDOB.setText(dob);


                    }
                }, dyear, dmonth, dday);
                dialog.getDatePicker().setMaxDate((long) (System.currentTimeMillis() - (1000 * 60 * 60 * 24 * 365.25 * 18)));
               // dialog.getDatePicker().setMinDate((long) (System.currentTimeMillis() - (1000 * 60 * 60 * 24 * 365.25 * 80)));
                dialog.show();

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
                Intent intent=new Intent(AddCaseActivity.this,ClientDashBoardActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }


    private void setClintName() {
        final ProgressDialog progress = new ProgressDialog(this);
        progress.setMessage("Loading....");
        progress.show();
        progress.setCancelable(false);
        if (userRole.equals("clientuseradmin")){
            surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/Client/JobcardGroupCompany?grpName=" + prefManager.getLoginId();
        }else {
            surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/Case/ParticularJobcard?JobId=" + prefManager.getLoginId();
        }
        Log.d("officeapi", surl);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("responseIFBCategory", response);

                        modelClintList.clear();
                        clintList.clear();
                        modelClintList.add(new DeptSpinnerModel("0", "0"));
                        clintList.add("----Select----");


                        try {
                            JSONObject job1 = new JSONObject(response);
                            Log.e("response12", "@@@@@@" + job1);
                            // String responseText = job1.optString("responseText");
                            boolean ResponseStatus = job1.optBoolean("responseStatus");
                            if (ResponseStatus) {
                                //Toast.makeText(getApplicationContext(),responseText,Toast.LENGTH_LONG).show();
                                JSONArray responseData = job1.optJSONArray("responseData");
                                for (int i = 0; i < responseData.length(); i++) {
                                    JSONObject obj = responseData.getJSONObject(i);
                                    String ClientName = obj.optString("JobCardName");
                                    String ClientID = obj.optString("JobCardId");
                                    clintList.add(ClientName);
                                    DeptSpinnerModel deptmodel = new DeptSpinnerModel(ClientID, ClientName);
                                    modelClintList.add(deptmodel);

                                }
                                progress.dismiss();

                                ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>
                                        (AddCaseActivity.this, android.R.layout.simple_spinner_item,
                                                clintList); //selected item will look like a spinner set from XML
                                spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                                spClintName.setAdapter(spinnerArrayAdapter);
                                if (clintList.size()==2){
                                    spClintName.setSelection(1);
                                    spClintName.setEnabled(false);
                                }else {
                                    spClintName.setSelection(0);
                                    spClintName.setEnabled(true);
                                }



                            } else {


                            }

                            // boolean _status = job1.getBoolean("status");


                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(AddCaseActivity.this, "Volly Error", Toast.LENGTH_LONG).show();
                        }

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progress.dismiss();

                Toast.makeText(AddCaseActivity.this, "Something went wrong", Toast.LENGTH_LONG).show();
                Log.e("ert", error.toString());


            }
        }) {

        };
        RequestQueue requestQueue = Volley.newRequestQueue(AddCaseActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                900000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


    }

    private void setClintEmail() {
        progress.show();
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/Case/MailbyCardID?cardId=" + clintId;
        Log.d("officeapi", surl);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("responseIFBCategory", response);
                        progress.show();

                        try {
                            JSONObject job1 = new JSONObject(response);
                            Log.e("response12", "@@@@@@" + job1);
                            // String responseText = job1.optString("responseText");
                            boolean ResponseStatus = job1.optBoolean("responseStatus");
                            if (ResponseStatus) {
                                //Toast.makeText(getApplicationContext(),responseText,Toast.LENGTH_LONG).show();
                                String responseData = job1.optString("responseData");
                                etClintEmail.setText(responseData);
                                setMandatoryFields();


                            } else {


                            }

                            // boolean _status = job1.getBoolean("status");


                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(AddCaseActivity.this, "Volly Error", Toast.LENGTH_LONG).show();
                        }

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progress.dismiss();

                Toast.makeText(AddCaseActivity.this, "Something went wrong", Toast.LENGTH_LONG).show();
                Log.e("ert", error.toString());


            }
        }) {

        };
        RequestQueue requestQueue = Volley.newRequestQueue(AddCaseActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


    }

    private void setMandatoryFields() {

        progress.show();

        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/Case/MandatoryFields?JobCardID=" + clintId;
        Log.d("officeapi", surl);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("responseIFBCategory", response);
                        progress.dismiss();

                        try {
                            JSONObject job1 = new JSONObject(response);
                            Log.e("response12", "@@@@@@" + job1);
                            // String responseText = job1.optString("responseText");
                            boolean ResponseStatus = job1.optBoolean("responseStatus");
                            if (ResponseStatus) {
                                JSONArray responseData = job1.optJSONArray("responseData");
                                for (int i = 0; i < responseData.length(); i++) {
                                    JSONObject obj = responseData.getJSONObject(i);
                                    emailMandate = obj.optString("IsCandidateEmail");
                                    phnManadate = obj.optString("IsCandidateMobileNo");

                                }

                                if (emailMandate.equals("1") && phnManadate.equals("1")) {
                                    mandateFlag = 1;
                                    tvPhnNumber.setText(Html.fromHtml(mob + color));
                                    tvEmail.setText(Html.fromHtml(email + color));

                                } else if (emailMandate.equals("1") && phnManadate.equals("0")) {
                                    mandateFlag = 2;
                                    tvPhnNumber.setText(mob);
                                    tvEmail.setText(Html.fromHtml(email + color));


                                } else if (emailMandate.equals("0") && phnManadate.equals("1")) {
                                    mandateFlag = 3;
                                    tvPhnNumber.setText(Html.fromHtml(mob + color));
                                    tvEmail.setText(email);
                                    uidpwd=etPhn.getText().toString();

                                } else if (emailMandate.equals("0") && phnManadate.equals("0")) {

                                    mandateFlag = 4;
                                    tvPhnNumber.setText(Html.fromHtml(mob + color));
                                    tvEmail.setText(Html.fromHtml(email + color));
                                    uidpwd=etPhn.getText().toString();
                                }else {

                                }


                            } else {


                            }

                            // boolean _status = job1.getBoolean("status");


                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(AddCaseActivity.this, "Volly Error", Toast.LENGTH_LONG).show();
                        }

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progress.dismiss();

                Toast.makeText(AddCaseActivity.this, "Something went wrong", Toast.LENGTH_LONG).show();
                Log.e("ert", error.toString());


            }
        }) {

        };
        RequestQueue requestQueue = Volley.newRequestQueue(AddCaseActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


    }


    private void postFunction() {
        if (mandateFlag==2){
            uidpwd=etEmail.getText().toString();
        }else if (mandateFlag==3){
            uidpwd=etPhn.getText().toString();
        }else if (mandateFlag==4){
            uidpwd=etPhn.getText().toString();
        }
        AndroidNetworking.upload("https://cloud.geniusconsultant.com/GeniusBGVAPI/API/Case/AddCIFEntry")
                .addMultipartParameter("UserName", uidpwd)
                .addMultipartParameter("Password", uidpwd)
                .addMultipartParameter("Email", etEmail.getText().toString())
                .addMultipartParameter("CardId", clintId)
                .addMultipartParameter("ClientName", clintName)
                .addMultipartParameter("CandidateName", etCanName.getText().toString())
                .addMultipartParameter("MobileNumber", etPhn.getText().toString())
                .addMultipartParameter("ClientEmail",  etClintEmail.getText().toString())
                .addMultipartParameter("DateOfBirth", dob)
                .addMultipartParameter("FatherName", etFatherName.getText().toString())
                .addMultipartParameter("createdBy", prefManager.getLoginId())
                .addMultipartParameter("Remarks", etRemarks.getText().toString())
                .addMultipartParameter("EmployeeId", etEmpId.getText().toString())
                .setTag("uploadTest")
                .setPriority(Priority.HIGH)
                .build()
                .setUploadProgressListener(new UploadProgressListener() {
                    @Override
                    public void onProgress(long bytesUploaded, long totalBytes) {
                        llPD.setVisibility(View.VISIBLE);
                        btnCIF.setVisibility(View.GONE);


                    }
                })
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {





                        JSONObject job1 = response;
                        Log.e("response12", "@@@@@@" + job1);
                        String responseText = job1.optString("responseText");
                        boolean responseStatus=job1.optBoolean("responseStatus");

                        if (responseStatus) {
                            String responseData=job1.optString("responseData");
                            llPD.setVisibility(View.VISIBLE);
                            btnCIF.setVisibility(View.GONE);
                            Intent intent = new Intent(AddCaseActivity.this, DocUploadActivity.class);
                            intent.putExtra("candId",responseData);
                            intent.putExtra("jobcardId",clintId);
                            intent.putExtra("intFlag","2");
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);

                        }else
                        {
                            llPD.setVisibility(View.GONE);
                            btnCIF.setVisibility(View.VISIBLE);
                            showFalseDialog(responseText);

                        }


                        // boolean _status = job1.getBoolean("status");


                        // do anything with response
                    }

                    @Override
                    public void onError(ANError error) {
                        // handle error
                        Log.e("errt", String.valueOf(error));
                        llPD.setVisibility(View.GONE);
                        btnCIF.setVisibility(View.VISIBLE);
                        Toast.makeText(getApplicationContext(),"Something went wrong,Please try again",Toast.LENGTH_LONG).show();
                    }
                });




    }

    private void forPhnValidate(){
        if (!clintName.equals("")){
            if (etClintEmail.getText().toString().length()>0){
                if (etClintEmail.getText().toString().contains("@")){
                    if (etCanName.getText().toString().length()>0){
                        if (!dob.equals("")){
                            if (etPhn.getText().toString().length()>9){
                               if (etFatherName.getText().toString().length()>0){
                                   postFunction();

                               }else {
                                   Toast.makeText(getApplicationContext(),"Please enter candidate's father name",Toast.LENGTH_LONG).show();
                               }

                            }else {
                                Toast.makeText(getApplicationContext(),"Please enter candidate's phn number",Toast.LENGTH_LONG).show();
                            }

                        }else {
                            Toast.makeText(getApplicationContext(),"Please enter date of birth of candidate",Toast.LENGTH_LONG).show();
                        }

                    }else {
                        Toast.makeText(getApplicationContext(),"Please enter candidate name",Toast.LENGTH_LONG).show();
                    }

                }else {
                    Toast.makeText(getApplicationContext(),"Please enter valid client email",Toast.LENGTH_LONG).show();
                }

            }else {
                Toast.makeText(getApplicationContext(),"Please enter client email",Toast.LENGTH_LONG).show();
            }

        }else {
            Toast.makeText(getApplicationContext(),"Please select client name",Toast.LENGTH_LONG).show();
        }
    }

    private void forEmailValidate(){
        if (!clintName.equals("")){
            if (etClintEmail.getText().toString().length()>0){
                if (etClintEmail.getText().toString().contains("@")){
                    if (etCanName.getText().toString().length()>0){
                        if (!dob.equals("")){
                            if (etEmail.getText().toString().length()>0){
                                if (etFatherName.getText().toString().length()>0){
                                    if (etEmail.getText().toString().contains("@")) {
                                        postFunction();
                                    }else {
                                        Toast.makeText(AddCaseActivity.this,"Please enter candidate's valid email address",Toast.LENGTH_LONG).show();
                                    }

                                }else {
                                    Toast.makeText(AddCaseActivity.this,"Please enter candidate's father name",Toast.LENGTH_LONG).show();
                                }

                            }else {
                                Toast.makeText(AddCaseActivity.this,"Please enter candidate's email address",Toast.LENGTH_LONG).show();
                            }

                        }else {
                            Toast.makeText(AddCaseActivity.this,"Please enter date of birth of candidate",Toast.LENGTH_LONG).show();
                        }

                    }else {
                        Toast.makeText(AddCaseActivity.this,"Please enter candidate name",Toast.LENGTH_LONG).show();
                    }

                }else {
                    Toast.makeText(AddCaseActivity.this,"Please enter valid client email",Toast.LENGTH_LONG).show();
                }

            }else {
                Toast.makeText(AddCaseActivity.this,"Please enter client email",Toast.LENGTH_LONG).show();
            }

        }else {
            Toast.makeText(AddCaseActivity.this,"Please select client name",Toast.LENGTH_LONG).show();
        }
    }

    private void forBothValidate(){
        if (!clintName.equals("")){
            if (etClintEmail.getText().toString().length()>0){
                if (etClintEmail.getText().toString().contains("@")){
                    if (etCanName.getText().toString().length()>0){
                        if (!dob.equals("")){
                            if (etEmail.getText().toString().length()>0){
                                if (etFatherName.getText().toString().length()>0){
                                    if (etEmail.getText().toString().contains("@")) {
                                        if (etPhn.getText().toString().length()>9) {
                                            postFunction();
                                        }else {
                                            Toast.makeText(AddCaseActivity.this,"Please enter candidate's phone number",Toast.LENGTH_LONG).show();
                                        }
                                    }else {
                                        Toast.makeText(AddCaseActivity.this,"Please enter candidate's valid email address",Toast.LENGTH_LONG).show();
                                    }

                                }else {
                                    Toast.makeText(AddCaseActivity.this,"Please enter candidate's father name",Toast.LENGTH_LONG).show();
                                }

                            }else {
                                Toast.makeText(AddCaseActivity.this,"Please enter candidate's email address",Toast.LENGTH_LONG).show();
                            }

                        }else {
                            Toast.makeText(AddCaseActivity.this,"Please enter date of birth of candidate",Toast.LENGTH_LONG).show();
                        }

                    }else {
                        Toast.makeText(AddCaseActivity.this,"Please enter candidate name",Toast.LENGTH_LONG).show();
                    }

                }else {
                    Toast.makeText(AddCaseActivity.this,"Please enter valid client email",Toast.LENGTH_LONG).show();
                }

            }else {
                Toast.makeText(AddCaseActivity.this,"Please enter client email",Toast.LENGTH_LONG).show();
            }

        }else {
            Toast.makeText(AddCaseActivity.this,"Please select client name",Toast.LENGTH_LONG).show();
        }
    }


    private void showFalseDialog(String text) {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(AddCaseActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.credential_dialog, null);
        dialogBuilder.setView(dialogView);
        TextView tvResponse = (TextView) dialogView.findViewById(R.id.tvResponse);
        tvResponse.setText(text);
        Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alertDialog.dismiss();
            }
        });
        alertDialog = dialogBuilder.create();
        alertDialog.setCancelable(true);
        Window window = alertDialog.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alertDialog.show();
    }
}
