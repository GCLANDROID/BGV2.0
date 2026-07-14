package com.geniusbgv.bgv.activity;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.DocumentsContract;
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
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.androidbuts.multispinnerfilter.KeyPairBoolData;
import com.androidbuts.multispinnerfilter.MultiSpinnerSearch;
import com.androidbuts.multispinnerfilter.SpinnerListener;
import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.androidnetworking.interfaces.UploadProgressListener;
//import com.developers.imagezipper.ImageZipper;
import com.geniusbgv.bgv.ImageZipper.ImageZipper;
import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.adapter.DocReportAdapter;
import com.geniusbgv.bgv.model.DeptSpinnerModel;
import com.geniusbgv.bgv.model.DocModel;
import com.geniusbgv.bgv.utility.PrefManager;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class DocUploadActivity extends AppCompatActivity {
    Button btnUpload,btnSave;
    LinearLayout btnChoose;
    AlertDialog alertDialog;
    RecyclerView rvItem;
    ArrayList<DocModel> itemList = new ArrayList<>();
    PrefManager prefManager;
    Spinner spCheckList;
    ArrayList<DeptSpinnerModel> mCheckList = new ArrayList<>();
    ArrayList<String> checkList = new ArrayList<>();
    String checkId = "";
    MultiSpinnerSearch spSubItem;
    ArrayList<DeptSpinnerModel> mSubItemList = new ArrayList<>();
    ArrayList<String> subItemList = new ArrayList<>();
    ArrayList<KeyPairBoolData> subList = new ArrayList<>();
    LinearLayout llSpinner, llEditText;
    String userChoosenTask = "";
    private String encodedImage;
    private Uri imageUri;
    private static final int CAMERA_REQUEST = 1;
    private static final int GALLERY_REQUEST = 2;
    private static final int PDF_REQUEST = 3;
    File file, pdffile;
    private Uri uri;
    TextView tvText;
    ImageView imgPic;
    String candId;
    int fileFlag = 0;
    String checkName = "";
    String docType = "";
    EditText etNumber;
    String count = "";
    ArrayList<String> subDocName = new ArrayList<>();
    String jobcardId;
    String finalFile = "";
    LinearLayout llPD;
    AlertDialog alerDialog1;
    String intFlag;
    ImageView imgBack,imgHome;
    AlertDialog.Builder builder;
    String imageurl;
    int cameraFlag=0;
    File compressedImageFile,dfile;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doc_upload);
        initView();
        setCheck();
        onClick();

    }

    private void initView() {
        btnChoose = (LinearLayout) findViewById(R.id.btnChoose);
        rvItem = (RecyclerView) findViewById(R.id.rvItem);
        LinearLayoutManager layoutManager
                = new LinearLayoutManager(DocUploadActivity.this, LinearLayoutManager.VERTICAL, false);
        rvItem.setLayoutManager(layoutManager);
        prefManager = new PrefManager(DocUploadActivity.this);
        spCheckList = (Spinner) findViewById(R.id.spCheckList);
        //spSubItem = (MultiSpinnerSearch) findViewById(R.id.spSubItem);
        llEditText = (LinearLayout) findViewById(R.id.llEditText);
        llSpinner = (LinearLayout) findViewById(R.id.llSpinner);
        spSubItem.setItems(subList, -1, new SpinnerListener() {

            @Override
            public void onItemsSelected(List<KeyPairBoolData> items) {

                for (int i = 0; i < items.size(); i++) {
                    if (items.get(i).isSelected()) {
                        String itemName = items.get(i).getName();
                        subDocName.add(itemName);
                        String doc = subDocName.toString();
                        docType = doc.replace("[", "").replace("]", "").replaceAll("\\s+", "");
                        count = String.valueOf(subDocName.size());


                    }
                }
            }


        });
        tvText = (TextView) findViewById(R.id.tvText);
        imgPic = (ImageView) findViewById(R.id.imgPic);
        candId = getIntent().getStringExtra("candId");
        etNumber = (EditText) findViewById(R.id.etNumber);
        jobcardId = getIntent().getStringExtra("jobcardId");
        llPD = (LinearLayout) findViewById(R.id.llPD);
        btnUpload = (Button) findViewById(R.id.btnUpload);
        btnSave=(Button)findViewById(R.id.btnSave);
        if (!getIntent().getExtras().equals("")){
            intFlag=getIntent().getStringExtra("intFlag");

        }

      if (!intFlag.equals("1")||intFlag==null){

      }else {
          getItem();
      }
      imgBack=(ImageView)findViewById(R.id.imgBack);
      imgHome=(ImageView)findViewById(R.id.imgHome);
        builder = new AlertDialog.Builder(this);
    }

    private void onClick() {
        btnChoose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                shoeDialog();
            }
        });
        spCheckList.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (i > 0) {
                    checkId = mCheckList.get(i).getItemId();
                    setSubItem(checkId);
                    checkName = mCheckList.get(i).getItemName();

                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        btnUpload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (llSpinner.getVisibility() == View.VISIBLE) {
                    validationForSubItem();
                } else {
                    validationForNonSubItem();
                }
            }
        });
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (itemList.size()>0){
                    successAlert1();
                }else {
                    Toast.makeText(getApplicationContext(),"Please upload document",Toast.LENGTH_LONG).show();
                }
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
                Intent intent=new Intent(getApplicationContext(),ClientDashBoardActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }


    private void shoeDialog() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(DocUploadActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.chhosefile, null);
        dialogBuilder.setView(dialogView);
        alertDialog = dialogBuilder.create();
        alertDialog.setCancelable(true);
        LinearLayout llCamera = (LinearLayout) dialogView.findViewById(R.id.llCamera);
        llCamera.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                cameraIntent();
            }
        });
        LinearLayout llGallery = (LinearLayout) dialogView.findViewById(R.id.llGallery);
        llGallery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                galleryIntent();
            }
        });
        LinearLayout llPDF = (LinearLayout) dialogView.findViewById(R.id.llPDF);
        llPDF.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showPDFChooser();
            }
        });
        LinearLayout llMul = (LinearLayout) dialogView.findViewById(R.id.llMul);
        llMul.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //LongImageCameraActivity.launch(DocUploadActivity.this);
            }
        });
        Window window = alertDialog.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alertDialog.show();
    }

    private void getItem() {
        final ProgressDialog progress = new ProgressDialog(this);
        progress.setMessage("Loading....");
        progress.show();
        progress.setCancelable(false);
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIFDocumets/ManageAllVerificationFile?CandidateID=" + candId;
        Log.d("itemgetApi", surl);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("responseIFBCategory", response);

                               itemList.clear();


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
                                    String VerificationType = obj.optString("VerificationType");
                                    String DocumentType = obj.optString("DocumentType");
                                    String DocumentCount = obj.optString("DocumentCount");
                                    String FullFileName = obj.optString("FullFileName");
                                    DocModel docModel=new DocModel(VerificationType,DocumentType,DocumentCount,FullFileName);
                                    itemList.add(docModel);

                                }
                                progress.dismiss();
                                setAdapter();


                            } else {


                            }

                            // boolean _status = job1.getBoolean("status");


                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(DocUploadActivity.this, "Volly Error", Toast.LENGTH_LONG).show();
                        }

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progress.dismiss();

                Toast.makeText(DocUploadActivity.this, "Something went wrong", Toast.LENGTH_LONG).show();
                Log.e("ert", error.toString());


            }
        }) {

        };
        RequestQueue requestQueue = Volley.newRequestQueue(DocUploadActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                900000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


    }

    private void setAdapter() {
        DocReportAdapter docAdapter = new DocReportAdapter(itemList, DocUploadActivity.this);
        rvItem.setAdapter(docAdapter);
    }


    private void setCheck() {
        final ProgressDialog progress = new ProgressDialog(this);
        progress.setMessage("Loading....");
        progress.show();
        progress.setCancelable(false);
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/Case/VerificationTypeDropDown?loginID=" + prefManager.getLoginId();
        Log.d("officeapi", surl);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("responseIFBCategory", response);

                        mCheckList.clear();
                        checkList.clear();
                        mCheckList.add(new DeptSpinnerModel("0", "0"));
                        checkList.add("----Select----");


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
                                    String VerificationType = obj.optString("VerificationType");
                                    String VerificationID = obj.optString("VerificationID");
                                    checkList.add(VerificationType);
                                    DeptSpinnerModel deptmodel = new DeptSpinnerModel(VerificationID, VerificationType);
                                    mCheckList.add(deptmodel);

                                }
                                progress.dismiss();

                                ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>
                                        (DocUploadActivity.this, android.R.layout.simple_spinner_item,
                                                checkList); //selected item will look like a spinner set from XML
                                spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                                spCheckList.setAdapter(spinnerArrayAdapter);


                            } else {


                            }

                            // boolean _status = job1.getBoolean("status");


                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(DocUploadActivity.this, "Volly Error", Toast.LENGTH_LONG).show();
                        }

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progress.dismiss();

                Toast.makeText(DocUploadActivity.this, "Something went wrong", Toast.LENGTH_LONG).show();
                Log.e("ert", error.toString());


            }
        }) {

        };
        RequestQueue requestQueue = Volley.newRequestQueue(DocUploadActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                900000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


    }


    private void setSubItem(String verId) {

        String surl2 = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/Case/GetSubVerificationTypeDropDown?Verification=" + verId;
        Log.d("configurl", surl2);
        final ProgressDialog progressDialog = new ProgressDialog(DocUploadActivity.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();
        StringRequest stringRequest = new StringRequest(Request.Method.GET, surl2,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("responseconfig", response);
                        progressDialog.dismiss();
                        subItemList.clear();
                        mSubItemList.clear();
                        subList.clear();

                        try {
                            JSONObject job1 = new JSONObject(response);
                            Log.e("responseconfig", "@@@@@@" + job1);
                            String responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {

                                JSONArray responseData = job1.optJSONArray("responseData");
                                for (int i = 1; i < responseData.length(); i++) {
                                    JSONObject obj = responseData.getJSONObject(i);
                                    final String SubVerificationType = obj.optString("SubVerificationType");
                                    final String SubVerificationID = obj.optString("SubVerificationID");

                                    DeptSpinnerModel spModel = new DeptSpinnerModel(SubVerificationID, SubVerificationType);

                                    mSubItemList.add(spModel);


                                }

                                if (mSubItemList.size() > 0) {
                                    llSpinner.setVisibility(View.VISIBLE);
                                    llEditText.setVisibility(View.GONE);
                                } else {
                                    llSpinner.setVisibility(View.GONE);
                                    llEditText.setVisibility(View.VISIBLE);
                                }

                                for (int j = 0; j < mSubItemList.size(); j++) {
                                    KeyPairBoolData h = new KeyPairBoolData();
                                    h.setId(mSubItemList.get(j).getItemId());
                                    h.setName(mSubItemList.get(j).getItemName());
                                    h.setSelected(false);
                                    subList.add(h);
                                }


                            } else {
                                progressDialog.show();
                                llEditText.setVisibility(View.VISIBLE);
                                llSpinner.setVisibility(View.GONE);
                            }


                            // boolean _status = job1.getBoolean("status");


                        } catch (JSONException e) {
                            e.printStackTrace();
                            //  Toast.makeText(EmployeeDashBoardActivity.this, "Volly Error", Toast.LENGTH_LONG).show();
                        }

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                // Toast.makeText(EmployeeDashBoardActivity.this, "volly 2" + error.toString(), Toast.LENGTH_LONG).show();

                Log.e("ert", error.toString());

            }
        }) {

        };
        RequestQueue requestQueue = Volley.newRequestQueue(DocUploadActivity.this);
        requestQueue.add(stringRequest);


    }


    private void cameraIntent() {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "Profile Picture");
        values.put(MediaStore.Images.Media.DESCRIPTION, "From your Camera");
        imageUri = getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
        startActivityForResult(cameraIntent, CAMERA_REQUEST);
    }


    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {
            case CAMERA_REQUEST:

                if (resultCode == Activity.RESULT_OK) {
                    try {
                        try {
                             imageurl = /*"file://" +*/ getRealPathFromURI(imageUri);
                            String[] sep = imageurl.split("/");
                            String filName = sep[5];

                            Date d = new Date();
                            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
                            String currentDateTimeString = sdf.format(d);
                            Date dof = Calendar.getInstance().getTime();
                            SimpleDateFormat df = new SimpleDateFormat("dd-MMM-yyyy");
                            String formattedDate = df.format(dof);
                            String date = formattedDate + currentDateTimeString;
                            finalFile = "DOC_" + date + "_" + filName;


                            Log.d("filename", finalFile);
                            file = new File(imageurl);


                            compressedImageFile = new ImageZipper(DocUploadActivity.this)
                                    .setQuality(100)
                                    .setMaxWidth(300)
                                    .setMaxHeight(300)
                                    .compressToFile(file);

                            long length = file.length();
                            double m = length/1024.0;

                            if (m>1500){
                                dfile=compressedImageFile;
                            }else {
                                dfile=file;
                            }

                            long dfilelength = dfile.length();
                            double dm = dfilelength/1024.0;
                            Log.d("dfilelength", String.valueOf(dm));

                            BitmapFactory.Options o = new BitmapFactory.Options();
                            o.inSampleSize = 2;
                            Bitmap bm = cropToSquare(BitmapFactory.decodeFile(imageurl, o));
                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                            bm.compress(Bitmap.CompressFormat.PNG, 10, baos); //bm is the bitmap object
                            byte[] b = baos.toByteArray();
                            encodedImage = Base64.encodeToString(b, Base64.DEFAULT);
                            Log.d("images", encodedImage);
                            alertDialog.dismiss();
                            tvText.setVisibility(View.GONE);
                            imgPic.setVisibility(View.VISIBLE);
                            imgPic.setImageBitmap(bm);
                            String filename = imageUri.getLastPathSegment();
                            fileFlag = 1;
                            cameraFlag=1;


                            // _pref.saveImage(encodedImage);
                            //saveImage(encodedImage);


                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } catch (OutOfMemoryError e) {
                        e.printStackTrace();
                    }

                }
                break;
            case GALLERY_REQUEST:
                if (resultCode == Activity.RESULT_OK) {
                    InputStream imageStream = null;
                    try {
                        try {
                            uri = data.getData();
                            String filePath = getRealPathFromURIPath(uri, DocUploadActivity.this);
                            String[] sep = filePath.split("/");
                            String filName = sep[5];

                            Date d = new Date();
                            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
                            String currentDateTimeString = sdf.format(d);
                            Date dof = Calendar.getInstance().getTime();
                            SimpleDateFormat df = new SimpleDateFormat("dd-MMM-yyyy");
                            String formattedDate = df.format(dof);
                            String date = formattedDate + currentDateTimeString;
                            finalFile = "DOC_" + date + "_" + filName;


                            Log.d("filename", finalFile);
                            Log.d("filename", filName);
                            file = new File(filePath);
                            compressedImageFile = new ImageZipper(DocUploadActivity.this)
                                    .setQuality(100)
                                    .setMaxWidth(300)
                                    .setMaxHeight(300)
                                    .compressToFile(file);
                            long length = file.length();
                            double m = length/1024.0;

                            if (m>1500){
                                dfile=compressedImageFile;
                            }else {
                                dfile=file;
                            }

                            long dfilelength = dfile.length();
                            double dm = dfilelength/1024.0;
                            Log.d("dfilelength", String.valueOf(dm));


                            //  Log.d(TAG, "filePath=" + filePath);
                            imageStream = getContentResolver().openInputStream(uri);
                            Bitmap bm = cropToSquare(BitmapFactory.decodeStream(imageStream));
                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                            bm.compress(Bitmap.CompressFormat.PNG, 10, baos); //bm is the bitmap object
                            byte[] b = baos.toByteArray();
                            encodedImage = Base64.encodeToString(b, Base64.DEFAULT);
                            alertDialog.dismiss();
                            tvText.setVisibility(View.GONE);
                            imgPic.setVisibility(View.VISIBLE);
                            imgPic.setImageBitmap(bm);
                            String filename = uri.getLastPathSegment();
                            fileFlag = 1;


                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } catch (OutOfMemoryError e) {
                        e.printStackTrace();
                    }

                }
                break;

            case PDF_REQUEST:
                if (requestCode == PDF_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {

                    Uri selectedFileURI = data.getData();
                    pdffile = new File(getRealPDFPathFromURI(selectedFileURI));
                    alertDialog.dismiss();
                    String filePath = getRealPDFPathFromURI(selectedFileURI);
                    String[] sep = filePath.split("/");
                    String filName = sep[5];

                    Date d = new Date();
                    SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
                    String currentDateTimeString = sdf.format(d);
                    Date dof = Calendar.getInstance().getTime();
                    SimpleDateFormat df = new SimpleDateFormat("dd-MMM-yyyy");
                    String formattedDate = df.format(dof);
                    String date = formattedDate + currentDateTimeString;
                    finalFile = "DOC_" + date + "_" + filName;
                    Log.d("filename", finalFile);
                    fileFlag = 2;
                    tvText.setText(finalFile);


                }


                break;

            /*case LongImageCameraActivity.LONG_IMAGE_RESULT_CODE:
                if (resultCode == RESULT_OK && requestCode == LongImageCameraActivity.LONG_IMAGE_RESULT_CODE) {
                    String imageFileName = data.getStringExtra(LongImageCameraActivity.IMAGE_PATH_KEY);
                    Log.d("imageFileName", imageFileName);
                    Bitmap d = BitmapFactory.decodeFile(imageFileName);
                    int newHeight = (int) (d.getHeight() * (512.0 / d.getWidth()));
                    Bitmap putImage = Bitmap.createScaledBitmap(d, 512, newHeight, true);
                    imgPic.setImageBitmap(putImage);
                    file = (File) data.getExtras().get("picture");
                    Log.d("fjjgk", file.toString());

                    try {
                        compressedImageFile = new ImageZipper(DocUploadActivity.this)
                                .setQuality(100)
                                .setMaxWidth(300)
                                .setMaxHeight(300)
                                .compressToFile(file);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                    long length = file.length();
                    double m = length/1024.0;

                    if (m>1500){
                        dfile=compressedImageFile;
                    }else {
                        dfile=file;
                    }

                    long dfilelength = dfile.length();
                    double dm = dfilelength/1024.0;
                    Log.d("dfilelength", String.valueOf(dm));

                    tvText.setVisibility(View.GONE);
                    imgPic.setVisibility(View.VISIBLE);
                    String[] sep = imageFileName.split("/");
                    String filName = sep[6];

                    Date f = new Date();
                    SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
                    String currentDateTimeString = sdf.format(f);
                    Date dof = Calendar.getInstance().getTime();
                    SimpleDateFormat df = new SimpleDateFormat("dd-MMM-yyyy");
                    String formattedDate = df.format(dof);
                    String date = formattedDate + currentDateTimeString;
                    finalFile = "DOC_" + date + "_" + filName;
                    Log.d("filename", finalFile);
                    alertDialog.dismiss();
                    fileFlag = 1;


                }
                break;*/


        }
//LongImageCameraActivity.launch(DocumentManageActivity.this);

    }


    public String getRealPathFromURI(Uri contentUri) {
        String[] proj = {MediaStore.Images.Media.DATA};
        Cursor cursor = managedQuery(contentUri, proj, null, null, null);
        int column_index = cursor
                .getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
        cursor.moveToFirst();
        return cursor.getString(column_index);
    }


    private String getRealPathFromURIPath(Uri contentURI, Activity activity) {
        Cursor cursor = activity.getContentResolver().query(contentURI, null, null, null, null);
        if (cursor == null) {
            return contentURI.getPath();
        } else {
            cursor.moveToFirst();
            int idx = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA);
            return cursor.getString(idx);
        }
    }

    public static Bitmap cropToSquare(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int newWidth = (height > width) ? width : height;
        int newHeight = (height > width) ? height - (height - width) : height;
        int cropW = (width - height) / 2;
        cropW = (cropW < 0) ? 0 : cropW;
        int cropH = (height - width) / 2;
        cropH = (cropH < 0) ? 0 : cropH;
        Bitmap cropImg = Bitmap.createBitmap(bitmap, cropW, cropH, newWidth, newHeight);

        return cropImg;
    }

    private void showPDFChooser() {
        Intent intent = new Intent();
        intent.setType("application/pdf");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Pdf"), PDF_REQUEST);


    }

    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    private String getRealPDFPathFromURI(Uri contentURI) {
        final String id = DocumentsContract.getDocumentId(contentURI);
        final Uri contentUri = ContentUris.withAppendedId(
                Uri.parse("content://downloads/public_downloads"), Long.valueOf(id));

        String[] projection = {MediaStore.Images.Media.DATA};
        Cursor cursor = getContentResolver().query(contentUri, projection, null, null, null);
        int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
        cursor.moveToFirst();
        return cursor.getString(column_index);

    }

    private void galleryIntent() {
        Intent openGalleryIntent = new Intent(Intent.ACTION_PICK);
        openGalleryIntent.setType("image/*");
        startActivityForResult(openGalleryIntent, GALLERY_REQUEST);

    }

    private void postFunctionForImage() {
        File sendFile;
        String countable;
        if (llSpinner.getVisibility() == View.VISIBLE) {
            countable = count;
        } else {
            countable = etNumber.getText().toString();
        }

        sendFile=dfile;




        AndroidNetworking.upload("https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIFDocumets/CIFDocumentEntry")
                .addMultipartParameter("CandidateID", candId)
                .addMultipartParameter("JobCardID", jobcardId)
                .addMultipartParameter("UploadedBy", prefManager.getLoginId())
                .addMultipartParameter("VerificationType", checkName)
                .addMultipartParameter("DocumentType", docType)
                .addMultipartParameter("DocumentCount", countable)
                .addMultipartParameter("FullFileName", finalFile)
                .addMultipartFile("image", sendFile)
                .setPercentageThresholdForCancelling(30)
                .setTag("uploadTest")
                .setPriority(Priority.HIGH)
                .build()
                .setUploadProgressListener(new UploadProgressListener() {
                    @Override
                    public void onProgress(long bytesUploaded, long totalBytes) {
                        llPD.setVisibility(View.VISIBLE);
                        btnUpload.setVisibility(View.GONE);


                    }
                })
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {


                        JSONObject job1 = response;
                        Log.e("response12", "@@@@@@" + job1);
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");

                        if (responseStatus) {

                            llPD.setVisibility(View.VISIBLE);
                            btnUpload.setVisibility(View.GONE);
                            successAlert();
                            if (cameraFlag==1) {
                                deleteImage(imageurl);
                            }else {

                            }

                        } else {
                            llPD.setVisibility(View.GONE);
                            btnUpload.setVisibility(View.VISIBLE);
                            Toast.makeText(getApplicationContext(), responseText, Toast.LENGTH_LONG).show();

                        }


                        // boolean _status = job1.getBoolean("status");



                    }

                    @Override
                    public void onError(ANError error) {
                        // handle error
                        Log.e("errt", String.valueOf(error));
                        llPD.setVisibility(View.GONE);
                        btnUpload.setVisibility(View.VISIBLE);
                        Toast.makeText(getApplicationContext(), "Something went wrong,Please try again", Toast.LENGTH_LONG).show();
                    }
                });


    }

    private void postFunctionForPDF() {

        String countable;
        if (llSpinner.getVisibility() == View.VISIBLE) {
            countable = count;
        } else {
            countable = etNumber.getText().toString();
        }

        AndroidNetworking.upload("https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIFDocumets/CIFDocumentEntry")
                .addMultipartParameter("CandidateID", candId)
                .addMultipartParameter("JobCardID", jobcardId)
                .addMultipartParameter("UploadedBy", prefManager.getLoginId())
                .addMultipartParameter("VerificationType", checkName)
                .addMultipartParameter("DocumentType", docType)
                .addMultipartParameter("DocumentCount", countable)
                .addMultipartParameter("FullFileName", finalFile)
                .addMultipartFile("pdf", pdffile)
                .setPercentageThresholdForCancelling(70)
                .setTag("uploadTest")
                .setPriority(Priority.HIGH)
                .build()
                .setUploadProgressListener(new UploadProgressListener() {
                    @Override
                    public void onProgress(long bytesUploaded, long totalBytes) {
                        llPD.setVisibility(View.VISIBLE);
                        btnUpload.setVisibility(View.GONE);


                    }
                })
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {


                        JSONObject job1 = response;
                        Log.e("response12", "@@@@@@" + job1);
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");

                        if (responseStatus) {
                            String responseData = job1.optString("responseData");
                            llPD.setVisibility(View.VISIBLE);
                            btnUpload.setVisibility(View.GONE);
                            successAlert();

                        } else {
                            llPD.setVisibility(View.GONE);
                            btnUpload.setVisibility(View.VISIBLE);
                            Toast.makeText(getApplicationContext(), responseText, Toast.LENGTH_LONG).show();

                        }


                        // boolean _status = job1.getBoolean("status");


                        // do anything with response
                    }

                    @Override
                    public void onError(ANError error) {
                        // handle error
                        Log.e("errt", String.valueOf(error));
                        llPD.setVisibility(View.GONE);
                        btnUpload.setVisibility(View.VISIBLE);
                        Toast.makeText(getApplicationContext(), "Something went wrong,Please try again", Toast.LENGTH_LONG).show();
                    }
                });


    }

    private void validationForSubItem() {
        if (!checkName.equals("")) {
            if (!docType.equals("")) {
                if (!finalFile.equals("")) {
                    if (fileFlag == 1) {
                        postFunctionForImage();
                    } else {
                        postFunctionForPDF();
                    }

                } else {
                    Toast.makeText(getApplicationContext(), "Please attach file", Toast.LENGTH_LONG).show();
                }


            } else {
                Toast.makeText(getApplicationContext(), "Please select Document Type", Toast.LENGTH_LONG).show();
            }

        } else {
            Toast.makeText(getApplicationContext(), "Please select Check Item", Toast.LENGTH_LONG).show();
        }

    }


    private void validationForNonSubItem() {
        if (!checkName.equals("")) {
            if (etNumber.getText().toString().length() > 0) {
                if (!finalFile.equals("")) {
                    if (fileFlag == 1) {
                        postFunctionForImage();
                    } else {
                        postFunctionForPDF();
                    }

                } else {
                    Toast.makeText(getApplicationContext(), "Please attach file", Toast.LENGTH_LONG).show();
                }

            } else {
                Toast.makeText(getApplicationContext(), "Please provide no. of documents present(Scale of 1-5). ", Toast.LENGTH_LONG).show();
            }

        } else {
            Toast.makeText(getApplicationContext(), "Please select Check Item", Toast.LENGTH_LONG).show();
        }

    }


    private void successAlert() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(DocUploadActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.succes1_alert, null);
        dialogBuilder.setView(dialogView);
        TextView tvSucces = (TextView) dialogView.findViewById(R.id.tvSucces);
        tvSucces.setText("Your record saved successfully");
        LinearLayout llOk = (LinearLayout) dialogView.findViewById(R.id.llOk);
        llOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btnUpload.setVisibility(View.VISIBLE);
                llPD.setVisibility(View.GONE);
                alerDialog1.dismiss();
                spCheckList.setSelection(0);
                subList.clear();
                subItemList.clear();
                subDocName.clear();
                docType="";
                count="";
                etNumber.setText("");
                tvText.setText("No file choosen");
                finalFile="";
                spSubItem.setSelection(0);
                imgPic.setVisibility(View.GONE);
                tvText.setVisibility(View.VISIBLE);
                getItem();


            }
        });


        alerDialog1 = dialogBuilder.create();
        alerDialog1.setCancelable(false);
        Window window = alerDialog1.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alerDialog1.show();
    }

    private void successAlert1() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(DocUploadActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.succes1_alert, null);
        dialogBuilder.setView(dialogView);
        TextView tvSucces = (TextView) dialogView.findViewById(R.id.tvSucces);
        tvSucces.setText("Your successfully done CIF entry");
        LinearLayout llOk = (LinearLayout) dialogView.findViewById(R.id.llOk);
        llOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(getApplicationContext(),ClientDashBoardActivity.class);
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


    public void deleteFunction(String verificationType) {
        final ProgressDialog progress = new ProgressDialog(DocUploadActivity.this);
        progress.setMessage("Loading....");
        progress.show();
        progress.setCancelable(false);
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIFDocumets/DeleteVerification?CandidateID="+candId+"&VerificationType="+verificationType+"&JobCardID="+jobcardId+"&userName="+prefManager.getLoginId();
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
                                //Toast.makeText(getApplicationContext(),responseText,Toast.LENGTH_LONG).show();



                                 getItem();


                            } else {


                            }

                            // boolean _status = job1.getBoolean("status");


                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(DocUploadActivity.this, "Volly Error", Toast.LENGTH_LONG).show();
                        }

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progress.dismiss();

                Toast.makeText(DocUploadActivity.this, "Something went wrong", Toast.LENGTH_LONG).show();
                Log.e("ert", error.toString());


            }
        }) {

        };
        RequestQueue requestQueue = Volley.newRequestQueue(DocUploadActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                900000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


    }

    public void deletePopUp(final String type){
        //builder.setMessage(R.string.dialog_message) .setTitle(R.string.dialog_title);

        //Setting message manually and performing action on button click
        builder.setMessage("Do you want to delete this ?")
                .setCancelable(false)
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        deleteFunction(type);
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        //  Action for 'NO' Button
                        dialog.cancel();

                    }
                });
        //Creating dialog box
        AlertDialog alert = builder.create();
        //Setting the title manually
        alert.setTitle("Delete Alert");
        alert.show();
    }



    public void deleteImage(String filepath) {
        File fdelete = new File(filepath);
        if (fdelete.exists()) {
            if (fdelete.delete()) {
                Log.e("-->", "file Deleted :" + filepath);
                callBroadCast();
            } else {
                Log.e("-->", "file not Deleted :" + filepath);
            }
        }
    }

    public void callBroadCast() {
        if (Build.VERSION.SDK_INT >= 14) {
            Log.e("-->", " >= 14");
            MediaScannerConnection.scanFile(this, new String[]{Environment.getExternalStorageDirectory().toString()}, null, new MediaScannerConnection.OnScanCompletedListener() {
                /*
                 *   (non-Javadoc)
                 * @see android.media.MediaScannerConnection.OnScanCompletedListener#onScanCompleted(java.lang.String, android.net.Uri)
                 */
                public void onScanCompleted(String path, Uri uri) {
                    Log.e("ExternalStorage", "Scanned " + path + ":");
                    Log.e("ExternalStorage", "-> uri=" + uri);
                }
            });
        } else {
            Log.e("-->", " < 14");
            sendBroadcast(new Intent(Intent.ACTION_MEDIA_MOUNTED,
                    Uri.parse("file://" + Environment.getExternalStorageDirectory())));
        }
    }






}
