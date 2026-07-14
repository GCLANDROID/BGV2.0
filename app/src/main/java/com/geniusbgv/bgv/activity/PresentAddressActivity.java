package com.geniusbgv.bgv.activity;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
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

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
//import com.developers.imagezipper.ImageZipper;
import com.geniusbgv.bgv.ImageZipper.ImageZipper;
import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.signatureview.SignatureView;
import com.geniusbgv.bgv.utility.AppData;
import com.geniusbgv.bgv.utility.GPSTracker;
import com.geniusbgv.bgv.utility.PrefManager;
import com.geniusbgv.bgv.utility.RegistrationService;
import com.geniusbgv.bgv.utility.UploadObject;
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
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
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

public class PresentAddressActivity extends AppCompatActivity {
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
    ImageView imgCamera;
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
    ArrayList<String> clorList = new ArrayList<>();
    Spinner spStatus;
    String status = "";
    EditText etComment;
    String docId, serverReportStatus;
    LinearLayout llComment, llStatus;
    String operation = "0";

    Spinner spAddressType;
    ArrayList<String> addressType = new ArrayList<>();
    String addresstype = "";
    LinearLayout llAddressType;
    TextView tvAddress;

    String addresst;
    String canname,canID,verficationoption;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_present_address);
        initialize();

        onClick();
    }


    private void initialize() {
        prefManager = new PrefManager(getApplicationContext());

        imgHome = (ImageView) findViewById(R.id.imgHome);
        imgBack = (ImageView) findViewById(R.id.imgBack);
        //  passValue = getIntent().getStringExtra("both");
        llSubmit = (LinearLayout) findViewById(R.id.llSubmit);
        etName = (EditText) findViewById(R.id.etName);

        // 1 second, in milliseconds
        etAddress = (EditText) findViewById(R.id.etAddress);


        etForm = (EditText) findViewById(R.id.etForm);
        etTo = (EditText) findViewById(R.id.etTo);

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
        llComment = (LinearLayout) findViewById(R.id.llComment);
        llStatus = (LinearLayout) findViewById(R.id.llStatus);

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


        progressDialog = new ProgressDialog(PresentAddressActivity.this);
        progressDialog.setCancelable(false);
        progressDialog.setMessage("Loading...");

        etRealtion = (EditText) findViewById(R.id.etRealtion);
        etPoliceStation = (EditText) findViewById(R.id.etPoliceStation);
        etConctNo = (EditText) findViewById(R.id.etConctNo);
        etVerfierName = (EditText) findViewById(R.id.etVerfierName);
        etVerFierAddress = (EditText) findViewById(R.id.etVerFierAddress);

        etVerFierCont = (EditText) findViewById(R.id.etVerFierCont);
        imgPic = (ImageView) findViewById(R.id.imgPic);
        imgCamera = (ImageView) findViewById(R.id.imgCamera);

        btnClick = (Button) findViewById(R.id.btnClick);

        y = Calendar.getInstance().get(Calendar.YEAR);
        toYear = y;
        String year = String.valueOf(y);
        etTo.setText(year);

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

        cuuaddress = getIntent().getStringExtra("cuuaddress");
        etAddress.setText(cuuaddress);
        etVerFierAddress.setText(cuuaddress);
        imgSign = (ImageView) findViewById(R.id.imgSign);

        String next = "<font color='#EE0000'>*</font>";

        TextView tvCanName = (TextView) findViewById(R.id.tvCanName);
        String canName = "Candidate Name:";
        tvCanName.setText(Html.fromHtml(canName + next));

        TextView tvFullAddress = (TextView) findViewById(R.id.tvFullAddress);
        String fullAddress = "Full Address:";
        tvFullAddress.setText(Html.fromHtml(fullAddress + next));

        TextView tvPeriod = (TextView) findViewById(R.id.tvPeriod);
        String periodOfStay = "Period Of Stay:";
        tvPeriod.setText(Html.fromHtml(periodOfStay + next));

        TextView tvResidence = (TextView) findViewById(R.id.tvResidence);
        String residance = "Type of Residence:";
        tvResidence.setText(Html.fromHtml(residance + next));

        TextView tvPolice = (TextView) findViewById(R.id.tvPolice);
        String police = "Police Station:";
        tvPolice.setText(Html.fromHtml(police + next));

        TextView tvContact = (TextView) findViewById(R.id.tvContact);
        String contact = "Candidate Contact No:";
        tvContact.setText(Html.fromHtml(contact + next));

        TextView tvVeriFierName = (TextView) findViewById(R.id.tvVeriFierName);
        String verifierName = "Verifier Name:";
        tvVeriFierName.setText(Html.fromHtml(verifierName + next));

        TextView tvVerifierAddr = (TextView) findViewById(R.id.tvVerifierAddr);
        String verAddr = "Verifier Address:";
        tvVerifierAddr.setText(Html.fromHtml(verAddr + next));

        TextView tvVerContact = (TextView) findViewById(R.id.tvVerContact);
        String verContact = "Verifier Contact Number:";
        tvVerContact.setText(Html.fromHtml(verContact + next));


        TextView tvRealation = (TextView) findViewById(R.id.tvRealation);
        String realation = "Relationship with Candidate:";
        tvRealation.setText(Html.fromHtml(realation + next));

        TextView tvReportStatus = (TextView) findViewById(R.id.tvReportStatus);
        String reportstatus = "Report Status:";
        tvReportStatus.setText(Html.fromHtml(reportstatus + next));


        llForm = (LinearLayout) findViewById(R.id.llForm);
        llTo = (LinearLayout) findViewById(R.id.llTo);

        tvForm = (TextView) findViewById(R.id.tvFrom);
        tvTo = (TextView) findViewById(R.id.tvTo);

        Date c = Calendar.getInstance().getTime();
        System.out.println("Current time => " + c);

        SimpleDateFormat df = new SimpleDateFormat("dd-MMM-yyyy");
        period_to = df.format(c);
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
        ;
        ResidanceFeedbackId = prefManager.getFeedBackId();


        llAddressType = (LinearLayout) findViewById(R.id.llAddressType);

        spAddressType = (Spinner) findViewById(R.id.spAddressType);
        addressType.add("Permanent Address");


        ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(PresentAddressActivity.this, android.R.layout.simple_spinner_item, addressType);
        dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spAddressType.setAdapter(dataAdapter);

        tvAddress = (TextView) findViewById(R.id.tvAddress);

        canname = getIntent().getStringExtra("canname");
        canID=getIntent().getStringExtra("canID");
        etName.setText(canname);
        etName.setEnabled(true);
        llAddressType.setVisibility(View.VISIBLE);
        tvAddress.setText("Verify Your Address");

        llStatus.setVisibility(View.GONE);
        llComment.setVisibility(View.GONE);


    }


    private void onClick() {
        spAddressType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                addresstype = addressType.get(position);

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        spStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    status = clorList.get(position);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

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
            public void onClick(View view) {
                if (prefManager.getUserRole().equals("candidate")) {
                    Intent intent = new Intent(PresentAddressActivity.this, CandidateDashboardActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Intent intent = new Intent(PresentAddressActivity.this, UserDashBoardActivity.class);
                    startActivity(intent);
                    finish();
                }
            }
        });

        etForm.addTextChangedListener(new TextWatcher() {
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
                        Toast.makeText(PresentAddressActivity.this, "Period of Period of Stay_From can not be greater than Current Year", Toast.LENGTH_LONG).show();

                    }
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
                if (prefManager.getUserRole().equals("candidate")) {
                    etVerfierName.setText(etName.getText().toString());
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
                if (prefManager.getUserRole().equals("candidate")) {
                    etVerFierCont.setText(etConctNo.getText().toString());
                }

            }
        });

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


        etTo.addTextChangedListener(new TextWatcher() {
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
                        Toast.makeText(PresentAddressActivity.this, "Period of Stay_To can not be greater than current year", Toast.LENGTH_LONG).show();
                    }

                    if (formYear > toYear) {
                        etForm.setText("");
                        Toast.makeText(PresentAddressActivity.this, "Period of Period of Stay_From can not be greater than Period of Period of Stay_To", Toast.LENGTH_LONG).show();

                    }
                }

            }
        });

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
                    etVerFierAddress.setText(etAddress.getText().toString());
                }

            }
        });
        spStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    status = clorList.get(position);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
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

        llVoter.setOnClickListener(new View.OnClickListener() {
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
                    if (prefManager.getUserRole().equals("candidate")) {
                        llDocPic.setVisibility(View.GONE);
                    } else {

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
                    if (prefManager.getUserRole().equals("candidate")) {
                        llDocPic.setVisibility(View.GONE);
                    } else {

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
                    if (prefManager.getUserRole().equals("candidate")) {
                        llDocPic.setVisibility(View.GONE);
                    } else {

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
                    if (prefManager.getUserRole().equals("candidate")) {
                        llDocPic.setVisibility(View.GONE);
                    } else {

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
                    if (prefManager.getUserRole().equals("candidate")) {
                        llDocPic.setVisibility(View.GONE);
                    } else {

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
                    if (prefManager.getUserRole().equals("candidate")) {
                        llDocPic.setVisibility(View.GONE);
                    } else {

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

        imgCamera.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cameraIntent();
            }
        });

        btnClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                signatureAlert();
            }
        });
    }


    private void formWithoutImage() {
        String canId;
        Log.d("apihit", "Blank");
        Log.d("print", operation);
        if (prefManager.getUserRole().equals("candidate")) {
            canId = prefManager.getCandidateId();
            addresst = addresstype;
        } else {
            canId = prefManager.getCandCandId();
            addresst = "Present Address";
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
        fileUpload = uploadService.residenceFeedBackWithoutImage(canId, canCont, realtionShip, periodFrom, periodTo, address, policeStation, verifierName, verifierAddress, verifierCont, docType, prefManager.getUserId(), residencyType, "4", prefManager.getFeedBackId(), IDProofType_file_name, verifiersignaturefile_name, address, status, etComment.getText().toString(), operation);

        fileUpload.enqueue(new Callback<UploadObject>() {
            @Override
            public void onResponse(Call<UploadObject> call, retrofit2.Response<UploadObject> response) {
                progressDialog.dismiss();
                UploadObject up = response.body();
                if (up.getResponseCode() == 0) {


                    Intent intent = new Intent(PresentAddressActivity.this, PresentPicActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);

                    String reponsedata = up.getResponseData();
                    String[] separated = reponsedata.split(",");
                    if (separated.length > 1) {
                        String feedbackId = separated[0];
                        String autoInID = separated[1];
                        prefManager.savePermamnentautoIncId(autoInID);
                    } else {

                    }


                } else {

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
                            compressedImageFile = new ImageZipper(PresentAddressActivity.this).compressToFile(file);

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
        Log.d("apihit", "Document");
        Log.d("print", operation);
        String canId = prefManager.getCandCandId();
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
        Call<UploadObject> fileUpload = uploadService.residenceFeedBackDocImage(fileToUpload, canId, canCont, realtionShip, periodFrom, periodTo, address, policeStation, verifierName, verifierAddress, verifierCont, docType, prefManager.getUserId(), residencyType, "1", prefManager.getFeedBackId(), IDProofType_file_name, verifiersignaturefile_name, "Present Address", status, etComment.getText().toString(), operation);

        fileUpload.enqueue(new Callback<UploadObject>() {
            @Override
            public void onResponse(Call<UploadObject> call, retrofit2.Response<UploadObject> response) {
                progressDialog.dismiss();
                UploadObject up = response.body();
                if (up.getResponseCode() == 0) {


                    Intent intent = new Intent(PresentAddressActivity.this, PresentPicActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);

                    String reponsedata = up.getResponseData();
                    String[] separated = reponsedata.split(",");
                    if (separated.length > 1) {
                        String feedbackId = separated[0];
                        String autoInID = separated[1];
                        prefManager.savePermamnentautoIncId(autoInID);
                    } else {

                    }

                    deleteOneImage();
                    ;

                } else {
                    Toast.makeText(PresentAddressActivity.this, "Problem", Toast.LENGTH_LONG).show();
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
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(PresentAddressActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) PresentAddressActivity.this.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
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
                btnClick.setVisibility(View.GONE);
                imgSign.setVisibility(View.VISIBLE);
                llShow.setVisibility(View.VISIBLE);
                imgSign.setImageBitmap(bitmap);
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
        String canId;
        Log.d("apihit", "Sign");
        Log.d("print", operation);

            canId = canID;
            addresst = addresstype;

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
        layout_to_image = new Layout_to_Image(PresentAddressActivity.this, imgSign);
        bitmap = layout_to_image.convert_layout();
        Uri tempUri = getImageUri(getApplicationContext(), bitmap);
        File finalFile = new File(getRealPathFromURI(tempUri));

        RequestBody mFile1 = RequestBody.create(MediaType.parse(".jpg"), finalFile);
        MultipartBody.Part fileToUpload1 = MultipartBody.Part.createFormData("file", finalFile.getName(), mFile1);
        progressDialog.show();
        Call<UploadObject> fileUpload = uploadService.residenceFeedBackDocImage(fileToUpload1, canId, canCont, realtionShip, periodFrom, periodTo, address, policeStation, verifierName, verifierAddress, verifierCont, docType, prefManager.getUserId(), residencyType, "2", prefManager.getFeedBackId(), IDProofType_file_name, verifiersignaturefile_name, addresst, status, etComment.getText().toString(), operation);

        fileUpload.enqueue(new Callback<UploadObject>() {
            @Override
            public void onResponse(Call<UploadObject> call, retrofit2.Response<UploadObject> response) {
                progressDialog.dismiss();
                UploadObject up = response.body();
                if (up.getResponseCode() == 0) {


                    Intent intent = new Intent(PresentAddressActivity.this, PresentPicActivity.class);
                    intent.putExtra("canID",canID);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);

                    String reponsedata = up.getResponseData();
                    String[] separated = reponsedata.split(",");
                    if (separated.length > 1) {
                        String feedbackId = separated[0];
                        String autoInID = separated[1];
                        prefManager.savePermamnentautoIncId(autoInID);
                    } else {

                    }


                    deletesignImage();


                } else {
                    Toast.makeText(PresentAddressActivity.this, "Problem", Toast.LENGTH_LONG).show();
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

    private void formBothImage() {
        String canId;
        Log.d("apihit", "Both");
        Log.d("print", operation);
        if (prefManager.getUserRole().equals("candidate")) {
            canId = prefManager.getCandidateId();
        } else {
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

        RequestBody mFile1 = RequestBody.create(MediaType.parse(".jpg"), f);
        MultipartBody.Part fileToUpload1 = MultipartBody.Part.createFormData("file", f.getName(), mFile1);
        progressDialog.show();
        Call<UploadObject> fileUpload = uploadService.residenceFeedBackBothImage(fileToUpload, fileToUpload1, canId, canCont, realtionShip, periodFrom, periodTo, address, policeStation, verifierName, verifierAddress, verifierCont, docType, prefManager.getUserId(), residencyType, "3", prefManager.getFeedBackId(), "", "", "Present Address", status, etComment.getText().toString(), operation);

        fileUpload.enqueue(new Callback<UploadObject>() {
            @Override
            public void onResponse(Call<UploadObject> call, retrofit2.Response<UploadObject> response) {
                progressDialog.dismiss();
                UploadObject up = response.body();
                if (up.getResponseCode() == 0) {

                    Intent intent = new Intent(PresentAddressActivity.this, PresentPicActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);


                    String reponsedata = up.getResponseData();
                    String[] separated = reponsedata.split(",");
                    if (separated.length > 1) {
                        String feedbackId = separated[0];
                        String autoInID = separated[1];
                        prefManager.savePermamnentautoIncId(autoInID);
                    } else {

                    }

                    deleteOneImage();
                    deletesignImage();


                } else {
                    Toast.makeText(PresentAddressActivity.this, "Problem", Toast.LENGTH_LONG).show();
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
        if (signflag == 1) {


            formSignImage();
        } else {
            Toast.makeText(PresentAddressActivity.this, "Verifiers Signature is Required", Toast.LENGTH_LONG).show();
        }

    }


    private String getCompleteAddressString(double LATITUDE, double LONGITUDE) {
        String strAdd = "";
        Geocoder geocoder = new Geocoder(PresentAddressActivity.this, Locale.getDefault());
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
        final DatePickerDialog dialog = new DatePickerDialog(PresentAddressActivity.this, android.R.style.Theme_Holo_Dialog, new DatePickerDialog.OnDateSetListener() {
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
                    monthname = "March";
                } else if (month == 4) {
                    monthname = "April";
                } else if (month == 5) {
                    monthname = "May";
                } else if (month == 6) {
                    monthname = "June";
                } else if (month == 7) {
                    monthname = "July";
                } else if (month == 8) {
                    monthname = "August";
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
        final DatePickerDialog dialog = new DatePickerDialog(PresentAddressActivity.this, android.R.style.Theme_Holo_Dialog, new DatePickerDialog.OnDateSetListener() {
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
                    monthname1 = "March";
                } else if (month == 4) {
                    monthname1 = "April";
                } else if (month == 5) {
                    monthname1 = "May";
                } else if (month == 6) {
                    monthname1 = "June";
                } else if (month == 7) {
                    monthname1 = "July";
                } else if (month == 8) {
                    monthname1 = "August";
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
        String localurl = AppData.localUrl + "ManageResidentialFeedBackGet?candidateId=" + prefManager.getCandCandId() + "&address_type=Present%20Address";

        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ManageResidentialFeedBackGet?candidateId=" + prefManager.getCandCandId() + "&address_type=Present%20Address";
        Log.d("residancelist", surl);
        final ProgressDialog progressBar = new ProgressDialog(PresentAddressActivity.this);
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
                                operation = "1";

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

                                    docId = obj.optString("doc_id");
                                    serverReportStatus = obj.optString("reportStatus");


                                    ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
                                    byte[] imageBytes1 = baos1.toByteArray();
                                    imageBytes1 = Base64.decode(verifiersignaturefile, Base64.DEFAULT);
                                    Bitmap decodedImage1 = BitmapFactory.decodeByteArray(imageBytes1, 0, imageBytes1.length);
                                    imgSign.setImageBitmap(decodedImage1);
                                    ResidanceFeedbackId = obj.optString("ResidanceFeedbackId");
                                    String comments = obj.optString("comments");
                                    etComment.setText(comments);


                                    //spinner set
                                    ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(PresentAddressActivity.this, android.R.layout.simple_spinner_item, clorList);
                                    dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                                    spStatus.setAdapter(dataAdapter);
                                    int index = dataAdapter.getPosition(serverReportStatus);
                                    Log.d("indexr", String.valueOf(index));
                                    spStatus.setSelection(index);


                                }


                            } else {
                                ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(PresentAddressActivity.this, android.R.layout.simple_spinner_item, clorList);
                                dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                                spStatus.setAdapter(dataAdapter);

                                etAddress.setText(cuuaddress);
                                etVerFierAddress.setText(cuuaddress);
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
                                operation = "0";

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
        RequestQueue requestQueue = Volley.newRequestQueue(PresentAddressActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                MY_SOCKET_TIMEOUT_MS,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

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
            if(fo!=null){
                fo.write(bytes.toByteArray());
                MediaScannerConnection.scanFile(PresentAddressActivity.this,
                        new String[]{f.getPath()},
                        new String[]{"image/jpeg"}, null);
                fo.close();
                Log.d("TAG", "File Saved::--->" + f.getAbsolutePath());

            }
            return f.getAbsolutePath();
        } catch (IOException e1) {
            e1.printStackTrace();
        }
        return "";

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

    private void showInternetAlert() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(PresentAddressActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) PresentAddressActivity.this.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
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
                callBroadCast();
            } else {
                Log.e("printtt", "file not Deleted :" + file_dj_path);
            }
        }


    }

    public void callBroadCast() {
        if (Build.VERSION.SDK_INT >= 14) {
            Log.e("-->", " >= 14");
            MediaScannerConnection.scanFile(PresentAddressActivity.this, new String[]{Environment.getExternalStorageDirectory().toString()}, null, new MediaScannerConnection.OnScanCompletedListener() {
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


    private void canOrNot() {
        if (prefManager.getUserRole().equals("candidate")) {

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
                                                        if (etName.getText().toString().length() > 0) {


                                                            apihit();
                                                        } else {
                                                            Toast.makeText(getApplicationContext(), "Please enter name", Toast.LENGTH_LONG).show();
                                                        }
                                                    } else {
                                                        Toast.makeText(PresentAddressActivity.this, "Please enter Proper Period of Stay_From", Toast.LENGTH_LONG).show();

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
                            Toast.makeText(PresentAddressActivity.this, "Please set Residence Type", Toast.LENGTH_LONG).show();
                        }


                    } else {
                        Toast.makeText(PresentAddressActivity.this, "Please set Period of stay_form", Toast.LENGTH_LONG).show();
                    }

                } else {
                    Toast.makeText(PresentAddressActivity.this, "Please set Period of stay_to", Toast.LENGTH_LONG).show();

                }

            } else {
                etAddress.setError("Please enter address");
                etAddress.requestFocus();
            }

        } else {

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


                                                            apihit();
                                                        } else {
                                                            Toast.makeText(getApplicationContext(), "Please select report status", Toast.LENGTH_LONG).show();
                                                        }
                                                    } else {
                                                        Toast.makeText(PresentAddressActivity.this, "Please enter Proper Period of Stay_From", Toast.LENGTH_LONG).show();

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
                            Toast.makeText(PresentAddressActivity.this, "Please set Residence Type", Toast.LENGTH_LONG).show();
                        }


                    } else {
                        Toast.makeText(PresentAddressActivity.this, "Please set Period of stay_form", Toast.LENGTH_LONG).show();
                    }

                } else {
                    Toast.makeText(PresentAddressActivity.this, "Please set Period of stay_to", Toast.LENGTH_LONG).show();

                }

            } else {
                etAddress.setError("Please enter address");
                etAddress.requestFocus();
            }

        }
    }
}
