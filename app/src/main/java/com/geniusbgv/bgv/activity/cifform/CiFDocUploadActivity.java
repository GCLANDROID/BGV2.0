package com.geniusbgv.bgv.activity.cifform;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.androidnetworking.interfaces.UploadProgressListener;
import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.activity.CandidateDashboardActivity;
import com.geniusbgv.bgv.adapter.DocUploadAdapter;
import com.geniusbgv.bgv.model.DocumentUploadModel;
import com.geniusbgv.bgv.utility.Api;
import com.geniusbgv.bgv.utility.FileToBase64Converter;
import com.geniusbgv.bgv.utility.FindDocumentInformation;
import com.geniusbgv.bgv.utility.PrefManager;
import com.geniusbgv.bgv.utility.RealPathUtil;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;

public class CiFDocUploadActivity extends AppCompatActivity {
    RecyclerView rvItem;
    String verficationID, verfication;
    PrefManager prefManager;
    ArrayList<DocumentUploadModel> itemList = new ArrayList<>();
    private static final String TAG = "CiFDocUploadActivity";
    String userChoosenTask;
    Spinner spDoc;
    ImageView imgAttach, img_cap;
    TextView tvSaveMore;
    ArrayList<String> docTypeList = new ArrayList<>();
    String firstimage,  ext, image_extn="";
    String doc;
    int fileFlag=0;
    JSONArray docArray=new JSONArray();
    JSONObject docOBJ=new JSONObject();
    LinearLayout llAddedDocument,llDocAdd;
    ArrayAdapter<String> dataAdapter;
    TextView tvSaveDoc,tvAddress;
    int PDF_SELECTION = 100;
    DocumentUploadModel prvDocumentUploadModel;
    ImageView imgBack,imgHome;
    DocUploadAdapter docUploadAdapter;
    private Dialog alertDialog;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(R.layout.activity_cif_docupload);
        initView();
    }


    private void getDocumentDetails() {
        ProgressDialog progressDialog = new ProgressDialog(CiFDocUploadActivity.this);
        progressDialog.setMessage("Loading..");
        progressDialog.setCancelable(false);
        progressDialog.show();
        //sGetFiles
        String Candidate = prefManager.getCandidateId();
        String LoginId = prefManager.getLoginId();
        String AccessToken = prefManager.getAccessToken();
        Log.e(TAG, "getDocumentDetails: CandidateId: "+Candidate);
        Log.e(TAG, "getDocumentDetails: CandidateID: "+LoginId);
        Log.e(TAG, "getDocumentDetails: VerificationType: "+verficationID);
        Log.e(TAG, "getDocumentDetails: VerificationType: "+AccessToken);
        AndroidNetworking.get(Api.sGetFiles)
                .addQueryParameter("CandidateID", prefManager.getLoginId())
                .addQueryParameter("VerificationType", verficationID)
                .addHeaders("Authorization", "Bearer " + prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        progressDialog.dismiss();
                        Log.e(TAG, "GET_OTHER_FILES: "+response);
                        JSONObject job1 = response;

                        try {
                            String responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {
                                itemList.clear();
                                //responseData
                                JSONArray jsonArray = job1.getJSONArray("responseData");
                                if (jsonArray.length() > 0) {
                                    for (int i = 0; i < jsonArray.length(); i++) {
                                        Log.e(TAG, "jsonArray: "+i);
                                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                                        try {
                                            int index = docTypeList.indexOf(jsonObject.optString("DocumentType"));
                                            docTypeList.remove(index);
                                            dataAdapter.notifyDataSetChanged();
                                            spDoc.setSelection(0);
                                        } catch (IndexOutOfBoundsException e){
                                            // Skype
                                        }

                                        DocumentUploadModel documentUploadModel = new DocumentUploadModel(
                                                jsonObject.optString("$id"),
                                                jsonObject.optString("CandidateID"),
                                                jsonObject.optString("JobCardID"),
                                                jsonObject.optString("VerificationType"),
                                                jsonObject.optString("FullFileName"),
                                                jsonObject.optString("UploadedBy"),
                                                jsonObject.optString("LoginId"),
                                                jsonObject.optInt("ID"),
                                                jsonObject.optString("DocumentType"),
                                                jsonObject.optInt("DocumentCount")
                                        );
                                        itemList.add(documentUploadModel);
                                    }
                                    docUploadAdapter=new DocUploadAdapter(itemList,CiFDocUploadActivity.this,1);
                                    rvItem.setAdapter(docUploadAdapter);
                                    llAddedDocument.setVisibility(View.VISIBLE);
                                }
                            } else {
                                llAddedDocument.setVisibility(View.GONE);
                            }
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }

                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "GET_OTHER_FILES_error: "+anError.getErrorBody());
                        progressDialog.dismiss();
                    }
                });
    }

    private void initView() {
        prefManager = new PrefManager(CiFDocUploadActivity.this);
        llAddedDocument=(LinearLayout)findViewById(R.id.llAddedDocument);
        llDocAdd=(LinearLayout)findViewById(R.id.llDocAdd);
        rvItem = (RecyclerView) findViewById(R.id.rvItem);
        verfication = getIntent().getStringExtra("verfication");
        verficationID = getIntent().getStringExtra("verficationID");
        RecyclerView.LayoutManager lm = new LinearLayoutManager(this);
        rvItem.setLayoutManager(lm);
        spDoc = (Spinner) findViewById(R.id.spDoc);
        imgAttach = (ImageView) findViewById(R.id.imgAttach);
        img_cap = (ImageView) findViewById(R.id.img_cap);
        tvSaveMore = (TextView) findViewById(R.id.tvSaveMore);
        tvSaveDoc=(TextView)findViewById(R.id.tvSaveDoc);
        tvAddress=(TextView)findViewById(R.id.tvAddress);
        tvAddress.setText("Document of "+verfication);
        imgBack = findViewById(R.id.imgBack);
        imgHome = findViewById(R.id.imgHome);

        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        imgHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CiFDocUploadActivity.this, CandidateDashboardActivity.class);
                startActivity(intent);
                finish();
            }
        });

        getCheckDoc();

        imgAttach.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                selectImage();
            }
        });

        spDoc.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                doc=docTypeList.get(i);
                Log.e(TAG, "onItemSelected: "+doc);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
                doc=docTypeList.get(0);
            }
        });

        tvSaveMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (doc.equals("Select Type")){
                    Toast.makeText(CiFDocUploadActivity.this,"Please Select Document Type",Toast.LENGTH_LONG).show();
                } else if (fileFlag != 1){
                    Toast.makeText(CiFDocUploadActivity.this,"Please Select Image",Toast.LENGTH_LONG).show();
                } else {
                    saveDoc();
                }


                /*if (fileFlag==1){
                    if (!doc.equals("Select Type")){

                    } else {
                        saveDoc();
                    }
                }else {
                    Toast.makeText(CiFDocUploadActivity.this,"Please Select Image",Toast.LENGTH_LONG).show();
                }*/
            }
        });
        tvSaveDoc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (itemList.size()>0){
                    onBackPressed();
                }else {
                    Toast.makeText(CiFDocUploadActivity.this,"Please upload your doucment",Toast.LENGTH_LONG).show();
                }


            }
        });
    }


    private void selectImage() {
        final CharSequence[] items = {"Take Photo", "Choose from Library", "PDF",
                "Cancel"};
        AlertDialog.Builder builder = new AlertDialog.Builder(CiFDocUploadActivity.this);
        builder.setTitle("Add Photo!");
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int item) {
                boolean result = FamilyMemberDetailsActivity.Utility.checkPermission(CiFDocUploadActivity.this);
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
                    startActivityForResult(intent,PDF_SELECTION);

                    //showVaccinePDFPickerdialog();
                    //PDFPickerdialog();
                    //filetaker();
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


    private void galleryIntent() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);//
        startActivityForResult(Intent.createChooser(intent, "Select File"), 1);
    }

    public void getCheckDoc() {
        ProgressDialog progressDialog = new ProgressDialog(CiFDocUploadActivity.this);
        progressDialog.setMessage("Loading..");
        progressDialog.setCancelable(false);
        progressDialog.show();

        AndroidNetworking.get(Api.sSubVerificationTypeDropDown)
                .addQueryParameter("Verification", verficationID)
                .addHeaders("Authorization", "Bearer " + prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.e(TAG, "GET_EMPLOYMENT_HISTORY: " + response);
                            progressDialog.dismiss();
                            ;
                            JSONObject ob = response;
                            JSONArray responseData = ob.optJSONArray("responseData");
                            boolean responseStatus = ob.optBoolean("responseStatus");
                            if (responseStatus) {
                                if (responseData.length() > 0) {
                                    for (int i = 0; i < responseData.length(); i++) {
                                        JSONObject responseDataOBJ = responseData.getJSONObject(i);
                                        String VerificationType = responseDataOBJ.optString("SubVerificationType");
                                        String VerificationID = responseDataOBJ.optString("SubVerificationID");
                                        /*if (!VerificationID.equals("0")) {

                                            docTypeList.add(VerificationType);
                                        }*/
                                        docTypeList.add(VerificationType);
                                    }


                                } else {
                                    docTypeList.add(verfication);
                                }

                                dataAdapter = new ArrayAdapter<String>(CiFDocUploadActivity.this, android.R.layout.simple_spinner_item, docTypeList);
                                dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                                spDoc.setAdapter(dataAdapter);

                            }

                            getDocumentDetails();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "GET_EMPLOYMENT_HISTORY_onError: " + anError);
                        progressDialog.dismiss();
                    }
                });

    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == 1) {
                onSelectFromGalleryResult(data);
                converttobase64gallary(data);
                fileFlag = 1;
            } else if (requestCode == 0) {
                onCaptureImageResult(data);
                converttobase64img(data);
                fileFlag = 1;
            } else if (requestCode == PDF_SELECTION){
                try {
                    onCapturePdf(data);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    private void onCapturePdf(Intent data) throws IOException {
        Uri fileUri = data.getData();
        String realPath = RealPathUtil.getRealPath(CiFDocUploadActivity.this, fileUri);
        firstimage = FileToBase64Converter.convertToBase64(FileToBase64Converter.convertInputStreamToFile(CiFDocUploadActivity.this, fileUri, FindDocumentInformation.FileNameFromURL(realPath))).replaceAll("\n", "");
        Log.e(TAG, "oncapturepdf: " + firstimage);
        ext = realPath.substring(realPath.lastIndexOf("."));
        image_extn = firstimage + "_" + ext + "_" + doc;
        Log.e(TAG, "oncapturepdf: " + image_extn);
        img_cap.setImageResource(R.drawable.pdf);
        fileFlag = 1;
        if (doc.equalsIgnoreCase("Select Type")){
            spDoc.setEnabled(true);
        } else {
            spDoc.setEnabled(false);
        }
    }

    private void converttobase64img(Intent data) {
        Bitmap thumbnail = (Bitmap) data.getExtras().get("data");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        thumbnail.compress(Bitmap.CompressFormat.JPEG, 90, bytes);
        byte[] imageBytes = bytes.toByteArray();
        firstimage = Base64.encodeToString(imageBytes, Base64.DEFAULT);
        Log.d("extension", ext);
        Log.d("selected value", doc);
        image_extn = firstimage + "_" + ext + "_" + doc;
        Log.d("camerabase64", firstimage);
        Log.d("withextension", image_extn);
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
        img_cap.setImageBitmap(thumbnail);
        if (doc.equalsIgnoreCase("Select Type")){
            spDoc.setEnabled(true);
        } else {
            spDoc.setEnabled(false);
        }
        //activityEmploymentHistoryBinding.pdfPic1.setText("");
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
        image_extn = firstimage + "_" + ext + "_" + doc;
        Log.d("imageextension", image_extn);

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
        img_cap.setImageBitmap(bm);
        if (doc.equalsIgnoreCase("Select Type")){
            spDoc.setEnabled(true);
        } else {
            spDoc.setEnabled(false);
        }
        // activityEmploymentHistoryBinding.pdfPic1.setText("");
    }


    private void saveDoc() {
        final ProgressDialog progressDialog = new ProgressDialog(CiFDocUploadActivity.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        AndroidNetworking.upload(Api.sManageCIF_upload)
                .addMultipartParameter("DocumentType", doc)
                .addMultipartParameter("CandidateID", prefManager.getLoginId())
                .addMultipartParameter("FullFileName", image_extn)
                .addMultipartParameter("VerificationType", verfication)
                .addMultipartParameter("VerificationTypeID", verficationID)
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
                        //Log.i("EMPLOYEE_INFORMATION: ", String.valueOf(response));
                        try {
                            Log.e(TAG, "SUBMIT_EMPLOYEE_INFORMATION: "+response.toString(4));
                            progressDialog.dismiss();
                            JSONObject ob = response;
                            String s1 = ob.optString("responseCode");

                            if (s1.equals("1")) {
                                fileFlag = 0;
                                spDoc.setSelection(0);
                                docTypeList.remove(doc);
                                spDoc.setEnabled(true);
                                dataAdapter.notifyDataSetChanged();
                                img_cap.setImageDrawable(null);

                                getDocumentDetails();
                                /*JSONObject jsonObject = new JSONObject();
                                try {
                                    jsonObject.put("doctype", doc);
                                    jsonObject.put("doc",firstimage);

                                    docArray.put(jsonObject);
                                    docOBJ.put("docdetails", docArray);
                                    getItemList(docOBJ);
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }*/
                            }

                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }

                    }

                    @Override
                    public void onError(ANError anError) {
                        progressDialog.dismiss();
                        Log.i("onError", String.valueOf(anError));
                    }
                });
    }




    public void deleteDocument(int pos) {
        ProgressDialog progressDialog = new ProgressDialog(CiFDocUploadActivity.this);
        progressDialog.setMessage("Loading..");
        progressDialog.setCancelable(false);
        progressDialog.show();
        //sGetFiles
        String url=Api.sFileDelete+"?ID="+itemList.get(pos).iD;


        AndroidNetworking.get(url)
                .addHeaders("Authorization", "Bearer " + prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        progressDialog.dismiss();
                        Log.e(TAG, "GET_OTHER_FILES: "+response);
                        JSONObject job1 = response;


                            String responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {
                                alertDialog.cancel();
                                setData(pos);

                                //responseData


                            } else {
                                llAddedDocument.setVisibility(View.GONE);
                            }


                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "GET_OTHER_FILES_error: "+anError.getErrorBody());
                        progressDialog.dismiss();
                    }
                });
    }

    public void setData(int pos){
        prvDocumentUploadModel = itemList.get(pos);

        int SIZE = docTypeList.size();
        docTypeList.add(itemList.get(pos).getDocumentType());
        spDoc.setSelection(SIZE);
        itemList.remove(pos);
        dataAdapter.notifyDataSetChanged();
        docUploadAdapter.notifyDataSetChanged();
        //spDoc.setSelection(0);
        if (itemList.size() > 0) {
            llAddedDocument.setVisibility(View.VISIBLE);
        } else {
            llAddedDocument.setVisibility(View.GONE);
        }


    }

    public void showAlertDialog(int pos) {
        alertDialog = new Dialog(CiFDocUploadActivity.this,R.style.CustomDialogNew2);
        alertDialog.setContentView(R.layout.doc_delete_alart_layout);
        alertDialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alertDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        Button btnCancel = (Button) alertDialog.findViewById(R.id.btnCancel);
        Button btnDelete = (Button) alertDialog.findViewById(R.id.btnDelete);

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.cancel();
            }
        });
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                deleteDocument(pos);
            }
        });
        alertDialog.show();
    }
}
