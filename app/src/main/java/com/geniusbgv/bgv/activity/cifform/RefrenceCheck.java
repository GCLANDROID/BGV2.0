package com.geniusbgv.bgv.activity.cifform;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.util.Patterns;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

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
import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.RoomDatabase.AppDatabase;
import com.geniusbgv.bgv.activity.CandidateDashboardActivity;
import com.geniusbgv.bgv.activity.SuccessActivity;
import com.geniusbgv.bgv.adapter.RefernceCheckAdapter;
import com.geniusbgv.bgv.databinding.ActivityReferncecheckBinding;
import com.geniusbgv.bgv.model.CIF_Option_Model;
import com.geniusbgv.bgv.model.RefernceCheckModel;
import com.geniusbgv.bgv.utility.Api;
import com.geniusbgv.bgv.utility.AppData;
import com.geniusbgv.bgv.utility.PrefManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class RefrenceCheck extends AppCompatActivity implements View.OnClickListener/*, RecyclerItemClickListener.OnItemClickListener*/ {
    private static final String TAG = "RefrenceCheck";
    ActivityReferncecheckBinding binding;
    JSONArray jsonArray = new JSONArray();
    JSONObject refrenceObject = new JSONObject();
    PrefManager prefManager;
    AlertDialog alerDialog1;
    int editFlag;
    ArrayList<RefernceCheckModel> itemList = new ArrayList<>();
    RefernceCheckAdapter refernceCheckAdapter;
    private final static int INTERVAL = 3500;
    MyCountDownTimer myCountDownTimer;
    JSONObject jsonObject;
    String callFrom="";
    AppDatabase appDatabase;
    boolean isEditClick = false;
    boolean isSubmitAndNew = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_referncecheck);
        Log.e(TAG, "onCreate: Referncecheck");
        initView();
    }

    private void initView() {
        appDatabase = AppDatabase.getDatabaseInstance(this);
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("from")){
            callFrom = intent.getStringExtra("from");
            if (callFrom.equals("popup")){
                editFlag = 1;
            } else {
                editFlag = 0;
            }
        } else {
            editFlag = 0;
        }
        Log.e(TAG, "initView: "+callFrom);
        prefManager = new PrefManager(RefrenceCheck.this);
        binding.btnSubmit.setOnClickListener(this);
        binding.btnSave.setOnClickListener(this);
        myCountDownTimer = new MyCountDownTimer(10000, 1000);
        myCountDownTimer.start();
        RecyclerView.LayoutManager lm = new LinearLayoutManager(this);
        binding.rvItem.setLayoutManager(lm);
        //binding.rvItem.addOnItemTouchListener(new RecyclerItemClickListener(RefrenceCheck.this, RefrenceCheck.this));
        if (AppData.editflag==1){
            binding.llStep.setVisibility(View.GONE);
            binding.llStepProgress.setVisibility(View.GONE);
            binding.llStepEdit.setVisibility(View.VISIBLE);
            checkAvailibity();
        }


        binding.imgHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(RefrenceCheck.this, CandidateDashboardActivity.class);
                startActivity(intent);
                finish();
            }
        });

        binding.etName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                isSubmitAndNew = true;
            }
        });

        binding.etEmail.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                isSubmitAndNew = true;
            }
        });
        binding.etEmail.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                isSubmitAndNew = true;
            }
        });
    }

    @Override
    public void onClick(View v) {
        if (v == binding.btnSubmit) {

            if (binding.etName.getText().toString().equals("")) {
                Toast.makeText(RefrenceCheck.this, "Please Enter Referee Name", Toast.LENGTH_LONG).show();
                return;
            }else if (binding.etNumber.getText().toString().equals("")) {
                Toast.makeText(RefrenceCheck.this, "Please Enter Referee Contact Number", Toast.LENGTH_LONG).show();
                return;
            } else if (binding.etNumber.getText().toString().length() < 10){
                Toast.makeText(RefrenceCheck.this, "Please Enter Valid Referee Contact Number", Toast.LENGTH_LONG).show();
                return;
            } else if (!binding.etEmail.getText().toString().trim().isEmpty()){
                Log.e(TAG, "onClick: "+isValidEmail(binding.etEmail.getText().toString().trim()));
                if (!isValidEmail(binding.etEmail.getText().toString().trim())){
                    Toast.makeText(RefrenceCheck.this, "Please Enter Correct Referee Email ID", Toast.LENGTH_LONG).show();
                    return;
                }
            }

            itemList.clear();
            jsonObject = new JSONObject();
            binding.etName.setEnabled(true);
            //isEditClick = false;

            try {
                jsonObject.put("RefereeName", binding.etName.getText().toString());
                jsonObject.put("RefereeContact", binding.etNumber.getText().toString());
                jsonObject.put("RefereeEmail", binding.etEmail.getText().toString());
                jsonArray.put(jsonObject);

                refrenceObject.put("ReferenceList", jsonArray);
            } catch (JSONException e) {
                e.printStackTrace();
            }

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject object = jsonArray.optJSONObject(i);
                String name = object.optString("RefereeName");
                String number = object.optString("RefereeContact");
                String email = object.optString("RefereeEmail");
                RefernceCheckModel model = new RefernceCheckModel();
                model.setName(name);
                model.setNumber(number);
                model.setEmail(email);
                itemList.add(model);
            }


            if (jsonArray.length() > 0) {
                binding.llAdded.setVisibility(View.VISIBLE);
                refernceCheckAdapter = new RefernceCheckAdapter(itemList, RefrenceCheck.this);
                binding.rvItem.setAdapter(refernceCheckAdapter);

            }

            binding.etName.setText("");
            binding.etNumber.setText("");
            binding.etEmail.setText("");
            binding.etEmail.clearFocus();

        } else if (v == binding.btnSave) {
            if (jsonArray.length() > 0) {
                appDatabase.CIFDao().insert(new CIF_Option_Model(5,"Edit Reference Information"));
                if (editFlag == 0) {
                    refernceSubmit();
                } else {
                    refernceEdit();
                }
            } else {
                Toast.makeText(RefrenceCheck.this, "Please Add your Referee Information", Toast.LENGTH_LONG).show();
            }
        }

    }

    private void refernceSubmit() {
        final ProgressDialog progressDialog = new ProgressDialog(RefrenceCheck.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        AndroidNetworking.upload(Api.sReferenceInfo)
                .addMultipartParameter("ReferenceList", String.valueOf(refrenceObject))
                .addMultipartParameter("CandidateID", prefManager.getLoginId())
                .addHeaders("Authorization", "Bearer " + prefManager.getAccessToken())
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
                        Log.e(TAG, "REFERENCE_INFO: " + response.toString());
                        JSONObject ob = response;
                        String s1 = ob.optString("responseCode");
                        if (s1.equals("1")) {
                            successAlert();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressDialog.dismiss();
                        Log.e(TAG, "REFERENCE_INFO_anError: " + anError);
                    }
                });


        /*AndroidNetworking.upload("https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIF/ReferenceInfo")
                .addMultipartParameter("ReferenceList", String.valueOf(refrenceObject))
                .addMultipartParameter("CandidateID", prefManager.getCandidateId())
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

    private void refernceEdit() {
        final ProgressDialog progressDialog = new ProgressDialog(RefrenceCheck.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        AndroidNetworking.upload(Api.sUpdateReferenceInfo)
                .addMultipartParameter("ReferenceList", String.valueOf(refrenceObject))
                .addMultipartParameter("CandidateID", prefManager.getLoginId())
                .addHeaders("Authorization", "Bearer " + prefManager.getAccessToken())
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
                        Log.e(TAG, "UPDATE_REFERENCE_INFO: " + response);
                        JSONObject ob = response;
                        String s1 = ob.optString("responseCode");
                        if (s1.equals("1")) {
                            successAlert();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressDialog.dismiss();
                        Log.e(TAG, "UPDATE_REFERENCE_INFO_onError: " + anError);
                    }
                });

        /*AndroidNetworking.upload("https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIF/UpdateReferenceInfo")
                .addMultipartParameter("ReferenceList", String.valueOf(refrenceObject))
                .addMultipartParameter("CandidateID", prefManager.getCandidateId())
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


    private void successAlert() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(RefrenceCheck.this, R.style.CustomDialogNew);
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



            }
        });


        TextView tvSucces = (TextView) dialogView.findViewById(R.id.tvSucces);
        tvSucces.setText("Your Refernce Details has been saved successfully. ");

        LinearLayout llAddOtherDoc=(LinearLayout)dialogView.findViewById(R.id.llAddOtherDoc);
        llAddOtherDoc.setVisibility(View.VISIBLE);
        TextView tvOtherDocYes=(TextView)dialogView.findViewById(R.id.tvOtherDocYes);
        TextView tvOtherDocNo=(TextView)dialogView.findViewById(R.id.tvOtherDocNo);
        tvOtherDocNo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alerDialog1.dismiss();
                Intent intent = new Intent(RefrenceCheck.this, SuccessActivity.class);
                startActivity(intent);
                finish();
            }
        });

        tvOtherDocYes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alerDialog1.dismiss();
                Intent intent = new Intent(RefrenceCheck.this, BGCCheckActivity.class);
                startActivity(intent);
                finish();
            }
        });


        llContinue.setVisibility(View.GONE);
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

    private void checkAvailibity() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/Case/CheckavAilable?ID=" + prefManager.getCandidateId() + "&Type=4";
        Log.d(TAG, surl);
        final ProgressDialog progressBar = new ProgressDialog(RefrenceCheck.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        Log.d("clint", "1");

        String NEW_API = Api.sCheckavAilable + "?ID=" + prefManager.getLoginId() + "&Type=4";
        Log.e(TAG, "checkAvailibity: NEW_API: " + NEW_API);
        String token = prefManager.getAccessToken();
        Log.e(TAG, "checkAvailibity: token: " + token);


        AndroidNetworking.get(Api.sCheckavAilable)
                .addQueryParameter("ID", prefManager.getLoginId())
                .addQueryParameter("Type", "4")
                .addHeaders("Authorization", "Bearer " + prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        progressBar.dismiss();
                        try {
                            Log.e(TAG, "CHECK_AVAILABLE_REFERENCE: " + response.toString(4));
                            JSONObject job1 = response;
                            //Log.e("response12", "@@@@@@" + job1);
                            String responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {
                                educationcheckAvailibity();
                                candidate_Refree_details();
                            } else {


                                Intent intent = new Intent(RefrenceCheck.this, BGCCheckActivity.class);
                                startActivity(intent);
                                finish();
                            }
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "CHECK_AVAILABLE_REFERENCE_onError: " + anError);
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



                                candidate_Refree_details();


                            } else {


                                Intent intent=new Intent(RefrenceCheck.this, SuccessActivity.class);
                                intent.putExtra("flag","1");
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




    private void candidate_Refree_details() {
        String url = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIF/GetReferenceInfo?CandidateID=" + prefManager.getCandidateId();
        final ProgressDialog progressDialog = new ProgressDialog(RefrenceCheck.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();


        AndroidNetworking.get(Api.sGetReferenceInfo)
                .addQueryParameter("CandidateID", prefManager.getLoginId())
                .addHeaders("Authorization", "Bearer " + prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.e(TAG, "CHECK_AVAILABLE_REFERENCE: " + response);
                        try {
                            progressDialog.dismiss();
                            JSONObject ob = response;
                            boolean responseStatus = ob.optBoolean("responseStatus");
                            if (responseStatus) {
                                //editFlag = 1;
                                JSONArray responseData = ob.optJSONArray("responseData");
                                for (int i = 0; i < responseData.length(); i++) {
                                    JSONObject object = responseData.optJSONObject(i);
                                    String name = object.optString("RefereeName");
                                    String number = object.optString("RefereeContact");
                                    String email = object.optString("RefereeEmail");
                                    RefernceCheckModel model = new RefernceCheckModel();
                                    model.setName(name);
                                    model.setNumber(number);
                                    model.setEmail(email);
                                    jsonObject = new JSONObject();
                                    try {
                                        jsonObject.put("RefereeName", name);
                                        jsonObject.put("RefereeContact", number);
                                        jsonObject.put("RefereeEmail", email);
                                        jsonArray.put(jsonObject);
                                        refrenceObject.put("ReferenceList", jsonArray);
                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                    }
                                    itemList.add(model);
                                }
                                binding.llAdded.setVisibility(View.VISIBLE);
                                refernceCheckAdapter = new RefernceCheckAdapter(itemList, RefrenceCheck.this);
                                binding.rvItem.setAdapter(refernceCheckAdapter);
                            } else {
                                editFlag = 0;
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "CHECK_AVAILABLE_REFERENCE_onError: " + anError);
                        progressDialog.dismiss();
                        Toast.makeText(RefrenceCheck.this, "Server Error", Toast.LENGTH_SHORT).show();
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

                        JSONArray responseData=ob.optJSONArray("responseData");
                        for (int i=0;i<responseData.length();i++){
                            JSONObject object=responseData.optJSONObject(i);
                            String name=object.optString("RefereeName");
                            String number=object.optString("RefereeContact");
                            RefernceCheckModel model=new RefernceCheckModel();
                            model.setName(name);
                            model.setNumber(number);
                            itemList.add(model);
                        }
                        binding.llAdded.setVisibility(View.VISIBLE);
                        refernceCheckAdapter=new RefernceCheckAdapter(itemList, RefrenceCheck.this);
                        binding. rvItem.setAdapter(refernceCheckAdapter);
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
                Toast.makeText(RefrenceCheck.this, "Server Error", Toast.LENGTH_SHORT).show();
            }
        });
        Volley.newRequestQueue(getApplicationContext()).add(sr);*/
    }

    /*@Override
    public void onItemClick(View childView, int position) {
        binding.etName.setText(itemList.get(position).getName());
        binding.etName.setEnabled(false);
        binding.etNumber.setText(itemList.get(position).getNumber());
        binding.etEmail.setText(itemList.get(position).getEmail());
        jsonArray.remove(position);
        itemList.remove(position);
        refernceCheckAdapter.notifyDataSetChanged();
    }*/

   /* @Override
    public void onItemLongPress(View childView, int position) {

    }*/

    @Override
    public void onBackPressed() {
        //super.onBackPressed();
    }

    private void educationcheckAvailibity() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/Case/CheckavAilable?ID=" + prefManager.getUserId() + "&Type=2";
        //String surl = Api.sCheckavAilable+"?ID=" + prefManager.getLoginId() + "&Type=2";
        Log.e(TAG, "surl: "+surl);
        final ProgressDialog progressBar = new ProgressDialog(RefrenceCheck.this);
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
                            e.printStackTrace();
                        }
                        employercheckAvailibity();
                        progressBar.dismiss();
                        JSONObject job1 = response;
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            binding.llEducation.setVisibility(View.VISIBLE);
                            binding.llEditEducation.setVisibility(View.VISIBLE);

                        } else {
                            binding.llEducation.setVisibility(View.GONE);
                            binding.llEditEducation.setVisibility(View.GONE);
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
        final ProgressDialog progressBar = new ProgressDialog(RefrenceCheck.this);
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
            if(AppData.editflag==0){
                checkAvailibity();
                myCountDownTimer.cancel();
            }

        }
    }

    public boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public interface ItemClickListener{
        void onClick(int position);
    }

    public void editItem(int position) throws JSONException {
        /*isSubmitAndNew = false;
        if (isEditClick){
            if (!binding.etName.getText().toString().trim().isEmpty() && !binding.etNumber.getText().toString().trim().isEmpty()){
                Log.e(TAG, "editItem: called 1: "+isEditClick);
                binding.btnSubmit.performClick();
                binding.etName.setText(itemList.get(position).getName());
                binding.etName.setEnabled(false);
                binding.etNumber.setText(itemList.get(position).getNumber());
                binding.etEmail.setText(itemList.get(position).getEmail());
                jsonArray.remove(position);
                itemList.remove(position);
            } else {
                Log.e(TAG, "editItem: called 2: "+isEditClick);
                isEditClick = true;
                isSubmitAndNew = false;
                binding.etName.setText(itemList.get(position).getName());
                binding.etName.setEnabled(false);
                binding.etNumber.setText(itemList.get(position).getNumber());
                binding.etEmail.setText(itemList.get(position).getEmail());
                jsonArray.remove(position);
                itemList.remove(position);
            }
        } else {
            Log.e(TAG, "editItem: called 3: "+isEditClick);
            isEditClick = true;
            isSubmitAndNew = false;
            binding.etName.setText(itemList.get(position).getName());
            binding.etName.setEnabled(false);
            binding.etNumber.setText(itemList.get(position).getNumber());
            binding.etEmail.setText(itemList.get(position).getEmail());
            jsonArray.remove(position);
            itemList.remove(position);
        }*/
       /* isEditClick = true;
        binding.etName.setText("");
        binding.etNumber.setText("");
        binding.etEmail.setText("");*/
        //if (isEditClick){
        if (binding.etName.isEnabled()){
            binding.etName.setText(itemList.get(position).getName());
            binding.etName.setEnabled(false);
            binding.etNumber.setText(itemList.get(position).getNumber());
            binding.etEmail.setText(itemList.get(position).getEmail());
            jsonArray.remove(position);
            itemList.remove(position);
        } else {
            if (!binding.etName.getText().toString().trim().isEmpty() && !binding.etNumber.getText().toString().trim().isEmpty()){
                Log.e(TAG, "editItem: called 1: "+isEditClick);
                binding.btnSubmit.performClick();
                binding.etName.setText(itemList.get(position).getName());
                binding.etName.setEnabled(false);
                binding.etNumber.setText(itemList.get(position).getNumber());
                binding.etEmail.setText(itemList.get(position).getEmail());
                jsonArray.remove(position);
                itemList.remove(position);
            } else {
                Log.e(TAG, "editItem: called 2: "+isEditClick);
                binding.etName.setText(itemList.get(position).getName());
                binding.etName.setEnabled(false);
                binding.etNumber.setText(itemList.get(position).getNumber());
                binding.etEmail.setText(itemList.get(position).getEmail());
                jsonArray.remove(position);
                itemList.remove(position);
            }
        }
    }
    void addAndSubmit(){
        Log.e(TAG, "addAndSubmit: isSubmitAndNew: "+isSubmitAndNew);
        if (binding.etName.getText().toString().equals("")) {
            Toast.makeText(RefrenceCheck.this, "Please Enter Referee Name", Toast.LENGTH_LONG).show();
            return;
        }else if (binding.etNumber.getText().toString().equals("")) {
            Toast.makeText(RefrenceCheck.this, "Please Enter Referee Contact Number", Toast.LENGTH_LONG).show();
            return;
        } else if (binding.etNumber.getText().toString().length() < 10){
            Toast.makeText(RefrenceCheck.this, "Please Enter Correct Referee Contact Number", Toast.LENGTH_LONG).show();
            return;
        } else if (!binding.etEmail.getText().toString().trim().isEmpty()){
            Log.e(TAG, "onClick: "+isValidEmail(binding.etEmail.getText().toString().trim()));
            if (!isValidEmail(binding.etEmail.getText().toString().trim())){
                Toast.makeText(RefrenceCheck.this, "Please Enter Correct Referee Email ID", Toast.LENGTH_LONG).show();
                return;
            }
        }

        itemList.clear();
        jsonObject = new JSONObject();
        binding.etName.setEnabled(true);

        //if (!isSubmitAndNew){
            try {
                jsonObject.put("RefereeName", binding.etName.getText().toString());
                jsonObject.put("RefereeContact", binding.etNumber.getText().toString());
                jsonObject.put("RefereeEmail", binding.etEmail.getText().toString());
                jsonArray.put(jsonObject);

                refrenceObject.put("ReferenceList", jsonArray);
            } catch (JSONException e) {
                e.printStackTrace();
            }

           /* for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject object = jsonArray.optJSONObject(i);
                String name = object.optString("RefereeName");
                String number = object.optString("RefereeContact");
                String email = object.optString("RefereeEmail");
                RefernceCheckModel model = new RefernceCheckModel();
                model.setName(name);
                model.setNumber(number);
                model.setEmail(email);
                itemList.add(model);
            }*/
       // }



        if (jsonArray.length() > 0) {
            binding.llAdded.setVisibility(View.VISIBLE);
            refernceCheckAdapter = new RefernceCheckAdapter(itemList, RefrenceCheck.this);
            binding.rvItem.setAdapter(refernceCheckAdapter);

        }

        binding.etName.setText("");
        binding.etNumber.setText("");
        binding.etEmail.setText("");
        binding.etEmail.clearFocus();
    }
}
