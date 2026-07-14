package com.geniusbgv.bgv.activity;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.Toast;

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
import com.androidnetworking.interfaces.UploadProgressListener;
import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.databinding.ActivityResidentialFeedbaxkBinding;
import com.geniusbgv.bgv.signatureview.SignatureView;
import com.geniusbgv.bgv.utility.Api;
import com.geniusbgv.bgv.utility.PrefManager;
import com.vipul.hp_hp.library.Layout_to_Image;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public class ResidentialFeedbaxkActivity extends AppCompatActivity implements View.OnClickListener {
    private static final String TAG = "Residential_Feedbaxk";
    ActivityResidentialFeedbaxkBinding binding;
    private SignatureView canvasLL;
    private View signview;

    private Bitmap bitmap;

    // Creating Separate Directory for saving Generated Images
    String DIRECTORY = Environment.getExternalStorageDirectory().getPath() + "/Signature/";
    String pic_name = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
    String StoredPath = DIRECTORY + pic_name + ".png";
    String path;
    private static final String IMAGE_DIRECTORY = "/signdemo";
    File wallpaperDirectory;
    AlertDialog alerDialog1;
    File f;
    PrefManager prefManager;
    String devId;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding= DataBindingUtil.setContentView(this, R.layout.activity_residential_feedbaxk);
        initView();
    }

    private void initView(){
        prefManager=new PrefManager(ResidentialFeedbaxkActivity.this);
        devId = UUID.randomUUID().toString();
        binding.llKYC.setOnClickListener(this);
        binding.llTick.setOnClickListener(this);
        binding.imgHome.setOnClickListener(this);
        binding.imgBack.setOnClickListener(this);
        binding.fbTuitorial.setOnClickListener(this);
        binding.imgBack.setOnClickListener(this);
        binding.imgHome.setOnClickListener(this);
        checking();
    }

    @Override
    public void onClick(View v) {
        if (v==binding.llTick){
            binding.imgTick.setVisibility(View.VISIBLE);
            signatureAlert();
        }else if (v==binding.llKYC){
            getCandidateID();
        } else if (v==binding.imgBack){
            //onBackPressed();
            Intent j=new Intent(getApplicationContext(),CandidateDashboardActivity.class);
            startActivity(j);
            finish();
        } else if (v==binding.imgHome){
            //onBackPressed();
            Intent i=new Intent(getApplicationContext(),CandidateDashboardActivity.class);
            startActivity(i);
            finish();
        }else if (v==binding.fbTuitorial){
            //onBackPressed();
            Intent i = new Intent(getApplicationContext(),VideoViewActivity.class);
            startActivity(i);
        }

    }

    private void signatureAlert() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(ResidentialFeedbaxkActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) ResidentialFeedbaxkActivity.this.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.signtaure_lay, null);
        dialogBuilder.setView(dialogView);

        canvasLL = (SignatureView) dialogView.findViewById(R.id.canvasLL);
        Button btnclear = (Button) dialogView.findViewById(R.id.btnclear);
        Button btnsave = (Button) dialogView.findViewById(R.id.btnsave);
        btnclear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                canvasLL.clearCanvas();
                alerDialog1.dismiss();
            }
        });

        btnsave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bitmap = canvasLL.getSignatureBitmap();
                path = saveImage(bitmap);
                alerDialog1.dismiss();
                binding.imgSign.setVisibility(View.VISIBLE);
                binding.imgSign.setImageBitmap(bitmap);
                postLOA();
            }
        });


        alerDialog1 = dialogBuilder.create();
        alerDialog1.setCancelable(false);
        Window window = alerDialog1.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alerDialog1.show();
    }

    public String saveImage(Bitmap myBitmap) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        myBitmap.compress(Bitmap.CompressFormat.JPEG, 90, bytes);
        wallpaperDirectory = new File(
                Environment.getExternalStorageDirectory() + IMAGE_DIRECTORY /*iDyme folder*/);
        // have the object build the directory structure, if needed.
        if (!wallpaperDirectory.exists()) {
            wallpaperDirectory.mkdirs();
            Log.d("hhhhh", wallpaperDirectory.toString());
        }

        try {
            f = new File(wallpaperDirectory, Calendar.getInstance()
                    .getTimeInMillis() + ".jpg");
            try {
                f.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
            FileOutputStream fo = null;

            try {
                fo = new FileOutputStream(f);
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }

            return f.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";

    }

    private void postLOA() {
        final ProgressDialog progressDialog = new ProgressDialog(ResidentialFeedbaxkActivity.this);
        progressDialog.setMessage("Loading..");
        progressDialog.setCancelable(false);
        progressDialog.show();

        Layout_to_Image layout_to_image;
        Bitmap bitmap;
        layout_to_image = new Layout_to_Image(ResidentialFeedbaxkActivity.this, binding.imgSign);
        bitmap = layout_to_image.convert_layout();
        Uri tempUri = getImageUri(getApplicationContext(), bitmap);
        File finalFile = new File(getRealPathFromURI(tempUri));
        RequestBody mFile1 = RequestBody.create(MediaType.parse(".jpg"), finalFile);
        MultipartBody.Part fileToUpload1 = MultipartBody.Part.createFormData("file", finalFile.getName(), mFile1);

        AndroidNetworking.upload(Api.sCandidateConsent)
                .addMultipartParameter("CandidateID", prefManager.getLoginId())
                .addMultipartParameter("DeviceID", devId)
                .addMultipartFile("SingleFile", finalFile)
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setPercentageThresholdForCancelling(60)
                .setTag("uploadTest")
                .setPriority(Priority.HIGH)
                .build()
                .setUploadProgressListener(new UploadProgressListener() {
                    @Override
                    public void onProgress(long bytesUploaded, long totalBytes) {
                        progressDialog.show();
                    }
                })
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        progressDialog.dismiss();
                        JSONObject job1 = response;
                        Log.e("response12", "@@@@@@" + job1);
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            binding.llView.setVisibility(View.VISIBLE);
                            binding.llLOA.setVisibility(View.GONE);
                        } else {
                            Toast.makeText(getApplicationContext(), responseText, Toast.LENGTH_LONG).show();
                        }
                        // boolean _status = job1.getBoolean("status");
                    }

                    @Override
                    public void onError(ANError error) {
                        progressDialog.dismiss();
                        // handle error
                        Log.e(TAG, String.valueOf(error));
                        Toast.makeText(getApplicationContext(), "Something went wrong,Please try again", Toast.LENGTH_LONG).show();
                    }
                });









        /*AndroidNetworking.upload("https://cloud.geniusconsultant.com/GeniusBGVAPI/API/CandidateConsent")
                .addMultipartParameter("CandidateID", prefManager.getUserId())
                .addMultipartParameter("DeviceID", devId)
                .addMultipartFile("SingleFile", finalFile)
                .setPercentageThresholdForCancelling(60)
                .setTag("uploadTest")
                .setPriority(Priority.HIGH)
                .build()
                .setUploadProgressListener(new UploadProgressListener() {
                    @Override
                    public void onProgress(long bytesUploaded, long totalBytes) {
                        progressDialog.show();
                    }
                })
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        progressDialog.dismiss();
                        JSONObject job1 = response;
                        Log.e("response12", "@@@@@@" + job1);
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            binding.llView.setVisibility(View.VISIBLE);
                            binding.llLOA.setVisibility(View.GONE);
                        } else {
                            Toast.makeText(getApplicationContext(), responseText, Toast.LENGTH_LONG).show();
                        }
                        // boolean _status = job1.getBoolean("status");
                    }

                    @Override
                    public void onError(ANError error) {
                        // handle error
                        Log.e("errt", String.valueOf(error));

                        Toast.makeText(getApplicationContext(), "Something went wrong,Please try again", Toast.LENGTH_LONG).show();
                    }
                });*/


    }


    private void checking() {
        final ProgressDialog progressBar = new ProgressDialog(ResidentialFeedbaxkActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();

        AndroidNetworking.get(Api.sIsConsent)
                .addQueryParameter("id", prefManager.getLoginId())
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.e(TAG, "IS_CONSENT: "+response);
                        progressBar.dismiss();
                        JSONObject job1 = response;
                        Log.e("response12", "@@@@@@" + job1);
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            binding.llLOA.setVisibility(View.GONE);
                            binding.llView.setVisibility(View.VISIBLE);
                        } else {
                            binding.llLOA.setVisibility(View.VISIBLE);
                            binding.llView.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "onError: "+anError);
                        progressBar.dismiss();
                    }
                });

       /* String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ManageCandidate/IsConsent/" + prefManager.getUserId();
        Log.d("residancelist", surl);
        final ProgressDialog progressBar = new ProgressDialog(ResidentialFeedbaxkActivity.this);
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

                                binding.llLOA.setVisibility(View.GONE);
                                binding.llView.setVisibility(View.VISIBLE);


                            } else {
                                binding.llLOA.setVisibility(View.VISIBLE);
                                binding.llView.setVisibility(View.GONE);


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
        RequestQueue requestQueue = Volley.newRequestQueue(ResidentialFeedbaxkActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));*/

    }

    private void getCandidateID() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCandidate/CandidateID/" + prefManager.getUserId();
        Log.d("residancelist", surl);
        final ProgressDialog progressBar = new ProgressDialog(ResidentialFeedbaxkActivity.this);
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
                            prefManager.saveCandidateId(responseText);
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {

                                Intent intent = new Intent(ResidentialFeedbaxkActivity.this, AddressVerficationOptionActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(intent);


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
        RequestQueue requestQueue = Volley.newRequestQueue(ResidentialFeedbaxkActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

    }

    public String getRealPathFromURI(Uri uri) {
        Cursor cursor = getContentResolver().query(uri, null, null, null, null);
        cursor.moveToFirst();
        int idx = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA);
        return cursor.getString(idx);
    }

    public Uri getImageUri(Context inContext, Bitmap inImage) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        inImage.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
        //String path = MediaStore.Images.Media.insertImage(inContext.getContentResolver(), inImage, "out", null);
        String path = MediaStore.Images.Media.insertImage(inContext.getContentResolver(), inImage, "IMG_" + Calendar.getInstance().getTime(), null);
        return Uri.parse(path);
    }

}