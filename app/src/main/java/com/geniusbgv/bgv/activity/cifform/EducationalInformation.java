package com.geniusbgv.bgv.activity.cifform;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.androidnetworking.interfaces.UploadProgressListener;
/*import com.developer.filepicker.controller.DialogSelectionListener;
import com.developer.filepicker.model.DialogConfigs;
import com.developer.filepicker.model.DialogProperties;
import com.developer.filepicker.view.FilePickerDialog;*/
import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.RoomDatabase.AppDatabase;
import com.geniusbgv.bgv.activity.CandidateDashboardActivity;
import com.geniusbgv.bgv.adapter.EducationCustomAdapter;
import com.geniusbgv.bgv.databinding.ActivityEducationalInformationBinding;
import com.geniusbgv.bgv.model.CIF_Option_Model;
import com.geniusbgv.bgv.model.EducationModel;
import com.geniusbgv.bgv.utility.Api;
import com.geniusbgv.bgv.utility.AppData;
import com.geniusbgv.bgv.utility.FileToBase64Converter;
import com.geniusbgv.bgv.utility.FindDocumentInformation;
import com.geniusbgv.bgv.utility.PrefManager;
import com.geniusbgv.bgv.utility.RealPathUtil;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;

import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class EducationalInformation extends AppCompatActivity /*implements RecyclerItemClickListener.OnItemClickListener */{
    private static final String TAG = "EducationalInformation";
    ActivityEducationalInformationBinding binding;
    ArrayList<String> melist;
    ArrayAdapter ae,yearListAdapter;
    Context ec;
    RecyclerView mEducationRecyclerview;
    String[] exam_name = {"please select", "10th", "10+2", "Graduation", "Masters", "Others"};
    String item;
    JSONArray jsonArray = new JSONArray();
    JSONObject educationObject = new JSONObject();
    AlertDialog alerDialog1;
    PrefManager prefManager;
    String ext, ext1, ext2;
    String marksheet, certificate, marksheet_extn="", certificate_extn="";
    String userChoosenTask, userChoosenTask1;
    ArrayList<EducationModel>itemList=new ArrayList<>();
    int editFlag=0;
    EducationCustomAdapter educationAdapter;
    String is10thSelected="",is10Plus2Selected="", isMaster="", isGraduation="";
    int MARKSHEET_PDF_SELECTION = 100, CERTIFICATE_PDF_SELECTION = 101;
    private final static int INTERVAL = 3200;
    MyCountDownTimer myCountDownTimer;
    ArrayList<String> yearList;
    private Call downloadCall1,downloadCall2;
    String IMAGE_BASE_URL="https://www.products.geniusconsultant.com/GENBGC/BGC_UL_FILE/";
    String cur_marksheet="",cur_certificate="";
    String callFrom="";
    int MarksheetFileFlag=0,CertificateFileFlag=0;
    AppDatabase appDatabase;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_educational_information);
        initializer();

        onClick();
    }

    private void initializer() {
        appDatabase = AppDatabase.getDatabaseInstance(this);
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("from")){
            callFrom = getIntent().getStringExtra("from");
        } else {
            callFrom = "";
        }
        Log.e(TAG, "initializer: "+callFrom);
        prefManager = new PrefManager(EducationalInformation.this);
        melist = new ArrayList(Arrays.asList(exam_name));
        ae = new ArrayAdapter(this, android.R.layout.simple_spinner_item, melist);
        ae.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        yearList = getYearList();
        yearListAdapter = new ArrayAdapter(this, android.R.layout.simple_spinner_item, yearList);
        yearListAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spPassingYear.setAdapter(yearListAdapter);
        //Setting the ArrayAdapter data on the Spinner
        binding.educationExamNameSpinner.setAdapter(ae);
        mEducationRecyclerview = findViewById(R.id.education_recycler);

        myCountDownTimer = new MyCountDownTimer(10000, 1000);
        myCountDownTimer.start();

        RecyclerView.LayoutManager lm = new LinearLayoutManager(this);
        mEducationRecyclerview.setLayoutManager(lm);
        //mEducationRecyclerview.addOnItemTouchListener(new RecyclerItemClickListener(EducationalInformation.this, EducationalInformation.this));
        if (AppData.editflag==1){
            binding.llStep.setVisibility(View.GONE);
            binding.llStepProgress.setVisibility(View.GONE);
            binding.llStepEdit.setVisibility(View.VISIBLE);
            checkAvailibity();

        }else {

        }

    }

    private void onClick() {
        binding.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
        binding.imgHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(EducationalInformation.this, CandidateDashboardActivity.class);
                startActivity(intent);
                finish();
            }
        });
        binding.tvReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reLoginDialog();
            }
        });

        binding.imgMarksheet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectImageForMarksheet();
            }
        });

        binding.imgCertificate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectImageForCertficate();
            }
        });

        binding.educationPartSubmitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                appDatabase.CIFDao().insert(new CIF_Option_Model(3,"Edit Education Information"));
                if (item.equals("please select")) {
                    Toast.makeText(EducationalInformation.this, "Please select an exam name", Toast.LENGTH_SHORT).show();
                } else if (binding.educationUniversityName.getText().toString().equals("") || binding.educationPassinGyear.getText().toString().equals("")  || binding.educationMarksObtained.getText().toString().equals("")) {
                    Toast.makeText(EducationalInformation.this, "Please fill the education details", Toast.LENGTH_SHORT).show();
                } else if (Integer.parseInt(binding.educationMarksObtained.getText().toString()) > 100){
                    Toast.makeText(EducationalInformation.this, "Marks obtained should not be greater than 100", Toast.LENGTH_SHORT).show();
                } else if (binding.educationPassinGyear.getText().toString().equals("Select")){
                    Toast.makeText(EducationalInformation.this, "Please fill the education details", Toast.LENGTH_SHORT).show();
                //}else if (TextUtils.isEmpty(userChoosenTask)) {
                }else if (MarksheetFileFlag == 0) {
                    Toast.makeText(EducationalInformation.this, "Please Upload Marksheet", Toast.LENGTH_SHORT).show();
                //} else if (TextUtils.isEmpty(userChoosenTask1)) {
                } else if (CertificateFileFlag == 0) {
                    Toast.makeText(EducationalInformation.this, "Please Upload Certificate", Toast.LENGTH_SHORT).show();
                } else {
                    if (editFlag==0) {
                        educationSubmit();
                    } else {
                        educationEdit();
                    }
                }
            }
        });
        binding.educationExamNameSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                item = parent.getItemAtPosition(position).toString();
               /* if (position > 0){
                    if(is10thSelected.equalsIgnoreCase(parent.getItemAtPosition(position).toString())
                            || is10Plus2Selected.equalsIgnoreCase(parent.getItemAtPosition(position).toString())
                            || isGraduation.equalsIgnoreCase(parent.getItemAtPosition(position).toString())
                            || isMaster.equalsIgnoreCase(parent.getItemAtPosition(position).toString())
                    ){
                        Toast.makeText(EducationalInformation.this, "You have already add "+parent.getItemAtPosition(position).toString()+" details", Toast.LENGTH_SHORT).show();
                        binding.educationExamNameSpinner.setSelection(0);
                    } else {

                    }
                }*/
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });


        binding.educationsubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (itemList.size() > 0) {
                    successAlert();
                } else {
                    Toast.makeText(EducationalInformation.this, "Please Add Your Education Information", Toast.LENGTH_LONG).show();
                }
            }
        });

        binding.educationPassinGyear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.spPassingYear.performClick();
            }
        });

        binding.spPassingYear.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                binding.educationPassinGyear.setText(String.valueOf(yearList.get(i)));
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

    private void educationSubmit() {
        final ProgressDialog progressDialog = new ProgressDialog(EducationalInformation.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();


        AndroidNetworking.upload(Api.sEducationalInfo)
                .addMultipartParameter("CandidateID", prefManager.getLoginId())
                .addMultipartParameter("ExamPassed", item)
                .addMultipartParameter("BoardName", binding.educationUniversityName.getText().toString())
                .addMultipartParameter("YearFrom", "")
                .addMultipartParameter("YearTo", binding.educationPassinGyear.getText().toString())
                .addMultipartParameter("MarksObtained", binding.educationMarksObtained.getText().toString())
                .addMultipartParameter("MarkSheet", marksheet_extn)
                .addMultipartParameter("Certificate", certificate_extn)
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
                        Log.i("Family_details_url", String.valueOf(response));
                        JSONObject ob = response;
                        String responseText = response.optString("responseText");
                        String s1 = ob.optString("responseCode");
                        if (s1.equals("1")) {
                            MarksheetFileFlag = 0;
                            CertificateFileFlag = 0;
                            JSONObject jsonObject = new JSONObject();

                            try {
                                jsonObject.put("ExamPassed", item);
                                jsonObject.put("BoardName", binding.educationUniversityName.getText().toString());
                                jsonObject.put("YearFrom", "");
                                jsonObject.put("YearTo", binding.educationPassinGyear.getText().toString());
                                jsonObject.put("MarksObtained", binding.educationMarksObtained.getText().toString());
                                jsonArray.put(jsonObject);
                                educationObject.put("EducationList", jsonArray);
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }

                            for (int i=0;i<jsonArray.length();i++){
                                JSONObject object=jsonArray.optJSONObject(i);
                                String ExamPassed=object.optString("ExamPassed");
                                String BoardName=object.optString("BoardName");
                                String YearTo=object.optString("YearTo");
                                String MarksObtained=object.optString("MarksObtained");
                                EducationModel educationModel=new EducationModel();
                                educationModel.setEduName(ExamPassed);
                                educationModel.setBoardName(BoardName);
                                educationModel.setYear(YearTo);
                                educationModel.setMarksObtained(MarksObtained);
                                itemList.add(educationModel);
                            }


                            if (jsonArray.length() > 0) {
                                binding.llAdded.setVisibility(View.VISIBLE);
                                /*educationAdapter=new EducationCustomAdapter(itemList, EducationalInformation.this);
                                mEducationRecyclerview.setAdapter(educationAdapter);*/
                                setUpAdapter();
                                ae.remove(item);
                                ae.notifyDataSetChanged();
                                binding.educationExamNameSpinner.setSelection(0);
                                binding.educationUniversityName.setText("");
                                binding.educationPassinGyear.setText("");
                                binding.educationMarksObtained.setText("");
                                marksheet.equals("");
                                marksheet_extn.equals("");
                                binding.imgMarksheetPic.setImageResource(R.drawable.blankimage);
                                certificate.equals("");
                                certificate_extn.equals("");
                                binding.imgCertificatePic.setImageResource(R.drawable.blankimage);
                            }
                            candidate_Education_details();
                        } else {
                            Toast.makeText(EducationalInformation.this, responseText, Toast.LENGTH_SHORT).show();
                        }

                    }

                    @Override
                    public void onError(ANError anError) {
                        progressDialog.dismiss();
                        Log.i("onError", String.valueOf(anError));
                    }
                });












        /*AndroidNetworking.upload("https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIF/EducationalInfo")
                .addMultipartParameter("CandidateID", prefManager.getCandidateId())
                .addMultipartParameter("ExamPassed", item)
                .addMultipartParameter("BoardName", binding.educationUniversityName.getText().toString())
                .addMultipartParameter("YearFrom", "")
                .addMultipartParameter("YearTo", binding.educationPassinGyear.getText().toString())
                .addMultipartParameter("MarksObtained", binding.educationMarksObtained.getText().toString())
                .addMultipartParameter("MarkSheet", marksheet_extn)
                .addMultipartParameter("Certificate", certificate_extn)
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
                Log.i("Family_details_url", String.valueOf(response));
                JSONObject ob = response;
                String s1 = ob.optString("responseCode");
                if (s1.equals("1")) {

                    JSONObject jsonObject = new JSONObject();


                    try {
                        jsonObject.put("ExamPassed", item);
                        jsonObject.put("BoardName", binding.educationUniversityName.getText().toString());
                        jsonObject.put("YearFrom", "");
                        jsonObject.put("YearTo", binding.educationPassinGyear.getText().toString());
                        jsonObject.put("MarksObtained", binding.educationMarksObtained.getText().toString());
                        jsonArray.put(jsonObject);
                        educationObject.put("EducationList", jsonArray);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                    for (int i=0;i<jsonArray.length();i++){
                        JSONObject object=jsonArray.optJSONObject(i);
                        String ExamPassed=object.optString("ExamPassed");
                        String BoardName=object.optString("BoardName");
                        String YearTo=object.optString("YearTo");
                        String MarksObtained=object.optString("MarksObtained");
                        EducationModel educationModel=new EducationModel();
                        educationModel.setEduName(ExamPassed);
                        educationModel.setBoardName(BoardName);
                        educationModel.setYear(YearTo);
                        educationModel.setMarksObtained(MarksObtained);
                        itemList.add(educationModel);
                    }


                    if (jsonArray.length() > 0) {
                       binding.llAdded.setVisibility(View.VISIBLE);
                       educationAdapter=new EducationCustomAdapter(itemList, EducationalInformation.this);

                        mEducationRecyclerview.setAdapter(educationAdapter);
                        ae.remove(item);
                        ae.notifyDataSetChanged();
                        binding.educationExamNameSpinner.setSelection(0);
                        binding.educationUniversityName.setText("");
                        binding.educationPassinGyear.setText("");
                        binding.educationMarksObtained.setText("");
                        marksheet.equals("");
                        marksheet_extn.equals("");
                        binding.imgMarksheetPic.setImageResource(R.drawable.blankimage);
                        certificate.equals("");
                        certificate_extn.equals("");
                        binding.imgCertificatePic.setImageResource(R.drawable.blankimage);
                    }

                }

            }

            @Override
            public void onError(ANError anError) {
                progressDialog.dismiss();
                Log.i("onError", String.valueOf(anError));
            }
        });*/
    }


    private void successAlert() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(EducationalInformation.this, R.style.CustomDialogNew);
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
                if (callFrom.equals("popup")){
                    Intent intent = new Intent(EducationalInformation.this, CandidateDashboardActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    if (editFlag==0) {
                        Intent intent = new Intent(EducationalInformation.this, EmploymentHistoryActivity.class);
                        startActivity(intent);
                        finish();
                    }else {
                        Intent intent = new Intent(EducationalInformation.this, CandidateDashboardActivity.class);
                        startActivity(intent);
                        finish();
                    }
                }
            }
        });


        TextView tvSucces = (TextView) dialogView.findViewById(R.id.tvSucces);
        tvSucces.setText("Your Education Details has been saved successfully. ");


        llContinue.setVisibility(View.VISIBLE);
        llAddMore.setVisibility(View.GONE);
        TextView tvContinue = (TextView) dialogView.findViewById(R.id.tvContinue);
        tvContinue.setText("OK");


        alerDialog1 = dialogBuilder.create();
        alerDialog1.setCancelable(true);
        Window window = alerDialog1.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alerDialog1.show();
    }

    private void reLoginDialog() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        //builder.setMessage(R.string.dialog_message).setTitle(R.string.dialog_title);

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
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIF/GetResetCIF?CandidateID=" + prefManager.getCandidateId();
        Log.d("residancelist", surl);
        final ProgressDialog progressBar = new ProgressDialog(EducationalInformation.this);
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
                        progressBar.dismiss();
                        JSONObject job1 = response;
                        //Log.e("response12", "@@@@@@" + job1);
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            Intent intent = new Intent(EducationalInformation.this, PersonalInformationActivity.class);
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

                                Intent intent = new Intent(EducationalInformation.this, PersonalInformationActivity.class);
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

    private void checkAvailibity() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/Case/CheckavAilable?ID=" + prefManager.getUserId() + "&Type=2";
        //String surl = Api.sCheckavAilable+"?ID=" + prefManager.getLoginId() + "&Type=2";
        Log.e(TAG, "surl: "+surl);
        final ProgressDialog progressBar = new ProgressDialog(EducationalInformation.this);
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
                        progressBar.dismiss();
                        JSONObject job1 = response;
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            candidate_Education_details();
                            employercheckAvailibity();
                        } else {
                            Intent intent = new Intent(EducationalInformation.this, EmploymentHistoryActivity.class);
                            startActivity(intent);
                            finish();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "CHECK_AVAILABLE_EDUCATION_onError: "+anError);
                        progressBar.dismiss();
                    }
                });




      /*  StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("responseLogin", response);
                        progressBar.dismiss();

                        try {
                            JSONObject job1 = new JSONObject(response);
                            Log.e(TAG, "OLD_API: " + job1);
                            String responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {
                                candidate_Education_details();
                            } else {
                                Intent intent = new Intent(EducationalInformation.this, EmploymentHistoryActivity.class);
                                startActivity(intent);
                                finish();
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

    private void selectImageForMarksheet() {
        final CharSequence[] items = {"Take Photo", "Choose from Library", "PDF",
                "Cancel"};
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(EducationalInformation.this);
        builder.setTitle("Add Photo!");
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int item) {
                boolean result = FamilyMemberDetailsActivity.Utility.checkPermission(EducationalInformation.this);
                if (items[item].equals("Take Photo")) {
                    userChoosenTask = "Take Photo";

                        cameraIntent();
                } else if (items[item].equals("Choose from Library")) {
                    userChoosenTask = "Choose from Library";

                        galleryIntent();
                } else if (items[item].equals("PDF")) {
                    userChoosenTask = "pdf";

                    Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                    intent.setType("application/pdf");  // Set MIME type to PDF
                    intent.addCategory(Intent.CATEGORY_OPENABLE);  // Only allow openable files
                    startActivityForResult(intent, MARKSHEET_PDF_SELECTION);

                        //PDFPickerdialog();
                    //filetaker();
                } else if (items[item].equals("Cancel")) {
                    dialog.dismiss();
                }
            }
        });
        builder.show();
    }


    private void selectImageForCertficate() {
        final CharSequence[] items = {"Take Photo", "Choose from Library", "PDF",
                "Cancel"};
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(EducationalInformation.this);
        builder.setTitle("Add Photo!");
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int item) {
                boolean result = FamilyMemberDetailsActivity.Utility.checkPermission(EducationalInformation.this);
                if (items[item].equals("Take Photo")) {
                    userChoosenTask1 = "Take Photo";

                        cameraIntent1();
                } else if (items[item].equals("Choose from Library")) {
                    userChoosenTask1 = "Choose from Library";

                        galleryIntent1();
                } else if (items[item].equals("PDF")) {
                    userChoosenTask1 = "pdf";

                    Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                    intent.setType("application/pdf");  // Set MIME type to PDF
                    intent.addCategory(Intent.CATEGORY_OPENABLE);  // Only allow openable files
                    startActivityForResult(intent, CERTIFICATE_PDF_SELECTION);

                        //PDF1Pickerdialog();
                    //filetaker1();
                } else if (items[item].equals("Cancel")) {
                    dialog.dismiss();
                }
            }
        });
        builder.show();
    }

    private void cameraIntent() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, 0);
    }

    private void cameraIntent1() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, 3);
    }

    private void galleryIntent() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);//
        startActivityForResult(Intent.createChooser(intent, "Select File"), 1);
    }

    private void galleryIntent1() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);//
        startActivityForResult(Intent.createChooser(intent, "Select File"), 2);
    }

   /* private void PDFPickerdialog() {
        DialogProperties properties = new DialogProperties();
        properties.selection_mode = DialogConfigs.SINGLE_MODE;
        properties.selection_type = DialogConfigs.FILE_SELECT;
        properties.root = new File(DialogConfigs.DEFAULT_DIR);
        properties.error_dir = new File(DialogConfigs.DEFAULT_DIR);
        properties.offset = new File(DialogConfigs.DEFAULT_DIR);
        properties.extensions = new String[]{"pdf", "PDF"};

        final FilePickerDialog dialog = new FilePickerDialog(this, properties);
        dialog.setTitle("Select a File");
        dialog.setDialogSelectionListener(new DialogSelectionListener() {
            @Override
            public void onSelectedFilePaths(String[] files) {
                //files is the array of the paths of files selected by the Application User.
                dialog.dismiss();
                if (files.length > 0) {

                    File file = new File(files[0]);
                    String filepath = file.getPath();
                    ext = filepath.substring(filepath.lastIndexOf("."));
                    Log.d("extension", ext);
                    Log.d("plepath", filepath);
                    int size = (int) file.length();
                    byte[] bytes = new byte[size];
                    try {
                        BufferedInputStream buf = new BufferedInputStream(new FileInputStream(file));
                        buf.read(bytes, 0, bytes.length);
                        buf.close();
                    } catch (FileNotFoundException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    } catch (IOException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }

                    marksheet = Base64.encodeToString(bytes, Base64.DEFAULT);
                    marksheet_extn = marksheet + "_" + ext + "_" + "Marksheet";
                    binding.imgMarksheetPic.setImageResource(R.drawable.pdf);

                }
            }
        });
        dialog.show();
    }*/

    /*private void PDF1Pickerdialog() {
        DialogProperties properties = new DialogProperties();
        properties.selection_mode = DialogConfigs.SINGLE_MODE;
        properties.selection_type = DialogConfigs.FILE_SELECT;
        properties.root = new File(DialogConfigs.DEFAULT_DIR);
        properties.error_dir = new File(DialogConfigs.DEFAULT_DIR);
        properties.offset = new File(DialogConfigs.DEFAULT_DIR);
        properties.extensions = new String[]{"pdf", "PDF"};

        final FilePickerDialog dialog = new FilePickerDialog(this, properties);
        dialog.setTitle("Select a File");
        dialog.setDialogSelectionListener(new DialogSelectionListener() {
            @Override
            public void onSelectedFilePaths(String[] files) {
                //files is the array of the paths of files selected by the Application User.
                dialog.dismiss();
                if (files.length > 0) {

                    File file = new File(files[0]);
                    String filepath = file.getPath();
                    ext1 = filepath.substring(filepath.lastIndexOf("."));
                    Log.d("extension", ext1);
                    Log.d("plepath", filepath);
                    int size = (int) file.length();
                    byte[] bytes = new byte[size];
                    try {
                        BufferedInputStream buf = new BufferedInputStream(new FileInputStream(file));
                        buf.read(bytes, 0, bytes.length);
                        buf.close();
                    } catch (FileNotFoundException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    } catch (IOException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }

                    certificate = Base64.encodeToString(bytes, Base64.DEFAULT);
                    certificate_extn = certificate + "_" + ext1 + "_" + "Certificate";
                    binding.imgCertificatePic.setImageResource(R.drawable.pdf);

                }
            }
        });
        dialog.show();
    }*/

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
//        bitmap = (Bitmap) data.getExtras().get("data");
//        activityDetailsOfMyFamilyMemberBinding.imgCapture.setImageBitmap(bitmap);
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == 1) {
                onSelectFromGalleryResult(data);
                converttobase64gallary(data);
            } else if (requestCode == 0) {
                onCaptureImageResult(data);
                converttobase64img(data);
            } else if (requestCode == 2) {
                onSelectFromGalleryResult1(data);
                converttobase64gallary1(data);
            } else if (requestCode == 3) {
                onCaptureImageResult1(data);
                converttobase64img1(data);
            } else if (requestCode == MARKSHEET_PDF_SELECTION){
                try {
                    onCaptureMarksheet_PDF(data);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            } else if (requestCode == CERTIFICATE_PDF_SELECTION) {
                try {
                    onCaptureCertificate_PDF(data);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void onCaptureMarksheet_PDF(Intent data) throws IOException {
        Uri fileUri = data.getData();
        String realPath = RealPathUtil.getRealPath(EducationalInformation.this, fileUri);
        marksheet = FileToBase64Converter.convertToBase64(FileToBase64Converter.convertInputStreamToFile(
                EducationalInformation.this,
                fileUri,
                FindDocumentInformation.FileNameFromURL(realPath))).replaceAll("\n", "");
        ext = realPath.substring(realPath.lastIndexOf("."));
        marksheet_extn = marksheet + "_" + ext + "_" + "Marksheet";
        Log.e(TAG, "onCaptureMarksheet_PDF: "+marksheet_extn);
        binding.imgMarksheetPic.setImageResource(R.drawable.pdf);
        MarksheetFileFlag = 1;
    }

    private void onCaptureCertificate_PDF(Intent data) throws IOException {
        Uri fileUri = data.getData();
        String realPath = RealPathUtil.getRealPath(EducationalInformation.this, fileUri);
        certificate = FileToBase64Converter.convertToBase64(FileToBase64Converter.convertInputStreamToFile(
                EducationalInformation.this,
                fileUri,
                FindDocumentInformation.FileNameFromURL(realPath))).replaceAll("\n", "");
        ext1 = realPath.substring(realPath.lastIndexOf("."));
        certificate_extn = certificate + "_" + ext1 + "_" + "Certificate";
        Log.e(TAG, "onCaptureCertificate_PDF: "+certificate_extn);
        binding.imgCertificatePic.setImageResource(R.drawable.pdf);
        CertificateFileFlag = 1;
    }

    @SuppressWarnings("deprecation")
    private void onSelectFromGalleryResult(Intent data) {
        Bitmap bm = null;
        if (data != null) {
            try {
                bm = MediaStore.Images.Media.getBitmap(getApplicationContext().getContentResolver(), data.getData());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        bm.compress(Bitmap.CompressFormat.JPEG, 90, bytes);
        File destination = new File(Environment.getExternalStorageDirectory(),
                System.currentTimeMillis() + ".jpg");
        String filepath = destination.getPath();
        ext = filepath.substring(filepath.lastIndexOf("."));
        Log.d("extension", ext);
        binding.imgMarksheetPic.setImageBitmap(bm);
        MarksheetFileFlag = 1;

        //activityDetailsOfMyFamilyMemberBinding.pdfPic1.setText("");
    }

    private void onCaptureImageResult(Intent data) {
        Bitmap thumbnail = (Bitmap) data.getExtras().get("data");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        thumbnail.compress(Bitmap.CompressFormat.JPEG, 90, bytes);
        File destination = new File(Environment.getExternalStorageDirectory(),
                System.currentTimeMillis() + ".jpg");
        String filepath = destination.getPath();
        ext = filepath.substring(filepath.lastIndexOf("."));
        Log.d("extension", ext);
        FileOutputStream fo;
        try {
            destination.createNewFile();
            fo = new FileOutputStream(destination);
            fo.write(bytes.toByteArray());
            fo.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        binding.imgMarksheetPic.setImageBitmap(thumbnail);
        MarksheetFileFlag = 1;

        //activityDetailsOfMyFamilyMemberBinding.pdfPic1.setText("");
    }

    @SuppressWarnings("deprecation")
    private void onSelectFromGalleryResult1(Intent data) {
        Bitmap bm = null;
        if (data != null) {
            try {
                bm = MediaStore.Images.Media.getBitmap(getApplicationContext().getContentResolver(), data.getData());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        bm.compress(Bitmap.CompressFormat.JPEG, 90, bytes);
        File destination = new File(Environment.getExternalStorageDirectory(),
                System.currentTimeMillis() + ".jpg");
        String filepath = destination.getPath();
        ext1 = filepath.substring(filepath.lastIndexOf("."));
        Log.d("extension", ext1);
        binding.imgCertificatePic.setImageBitmap(bm);
        CertificateFileFlag = 1;
        //activityDetailsOfMyFamilyMemberBinding.pdfPic2.setText("");

    }

    private void onCaptureImageResult1(Intent data) {
        Bitmap thumbnail = (Bitmap) data.getExtras().get("data");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        thumbnail.compress(Bitmap.CompressFormat.JPEG, 90, bytes);
        File destination = new File(Environment.getExternalStorageDirectory(),
                System.currentTimeMillis() + ".jpg");
        String filepath = destination.getPath();
        ext1 = filepath.substring(filepath.lastIndexOf("."));
        Log.d("extension", ext1);
        FileOutputStream fo;
        try {
            destination.createNewFile();
            fo = new FileOutputStream(destination);
            fo.write(bytes.toByteArray());
            fo.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        binding.imgCertificatePic.setImageBitmap(thumbnail);
        CertificateFileFlag = 1;

        //activityDetailsOfMyFamilyMemberBinding.pdfPic2.setText("");
    }

    private void converttobase64gallary(Intent data) {
        Bitmap bm = null;
        if (data != null) {
            try {
                bm = MediaStore.Images.Media.getBitmap(getApplicationContext().getContentResolver(), data.getData());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        bm.compress(Bitmap.CompressFormat.JPEG, 90, bytes);
        byte[] imageBytes = bytes.toByteArray();
        marksheet = Base64.encodeToString(imageBytes, Base64.DEFAULT);

        marksheet_extn = marksheet + "_" + ext + "_" + "Marksheet";


    }

    private void converttobase64gallary1(Intent data) {
        Bitmap bm = null;
        if (data != null) {
            try {
                bm = MediaStore.Images.Media.getBitmap(getApplicationContext().getContentResolver(), data.getData());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        bm.compress(Bitmap.CompressFormat.JPEG, 90, bytes);
        byte[] imageBytes = bytes.toByteArray();
        certificate = Base64.encodeToString(imageBytes, Base64.DEFAULT);
        certificate_extn = certificate + "_" + ext1 + "_" + "Certificate";


    }

    private void converttobase64img(Intent data) {
        Bitmap thumbnail = (Bitmap) data.getExtras().get("data");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        thumbnail.compress(Bitmap.CompressFormat.JPEG, 90, bytes);
        byte[] imageBytes = bytes.toByteArray();
        marksheet = Base64.encodeToString(imageBytes, Base64.DEFAULT);
        marksheet_extn = marksheet + "_" + ext + "_" + "Marksheet";

    }

    private void converttobase64img1(Intent data) {
        Bitmap thumbnail = (Bitmap) data.getExtras().get("data");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        thumbnail.compress(Bitmap.CompressFormat.JPEG, 90, bytes);
        byte[] imageBytes = bytes.toByteArray();
        certificate = Base64.encodeToString(imageBytes, Base64.DEFAULT);
        certificate_extn = certificate + "_" + ext1 + "_" + "Certificate";

    }


    private void candidate_Education_details() {
        String url = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIF/GetEducationalInfo?CandidateID=" + prefManager.getCandidateId();
        final ProgressDialog progressDialog = new ProgressDialog(EducationalInformation.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        Log.e(TAG, "candidate_Education_details: OLD_URL: "+url);

        String NEW_URL = Api.sGetEducationalInfo+"?CandidateID=" + prefManager.getLoginId();
        Log.e(TAG, "NEW_URL: "+NEW_URL);

        String token = prefManager.getAccessToken();
        Log.e(TAG, "token: "+token);

        AndroidNetworking.get(Api.sGetEducationalInfo)
                .addQueryParameter("CandidateID", prefManager.getLoginId())
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.e(TAG,"GET_EDUCATIONAL_INFO: "+response.toString(4));
                            progressDialog.dismiss();
                            JSONObject ob = response;
                            boolean responseStatus = ob.optBoolean("responseStatus");
                            if (responseStatus) {
                                itemList.clear();
                                binding.llAdded.setVisibility(View.VISIBLE);

                                JSONArray responseData = ob.optJSONArray("responseData");
                                for (int i = 0; i < responseData.length(); i++) {
                                    JSONObject object = responseData.optJSONObject(i);
                                    String ExamPassed = object.optString("ExamPassed");
                                    ae.remove(ExamPassed);
                                    String BoardName = object.optString("BoardName");
                                    String YearTo = object.optString("YearTo");
                                    String MarksObtained=object.optString("MarksObtained");
                                    String MarkSheet_URL=object.optString("MarkSheet");
                                    String Certificate_URL=object.optString("Certificate");
                                    EducationModel educationModel = new EducationModel();
                                    educationModel.setEduName(ExamPassed);
                                    educationModel.setBoardName(BoardName);
                                    educationModel.setYear(YearTo);
                                    educationModel.setMarksObtained(MarksObtained);
                                    educationModel.setMarkSheetURL(MarkSheet_URL);
                                    educationModel.setCertificateURL(Certificate_URL);
                                    itemList.add(educationModel);

                                }
                                /*educationAdapter=new EducationCustomAdapter(itemList, EducationalInformation.this);

                                mEducationRecyclerview.setAdapter(educationAdapter);*/
                                setUpAdapter();

                            } else {
                                editFlag = 0;
                            }


                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "GET_EDUCATIONAL_INFO_onError: "+anError);
                        progressDialog.dismiss();
                    }
                });





        /*StringRequest sr = new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Log.i("response", response);
                    progressDialog.dismiss();
                    JSONObject ob = new JSONObject(response);
                    boolean responseStatus = ob.optBoolean("responseStatus");
                    if (responseStatus) {
                        editFlag = 1;
                        binding.llAdded.setVisibility(View.VISIBLE);


                        JSONArray responseData = ob.optJSONArray("responseData");
                        for (int i = 0; i < responseData.length(); i++) {
                            JSONObject object = responseData.optJSONObject(i);
                            String ExamPassed = object.optString("ExamPassed");
                            String BoardName = object.optString("BoardName");
                            String YearTo = object.optString("YearTo");
                            String MarksObtained=object.optString("MarksObtained");
                            EducationModel educationModel = new EducationModel();
                            educationModel.setEduName(ExamPassed);
                            educationModel.setBoardName(BoardName);
                            educationModel.setYear(YearTo);
                            educationModel.setMarksObtained(MarksObtained);
                            itemList.add(educationModel);

                        }
                        educationAdapter=new EducationCustomAdapter(itemList, EducationalInformation.this);

                        mEducationRecyclerview.setAdapter(educationAdapter);


                    } else {
                        editFlag = 0;
                    }


                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progressDialog.dismiss();
                Toast.makeText(EducationalInformation.this, "Server Error", Toast.LENGTH_SHORT).show();
            }
        });
        Volley.newRequestQueue(getApplicationContext()).add(sr);*/
    }

    /*@Override
    public void onItemClick(View childView, int position) {
        Log.e(TAG, "onItemClick: "+position);
        if(item.equalsIgnoreCase("please select")
        || binding.educationUniversityName.getText().toString().isEmpty()
        || binding.educationPassinGyear.getText().toString().isEmpty()
        || binding.educationMarksObtained.getText().toString().isEmpty()){
            String exam = itemList.get(position).getEduName();
            melist.add(exam);
            binding.educationUniversityName.setText(itemList.get(position).getBoardName());
            binding.educationMarksObtained.setText(itemList.get(position).getMarksObtained());
            binding.educationPassinGyear.setText(itemList.get(position).getYear());
            cur_marksheet = itemList.get(position).getMarkSheetURL();
            cur_certificate = itemList.get(position).getCertificateURL();
            getDataFromURL(itemList.get(position).getMarkSheetURL(),itemList.get(position).getCertificateURL());
            itemList.remove(position);
            educationAdapter.notifyDataSetChanged();
            int pos = melist.indexOf(exam);
            binding.educationExamNameSpinner.setSelection(pos);
            binding.educationExamNameSpinner.setEnabled(false);
            editFlag=1;
            Log.e(TAG, "onItemClick: called 1");
        } else {
            EducationModel prvEducationModel = itemList.get(position);
            String exam = itemList.get(position).getEduName();

            melist.add(exam);
            EducationModel educationModel = new EducationModel();
            educationModel.setEduName(item);
            educationModel.setBoardName(binding.educationUniversityName.getText().toString().trim());
            educationModel.setYear(binding.educationPassinGyear.getText().toString().trim());
            educationModel.setMarksObtained(binding.educationMarksObtained.getText().toString().trim());
            educationModel.setMarkSheetURL(cur_marksheet);
            educationModel.setCertificateURL(cur_certificate);

            binding.educationUniversityName.setText(prvEducationModel.getBoardName());
            binding.educationPassinGyear.setText(prvEducationModel.getYear());
            binding.educationMarksObtained.setText(prvEducationModel.getMarksObtained());
            cur_marksheet = prvEducationModel.getMarkSheetURL();
            cur_certificate = prvEducationModel.getCertificateURL();
            getDataFromURL(prvEducationModel.getMarkSheetURL(),prvEducationModel.getCertificateURL());
            itemList.add(educationModel);
            itemList.remove(position);
            educationAdapter.notifyDataSetChanged();
            int pos = melist.indexOf(exam);
            binding.educationExamNameSpinner.setSelection(pos);
            binding.educationExamNameSpinner.setEnabled(false);
            editFlag=1;
            Log.e(TAG, "onItemClick: called 2");
        }
    }

    @Override
    public void onItemLongPress(View childView, int position) {

    }*/

    private void educationEdit() {
        final ProgressDialog progressDialog = new ProgressDialog(EducationalInformation.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        //sUpdateEducationalInfo
        if (!ext.isEmpty()){
            if (!ext.equals(".pdf")){
                marksheet = FileToBase64Converter.bitmapToBase64(getBitmapFromImageView(binding.imgMarksheetPic));
                marksheet_extn = marksheet + "_" + ext + "_" + "Marksheet";
                Log.e(TAG, "marksheet_extn: "+marksheet_extn);
            }
        } else {
            marksheet_extn = "";
        }

        if (!ext1.isEmpty()){
            if (!ext1.equals(".pdf")){
                certificate = FileToBase64Converter.bitmapToBase64(getBitmapFromImageView(binding.imgCertificatePic));
                certificate_extn = certificate + "_" + ext1 + "_" + "Certificate";
                Log.e(TAG, "certificate_extn: "+certificate_extn);
            }
        } else {
            certificate_extn = "";
        }

        AndroidNetworking.upload(Api.sUpdateEducationalInfo)
                .addMultipartParameter("CandidateID", prefManager.getLoginId())
                .addMultipartParameter("ExamPassed", item)
                .addMultipartParameter("BoardName", binding.educationUniversityName.getText().toString())
                .addMultipartParameter("YearFrom", "")
                .addMultipartParameter("YearTo", binding.educationPassinGyear.getText().toString())
                .addMultipartParameter("MarksObtained", binding.educationMarksObtained.getText().toString())
                .addMultipartParameter("MarkSheet", marksheet_extn)
                .addMultipartParameter("Certificate", certificate_extn)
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
                        Log.e(TAG, "UPDATE_EDUCATIONAL_DETAILS: "+String.valueOf(response));
                        JSONObject ob = response;
                        String s1 = ob.optString("responseCode");
                        if (s1.equals("1")) {
                            MarksheetFileFlag = 0;
                            CertificateFileFlag = 0;
                            successAlert();

                        }

                    }

                    @Override
                    public void onError(ANError anError) {
                        progressDialog.dismiss();
                        Log.i(TAG,"UPDATE_EDUCATIONAL_DETAILS_anError:"+String.valueOf(anError));
                    }
                });



        /*AndroidNetworking.upload("https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIF/UpdateEducationalInfo")
                .addMultipartParameter("CandidateID", prefManager.getCandidateId())
                .addMultipartParameter("ExamPassed", item)
                .addMultipartParameter("BoardName", binding.educationUniversityName.getText().toString())
                .addMultipartParameter("YearFrom", "")
                .addMultipartParameter("YearTo", binding.educationPassinGyear.getText().toString())
                .addMultipartParameter("MarksObtained", binding.educationMarksObtained.getText().toString())
                .addMultipartParameter("MarkSheet", marksheet_extn)
                .addMultipartParameter("Certificate", certificate_extn)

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
                Log.i("Family_details_url", String.valueOf(response));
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


    private void employercheckAvailibity() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/Case/CheckavAilable?ID=" + prefManager.getUserId() + "&Type=2";
        //String surl = Api.sCheckavAilable+"?ID=" + prefManager.getLoginId() + "&Type=2";
        Log.e(TAG, "surl: "+surl);
        final ProgressDialog progressBar = new ProgressDialog(EducationalInformation.this);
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
                            binding.lLEmployer.setVisibility(View.VISIBLE);
                            binding.lLEditEmployer.setVisibility(View.VISIBLE);

                        } else {
                            binding.lLEmployer.setVisibility(View.GONE);
                            binding.lLEditEmployer.setVisibility(View.GONE);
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
        final ProgressDialog progressBar = new ProgressDialog(EducationalInformation.this);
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
                            binding.llRefernce.setVisibility(View.VISIBLE);
                            binding.llEditRefernce.setVisibility(View.VISIBLE);

                        } else {
                            binding.llRefernce.setVisibility(View.GONE);
                            binding.llEditRefernce.setVisibility(View.GONE);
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

            binding.progressBar.setProgress(binding.progressBar.getMax()-progress);
        }

        @Override
        public void onFinish() {
            binding.llStep.setVisibility(View.GONE);
            binding.llData.setVisibility(View.VISIBLE);
            if (AppData.editflag==0){
                checkAvailibity();
            }

        }
    }


    public static ArrayList<String> getYearList() {
        // Get the current year
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        // Create a list to store the years
        ArrayList<String> yearList = new ArrayList<>();
        // Loop from the current year to 50 years back
        yearList.add("Select");
        for (int i = 0; i <= 50; i++) {
            yearList.add(String.valueOf(currentYear - i));
        }
        return yearList;
    }
    void getDataFromURL(String MarkSheet,String Certificate){
        Log.e(TAG, "getDataFromURL: MarkSheet: "+MarkSheet);
        Log.e(TAG, "getDataFromURL: Certificate: "+Certificate);

        if (MarkSheet != null && !MarkSheet.equals("null")) {
            MarksheetFileFlag = 1;

            String MarkSheet_URL = IMAGE_BASE_URL+MarkSheet;
            ext = MarkSheet_URL.substring(MarkSheet_URL.lastIndexOf("."));

            if(ext.equals(".pdf")){
                Picasso.get()
                        .load(R.drawable.loading_image)        // Load the image from the URL
                        .placeholder(R.drawable.loading_image)
                        .error(R.drawable.warning)
                        .into(binding.imgMarksheetPic);
                final String[] base64 = {""};
                cancelDownload(downloadCall1);
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            marksheet = FileToBase64Converter.convertToBase64( downloadAndSavePDF(
                                    downloadCall1,
                                    MarkSheet_URL,
                                    FindDocumentInformation.FileNameFromURL(MarkSheet_URL)
                            ));
                        } catch (IOException e) {
                           e.printStackTrace();
                        }
                        //Log.e(TAG, "run: "+firstimage);
                        base64[0] = marksheet;
                        marksheet_extn = marksheet + "_" + ext + "_" + "Marksheet";
                        userChoosenTask = "pdf";
                        //Log.e(TAG, "PDF 1: "+image_extn);
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!base64[0].isEmpty()){
                                    Picasso.get()
                                            .load(R.drawable.pdf)        // Load the image from the URL
                                            .placeholder(R.drawable.loading_image)
                                            .error(R.drawable.warning)
                                            .into(binding.imgMarksheetPic);
                                }
                            }
                        });
                    }
                }).start();
            } else {
                Picasso.get()
                        .load(MarkSheet_URL)        // Load the image from the URL
                        .placeholder(R.drawable.loading_image)
                        .error(R.drawable.warning)
                        .into(binding.imgMarksheetPic);
                userChoosenTask = "Choose from Library";

            }
        }
        if (Certificate != null && !Certificate.equals("null")) {
            String Certificate_URL = IMAGE_BASE_URL+Certificate;
            ext1 = Certificate_URL.substring(Certificate_URL.lastIndexOf("."));
            CertificateFileFlag = 1;
            if(ext1.equals(".pdf")){
                Picasso.get()
                        .load(R.drawable.loading_image)        // Load the image from the URL
                        .placeholder(R.drawable.loading_image)
                        .error(R.drawable.warning)
                        .into(binding.imgCertificatePic);
                final String[] base64 = {""};
                cancelDownload(downloadCall2);

                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            certificate = FileToBase64Converter.convertToBase64( downloadAndSavePDF(
                                    downloadCall2,
                                    Certificate_URL,
                                    FindDocumentInformation.FileNameFromURL(Certificate_URL)
                            ));
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                        //Log.e(TAG, "run: "+firstimage);
                        base64[0] = certificate;
                        certificate_extn = certificate + "_" + ext1 + "_" + "Certificate";
                        userChoosenTask1 = "pdf";
                        //Log.e(TAG, "PDF 1: "+image_extn);
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!base64[0].isEmpty()){
                                    Picasso.get()
                                            .load(R.drawable.pdf)        // Load the image from the URL
                                            .placeholder(R.drawable.loading_image)
                                            .error(R.drawable.warning)
                                            .into(binding.imgCertificatePic);
                                }
                            }
                        });
                    }
                }).start();
            } else {
                Picasso.get()
                        .load(Certificate_URL)        // Load the image from the URL
                        .placeholder(R.drawable.loading_image)
                        .error(R.drawable.warning)
                        .into(binding.imgCertificatePic);
                userChoosenTask1 = "Choose from Library";

            }
        } else if (Certificate.isEmpty()){
            Picasso.get()
                    .load(R.drawable.blankimage)        // Load the image from the URL
                    .into(binding.imgCertificatePic);
            userChoosenTask1 = "Choose from Library";
        }
    }

    private File downloadAndSavePDF(Call downloadCall,String url,String fileName) {
        // Create OkHttp client to handle the download
        OkHttpClient client = new OkHttpClient();

        // Create the request to download the PDF
        Request request = new Request.Builder().url(url).build();

        // Keep the Call object reference to be able to cancel it later
        downloadCall = client.newCall(request);

        try {
            // Execute the request
            Response response = downloadCall.execute();

            if (response.isSuccessful()) {
                // Define the file where the PDF will be saved
                File pdfFile = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName+ ".pdf");
                //pdfFile = RealPathUtil.getFilePath()
                // Create the output stream to save the file
                try (InputStream inputStream = response.body().byteStream();
                     OutputStream outputStream = new FileOutputStream(pdfFile)) {

                    byte[] buffer = new byte[4096];
                    int bytesRead;

                    // Read from input stream and write to output stream
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                    }

                    // Return the saved file
                    return pdfFile;
                } catch (IOException e) {
                    Log.e(TAG, "Error saving PDF", e);
                    return null;
                }
            } else {
                Log.e(TAG, "Failed to download PDF. Response code: " + response.code());
                return null;
            }
        } catch (IOException e) {
            Log.e(TAG, "Error downloading PDF", e);
            return null;
        }
    }

    private void cancelDownload(Call downloadCall) {
        if (downloadCall != null && !downloadCall.isExecuted() && !downloadCall.isCanceled()) {
            downloadCall.cancel();  // Cancel the ongoing download task
            Log.d(TAG, "Download task cancelled");
        }
    }

    public static Bitmap getBitmapFromImageView(ImageView imageView) {
        // Get the dimensions of the ImageView
        int width = imageView.getWidth();
        int height = imageView.getHeight();

        // If the ImageView has no width/height yet (e.g., not laid out), use a default size
        if (width == 0 || height == 0) {
            width = imageView.getDrawable().getIntrinsicWidth();
            height = imageView.getDrawable().getIntrinsicHeight();
        }

        // Create a Bitmap with the dimensions of the ImageView
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);

        // Create a Canvas to draw the ImageView content onto the Bitmap
        Canvas canvas = new Canvas(bitmap);
        Drawable drawable = imageView.getDrawable();

        if (drawable != null) {
            // Draw the ImageView's content onto the Bitmap using the Canvas
            drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
            drawable.draw(canvas);
        }

        return bitmap;
    }
    void setUpAdapter(){
        educationAdapter=new EducationCustomAdapter(itemList, EducationalInformation.this);
        mEducationRecyclerview.setAdapter(educationAdapter);
        educationAdapter.setEducationClickListener(new EducationClickListener() {
            @Override
            public void onClick(int position) {
                if(item.equalsIgnoreCase("please select")
                        || binding.educationUniversityName.getText().toString().isEmpty()
                        || binding.educationPassinGyear.getText().toString().isEmpty()
                        || binding.educationMarksObtained.getText().toString().isEmpty()){
                    String exam = itemList.get(position).getEduName();
                    melist.add(exam);
                    binding.educationUniversityName.setText(itemList.get(position).getBoardName());
                    binding.educationMarksObtained.setText(itemList.get(position).getMarksObtained());
                    binding.educationPassinGyear.setText(itemList.get(position).getYear());
                    cur_marksheet = itemList.get(position).getMarkSheetURL();
                    cur_certificate = itemList.get(position).getCertificateURL();
                    getDataFromURL(itemList.get(position).getMarkSheetURL(),itemList.get(position).getCertificateURL());
                    itemList.remove(position);
                    educationAdapter.notifyDataSetChanged();
                    int pos = melist.indexOf(exam);
                    binding.educationExamNameSpinner.setSelection(pos);
                    binding.educationExamNameSpinner.setEnabled(false);
                    editFlag=1;
                    Log.e(TAG, "onItemClick: called 1");
                } else {
                    EducationModel prvEducationModel = itemList.get(position);
                    String exam = itemList.get(position).getEduName();

                    melist.add(exam);
                    EducationModel educationModel = new EducationModel();
                    educationModel.setEduName(item);
                    educationModel.setBoardName(binding.educationUniversityName.getText().toString().trim());
                    educationModel.setYear(binding.educationPassinGyear.getText().toString().trim());
                    educationModel.setMarksObtained(binding.educationMarksObtained.getText().toString().trim());
                    educationModel.setMarkSheetURL(cur_marksheet);
                    educationModel.setCertificateURL(cur_certificate);

                    binding.educationUniversityName.setText(prvEducationModel.getBoardName());
                    binding.educationPassinGyear.setText(prvEducationModel.getYear());
                    binding.educationMarksObtained.setText(prvEducationModel.getMarksObtained());
                    cur_marksheet = prvEducationModel.getMarkSheetURL();
                    cur_certificate = prvEducationModel.getCertificateURL();
                    getDataFromURL(prvEducationModel.getMarkSheetURL(),prvEducationModel.getCertificateURL());
                    itemList.add(educationModel);
                    itemList.remove(position);
                    educationAdapter.notifyDataSetChanged();
                    int pos = melist.indexOf(exam);
                    binding.educationExamNameSpinner.setSelection(pos);
                    binding.educationExamNameSpinner.setEnabled(false);
                    editFlag=1;
                    Log.e(TAG, "onItemClick: called 2");
                }
            }
        });
    }
    public interface EducationClickListener{
        void onClick(int position);
    }
}