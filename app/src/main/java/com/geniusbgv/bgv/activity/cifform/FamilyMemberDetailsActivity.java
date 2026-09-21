package com.geniusbgv.bgv.activity.cifform;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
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
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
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
import com.geniusbgv.bgv.adapter.CustomAdapter;
import com.geniusbgv.bgv.databinding.ActivityDetailsOfMyFamilyMemberBinding;
import com.geniusbgv.bgv.model.CIF_Option_Model;
import com.geniusbgv.bgv.model.SetGet;
import com.geniusbgv.bgv.model.SetGetJsonData;
import com.geniusbgv.bgv.utility.Api;
import com.geniusbgv.bgv.utility.PrefManager;
import com.geniusbgv.bgv.utility.RecyclerItemClickListener;
import com.geniusbgv.bgv.utility.Util;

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
import java.util.ArrayList;
import java.util.Arrays;

public class FamilyMemberDetailsActivity extends AppCompatActivity implements RecyclerItemClickListener.OnItemClickListener {
    private static final String TAG = "FamilyMemberDetailsActi";
    ActivityDetailsOfMyFamilyMemberBinding binding;
    Bitmap bitmap;
    boolean isEdited=false;
    boolean newEntryStatus=false;
    JSONArray jsonArray;
    int p = 0;
    String[] relationData = {"please select", "Father", "Mother", "Spouse", "Brother", "Sister", "Son/Daughter"};
    String[] id_proff = {"please select", "Passport", "VoterCard", "DrivingLicence", "PANCard", "AnyOther"};
    JSONObject outerObject;
    boolean existanceStatus=true;
    String ext, ext1, ext2;
    String firstimage, firstimage1, firstimage2, image_extn="", image_extn1="", image_extn2="";
    String family_details_url = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIF/FamilyNDocs";
    RecyclerView mRecyclerview;
    ArrayList<SetGet> arlist = new ArrayList<>();
    ArrayList<String> mlist;
    ArrayList<String> idlist;
    ArrayList<String> id1list;
    ArrayList<String> id2list;
    ArrayList<SetGetJsonData> storedatta;
    Context c;
    String item, doc1_item, doc2_item, doc3_item;
    ArrayAdapter aa;
    ArrayAdapter id_p;
    ArrayAdapter id_p1;
    ArrayAdapter id_p2;
    int count = 0;
    String userChoosenTask, userChoosenTask1, userChoosenTask2;
    AlertDialog alerDialog1;
    PrefManager prefManager;
    int editFlag;
    CustomAdapter customAdapter;
    int picFlag = 0;
    private Uri fileUri;
    private String filePath;
    AppDatabase appDatabase;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_details_of_my_family_member);
        Log.e(TAG, "onCreate: FamilyMemberDetailsActivity");
        initializer();
        checkAvailibity();
        onclick();
    }

    private void initializer() {
        prefManager = new PrefManager(FamilyMemberDetailsActivity.this);
        appDatabase = AppDatabase.getDatabaseInstance(this);
        binding.anotherPic1Edittext.setVisibility(View.GONE);
        binding.anotherPic2Edittext.setVisibility(View.GONE);
        binding.anotherPic3Edittext.setVisibility(View.GONE);
        //activityDetailsOfMyFamilyMemberBinding.imgTake.setVisibility(View.GONE);
        binding.imgTake.setVisibility(View.GONE);
        binding.img1Take.setVisibility(View.GONE);
        binding.img2Take.setVisibility(View.GONE);
        mlist = new ArrayList(Arrays.asList(relationData));
        aa = new ArrayAdapter(this, android.R.layout.simple_spinner_item, mlist);
        aa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        //Setting the ArrayAdapter data on the Spinner
        binding.relationSpinner.setAdapter(aa);
        idlist = new ArrayList<>(Arrays.asList(id_proff));
        id_p = new ArrayAdapter(this, android.R.layout.simple_spinner_item, idlist);
        id_p.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.doc1Spinner.setAdapter(id_p);
        id1list = new ArrayList<>(Arrays.asList(id_proff));
        id_p1 = new ArrayAdapter(this, android.R.layout.simple_spinner_item, id1list);
        id_p1.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.doc2Spinner.setAdapter(id_p1);
        id2list = new ArrayList<>(Arrays.asList(id_proff));
        id_p2 = new ArrayAdapter(this, android.R.layout.simple_spinner_item, id2list);
        id_p2.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.doc3Spinner.setAdapter(id_p2);

        mRecyclerview = findViewById(R.id.myrecycler);

        storedatta = new ArrayList<SetGetJsonData>();
        RecyclerView.LayoutManager lm = new LinearLayoutManager(this);
        mRecyclerview.setLayoutManager(lm);
        mRecyclerview.addOnItemTouchListener(new RecyclerItemClickListener(FamilyMemberDetailsActivity.this, FamilyMemberDetailsActivity.this));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
//        bitmap = (Bitmap) data.getExtras().get("data");
//        activityDetailsOfMyFamilyMemberBinding.imgCapture.setImageBitmap(bitmap);
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == 1) {
                onSelectFromGalleryResult(data);
                converttobase64gallary(data);
                picFlag = 1;
            } else if (requestCode == 0) {
                onCaptureImageResult(data);
                converttobase64img(data);
                picFlag = 1;
            } else if (requestCode == 2) {
                onSelectFromGalleryResult1(data);
                converttobase64gallary1(data);
                picFlag = 1;
            } else if (requestCode == 3) {
                onCaptureImageResult1(data);
                converttobase64img1(data);
                picFlag = 1;
            } else if (requestCode == 4) {
                onSelectFromGalleryResult2(data);
                converttobase64gallary2(data);
                picFlag = 1;
            } else if (requestCode == 5) {
                onCaptureImageResult2(data);
                converttobase64img2(data);
                picFlag = 1;
            }

        }
    }

    private void converttobase64img(Intent data) {
        Bitmap thumbnail = (Bitmap) data.getExtras().get("data");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        thumbnail.compress(Bitmap.CompressFormat.JPEG, 90, bytes);
        byte[] imageBytes = bytes.toByteArray();
        firstimage = Base64.encodeToString(imageBytes, Base64.DEFAULT);
        Log.d("extension", ext);
        Log.d("selected value", doc1_item);
        image_extn = firstimage + "_" + ext + "_" + doc1_item;
        Log.d("camerabase64", firstimage);
        Log.d("withextension", image_extn);
    }

    private void converttobase64img1(Intent data) {
        Bitmap thumbnail = (Bitmap) data.getExtras().get("data");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        thumbnail.compress(Bitmap.CompressFormat.JPEG, 90, bytes);
        byte[] imageBytes = bytes.toByteArray();
        firstimage1 = Base64.encodeToString(imageBytes, Base64.DEFAULT);
        image_extn1 = firstimage1 + "_" + ext1 + "_" + doc2_item;
        Log.d("camerabase641", image_extn1);
    }

    private void converttobase64img2(Intent data) {
        Bitmap thumbnail = (Bitmap) data.getExtras().get("data");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        thumbnail.compress(Bitmap.CompressFormat.JPEG, 90, bytes);
        byte[] imageBytes = bytes.toByteArray();
        firstimage2 = Base64.encodeToString(imageBytes, Base64.DEFAULT);
        image_extn2 = firstimage2 + "_" + ext2 + "_" + doc3_item;
        Log.d("camerabase642", image_extn2);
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
        firstimage = Base64.encodeToString(imageBytes, Base64.DEFAULT);
        Log.d("firstgallary", firstimage);
        image_extn = firstimage + "_" + ext + "_" + doc1_item;
        Log.d("camerabase641", image_extn);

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
        firstimage1 = Base64.encodeToString(imageBytes, Base64.DEFAULT);
        Log.d("firstgallary", firstimage1);
        image_extn1 = firstimage1 + "_" + ext1 + "_" + doc2_item;
        Log.d("camerabase641", image_extn1);

    }

    private void converttobase64gallary2(Intent data) {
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
        firstimage2 = Base64.encodeToString(imageBytes, Base64.DEFAULT);
        Log.d("firstgallary", firstimage2);
        image_extn2 = firstimage2 + "_" + ext2 + "_" + doc3_item;
        Log.d("camerabase641", image_extn2);

    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case Utility.MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    if (userChoosenTask.equals("Take Photo"))
                        cameraIntent();
                    else if (userChoosenTask.equals("Choose from Library"))
                        galleryIntent();
                    else if (userChoosenTask.equals("pdf"))
                        filetaker();
                    else if (userChoosenTask1.equals("Take Photo"))
                        cameraIntent1();
                    else if (userChoosenTask1.equals("Choose from Library"))
                        galleryIntent1();
                    else if (userChoosenTask1.equals("pdf"))
                        filetaker1();
                    else if (userChoosenTask2.equals("Take Photo"))
                        cameraIntent2();
                    else if (userChoosenTask2.equals("Choose from Library"))
                        galleryIntent2();
                    else if (userChoosenTask2.equals("pdf"))
                        filetaker2();
                } else {
                    //code for deny
                }
                break;
        }
    }

    private void onclick() {
        binding.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
        binding.imgHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(FamilyMemberDetailsActivity.this, CandidateDashboardActivity.class);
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
        binding.imgTake.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//
                selectImage();


            }


        });
        binding.img1Take.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectImage1();
            }
        });
        binding.img2Take.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectImage2();
            }
        });

        binding.relationSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                item = parent.getItemAtPosition(position).toString();


            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
//
        binding.partSubmitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//
                if (binding.nameEdittext.getText().toString().equals("") && binding.proffessionEdittext.getText().toString().equals("")) {
                    Toast.makeText(FamilyMemberDetailsActivity.this, "please fill the name and profession details  ", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (item.equals("please select an item")) {
                    Toast.makeText(FamilyMemberDetailsActivity.this, "Please select the name of family member", Toast.LENGTH_SHORT).show();
                    return;
                } else {
                    jsonArray = new JSONArray();
                    SetGet sg = new SetGet();
                    if (arlist.size()>0){
                        for (int k=0;k<arlist.size();k++){
                            if (arlist.get(k).getRelation().equals(item)){
                                existanceStatus=false;
                                newEntryStatus=false;
                                Log.d("insidefor", String.valueOf(existanceStatus));
                                Log.d("exists","if");
                                Toast.makeText(getApplicationContext(), item+" details has been already uploaded", Toast.LENGTH_SHORT).show();
                                break;
                            }else{
                                //existanceStatus=true;
                                newEntryStatus=true;

                            }

                        }

                    }

                    sg.setRelation(item);
                    sg.setName(binding.nameEdittext.getText().toString());
                    sg.setProffession(binding.proffessionEdittext.getText().toString());
                    if (existanceStatus || isEdited||newEntryStatus){
                        isEdited=false;
                        newEntryStatus=false;
                        Log.d("exists","if arraylist");
                        Log.d("isedited", String.valueOf(isEdited));
                        Log.d("newEntryStatus", String.valueOf(newEntryStatus));
                        Log.d("exists", String.valueOf(existanceStatus));
                        arlist.add(sg);
                    }
//                    if (isEdited){
//                        arlist.add(sg);
//                    }
                    Log.d("arraylist", String.valueOf(arlist));

                    if (arlist.size() > 0) {
                        binding.llAdd.setVisibility(View.VISIBLE);

                    }
                    SetGetJsonData sjd = new SetGetJsonData(item, binding.nameEdittext.getText().toString(), binding.proffessionEdittext.getText().toString());
                    storedatta.add(sjd);
                    outerObject = new JSONObject();
                   // jsonArray = new JSONArray();
                    try {
                        for (int i = 0; i < storedatta.size(); i++) {
                            jsonArray.put(storedatta.get(i).getJSONObject());
                            outerObject.put("FamilyMemberList", jsonArray);
                            Log.d("data3", String.valueOf(outerObject));
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }


                    mRecyclerview.setAdapter(new CustomAdapter(arlist, c));
                    aa.remove(item);
                    aa.notifyDataSetChanged();
                    binding.relationSpinner.setSelection(0);
                    binding.nameEdittext.setText("");
                    binding.proffessionEdittext.setText("");
                    binding.relationSpinner.setEnabled(true);
                }


            }
        });

        binding.detailssubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                appDatabase.CIFDao().insert(new CIF_Option_Model(2,"Edit Family Information"));
                if (editFlag==0){
                    if (picFlag==1) {
                        family_details_submit(family_details_url);
                    }else {
                        Toast.makeText(FamilyMemberDetailsActivity.this,"Atleast one Image is mandatory",Toast.LENGTH_LONG).show();
                    }
                }else {
                    family_details_Edit_submit();
                }
            }
        });
        binding.doc1Spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                doc1_item = parent.getItemAtPosition(position).toString();
                //((TextView) parent.getChildAt(0)).setTextSize(5);
                if (doc1_item.equals("please select")) {
                    binding.imgTake.setVisibility(View.GONE);
                    binding.anotherPic1Edittext.setVisibility(View.GONE);
                } else if (doc1_item.equals("Passport")) {
                    binding.anotherPic1Edittext.setVisibility(View.GONE);
                    binding.imgTake.setVisibility(View.VISIBLE);
                } else if (doc1_item.equals("VoterCard")) {
                    binding.anotherPic1Edittext.setVisibility(View.GONE);
                    binding.imgTake.setVisibility(View.VISIBLE);
                } else if (doc1_item.equals("DrivingLicence")) {
                    binding.anotherPic1Edittext.setVisibility(View.GONE);
                    binding.imgTake.setVisibility(View.VISIBLE);
                } else if (doc1_item.equals("PANCard")) {
                    binding.anotherPic1Edittext.setVisibility(View.GONE);
                    binding.imgTake.setVisibility(View.VISIBLE);
                } else if (doc1_item.equals("AnyOther")) {
                    p = 1;
                    binding.anotherPic1Edittext.setVisibility(View.VISIBLE);
                    binding.imgTake.setVisibility(View.VISIBLE);
                } else {
                    binding.imgTake.setVisibility(View.VISIBLE);
                    binding.anotherPic1Edittext.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        binding.doc2Spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                doc2_item = parent.getItemAtPosition(position).toString();
                //((TextView) parent.getChildAt(0)).setTextSize(5);
                if (doc2_item.equals("please select")) {
                    binding.img1Take.setVisibility(View.GONE);
                    binding.anotherPic2Edittext.setVisibility(View.GONE);
                } else if (doc2_item.equals("Passport")) {
                    binding.anotherPic2Edittext.setVisibility(View.GONE);
                    binding.img1Take.setVisibility(View.VISIBLE);
                } else if (doc2_item.equals("VoterCard")) {
                    binding.anotherPic2Edittext.setVisibility(View.GONE);
                    binding.img1Take.setVisibility(View.VISIBLE);
                } else if (doc2_item.equals("DrivingLicence")) {
                    binding.anotherPic2Edittext.setVisibility(View.GONE);
                    binding.img1Take.setVisibility(View.VISIBLE);
                } else if (doc2_item.equals("PANCard")) {
                    binding.anotherPic2Edittext.setVisibility(View.GONE);
                    binding.img1Take.setVisibility(View.VISIBLE);
                } else if (doc2_item.equals("AnyOther")) {
                    p = 1;
                    binding.anotherPic2Edittext.setVisibility(View.VISIBLE);
                    binding.img1Take.setVisibility(View.VISIBLE);
                } else {
                    binding.img1Take.setVisibility(View.VISIBLE);
                    binding.anotherPic2Edittext.setVisibility(View.GONE);
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        binding.doc3Spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                doc3_item = parent.getItemAtPosition(position).toString();
                // ((TextView) parent.getChildAt(0)).setTextSize(5);
                if (doc3_item.equals("please select")) {
                    binding.img2Take.setVisibility(View.GONE);
                } else if (doc3_item.equals("Passport")) {
                    binding.anotherPic3Edittext.setVisibility(View.GONE);
                    binding.img2Take.setVisibility(View.VISIBLE);
                } else if (doc3_item.equals("VoterCard")) {
                    binding.anotherPic3Edittext.setVisibility(View.GONE);
                    binding.img2Take.setVisibility(View.VISIBLE);
                } else if (doc3_item.equals("DrivingLicence")) {
                    binding.anotherPic3Edittext.setVisibility(View.GONE);
                    binding.img2Take.setVisibility(View.VISIBLE);
                } else if (doc3_item.equals("PANCard")) {
                    binding.anotherPic3Edittext.setVisibility(View.GONE);
                    binding.img2Take.setVisibility(View.VISIBLE);
                } else if (doc3_item.equals("AnyOther")) {
                    p = 1;
                    binding.anotherPic3Edittext.setVisibility(View.VISIBLE);
                    binding.img2Take.setVisibility(View.VISIBLE);
                } else {
                    binding.img2Take.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

    }

    private void family_details_submit(String url) {
        final ProgressDialog progressDialog = new ProgressDialog(FamilyMemberDetailsActivity.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();


        AndroidNetworking.upload(Api.sFamilyNDocs)
                .addMultipartParameter("FamilyMemberList", String.valueOf(outerObject))
                .addMultipartParameter("CandidateID", prefManager.getLoginId())
                .addMultipartParameter("File1", image_extn)
                .addMultipartParameter("File2", image_extn1)
                .addMultipartParameter("File3", image_extn2)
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
                        Log.e(TAG, "FAMILY_DETAILS_URL: "+response);
                        JSONObject ob = response;
                        String s1 = ob.optString("responseCode");
                        if (s1.equals("1")) {
                        /*  Intent intent=new Intent(FamilyMemberDetailsActivity.this,EducationalInformation.class);
                            startActivity(intent);*/
                            successAlert();

                        }

                    }

                    @Override
                    public void onError(ANError anError) {
                        progressDialog.dismiss();
                        Log.e(TAG, "FAMILY_DETAILS_URL: "+String.valueOf(anError));
                    }
                });

        /*AndroidNetworking.upload(url)
                .addMultipartParameter("FamilyMemberList", String.valueOf(outerObject))
                .addMultipartParameter("CandidateID", prefManager.getCandidateId())
                .addMultipartParameter("File1", image_extn)
                .addMultipartParameter("File2", image_extn1)
                .addMultipartParameter("File3", image_extn2)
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
                  *//*  Intent intent=new Intent(FamilyMemberDetailsActivity.this,EducationalInformation.class);
                    startActivity(intent);*//*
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

    private void selectImage() {
        final CharSequence[] items = {"Take Photo", "Choose from Library", "PDF",
                "Cancel"};
        AlertDialog.Builder builder = new AlertDialog.Builder(FamilyMemberDetailsActivity.this);
        builder.setTitle("Add Photo!");
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int item) {
                boolean result = Utility.checkPermission(FamilyMemberDetailsActivity.this);
                if (items[item].equals("Take Photo")) {
                    userChoosenTask = "Take Photo";
                    if (result)
                        cameraIntent();
                } else if (items[item].equals("Choose from Library")) {
                    userChoosenTask = "Choose from Library";
                    if (result)
                        galleryIntent();
                } else if (items[item].equals("PDF")) {
                    userChoosenTask = "pdf";
                    if (result){
                        //PDFPickerdialog();
                    }

                    //filetaker();
                } else if (items[item].equals("Cancel")) {
                    dialog.dismiss();
                }
            }
        });
        builder.show();
    }


    private void selectImage1() {
        final CharSequence[] items = {"Take Photo", "Choose from Library", "PDF",
                "Cancel"};
        AlertDialog.Builder builder = new AlertDialog.Builder(FamilyMemberDetailsActivity.this);
        builder.setTitle("Add Photo!");
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int item) {
                boolean result = Utility.checkPermission(FamilyMemberDetailsActivity.this);
                if (items[item].equals("Take Photo")) {
                    userChoosenTask1 = "Take Photo";
                    if (result)
                        cameraIntent1();
                } else if (items[item].equals("Choose from Library")) {
                    userChoosenTask1 = "Choose from Library";
                    if (result)
                        galleryIntent1();
                } else if (items[item].equals("PDF")) {
                    userChoosenTask1 = "pdf";
                    if (result){
                        //PDF1Pickerdialog();
                    }

                    //filetaker1();
                } else if (items[item].equals("Cancel")) {
                    dialog.dismiss();
                }
            }
        });
        builder.show();
    }

    private void selectImage2() {
        final CharSequence[] items = {"Take Photo", "Choose from Library", "PDF",
                "Cancel"};
        AlertDialog.Builder builder = new AlertDialog.Builder(FamilyMemberDetailsActivity.this);
        builder.setTitle("Add Photo!");
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int item) {
                boolean result = Utility.checkPermission(FamilyMemberDetailsActivity.this);
                if (items[item].equals("Take Photo")) {
                    userChoosenTask2 = "Take Photo";
                    if (result)
                        cameraIntent2();
                } else if (items[item].equals("Choose from Library")) {
                    userChoosenTask2 = "Choose from Library";
                    if (result)
                        galleryIntent2();
                } else if (items[item].equals("PDF")) {
                    userChoosenTask2 = "pdf";
                    if (result){
                        //PDF2Pickerdialog();
                    }

                    //filetaker2();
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

    private void cameraIntent2() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, 5);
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

    private void galleryIntent2() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);//
        startActivityForResult(Intent.createChooser(intent, "Select File"), 4);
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
        binding.imgCap1.setImageBitmap(bm);
        id_p1.remove(doc1_item);
        id_p1.notifyDataSetChanged();
        binding.doc2Spinner.setSelection(0);
        binding.doc1Spinner.setEnabled(false);
        binding.imgTake.setEnabled(false);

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
        binding.imgCap1.setImageBitmap(thumbnail);
        id_p1.remove(doc1_item);
        id_p1.notifyDataSetChanged();
        binding.doc2Spinner.setSelection(0);
        binding.doc1Spinner.setEnabled(false);
        binding.imgTake.setEnabled(false);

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
        binding.imgCap2.setImageBitmap(bm);
        id_p2.remove(doc1_item);
        id_p2.remove(doc2_item);
        id_p2.notifyDataSetChanged();
        binding.doc3Spinner.setSelection(0);

        binding.doc2Spinner.setEnabled(false);
        binding.img1Take.setEnabled(false);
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
        binding.imgCap2.setImageBitmap(thumbnail);
        id_p2.remove(doc1_item);
        id_p2.remove(doc2_item);
        id_p2.notifyDataSetChanged();
        binding.doc3Spinner.setSelection(0);

        binding.doc2Spinner.setEnabled(false);
        binding.img1Take.setEnabled(false);

        //activityDetailsOfMyFamilyMemberBinding.pdfPic2.setText("");
    }

    @SuppressWarnings("deprecation")
    private void onSelectFromGalleryResult2(Intent data) {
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
        ext2 = filepath.substring(filepath.lastIndexOf("."));
        Log.d("extension", ext2);
        binding.imgCap3.setImageBitmap(bm);
        binding.doc3Spinner.setEnabled(false);
        binding.img2Take.setEnabled(false);
        // activityDetailsOfMyFamilyMemberBinding.pdfPic3.setText("");
    }

    private void onCaptureImageResult2(Intent data) {
        Bitmap thumbnail = (Bitmap) data.getExtras().get("data");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        thumbnail.compress(Bitmap.CompressFormat.JPEG, 90, bytes);
        File destination = new File(Environment.getExternalStorageDirectory(),
                System.currentTimeMillis() + ".jpg");
        String filepath = destination.getPath();
        ext2 = filepath.substring(filepath.lastIndexOf("."));
        Log.d("extension", ext2);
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
        binding.imgCap3.setImageBitmap(thumbnail);
        binding.doc3Spinner.setEnabled(false);
        binding.img2Take.setEnabled(false);
        //activityDetailsOfMyFamilyMemberBinding.pdfPic3.setText("");
    }

    private void filetaker() {
        Intent chooseFile = new Intent(Intent.ACTION_GET_CONTENT);
        chooseFile.setType("*/*");
        chooseFile = Intent.createChooser(chooseFile, "Choose a file");
        startActivityForResult(chooseFile, 11);
    }

    private void oncapturepdf(Intent data) {
        fileUri = data.getData();
        filePath = fileUri.getPath();
        //activityDetailsOfMyFamilyMemberBinding.pdfPic1.setText(filePath);
        binding.imgCap1.setImageDrawable(null);
    }

    private void filetaker1() {
        Intent chooseFile = new Intent(Intent.ACTION_GET_CONTENT);
        chooseFile.setType("*/*");
        chooseFile = Intent.createChooser(chooseFile, "Choose a file");
        startActivityForResult(chooseFile, 12);
    }

    private void oncapturepdf1(Intent data) {
        fileUri = data.getData();
        filePath = fileUri.getPath();
        //activityDetailsOfMyFamilyMemberBinding.pdfPic2.setText(filePath);
        binding.imgCap2.setImageDrawable(null);
    }

    private void filetaker2() {
        Intent chooseFile = new Intent(Intent.ACTION_GET_CONTENT);
        chooseFile.setType("*/*");
        chooseFile = Intent.createChooser(chooseFile, "Choose a file");
        startActivityForResult(chooseFile, 13);
    }

    private void oncapturepdf2(Intent data) {
        fileUri = data.getData();
        filePath = fileUri.getPath();
        //activityDetailsOfMyFamilyMemberBinding.pdfPic3.setText(filePath);
        binding.imgCap3.setImageDrawable(null);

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

                    firstimage = Base64.encodeToString(bytes, Base64.DEFAULT);
                    Log.d("encodedstring", firstimage);
                    image_extn = firstimage + "_" + ext + "_" + doc1_item;
                    Log.d("camerabase64", firstimage);
                    Log.d("withextension", image_extn);
                    binding.imgCap1.setImageResource(R.drawable.pdf);
                    picFlag=1;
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

                    firstimage1 = Base64.encodeToString(bytes, Base64.DEFAULT);
                    Log.d("encodedstring", firstimage1);
                    image_extn1 = firstimage1 + "_" + ext1 + "_" + doc2_item;
                    binding.imgCap2.setImageResource(R.drawable.pdf);
                    picFlag=1;
                }
            }
        });
        dialog.show();
    }*/

    /*private void PDF2Pickerdialog() {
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
                    ext2 = filepath.substring(filepath.lastIndexOf("."));
                    Log.d("extension", ext2);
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

                    firstimage2 = Base64.encodeToString(bytes, Base64.DEFAULT);
                    Log.d("encodedstring", firstimage2);
                    image_extn2 = firstimage2 + "_" + ext2 + "_" + doc3_item;
                    binding.imgCap3.setImageResource(R.drawable.pdf);
                    picFlag=1;
                }
            }
        });
        dialog.show();
    }*/

    private void successAlert() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(FamilyMemberDetailsActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.succes_alert, null);
        dialogBuilder.setView(dialogView);
        LinearLayout llAddMore = dialogView.findViewById(R.id.llAddMore);
        TextView tvYes = dialogView.findViewById(R.id.tvYes);
        TextView tvNo = dialogView.findViewById(R.id.tvNo);
        LinearLayout llContinue = dialogView.findViewById(R.id.llContinue);
        tvNo.setVisibility(View.GONE);
        llContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alerDialog1.dismiss();

                if (editFlag==0) {
                    Intent intent = new Intent(FamilyMemberDetailsActivity.this, EducationalInformation.class);
                    startActivity(intent);
                    finish();
                }else {
                    Intent intent = new Intent(FamilyMemberDetailsActivity.this, CandidateDashboardActivity.class);
                    startActivity(intent);
                    finish();
                }


            }
        });


        TextView tvSucces = dialogView.findViewById(R.id.tvSucces);
        tvSucces.setText("Your Family Details Information has been saved successfully. ");


        llContinue.setVisibility(View.VISIBLE);
        llAddMore.setVisibility(View.GONE);
        TextView tvContinue = dialogView.findViewById(R.id.tvContinue);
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
        final ProgressDialog progressBar = new ProgressDialog(FamilyMemberDetailsActivity.this);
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

                        try {
                            progressBar.dismiss();
                            Log.e(TAG, "GET_RESET_CIF: "+response.toString(4));
                            JSONObject job1 = response;
                            Log.e("response12", "@@@@@@" + job1);
                            String responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {
                                Intent intent = new Intent(FamilyMemberDetailsActivity.this, CandidateDashboardActivity.class);
                                startActivity(intent);
                                finish();
                            } else {


                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                            //Toast.makeText(SalaryActivity.this, "Volly Error", Toast.LENGTH_LONG).show();
                        }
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

                                Intent intent = new Intent(FamilyMemberDetailsActivity.this, CandidateDashboardActivity.class);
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
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/Case/CheckavAilable?ID=" + prefManager.getCandidateId() + "&Type=1";
        Log.d("residancelist", surl);
        final ProgressDialog progressBar = new ProgressDialog(FamilyMemberDetailsActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        Log.d("clint", "1");

        AndroidNetworking.get(Api.sCheckavAilable)
                .addQueryParameter("ID", prefManager.getLoginId())
                .addQueryParameter("Type", "1")
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                             Log.e(TAG, "CHECK_AVAILABLE: "+response.toString(4));
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                        progressBar.dismiss();
                        JSONObject job1 = response;
                        //Log.e("response12", "@@@@@@" + job1);
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            candidate_family_details();
                        } else {
                            Intent intent = new Intent(FamilyMemberDetailsActivity.this, EducationalInformation.class);
                            startActivity(intent);
                            finish();
                        }
                        //candidate_family_details();
                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "CHECK_AVAILABLE_onError: "+anError);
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


                                candidate_family_details();


                            } else {


                                Intent intent = new Intent(FamilyMemberDetailsActivity.this, EducationalInformation.class);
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

    private void candidate_family_details() {
        String url = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIF/GetFamilyNDocs?CandidateID=" + prefManager.getCandidateId();
        Log.e("candidate_family", "OLD_API: "+ url);


        final ProgressDialog progressDialog = new ProgressDialog(FamilyMemberDetailsActivity.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        Log.e("candidate_family", "NEW_API: "+Api.sGetFamilyNDocs+"?CandidateID=" + prefManager.getCandidateId());

        AndroidNetworking.get(Api.sGetFamilyNDocs)
                .addQueryParameter("CandidateID", prefManager.getLoginId())
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.e(TAG, "GET_FAMILY_DOCS: "+response.toString(4));
                            progressDialog.dismiss();
                            JSONObject ob = response;
                            boolean responseStatus = ob.optBoolean("responseStatus");
                            if (responseStatus) {
                                editFlag = 1;
                                binding.llAdd.setVisibility(View.VISIBLE);
                                JSONObject ar = ob.optJSONObject("responseData");
                                JSONArray FamilyMemberList = ar.optJSONArray("FamilyMemberList");
                                for (int i = 0; i < FamilyMemberList.length(); i++) {
                                    JSONObject object = FamilyMemberList.optJSONObject(i);
                                    String Relation = object.optString("Relation");
                                    String MemberName = object.optString("MemberName");
                                    String Occupation = object.optString("Occupation");
                                    SetGet setGetJsonData = new SetGet();
                                    setGetJsonData.setRelation(Relation);
                                    setGetJsonData.setName(MemberName);
                                    setGetJsonData.setProffession(Occupation);
                                    arlist.add(setGetJsonData);
                                }
                                customAdapter = new CustomAdapter(arlist, c);
                                mRecyclerview.setAdapter(customAdapter);
                            } else {
                                editFlag = 0;
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "GET_FAMILY_DOCS_onError: "+anError);
                        progressDialog.dismiss();
                    }
                });





       /* StringRequest sr = new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Log.i("response", response);
                    progressDialog.dismiss();
                    JSONObject ob = new JSONObject(response);
                    boolean responseStatus = ob.optBoolean("responseStatus");
                    if (responseStatus) {
                        editFlag = 1;
                        binding.llAdd.setVisibility(View.VISIBLE);

                        JSONObject ar = ob.optJSONObject("responseData");
                        JSONArray FamilyMemberList = ar.optJSONArray("FamilyMemberList");
                        for (int i = 0; i < FamilyMemberList.length(); i++) {
                            JSONObject object = FamilyMemberList.optJSONObject(i);
                            String Relation = object.optString("Relation");
                            String MemberName = object.optString("MemberName");
                            String Occupation = object.optString("Occupation");
                            SetGet setGetJsonData = new SetGet();
                            setGetJsonData.setRelation(Relation);
                            setGetJsonData.setName(MemberName);
                            setGetJsonData.setProffession(Occupation);
                            arlist.add(setGetJsonData);

                        }
                        customAdapter = new CustomAdapter(arlist, c);
                        mRecyclerview.setAdapter(customAdapter);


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
                Toast.makeText(FamilyMemberDetailsActivity.this, "Server Error", Toast.LENGTH_SHORT).show();
            }
        });
        Volley.newRequestQueue(getApplicationContext()).add(sr);*/
    }

    @Override
    public void onItemClick(View childView, int position) {
        binding.nameEdittext.setText(arlist.get(position).getName());
        String realation = arlist.get(position).getRelation();
        binding.proffessionEdittext.setText(arlist.get(position).getProffession());
        arlist.remove(position);
        customAdapter.notifyDataSetChanged();
        if (!mlist.contains(realation)){
            mlist.add(realation);
            int pos = mlist.indexOf(realation);
            binding.relationSpinner.setSelection(pos);
            binding.relationSpinner.setEnabled(false);
            isEdited=true;
        }else{
            int pos = mlist.indexOf(realation);
            binding.relationSpinner.setSelection(pos);
            binding.relationSpinner.setEnabled(false);
            isEdited=true;

        }


    }

    @Override
    public void onItemLongPress(View childView, int position) {

    }

    private void family_details_Edit_submit() {
        String url = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIF/UpdateFamilyNDocs";
        final ProgressDialog progressDialog = new ProgressDialog(FamilyMemberDetailsActivity.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();
        String familyMember=Util.getFreshValue(String.valueOf(outerObject));

        //sUpdateFamilyNDocs

        AndroidNetworking.upload(Api.sUpdateFamilyNDocs)
                .addMultipartParameter("FamilyMemberList", familyMember)
                .addMultipartParameter("CandidateID", prefManager.getLoginId())
                .addMultipartParameter("File1", image_extn)
                .addMultipartParameter("File2", image_extn1)
                .addMultipartParameter("File3", image_extn2)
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
                        Log.e(TAG,"FAMILY_DETAILS_EDIT: "+response);
                        JSONObject ob = response;
                        String s1 = ob.optString("responseCode");
                        if (s1.equals("1")) {
                        /*  Intent intent=new Intent(FamilyMemberDetailsActivity.this,EducationalInformation.class);
                        startActivity(intent);*/
                            successAlert();
                        }

                    }

                    @Override
                    public void onError(ANError anError) {
                        progressDialog.dismiss();
                        Log.e(TAG,"FAMILY_DETAILS_EDIT_onError: "+String.valueOf(anError));
                    }
                });

        /*AndroidNetworking.upload(url)
                .addMultipartParameter("FamilyMemberList", familyMember)
                .addMultipartParameter("CandidateID", prefManager.getCandidateId())
                .addMultipartParameter("File1", image_extn)
                .addMultipartParameter("File2", image_extn1)
                .addMultipartParameter("File3", image_extn2)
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
                  *//*  Intent intent=new Intent(FamilyMemberDetailsActivity.this,EducationalInformation.class);
                    startActivity(intent);*//*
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

    public static class Utility {
        public static final int MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE = 123;

        @TargetApi(Build.VERSION_CODES.JELLY_BEAN)
        public static boolean checkPermission(final Context context) {
            int currentAPIVersion = Build.VERSION.SDK_INT;
            if (currentAPIVersion >= Build.VERSION_CODES.M) {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    if (ActivityCompat.shouldShowRequestPermissionRationale((Activity) context, Manifest.permission.READ_EXTERNAL_STORAGE)) {
                        AlertDialog.Builder alertBuilder = new AlertDialog.Builder(context);
                        alertBuilder.setCancelable(true);
                        alertBuilder.setTitle("Permission necessary");
                        alertBuilder.setMessage("External storage permission is necessary");
                        alertBuilder.setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                            @TargetApi(Build.VERSION_CODES.JELLY_BEAN)
                            public void onClick(DialogInterface dialog, int which) {
                                ActivityCompat.requestPermissions((Activity) context, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE);
                            }
                        });
                        AlertDialog alert = alertBuilder.create();
                        alert.show();
                    } else {
                        ActivityCompat.requestPermissions((Activity) context, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE);
                    }
                    return false;
                } else {
                    return true;
                }
            } else {
                return true;
            }
        }
    }

    @Override
    public void onBackPressed() {
        //super.onBackPressed();
    }
}