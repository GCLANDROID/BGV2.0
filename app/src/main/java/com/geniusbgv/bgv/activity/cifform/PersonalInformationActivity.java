package com.geniusbgv.bgv.activity.cifform;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.databinding.DataBindingUtil;

import com.android.volley.Request;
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
import com.geniusbgv.bgv.RoomDatabase.AppDatabase;
import com.geniusbgv.bgv.activity.CandidateDashboardActivity;
import com.geniusbgv.bgv.databinding.ActivityPersonalIformationBinding;
import com.geniusbgv.bgv.model.CIF_Option_Model;
import com.geniusbgv.bgv.utility.Api;
import com.geniusbgv.bgv.utility.AppData;
import com.geniusbgv.bgv.utility.PrefManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class PersonalInformationActivity extends AppCompatActivity {
    private static final String TAG = "Personal_Information";
    ActivityPersonalIformationBinding abinding;
    private int mYear, mMonth, mDay;

    String personal_details_url="https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIF/PersonalDetails";
    String monyh_data[]={"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
    String FullName,DateofBirth,FatherName,CompanyName,MobileNumber,Email,CandidateID,CaseDate,CompanyId,gender,marriedstatus,presenttextfrom,presenttextto;
    AlertDialog alerDialog1;
    PrefManager prefManager;
    String Gender,MaritalStatus;
    int editFlag;
    String monthString;
    private final static int INTERVAL = 3000;
    MyCountDownTimer myCountDownTimer;
    String callFrom="";
    AppDatabase appDatabase;
    String Present_Stay_From="",Present_Stay_To="",Permanent_Stay_From="",Permanent_Stay_To="";
    android.app.AlertDialog alertDialog;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        abinding= DataBindingUtil.setContentView(this, R.layout.activity_personal_iformation);
        initView();
        onclick();


    }
    @Override
    protected void onSaveInstanceState(Bundle oldInstanceState) {
        super.onSaveInstanceState(oldInstanceState);
        oldInstanceState.clear();
    }

    private void initView(){
        appDatabase = AppDatabase.getDatabaseInstance(this);
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("from")){
            callFrom = intent.getStringExtra("from");
            if (callFrom.equals("popup")){
                editFlag = 1;  //editFlag==0
            } else {
                editFlag = 0;
            }
        } else {
            editFlag = 0;
        }
        Log.e(TAG, "initView: "+editFlag);
        prefManager=new PrefManager(PersonalInformationActivity.this);
        myCountDownTimer = new MyCountDownTimer(10000, 1000);
        myCountDownTimer.start();
        if (AppData.editflag==1){
            abinding.llStep.setVisibility(View.GONE);
            abinding.llStepProgress.setVisibility(View.GONE);
            abinding.llStepEdit.setVisibility(View.VISIBLE);
            candidate_details();

        }else {

        }




    }

    private void submitdata(String url2) {
        final ProgressDialog progressDialog = new ProgressDialog(PersonalInformationActivity.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();


        AndroidNetworking.upload(Api.sPersonalDetails)
                .addMultipartParameter("CandidateID", prefManager.getLoginId())
                .addMultipartParameter("FullName", abinding.personalfullname.getText().toString())
                .addMultipartParameter("DateofBirth", abinding.personaltextdateofbirth.getText().toString())
                .addMultipartParameter("FatherName", abinding.personalfathersname.getText().toString())
                .addMultipartParameter("CompanyName", CompanyName)
                .addMultipartParameter("MobileNumber", abinding.personalmob.getText().toString())
                .addMultipartParameter("Email", Email)
                .addMultipartParameter("Gender", gender)
                .addMultipartParameter("MaritalStatus", marriedstatus)
                .addMultipartParameter("PresentAddress", abinding.personalpresentaddress.getText().toString())
                .addMultipartParameter("PresentFrom", abinding.presenttextfrom.getText().toString())
                .addMultipartParameter("PresentTo", abinding.presenttextto.getText().toString())
                .addMultipartParameter("PermanentAddress", abinding.personalpermanentaddress.getText().toString())
                .addMultipartParameter("PermanentFrom", abinding.permanentaddressfromtext.getText().toString())
                .addMultipartParameter("PermanentTo", abinding.permanentaddresstotext.getText().toString())
                .addMultipartParameter("LandlineNumber", abinding.personallandlinenumber.getText().toString())
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setTag("Uploadfirst")
                .setPriority(Priority.HIGH)
                .build()
                .setUploadProgressListener(new UploadProgressListener() {
                    @Override
                    public void onProgress(long bytesUploaded, long totalBytes) {

                    }
                }).getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        progressDialog.dismiss();
                        Log.e(TAG, "PERSONAL_DETAILS: "+response);
                        JSONObject ob = response;
                        String s1 = ob.optString("responseCode");
                        if (s1.equals("1")) {
                            successAlert();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressDialog.dismiss();
                        Log.e(TAG, "PERSONAL_DETAILS_onError"+String.valueOf(anError));
                    }
                });













        /*AndroidNetworking.upload(url2)
                .addMultipartParameter("CandidateID", prefManager.getCandidateId())
                .addMultipartParameter("FullName", abinding.personalfullname.getText().toString())
                .addMultipartParameter("DateofBirth", abinding.personaltextdateofbirth.getText().toString())
                .addMultipartParameter("FatherName", abinding.personalfathersname.getText().toString())
                .addMultipartParameter("CompanyName", CompanyName)
                .addMultipartParameter("MobileNumber", abinding.personalmob.getText().toString())
                .addMultipartParameter("Email", Email)
                .addMultipartParameter("Gender", gender)
                .addMultipartParameter("MaritalStatus", marriedstatus)
                .addMultipartParameter("PresentAddress", abinding.personalpresentaddress.getText().toString())
                .addMultipartParameter("PresentFrom", abinding.presenttextfrom.getText().toString())
                .addMultipartParameter("PresentTo", abinding.presenttextto.getText().toString())
                .addMultipartParameter("PermanentAddress", abinding.personalpermanentaddress.getText().toString())
                .addMultipartParameter("PermanentFrom", abinding.permanentaddressfromtext.getText().toString())
                .addMultipartParameter("PermanentTo", abinding.permanentaddresstotext.getText().toString())
                .addMultipartParameter("LandlineNumber", abinding.personallandlinenumber.getText().toString())

                .setTag("Uploadfirst")
                .setPriority(Priority.HIGH)
                .build()
                .setUploadProgressListener(new UploadProgressListener() {
                    @Override
                    public void onProgress(long bytesUploaded, long totalBytes) {

                    }
                }).getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        progressDialog.dismiss();
                        Log.i("personal_details_url", String.valueOf(response));
                        JSONObject ob = response;
                        String s1 = ob.optString("responseCode");
                        if (s1.equals("1")) {
                            successAlert();
                        }

                    }

                    @Override
                    public void onError(ANError anError) {
                        progressDialog.dismiss();
                        Log.i("onError", String.valueOf(anError));
                    }
                });*/
    }


    private void candidate_details() {
        String url="https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageLogin/CandidateDetails/"+prefManager.getUserId();
        final ProgressDialog progressDialog=new ProgressDialog(PersonalInformationActivity.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();


        StringRequest sr=new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try{
                    Log.i("response",response);
                    progressDialog.dismiss();
                    educationcheckAvailibity();
                    JSONObject ob=new JSONObject(response);
                    JSONArray ar=ob.getJSONArray("responseData");

                        JSONObject ob1=ar.getJSONObject(0);
                        CandidateID=ob1.optString("CandidateID");
                        prefManager.saveCandidateId(CandidateID);
                        FullName=ob1.optString("FullName");
                        DateofBirth=ob1.optString("DateofBirth");
                        FatherName=ob1.optString("FatherName");
                        CompanyName=ob1.optString("CompanyName");
                        MobileNumber=ob1.optString("MobileNumber");
                        Email=ob1.optString("Email");
                        CaseDate=ob1.optString("CaseDate");
                        CompanyId=ob1.optString("CompanyId");
                        abinding.personalfullname.setText(FullName);
                        abinding.personalfathersname.setText(FatherName);
                        abinding.personaltextdateofbirth.setText(DateofBirth);
                        abinding.personalmob.setText(MobileNumber);

                        candidate_Personal_details(CandidateID);


                }catch (Exception e){
                    e.printStackTrace();
                }

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progressDialog.dismiss();
                Toast.makeText(PersonalInformationActivity.this, "Server Error", Toast.LENGTH_SHORT).show();
            }
        });
        Volley.newRequestQueue(getApplicationContext()).add(sr);
    }

    private void candidate_Personal_details(String candidateID) {
        String url="https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIF/GetPersonalDetails?CandidateID="+candidateID;
        final ProgressDialog progressDialog=new ProgressDialog(PersonalInformationActivity.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();


        AndroidNetworking.get(Api.sGetPersonalDetails)
                .addQueryParameter("CandidateID", prefManager.getLoginId())
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.e(TAG, "GET_PERSONAL_DETAILS: "+response.toString());
                        try{
                            progressDialog.dismiss();
                            JSONObject ob=response;
                            boolean responseStatus=ob.optBoolean("responseStatus");
                            if (responseStatus){
                                //editFlag=1;
                                JSONObject ar=ob.optJSONObject("responseData");
                                Gender=ar.optString("Gender");
                                if (Gender.equals("Male")){
                                    abinding.maleRadioButton.setChecked(true);
                                }else {
                                    abinding.femaleRadioButton.setChecked(true);
                                }
                                MaritalStatus=ar.optString("MaritalStatus");
                                if (MaritalStatus.equals("Single")){
                                    abinding.singleRadioButton.setChecked(true);
                                }else {
                                    abinding.marriedRadioButton.setChecked(true);
                                }
                                String PresentAddress=ar.optString("PresentAddress");
                                abinding.personalpresentaddress.setText(PresentAddress);
                                String PermanentAddress=ar.optString("PermanentAddress");
                                abinding.personalpermanentaddress.setText(PermanentAddress);
                                String PresentFrom=ar.optString("PresentFrom");
                                abinding.presenttextfrom.setText(PresentFrom);
                                Present_Stay_From = PresentFrom;
                                String PresentTo=ar.optString("PresentTo");
                                abinding.presenttextto.setText(PresentTo);
                                Present_Stay_To = PresentTo;
                                String PermanentFrom=ar.optString("PermanentFrom");
                                abinding.permanentaddressfromtext.setText(PermanentFrom);
                                Permanent_Stay_From = PermanentFrom;
                                String PermanentTo=ar.optString("PermanentTo");
                                abinding.permanentaddresstotext.setText(PermanentTo);
                                Permanent_Stay_To = PermanentTo;
                                String LandlineNumber=ar.optString("LandlineNumber");
                                abinding.personallandlinenumber.setText(LandlineNumber);
                            } else {
                                //editFlag=0;
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "GET_PERSONAL_DETAILS_onError: "+anError);
                        progressDialog.dismiss();
                    }
                });

        /*StringRequest sr=new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try{
                    Log.i("response",response);
                    progressDialog.dismiss();
                    JSONObject ob=new JSONObject(response);
                    boolean responseStatus=ob.optBoolean("responseStatus");
                    if (responseStatus){
                        editFlag=1;

                    JSONObject ar=ob.optJSONObject("responseData");
                    Gender=ar.optString("Gender");
                    if (Gender.equals("Male")){
                        abinding.maleRadioButton.setChecked(true);
                    }else {
                        abinding.femaleRadioButton.setChecked(true);
                    }
                    MaritalStatus=ar.optString("MaritalStatus");
                    if (MaritalStatus.equals("Single")){
                        abinding.singleRadioButton.setChecked(true);
                    }else {
                        abinding.marriedRadioButton.setChecked(true);
                    }
                    String PresentAddress=ar.optString("PresentAddress");
                    abinding.personalpresentaddress.setText(PresentAddress);
                    String PermanentAddress=ar.optString("PermanentAddress");
                    abinding.personalpermanentaddress.setText(PermanentAddress);
                    String PresentFrom=ar.optString("PresentFrom");
                    abinding.presenttextfrom.setText(PresentFrom);
                    String PresentTo=ar.optString("PresentTo");
                    abinding.presenttextto.setText(PresentTo);
                    String PermanentFrom=ar.optString("PermanentFrom");
                    abinding.permanentaddressfromtext.setText(PermanentFrom);
                    String PermanentTo=ar.optString("PermanentTo");
                    abinding.permanentaddresstotext.setText(PermanentTo);
                    String LandlineNumber=ar.optString("LandlineNumber");
                    abinding.personallandlinenumber.setText(LandlineNumber);
                    }else {
                        editFlag=0;
                    }


                }catch (Exception e){
                    e.printStackTrace();
                }

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progressDialog.dismiss();
                Toast.makeText(PersonalInformationActivity.this, "Server Error", Toast.LENGTH_SHORT).show();
            }
        });
        Volley.newRequestQueue(getApplicationContext()).add(sr);*/
    }

    private void onclick() {
        abinding.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
        abinding.imgHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent=new Intent(PersonalInformationActivity.this,CandidateDashboardActivity.class);
                startActivity(intent);
                finish();
            }
        });
        abinding.tvReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               reLoginDialog();
            }
        });
        abinding.personalsubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (abinding.personalfullname.getText().toString().equals("")){
                    Toast.makeText(PersonalInformationActivity.this, "please fill your name", Toast.LENGTH_SHORT).show();
                    return;
                }
                 if (abinding.personalfathersname.getText().toString().equals("")){
                    Toast.makeText(PersonalInformationActivity.this, "please fill your father's name", Toast.LENGTH_SHORT).show();
                    return;
                }
                 if (abinding.genderRadioGroup.getCheckedRadioButtonId()==-1){

                    Toast.makeText(PersonalInformationActivity.this, "please fill your gender", Toast.LENGTH_SHORT).show();
                    return;
                }
                 if(abinding.personaltextdateofbirth.getText().toString().equals("")){
                    Toast.makeText(PersonalInformationActivity.this, "please fill your date of birth", Toast.LENGTH_SHORT).show();
                    return;
                }
                 if(abinding.maritialstatusRadioGroup.getCheckedRadioButtonId()==-1){
                    Toast.makeText(PersonalInformationActivity.this, "please fill your marital status", Toast.LENGTH_SHORT).show();
                    return;
                }
                 if(abinding.personalpresentaddress.getText().toString().equals("")){
                    Toast.makeText(PersonalInformationActivity.this, "please fill your present address", Toast.LENGTH_SHORT).show();
                    return;
                }
                 if(abinding.presenttextfrom.getText().toString().equals("") ){
                    Toast.makeText(PersonalInformationActivity.this, "please fill your period of stay field", Toast.LENGTH_SHORT).show();
                    return;
                }
                 if( abinding.presenttextto.getText().toString().equals("")){
                    Toast.makeText(PersonalInformationActivity.this, "please fill your period of stay field", Toast.LENGTH_SHORT).show();
                    return;
                }
                 if(abinding.personalmob.getText().toString().equals("")){
                    Toast.makeText(PersonalInformationActivity.this, "please fill your mobile number", Toast.LENGTH_SHORT).show();
                    return;
                }
                 if(abinding.personalmob.getText().toString().length() < 10){
                    Toast.makeText(PersonalInformationActivity.this, "please fill your mobile number", Toast.LENGTH_SHORT).show();
                    return;
                } else {
                     appDatabase.CIFDao().insert(new CIF_Option_Model(1,"Edit Personal Information"));
                     if (editFlag==0) {
                         submitdata(personal_details_url);
                     }else {
                         editdata();
                     }
                }

            }
        });
        abinding.genderRadioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (abinding.genderRadioGroup.getCheckedRadioButtonId()!=-1){
                    int id=abinding.genderRadioGroup.getCheckedRadioButtonId();
                    RadioButton radioButton = abinding.genderRadioGroup.findViewById(id);
                    gender= String.valueOf(radioButton.getText());

                    //Toast.makeText(MainActivity.this, radioButton.getText(), Toast.LENGTH_SHORT).show();
                }
            }
        });
        abinding.maritialstatusRadioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (abinding.maritialstatusRadioGroup.getCheckedRadioButtonId()!=-1){
                    int id=abinding.maritialstatusRadioGroup.getCheckedRadioButtonId();
                    RadioButton radioButton = abinding.maritialstatusRadioGroup.findViewById(id);
                    marriedstatus= String.valueOf(radioButton.getText());
                    //Toast.makeText(MainActivity.this, radioButton.getText(), Toast.LENGTH_SHORT).show();
                }
            }
        });
        abinding.issame.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(abinding.personalpresentaddress.getText().toString().equals("")){
                    Toast.makeText(PersonalInformationActivity.this, "please fill present address and the dates", Toast.LENGTH_SHORT).show();
                    abinding.issame.setChecked(false);
                    return;
                }
                if (abinding.presenttextfrom.getText().toString().equals("")){
                    Toast.makeText(PersonalInformationActivity.this, "please fill present address and the dates", Toast.LENGTH_SHORT).show();
                    abinding.issame.setChecked(false);
                    return;

                }
                if (abinding.presenttextto.getText().toString().equals("")){
                    Toast.makeText(PersonalInformationActivity.this, "please fill present address and the dates", Toast.LENGTH_SHORT).show();
                    abinding.issame.setChecked(false);
                    return;

                }
                else{
                    if (abinding.issame.isChecked()==true){
                        abinding.personalpermanentaddress.setText(abinding.personalpresentaddress.getText().toString());
                        abinding.permanentaddressfromtext.setText(abinding.presenttextfrom.getText().toString());
                        Permanent_Stay_From = Present_Stay_From;
                        abinding.permanentaddresstotext.setText(abinding.presenttextto.getText().toString());
                        Permanent_Stay_To = Present_Stay_To;
                    }else{
                        abinding.personalpermanentaddress.setText("");
                        abinding.permanentaddressfromtext.setText("");
                        abinding.permanentaddresstotext.setText("");
                        abinding.issame.setChecked(false);
                    }
                }

            }
        });

        abinding.personalInformationdateofbirth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final Calendar c = Calendar.getInstance();
                //c.add(Calendar.YEAR,-18);
                mYear = c.get(Calendar.YEAR);
                mMonth = c.get(Calendar.MONTH);
                mDay = c.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog=new DatePickerDialog(PersonalInformationActivity.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
//

                        int Month=month+1;
                        if (Month==1){
                            monthString="Jan";
                        }else if (Month==2){
                            monthString="Feb";
                        }else if (Month==3){
                            monthString="Mar";
                        }else if (Month==4){
                            monthString="Apr";
                        }else if (Month==5){
                            monthString="May";
                        }else if (Month==6){
                            monthString="Jun";
                        }else if (Month==7){
                            monthString="Jul";
                        }else if (Month==8){
                            monthString="Aug";
                        }else if (Month==9){
                            monthString="Sep";
                        }else if (Month==10){
                            monthString="Oct";
                        }else if (Month==11){
                            monthString="Nov";
                        }else if (Month==12){
                            monthString="Dec";
                        }
                        abinding.personaltextdateofbirth.setText(dayOfMonth + " " +monthString + " " + year);
                        //abinding.personaltextdateofbirth.setText(dayOfMonth + " " + monthname + " " + year);

                    }
                },mYear-18,mMonth,mDay);
                c.set(mYear-18,mMonth,mDay);
                long value=c.getTimeInMillis();
                datePickerDialog.getDatePicker().setMaxDate(value);
                //datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
                datePickerDialog.show();
            }
        });
        abinding.presentaddressfrom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//
                final Calendar c = Calendar.getInstance();
                mYear = c.get(Calendar.YEAR);
                mMonth = c.get(Calendar.MONTH);
                mDay = c.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog=new DatePickerDialog(PersonalInformationActivity.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                            //abinding.presenttextfrom.setText(dayOfMonth+"-"+(month+1)+"-"+year);
                        int Month=month+1;
                        if (Month==1){
                            monthString="Jan";
                        }else if (Month==2){
                            monthString="Feb";
                        }else if (Month==3){
                            monthString="Mar";
                        }else if (Month==4){
                            monthString="Apr";
                        }else if (Month==5){
                            monthString="May";
                        }else if (Month==6){
                            monthString="Jun";
                        }else if (Month==7){
                            monthString="Jul";
                        }else if (Month==8){
                            monthString="Aug";
                        }else if (Month==9){
                            monthString="Sep";
                        }else if (Month==10){
                            monthString="Oct";
                        }else if (Month==11){
                            monthString="Nov";
                        }else if (Month==12){
                            monthString="Dec";
                        }
                        presenttextfrom=(month+1)+"/"+year;
                        abinding.presenttextfrom.setText(dayOfMonth + " " + monthString + " " + year);

                        Present_Stay_From = dayOfMonth + " " + monthString + " " + year;


                    }
                },mYear,mMonth,mDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
                datePickerDialog.show();

            }
        });
        abinding.presentaddressto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                final Calendar today = Calendar.getInstance();
//                MonthPickerDialog.Builder builder=new MonthPickerDialog.Builder(MainActivity.this, new MonthPickerDialog.OnDateSetListener() {
//                    @Override
//                    public void onDateSet(int selectedMonth, int selectedYear) {
//                        abinding.presenttextto.setText((selectedMonth+1)+"-"+selectedYear);
//                    }
//                },today.get(Calendar.YEAR),today.get(Calendar.MONTH));
//                builder.setActivatedMonth(Calendar.JULY)
//                        .setMinYear(1970)
//                        .setActivatedYear(2021)
//                        .setMaxYear(2030)
//                        .setMinMonth(Calendar.FEBRUARY)
//                        .setTitle("Select trading month")
//                        .setMonthRange(Calendar.JANUARY, Calendar.DECEMBER).build().show();
                final Calendar c = Calendar.getInstance();
                mYear = c.get(Calendar.YEAR);
                mMonth = c.get(Calendar.MONTH);
                mDay = c.get(Calendar.DAY_OF_MONTH);
                if (abinding.presenttextfrom.getText().toString().equals("")){
                    Toast.makeText(PersonalInformationActivity.this, "please select the from date", Toast.LENGTH_SHORT).show();
                }else{
                    DatePickerDialog datePickerDialog=new DatePickerDialog(PersonalInformationActivity.this, new DatePickerDialog.OnDateSetListener() {
                        @Override
                        public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                            int Month=month+1;
                            if (Month==1){
                                monthString="Jan";
                            }else if (Month==2){
                                monthString="Feb";
                            }else if (Month==3){
                                monthString="Mar";
                            }else if (Month==4){
                                monthString="Apr";
                            }else if (Month==5){
                                monthString="May";
                            }else if (Month==6){
                                monthString="Jun";
                            }else if (Month==7){
                                monthString="Jul";
                            }else if (Month==8){
                                monthString="Aug";
                            }else if (Month==9){
                                monthString="Sep";
                            }else if (Month==10){
                                monthString="Oct";
                            }else if (Month==11){
                                monthString="Nov";
                            }else if (Month==12){
                                monthString="Dec";
                            }



                            abinding.presenttextto.setText(dayOfMonth + " " + monthString+ " " + year);
                            presenttextto=(month+1)+"/"+year;
                            Present_Stay_To = dayOfMonth + " " + monthString+ " " + year;

                            SimpleDateFormat sdf = new SimpleDateFormat("d MMM yyy");
                            String currentDate = sdf.format(new Date());
                            Log.e("DATE", currentDate);
                            Date Present_Stay_From_Date = null;
                            try {
                                Present_Stay_From_Date = sdf.parse(Present_Stay_From);
                            } catch (ParseException e) {
                                e.printStackTrace();
                                if (Present_Stay_From.contains("Sep")){
                                    Present_Stay_From = Present_Stay_From.replace(" Sep "," Sept ");
                                    Log.e(TAG, "onDateSet: "+Present_Stay_From);
                                }

                                try {
                                    Present_Stay_From_Date = sdf.parse(Present_Stay_From);
                                } catch (ParseException ex) {
                                    e.printStackTrace();
                                }
                            }

                            SimpleDateFormat df = new SimpleDateFormat("d MMM yyy");
                            Date Present_Stay_To_Date = null;
                            try {
                                Present_Stay_To_Date = df.parse(Present_Stay_To);
                            } catch (Exception e) {
                                e.printStackTrace();
                                if(Present_Stay_To.contains("Sep")){
                                    Present_Stay_To = Present_Stay_To.replace(" Sep "," Sept ");
                                    Log.e(TAG, "onDateSet: "+Present_Stay_To);
                                }

                                try {
                                    Present_Stay_To_Date = df.parse(Present_Stay_To);
                                } catch (Exception ex) {
                                    e.printStackTrace();
                                }
                            }

                            if (Present_Stay_To_Date.getTime() < Present_Stay_From_Date.getTime() || Present_Stay_From_Date.getTime() == Present_Stay_To_Date.getTime()) {
                                shoeDialog("The ‘From’ date must be less than or equal to the ‘To’ date.");
                            } else {

                            }

                        }
                    },mYear,mMonth,mDay);
                    datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
                    datePickerDialog.show();
                }
            }
        });
        abinding.permanentaddressfromimg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                final Calendar today = Calendar.getInstance();
//                MonthPickerDialog.Builder builder=new MonthPickerDialog.Builder(MainActivity.this, new MonthPickerDialog.OnDateSetListener() {
//                    @Override
//                    public void onDateSet(int selectedMonth, int selectedYear) {
//                        abinding.permanentaddressfromtext.setText((selectedMonth+1)+"-"+selectedYear);
//                    }
//                },today.get(Calendar.YEAR),today.get(Calendar.MONTH));
//                builder.setActivatedMonth(Calendar.JULY)
//                        .setMinYear(1970)
//                        .setActivatedYear(2021)
//                        .setMaxYear(2030)
//                        .setMinMonth(Calendar.FEBRUARY)
//                        .setTitle("Select trading month")
//                        .setMonthRange(Calendar.JANUARY, Calendar.DECEMBER).build().show();
                final Calendar c = Calendar.getInstance();
                mYear = c.get(Calendar.YEAR);
                mMonth = c.get(Calendar.MONTH);
                mDay = c.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog=new DatePickerDialog(PersonalInformationActivity.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        int Month=month+1;
                        if (Month==1){
                            monthString="Jan";
                        }else if (Month==2){
                            monthString="Feb";
                        }else if (Month==3){
                            monthString="Mar";
                        }else if (Month==4){
                            monthString="Apr";
                        }else if (Month==5){
                            monthString="May";
                        }else if (Month==6){
                            monthString="Jun";
                        }else if (Month==7){
                            monthString="Jul";
                        }else if (Month==8){
                            monthString="Aug";
                        }else if (Month==9){
                            monthString="Sep";
                        }else if (Month==10){
                            monthString="Oct";
                        }else if (Month==11){
                            monthString="Nov";
                        }else if (Month==12){
                            monthString="Dec";
                        }
                        abinding.permanentaddressfromtext.setText(dayOfMonth + " " + monthString + " " + year);
                        Permanent_Stay_From = dayOfMonth + " " + monthString + " " + year;
                    }
                },mYear,mMonth,mDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
                datePickerDialog.show();


            }
        });
        abinding.permanentaddresstoimg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//
                final Calendar c = Calendar.getInstance();
                mYear = c.get(Calendar.YEAR);
                mMonth = c.get(Calendar.MONTH);
                mDay = c.get(Calendar.DAY_OF_MONTH);
                if (abinding.permanentaddressfromtext.getText().toString().equals("")){
                    Toast.makeText(PersonalInformationActivity.this, "please select the from date", Toast.LENGTH_SHORT).show();
                }else{
                    DatePickerDialog datePickerDialog=new DatePickerDialog(PersonalInformationActivity.this, new DatePickerDialog.OnDateSetListener() {
                        @Override
                        public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                            int Month=month+1;
                            if (Month==1){
                                monthString="Jan";
                            }else if (Month==2){
                                monthString="Feb";
                            }else if (Month==3){
                                monthString="Mar";
                            }else if (Month==4){
                                monthString="Apr";
                            }else if (Month==5){
                                monthString="May";
                            }else if (Month==6){
                                monthString="Jun";
                            }else if (Month==7){
                                monthString="Jul";
                            }else if (Month==8){
                                monthString="Aug";
                            }else if (Month==9){
                                monthString="Sep";
                            }else if (Month==10){
                                monthString="Oct";
                            }else if (Month==11){
                                monthString="Nov";
                            }else if (Month==12){
                                monthString="Dec";
                            }


                            abinding.permanentaddresstotext.setText(dayOfMonth + " " + monthString + " " + year);
                            Permanent_Stay_To = dayOfMonth + " " + monthString+ " " + year;
                            SimpleDateFormat sdf = new SimpleDateFormat("d MMM yyy");
                            Date Permanent_Stay_From_Date = null;
                            try {
                                Permanent_Stay_From_Date = sdf.parse(Permanent_Stay_From);
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }

                            SimpleDateFormat df = new SimpleDateFormat("d MMM yyy");
                            Date Permanent_Stay_To_Date = null;
                            try {
                                Permanent_Stay_To_Date = df.parse(Permanent_Stay_To);
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }

                            if (Permanent_Stay_To_Date.getTime() < Permanent_Stay_From_Date.getTime() || Permanent_Stay_From_Date.getTime() == Permanent_Stay_To_Date.getTime()) {
                                shoeDialog("The ‘From’ date must be less than or equal to the ‘To’ date.");
                            } else {

                            }
                        }
                    },mYear,mMonth,mDay);
                    datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
                    datePickerDialog.show();
                }



            }
        });
    }
    private void successAlert() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(PersonalInformationActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.succes_alert, null);
        dialogBuilder.setView(dialogView);
        LinearLayout llAddMore = (LinearLayout) dialogView.findViewById(R.id.llAddMore);
        TextView tvYes = (TextView) dialogView.findViewById(R.id.tvYes);
        TextView tvNo = (TextView) dialogView.findViewById(R.id.tvNo);
        tvNo.setVisibility(View.GONE);
        LinearLayout llContinue = (LinearLayout) dialogView.findViewById(R.id.llContinue);
        llContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alerDialog1.dismiss();
                if (editFlag==0){
                    Intent intent = new Intent(PersonalInformationActivity.this, EducationalInformation.class);
                    startActivity(intent);
                    finish();
                }else {
                    Intent intent = new Intent(PersonalInformationActivity.this, CandidateDashboardActivity.class);
                    startActivity(intent);
                    finish();
                }
            }
        });


        TextView tvSucces = (TextView) dialogView.findViewById(R.id.tvSucces);
        tvSucces.setText("Your Personal Information has been saved successfully. ");

        llContinue.setVisibility(View.VISIBLE);
        llAddMore.setVisibility(View.GONE);
        TextView tvContinue=(TextView)dialogView.findViewById(R.id.tvContinue);

        tvContinue.setText("OK");


        alerDialog1 = dialogBuilder.create();
        alerDialog1.setCancelable(true);
        Window window = alerDialog1.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alerDialog1.show();
    }

    private void reLoginDialog(){

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        //builder.setMessage(R.string.dialog_message) .setTitle(R.string.dialog_title);

        //Setting message manually and performing action on button click
        builder.setMessage("Are you sure to reset all value?")
                .setCancelable(false)
                .setPositiveButton("ok", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        reset();

                    }
                });

        //Creating dialog box
        AlertDialog alert = builder.create();
        //Setting the title manually
        alert.setTitle("Reset");
        alert.show();
    }


    private void reset() {

        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIF/GetResetCIF?CandidateID="+prefManager.getCandidateId();
        Log.d("residancelist", surl);
        final ProgressDialog progressBar = new ProgressDialog(PersonalInformationActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        Log.d("clint", "1");

        AndroidNetworking.get(Api.sGetResetCIF)
                .addQueryParameter("CandidateID", prefManager.getLoginId())
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.e(TAG, "GET_RESET_CIF: "+response.toString());
                        JSONObject job1 = response;
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            Intent intent=new Intent(PersonalInformationActivity.this, PersonalInformationActivity.class);
                            startActivity(intent);
                            finish();
                        } else {}
                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "GET_RESET_CIF_onError: "+anError);
                        progressBar.dismiss();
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

                                Intent intent=new Intent(PersonalInformationActivity.this, PersonalInformationActivity.class);
                                startActivity(intent);
                                finish();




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
        RequestQueue requestQueue = Volley.newRequestQueue(getApplicationContext());
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));*/

    }

    private void editdata() {
        String url="https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIF/UpdatePersonalDetails";
        final ProgressDialog progressDialog=new ProgressDialog(PersonalInformationActivity.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        AndroidNetworking.upload(Api.sUpdatePersonalDetails)
                .addMultipartParameter("CandidateID", prefManager.getLoginId())
                .addMultipartParameter("FullName", abinding.personalfullname.getText().toString())
                .addMultipartParameter("DateofBirth", abinding.personaltextdateofbirth.getText().toString())
                .addMultipartParameter("FatherName", abinding.personalfathersname.getText().toString())
                .addMultipartParameter("CompanyName", CompanyName)
                .addMultipartParameter("MobileNumber", abinding.personalmob.getText().toString())
                .addMultipartParameter("Email", Email)
                .addMultipartParameter("Gender", gender)
                .addMultipartParameter("MaritalStatus",marriedstatus)
                .addMultipartParameter("PresentAddress",abinding.personalpresentaddress.getText().toString())
                .addMultipartParameter("PresentFrom",abinding.presenttextfrom.getText().toString())
                .addMultipartParameter("PresentTo",abinding.presenttextto.getText().toString())
                .addMultipartParameter("PermanentAddress",abinding.personalpermanentaddress.getText().toString())
                .addMultipartParameter("PermanentFrom",abinding.permanentaddressfromtext.getText().toString())
                .addMultipartParameter("PermanentTo",abinding.permanentaddresstotext.getText().toString())
                .addMultipartParameter("LandlineNumber",abinding.personallandlinenumber.getText().toString())
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setTag("Uploadfirst")
                .setPriority(Priority.HIGH)
                .build()
                .setUploadProgressListener(new UploadProgressListener() {
                    @Override
                    public void onProgress(long bytesUploaded, long totalBytes) {

                    }
                }).getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        progressDialog.dismiss();
                        Log.e(TAG, "UPDATE_PERSONAL_DETAILS: "+response.toString());
                        JSONObject ob = response;
                        String s1 = ob.optString("responseCode");
                        if (s1.equals("1")) {
                            successAlert();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressDialog.dismiss();
                        Log.e(TAG,"UPDATE_PERSONAL_DETAILS_onError: "+anError);
                    }
                });

        /*AndroidNetworking.upload(url)
                .addMultipartParameter("CandidateID", prefManager.getCandidateId())
                .addMultipartParameter("FullName", abinding.personalfullname.getText().toString())
                .addMultipartParameter("DateofBirth", abinding.personaltextdateofbirth.getText().toString())
                .addMultipartParameter("FatherName", abinding.personalfathersname.getText().toString())
                .addMultipartParameter("CompanyName", CompanyName)
                .addMultipartParameter("MobileNumber", abinding.personalmob.getText().toString())
                .addMultipartParameter("Email", Email)
                .addMultipartParameter("Gender", gender)
                .addMultipartParameter("MaritalStatus",marriedstatus)
                .addMultipartParameter("PresentAddress",abinding.personalpresentaddress.getText().toString())
                .addMultipartParameter("PresentFrom",abinding.presenttextfrom.getText().toString())
                .addMultipartParameter("PresentTo",abinding.presenttextto.getText().toString())
                .addMultipartParameter("PermanentAddress",abinding.personalpermanentaddress.getText().toString())
                .addMultipartParameter("PermanentFrom",abinding.permanentaddressfromtext.getText().toString())
                .addMultipartParameter("PermanentTo",abinding.permanentaddresstotext.getText().toString())
                .addMultipartParameter("LandlineNumber",abinding.personallandlinenumber.getText().toString())

                .setTag("Uploadfirst")
                .setPriority(Priority.HIGH)
                .build()
                .setUploadProgressListener(new UploadProgressListener() {
                    @Override
                    public void onProgress(long bytesUploaded, long totalBytes) {

                    }
                }).getAsJSONObject(new JSONObjectRequestListener() {
            @Override
            public void onResponse(JSONObject response) {
                progressDialog.dismiss();
                Log.i("personal_details_url", String.valueOf(response));
                JSONObject ob = response;
                String s1 = ob.optString("responseCode");
                if (s1.equals("1")) {
                    successAlert();
                }

            }

            @Override
            public void onError(ANError anError) {
                progressDialog.dismiss();
                Log.i("onError", String.valueOf(anError));
            }
        });*/
    }

    @Override
    public void onBackPressed() {
        //super.onBackPressed();
    }


    private void educationcheckAvailibity() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/Case/CheckavAilable?ID=" + prefManager.getUserId() + "&Type=2";
        //String surl = Api.sCheckavAilable+"?ID=" + prefManager.getLoginId() + "&Type=2";
        Log.e(TAG, "surl: "+surl);
        final ProgressDialog progressBar = new ProgressDialog(PersonalInformationActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        Log.d("clint", "1");
        String NEW_API = Api.sCheckavAilable+"?ID=" + prefManager.getLoginId() + "&Type=2";
        String token = prefManager.getAccessToken();

        Log.e(TAG, "checkAvailibity: NEW_API: "+NEW_API);
        Log.e(TAG, "checkAvailibity: token: "+token);

        AndroidNetworking.get(NEW_API)
                .addHeaders("Authorization", "Bearer "+token)
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.e(TAG, "CHECK_AVAILABLE_EDUCATION: " + response.toString(4));
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                        employercheckAvailibity();
                        progressBar.dismiss();
                        JSONObject job1 = response;
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            abinding.llEducation.setVisibility(View.VISIBLE);
                            abinding.llEditEducation.setVisibility(View.VISIBLE);

                        } else {
                            abinding.llEducation.setVisibility(View.GONE);
                            abinding.llEditEducation.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "CHECK_AVAILABLE_EDUCATION_onError: "+anError);
                        progressBar.dismiss();
                    }
                });





    }

    private void employercheckAvailibity() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/Case/CheckavAilable?ID=" + prefManager.getUserId() + "&Type=2";
        //String surl = Api.sCheckavAilable+"?ID=" + prefManager.getLoginId() + "&Type=2";
        Log.e(TAG, "surl: "+surl);
        final ProgressDialog progressBar = new ProgressDialog(PersonalInformationActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        Log.d("clint", "1");
        String NEW_API = Api.sCheckavAilable+"?ID=" + prefManager.getLoginId() + "&Type=3";
        String token = prefManager.getAccessToken();

        Log.e(TAG, "checkAvailibity: NEW_API: "+NEW_API);
        Log.e(TAG, "checkAvailibity: token: "+token);

        AndroidNetworking.get(NEW_API)
                .addHeaders("Authorization", "Bearer "+token)
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.e(TAG, "CHECK_AVAILABLE_EDUCATION: " + response.toString(4));
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                        referncecheckAvailibity();
                        progressBar.dismiss();
                        JSONObject job1 = response;
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            abinding.lLEmployer.setVisibility(View.VISIBLE);
                            abinding.lLEditEmployer.setVisibility(View.VISIBLE);

                        } else {
                            abinding.lLEmployer.setVisibility(View.GONE);
                            abinding.lLEditEmployer.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "CHECK_AVAILABLE_EDUCATION_onError: "+anError);
                        progressBar.dismiss();
                    }
                });





    }

    private void referncecheckAvailibity() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/Case/CheckavAilable?ID=" + prefManager.getUserId() + "&Type=2";
        //String surl = Api.sCheckavAilable+"?ID=" + prefManager.getLoginId() + "&Type=2";
        Log.e(TAG, "surl: "+surl);
        final ProgressDialog progressBar = new ProgressDialog(PersonalInformationActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        Log.d("clint", "1");
        String NEW_API = Api.sCheckavAilable+"?ID=" + prefManager.getLoginId() + "&Type=4";
        String token = prefManager.getAccessToken();

        Log.e(TAG, "checkAvailibity: NEW_API: "+NEW_API);
        Log.e(TAG, "checkAvailibity: token: "+token);

        AndroidNetworking.get(NEW_API)
                .addHeaders("Authorization", "Bearer "+token)
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.e(TAG, "CHECK_AVAILABLE_EDUCATION: " + response.toString(4));
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                        progressBar.dismiss();
                        JSONObject job1 = response;
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            abinding.llRefernce.setVisibility(View.VISIBLE);
                            abinding.llEditRefernce.setVisibility(View.VISIBLE);

                        } else {
                            abinding.llRefernce.setVisibility(View.GONE);
                            abinding.llEditRefernce.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "CHECK_AVAILABLE_EDUCATION_onError: "+anError);
                        progressBar.dismiss();
                    }
                });





    }


    public class MyCountDownTimer extends CountDownTimer {

        public MyCountDownTimer(long millisInFuture, long countDownInterval) {
            super(millisInFuture, countDownInterval);
        }

        @Override
        public void onTick(long millisUntilFinished) {

            int progress = (int) (millisUntilFinished/1000);

            abinding.progressBar.setProgress(abinding.progressBar.getMax()-progress);
        }

        @Override
        public void onFinish() {
            abinding.llStep.setVisibility(View.GONE);
            abinding.llData.setVisibility(View.VISIBLE);
            if (AppData.editflag==0){
                candidate_details();
            }

        }
    }
    private void shoeDialog(String message) {
        android.app.AlertDialog.Builder dialogBuilder = new android.app.AlertDialog.Builder(PersonalInformationActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.credential_dialog, null);
        dialogBuilder.setView(dialogView);
        TextView tvResponse = (TextView) dialogView.findViewById(R.id.tvResponse);
        tvResponse.setText(message);
        Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alertDialog.dismiss();
                abinding.presenttextto.setText("");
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