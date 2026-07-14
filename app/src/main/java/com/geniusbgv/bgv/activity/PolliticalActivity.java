package com.geniusbgv.bgv.activity;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.utility.AppData;
import com.geniusbgv.bgv.utility.PrefManager;
import com.geniusbgv.bgv.utility.RegistrationService;
import com.geniusbgv.bgv.utility.UploadObject;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class PolliticalActivity extends AppCompatActivity {
    EditText et1,et2,et3,et4,et5,et6,et7;
    LinearLayout llSubmit;
    PrefManager prefManager;
    String fatherName, fatherProfession, mothername, motherProfession, spousename, spouseprofession, brothername, brotherprofession, sonname, sonprofession, daughtername, daughterprofession, sistername, sisterprofession,comments;
    private static final String LOCALSERVER_PATH = AppData.localUrl;
    private static final String SERVER_PATH = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/";
    private RegistrationService uploadService;
    ProgressDialog progressDialog;
    AlertDialog alerDialog1;
    int MY_SOCKET_TIMEOUT_MS = 40000;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pollitical);
        initView();
        getResidanceList();
        onClick();
    }
    private void initView(){
        prefManager=new PrefManager(PolliticalActivity.this);
        et1=(EditText)findViewById(R.id.et1);
        et2=(EditText)findViewById(R.id.et2);
        et3=(EditText)findViewById(R.id.et3);
        et4=(EditText)findViewById(R.id.et4);
        et5=(EditText)findViewById(R.id.et5);
        et6=(EditText)findViewById(R.id.et6);
        et7=(EditText)findViewById(R.id.et7);
        llSubmit=(LinearLayout)findViewById(R.id.llSubmit);
        if (!getIntent().getStringExtra("fathername").equals("")) {
            fatherName = getIntent().getStringExtra("fathername");
        } else {
            fatherName = "";
        }
        //Log.d("fatherName",fatherName);
        if (!getIntent().getStringExtra("fatherprofession").equals("")) {
            fatherProfession = getIntent().getStringExtra("fatherprofession");
        } else {
            fatherProfession = "";
        }

        if (!getIntent().getStringExtra("mothername").equals("")) {
            mothername = getIntent().getStringExtra("mothername");
        } else {
            mothername = "";
        }

        if (!getIntent().getStringExtra("motherprofession").equals("")) {
            motherProfession = getIntent().getStringExtra("motherprofession");
        } else {
            motherProfession = "";
        }

        if (!getIntent().getStringExtra("spousename").equals("")) {
            spousename = getIntent().getStringExtra("spousename");
        } else {
            spousename = "";
        }

        if (!getIntent().getStringExtra("spouseprofession").equals("")) {
            spouseprofession = getIntent().getStringExtra("spouseprofession");
        } else {
            spouseprofession = "";
        }

        if (!getIntent().getStringExtra("brothername").equals("")) {
            brothername = getIntent().getStringExtra("brothername");
        } else {
            brothername = "";
        }

        if (!getIntent().getStringExtra("brotherprofession").equals("")) {
            brotherprofession = getIntent().getStringExtra("brotherprofession");
        } else {
            brotherprofession = "";
        }

        if (!getIntent().getStringExtra("sistername").equals("")) {
            sistername = getIntent().getStringExtra("sistername");
        } else {
            sistername = "";
        }

        if (!getIntent().getStringExtra("sisterprofession").equals("")) {
            sisterprofession = getIntent().getStringExtra("sisterprofession");
        } else {
            sisterprofession = "";
        }

        if (!getIntent().getStringExtra("sonname").equals("")) {
            sonname = getIntent().getStringExtra("sonname");
        } else {
            sonname = "";
        }

        if (!getIntent().getStringExtra("sonprofession").equals("")) {
            sonprofession = getIntent().getStringExtra("sonprofession");
        } else {
            sonprofession = "";
        }

        if (!getIntent().getStringExtra("daughtername").equals("")) {
            daughtername = getIntent().getStringExtra("daughtername");
        } else {
            daughtername = "";
        }

        if (!getIntent().getStringExtra("daughterprofession").equals("")) {
            daughterprofession = getIntent().getStringExtra("daughterprofession");
        } else {
            daughterprofession = "";
        }
        if (!getIntent().getStringExtra("comment").equals("")) {
            comments = getIntent().getStringExtra("comment");
        } else {
            comments = "";
        }

        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(interceptor).build();

        // Change base URL to your upload server URL.
        final OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .readTimeout(660, TimeUnit.SECONDS)
                .connectTimeout(660, TimeUnit.SECONDS)
                .build();

        // Change base URL to your upload server URL.
        uploadService = (RegistrationService) new Retrofit.Builder()
                .baseUrl(SERVER_PATH)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(RegistrationService.class);


        progressDialog = new ProgressDialog(PolliticalActivity.this);
        progressDialog.setCancelable(false);
        progressDialog.setMessage("Loading...");

    }

    private void onClick(){
        llSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               submitNominee();
            }
        });
    }

    private void submitNominee() {
        Log.d("apihit", "Document");
        String canId = prefManager.getCandCandId();


        progressDialog.show();
        Call<UploadObject> fileUpload = uploadService.nominee(canId,prefManager.getFeedBackId(),fatherName,mothername,brothername,sistername,spousename,sonname,daughtername,fatherProfession,motherProfession,brotherprofession,sisterprofession,sonprofession,spouseprofession,daughterprofession,comments,et1.getText().toString(),et4.getText().toString(),et3.getText().toString(),et3.getText().toString(),et5.getText().toString(),et6.getText().toString(),et2.getText().toString());

        fileUpload.enqueue(new Callback<UploadObject>() {
            @Override
            public void onResponse(Call<UploadObject> call, retrofit2.Response<UploadObject> response) {
                progressDialog.dismiss();
                UploadObject up = response.body();
                if (up.getResponseCode() == 0) {

                   successAlert();
                   prefManager.saveSubmitFlag("");


                } else {
                    Toast.makeText(PolliticalActivity.this, "Problem", Toast.LENGTH_LONG).show();
                }


            }

            @Override
            public void onFailure(Call<UploadObject> call, Throwable t) {
                progressDialog.dismiss();

                Log.e("error", "Error " + t.getMessage());


                // Toast.makeText(getApplicationContext(), t.getMessage(), Toast.LENGTH_SHORT).show();
                // Toast.makeText(getApplicationContext(), "error", Toast.LENGTH_LONG).show();

            }

        });

    }

    private void successAlert() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(PolliticalActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.succes1_alert, null);
        dialogBuilder.setView(dialogView);

        LinearLayout llOk = (LinearLayout) dialogView.findViewById(R.id.llOk);
        llOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PolliticalActivity.this, UserDashBoardActivity.class);
                startActivity(intent);
                finish();
            }
        });


        alerDialog1 = dialogBuilder.create();
        alerDialog1.setCancelable(false);
        Window window = alerDialog1.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alerDialog1.show();
    }


    private void getResidanceList() {
        String localurl= AppData.localUrl+"ManageResidentialFeedBackGet?candidateId="+prefManager.getCandCandId()+"&address_type=Present%20Address";

        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ManageResidentialFeedBackGet?candidateId="+prefManager.getCandCandId()+"&address_type=Present%20Address";
        Log.d("nomineeurl", surl);
        final ProgressDialog progressBar = new ProgressDialog(PolliticalActivity.this);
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
        RequestQueue requestQueue = Volley.newRequestQueue(getApplicationContext());
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                MY_SOCKET_TIMEOUT_MS,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

    }


}
