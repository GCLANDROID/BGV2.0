package com.geniusbgv.bgv.activity;


import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Address;
import android.location.Geocoder;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.Html;
import android.text.TextUtils;
import android.text.TextWatcher;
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
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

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
//import com.developers.imagezipper.ImageZipper;
import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.signatureview.SignatureView;
import com.geniusbgv.bgv.utility.Api;
import com.geniusbgv.bgv.utility.AppData;
import com.geniusbgv.bgv.utility.GPSTracker;
import com.geniusbgv.bgv.utility.PrefManager;
import com.geniusbgv.bgv.utility.RegistrationService;
import com.geniusbgv.bgv.utility.UploadObject;
import com.google.android.gms.maps.model.LatLng;
import com.vipul.hp_hp.library.Layout_to_Image;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class AddressVerficationFormActivity extends AppCompatActivity {
    private static final String TAG = "Address_Verfication";
    LinearLayout llValue;
    PrefManager prefManager;
    ImageView imgBack, imgHome;
    String passValue;
    LinearLayout llSubmit;
    EditText etName;
    EditText etAddress, etForm, etTo;
    ImageView imgOwned, imgRented, imgPG;

    ImageView imgVoter, imgPAN, imgAadhar, imgPassport, imgDriving, imgOther;

    LinearLayout llOwned, llRented, llPg, llDocPic, llVoter, llPAN, llAadhar, llPassport, llDriving, llOther;
    String residencyType = "";
    String docType = "";
    private static final String LOCALSERVER_PATH = AppData.localUrl;
    private static final String SERVER_PATH = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/";
    private RegistrationService uploadService;
    ProgressDialog progressDialog;
    EditText etRealtion, etPoliceStation, etConctNo, etVerfierName, etVerFierAddress, etVerFierCont;

    private Uri imageUri;
    private static final int CAMERA_REQUEST = 1;
    private static final int SIGN_REQUEST = 2;
    File file, compressedImageFile;
    ImageView imgCamera,imgOpenSignaturePaid;
    int imageFlag = 0;
    int signflag = 0;
    ImageView imgPic;

    AlertDialog alerDialog1;
    private Button btnClear, btnSave;
    private File signatureFile;
    private SignatureView canvasLL;
    private View signview;

    private Bitmap bitmap;

    // Creating Separate Directory for saving Generated Images
    String DIRECTORY = Environment.getExternalStorageDirectory().getPath() + "/Signature/";
    String pic_name = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
    String StoredPath = DIRECTORY + pic_name + ".png";


    Button btnClick;
    int y;
    int toYear = 0;
    int formYear;
    GPSTracker gps;

    double latitude, longitude;
    ImageView imgSign;
    LinearLayout llForm;
    TextView tvForm;
    String period_form = "";
    String period_to = "";
    String monthname;
    LinearLayout llTo;
    TextView tvTo;
    String monthname1;
    int fromDate;
    int toDate;
    String cuuaddress;
    int MY_SOCKET_TIMEOUT_MS = 40000;

    String path;
    private static final String IMAGE_DIRECTORY = "/signdemo";
    String IDProofType_file_name = "";
    String verifiersignaturefile_name = "";
    String ResidanceFeedbackId = "";
    File wallpaperDirectory;
    File f;
    LinearLayout llShow;
    Button btnReset;
    AlertDialog alert1;
    String imageurl = "";
    TextView tvReportStatus;
    ArrayList<String> clorList = new ArrayList<>();
    Spinner spStatus;
    String status = "";
    EditText etComment;
    String docId,serverReportStatus;
    String operation="0";
    LinearLayout llComment,llStatus;
    Spinner spAddressType;
    ArrayList<String>addressType=new ArrayList<>();
    String addresstype="";
    LinearLayout llAddressType;
    TextView tvAddress;

    String t;
    Button btnResetValue;
    Button btnYes,btnNo;

    private int size = 660;
    private int size_width = 660;
    private int size_height = 264;
    private String time;
    private Bitmap myBitmap;
    JSONObject jsonObject=new JSONObject();
    String candName,candID,verficationoption;
    AlertDialog alertDialog2;
    Button btnEdit;
    LatLng latLng;
    AlertDialog alertDialog,qcDialog;
    LinearLayout llLoader,llSignatureView,llSignatureShow;
    LinearLayout llSelectedDocSpinner,llSelectedAddress;
    ArrayList<String>ba=new ArrayList<>();
    String latwithlng;
    int addressTypeID;
    ArrayList<String> documentList = new ArrayList<>(Arrays.asList(
            "Voter Card",
            "Pan Card",
            "Aadhaar Card",
            "Passport",
            "Driving License",
            "Others"
    ));
    Spinner spDocuments;
    TextView txtSelectedDoc,tvSelectedAddress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(R.layout.activity_address_form);
        initialize();
        canValuecheck();
        onClick();
    }

    private void initialize() {
        prefManager = new PrefManager(getApplicationContext());
        addressTypeID=getIntent().getIntExtra("addressTypeID",0);
        Log.e(TAG, "initialize: addressTypeID: "+addressTypeID);

        llLoader=(LinearLayout)findViewById(R.id.llLoader);
        llSignatureView=(LinearLayout)findViewById(R.id.llSignatureView);
        llSignatureShow=(LinearLayout)findViewById(R.id.llSignatureShow);
        llSelectedDocSpinner=(LinearLayout)findViewById(R.id.llSelectedDocSpinner);
        llSelectedAddress=(LinearLayout)findViewById(R.id.llSelectedAddress);
        imgHome = (ImageView) findViewById(R.id.imgHome);
        imgBack = (ImageView) findViewById(R.id.imgBack);
        //passValue = getIntent().getStringExtra("both");
        llSubmit = (LinearLayout) findViewById(R.id.llSubmit);
        llValue = (LinearLayout) findViewById(R.id.llValue);
        etName = (EditText) findViewById(R.id.etName);
        spDocuments = (Spinner) findViewById(R.id.spDocuments);

        // 1 second, in milliseconds
        etAddress = (EditText) findViewById(R.id.etAddress);
        imgOpenSignaturePaid = findViewById(R.id.imgOpenSignaturePaid);

        /*etForm = (EditText) findViewById(R.id.etForm);
        etTo = (EditText) findViewById(R.id.etTo);*/

        imgRented = (ImageView) findViewById(R.id.imgRented);
        imgOwned = (ImageView) findViewById(R.id.imgOwned);
        imgPG = (ImageView) findViewById(R.id.imgPG);

        llRented = (LinearLayout) findViewById(R.id.llRented);
        llOwned = (LinearLayout) findViewById(R.id.llOwned);
        llPg = (LinearLayout) findViewById(R.id.llPG);

        llDocPic = (LinearLayout) findViewById(R.id.llDocPic);

        llVoter = (LinearLayout) findViewById(R.id.llVoter);
        llPAN = (LinearLayout) findViewById(R.id.llPAN);
        llAadhar = (LinearLayout) findViewById(R.id.llAadhar);
        llPassport = (LinearLayout) findViewById(R.id.llPassport);
        llDriving = (LinearLayout) findViewById(R.id.llDriving);
        llOther = (LinearLayout) findViewById(R.id.llOther);

        imgVoter = (ImageView) findViewById(R.id.imgVoter);
        imgPAN = (ImageView) findViewById(R.id.imgPAN);
        imgAadhar = (ImageView) findViewById(R.id.imgAadhar);
        imgPassport = (ImageView) findViewById(R.id.imgPassport);
        imgDriving = (ImageView) findViewById(R.id.imgDriving);
        imgOther = (ImageView) findViewById(R.id.imgOther);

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


        progressDialog = new ProgressDialog(AddressVerficationFormActivity.this);
        progressDialog.setCancelable(false);
        progressDialog.setMessage("Loading...");

        etRealtion = (EditText) findViewById(R.id.etRealtion);
        etPoliceStation = (EditText) findViewById(R.id.etPoliceStation);
        etConctNo = (EditText) findViewById(R.id.etConctNo);
        etVerfierName = (EditText) findViewById(R.id.etVerfierName);
        etVerFierAddress = (EditText) findViewById(R.id.etVerFierAddress);
        txtSelectedDoc = (TextView) findViewById(R.id.txtSelectedDoc);
        tvSelectedAddress = (TextView) findViewById(R.id.tvSelectedAddress);

        etVerFierCont = (EditText) findViewById(R.id.etVerFierCont);
        imgPic = (ImageView) findViewById(R.id.imgPic);
        imgCamera = (ImageView) findViewById(R.id.imgCamera);

        btnClick = (Button) findViewById(R.id.btnClick);

        y = Calendar.getInstance().get(Calendar.YEAR);
        toYear = y;
        String year = String.valueOf(y);
        //etTo.setText(year);

        gps = new GPSTracker(this);

// check if GPS enabled
        if (gps.canGetLocation()) {
            latitude = gps.getLatitude();
            Log.d("saikatdas", String.valueOf(latitude));
            longitude = gps.getLongitude();
        } else {
// can't get location
// GPS or Network is not enabled
// Ask user to enable GPS/network in settings
            gps.showSettingsAlert();
        }
        latwithlng=longitude+"/"+latitude;



        latLng = new LatLng(latitude, longitude);
        imgSign = (ImageView) findViewById(R.id.imgSign);

        String next = "<font color='#EE0000'>*</font>";

        //TextView tvCanName = (TextView) findViewById(R.id.tvCanName);
        String canName = "Candidate Name:";
        //tvCanName.setText(Html.fromHtml(canName + next));

        //TextView tvFullAddress = (TextView) findViewById(R.id.tvFullAddress);
        String fullAddress = "Full Address:";
        //tvFullAddress.setText(Html.fromHtml(fullAddress + next));

        //TextView tvPeriod = (TextView) findViewById(R.id.tvPeriod);
        String periodOfStay = "Period Of Stay:";
        //tvPeriod.setText(Html.fromHtml(periodOfStay + next));

        //TextView tvResidence = (TextView) findViewById(R.id.tvResidence);
        String residance = "Type of Residence:";
        //tvResidence.setText(Html.fromHtml(residance + next));

        //TextView tvPolice = (TextView) findViewById(R.id.tvPolice);
        String police = "Police Station:";
        //tvPolice.setText(Html.fromHtml(police + next));

        //TextView tvContact = (TextView) findViewById(R.id.tvContact);
        String contact = "Candidate Contact No:";
        //tvContact.setText(Html.fromHtml(contact + next));

        //TextView tvVeriFierName = (TextView) findViewById(R.id.tvVeriFierName);
        String verifierName = "Verifier Name:";
        //tvVeriFierName.setText(Html.fromHtml(verifierName + next));

        //TextView tvVerifierAddr = (TextView) findViewById(R.id.tvVerifierAddr);
        String verAddr = "Verifier Address:";
       // tvVerifierAddr.setText(Html.fromHtml(verAddr + next));

        //TextView tvVerContact = (TextView) findViewById(R.id.tvVerContact);
        String verContact = "Verifier Contact Number:";
       // tvVerContact.setText(Html.fromHtml(verContact + next));


        //TextView tvRealation = (TextView) findViewById(R.id.tvRealation);
        String realation = "Relationship with Candidate:";
        //tvRealation.setText(Html.fromHtml(realation + next));

        //TextView tvReportStatus = (TextView) findViewById(R.id.tvReportStatus);
        String reportstatus = "Report Status:";
       // tvReportStatus.setText(Html.fromHtml(reportstatus + next));

        llForm = (LinearLayout) findViewById(R.id.llForm);
        llTo = (LinearLayout) findViewById(R.id.llTo);

        tvForm = (TextView) findViewById(R.id.tvFrom);
        tvTo = (TextView) findViewById(R.id.tvTo);

        Date c = Calendar.getInstance().getTime();
        System.out.println("Current time => " + c);

        Calendar calendar = Calendar.getInstance(TimeZone.getDefault());
        int currentYear = calendar.get(Calendar.YEAR);
        int currentMonth = calendar.get(Calendar.MONTH) + 1;
        int currentDay = calendar.get(Calendar.DAY_OF_MONTH);
        if (currentMonth == 1) {
            monthname1 = "Jan";

        } else if (currentMonth == 2) {
            monthname1 = "Feb";
        } else if (currentMonth == 3) {
            monthname1 = "Mar";
        } else if (currentMonth == 4) {
            monthname1 = "Apr";
        } else if (currentMonth == 5) {
            monthname1 = "May";
        } else if (currentMonth == 6) {
            monthname1 = "Jun";
        } else if (currentMonth == 7) {
            monthname1 = "Jul";
        } else if (currentMonth == 8) {
            monthname1 = "Aug";
        } else if (currentMonth == 9) {
            monthname1 = "Sep";
        } else if (currentMonth == 10) {
            monthname1 = "Oct";
        } else if (currentMonth == 11) {
            monthname1 = "Nov";
        } else if (currentMonth == 12) {
            monthname1 = "Dec";
        }

        period_to=currentDay+"-"+monthname1+"-"+currentYear;
        tvTo.setText(period_to);

        llShow = (LinearLayout) findViewById(R.id.llShow);
        btnReset = (Button) findViewById(R.id.btnReset);

        clorList.add("Please Select");
        clorList.add("Green");
        clorList.add("Orange");
        clorList.add("Yellow");
        clorList.add("Red");
        spStatus = (Spinner) findViewById(R.id.spStatus);

        etComment = (EditText) findViewById(R.id.etComment);

        llComment=(LinearLayout)findViewById(R.id.llComment);
        //llStatus=(LinearLayout)findViewById(R.id.llStatus);
        llAddressType=(LinearLayout)findViewById(R.id.llAddressType);

        spAddressType=(Spinner)findViewById(R.id.spAddressType);
        verficationoption=getIntent().getStringExtra("verficationoption");
        addressType.add(verficationoption);



        ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(AddressVerficationFormActivity.this, android.R.layout.simple_spinner_item, addressType);
        dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spAddressType.setAdapter(dataAdapter);

        tvAddress=(TextView)findViewById(R.id.tvAddress);



        if (prefManager.getUserRole().equals("candidate")){
            llComment.setVisibility(View.GONE);
            //llStatus.setVisibility(View.GONE);
            etRealtion.setText("Self");
            etRealtion.setEnabled(false);
            //llAddressType.setVisibility(View.VISIBLE);
            tvAddress.setText("Verify Your Address");

        }else {
            llComment.setVisibility(View.VISIBLE);
            //llStatus.setVisibility(View.VISIBLE);
            etRealtion.setText("");
            etRealtion.setEnabled(true);
            //llAddressType.setVisibility(View.GONE);
            tvAddress.setText("Permanent Address");
            getResidanceList();
        }

        if (prefManager.getUserRole().equals("candidate")){
            etName.setText(prefManager.getEmpName());
            etName.setEnabled(true);
            etVerfierName.setText(prefManager.getEmpName());
        }else {
            etVerfierName.setText("");
            etName.setText(prefManager.getCandName());
            etName.setEnabled(false);
        }

        btnResetValue=(Button)findViewById(R.id.btnResetValue);
        btnEdit=(Button)findViewById(R.id.btnEdit);
        btnYes=(Button)findViewById(R.id.btnYes);
        btnNo=(Button)findViewById(R.id.btnNo);
        candName=prefManager.getCandName();
        candID=prefManager.getCandidateId();
        if (prefManager.getAddressFormSubmitFlag().equalsIgnoreCase("1")){
            Intent intent=new Intent(AddressVerficationFormActivity.this, AddressVerficationDocActivity.class);
            intent.putExtra("canName",etName.getText().toString());
            intent.putExtra("candID",candID);
            intent.putExtra("addressTypeID",addressTypeID);
            intent.putExtra("edit","0");
            startActivity(intent);
            finish();
        }else {

        }
    }


    private void onClick() {
        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        imgHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (prefManager.getUserRole().equals("candidate")){
                    Intent intent = new Intent(AddressVerficationFormActivity.this, CandidateDashboardActivity.class);
                    startActivity(intent);
                    finish();
                }else {
                    Intent intent = new Intent(AddressVerficationFormActivity.this, UserDashBoardActivity.class);
                    startActivity(intent);
                    finish();
                }
            }
        });

        /*etForm.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if (etForm.getText().toString().length() == 4) {
                    formYear = Integer.parseInt(etForm.getText().toString());
                    if (formYear > y) {
                        etForm.setText("");
                        Toast.makeText(AddressVerficationFormActivity.this, "Period of Period of Stay_From can not be greater than Current Year", Toast.LENGTH_LONG).show();
                    }
                }

            }
        });*/

        llForm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showFormDateDialog();
            }
        });

        llTo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showToDateDialog();
            }
        });


        /*etTo.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if (etTo.getText().toString().length() == 4) {
                    toYear = Integer.parseInt(etTo.getText().toString());
                    if (toYear > y) {
                        etTo.setText("");
                        Toast.makeText(AddressVerficationFormActivity.this, "Period of Stay_To can not be greater than current year", Toast.LENGTH_LONG).show();
                    }

                    if (formYear > toYear) {
                        etForm.setText("");
                        Toast.makeText(AddressVerficationFormActivity.this, "Period of Period of Stay_From can not be greater than Period of Period of Stay_To", Toast.LENGTH_LONG).show();

                    }
                }

            }
        });*/

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                signatureAlert();
            }
        });

        etAddress.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if (etAddress.getText().toString().length() > 0) {
                    if (TextUtils.isEmpty(cuuaddress)){
                        etVerFierAddress.setText(etAddress.getText().toString());
                    }else {

                    }

                }

            }
        });

        etConctNo.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (prefManager.getUserRole().equals("candidate")){
                    etVerFierCont.setText(etConctNo.getText().toString());
                }

            }
        });


        etName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (prefManager.getUserRole().equals("candidate")){
                    etVerfierName.setText(etName.getText().toString());
                }

            }
        });

        /*spStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    status = clorList.get(position);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });*/
        llSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Log.d("toyear", String.valueOf(toYear));
                canOrNot();


              /* if (imageFlag==1){
                   formDocImage();
               }else {
                   formWithoutImage();
               }*/


            }
        });

        spAddressType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

                    addresstype=addressType.get(i);
                tvSelectedAddress.setText(addresstype);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        llRented.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imgRented.setVisibility(View.VISIBLE);
                imgOwned.setVisibility(View.GONE);
                imgPG.setVisibility(View.GONE);
                residencyType = "Rented";
            }
        });

        llOwned.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imgOwned.setVisibility(View.VISIBLE);
                imgRented.setVisibility(View.GONE);
                imgPG.setVisibility(View.GONE);
                residencyType = "Own";
            }
        });

        llPg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imgPG.setVisibility(View.VISIBLE);
                imgRented.setVisibility(View.GONE);
                imgOwned.setVisibility(View.GONE);
                residencyType = "PG";
            }
        });

        /*llVoter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (imgVoter.getVisibility() == View.GONE) {
                    imgVoter.setVisibility(View.VISIBLE);
                    imgPAN.setVisibility(View.GONE);
                    imgAadhar.setVisibility(View.GONE);
                    imgPassport.setVisibility(View.GONE);
                    imgDriving.setVisibility(View.GONE);
                    imgOther.setVisibility(View.GONE);
                    docType = "Voter Card";
                    if (prefManager.getUserRole().equals("candidate")){
                        llDocPic.setVisibility(View.GONE);
                    }else {
                        llDocPic.setVisibility(View.VISIBLE);
                    }
                } else {
                    imgVoter.setVisibility(View.GONE);
                    imgPAN.setVisibility(View.GONE);
                    imgAadhar.setVisibility(View.GONE);
                    imgPassport.setVisibility(View.GONE);
                    imgDriving.setVisibility(View.GONE);
                    imgOther.setVisibility(View.GONE);
                    llDocPic.setVisibility(View.GONE);
                }
            }
        });

        llPAN.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (imgPAN.getVisibility() == View.GONE) {
                    imgVoter.setVisibility(View.GONE);
                    imgPAN.setVisibility(View.VISIBLE);
                    imgAadhar.setVisibility(View.GONE);
                    imgPassport.setVisibility(View.GONE);
                    imgDriving.setVisibility(View.GONE);
                    imgOther.setVisibility(View.GONE);
                    docType = "Pan Card";
                    if (prefManager.getUserRole().equals("candidate")){
                        llDocPic.setVisibility(View.GONE);
                    }else {
                        llDocPic.setVisibility(View.VISIBLE);
                    }
                } else {
                    imgVoter.setVisibility(View.GONE);
                    imgPAN.setVisibility(View.GONE);
                    imgAadhar.setVisibility(View.GONE);
                    imgPassport.setVisibility(View.GONE);
                    imgDriving.setVisibility(View.GONE);
                    imgOther.setVisibility(View.GONE);
                    llDocPic.setVisibility(View.GONE);
                }
            }
        });

        llAadhar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (imgAadhar.getVisibility() == View.GONE) {
                    imgVoter.setVisibility(View.GONE);
                    imgPAN.setVisibility(View.GONE);
                    imgAadhar.setVisibility(View.VISIBLE);
                    imgPassport.setVisibility(View.GONE);
                    imgDriving.setVisibility(View.GONE);
                    imgOther.setVisibility(View.GONE);
                    docType = "Aadhar Card";
                    if (prefManager.getUserRole().equals("candidate")){
                        llDocPic.setVisibility(View.GONE);
                    }else {
                        llDocPic.setVisibility(View.VISIBLE);
                    }
                } else {
                    imgVoter.setVisibility(View.GONE);
                    imgPAN.setVisibility(View.GONE);
                    imgAadhar.setVisibility(View.GONE);
                    imgPassport.setVisibility(View.GONE);
                    imgDriving.setVisibility(View.GONE);
                    imgOther.setVisibility(View.GONE);
                    llDocPic.setVisibility(View.GONE);
                }
            }
        });
        llPassport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (imgPassport.getVisibility() == View.GONE) {
                    imgVoter.setVisibility(View.GONE);
                    imgPAN.setVisibility(View.GONE);
                    imgAadhar.setVisibility(View.GONE);
                    imgPassport.setVisibility(View.VISIBLE);
                    imgDriving.setVisibility(View.GONE);
                    imgOther.setVisibility(View.GONE);
                    docType = "Passport";
                    if (prefManager.getUserRole().equals("candidate")){
                        llDocPic.setVisibility(View.GONE);
                    }else {
                        llDocPic.setVisibility(View.VISIBLE);
                    }
                } else {
                    imgVoter.setVisibility(View.GONE);
                    imgPAN.setVisibility(View.GONE);
                    imgAadhar.setVisibility(View.GONE);
                    imgPassport.setVisibility(View.GONE);
                    imgDriving.setVisibility(View.GONE);
                    imgOther.setVisibility(View.GONE);
                    llDocPic.setVisibility(View.GONE);
                }
            }
        });

        llDriving.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (imgDriving.getVisibility() == View.GONE) {
                    imgVoter.setVisibility(View.GONE);
                    imgPAN.setVisibility(View.GONE);
                    imgAadhar.setVisibility(View.GONE);
                    imgPassport.setVisibility(View.GONE);
                    imgDriving.setVisibility(View.VISIBLE);
                    imgOther.setVisibility(View.GONE);
                    docType = "Driving";
                    if (prefManager.getUserRole().equals("candidate")){
                        llDocPic.setVisibility(View.GONE);
                    }else {
                        llDocPic.setVisibility(View.VISIBLE);
                    }
                } else {
                    imgVoter.setVisibility(View.GONE);
                    imgPAN.setVisibility(View.GONE);
                    imgAadhar.setVisibility(View.GONE);
                    imgPassport.setVisibility(View.GONE);
                    imgDriving.setVisibility(View.GONE);
                    imgOther.setVisibility(View.GONE);
                    llDocPic.setVisibility(View.GONE);
                }
            }
        });

        llOther.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (imgOther.getVisibility() == View.GONE) {
                    imgVoter.setVisibility(View.GONE);
                    imgPAN.setVisibility(View.GONE);
                    imgAadhar.setVisibility(View.GONE);
                    imgPassport.setVisibility(View.GONE);
                    imgDriving.setVisibility(View.GONE);
                    imgOther.setVisibility(View.VISIBLE);
                    docType = "Other";
                    if (prefManager.getUserRole().equals("candidate")){
                        llDocPic.setVisibility(View.GONE);
                    }else {
                        llDocPic.setVisibility(View.VISIBLE);
                    }
                } else {
                    imgVoter.setVisibility(View.GONE);
                    imgPAN.setVisibility(View.GONE);
                    imgAadhar.setVisibility(View.GONE);
                    imgPassport.setVisibility(View.GONE);
                    imgDriving.setVisibility(View.GONE);
                    imgOther.setVisibility(View.GONE);
                    llDocPic.setVisibility(View.GONE);
                }
            }
        });*/

        /*imgCamera.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cameraIntent();
            }
        });*/

        //btnClick.setOnClickListener(new View.OnClickListener() {
        //imgOpenSignaturePaid.setOnClickListener(new View.OnClickListener() {
        llSignatureView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                signatureAlert();
            }
        });

        btnResetValue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetDialog();
            }
        });

        btnEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(AddressVerficationFormActivity.this, AddressVerficationDocActivity.class);
                intent.putExtra("canName","OK");
                intent.putExtra("candID","20800");
                intent.putExtra("addressTypeID",addressTypeID);
                intent.putExtra("edit","1");
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            }
        });

        btnYes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
               /* Bitmap bitmap = null;
                try
                {
                    try {

                        jsonObject.put("canName",candName);
                        jsonObject.put("canID",candID);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                    JSONArray jarr=new JSONArray();
                    jarr.put(jsonObject);
                    bitmap = CreateImage(jarr, "QR Code");
                    myBitmap = bitmap;
                }
                catch (WriterException we)
                {
                    we.printStackTrace();
                }
                if (bitmap != null)
                {
                    // imageView.setImageBitmap(bitmap);
                    qrCodeAlert(bitmap);
                }*/
            }
        });
        btnNo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(AddressVerficationFormActivity.this,LoginDashboardActivity.class);
                startActivity(intent);
                finish();
            }
        });

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, documentList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDocuments.setAdapter(adapter);

        spDocuments.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                String selectedDocument = parent.getItemAtPosition(position).toString();
                txtSelectedDoc.setText(selectedDocument);
                if(selectedDocument.equals("Aadhaar Card")){
                    docType = "Aadhar Card";
                } else if(selectedDocument.equals("Driving License")){
                    docType = "Driving";
                } else if(selectedDocument.equals("Others")){
                    docType = "Other";
                } else {
                    docType = selectedDocument;
                }
                Log.e(TAG, "docType: "+ docType );
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        llSelectedDocSpinner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                spDocuments.performClick();
            }
        });
        llSelectedAddress.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                spAddressType.performClick();
            }
        });
    }


    private void formWithoutImage() {
        String canId;
        Log.d("apihit", "Blank");
        Log.d("operation",operation);
        if (prefManager.getUserRole().equals("candidate")){
            canId=prefManager.getCandidateId();
            t =addresstype;
        }else {
            canId=prefManager.getCandCandId();
            t ="Permanent Address";
        }
        String canCont = etConctNo.getText().toString();
        String realtionShip = etRealtion.getText().toString();
        String periodFrom = period_form;
        String periodTo = period_to;
        String address = etAddress.getText().toString().trim();
        String policeStation = etPoliceStation.getText().toString();
        String verifierName = etVerfierName.getText().toString();
        String verifierAddress = etVerFierAddress.getText().toString();
        String verifierCont = etVerFierCont.getText().toString();
        progressDialog.show();
        Call<UploadObject> fileUpload = null;
        fileUpload = uploadService.residenceFeedBackWithoutImage(canId, canCont, realtionShip, periodFrom, periodTo, address, policeStation, verifierName, verifierAddress, verifierCont, docType, prefManager.getUserId(), residencyType, "4", ResidanceFeedbackId, IDProofType_file_name, verifiersignaturefile_name, address, status, etComment.getText().toString(),operation);

        fileUpload.enqueue(new Callback<UploadObject>() {
            @Override
            public void onResponse(Call<UploadObject> call, retrofit2.Response<UploadObject> response) {
                progressDialog.dismiss();
                UploadObject up = response.body();
                if (up.getResponseCode() == 0) {


                    Intent intent = new Intent(AddressVerficationFormActivity.this, AddressVerficationDocActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);

                    String reponsedata = up.getResponseData();
                    String[] separated = reponsedata.split(",");
                    if (separated.length==2) {
                        String feedbackId = separated[0];
                        String autoInID = separated[1];
                        prefManager.savePermamnentautoIncId(autoInID);
                        prefManager.saveFeedBackId(feedbackId);
                    }else {

                    }

                    prefManager.saveSubmitFlag("1");


                } else {
                    Toast.makeText(getApplicationContext(), "Something went wrong", Toast.LENGTH_LONG).show();
                }


            }

            @Override
            public void onFailure(Call<UploadObject> call, Throwable t) {
                progressDialog.dismiss();

                Log.e("error", "Error " + t.getMessage());
                showInternetAlert();

                // Toast.makeText(getApplicationContext(), t.getMessage(), Toast.LENGTH_SHORT).show();
                // Toast.makeText(getApplicationContext(), "error", Toast.LENGTH_LONG).show();

            }

        });

    }


    private void cameraIntent() {

        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "Picture");
        values.put(MediaStore.Images.Media.DESCRIPTION, "From your Camera");
        imageUri = getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
        startActivityForResult(cameraIntent, CAMERA_REQUEST);

    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {
            case CAMERA_REQUEST:

                if (resultCode == Activity.RESULT_OK) {
                    try {
                        try {

                            //messageAlert();
                            imageurl = /*"file://" +*/ getRealPathFromURIPath(imageUri);
                            file = new File(imageurl);
                            //compressedImageFile = new ImageZipper(AddressVerficationFormActivity.this).compressToFile(file);

                            BitmapFactory.Options o = new BitmapFactory.Options();
                            o.inSampleSize = 6;
                            Bitmap bm = cropToSquare(BitmapFactory.decodeFile(imageurl, o));
                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                            bm.compress(Bitmap.CompressFormat.JPEG, 100, baos); //bm is the bitmap object
                            byte[] b = baos.toByteArray();
                            String encodedImage = Base64.encodeToString(b, Base64.DEFAULT);
                            imgPic.setImageBitmap(bm);
                            imageFlag = 1;
                            IDProofType_file_name = "";


                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } catch (OutOfMemoryError e) {
                        e.printStackTrace();
                    }

                }
                break;


        }


    }


    private String getRealPathFromURIPath(Uri contentURI) {
        String[] proj = {MediaStore.Images.Media.DATA};
        Cursor cursor = managedQuery(contentURI, proj, null, null, null);
        int column_index = cursor
                .getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
        cursor.moveToFirst();
        return cursor.getString(column_index);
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

    private void formDocImage() {
        String canId;
        Log.d("apihit", "Document");
        Log.d("operation",operation);
        if (prefManager.getUserRole().equals("candidate")){
            canId = prefManager.getCandidateId();
        }else
        {
            canId = prefManager.getCandCandId();
        }

        String canCont = etConctNo.getText().toString();
        String realtionShip = etRealtion.getText().toString();
        String periodFrom = period_form;
        String periodTo = period_to;
        String address = etAddress.getText().toString();
        String policeStation = etPoliceStation.getText().toString();
        String verifierName = etVerfierName.getText().toString();
        String verifierAddress = etVerFierAddress.getText().toString();
        String verifierCont = etVerFierCont.getText().toString();

        RequestBody mFile = RequestBody.create(MediaType.parse(".jpg"), compressedImageFile);
        MultipartBody.Part fileToUpload = MultipartBody.Part.createFormData("file", compressedImageFile.getName(), mFile);
        RequestBody filename = RequestBody.create(MediaType.parse("text/plain"), compressedImageFile.getName());
        progressDialog.show();
        Call<UploadObject> fileUpload = uploadService.residenceFeedBackDocImage(fileToUpload, canId, canCont, realtionShip, periodFrom, periodTo, address, policeStation, verifierName, verifierAddress, verifierCont, docType, prefManager.getUserId(), residencyType, "1", ResidanceFeedbackId, IDProofType_file_name, verifiersignaturefile_name, "Permanent Address", status, etComment.getText().toString(),operation);

        fileUpload.enqueue(new Callback<UploadObject>() {
            @Override
            public void onResponse(Call<UploadObject> call, retrofit2.Response<UploadObject> response) {
                progressDialog.dismiss();
                UploadObject up = response.body();
                if (up.getResponseCode() == 0) {

                    Intent intent = new Intent(AddressVerficationFormActivity.this, AddressVerficationDocActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);

                    String reponsedata = up.getResponseData();
                    String[] separated = reponsedata.split(",");
                    if (separated.length==2) {
                        String feedbackId = separated[0];
                        String autoInID = separated[1];
                        prefManager.savePermamnentautoIncId(autoInID);
                        prefManager.saveFeedBackId(feedbackId);
                    }else {

                    }
                    deleteOneImage();
                    prefManager.saveSubmitFlag("1");

                } else {
                    Toast.makeText(AddressVerficationFormActivity.this, "Problem", Toast.LENGTH_LONG).show();
                }


            }

            @Override
            public void onFailure(Call<UploadObject> call, Throwable t) {
                progressDialog.dismiss();

                Log.e("error", "Error " + t.getMessage());
                showInternetAlert();

                // Toast.makeText(getApplicationContext(), t.getMessage(), Toast.LENGTH_SHORT).show();
                // Toast.makeText(getApplicationContext(), "error", Toast.LENGTH_LONG).show();

            }

        });

    }


    private void signatureAlert() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(AddressVerficationFormActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) AddressVerficationFormActivity.this.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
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
                try {
                    signatureFile = saveImage(bitmap);
                    if (signatureFile == null){
                        Toast.makeText(gps, "The signature could not be saved properly", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                alerDialog1.dismiss();
                //btnClick.setVisibility(View.GONE);
                imgSign.setVisibility(View.VISIBLE);
                //llShow.setVisibility(View.VISIBLE);
                imgSign.setImageBitmap(bitmap);
                llSignatureShow.setVisibility(View.VISIBLE);
                llSignatureView.setVisibility(View.GONE);
                signflag = 1;
                verifiersignaturefile_name = "";
            }
        });


        alerDialog1 = dialogBuilder.create();
        alerDialog1.setCancelable(true);
        Window window = alerDialog1.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alerDialog1.show();
    }


    private void formSignImage() {
        llSubmit.setEnabled(false);
        final String canId;
        Log.d("apihit", "Sign");
        Log.d("operation",operation);
        if (prefManager.getUserRole().equals("candidate")){
            canId = prefManager.getCandidateId();
            t =addresstype;
        }else {
            canId = prefManager.getCandCandId();
            t ="Permanent Address";
        }
        String canCont = etConctNo.getText().toString();
        String realtionShip = etRealtion.getText().toString();
        String periodFrom = period_form;
        String periodTo = period_to;
        String address = etAddress.getText().toString();
        String policeStation = etPoliceStation.getText().toString();
        String verifierName = etVerfierName.getText().toString();
        String verifierAddress = etVerFierAddress.getText().toString();
        String verifierCont = etVerFierCont.getText().toString();
        Layout_to_Image layout_to_image;
        Bitmap bitmap;
        layout_to_image = new Layout_to_Image(AddressVerficationFormActivity.this, imgSign);
        bitmap = layout_to_image.convert_layout();
        Uri tempUri = getImageUri(getApplicationContext(), bitmap);
        File finalFile = signatureFile;
        //File finalFile = new File(getRealPathFromURI(tempUri));
        //File finalFile2 = bitmapToFile(this,bitmap);
        RequestBody mFile1 = RequestBody.create(MediaType.parse(".jpg"), finalFile);
        MultipartBody.Part fileToUpload1 = MultipartBody.Part.createFormData("file", finalFile.getName(), mFile1);
        progressDialog.show();

        AndroidNetworking.upload(Api.sResidenceFeedbackByCandidate)
                .addMultipartParameter("Candidateid", prefManager.getLoginId())
                .addMultipartParameter("candidatecontactno", canCont)
                .addMultipartParameter("candidaterelationship", realtionShip)
                .addMultipartParameter("periodofsaty_from", periodFrom)
                .addMultipartParameter("periodofsaty_to", periodTo)
                .addMultipartParameter("address", address)
                .addMultipartParameter("policestation", policeStation)
                .addMultipartParameter("verifiername", verifierName)
                .addMultipartParameter("verifieraddress", verifierAddress)
                .addMultipartParameter("verifiercontactno", verifierCont)
                .addMultipartParameter("IDProofType", docType)
                .addMultipartParameter("CreatedBy", prefManager.getLoginId())
                .addMultipartParameter("residencetype", residencyType)
                .addMultipartParameter("flag", "2")
                .addMultipartParameter("ResidanceFeedbackId", ResidanceFeedbackId)
                .addMultipartParameter("IDProofType_file_name", IDProofType_file_name)
                .addMultipartParameter("verifiersignaturefile_name", verifiersignaturefile_name)
                .addMultipartParameter("address_type", verficationoption)
                .addMultipartParameter("status", String.valueOf(longitude))
                .addMultipartParameter("comments", String.valueOf(latitude))
                .addMultipartParameter("operation", operation)
                .addMultipartFile("file", finalFile)
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setPercentageThresholdForCancelling(60)
                .setTag("uploadTest")
                .setPriority(Priority.HIGH)
                .build()
                .setUploadProgressListener(new UploadProgressListener() {
                    @Override
                    public void onProgress(long bytesUploaded, long totalBytes) {
                        //progressDialog.show();
                    }
                })
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.e(TAG, "RESIDENCE_FEEDBACK_BY_CANDIDATE: "+response);
                        progressDialog.dismiss();
                        JSONObject job = response;
                        if (job.optString("responseCode").equals("0")) {
                            String reponsedata = job.optString("responseData").replaceAll("\\s+","");
                            Log.d("reponsedata",reponsedata);
                            String[] separated = reponsedata.split(",");
                            if (separated.length==2) {
                                String feedbackId = separated[0];
                                String autoInID = separated[1];
                                prefManager.savePermamnentautoIncId(autoInID);

                                prefManager.saveFeedBackId(feedbackId);
                            }else {

                            }

                            Intent intent = new Intent(AddressVerficationFormActivity.this, AddressVerficationDocActivity.class);
                            intent.putExtra("canName",etName.getText().toString());
                            intent.putExtra("candID",canId);
                            intent.putExtra("edit","0");
                            intent.putExtra("addressTypeID",addressTypeID);
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);



                            //deletesignImage();
                            prefManager.saveSubmitFlag("1");
                            prefManager.saveAddressFormSubmitFlag("1");
                            prefManager.saveAddressT(etAddress.getText().toString());

                        } else {
                            //  Toast.makeText(PermaneAddressActivity.this, "Problem", Toast.LENGTH_LONG).show();
                        }

                    }

                    @Override
                    public void onError(ANError error) {
                        progressDialog.dismiss();
                        // handle error
                        Log.e(TAG, String.valueOf(error));
                        Toast.makeText(getApplicationContext(), "Something went wrong,Please try again", Toast.LENGTH_LONG).show();
                    }
                });


        /*Call<UploadObject> fileUpload = uploadService.residenceFeedBackDocImage(
                fileToUpload1,
                canId,
                canCont,
                realtionShip,
                periodFrom,
                periodTo,
                address,
                policeStation,
                verifierName,
                verifierAddress,
                verifierCont,
                docType,
                prefManager.getUserId(),
                residencyType,
                "2",
                ResidanceFeedbackId,
                IDProofType_file_name,
                verifiersignaturefile_name,
                verficationoption,
                String.valueOf(longitude),
                String.valueOf(latitude),
                operation
        );

        fileUpload.enqueue(new Callback<UploadObject>() {
            @Override
            public void onResponse(Call<UploadObject> call, retrofit2.Response<UploadObject> response) {
                progressDialog.dismiss();
                llSubmit.setEnabled(true);
                UploadObject up = response.body();
                if (up.getResponseCode() == 0) {


                    String reponsedata = up.getResponseData().replaceAll("\\s+","");
                    Log.d("reponsedata",reponsedata);
                    String[] separated = reponsedata.split(",");
                    if (separated.length==2) {
                        String feedbackId = separated[0];
                        String autoInID = separated[1];
                        prefManager.savePermamnentautoIncId(autoInID);

                        prefManager.saveFeedBackId(feedbackId);
                }else {

                }

                    Intent intent = new Intent(AddressVerficationFormActivity.this, AddressVerficationDocActivity.class);
                    intent.putExtra("canName",etName.getText().toString());
                    intent.putExtra("candID",canId);
                    intent.putExtra("edit","0");
                    intent.putExtra("addressTypeID",addressTypeID);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);



                    //deletesignImage();
                    prefManager.saveSubmitFlag("1");
                    prefManager.saveAddressFormSubmitFlag("1");
                    prefManager.saveAddressT(etAddress.getText().toString());

                } else {
                  //  Toast.makeText(PermaneAddressActivity.this, "Problem", Toast.LENGTH_LONG).show();
                }


            }

            @Override
            public void onFailure(Call<UploadObject> call, Throwable t) {
                progressDialog.dismiss();
                Log.e("error", "Error " + t.getMessage());
                showInternetAlert();
                // Toast.makeText(getApplicationContext(), t.getMessage(), Toast.LENGTH_SHORT).show();
                // Toast.makeText(getApplicationContext(), "error", Toast.LENGTH_LONG).show();
            }
        });*/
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

    private void formBothImage() {
        String canId;
        Log.d("apihit", "Both");
        Log.d("operation",operation);
        if (prefManager.getUserRole().equals("candidate")){
            canId = prefManager.getCandidateId();
            t =addresstype;
        }else
        {
            canId = prefManager.getCandCandId();
            t ="Permanent Address";
        }
        String canCont = etConctNo.getText().toString();
        String realtionShip = etRealtion.getText().toString();
        String periodFrom = period_form;
        String periodTo = period_to;
        String address = etAddress.getText().toString();
        String policeStation = etPoliceStation.getText().toString();
        String verifierName = etVerfierName.getText().toString();
        String verifierAddress = etVerFierAddress.getText().toString();
        String verifierCont = etVerFierCont.getText().toString();

        RequestBody mFile = RequestBody.create(MediaType.parse(".jpg"), compressedImageFile);
        MultipartBody.Part fileToUpload = MultipartBody.Part.createFormData("file", compressedImageFile.getName(), mFile);
        RequestBody filename = RequestBody.create(MediaType.parse("text/plain"), compressedImageFile.getName());

        RequestBody mFile1 = RequestBody.create(MediaType.parse(".jpg"), f);
        MultipartBody.Part fileToUpload1 = MultipartBody.Part.createFormData("file", f.getName(), mFile1);
        progressDialog.show();
        Call<UploadObject> fileUpload = uploadService.residenceFeedBackBothImage(fileToUpload, fileToUpload1, canId, canCont, realtionShip, periodFrom, periodTo, address, policeStation, verifierName, verifierAddress, verifierCont, docType, prefManager.getUserId(), residencyType, "3", ResidanceFeedbackId, "", "", address, status, etComment.getText().toString(),operation);

        fileUpload.enqueue(new Callback<UploadObject>() {
            @Override
            public void onResponse(Call<UploadObject> call, retrofit2.Response<UploadObject> response) {
                progressDialog.dismiss();
                UploadObject up = response.body();
                if (up.getResponseCode() == 0) {

                    Intent intent = new Intent(AddressVerficationFormActivity.this, AddressVerficationDocActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);


                    String reponsedata = up.getResponseData();
                    String[] separated = reponsedata.split(",");

                    if (separated.length==2) {
                        String feedbackId = separated[0];
                        String autoInID = separated[1];
                        prefManager.savePermamnentautoIncId(autoInID);
                        prefManager.saveFeedBackId(feedbackId);
                    }else {

                    }
                    deleteOneImage();
                    deletesignImage();
                    prefManager.saveSubmitFlag("1");


                } else {
                   // Toast.makeText(PermaneAddressActivity.this, "Problem", Toast.LENGTH_LONG).show();
                }


            }

            @Override
            public void onFailure(Call<UploadObject> call, Throwable t) {
                progressDialog.dismiss();

                Log.e("error", "Error " + t.getMessage());
                showInternetAlert();

                // Toast.makeText(getApplicationContext(), t.getMessage(), Toast.LENGTH_SHORT).show();
                // Toast.makeText(getApplicationContext(), "error", Toast.LENGTH_LONG).show();

            }

        });

    }


    public void apihit() {


            formSignImage();

    }


    private String getCompleteAddressString(double LATITUDE, double LONGITUDE) {
        String strAdd = "";
        Geocoder geocoder = new Geocoder(AddressVerficationFormActivity.this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(LATITUDE, LONGITUDE, 1);
            if (addresses != null) {
                Address returnedAddress = addresses.get(0);
                StringBuilder strReturnedAddress = new StringBuilder("");

                for (int i = 0; i <= returnedAddress.getMaxAddressLineIndex(); i++) {
                    strReturnedAddress.append(returnedAddress.getAddressLine(i)).append("\n");
                }
                strAdd = strReturnedAddress.toString();
                Log.w("My Current ", strReturnedAddress.toString());
            } else {
                Log.w("My Current", "No Address returned!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            Log.w("My Current", "Canont get Address!");
        }
        return strAdd;
    }


    private void showFormDateDialog() {
        DatePickerDialog.OnDateSetListener onDateSetListener = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker datePicker, int year, int month, int dayOfMonth) {
                StringBuffer strBuf = new StringBuffer();
                strBuf.append("Select date is ");
                strBuf.append(year);
                strBuf.append("-");
                strBuf.append(month + 1);
                strBuf.append("-");
                strBuf.append(dayOfMonth);


            }
        };

        // Get current year, month and day.
        Calendar now = Calendar.getInstance();
        final int year2 = now.get(Calendar.YEAR);
        int month = now.get(Calendar.MONTH);
        int day = now.get(Calendar.DAY_OF_MONTH);

        // Create the new DatePickerDialog instance.
        /*DatePickerDialog datePickerDialog = new DatePickerDialog(SalesManageActivity.this, android.R.style.Theme_Holo_Dialog, onDateSetListener, year, month, day);*/
        final DatePickerDialog dialog = new DatePickerDialog(AddressVerficationFormActivity.this, android.R.style.Theme_Holo_Dialog, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker datePicker, int y, int m, int d) {

                String sdate = (m + 1) + "/" + d + "/" + y;
                int s = (m + 1) + d + y;

                int month = (m + 1);
                if (month == 1) {
                    monthname = "Jan";

                } else if (month == 2) {
                    monthname = "Feb";
                } else if (month == 3) {
                    monthname = "Mar";
                } else if (month == 4) {
                    monthname = "Apr";
                } else if (month == 5) {
                    monthname = "May";
                } else if (month == 6) {
                    monthname = "Jun";
                } else if (month == 7) {
                    monthname = "Jul";
                } else if (month == 8) {
                    monthname = "Aug";
                } else if (month == 9) {
                    monthname = "Sep";
                } else if (month == 10) {
                    monthname = "Oct";
                } else if (month == 11) {
                    monthname = "Nov";
                } else if (month == 12) {
                    monthname = "Dec";
                }

                period_form = d + "-" + monthname + "-" + y;

                tvForm.setText(period_form);
                formYear = y;
                fromDate = d;

                //  pref.saveDOJ(sdate);


            }
        }, year2, month, day);


        // Set dialog icon and title.
        dialog.setIcon(R.drawable.clockicon);
        dialog.setTitle("Please select date.");
        dialog.getDatePicker().setMaxDate((long) (System.currentTimeMillis() - 1000));

        // Popup the dialog.

        dialog.show();
    }

    private void showToDateDialog() {
        DatePickerDialog.OnDateSetListener onDateSetListener = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker datePicker, int year, int month, int dayOfMonth) {
                StringBuffer strBuf = new StringBuffer();
                strBuf.append("Select date is ");
                strBuf.append(year);
                strBuf.append("-");
                strBuf.append(month + 1);
                strBuf.append("-");
                strBuf.append(dayOfMonth);


            }
        };

        // Get current year, month and day.
        Calendar now = Calendar.getInstance();
        final int year2 = now.get(Calendar.YEAR);
        int month = now.get(Calendar.MONTH);
        int day = now.get(Calendar.DAY_OF_MONTH);

        // Create the new DatePickerDialog instance.
        /*DatePickerDialog datePickerDialog = new DatePickerDialog(SalesManageActivity.this, android.R.style.Theme_Holo_Dialog, onDateSetListener, year, month, day);*/
        final DatePickerDialog dialog = new DatePickerDialog(AddressVerficationFormActivity.this, android.R.style.Theme_Holo_Dialog, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker datePicker, int y, int m, int d) {

                String sdate = (m + 1) + "/" + d + "/" + y;
                int s = (m + 1) + d + y;

                int month = (m + 1);
                if (month == 1) {
                    monthname1 = "Jan";

                } else if (month == 2) {
                    monthname1 = "Feb";
                } else if (month == 3) {
                    monthname1 = "Mar";
                } else if (month == 4) {
                    monthname1 = "Apr";
                } else if (month == 5) {
                    monthname1 = "May";
                } else if (month == 6) {
                    monthname1 = "Jun";
                } else if (month == 7) {
                    monthname1 = "Jul";
                } else if (month == 8) {
                    monthname1 = "Aug";
                } else if (month == 9) {
                    monthname1 = "Sep";
                } else if (month == 10) {
                    monthname1 = "Oct";
                } else if (month == 11) {
                    monthname1 = "Nov";
                } else if (month == 12) {
                    monthname1 = "Dec";
                }

                period_to = d + "-" + monthname1 + "-" + y;

                tvTo.setText(period_to);
                toYear = y;
                toDate = d;

                //  pref.saveDOJ(sdate);
            }
        }, year2, month, day);


        // Set dialog icon and title.
        dialog.setIcon(R.drawable.clockicon);
        dialog.setTitle("Please select date.");
        dialog.getDatePicker().setMaxDate((long) (System.currentTimeMillis() - 1000));

        // Popup the dialog.

        dialog.show();
    }


    private void getResidanceList() {
        String localurl=AppData.localUrl+"ManageResidentialFeedBackGet?candidateId="+prefManager.getCandCandId()+"&address_type=Permanent%20Address";
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ManageResidentialFeedBackGet?candidateId="+prefManager.getCandCandId()+"&address_type=Permanent%20Address";
        Log.d("residancelist", surl);
        final ProgressDialog progressBar = new ProgressDialog(AddressVerficationFormActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        Log.d("clint", "1");

        AndroidNetworking.post(Api.sManageResidentialFeedBackGet)
                .addQueryParameter("CandidateId", prefManager.getLoginId())
                .addQueryParameter("address_type", "Permanent%20Address")
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.e(TAG, "MANAGE_RESIDENTIAL_FEEDBACK_GET: "+response.toString());
                        progressBar.dismiss();
                        try {
                            JSONObject job1 = response;
                            Log.e("response12", "@@@@@@" + job1);
                            String responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {
                                operation="1";
                                JSONArray responseData = job1.optJSONArray("responseData");
                                for (int i = 0; i < responseData.length(); i++) {
                                    JSONObject obj = responseData.getJSONObject(i);
                                    String address = obj.optString("address").replace("\\\\\\", "");
                                    Log.d("ccuu", address);
                                    etAddress.setText(address);

                                    String periodofsaty_from = obj.optString("periodofsaty_from");
                                    period_form = periodofsaty_from;
                                    tvForm.setText(periodofsaty_from);

                                    String periodofsaty_to = obj.optString("periodofsaty_to");
                                    periodofsaty_to = periodofsaty_to;
                                    tvTo.setText(periodofsaty_to);

                                    String residencetype = obj.optString("residencetype");
                                    residencyType = residencetype;
                                    if (residencetype.equals("Own")) {
                                        imgOwned.setVisibility(View.VISIBLE);

                                    } else if (residencetype.equals("Rented")) {
                                        imgRented.setVisibility(View.VISIBLE);
                                    } else if (residencetype.equals("PG")) {
                                        imgPG.setVisibility(View.VISIBLE);
                                    } else {
                                        imgRented.setVisibility(View.GONE);
                                        imgOwned.setVisibility(View.GONE);
                                        imgPG.setVisibility(View.GONE);
                                        residencyType = "";
                                    }

                                    String policestation = obj.optString("policestation");
                                    etPoliceStation.setText(policestation);

                                    String IDProofType = obj.optString("IDProofType");
                                    docType = IDProofType;
                                    if (IDProofType.equals("Voter Card")) {
                                        imgVoter.setVisibility(View.VISIBLE);

                                    } else if (IDProofType.equals("Pan Card")) {
                                        imgPAN.setVisibility(View.VISIBLE);

                                    } else if (IDProofType.equals("Aadhar Card")) {
                                        imgAadhar.setVisibility(View.VISIBLE);

                                    } else if (IDProofType.equals("Passport")) {
                                        imgPassport.setVisibility(View.VISIBLE);

                                    } else if (IDProofType.equals("Driving")) {
                                        imgDriving.setVisibility(View.VISIBLE);

                                    } else if (IDProofType.equals("Other")) {
                                        imgDriving.setVisibility(View.VISIBLE);

                                    }

                                    String IDProofType_file = obj.optString("IDProofType_file");
                                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                    byte[] imageBytes = baos.toByteArray();
                                    imageBytes = Base64.decode(IDProofType_file, Base64.DEFAULT);
                                    Bitmap decodedImage = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                                    imgPic.setImageBitmap(decodedImage);
                                    if (!IDProofType_file.equals("")) {
                                        llDocPic.setVisibility(View.VISIBLE);
                                    } else {
                                        llDocPic.setVisibility(View.GONE);
                                    }

                                    String verifiername = obj.optString("verifiername");
                                    etVerfierName.setText(verifiername);

                                    String verifieraddress = obj.optString("verifieraddress").replace("\\\\\\", "");
                                    ;
                                    etVerFierAddress.setText(verifieraddress);

                                    String verifiercontactno = obj.optString("verifiercontactno");
                                    etVerFierCont.setText(verifiercontactno);

                                    String candidaterelationship = obj.optString("candidaterelationship");
                                    etRealtion.setText(candidaterelationship);


                                    String candidatecontactno = obj.optString("candidatecontactno");
                                    etConctNo.setText(candidatecontactno);
                                    String verifiersignaturefile = obj.optString("verifiersignaturefile");

                                    IDProofType_file_name = obj.optString("IDProofType_file_name");
                                    verifiersignaturefile_name = obj.optString("verifiersignaturefile_name");
                                    if (!verifiersignaturefile.equals("")) {
                                        btnClick.setVisibility(View.GONE);
                                        llSignatureView.setVisibility(View.GONE);
                                        imgSign.setVisibility(View.VISIBLE);
                                        //llShow.setVisibility(View.VISIBLE);
                                        llSignatureShow.setVisibility(View.VISIBLE);
                                    } else {
                                        //btnClick.setVisibility(View.VISIBLE);
                                        llSignatureView.setVisibility(View.VISIBLE);
                                        imgSign.setVisibility(View.VISIBLE);
                                        //llShow.setVisibility(View.GONE);
                                        llSignatureShow.setVisibility(View.GONE);
                                    }

                                    docId=obj.optString("doc_id");
                                    serverReportStatus=obj.optString("reportStatus");
                                    Log.d("serverReportStatus",serverReportStatus);
                                    String comments=obj.optString("comments");
                                    etComment.setText(comments);






                                    ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
                                    byte[] imageBytes1 = baos1.toByteArray();
                                    imageBytes1 = Base64.decode(verifiersignaturefile, Base64.DEFAULT);
                                    Bitmap decodedImage1 = BitmapFactory.decodeByteArray(imageBytes1, 0, imageBytes1.length);
                                    imgSign.setImageBitmap(decodedImage1);
                                    ResidanceFeedbackId = obj.optString("ResidanceFeedbackId");


                                    ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(AddressVerficationFormActivity.this, android.R.layout.simple_spinner_item, clorList);
                                    dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                                    spStatus.setAdapter(dataAdapter);
                                    int index = dataAdapter.getPosition(serverReportStatus);
                                    Log.d("indexr", String.valueOf(index));
                                    spStatus.setSelection(index);

                                }


                            } else {
                                ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(AddressVerficationFormActivity.this, android.R.layout.simple_spinner_item, clorList);
                                dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                                spStatus.setAdapter(dataAdapter);
                                etAddress.setText(cuuaddress);
                                tvForm.setText("");
                                tvTo.setText(period_to);
                                residencyType = "";
                                imgRented.setVisibility(View.GONE);
                                imgOwned.setVisibility(View.GONE);
                                imgPG.setVisibility(View.GONE);
                                etPoliceStation.setText("");
                                docType = "";
                                imgVoter.setVisibility(View.GONE);
                                imgAadhar.setVisibility(View.GONE);
                                imgPAN.setVisibility(View.GONE);
                                imgPassport.setVisibility(View.GONE);
                                imgDriving.setVisibility(View.GONE);
                                imgOther.setVisibility(View.GONE);
                                llDocPic.setVisibility(View.GONE);
                                imgPic.setImageResource(R.drawable.noimage);
                                etVerfierName.setText("");
                                etVerFierCont.setText("");
                                etRealtion.setText("");
                                etConctNo.setText("");
                                IDProofType_file_name = "";
                                verifiersignaturefile_name = "";
                                ResidanceFeedbackId = "";
                                operation="0";

                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                            //Toast.makeText(SalaryActivity.this, "Volly Error", Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressBar.dismiss();
                        Log.e(TAG, "MANAGE_RESIDENTIAL_FEEDBACK_GET_onError: "+anError);
                    }
                });










        StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("responseLogin =======", response);
                        progressBar.dismiss();

                        try {
                            JSONObject job1 = new JSONObject(response);
                            Log.e("response12", "@@@@@@" + job1);
                            String responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {
                                 operation="1";
                                JSONArray responseData = job1.optJSONArray("responseData");
                                for (int i = 0; i < responseData.length(); i++) {
                                    JSONObject obj = responseData.getJSONObject(i);
                                    String address = obj.optString("address").replace("\\\\\\", "");
                                    Log.d("ccuu", address);
                                    etAddress.setText(address);

                                    String periodofsaty_from = obj.optString("periodofsaty_from");
                                    period_form = periodofsaty_from;
                                    tvForm.setText(periodofsaty_from);

                                    String periodofsaty_to = obj.optString("periodofsaty_to");
                                    periodofsaty_to = periodofsaty_to;
                                    tvTo.setText(periodofsaty_to);

                                    String residencetype = obj.optString("residencetype");
                                    residencyType = residencetype;
                                    if (residencetype.equals("Own")) {
                                        imgOwned.setVisibility(View.VISIBLE);

                                    } else if (residencetype.equals("Rented")) {
                                        imgRented.setVisibility(View.VISIBLE);
                                    } else if (residencetype.equals("PG")) {
                                        imgPG.setVisibility(View.VISIBLE);
                                    } else {
                                        imgRented.setVisibility(View.GONE);
                                        imgOwned.setVisibility(View.GONE);
                                        imgPG.setVisibility(View.GONE);
                                        residencyType = "";
                                    }

                                    String policestation = obj.optString("policestation");
                                    etPoliceStation.setText(policestation);

                                    String IDProofType = obj.optString("IDProofType");
                                    docType = IDProofType;
                                    if (IDProofType.equals("Voter Card")) {
                                        imgVoter.setVisibility(View.VISIBLE);

                                    } else if (IDProofType.equals("Pan Card")) {
                                        imgPAN.setVisibility(View.VISIBLE);

                                    } else if (IDProofType.equals("Aadhar Card")) {
                                        imgAadhar.setVisibility(View.VISIBLE);

                                    } else if (IDProofType.equals("Passport")) {
                                        imgPassport.setVisibility(View.VISIBLE);

                                    } else if (IDProofType.equals("Driving")) {
                                        imgDriving.setVisibility(View.VISIBLE);

                                    } else if (IDProofType.equals("Other")) {
                                        imgDriving.setVisibility(View.VISIBLE);

                                    }

                                    String IDProofType_file = obj.optString("IDProofType_file");
                                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                    byte[] imageBytes = baos.toByteArray();
                                    imageBytes = Base64.decode(IDProofType_file, Base64.DEFAULT);
                                    Bitmap decodedImage = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                                    imgPic.setImageBitmap(decodedImage);
                                    if (!IDProofType_file.equals("")) {
                                        llDocPic.setVisibility(View.VISIBLE);
                                    } else {
                                        llDocPic.setVisibility(View.GONE);
                                    }

                                    String verifiername = obj.optString("verifiername");
                                    etVerfierName.setText(verifiername);

                                    String verifieraddress = obj.optString("verifieraddress").replace("\\\\\\", "");
                                    ;
                                    etVerFierAddress.setText(verifieraddress);

                                    String verifiercontactno = obj.optString("verifiercontactno");
                                    etVerFierCont.setText(verifiercontactno);

                                    String candidaterelationship = obj.optString("candidaterelationship");
                                    etRealtion.setText(candidaterelationship);


                                    String candidatecontactno = obj.optString("candidatecontactno");
                                    etConctNo.setText(candidatecontactno);
                                    String verifiersignaturefile = obj.optString("verifiersignaturefile");

                                    IDProofType_file_name = obj.optString("IDProofType_file_name");
                                    verifiersignaturefile_name = obj.optString("verifiersignaturefile_name");
                                    if (!verifiersignaturefile.equals("")) {
                                        btnClick.setVisibility(View.GONE);
                                        imgSign.setVisibility(View.VISIBLE);
                                        llShow.setVisibility(View.VISIBLE);
                                    } else {
                                        btnClick.setVisibility(View.VISIBLE);
                                        imgSign.setVisibility(View.VISIBLE);
                                        llShow.setVisibility(View.GONE);
                                    }

                                    docId=obj.optString("doc_id");
                                    serverReportStatus=obj.optString("reportStatus");
                                    Log.d("serverReportStatus",serverReportStatus);
                                    String comments=obj.optString("comments");
                                    etComment.setText(comments);






                                    ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
                                    byte[] imageBytes1 = baos1.toByteArray();
                                    imageBytes1 = Base64.decode(verifiersignaturefile, Base64.DEFAULT);
                                    Bitmap decodedImage1 = BitmapFactory.decodeByteArray(imageBytes1, 0, imageBytes1.length);
                                    imgSign.setImageBitmap(decodedImage1);
                                    ResidanceFeedbackId = obj.optString("ResidanceFeedbackId");


                                    ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(AddressVerficationFormActivity.this, android.R.layout.simple_spinner_item, clorList);
                                    dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                                    spStatus.setAdapter(dataAdapter);
                                    int index = dataAdapter.getPosition(serverReportStatus);
                                    Log.d("indexr", String.valueOf(index));
                                    spStatus.setSelection(index);

                                }


                            } else {
                                ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(AddressVerficationFormActivity.this, android.R.layout.simple_spinner_item, clorList);
                                dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                                spStatus.setAdapter(dataAdapter);
                                etAddress.setText(cuuaddress);
                                tvForm.setText("");
                                tvTo.setText(period_to);
                                residencyType = "";
                                imgRented.setVisibility(View.GONE);
                                imgOwned.setVisibility(View.GONE);
                                imgPG.setVisibility(View.GONE);
                                etPoliceStation.setText("");
                                docType = "";
                                imgVoter.setVisibility(View.GONE);
                                imgAadhar.setVisibility(View.GONE);
                                imgPAN.setVisibility(View.GONE);
                                imgPassport.setVisibility(View.GONE);
                                imgDriving.setVisibility(View.GONE);
                                imgOther.setVisibility(View.GONE);
                                llDocPic.setVisibility(View.GONE);
                                imgPic.setImageResource(R.drawable.noimage);
                                etVerfierName.setText("");
                                etVerFierCont.setText("");
                                etRealtion.setText("");
                                etConctNo.setText("");
                                IDProofType_file_name = "";
                                verifiersignaturefile_name = "";
                                ResidanceFeedbackId = "";
                                operation="0";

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
        RequestQueue requestQueue = Volley.newRequestQueue(AddressVerficationFormActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                MY_SOCKET_TIMEOUT_MS,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

    }

    private void canValuecheck() {
        //String localurl=AppData.localUrl+"ManageCandidate/IsAddressFeedbackv2?id="+prefManager.getCandidateId()+"&address_type="+addressTypeID;
        Log.e(TAG, "canValuecheck: \nid: "+prefManager.getLoginId()
                +"\naddress_type: "+addressTypeID+"\nTOKEN: "+prefManager.getAccessToken());
        Log.e(TAG, "canValuecheck: "+addressTypeID);
        AndroidNetworking.get(Api.sIsAddressFeedbackV2)
                .addQueryParameter("id", prefManager.getLoginId())
                .addQueryParameter("address_type", String.valueOf(addressTypeID))
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.e(TAG,"IS_ADDRESS_FEEDBACK: "+response.toString(4));
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                        JSONObject job1 = response;
                        //Log.e("response12", "@@@@@@" + job1);
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseText.equalsIgnoreCase("1")) {
                            llValue.setVisibility(View.VISIBLE);
                            llLoader.setVisibility(View.GONE);
                        } else if (responseText.equalsIgnoreCase("-1")){
                            showqcDialog();
                        }else {
                            llLoader.setVisibility(View.VISIBLE);
                            llValue.setVisibility(View.GONE);
                            getAPIKey();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        llLoader.setVisibility(View.GONE);
                        Log.e("ert", anError.toString());
                        showInternetAlert();
                    }
                });





        /*final String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/?id="+prefManager.getCandidateId()+"&address_type="+addressTypeID;
        Log.d("residancelist", surl);
        llLoader.setVisibility(View.VISIBLE);

        StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("responseLogin", response);



                        try {
                            JSONObject job1 = new JSONObject(response);
                            Log.e("response12", "@@@@@@" + job1);
                            String responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseText.equalsIgnoreCase("1")) {

                                 llValue.setVisibility(View.VISIBLE);
                                llLoader.setVisibility(View.GONE);

                            } else if (responseText.equalsIgnoreCase("-1")){
                                showqcDialog();
                            }else {
                                llLoader.setVisibility(View.VISIBLE);
                                llValue.setVisibility(View.GONE);
                                getAPIKey();
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                            //Toast.makeText(SalaryActivity.this, "Volly Error", Toast.LENGTH_LONG).show();
                        }

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                llLoader.setVisibility(View.GONE);

                // Toast.makeText(SalaryActivity.this, "volly 2" + error.toString(), Toast.LENGTH_LONG).show();
                Log.e("ert", error.toString());
                showInternetAlert();

            }
        }) {

        };
        RequestQueue requestQueue = Volley.newRequestQueue(AddressVerficationFormActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                MY_SOCKET_TIMEOUT_MS,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));*/

    }


    /*public void saveImage(Bitmap myBitmap) throws FileNotFoundException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        myBitmap.compress(Bitmap.CompressFormat.JPEG, 90, bytes);
        *//*wallpaperDirectory = new File(
                Environment.getExternalStorageDirectory() + IMAGE_DIRECTORY *//**//*iDyme folder*//**//*);*//*
        wallpaperDirectory =  new File(getExternalFilesDir(null), IMAGE_DIRECTORY);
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
            *//*FileOutputStream fo = null;
            try {
                fo = new FileOutputStream(f);
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }
            if(fo!=null){
                fo.write(bytes.toByteArray());
                MediaScannerConnection.scanFile(PermaneAddressActivity.this,
                        new String[]{f.getPath()},
                        new String[]{"image/jpeg"}, null);
                fo.close();
                Log.d("TAG", "File Saved::--->" + f.getAbsolutePath());

            }*//*
            Bitmap bitmap = myBitmap;
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 0 *//*ignored for PNG*//*, bos);
            byte[] bitmapdata = bos.toByteArray();

//write the bytes in file
            FileOutputStream fos = new FileOutputStream(f);
            fos.write(bitmapdata);
            fos.flush();
            fos.close();

        *//*} catch (IOException e1) {
            e1.printStackTrace();
        }*//*


        } catch (IOException e) {
            e.printStackTrace();
        }

    }*/

    private File saveImage(Bitmap bitmap) {

        // Create Handcare folder inside app-specific storage
        wallpaperDirectory =  new File(getExternalFilesDir(null), IMAGE_DIRECTORY);

        // Create directory if it doesn't exist
        if (!wallpaperDirectory.exists()) {
            if (!wallpaperDirectory.mkdirs()) {
                Log.e("SAVE_IMAGE", "Failed to create directory.");
                return null;
            }
        }

        // Create image file
        File imageFile = new File(
                wallpaperDirectory,
                System.currentTimeMillis() + ".jpg");

        FileOutputStream fos = null;

        try {

            fos = new FileOutputStream(imageFile);

            // Save as JPEG
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);

            fos.flush();

            Log.d("SAVE_IMAGE", "Saved Successfully");
            Log.d("SAVE_IMAGE", "Path : " + imageFile.getAbsolutePath());
            Log.d("SAVE_IMAGE", "Exists : " + imageFile.exists());
            Log.d("SAVE_IMAGE", "Size : " + imageFile.length());

            return imageFile;

        } catch (Exception e) {
            e.printStackTrace();
            return null;

        } finally {

            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

        private void showInternetAlert() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(AddressVerficationFormActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) AddressVerficationFormActivity.this.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.slowinternet_dialog, null);
        dialogBuilder.setView(dialogView);
        Button btnTry = (Button) dialogView.findViewById(R.id.btnTry);
        btnTry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                alert1.dismiss();
            }
        });
        alert1 = dialogBuilder.create();
        alert1.setCancelable(true);
        Window window = alert1.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alert1.show();
    }

    public void deleteOneImage() {
        String file_dj_path = Environment.getExternalStorageDirectory() + "/ECP_Screenshots/abc.jpg";
        File fdelete = new File(imageurl);
        if (fdelete.exists()) {
            if (fdelete.delete()) {
                Log.e("printtt", "file Deleted :" + imageurl);
                callBroadCast();
            } else {
                Log.e("printtt", "file not Deleted :" + file_dj_path);
            }
        }


    }

    public void deletesignImage() {
        String file_dj_path = Environment.getExternalStorageDirectory() + "/ECP_Screenshots/abc.jpg";
        File fdelete = new File(path);
        if (fdelete.exists()) {
            if (fdelete.delete()) {
                Log.e("printtt", "file Deleted :" + path);
//                callBroadCast();
            } else {
                Log.e("printtt", "file not Deleted :" + file_dj_path);
            }
        }


    }

    public void callBroadCast() {
        if (Build.VERSION.SDK_INT >= 14) {
            Log.e("-->", " >= 14");
            MediaScannerConnection.scanFile(AddressVerficationFormActivity.this, new String[]{Environment.getExternalStorageDirectory().toString()}, null, new MediaScannerConnection.OnScanCompletedListener() {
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

    private void canOrNot(){
        if (prefManager.getUserRole().equalsIgnoreCase("candidate")){

            if (etAddress.getText().toString().length() > 0) {
                if (!period_form.equals("")) {
                    if (!period_to.equals("")) {
                        if (!residencyType.equals("")) {
                            if (etPoliceStation.getText().length() > 0) {
                                if (etVerfierName.getText().toString().length() > 0) {
                                    if (etVerFierAddress.getText().toString().length() > 0) {
                                        if (etConctNo.getText().toString().length() > 9) {
                                            if (etVerFierCont.getText().toString().length() > 9) {
                                                if (etRealtion.getText().toString().length() > 0) {

                                                    if (toYear > formYear || toYear == formYear) {
                                                        if (etName.getText().toString().length() >0) {
                                                            if (signflag==1){
                                                                apihit();
                                                            }else
                                                            {
                                                                Toast.makeText(AddressVerficationFormActivity.this,"Please Give your Digital Signature",Toast.LENGTH_LONG).show();
                                                            }



                                                        } else {
                                                            Toast.makeText(getApplicationContext(), "Please enter name", Toast.LENGTH_LONG).show();
                                                        }
                                                    } else {
                                                        Toast.makeText(AddressVerficationFormActivity.this, "Please enter Proper Period of Stay_From", Toast.LENGTH_LONG).show();

                                                    }

                                                } else {
                                                    etRealtion.requestFocus();
                                                    etRealtion.setError("Please enter Relation with Candidate");
                                                }
                                            } else {
                                                etVerFierCont.requestFocus();
                                                etVerFierCont.setError("Please enter Verifier Contact Number");
                                            }


                                        } else {
                                            etConctNo.requestFocus();
                                            etConctNo.setError("Please enter Contact Number");
                                        }

                                    } else {
                                        etVerFierAddress.requestFocus();
                                        etVerFierAddress.setError("Please enter Verifier Address");
                                    }

                                } else {
                                    etVerfierName.requestFocus();
                                    etVerfierName.setError("Please enter Verifier Name");
                                }

                            } else {
                                etPoliceStation.requestFocus();
                                etPoliceStation.setError("Please enter police Staion");
                            }

                        } else {
                            Toast.makeText(AddressVerficationFormActivity.this, "Please set Residence Type", Toast.LENGTH_LONG).show();
                        }


                    } else {
                        Toast.makeText(AddressVerficationFormActivity.this, "Please set Period of stay_form", Toast.LENGTH_LONG).show();
                    }

                } else {
                    Toast.makeText(AddressVerficationFormActivity.this, "Please set Period of stay_to", Toast.LENGTH_LONG).show();

                }

            } else {
                etAddress.setError("Please enter address");
                etAddress.requestFocus();
            }

        }else{

            if (etAddress.getText().toString().length() > 0) {
                if (!period_form.equals("")) {
                    if (!period_to.equals("")) {
                        if (!residencyType.equals("")) {
                            if (etPoliceStation.getText().length() > 0) {
                                if (etVerfierName.getText().toString().length() > 0) {
                                    if (etVerFierAddress.getText().toString().length() > 0) {
                                        if (etConctNo.getText().toString().length() > 9) {
                                            if (etVerFierCont.getText().toString().length() > 9) {
                                                if (etRealtion.getText().toString().length() > 0) {

                                                    if (toYear > formYear || toYear == formYear) {
                                                        if (status != "") {
                                                            if (signflag==1){
                                                                apihit();
                                                            }else {
                                                                Toast.makeText(AddressVerficationFormActivity.this,"Please Provide Verifer Digital Signature",Toast.LENGTH_LONG).show();
                                                            }
                                                        } else {
                                                            Toast.makeText(getApplicationContext(), "Please select report status", Toast.LENGTH_LONG).show();
                                                        }
                                                    } else {
                                                        Toast.makeText(AddressVerficationFormActivity.this, "Please enter Proper Period of Stay_From", Toast.LENGTH_LONG).show();

                                                    }

                                                } else {
                                                    etRealtion.requestFocus();
                                                    etRealtion.setError("Please enter Relation with Candidate");
                                                }
                                            } else {
                                                etVerFierCont.requestFocus();
                                                etVerFierCont.setError("Please enter Verifier Contact Number");
                                            }


                                        } else {
                                            etConctNo.requestFocus();
                                            etConctNo.setError("Please enter Contact Number");
                                        }

                                    } else {
                                        etVerFierAddress.requestFocus();
                                        etVerFierAddress.setError("Please enter Verifier Address");
                                    }

                                } else {
                                    etVerfierName.requestFocus();
                                    etVerfierName.setError("Please enter Verifier Name");
                                }

                            } else {
                                etPoliceStation.requestFocus();
                                etPoliceStation.setError("Please enter police Staion");
                            }

                        } else {
                            Toast.makeText(AddressVerficationFormActivity.this, "Please set Residence Type", Toast.LENGTH_LONG).show();
                        }


                    } else {
                        Toast.makeText(AddressVerficationFormActivity.this, "Please set Period of stay_form", Toast.LENGTH_LONG).show();
                    }

                } else {
                    Toast.makeText(AddressVerficationFormActivity.this, "Please set Period of stay_to", Toast.LENGTH_LONG).show();

                }

            } else {
                etAddress.setError("Please enter address");
                etAddress.requestFocus();
            }

        }
    }


    private void resetDialog(){

        AlertDialog.Builder builder = new AlertDialog.Builder(this);


        //Setting message manually and performing action on button click
        builder.setMessage("If you Reset then All of your Data and Images will be Deleted Permanently.Do You want to reset?")
                .setCancelable(false)
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();
                        reset();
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
        alert.setTitle("Reset Dialog");
        alert.show();
    }


    private void reLoginDialog(){

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        //builder.setMessage(R.string.dialog_message) .setTitle(R.string.dialog_title);

        //Setting message manually and performing action on button click
        builder.setMessage("To reset the value you have to relogin")
                .setCancelable(false)
                .setPositiveButton("ok", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        reset();

                    }
                });

        //Creating dialog box
        AlertDialog alert = builder.create();
        //Setting the title manually
        alert.setTitle("Re-login Dialog");
        alert.show();
    }


    private void reset() {

        String localURL=AppData.localUrl+"ManageCandidate/ResetCandidatev2?id="+prefManager.getUserId()+"&type="+addressTypeID;

        //sResetCandidateV2
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ManageCandidate/ResetCandidatev2?id="+prefManager.getUserId()+"&type="+addressTypeID;
        Log.d("residancelist", localURL);
        final ProgressDialog progressBar = new ProgressDialog(AddressVerficationFormActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        Log.d("clint", "1");

        AndroidNetworking.get(Api.sResetCandidateV2)
                .addQueryParameter("id", prefManager.getLoginId())
                .addQueryParameter("type", String.valueOf(addressTypeID))
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.e(TAG,"RESET_CANDIDATE: "+response.toString());
                        progressBar.dismiss();
                        JSONObject job1 = response;
                        //Log.e("response12", "@@@@@@" + job1);
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            Intent intent=new Intent(AddressVerficationFormActivity.this,LoginActivity.class);
                            startActivity(intent);
                            finish();
                        } else {}
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressBar.dismiss();
                        Log.e(TAG, "RESET_CANDIDATE_anError"+anError.toString());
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
                               Intent intent=new Intent(AddressVerficationFormActivity.this,LoginActivity.class);
                               startActivity(intent);
                               finish();
                            } else {}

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
        RequestQueue requestQueue = Volley.newRequestQueue(AddressVerficationFormActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));*/

    }

    /*//QRCODE
    public Bitmap CreateImage(JSONArray message, String type) throws WriterException {

        BitMatrix bitMatrix = null;
        // BitMatrix bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.QR_CODE, size, size);
        switch (type)
        {
            case "QR Code": bitMatrix = new MultiFormatWriter().encode(String.valueOf(message), BarcodeFormat.QR_CODE, size, size);break;

        }
        int width = bitMatrix.getWidth();
        int height = bitMatrix.getHeight();
        int [] pixels = new int [width * height];
        for (int i = 0 ; i < height ; i++)
        {
            for (int j = 0 ; j < width ; j++)
            {
                if (bitMatrix.get(j, i))
                {
                    pixels[i * width + j] = 0xff000000;
                }
                else
                {
                    pixels[i * width + j] = 0xffffffff;
                }
            }
        }
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
        return bitmap;
    }*/

    public void onClickApp(Bitmap bitmap) {


        Bitmap icon = bitmap;
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("image/jpeg");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        icon.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
        File f = new File(Environment.getExternalStorageDirectory() + File.separator + "temporary_file.jpg");
        try {
            f.createNewFile();
            FileOutputStream fo = new FileOutputStream(f);
            fo.write(bytes.toByteArray());
        } catch (IOException e) {
            e.printStackTrace();
        }
        share.putExtra(Intent.EXTRA_STREAM, Uri.parse("file:///sdcard/temporary_file.jpg"));
        startActivity(Intent.createChooser(share, "Share Image"));
    }

    private void qrCodeAlert(final Bitmap bitmap) {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(AddressVerficationFormActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.dialog_qrcode, null);
        dialogBuilder.setView(dialogView);
        ImageView imgQR=(ImageView)dialogView.findViewById(R.id.imgQR);
        imgQR.setImageBitmap(bitmap);
        Button btnShare=(Button)dialogView.findViewById(R.id.btnShare);
        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onClickApp(bitmap);
            }
        });

        Button btnClose=(Button)dialogView.findViewById(R.id.btnClose);
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(AddressVerficationFormActivity.this,CandidateDashboardActivity.class);
                startActivity(intent);
                finish();
            }
        });



        alertDialog2 = dialogBuilder.create();
        alertDialog2.setCancelable(false);
        Window window = alertDialog2.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alertDialog2.show();
    }

    private void getAPIKey() {
        String surl = "https://cloud.geniusconsultant.com/GeniusESS/API/Utility/GetLocationKey";
        Log.d("residancelist", surl);
        llLoader.setVisibility(View.VISIBLE);
        Log.d("clint", "1");

        StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("responseLogin", response);
                        llLoader.setVisibility(View.VISIBLE);


                        try {
                            JSONObject job1 = new JSONObject(response);
                            Log.e("response12", "@@@@@@" + job1);
                            String responseText = job1.optString("responseText");
                            getaddressFromAPI(responseText);



                        } catch (JSONException e) {
                            e.printStackTrace();
                            //Toast.makeText(SalaryActivity.this, "Volly Error", Toast.LENGTH_LONG).show();
                        }

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                llLoader.setVisibility(View.GONE);
                shoeDialog();

                // Toast.makeText(SalaryActivity.this, "volly 2" + error.toString(), Toast.LENGTH_LONG).show();
                Log.e("ert", error.toString());

            }
        }) {

        };
        RequestQueue requestQueue = Volley.newRequestQueue(AddressVerficationFormActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

    }
    private void  getaddressFromAPI(String apiKey) {
        String testUrl="https://maps.googleapis.com/maps/api/geocode/json?latlng=13.08,80.25&key=AIzaSyDCGq6ATOPRUtO9Wxs2ProsuPUiQFMwsho";
        String surl = "https://maps.googleapis.com/maps/api/geocode/json?latlng="+latitude+","+longitude+"&key="+apiKey;
        Log.d("residancelist", surl);
        llLoader.setVisibility(View.VISIBLE);
        Log.d("clint", "1");

        StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("responseLogin", response);
                        llLoader.setVisibility(View.GONE);

                        try {
                            JSONObject job1 = new JSONObject(response);
                            Log.e("response12", "@@@@@@" + job1);
                            String status = job1.optString("status");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (status.equalsIgnoreCase("OK")) {
                                JSONArray results=job1.optJSONArray("results");
                                for (int i=0;i<results.length();i++){
                                    JSONObject object=results.optJSONObject(i);
                                    String formatted_address=object.optString("formatted_address");
                                    JSONArray types=object.optJSONArray("types");
                                    for (int j=0;j<types.length();j++){
                                        if (types.get(j).equals("route")||types.get(j).equals("street_address")){
                                            cuuaddress=formatted_address;
                                            etAddress.setText(formatted_address);
                                            etVerFierAddress.setText(formatted_address);
                                        }
                                    }
                                }
                            } else {
                                 shoeDialog();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            //Toast.makeText(SalaryActivity.this, "Volly Error", Toast.LENGTH_LONG).show();
                        }

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                llLoader.setVisibility(View.GONE);
                shoeDialog();
                // Toast.makeText(SalaryActivity.this, "volly 2" + error.toString(), Toast.LENGTH_LONG).show();
                Log.e("ert", error.toString());

            }
        }) {

        };
        RequestQueue requestQueue = Volley.newRequestQueue(AddressVerficationFormActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

    }

    private void shoeDialog() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(AddressVerficationFormActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.credential_dialog, null);
        dialogBuilder.setView(dialogView);
        TextView tvResponse = (TextView) dialogView.findViewById(R.id.tvResponse);
        tvResponse.setText("Sorry we are unable to find your location");
        Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alertDialog.dismiss();
                Intent intent=new Intent(AddressVerficationFormActivity.this,ResidentialFeedbaxkActivity.class);
                startActivity(intent);
                finish();
            }
        });
        alertDialog = dialogBuilder.create();
        alertDialog.setCancelable(true);
        Window window = alertDialog.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alertDialog.show();
    }

    private void showqcDialog() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(AddressVerficationFormActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.credential_dialog, null);
        dialogBuilder.setView(dialogView);
        TextView tvResponse = (TextView) dialogView.findViewById(R.id.tvResponse);
        tvResponse.setText("Thank you for Your Feedback.Your QC has been done.");
        Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                qcDialog.dismiss();
                Intent intent=new Intent(AddressVerficationFormActivity.this,LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
        qcDialog = dialogBuilder.create();
        qcDialog.setCancelable(false);
        Window window = qcDialog.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        qcDialog.show();
    }
}

