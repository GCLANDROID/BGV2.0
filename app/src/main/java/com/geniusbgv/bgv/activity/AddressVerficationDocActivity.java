package com.geniusbgv.bgv.activity;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.res.Resources;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.hardware.Camera;
import android.location.Address;
import android.location.Geocoder;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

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
import com.geniusbgv.bgv.CropImage.CropImage;
import com.geniusbgv.bgv.CropImage.CropImageResultCode;
import com.geniusbgv.bgv.CropImage.CropImageView;
import com.geniusbgv.bgv.ImageZipper.ImageZipper;
import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.activity.AndroidXCamera.AndroidXCameraActivity;
import com.geniusbgv.bgv.activity.cifform.FamilyMemberDetailsActivity;
import com.geniusbgv.bgv.utility.Api;
import com.geniusbgv.bgv.utility.AppData;
import com.geniusbgv.bgv.utility.FileUtils;
import com.geniusbgv.bgv.utility.GPSTracker;
import com.geniusbgv.bgv.utility.ImageUtils;
import com.geniusbgv.bgv.utility.PrefManager;
import com.geniusbgv.bgv.utility.RegistrationService;
import com.geniusbgv.bgv.utility.UploadObject;
import com.squareup.picasso.Picasso;
import com.vipul.hp_hp.library.Layout_to_Image;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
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

public class AddressVerficationDocActivity extends AppCompatActivity implements SurfaceHolder.Callback {
    private static final String TAG = "Address_Doc";
    ImageView imgCamera1, imgCamera2, imgCamer3, imgCamera4, imgCamera5;
    private Uri imageUri, img1URI, img2URI, img3URI, img4URI;
    private static final int CAMERA_REQUEST = 1;
    private static final int CAMERA_REQUEST1 = 2;
    private static final int CAMERA_REQUEST3 = 4;
    private static final int CAMERA_REQUEST4 = 5;

    private static final int DEFAULT_CAMERA_REQUEST = 101;
    private static final int DEFAULT_CAMERA_REQUEST1 = 102;
    private static final int DEFAULT_CAMERA_REQUEST3 = 103;
    private static final int DEFAULT_CAMERA_REQUEST4 = 104;
    private static final int DEFAULT_CAMERA_REQUEST5 = 105;
    File file, compressedImageFile, oneimageFile;
    File twoImageFile, comTwoImageFile;
    File threeImageFile, comThreeImageFile;
    File fourImageFile, comFourImageFile;
    File fiveImageFile, comFiveImageFile;

    private String encodedImage;
    LinearLayout llImg2, llImg3, llImg5,llImg4,llImg1;
    ImageView imgback, imgHome;
    LinearLayout llSubmit;
    String imageurl = "";
    ImageView imgPic1, imgPic2, imgPic3, imgPic4, imgPic5;
    SurfaceView CameraView, TransparentView;
    SurfaceHolder holder, holderTransparent;
    private float RectLeft, RectTop, RectRight, RectBottom;

    int deviceHeight, deviceWidth;
    private static final String LOCALSERVERPATH = AppData.localUrl;
    private static final String SERVER_PATH = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/";
    private RegistrationService uploadService;
    ProgressDialog progressDialog;

    Camera camera;
    EditText etName1, etName2, etName3, etName4, etName5;
    PrefManager prefManager;
    String imgeCount = "0";
    String createId;
    GPSTracker gps;
    String currentLat, currentLong;
    String comments;
    int imageFlag = 0;
    AlertDialog alerDialog1, alertDialog2;
    String Currentaddress;
    FrameLayout fl1, fl2, fl3, fl4, fl5;
    TextView tvA1, tvA2, tvLat1, tvLong1, tvLat2, tvLong2, tvA3, tvLat3, tvLong3, tvA4, tvLat4, tvLong4, tvA5, tvLat5, tvLong5;
    int MY_SOCKET_TIMEOUT_MS = 40000;
    String img_1 = "";
    double latitude, longitude;
    String address = "";
    String img_1_name = "";
    String img_2_name = "";
    String img_3_name = "";
    String img_4_name = "";
    String img_5_name = "";
    String img1_file_name = "";
    String img2_file_name = "";
    String img3_file_name = "";
    String img4_file_name = "";
    String img5_file_name = "";
    String twoImageurl = "";
    String threeImageurl = "";
    String fourImageurl = "";
    String fiveImageurl = "";
    AlertDialog alert1;
    String date;
    TextView tvTime5, tvTime4, tvTime3, tvTime2, tvTime1;
    LinearLayout llI1, llI2, llI3, llI4, llI5;
    LinearLayout llT1, llT2, llT3, llT4, llT5;
    String autoIncID;
    String docId, serverReportStatus;
    String p_address = "N";
    String operation = "0";
    TextView tvImage1, tvImage2, tvImage3;
    int image1 = 0;
    int image2 = 0;
    int image3 = 0;
    private int size = 660;
    private int size_width = 660;
    private int size_height = 264;
    private String time;
    private Bitmap myBitmap;
    JSONObject jsonObject = new JSONObject();
    String canName, candID;
    private static final int GALLERY_REQUEST = 500;
    private static final int GALLERY_REQUEST_2 = 600;
    private Uri uri;
    File finalefile3;
    String addharImage="0";
    ImageView imgDelete4,imgDelete3,imgDelete2,imgDelete1;
    int selfieImage=0,houseImage=0,idProofImage=0;
    Button btnAadhar,btnAddressproof,btnHouse,btnSelfie;
    String imageLink,docName;
    String selfieId,houseId,addressproofId,AadharId;
    String autoIncid;
    AlertDialog alertDialog,selfieAlert,houseAlert,addressproofAlert,aadharAlert;
    File houseFile,selfieFile,idproofFile,aadhaarFile;
    File compressHouseFile,compressSelfieFile,compressIdProofFile,compressAadharFile;
    TextView tvEdit;
    String edit;
    Uri myPhotoUri = null;
    int addressTypeID;
    public static final int LONG_IMAGE_RESULT_CODE = 1234;
    public static final int LONG_IMAGE_RESULT_CODE1 = 1000;
    public static final int LONG_IMAGE_RESULT_CODE2 = 1202;
    public static final int LONG_IMAGE_RESULT_CODE_4 = 1500;
    FrameLayout flSelfiesImage,flHomeImage,flDocumentImage,flAdditionalImage;
    LinearLayout llSelfiesImgSelected,llHomeImage,llDocumentImage,llAdditionalDoc;
    LinearLayout llIndicatorSelfie,llIndicatorHome,llIndicatorDoc,llIndicatorSupportingDoc,llUploadedFileSection;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(R.layout.activity_address_verification);

        initialize();
        onClick();
    }

    private void initialize() {
        Log.e(TAG, "initialize: called");
        prefManager = new PrefManager(AddressVerficationDocActivity.this);
        addressTypeID=getIntent().getIntExtra("addressTypeID",0);
        //tvEdit=(TextView)findViewById(R.id.tvEdit);

        edit=getIntent().getStringExtra("edit");
        /*if (edit.equalsIgnoreCase("1")){
            tvEdit.setVisibility(View.VISIBLE);
        }else {
            tvEdit.setVisibility(View.GONE);
        }*/

        getDoc();

        canName = "ok";
        candID = "ok";
        imgCamera1 = (ImageView) findViewById(R.id.imgCamera1);
        imgPic1 = (ImageView) findViewById(R.id.imgPic1);

        imgDelete4=(ImageView)findViewById(R.id.imgDelete4);
        imgDelete3=(ImageView)findViewById(R.id.imgDelete3);
        imgDelete2=(ImageView)findViewById(R.id.imgDelete2);
        imgDelete1=(ImageView)findViewById(R.id.imgDelete1);

        tvImage1 = (TextView) findViewById(R.id.tvImage1);
        tvImage2 = (TextView) findViewById(R.id.tvImage2);
        tvImage3 = (TextView) findViewById(R.id.tvImage3);


        imgCamera2 = (ImageView) findViewById(R.id.imgCamera2);
        imgPic2 = (ImageView) findViewById(R.id.imgPic2);

        imgCamer3 = (ImageView) findViewById(R.id.imgCamer3);
        imgPic3 = (ImageView) findViewById(R.id.imgPic3);

        imgCamera4 = (ImageView) findViewById(R.id.imgCamera4);
        imgPic4 = (ImageView) findViewById(R.id.imgPic4);

        //imgCamera5 = (ImageView) findViewById(R.id.imgCamera5);
        imgPic5 = (ImageView) findViewById(R.id.imgPic5);
        /*llImg1=(LinearLayout) findViewById(R.id.llImg1);
        llImg2 = (LinearLayout) findViewById(R.id.llImg2);
        llImg3 = (LinearLayout) findViewById(R.id.llImg3);
        llImg5 = (LinearLayout) findViewById(R.id.llImg5);
        llImg4=(LinearLayout)findViewById(R.id.llImg4);*/
        llSubmit = (LinearLayout) findViewById(R.id.llSubmit);

        imgback = (ImageView) findViewById(R.id.imgBack);
        imgHome = (ImageView) findViewById(R.id.imgHome);

        /*CameraView = (SurfaceView) findViewById(R.id.CameraView);
        holder = CameraView.getHolder();*/

        //holder.addCallback((SurfaceHolder.Callback) this);

        //TransparentView = (SurfaceView) findViewById(R.id.TransparentView);


        //holderTransparent = TransparentView.getHolder();


        //holderTransparent.addCallback((SurfaceHolder.Callback) this);

        //holderTransparent.setFormat(PixelFormat.TRANSLUCENT);

        //TransparentView.setZOrderMediaOverlay(true);


        //holder.setType(SurfaceHolder.SURFACE_TYPE_PUSH_BUFFERS);

        //CameraView.setSecure(true);
        //deviceWidth = getScreenWidth();

        //deviceHeight = getScreenHeight();

        etName1 = (EditText) findViewById(R.id.etName1);
        etName2 = (EditText) findViewById(R.id.etName2);
        etName3 = (EditText) findViewById(R.id.etName3);
        etName4 = (EditText) findViewById(R.id.etName4);
        etName5 = (EditText) findViewById(R.id.etName5);
        flSelfiesImage = findViewById(R.id.flSelfiesImage);
        flHomeImage = findViewById(R.id.flHomeImage);
        flDocumentImage = findViewById(R.id.flDocumentImage);
        flAdditionalImage = findViewById(R.id.flAdditionalImage);
        llSelfiesImgSelected = findViewById(R.id.llSelfiesImgSelected);
        llHomeImage = findViewById(R.id.llHomeImage);
        llDocumentImage = findViewById(R.id.llDocumentImage);
        llAdditionalDoc = findViewById(R.id.llAdditionalDoc);
        llIndicatorSelfie = findViewById(R.id.llIndicatorSelfie);
        llIndicatorHome = findViewById(R.id.llIndicatorHome);
        llIndicatorDoc = findViewById(R.id.llIndicatorDoc);
        llIndicatorSupportingDoc = findViewById(R.id.llIndicatorSupportingDoc);
        llUploadedFileSection = findViewById(R.id.llUploadedFileSection);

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


        progressDialog = new ProgressDialog(AddressVerficationDocActivity.this);
        progressDialog.setCancelable(false);
        progressDialog.setMessage("Loading...");
        createId = prefManager.getUserId();
        gps = new GPSTracker(getApplicationContext());

// check if GPS enabled
        if (prefManager.getUserRole().equals("candidate")) {

        } else {
            getResidanceList();
        }

        fl1 = (FrameLayout) findViewById(R.id.fl1);
        tvA1 = (TextView) findViewById(R.id.tvA1);


        fl2 = (FrameLayout) findViewById(R.id.fl2);
        tvA2 = (TextView) findViewById(R.id.tvA2);


        fl3 = (FrameLayout) findViewById(R.id.fl3);
        flSelfiesImage = (FrameLayout) findViewById(R.id.flSelfiesImage);
        tvA3 = (TextView) findViewById(R.id.tvA3);


        fl4 = (FrameLayout) findViewById(R.id.fl4);
        tvA4 = (TextView) findViewById(R.id.tvA4);


        fl5 = (FrameLayout) findViewById(R.id.fl5);
        tvA5 = (TextView) findViewById(R.id.tvA5);


        tvLat1 = (TextView) findViewById(R.id.tvLat1);


        tvLong1 = (TextView) findViewById(R.id.tvLong1);


        tvLat2 = (TextView) findViewById(R.id.tvLat2);


        tvLong2 = (TextView) findViewById(R.id.tvLong2);


        tvLat3 = (TextView) findViewById(R.id.tvLat3);


        tvLong3 = (TextView) findViewById(R.id.tvLong3);


        tvLat4 = (TextView) findViewById(R.id.tvLat4);


        tvLong4 = (TextView) findViewById(R.id.tvLong4);


        tvLat5 = (TextView) findViewById(R.id.tvLat5);

        tvLong5 = (TextView) findViewById(R.id.tvLong5);


        Date d = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
        String currentDateTimeString = sdf.format(d);

        Date dof = Calendar.getInstance().getTime();


        SimpleDateFormat df = new SimpleDateFormat("dd-MMM-yyyy");
        String formattedDate = df.format(dof);

        date = formattedDate + "-" + currentDateTimeString;


        /*tvTime5 = (TextView) findViewById(R.id.tvTime5);
        tvTime4 = (TextView) findViewById(R.id.tvTime4);
        tvTime3 = (TextView) findViewById(R.id.tvTime3);
        tvTime2 = (TextView) findViewById(R.id.tvTime2);
        tvTime1 = (TextView) findViewById(R.id.tvTime1);*/

        date = formattedDate + "-" + currentDateTimeString;
        /*tvTime1.setText(date);
        tvTime2.setText(date);
        tvTime3.setText(date);
        tvTime4.setText(date);
        tvTime5.setText(date);
*/

        llI1 = (LinearLayout) findViewById(R.id.llI1);
        llI2 = (LinearLayout) findViewById(R.id.llI2);
        llI3 = (LinearLayout) findViewById(R.id.llI3);
        llI4 = (LinearLayout) findViewById(R.id.llI4);
        llI5 = (LinearLayout) findViewById(R.id.llI5);

        llT1 = (LinearLayout) findViewById(R.id.llT1);
        llT2 = (LinearLayout) findViewById(R.id.llT2);
        llT3 = (LinearLayout) findViewById(R.id.llT3);
        llT4 = (LinearLayout) findViewById(R.id.llT4);
        llT5 = (LinearLayout) findViewById(R.id.llT5);
        autoIncID = prefManager.getPermamnentautoIncId();



        if (gps.canGetLocation()) {
            latitude = gps.getLatitude();
            currentLat = String.valueOf(latitude);
            Log.d("saikatdas", String.valueOf(latitude));
            longitude = gps.getLongitude();
            currentLong = String.valueOf(longitude);
            Currentaddress = "Location: " + getCompleteAddressString(latitude, longitude);
            Log.d("Currentaddress", Currentaddress);
        } else {


        }
        getAPIKey();
        /*if (TextUtils.isEmpty(Currentaddress)){

            tvLat1.setText("0.00");
            tvLong1.setText("/0.00");
            tvLat2.setText("0.00");
            tvLong2.setText("/0.00");
            tvLat3.setText("0.00");
            tvLong3.setText("/0.00");
            tvLat4.setText("0.00");
            tvLong4.setText("/0.00");
            tvLat5.setText("0.00");
            tvLong5.setText("/0.00");
        }else {

            tvLat1.setText(currentLat);
            tvLong1.setText("/"+currentLong);
            tvLat2.setText(currentLat);
            tvLong2.setText("/"+currentLong);
            tvLat3.setText(currentLat);
            tvLong3.setText("/"+currentLong);
            tvLat4.setText(currentLat);
            tvLong4.setText("/"+currentLong);
            tvLat5.setText(currentLat);
            tvLong5.setText("/"+currentLong);
        }*/


        /*if (prefManager.getUserRole().equals("candidate")) {
            tvImage1.setText("Please upload your house Image (Building Image):");
            tvImage2.setText("Please upload your Address Proof Image ( Aadhar/ Voter/ DL/ Passport):");
            tvImage3.setText("Please upload your Own/Selfie Image:");
        } else {
            tvImage1.setText("Image1");
            tvImage2.setText("Image2");
            tvImage3.setText("Image3");
            llImg5.setVisibility(View.VISIBLE);
        }*/
        /*btnAadhar=(Button)findViewById(R.id.btnAadhar);
        btnAddressproof=(Button)findViewById(R.id.btnAddressproof);
        btnHouse=(Button)findViewById(R.id.btnHouse);
        btnSelfie=(Button)findViewById(R.id.btnSelfie);*/
    }



    private void onClick() {
        imgDelete3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               deleteSelfie();
            }
        });
        imgDelete1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteHouse();
            }
        });
        imgDelete2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteAddress();
            }
        });
        imgDelete4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               deleteAadhar();
            }
        });
        //imgCamera1.setOnClickListener(new View.OnClickListener() {
        llHomeImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //cameraIntent1();
                //LongImageCameraActivity.launch(PermanentPicActivity.this);
                selectImageForFirst();
            }
        });

        //imgCamera2.setOnClickListener(new View.OnClickListener() {
        llDocumentImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               // cameraIntent2();

                //LongImageCameraActivity.launchTwo(PermanentPicActivity.this);
                selectImageScnd();
            }
        });

        //imgCamer3.setOnClickListener(new View.OnClickListener() {
        llSelfiesImgSelected.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
              //  cameraIntent3();
                selectImageFour();
            }
        });
        //imgCamera4.setOnClickListener(new View.OnClickListener() {
        llAdditionalDoc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               // LongImageCameraActivity.launchThree(PermanentPicActivity.this);
                selectImageThree();
            }
        });

        /*imgCamera5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cameraIntent5();

            }
        });*/

        imgback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });


        imgHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (prefManager.getUserRole().equals("candidate")) {

                } else {
                    Intent intent = new Intent(AddressVerficationDocActivity.this, UserDashBoardActivity.class);
                    startActivity(intent);
                    finish();
                }
            }
        });

        /*btnSelfie.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                docSelfieIamgeUpload();
            }
        });

        btnAadhar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                docAadharImageUpload();
            }
        });

        btnHouse.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                docHouseImageUpload();
            }
        });

        btnAddressproof.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                docIdProofIamgeUpload();
            }
        });*/
        llSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               //canOrNot();
               //finalSubmit();
                prefManager.saveDocSubmitFlag("1");
                prefManager.saveAddressFormSubmitFlag("0");
                Intent intent=new Intent(AddressVerficationDocActivity.this,PreviewActivity.class);
                intent.putExtra("addressTypeID",addressTypeID);
                startActivity(intent);
                finish();
            }
        });
    }

    public static int getScreenWidth() {

        return Resources.getSystem().getDisplayMetrics().widthPixels;

    }


    public static int getScreenHeight() {

        return Resources.getSystem().getDisplayMetrics().heightPixels;

    }

    private void Draw() {

        Canvas canvas = holderTransparent.lockCanvas(null);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        paint.setStyle(Paint.Style.STROKE);

        paint.setColor(Color.GREEN);

        paint.setStrokeWidth(3);

        RectLeft = 1;

        RectTop = 200;

        RectRight = RectLeft + deviceWidth - 100;

        RectBottom = RectTop + 200;

        Rect rec = new Rect((int) RectLeft, (int) RectTop, (int) RectRight, (int) RectBottom);

        canvas.drawRect(rec, paint);

        holderTransparent.unlockCanvasAndPost(canvas);


    }


    private void cameraIntent1() {

       /* ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "Picture");
        values.put(MediaStore.Images.Media.DESCRIPTION, "From your Camera");
        imageUri = getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE_SECURE);
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
        startActivityForResult(cameraIntent, CAMERA_REQUEST);
*/

        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "Picture");
        values.put(MediaStore.Images.Media.DESCRIPTION, "From your Camera");
        imageUri = getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
        startActivityForResult(cameraIntent, DEFAULT_CAMERA_REQUEST);
    }

    private void cameraIntent2() {

       /* ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "Picture");
        values.put(MediaStore.Images.Media.DESCRIPTION, "From your Camera");
        img1URI = getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE_SECURE);
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, img1URI);
        startActivityForResult(cameraIntent, CAMERA_REQUEST1);*/

        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "Picture");
        values.put(MediaStore.Images.Media.DESCRIPTION, "From your Camera");
        img1URI = getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, img1URI);
        startActivityForResult(cameraIntent, DEFAULT_CAMERA_REQUEST1);

    }



    private void cameraIntent4() {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "Picture");
        values.put(MediaStore.Images.Media.DESCRIPTION, "From your Camera");
        img3URI = getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, img3URI);
        startActivityForResult(cameraIntent, DEFAULT_CAMERA_REQUEST3);

    }

    private void cameraIntent5() {

        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "Picture");
        values.put(MediaStore.Images.Media.DESCRIPTION, "From your Camera");
        img4URI = getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, img4URI);
        startActivityForResult(cameraIntent, DEFAULT_CAMERA_REQUEST4);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        /*if (requestCode == CAMERA_REQUEST1 ){
                CropImage.activity(Uri.parse(data.getStringExtra("image")), CropImageResultCode.CAMERA_REQUEST_1_REQUEST_CODE)
                        .setGuidelines(CropImageView.Guidelines.ON) //enable image guid lines
                        .setCropMenuCropButtonIcon(R.drawable.checked)
                        .setCropMenuCropButtonTitle("Crop")
                        .start(AddressVerficationDocActivity.this);
        } else {

        }*/

        switch (requestCode) {
            case CAMERA_REQUEST1:
                try {
                    if (data != null){
                        Log.e(TAG, "onActivityResult: "+data.getStringExtra("image"));
                        File imageFile = new File(data.getStringExtra("image"));
                        if (imageFile != null){
                            CropImage.activity(Uri.fromFile(imageFile.getAbsoluteFile()), CropImageResultCode.CAMERA_REQUEST_1_REQUEST_CODE)
                                    .setGuidelines(CropImageView.Guidelines.ON) //enable image guid lines
                                    .setCropMenuCropButtonIcon(R.drawable.checked)
                                    .setCropMenuCropButtonTitle("Crop")
                                    .start(AddressVerficationDocActivity.this);
                        }
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }
            case DEFAULT_CAMERA_REQUEST1:
                try {
                    File imageFile3 = new File(getRealPathFromURIPath(img1URI));
                    if (imageFile3 != null){
                        CropImage.activity(Uri.fromFile(imageFile3.getAbsoluteFile()), CropImageResultCode.DEFAULT_CAMERA_REQUEST_1_REQUEST_CODE)
                                .setGuidelines(CropImageView.Guidelines.ON) //enable image guid lines
                                .setCropMenuCropButtonIcon(R.drawable.checked)
                                .setCropMenuCropButtonTitle("Crop")
                                .start(AddressVerficationDocActivity.this);
                    }
                }catch(Exception e){
                    e.printStackTrace();
                }
                break;
            case CAMERA_REQUEST3:
                try {
                    File imageFile1 = new File(data.getStringExtra("image"));
                    if (imageFile1 != null){
                        CropImage.activity(Uri.fromFile(imageFile1.getAbsoluteFile()), CropImageResultCode.CAMERA_REQUEST_3_REQUEST_CODE)
                                .setGuidelines(CropImageView.Guidelines.ON) //enable image guid lines
                                .setCropMenuCropButtonIcon(R.drawable.checked)
                                .setCropMenuCropButtonTitle("Crop")
                                .start(AddressVerficationDocActivity.this);
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }
                break;
            case DEFAULT_CAMERA_REQUEST3:
                try {
                    File imageFile2 = new File(getRealPathFromURIPath(img3URI));
                    if (imageFile2 != null){
                        CropImage.activity(Uri.fromFile(imageFile2.getAbsoluteFile()), CropImageResultCode.DEFAULT_CAMERA_REQUEST_3_REQUEST_CODE)
                                .setGuidelines(CropImageView.Guidelines.ON) //enable image guid lines
                                .setCropMenuCropButtonIcon(R.drawable.checked)
                                .setCropMenuCropButtonTitle("Crop")
                                .start(AddressVerficationDocActivity.this);
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }
                break;
            case GALLERY_REQUEST:
                try {
                    Uri uri1 = data.getData();
                    File GalleryFile1 = new File(getRealPathFromURIPath(uri1));
                    if (GalleryFile1 != null){
                        CropImage.activity(Uri.fromFile(GalleryFile1.getAbsoluteFile()), CropImageResultCode.GALLERY_REQUEST_1_REQUEST_CODE)
                                .setGuidelines(CropImageView.Guidelines.ON) //enable image guid lines
                                .setCropMenuCropButtonIcon(R.drawable.checked)
                                .setCropMenuCropButtonTitle("Crop")
                                .start(AddressVerficationDocActivity.this);
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }
                break;
            case GALLERY_REQUEST_2:
                try {
                    Uri uri2 = data.getData();
                    File GalleryFile2 = new File(getRealPathFromURIPath(uri2));
                    if (GalleryFile2 != null){
                        CropImage.activity(Uri.fromFile(GalleryFile2.getAbsoluteFile()), CropImageResultCode.GALLERY_REQUEST_3_REQUEST_CODE)
                                .setGuidelines(CropImageView.Guidelines.ON) //enable image guid lines
                                .setCropMenuCropButtonIcon(R.drawable.checked)
                                .setCropMenuCropButtonTitle("Crop")
                                .start(AddressVerficationDocActivity.this);
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }
                break;
            case CAMERA_REQUEST:
                if (resultCode == CAMERA_REQUEST) {
                    Uri uri = Uri.parse(data.getStringExtra("image"));
                    imageurl = data.getStringExtra("image");
                    houseFile = new File(imageurl);
                    /*double QUALITY_PERCENTAGE = FileUtils.calculateCompressionPercentage(AddressVerficationDocActivity.this,uri);
                    Log.e(TAG, "onActivityResult: "+QUALITY_PERCENTAGE);*/
                    try {
                        boolean isImageTooLarge = ImageUtils.isImageGreaterThan5MB(AddressVerficationDocActivity.this, uri.getPath());
                        if (isImageTooLarge) {
                            Log.e(TAG, "isImageTooLarge: true");
                            Log.e(TAG, "houseFile: "+FileUtils.checkFileSize(houseFile.getPath()));
                            compressHouseFile = new ImageZipper(AddressVerficationDocActivity.this)
                                    .setQuality(60)
                                    .setMaxWidth(640)
                                    .setMaxHeight(480)
                                    .setCompressFormat(Bitmap.CompressFormat.JPEG)
                                    .compressToFile(houseFile);
                            //Log.e(TAG, FileUtils.checkFileSize(compressedImageFile.getPath()));
                            Log.e(TAG, FileUtils.checkFileSize(compressHouseFile.getPath()));
                        } else {
                            Log.e(TAG, "isImageTooLarge: false");
                            Log.e(TAG, "houseFile: "+FileUtils.checkFileSize(houseFile.getPath()));
                            compressHouseFile = new ImageZipper(AddressVerficationDocActivity.this)
                                    .setQuality(70)
                                    .setMaxWidth(640)
                                    .setMaxHeight(480)
                                    .setCompressFormat(Bitmap.CompressFormat.JPEG)
                                    .compressToFile(houseFile);
                            Log.e(TAG, FileUtils.checkFileSize(compressHouseFile.getPath()));
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                    imgPic1.setImageURI(uri);
                    imgeCount = "1";
                    //fl1.setVisibility(View.VISIBLE);
                    imageFlag = 1;
                    img_1_name = "";
                    image1 = 1;

                    /*llT1.setVisibility(View.VISIBLE);
                    llI1.setVisibility(View.VISIBLE);*/
                    //imgDelete1.setVisibility(View.VISIBLE);
                    llHomeImage.setVisibility(View.GONE);
                    flHomeImage.setVisibility(View.VISIBLE);

                    docHouseImageUpload();
                }



                /*if (resultCode == Activity.RESULT_OK) {
                    try {
                        try {

                            //messageAlert();
                            imageurl = getRealPathFromURIPath(imageUri);
                            Log.d("imageurl", imageurl);
                            houseFile = new File(imageurl);
                            try {
                                compressHouseFile = new ImageZipper(AddressVerficationDocActivity.this)
                                        .setQuality(100)
                                        .setMaxWidth(640)
                                        .setMaxHeight(480)
                                        .compressToFile(houseFile);
                            } catch (IOException e) {
                                e.printStackTrace();
                            }

                            BitmapFactory.Options o = new BitmapFactory.Options();
                            o.inSampleSize = 6;
                            Bitmap bm = cropToSquare(BitmapFactory.decodeFile(imageurl, o));
                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                            bm.compress(Bitmap.CompressFormat.JPEG, 100, baos); //bm is the bitmap object
                            byte[] b = baos.toByteArray();
                            imgPic1.setImageBitmap(bm);

                            imgeCount = "1";
                            fl1.setVisibility(View.VISIBLE);
                            imageFlag = 1;
                            img_1_name = "";
                            image1 = 1;

                            llT1.setVisibility(View.VISIBLE);
                            llI1.setVisibility(View.VISIBLE);
                            imgDelete1.setVisibility(View.VISIBLE);
                            imgCamera1.setVisibility(View.GONE);
                            btnHouse.setVisibility(View.VISIBLE);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } catch (OutOfMemoryError e) {
                        e.printStackTrace();
                    }

                }*/
                break;
            case CropImageResultCode.CAMERA_REQUEST_1_REQUEST_CODE:
                if (requestCode ==  CropImageResultCode.CAMERA_REQUEST_1_REQUEST_CODE) {
                    //Uri uri = Uri.parse(data.getStringExtra("image"));
                    CropImage.ActivityResult result = CropImage.getActivityResult(data);
                    if (resultCode == RESULT_OK) {
                        Uri uri = result.getUri();
                        twoImageurl = data.getStringExtra("image");
                        //idproofFile = new File(twoImageurl);
                        idproofFile = new File(uri.getPath());
                        boolean isImageTooLarge = ImageUtils.isImageGreaterThan5MB(AddressVerficationDocActivity.this, uri.getPath());
                        if (isImageTooLarge) {
                            Log.e(TAG, "isImageTooLarge: true");
                            Log.e(TAG, "idproofFile: "+FileUtils.checkFileSize(idproofFile.getPath()));
                            try {
                                compressIdProofFile = new ImageZipper(AddressVerficationDocActivity.this)
                                        .setQuality(60)
                                        .setMaxWidth(640)
                                        .setMaxHeight(480)
                                        .setCompressFormat(Bitmap.CompressFormat.PNG)
                                        .compressToFile(idproofFile);
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        } else {
                            Log.e(TAG, "isImageTooLarge: false");
                            Log.e(TAG, "idproofFile: "+FileUtils.checkFileSize(idproofFile.getPath()));
                            try {
                                compressIdProofFile = new ImageZipper(AddressVerficationDocActivity.this)
                                        .setQuality(70)
                                        .setMaxWidth(640)
                                        .setMaxHeight(480)
                                        .setCompressFormat(Bitmap.CompressFormat.PNG)
                                        .compressToFile(idproofFile);
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }
                        imgPic2.setImageURI(uri);
                        //llImg3.setVisibility(View.VISIBLE);
                        imgeCount = "2";
                        //fl2.setVisibility(View.VISIBLE);
                        imageFlag = 1;
                        img_2_name = "";
                        image2 = 1;

                        //llT2.setVisibility(View.VISIBLE);
                        //llI2.setVisibility(View.VISIBLE);
                        imgDelete2.setVisibility(View.VISIBLE);
                        llDocumentImage.setVisibility(View.GONE);
                        flDocumentImage.setVisibility(View.VISIBLE);

                        docIdProofIamgeUpload();
                    }
                }
                /*if (resultCode == Activity.RESULT_OK) {
                    try {
                        try {

                            //messageAlert();
                            twoImageurl = *//*"file://" +*//* getRealPathFromURIPath(img1URI);
                            idproofFile = new File(twoImageurl);
                            try {
                                compressIdProofFile = new ImageZipper(AddressVerficationDocActivity.this)
                                        .setQuality(100)
                                        .setMaxWidth(640)
                                        .setMaxHeight(480)
                                        .compressToFile(idproofFile);
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                            BitmapFactory.Options o = new BitmapFactory.Options();
                            o.inSampleSize = 6;
                            Bitmap bm = cropToSquare(BitmapFactory.decodeFile(twoImageurl, o));
                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                            bm.compress(Bitmap.CompressFormat.PNG, 100, baos); //bm is the bitmap object
                            byte[] b = baos.toByteArray();
                            encodedImage = Base64.encodeToString(b, Base64.DEFAULT);
                            imgPic2.setImageBitmap(bm);
                            llImg3.setVisibility(View.VISIBLE);
                            imgeCount = "2";
                            fl2.setVisibility(View.VISIBLE);
                            imageFlag = 1;
                            img_2_name = "";
                            image2 = 1;
                            Log.d("imagecount", imgeCount);
                            llT2.setVisibility(View.VISIBLE);
                            llI2.setVisibility(View.VISIBLE);
                            imgDelete2.setVisibility(View.VISIBLE);
                            imgCamera2.setVisibility(View.GONE);
                            btnAddressproof.setVisibility(View.VISIBLE);


                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } catch (OutOfMemoryError e) {
                        e.printStackTrace();
                    }

                }*/
                break;

            case CropImageResultCode.CAMERA_REQUEST_3_REQUEST_CODE:
                Log.e(TAG, "onActivityResult: CAMERA_REQUEST3");
                if (requestCode == CropImageResultCode.CAMERA_REQUEST_3_REQUEST_CODE) {
                    CropImage.ActivityResult result = CropImage.getActivityResult(data);
                    if (resultCode == RESULT_OK) {
                        Uri uri = result.getUri();
                        //Uri uri = Uri.parse(data.getStringExtra("image"));
//                        fourImageurl =data.getStringExtra("image");
                        //aadhaarFile = new File(fourImageurl);
                        aadhaarFile = new File(uri.getPath());
                        try {
                            boolean isImageTooLarge = ImageUtils.isImageGreaterThan5MB(AddressVerficationDocActivity.this, uri.getPath());
                            if (isImageTooLarge) {
                                Log.e(TAG, "isImageTooLarge: true");
                                Log.e(TAG, "aadhaarFile: "+FileUtils.checkFileSize(aadhaarFile.getPath()));
                                compressAadharFile = new ImageZipper(AddressVerficationDocActivity.this)
                                        .setQuality(60)
                                        .setMaxWidth(640)
                                        .setMaxHeight(480)
                                        .setCompressFormat(Bitmap.CompressFormat.PNG)
                                        .compressToFile(aadhaarFile);
                            } else {
                                Log.e(TAG, "isImageTooLarge: false");
                                Log.e(TAG, "aadhaarFile: "+FileUtils.checkFileSize(aadhaarFile.getPath()));
                                compressAadharFile = new ImageZipper(AddressVerficationDocActivity.this)
                                        .setQuality(70)
                                        .setMaxWidth(640)
                                        .setMaxHeight(480)
                                        .setCompressFormat(Bitmap.CompressFormat.PNG)
                                        .compressToFile(aadhaarFile);
                            }
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                        imgPic4.setImageURI(uri);
                        imgeCount = "4";
                        //fl4.setVisibility(View.VISIBLE);
                        imageFlag = 1;
                        img_4_name = "";

                        //llT4.setVisibility(View.VISIBLE);
                        //llI4.setVisibility(View.VISIBLE);
                        imgDelete4.setVisibility(View.VISIBLE);
                        llAdditionalDoc.setVisibility(View.GONE);
                        flAdditionalImage.setVisibility(View.VISIBLE);
                        docAadharImageUpload();
                    }
                }
                /*if (resultCode == Activity.RESULT_OK) {
                    try {
                        try {

                            //messageAlert();
                            fourImageurl = *//*"file://" +*//* getRealPathFromURIPath(img3URI);
                            aadhaarFile = new File(fourImageurl);
                            try {
                                compressAadharFile = new ImageZipper(AddressVerficationDocActivity.this)
                                        .setQuality(100)
                                        .setMaxWidth(640)
                                        .setMaxHeight(480)
                                        .compressToFile(aadhaarFile);
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                            BitmapFactory.Options o = new BitmapFactory.Options();
                            o.inSampleSize = 6;
                            Bitmap bm = cropToSquare(BitmapFactory.decodeFile(fourImageurl, o));
                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                            bm.compress(Bitmap.CompressFormat.PNG, 100, baos); //bm is the bitmap object
                            byte[] b = baos.toByteArray();
                            encodedImage = Base64.encodeToString(b, Base64.DEFAULT);
                            imgPic4.setImageBitmap(bm);
                           // llImg5.setVisibility(View.VISIBLE);
                            imgeCount = "4";
                            fl4.setVisibility(View.VISIBLE);
                            imageFlag = 1;
                            img_4_name = "";
                            Log.d("imagecount", imgeCount);


                            llT4.setVisibility(View.VISIBLE);
                            llI4.setVisibility(View.VISIBLE);
                            imgDelete4.setVisibility(View.VISIBLE);
                            imgCamera4.setVisibility(View.GONE);
                            btnAadhar.setVisibility(View.VISIBLE);

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } catch (OutOfMemoryError e) {
                        e.printStackTrace();
                    }
                }*/
                break;
            case CAMERA_REQUEST4:
                Log.e(TAG, "onActivityResult: CAMERA_REQUEST4");
                if (resultCode == CAMERA_REQUEST4) {
                    Log.e(TAG, "CAMERA_REQUEST4: requestCode: "+requestCode);
                    Log.e(TAG, "CAMERA_REQUEST4: resultCode: "+resultCode);
                    Log.e(TAG, "data: resultCode: "+data.getStringExtra("image"));
                    Uri uri = Uri.parse(data.getStringExtra("image"));
                    fiveImageurl = data.getStringExtra("image");
                    selfieFile = new File(fiveImageurl);
                    try {
                        boolean isImageTooLarge = ImageUtils.isImageGreaterThan5MB(AddressVerficationDocActivity.this, uri.getPath());
                        if (isImageTooLarge) {
                            Log.e(TAG, "isImageTooLarge: true");
                            Log.e(TAG, "selfieFile: "+FileUtils.checkFileSize(selfieFile.getPath()));
                            compressSelfieFile = new ImageZipper(AddressVerficationDocActivity.this)
                                    .setQuality(70)
                                    .setMaxWidth(640)
                                    .setMaxHeight(480)
                                    .setCompressFormat(Bitmap.CompressFormat.JPEG)
                                    .compressToFile(selfieFile);
                        } else {
                            Log.e(TAG, "isImageTooLarge: false");
                            Log.e(TAG, "selfieFile: "+FileUtils.checkFileSize(selfieFile.getPath()));
                            compressSelfieFile = new ImageZipper(AddressVerficationDocActivity.this)
                                    .setQuality(100)
                                    .setMaxWidth(640)
                                    .setMaxHeight(480)
                                    .setCompressFormat(Bitmap.CompressFormat.JPEG)
                                    .compressToFile(selfieFile);
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    imgPic3.setImageURI(uri);
                    image3=1;

                    flSelfiesImage.setVisibility(View.VISIBLE);
                    llSelfiesImgSelected.setVisibility(View.GONE);
                    imgDelete3.setVisibility(View.VISIBLE);
                    //btnSelfie.setVisibility(View.VISIBLE);
                    docSelfieIamgeUpload();
                }



                /*if (resultCode == Activity.RESULT_OK) {
                    try {
                        try {

                            //messageAlert();
                            fiveImageurl = "file://" + getRealPathFromURIPath(img4URI);
                            selfieFile = new File(fiveImageurl);
                            try {
                                compressSelfieFile = new ImageZipper(AddressVerficationDocActivity.this)
                                        .setQuality(100)
                                        .setMaxWidth(640)
                                        .setMaxHeight(480)
                                        .compressToFile(selfieFile);
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                            BitmapFactory.Options o = new BitmapFactory.Options();
                            o.inSampleSize = 6;
                            Bitmap bm = cropToSquare(BitmapFactory.decodeFile(fiveImageurl, o));
                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                            bm.compress(Bitmap.CompressFormat.PNG, 100, baos); //bm is the bitmap object
                            byte[] b = baos.toByteArray();
                            encodedImage = Base64.encodeToString(b, Base64.DEFAULT);
                            imgPic3.setImageBitmap(bm);
                            image3=1;
                            fl3.setVisibility(View.VISIBLE);
                            imgDelete3.setVisibility(View.VISIBLE);
                            imgCamer3.setVisibility(View.GONE);
                            btnSelfie.setVisibility(View.VISIBLE);


                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } catch (OutOfMemoryError e) {
                        e.printStackTrace();
                    }
                }*/
                break;

            /*case LONG_IMAGE_RESULT_CODE:
                if (resultCode == RESULT_OK && requestCode == LONG_IMAGE_RESULT_CODE) {
                    String imageFileName = data.getStringExtra(LongImageCameraActivity.IMAGE_PATH_KEY);
                    houseFile = (File) data.getExtras().get("picture");
                    try {
                        compressHouseFile = new ImageZipper(AddressVerficationDocActivity.this)
                                .setQuality(100)
                                .setMaxWidth(640)
                                .setMaxHeight(480)
                                .compressToFile(houseFile);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    Log.d("imageFileName", imageFileName);
                    Bitmap d = BitmapFactory.decodeFile(imageFileName);
                    int newHeight = (int) (d.getHeight() * (512.0 / d.getWidth()));
                    Bitmap putImage = Bitmap.createScaledBitmap(d, 512, newHeight, true);
                    imgPic1.setImageBitmap(putImage);

                    imgeCount = "1";
                    fl1.setVisibility(View.VISIBLE);
                    image1=1;
                    imgDelete1.setVisibility(View.VISIBLE);
                    imgCamera1.setVisibility(View.GONE);
                    btnHouse.setVisibility(View.VISIBLE);

                }
                break;
            case LONG_IMAGE_RESULT_CODE_4:


                if (resultCode == RESULT_OK && requestCode ==LONG_IMAGE_RESULT_CODE_4) {
                    String imageFileName = data.getStringExtra(LongImageCameraActivity.IMAGE_PATH_KEY);
                    selfieFile = (File) data.getExtras().get("picture");
                    try {
                        compressSelfieFile = new ImageZipper(AddressVerficationDocActivity.this)
                                 .setQuality(100)
                                .setMaxWidth(640)
                                .setMaxHeight(480)
                                .compressToFile(selfieFile);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    Bitmap d = BitmapFactory.decodeFile(imageFileName);
                    int newHeight = (int) (d.getHeight() * (512.0 / d.getWidth()));
                    Bitmap putImage = Bitmap.createScaledBitmap(d, 512, newHeight, true);
                    imgPic3.setImageBitmap(putImage);
                    imgeCount = "1";
                    fl3.setVisibility(View.VISIBLE);
                    image3=1;
                    imgDelete3.setVisibility(View.VISIBLE);
                    imgCamer3.setVisibility(View.GONE);
                    btnSelfie.setVisibility(View.VISIBLE);

                }
                break;


            case LONG_IMAGE_RESULT_CODE1:


                if (resultCode == RESULT_OK && requestCode == LONG_IMAGE_RESULT_CODE1) {
                    String imageFileName = data.getStringExtra(LongImageCameraActivity.IMAGE_PATH_KEY);
                    idproofFile = (File) data.getExtras().get("picture");
                    try {
                        compressIdProofFile = new ImageZipper(AddressVerficationDocActivity.this)
                                .setQuality(100)
                                .setMaxWidth(640)
                                .setMaxHeight(350)
                                .compressToFile(idproofFile);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    Bitmap d = BitmapFactory.decodeFile(imageFileName);
                    int newHeight = (int) (d.getHeight() * (512.0 / d.getWidth()));
                    Bitmap putImage = Bitmap.createScaledBitmap(d, 512, newHeight, true);
                    imgPic2.setImageBitmap(putImage);
                  //  llImg2.setVisibility(View.VISIBLE);
                    imgeCount = "1";
                    image2=1;
                    fl2.setVisibility(View.VISIBLE);
                    imgDelete2.setVisibility(View.VISIBLE);
                    imgCamera2.setVisibility(View.GONE);
                    btnAddressproof.setVisibility(View.VISIBLE);



                }
                break;
            case LONG_IMAGE_RESULT_CODE2:


                if (resultCode == RESULT_OK && requestCode == LONG_IMAGE_RESULT_CODE2) {
                    String imageFileName = data.getStringExtra(LongImageCameraActivity.IMAGE_PATH_KEY);
                    aadhaarFile = (File) data.getExtras().get("picture");
                    try {
                        compressAadharFile = new ImageZipper(AddressVerficationDocActivity.this)
                                .setQuality(100)
                                .setMaxWidth(640)
                                .setMaxHeight(350)
                                .compressToFile(aadhaarFile);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    Bitmap d = BitmapFactory.decodeFile(imageFileName);
                    int newHeight = (int) (d.getHeight() * (512.0 / d.getWidth()));
                    Bitmap putImage = Bitmap.createScaledBitmap(d, 512, newHeight, true);
                    imgPic4.setImageBitmap(putImage);
                    //  llImg2.setVisibility(View.VISIBLE);

                    image2=1;
                    fl4.setVisibility(View.VISIBLE);
                    imgDelete4.setVisibility(View.VISIBLE);
                    imgCamera4.setVisibility(View.GONE);
                    btnAadhar.setVisibility(View.VISIBLE);
                }
                break;*/

            case CropImageResultCode.GALLERY_REQUEST_1_REQUEST_CODE:
                if (requestCode == CropImageResultCode.GALLERY_REQUEST_1_REQUEST_CODE) {
                    CropImage.ActivityResult result = CropImage.getActivityResult(data);
                    if (resultCode == RESULT_OK) {
                        Uri uri = result.getUri();
                        //twoImageurl = data.getStringExtra("image");
                        //idproofFile = new File(twoImageurl);
                        idproofFile = new File(uri.getPath());
                        boolean isImageTooLarge = ImageUtils.isImageGreaterThan5MB(AddressVerficationDocActivity.this, uri.getPath());
                        if (isImageTooLarge) {
                            Log.e(TAG, "isImageTooLarge: true");
                            Log.e(TAG, "idproofFile: "+FileUtils.checkFileSize(idproofFile.getPath()));
                            try {
                                compressIdProofFile = new ImageZipper(AddressVerficationDocActivity.this)
                                        .setQuality(60)
                                        .setMaxWidth(640)
                                        .setMaxHeight(480)
                                        .setCompressFormat(Bitmap.CompressFormat.PNG)
                                        .compressToFile(idproofFile);
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        } else {
                            Log.e(TAG, "isImageTooLarge: false");
                            Log.e(TAG, "idproofFile: "+FileUtils.checkFileSize(idproofFile.getPath()));
                            try {
                                compressIdProofFile = new ImageZipper(AddressVerficationDocActivity.this)
                                        .setQuality(70)
                                        .setMaxWidth(640)
                                        .setMaxHeight(480)
                                        .setCompressFormat(Bitmap.CompressFormat.PNG)
                                        .compressToFile(idproofFile);
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }
                        imgPic2.setImageURI(uri);
                        //llImg3.setVisibility(View.VISIBLE);
                        imgeCount = "2";
                        //fl2.setVisibility(View.VISIBLE);
                        imageFlag = 1;
                        img_2_name = "";
                        image2 = 1;

                        //llT2.setVisibility(View.VISIBLE);
                        //llI2.setVisibility(View.VISIBLE);
                        imgDelete2.setVisibility(View.VISIBLE);
                        llDocumentImage.setVisibility(View.GONE);
                        flDocumentImage.setVisibility(View.VISIBLE);

                        docIdProofIamgeUpload();
                    }

                }
                break;

            case CropImageResultCode.GALLERY_REQUEST_3_REQUEST_CODE:
                if (requestCode == CropImageResultCode.GALLERY_REQUEST_3_REQUEST_CODE) {
                    CropImage.ActivityResult result = CropImage.getActivityResult(data);
                        if (resultCode == RESULT_OK) {
                            Uri uri = result.getUri();
                            //Uri uri = Uri.parse(data.getStringExtra("image"));
//                        fourImageurl =data.getStringExtra("image");
                            //aadhaarFile = new File(fourImageurl);
                            aadhaarFile = new File(uri.getPath());
                            try {
                                boolean isImageTooLarge = ImageUtils.isImageGreaterThan5MB(AddressVerficationDocActivity.this, uri.getPath());
                                if (isImageTooLarge) {
                                    Log.e(TAG, "isImageTooLarge: true");
                                    Log.e(TAG, "aadhaarFile: "+FileUtils.checkFileSize(aadhaarFile.getPath()));
                                    compressAadharFile = new ImageZipper(AddressVerficationDocActivity.this)
                                            .setQuality(60)
                                            .setMaxWidth(640)
                                            .setMaxHeight(480)
                                            .setCompressFormat(Bitmap.CompressFormat.PNG)
                                            .compressToFile(aadhaarFile);
                                } else {
                                    Log.e(TAG, "isImageTooLarge: false");
                                    Log.e(TAG, "aadhaarFile: "+FileUtils.checkFileSize(aadhaarFile.getPath()));
                                    compressAadharFile = new ImageZipper(AddressVerficationDocActivity.this)
                                            .setQuality(70)
                                            .setMaxWidth(640)
                                            .setMaxHeight(480)
                                            .setCompressFormat(Bitmap.CompressFormat.PNG)
                                            .compressToFile(aadhaarFile);
                                }
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                            imgPic4.setImageURI(uri);
                            imgeCount = "4";
                            //fl4.setVisibility(View.VISIBLE);
                            imageFlag = 1;
                            img_4_name = "";

                            //llT4.setVisibility(View.VISIBLE);
                            //llI4.setVisibility(View.VISIBLE);
                            imgDelete4.setVisibility(View.VISIBLE);
                            llAdditionalDoc.setVisibility(View.GONE);
                            flAdditionalImage.setVisibility(View.VISIBLE);
                            docAadharImageUpload();
                        }

                }
                break;
            case DEFAULT_CAMERA_REQUEST:
                if (resultCode == Activity.RESULT_OK) {
                    try {
                        try {
                            //Log.e(TAG, "houseFile DEFAULT_CAMERA_REQUEST: "+data.getData().getPath());
                            //imageurl = data.getStringExtra("image");
                            //Log.d("imageurl", imageurl);
                            //imageurl = getRealPathFromURIPath(imageUri);
                            houseFile = new File(getRealPathFromURIPath(imageUri));
                            try {
                                compressHouseFile = new ImageZipper(AddressVerficationDocActivity.this)
                                        .setQuality(100)
                                        .setMaxWidth(640)
                                        .setMaxHeight(480)
                                        .compressToFile(houseFile);
                            } catch (IOException e) {
                                e.printStackTrace();
                            }

                           /* BitmapFactory.Options o = new BitmapFactory.Options();
                            o.inSampleSize = 6;
                            Bitmap bm = cropToSquare(BitmapFactory.decodeFile(imageurl, o));
                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                            bm.compress(Bitmap.CompressFormat.JPEG, 100, baos); //bm is the bitmap object
                            byte[] b = baos.toByteArray();
                            imgPic1.setImageBitmap(bm);*/
                            imgPic1.setImageURI(imageUri);

                            imgeCount = "1";
                            //fl1.setVisibility(View.VISIBLE);
                            imageFlag = 1;
                            img_1_name = "";
                            image1 = 1;

                            /*llT1.setVisibility(View.VISIBLE);
                            llI1.setVisibility(View.VISIBLE);
                            imgDelete1.setVisibility(View.VISIBLE);
                            imgCamera1.setVisibility(View.GONE);
                            btnHouse.setVisibility(View.VISIBLE);*/
                            llHomeImage.setVisibility(View.GONE);
                            flHomeImage.setVisibility(View.VISIBLE);
                            docHouseImageUpload();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } catch (OutOfMemoryError e) {
                        e.printStackTrace();
                    }
                }
                break;
            case CropImageResultCode.DEFAULT_CAMERA_REQUEST_1_REQUEST_CODE:
                if (requestCode == CropImageResultCode.DEFAULT_CAMERA_REQUEST_1_REQUEST_CODE) {
                    CropImage.ActivityResult result = CropImage.getActivityResult(data);
                    if (resultCode == RESULT_OK) {
                        try {
                            try {
                                //Log.e(TAG, "idproofFile DEFAULT_CAMERA_REQUEST1: "+data.getData().getPath());
                                //messageAlert();
                                //twoImageurl = "file://" + getRealPathFromURIPath(img1URI);
                                //idproofFile = new File(getRealPathFromURIPath(img1URI));
                                Uri uri = result.getUri();
                                idproofFile = new File(uri.getPath());
                                try {
                                    compressIdProofFile = new ImageZipper(AddressVerficationDocActivity.this)
                                            .setQuality(100)
                                            .setMaxWidth(640)
                                            .setMaxHeight(480)
                                            .compressToFile(idproofFile);
                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                                imgeCount = "2";
                                imageFlag = 1;
                                img_2_name = "";
                                image2 = 1;
                                Log.d("imagecount", imgeCount);


                                imgDelete2.setVisibility(View.VISIBLE);
                                llDocumentImage.setVisibility(View.GONE);
                                flDocumentImage.setVisibility(View.VISIBLE);

                                docIdProofIamgeUpload();
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } catch (OutOfMemoryError e) {
                            e.printStackTrace();
                        }
                    }


                }
                break;
            case CropImageResultCode.DEFAULT_CAMERA_REQUEST_3_REQUEST_CODE:
                if (requestCode == CropImageResultCode.DEFAULT_CAMERA_REQUEST_3_REQUEST_CODE) {

                    CropImage.ActivityResult result = CropImage.getActivityResult(data);
                    if (resultCode == RESULT_OK) {
                        try {
                            try {
                                //Log.e(TAG, "aadhaarFile DEFAULT_CAMERA_REQUEST3: "+data.getData().getPath());
                                //messageAlert();
                                //fourImageurl = "file://" + getRealPathFromURIPath(img3URI);
                                //aadhaarFile = new File(getRealPathFromURIPath(img3URI));
                                //aadhaarFile = new File(getRealPathFromURIPath(img3URI));
                                Uri uri = result.getUri();
                                aadhaarFile = new File(uri.getPath());
                                try {
                                    compressAadharFile = new ImageZipper(AddressVerficationDocActivity.this)
                                            .setQuality(100)
                                            .setMaxWidth(640)
                                            .setMaxHeight(480)
                                            .compressToFile(aadhaarFile);
                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                                imgPic4.setImageURI(img3URI);
                                // llImg5.setVisibility(View.VISIBLE);
                                imgeCount = "4";
                                //fl4.setVisibility(View.VISIBLE);
                                imageFlag = 1;
                                img_4_name = "";
                                Log.d("imagecount", imgeCount);

                                imgDelete4.setVisibility(View.VISIBLE);
                                llAdditionalDoc.setVisibility(View.GONE);
                                flAdditionalImage.setVisibility(View.VISIBLE);
                                docAadharImageUpload();
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } catch (OutOfMemoryError e) {
                            e.printStackTrace();
                        }
                    }

                }
                break;
            case DEFAULT_CAMERA_REQUEST4:
                if (resultCode == Activity.RESULT_OK) {
                    try {
                        try {
                            //Log.e(TAG, "selfieFile DEFAULT_CAMERA_REQUEST4: "+data.getExtras().get("data"));
                            //messageAlert();
                            //fiveImageurl = "file://" + getRealPathFromURIPath(img4URI);
                            //selfieFile = new File(img4URI.getPath());
                            selfieFile = new File(getRealPathFromURIPath(img4URI));
                            try {
                                compressSelfieFile = new ImageZipper(AddressVerficationDocActivity.this)
                                        .setQuality(100)
                                        .setMaxWidth(640)
                                        .setMaxHeight(480)
                                        .compressToFile(selfieFile);
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                            Log.e(TAG, "onActivityResult: compressSelfieFile: "+compressSelfieFile.getPath());
                            imgPic3.setImageURI(img4URI);
                            image3=1;
                            /*fl3.setVisibility(View.VISIBLE);
                            imgDelete3.setVisibility(View.VISIBLE);
                            imgCamer3.setVisibility(View.GONE);
                            btnSelfie.setVisibility(View.VISIBLE);*/

                            flSelfiesImage.setVisibility(View.VISIBLE);
                            llSelfiesImgSelected.setVisibility(View.GONE);
                            imgDelete3.setVisibility(View.VISIBLE);

                            docSelfieIamgeUpload();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } catch (OutOfMemoryError e) {
                        e.printStackTrace();
                    }
                }
                break;
            case DEFAULT_CAMERA_REQUEST5:
                break;
        }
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

    public void deleteTwoImage() {
        String file_dj_path = Environment.getExternalStorageDirectory() + "/ECP_Screenshots/abc.jpg";
        File fdelete = new File(twoImageurl);
        if (fdelete.exists()) {
            if (fdelete.delete()) {
                Log.e("printtt", "file Deleted :" + twoImageurl);
                callBroadCast();
            } else {
                Log.e("printtt", "file not Deleted :" + file_dj_path);
            }
        }


    }

    public void deleteThreeImage() {
        String file_dj_path = Environment.getExternalStorageDirectory() + "/ECP_Screenshots/abc.jpg";
        File fdelete = new File(threeImageurl);
        if (fdelete.exists()) {
            if (fdelete.delete()) {
                Log.e("printtt", "file Deleted :" + threeImageurl);
                callBroadCast();
            } else {
                Log.e("printtt", "file not Deleted :" + file_dj_path);
            }
        }


    }

    public void deleteFourImage() {
        String file_dj_path = Environment.getExternalStorageDirectory() + "/ECP_Screenshots/abc.jpg";
        File fdelete = new File(fourImageurl);
        if (fdelete.exists()) {
            if (fdelete.delete()) {
                Log.e("printtt", "file Deleted :" + fourImageurl);
                callBroadCast();
            } else {
                Log.e("printtt", "file not Deleted :" + file_dj_path);
            }
        }


    }

    public void deleteFiveImage() {
        String file_dj_path = Environment.getExternalStorageDirectory() + "/ECP_Screenshots/abc.jpg";
        File fdelete = new File(fiveImageurl);
        if (fdelete.exists()) {
            if (fdelete.delete()) {
                Log.e("printtt", "file Deleted :" + fiveImageurl);
                callBroadCast();
            } else {
                Log.e("printtt", "file not Deleted :" + file_dj_path);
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

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        try {

            synchronized (holder) {
                Draw();
            }   //call a draw method

            camera = Camera.open(); //open a camera

        } catch (Exception e) {

            Log.i("Exception", e.toString());

            return;

        }

        Camera.Parameters param;

        param = camera.getParameters();


        param.setFlashMode(Camera.Parameters.FLASH_MODE_TORCH);

        Display display = ((WindowManager) getSystemService(WINDOW_SERVICE)).getDefaultDisplay();

        if (display.getRotation() == Surface.ROTATION_0) {

            camera.setDisplayOrientation(90);

        }


        camera.setParameters(param);


        try {

            camera.setPreviewDisplay(holder);

            camera.startPreview();

        } catch (Exception e) {


            return;

        }
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        refreshCamera();
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        camera.release();
    }

    public void refreshCamera() {

        if (holder.getSurface() == null) {

            return;

        }


        try {

            camera.stopPreview();

        } catch (Exception e) {


        }


        try {


            camera.setPreviewDisplay(holder);

            camera.startPreview();

        } catch (Exception e) {

        }

    }


    private void oneImage() {
        Log.d("apihit", "1");

        Layout_to_Image layout_to_image;

        Bitmap bitmap;

        layout_to_image = new Layout_to_Image(AddressVerficationDocActivity.this, fl1);

        bitmap = layout_to_image.convert_layout();

        Uri tempUri = getImageUri(getApplicationContext(), bitmap);

        // CALL THIS METHOD TO GET THE ACTUAL PATH
        File finalFile = new File(getRealPathFromURI(tempUri));


        MultipartBody.Part fileToUpload = null;

        String feedbackId = prefManager.getFeedBackId();
        String canId = prefManager.getCandCandId();

        if (compressedImageFile != null) {
            RequestBody mFile = RequestBody.create(MediaType.parse(".jpg"), finalFile);
            fileToUpload = MultipartBody.Part.createFormData("file", finalFile.getName(), mFile);
            RequestBody filename = RequestBody.create(MediaType.parse("text/plain"), finalFile.getName());
        } else {
            fileToUpload = null;
        }
        progressDialog.show();
        Call<UploadObject> fileUpload = uploadService.form2WithOneImage(fileToUpload, canId, feedbackId, currentLat, currentLong, img_1_name, img_2_name, img_3_name, img_4_name, img_5_name, img1_file_name, img2_file_name, img3_file_name, img4_file_name, img5_file_name, autoIncID, operation);

        fileUpload.enqueue(new Callback<UploadObject>() {
            @Override
            public void onResponse(Call<UploadObject> call, retrofit2.Response<UploadObject> response) {
                progressDialog.dismiss();
                UploadObject up = response.body();
                if (up.getResponseCode() == 0) {


                    successAlert();
                    if (!imageurl.equals("")) {
                        deleteOneImage();
                    }


                } else {
                    Toast.makeText(getApplicationContext(), up.getResponseText(), Toast.LENGTH_LONG).show();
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

    private void twoImage() {
        Log.d("apihit", "2");
        Layout_to_Image layout_to_image, layouttoimage1;

        Bitmap bitmap, bitmap1;

        layout_to_image = new Layout_to_Image(AddressVerficationDocActivity.this, fl1);
        layouttoimage1 = new Layout_to_Image(AddressVerficationDocActivity.this, fl2);

        bitmap = layout_to_image.convert_layout();
        bitmap1 = layouttoimage1.convert_layout();

        Uri tempUri = getImageUri(getApplicationContext(), bitmap);

        Uri tempuri1 = getImageUri(getApplicationContext(), bitmap1);

        // CALL THIS METHOD TO GET THE ACTUAL PATH
        File finalFile = new File(getRealPathFromURI(tempUri));

        File finalefile1 = new File(getRealPathFromURI(tempuri1));


        String feedbackId = prefManager.getFeedBackId();
        String canId = prefManager.getCandCandId();
        MultipartBody.Part fileToUpload = null;
        if (compressedImageFile != null) {
            RequestBody mFile = RequestBody.create(MediaType.parse(".jpg"), finalFile);
            fileToUpload = MultipartBody.Part.createFormData("file", finalFile.getName(), mFile);
            RequestBody filename = RequestBody.create(MediaType.parse("text/plain"), finalFile.getName());
        } else {
            fileToUpload = null;
        }


        RequestBody mFile1 = RequestBody.create(MediaType.parse(".jpg"), finalefile1);
        MultipartBody.Part fileToUpload1 = MultipartBody.Part.createFormData("file", finalefile1.getName(), mFile1);
        RequestBody filename1 = RequestBody.create(MediaType.parse("text/plain"), finalefile1.getName());


        progressDialog.show();
        Call<UploadObject> fileUpload = uploadService.form2WithTwoImage(fileToUpload, fileToUpload1, canId, feedbackId, currentLat, currentLong, img_1_name, img_2_name, img_3_name, img_4_name, img_5_name, img1_file_name, img2_file_name, img3_file_name, img4_file_name, img5_file_name, autoIncID, operation);

        fileUpload.enqueue(new Callback<UploadObject>() {
            @Override
            public void onResponse(Call<UploadObject> call, retrofit2.Response<UploadObject> response) {
                progressDialog.dismiss();
                UploadObject up = response.body();
                if (up.getResponseCode() == 0) {
                    successAlert();
                    if (!imageurl.equals("")) {
                        deleteOneImage();
                    }
                    if (!twoImageurl.equals("")) {
                        deleteTwoImage();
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



    private void fourImage() {
        Log.d("apihit", "4");


        Layout_to_Image layout_to_image, layouttoimage1, layouttoimage2, layouttoimage3;

        Bitmap bitmap, bitmap1, bitmap2, bitmap3;

        layout_to_image = new Layout_to_Image(AddressVerficationDocActivity.this, fl1);
        layouttoimage1 = new Layout_to_Image(AddressVerficationDocActivity.this, fl2);
        layouttoimage2 = new Layout_to_Image(AddressVerficationDocActivity.this, fl3);
        layouttoimage3 = new Layout_to_Image(AddressVerficationDocActivity.this, fl4);

        bitmap = layout_to_image.convert_layout();
        bitmap1 = layouttoimage1.convert_layout();
        bitmap2 = layouttoimage2.convert_layout();
        bitmap3 = layouttoimage3.convert_layout();

        Uri tempUri = getImageUri(getApplicationContext(), bitmap);

        Uri tempuri1 = getImageUri(getApplicationContext(), bitmap1);

        Uri tempuri2 = getImageUri(getApplicationContext(), bitmap2);

        Uri tempuri3 = getImageUri(getApplicationContext(), bitmap3);

        // CALL THIS METHOD TO GET THE ACTUAL PATH
        File finalFile = new File(getRealPathFromURI(tempUri));

        File finalefile1 = new File(getRealPathFromURI(tempuri1));

        File finalefile2 = new File(getRealPathFromURI(tempuri2));

        File finalefile3 = new File(getRealPathFromURI(tempuri3));


        MultipartBody.Part fileToUpload = null;
        MultipartBody.Part fileToUpload1 = null;
        MultipartBody.Part fileToUpload2 = null;

        String feedbackId = prefManager.getFeedBackId();
        String canId = prefManager.getCandCandId();
        if (compressedImageFile != null) {
            RequestBody mFile = RequestBody.create(MediaType.parse(".jpg"), finalFile);
            fileToUpload = MultipartBody.Part.createFormData("file", finalFile.getName(), mFile);
            RequestBody filename = RequestBody.create(MediaType.parse("text/plain"), finalFile.getName());
        } else {
            fileToUpload = null;
        }

        if (comTwoImageFile != null) {
            RequestBody mFile1 = RequestBody.create(MediaType.parse(".jpg"), finalefile1);
            fileToUpload1 = MultipartBody.Part.createFormData("file", finalefile1.getName(), mFile1);
            RequestBody filename1 = RequestBody.create(MediaType.parse("text/plain"), finalefile1.getName());
        } else {
            fileToUpload1 = null;
        }
        if (comThreeImageFile != null) {
            RequestBody mFile2 = RequestBody.create(MediaType.parse(".jpg"), finalefile2);
            fileToUpload2 = MultipartBody.Part.createFormData("file", finalefile2.getName(), mFile2);
            RequestBody filename2 = RequestBody.create(MediaType.parse("text/plain"), finalefile2.getName());
        } else {
            fileToUpload2 = null;
        }

        RequestBody mFile3 = RequestBody.create(MediaType.parse(".jpg"), finalefile3);
        MultipartBody.Part fileToUpload3 = MultipartBody.Part.createFormData("file", finalefile3.getName(), mFile3);
        RequestBody filename3 = RequestBody.create(MediaType.parse("text/plain"), finalefile3.getName());


        progressDialog.show();
        Call<UploadObject> fileUpload = uploadService.form2WithFourImage(fileToUpload, fileToUpload1, fileToUpload2, fileToUpload3, canId, feedbackId, currentLat, currentLong, img_1_name, img_2_name, img_3_name, img_4_name, img_5_name, img1_file_name, img2_file_name, img3_file_name, img4_file_name, img5_file_name, autoIncID, operation);

        fileUpload.enqueue(new Callback<UploadObject>() {
            @Override
            public void onResponse(Call<UploadObject> call, retrofit2.Response<UploadObject> response) {
                progressDialog.dismiss();
                UploadObject up = response.body();
                if (up.getResponseCode() == 0) {


                    successAlert();

                    if (!imageurl.equals("")) {
                        deleteOneImage();
                    }
                    if (!twoImageurl.equals("")) {
                        deleteTwoImage();
                    }

                    if (!threeImageurl.equals("")) {
                        deleteThreeImage();
                    }

                    if (!fourImageurl.equals("")) {
                        deleteFourImage();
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

    private void fiveImage() {
        Log.d("apihit", "5");


        Layout_to_Image layout_to_image, layouttoimage1, layouttoimage2, layouttoimage3, layouttoimage4;

        Bitmap bitmap, bitmap1, bitmap2, bitmap3, bitmap4;

        layout_to_image = new Layout_to_Image(AddressVerficationDocActivity.this, fl1);
        layouttoimage1 = new Layout_to_Image(AddressVerficationDocActivity.this, fl2);
        layouttoimage2 = new Layout_to_Image(AddressVerficationDocActivity.this, fl3);
        layouttoimage3 = new Layout_to_Image(AddressVerficationDocActivity.this, fl4);
        layouttoimage4 = new Layout_to_Image(AddressVerficationDocActivity.this, fl5);

        bitmap = layout_to_image.convert_layout();
        bitmap1 = layouttoimage1.convert_layout();
        bitmap2 = layouttoimage2.convert_layout();
        bitmap3 = layouttoimage3.convert_layout();
        bitmap4 = layouttoimage4.convert_layout();

        Uri tempUri = getImageUri(getApplicationContext(), bitmap);

        Uri tempuri1 = getImageUri(getApplicationContext(), bitmap1);

        Uri tempuri2 = getImageUri(getApplicationContext(), bitmap2);

        Uri tempuri3 = getImageUri(getApplicationContext(), bitmap3);

        Uri tempuri4 = getImageUri(getApplicationContext(), bitmap4);

        // CALL THIS METHOD TO GET THE ACTUAL PATH
        File finalFile = new File(getRealPathFromURI(tempUri));

        File finalefile1 = new File(getRealPathFromURI(tempuri1));

        File finalefile2 = new File(getRealPathFromURI(tempuri2));

        File finalefile3 = new File(getRealPathFromURI(tempuri3));

        File finalefile4 = new File(getRealPathFromURI(tempuri4));


        MultipartBody.Part fileToUpload = null;
        MultipartBody.Part fileToUpload1 = null;
        MultipartBody.Part fileToUpload2 = null;
        MultipartBody.Part fileToUpload3 = null;

        String feedbackId = prefManager.getFeedBackId();
        String canId = prefManager.getCandCandId();
        if (compressedImageFile != null) {
            RequestBody mFile = RequestBody.create(MediaType.parse(".jpg"), finalFile);
            fileToUpload = MultipartBody.Part.createFormData("file", finalFile.getName(), mFile);
            RequestBody filename = RequestBody.create(MediaType.parse("text/plain"), finalFile.getName());
        } else {
            fileToUpload = null;
        }

        if (comTwoImageFile != null) {
            RequestBody mFile1 = RequestBody.create(MediaType.parse(".jpg"), finalefile1);
            fileToUpload1 = MultipartBody.Part.createFormData("file", finalefile1.getName(), mFile1);
            RequestBody filename1 = RequestBody.create(MediaType.parse("text/plain"), finalefile1.getName());
        } else {
            fileToUpload1 = null;
        }
        if (comThreeImageFile != null) {
            RequestBody mFile2 = RequestBody.create(MediaType.parse(".jpg"), finalefile2);
            fileToUpload2 = MultipartBody.Part.createFormData("file", finalefile2.getName(), mFile2);
            RequestBody filename2 = RequestBody.create(MediaType.parse("text/plain"), finalefile2.getName());
        } else {
            fileToUpload2 = null;
        }
        if (comFourImageFile != null) {
            RequestBody mFile3 = RequestBody.create(MediaType.parse(".jpg"), finalefile3);
            fileToUpload3 = MultipartBody.Part.createFormData("file", finalefile3.getName(), mFile3);
            RequestBody filename3 = RequestBody.create(MediaType.parse("text/plain"), finalefile3.getName());
        } else {
            fileToUpload3 = null;
        }


        RequestBody mFile4 = RequestBody.create(MediaType.parse(".jpg"), finalefile4);
        MultipartBody.Part fileToUpload4 = MultipartBody.Part.createFormData("file", finalefile4.getName(), mFile4);
        RequestBody filename4 = RequestBody.create(MediaType.parse("text/plain"), finalefile4.getName());


        progressDialog.show();
        Call<UploadObject> fileUpload = uploadService.form2WithFiveImage(fileToUpload, fileToUpload1, fileToUpload2, fileToUpload3, fileToUpload4, canId, feedbackId, currentLat, currentLong, img_1_name, img_2_name, img_3_name, img_4_name, img_5_name, img1_file_name, img2_file_name, img3_file_name, img4_file_name, img5_file_name, autoIncID, operation);

        fileUpload.enqueue(new Callback<UploadObject>() {
            @Override
            public void onResponse(Call<UploadObject> call, retrofit2.Response<UploadObject> response) {
                progressDialog.dismiss();
                UploadObject up = response.body();
                if (up.getResponseCode() == 0) {


                    successAlert();

                    if (!imageurl.equals("")) {
                        deleteOneImage();
                    }
                    if (!twoImageurl.equals("")) {
                        deleteTwoImage();
                    }

                    if (!threeImageurl.equals("")) {
                        deleteThreeImage();
                    }

                    if (!fourImageurl.equals("")) {
                        deleteFourImage();
                    }

                    if (!fiveImageurl.equals("")) {
                        deleteFiveImage();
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

    /*public static void launch(Activity activity)
    {
        Intent ii = new Intent(activity, LongImageCameraActivity.class);
        activity.startActivityForResult(ii, LONG_IMAGE_RESULT_CODE);
    }*/


    private void successAlert() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(AddressVerficationDocActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.succes_alert, null);
        dialogBuilder.setView(dialogView);
        LinearLayout llAddMore = (LinearLayout) dialogView.findViewById(R.id.llAddMore);
        llAddMore.setVisibility(View.GONE);
        TextView tvYes = (TextView) dialogView.findViewById(R.id.tvYes);
        TextView tvNo = (TextView) dialogView.findViewById(R.id.tvNo);
        tvYes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alerDialog1.dismiss();


                Bitmap bitmap = null;
                try {
                    try {

                        jsonObject.put("canName", canName);
                        jsonObject.put("canID", prefManager.getCandidateId());
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                    JSONArray jarr = new JSONArray();
                    jarr.put(jsonObject);
                    //bitmap = CreateImage(jarr, "QR Code");
                    myBitmap = bitmap;
                } catch (Exception e) {
                    //we.printStackTrace();
                }
                if (bitmap != null) {
                    // imageView.setImageBitmap(bitmap);
                    qrCodeAlert(bitmap);
                }
                /*Intent intent = new Intent(PermanentPicActivity.this, PresentAddressActivity.class);
                startActivity(intent);
                finish();*/


            }
        });

        tvNo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(AddressVerficationDocActivity.this, SuccessActivity.class);
                startActivity(intent);
                finish();
                prefManager.saveCIFFlag("2");
            }
        });
        TextView tvSucces = (TextView) dialogView.findViewById(R.id.tvSucces);
        tvSucces.setText("Your Address Details Submitted Successfully ");
        LinearLayout llContinue=(LinearLayout)dialogView.findViewById(R.id.llContinue);

        llContinue.setVisibility(View.VISIBLE);
        llAddMore.setVisibility(View.GONE);
        llContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(getApplicationContext(),CandidateDashboardActivity.class);
                startActivity(intent);
                finish();
            }
        });


        alerDialog1 = dialogBuilder.create();
        alerDialog1.setCancelable(true);
        Window window = alerDialog1.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alerDialog1.show();
    }

    private void qrCodeAlert(final Bitmap bitmap) {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(AddressVerficationDocActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.dialog_qrcode, null);
        dialogBuilder.setView(dialogView);
        ImageView imgQR = (ImageView) dialogView.findViewById(R.id.imgQR);
        imgQR.setImageBitmap(bitmap);
        Button btnShare = (Button) dialogView.findViewById(R.id.btnShare);
        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onClickApp(bitmap);
            }
        });

        Button btnClose = (Button) dialogView.findViewById(R.id.btnClose);
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(AddressVerficationDocActivity.this, CandidateDashboardActivity.class);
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


    public void startNewActivity(Context context, String packageName) {
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(packageName);
        if (intent != null) {
            // We found the activity now start the activity
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } else {
            // Bring user to the market or let them choose an app?
            intent = new Intent(Intent.ACTION_VIEW);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.setData(Uri.parse("market://details?id=" + packageName));
            context.startActivity(intent);
        }
    }


    private String getCompleteAddressString(double LATITUDE, double LONGITUDE) {
        String strAdd = "";
        Geocoder geocoder = new Geocoder(getApplicationContext(), Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(LATITUDE, LONGITUDE, 1);
            if (addresses != null) {
                Address returnedAddress = addresses.get(0);
                StringBuilder strReturnedAddress = new StringBuilder("");

                for (int i = 0; i <= returnedAddress.getMaxAddressLineIndex(); i++) {
                    strReturnedAddress.append(returnedAddress.getAddressLine(i)).append("\n");
                }

                String subLocality=addresses.get(0).getSubLocality();
                String locality=addresses.get(0).getLocality();
                String pincode=addresses.get(0).getPostalCode();

                strAdd = subLocality+" "+locality+" , Pin: "+pincode;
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

    private void getResidanceList() {
        String localurl = AppData.localUrl + "ManageResidentialFeedBackGet?candidateId=" + prefManager.getCandCandId() + "&address_type=Permanent%20Address";
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ManageResidentialFeedBackGet?candidateId=" + prefManager.getCandCandId() + "&address_type=Permanent%20Address";
        Log.d("residancelist", localurl);
        final ProgressDialog progressBar = new ProgressDialog(AddressVerficationDocActivity.this);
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

                                JSONArray responseData = job1.optJSONArray("responseData");
                                for (int i = 0; i == 0; i++) {
                                    JSONObject obj = responseData.getJSONObject(i);
                                    img_1 = obj.optString("img_1");
                                    Log.d("img_1", img_1);
                                    if (!img_1.equals("")) {
                                        imageFlag = 1;
                                        imgeCount = "1";
                                    } else {
                                        imageFlag = 0;
                                    }
                                    llImg2.setVisibility(View.VISIBLE);
                                    llImg3.setVisibility(View.VISIBLE);

                                    llImg5.setVisibility(View.VISIBLE);
                                    if (!img_1.equals("")) {
                                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                        fl1.setVisibility(View.VISIBLE);
                                        llI1.setVisibility(View.GONE);
                                        llT1.setVisibility(View.GONE);
                                        byte[] imageBytes = baos.toByteArray();
                                        imageBytes = Base64.decode(img_1, Base64.DEFAULT);
                                        Bitmap image1 = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                                        imgPic1.setImageBitmap(image1);
                                    } else {
                                        imgPic1.setImageResource(R.drawable.noimage);
                                    }


                                    String img_2 = obj.optString("img_2");
                                    if (!img_2.equals("")) {
                                        fl2.setVisibility(View.VISIBLE);
                                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                        byte[] imageBytes = baos.toByteArray();
                                        imageBytes = Base64.decode(img_2, Base64.DEFAULT);
                                        Bitmap image2 = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                                        imgPic2.setImageBitmap(image2);

                                        llI2.setVisibility(View.GONE);
                                        llT2.setVisibility(View.GONE);
                                    } else {
                                        imgPic2.setImageResource(R.drawable.noimage);
                                    }

                                    String img_3 = obj.optString("img_3");
                                    if (!img_3.equals("")) {
                                        fl3.setVisibility(View.VISIBLE);
                                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                        byte[] imageBytes = baos.toByteArray();
                                        imageBytes = Base64.decode(img_3, Base64.DEFAULT);
                                        Bitmap image3 = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                                        imgPic3.setImageBitmap(image3);

                                        llI3.setVisibility(View.GONE);
                                        llT3.setVisibility(View.GONE);
                                    } else {
                                        imgPic3.setImageResource(R.drawable.noimage);
                                    }

                                    String img_4 = obj.optString("img_4");
                                    if (!img_4.equals("")) {
                                        fl4.setVisibility(View.VISIBLE);
                                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                        byte[] imageBytes = baos.toByteArray();
                                        imageBytes = Base64.decode(img_4, Base64.DEFAULT);
                                        Bitmap image4 = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                                        imgPic4.setImageBitmap(image4);

                                        llI4.setVisibility(View.GONE);
                                        llT4.setVisibility(View.GONE);
                                    } else {
                                        imgPic4.setImageResource(R.drawable.noimage);
                                    }

                                    String img_5 = obj.optString("img_5");
                                    if (!img_5.equals("")) {
                                        fl5.setVisibility(View.VISIBLE);
                                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                        byte[] imageBytes = baos.toByteArray();
                                        imageBytes = Base64.decode(img_5, Base64.DEFAULT);
                                        Bitmap image5 = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                                        imgPic5.setImageBitmap(image5);

                                        llI5.setVisibility(View.GONE);
                                        llT5.setVisibility(View.GONE);
                                    } else {
                                        imgPic5.setImageResource(R.drawable.noimage);
                                    }

                                    address = obj.optString("address").replace("\\\\\\n", "");
                                    Log.d("address", address);
                                    String serverLat = obj.optString("latitude");
                                    String serverLong = obj.optString("longitude");


                                    img_1_name = obj.optString("img_1_name");
                                    if (img_1_name.equals("")) {
                                        operation = "0";
                                    } else {
                                        operation = "1";
                                    }
                                    img_2_name = obj.optString("img_2_name");
                                    img_3_name = obj.optString("img_3_name");
                                    img_4_name = obj.optString("img_4_name");
                                    img_5_name = obj.optString("img_5_name");
                                    img1_file_name = obj.optString("img1_file_name");
                                    img2_file_name = obj.optString("img2_file_name");
                                    img3_file_name = obj.optString("img3_file_name");
                                    img4_file_name = obj.optString("img4_file_name");
                                    img5_file_name = obj.optString("img5_file_name");

                                    String created_on = obj.optString("created_on");
                                    docId = obj.optString("doc_id");
                                    prefManager.savePresentautoIncId(docId);
                                    serverReportStatus = obj.optString("reportStatus");
                                    autoIncID = docId;
                                    p_address = obj.optString("p_address");
                                }
                            } else {
                                imgPic1.setImageResource(R.drawable.noimage);
                                imgPic2.setImageResource(R.drawable.noimage);
                                imgPic3.setImageResource(R.drawable.noimage);
                                imgPic4.setImageResource(R.drawable.noimage);
                                imgPic5.setImageResource(R.drawable.noimage);
                                llImg2.setVisibility(View.GONE);
                                llImg3.setVisibility(View.GONE);

                                llImg5.setVisibility(View.GONE);
                                if (gps.canGetLocation()) {

                                    img_1_name = "";
                                    img_2_name = "";
                                    img_3_name = "";
                                    img_4_name = "";
                                    img_5_name = "";
                                    img1_file_name = "";
                                    img2_file_name = "";
                                    img3_file_name = "";
                                    img4_file_name = "";
                                    img5_file_name = "";


                                } else {

                                    gps.showSettingsAlert();
                                }

                                Date d = new Date();
                                SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a");
                                String currentDateTimeString = sdf.format(d);

                                Date dof = Calendar.getInstance().getTime();


                                SimpleDateFormat df = new SimpleDateFormat("dd-MMM-yyyy");
                                String formattedDate = df.format(dof);

                                date = formattedDate + "  " + currentDateTimeString;
                                tvTime1.setText(date);
                                tvTime2.setText(date);
                                tvTime3.setText(date);
                                tvTime4.setText(date);
                                tvTime5.setText(date);
                                operation = "0";
                                autoIncID = prefManager.getPermamnentautoIncId();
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

                                JSONArray responseData = job1.optJSONArray("responseData");
                                for (int i = 0; i == 0; i++) {
                                    JSONObject obj = responseData.getJSONObject(i);
                                    img_1 = obj.optString("img_1");
                                    Log.d("img_1", img_1);
                                    if (!img_1.equals("")) {
                                        imageFlag = 1;
                                        imgeCount = "1";
                                    } else {
                                        imageFlag = 0;
                                    }
                                    llImg2.setVisibility(View.VISIBLE);
                                    llImg3.setVisibility(View.VISIBLE);

                                    llImg5.setVisibility(View.VISIBLE);
                                    if (!img_1.equals("")) {
                                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                        fl1.setVisibility(View.VISIBLE);
                                        llI1.setVisibility(View.GONE);
                                        llT1.setVisibility(View.GONE);
                                        byte[] imageBytes = baos.toByteArray();
                                        imageBytes = Base64.decode(img_1, Base64.DEFAULT);
                                        Bitmap image1 = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                                        imgPic1.setImageBitmap(image1);
                                    } else {
                                        imgPic1.setImageResource(R.drawable.noimage);
                                    }


                                    String img_2 = obj.optString("img_2");
                                    if (!img_2.equals("")) {
                                        fl2.setVisibility(View.VISIBLE);
                                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                        byte[] imageBytes = baos.toByteArray();
                                        imageBytes = Base64.decode(img_2, Base64.DEFAULT);
                                        Bitmap image2 = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                                        imgPic2.setImageBitmap(image2);

                                        llI2.setVisibility(View.GONE);
                                        llT2.setVisibility(View.GONE);
                                    } else {
                                        imgPic2.setImageResource(R.drawable.noimage);
                                    }

                                    String img_3 = obj.optString("img_3");
                                    if (!img_3.equals("")) {
                                        fl3.setVisibility(View.VISIBLE);
                                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                        byte[] imageBytes = baos.toByteArray();
                                        imageBytes = Base64.decode(img_3, Base64.DEFAULT);
                                        Bitmap image3 = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                                        imgPic3.setImageBitmap(image3);

                                        llI3.setVisibility(View.GONE);
                                        llT3.setVisibility(View.GONE);
                                    } else {
                                        imgPic3.setImageResource(R.drawable.noimage);
                                    }


                                    String img_4 = obj.optString("img_4");
                                    if (!img_4.equals("")) {
                                        fl4.setVisibility(View.VISIBLE);
                                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                        byte[] imageBytes = baos.toByteArray();
                                        imageBytes = Base64.decode(img_4, Base64.DEFAULT);
                                        Bitmap image4 = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                                        imgPic4.setImageBitmap(image4);

                                        llI4.setVisibility(View.GONE);
                                        llT4.setVisibility(View.GONE);
                                    } else {
                                        imgPic4.setImageResource(R.drawable.noimage);
                                    }

                                    String img_5 = obj.optString("img_5");
                                    if (!img_5.equals("")) {
                                        fl5.setVisibility(View.VISIBLE);
                                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                        byte[] imageBytes = baos.toByteArray();
                                        imageBytes = Base64.decode(img_5, Base64.DEFAULT);
                                        Bitmap image5 = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                                        imgPic5.setImageBitmap(image5);

                                        llI5.setVisibility(View.GONE);
                                        llT5.setVisibility(View.GONE);
                                    } else {
                                        imgPic5.setImageResource(R.drawable.noimage);
                                    }

                                    address = obj.optString("address").replace("\\\\\\n", "");
                                    Log.d("address", address);
                                    String serverLat = obj.optString("latitude");
                                    String serverLong = obj.optString("longitude");


                                    img_1_name = obj.optString("img_1_name");
                                    if (img_1_name.equals("")) {
                                        operation = "0";
                                    } else {
                                        operation = "1";
                                    }
                                    img_2_name = obj.optString("img_2_name");
                                    img_3_name = obj.optString("img_3_name");
                                    img_4_name = obj.optString("img_4_name");
                                    img_5_name = obj.optString("img_5_name");
                                    img1_file_name = obj.optString("img1_file_name");
                                    img2_file_name = obj.optString("img2_file_name");
                                    img3_file_name = obj.optString("img3_file_name");
                                    img4_file_name = obj.optString("img4_file_name");
                                    img5_file_name = obj.optString("img5_file_name");


                                    String created_on = obj.optString("created_on");
                                    docId = obj.optString("doc_id");
                                    prefManager.savePresentautoIncId(docId);
                                    serverReportStatus = obj.optString("reportStatus");
                                    autoIncID = docId;
                                    p_address = obj.optString("p_address");


                                }


                            } else {
                                imgPic1.setImageResource(R.drawable.noimage);
                                imgPic2.setImageResource(R.drawable.noimage);
                                imgPic3.setImageResource(R.drawable.noimage);
                                imgPic4.setImageResource(R.drawable.noimage);
                                imgPic5.setImageResource(R.drawable.noimage);
                                llImg2.setVisibility(View.GONE);
                                llImg3.setVisibility(View.GONE);

                                llImg5.setVisibility(View.GONE);
                                if (gps.canGetLocation()) {

                                    img_1_name = "";
                                    img_2_name = "";
                                    img_3_name = "";
                                    img_4_name = "";
                                    img_5_name = "";
                                    img1_file_name = "";
                                    img2_file_name = "";
                                    img3_file_name = "";
                                    img4_file_name = "";
                                    img5_file_name = "";


                                } else {

                                    gps.showSettingsAlert();
                                }

                                Date d = new Date();
                                SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a");
                                String currentDateTimeString = sdf.format(d);

                                Date dof = Calendar.getInstance().getTime();


                                SimpleDateFormat df = new SimpleDateFormat("dd-MMM-yyyy");
                                String formattedDate = df.format(dof);

                                date = formattedDate + "  " + currentDateTimeString;
                                tvTime1.setText(date);
                                tvTime2.setText(date);
                                tvTime3.setText(date);
                                tvTime4.setText(date);
                                tvTime5.setText(date);
                                operation = "0";
                                autoIncID = prefManager.getPermamnentautoIncId();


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
        RequestQueue requestQueue = Volley.newRequestQueue(getApplicationContext());
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                MY_SOCKET_TIMEOUT_MS,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));*/

    }

    private void showInternetAlert() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(AddressVerficationDocActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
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


    public Uri getImageUri(Context inContext, Bitmap inImage) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        inImage.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
        //String path = MediaStore.Images.Media.insertImage(inContext.getContentResolver(), inImage, "out", null);
        String path = MediaStore.Images.Media.insertImage(inContext.getContentResolver(), inImage, "IMG_" + Calendar.getInstance().getTime(), null);
        return Uri.parse(path);
    }

    public String getRealPathFromURI(Uri uri) {
        Cursor cursor = getContentResolver().query(uri, null, null, null, null);
        cursor.moveToFirst();
        int idx = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA);
        return cursor.getString(idx);
    }

    private void canOrNot() {
        if (prefManager.getUserRole().equals("candidate")) {
            if (image1 == 1 && image2 == 1 && image3 == 1) {

              //  threeImage();
                if (addharImage.equals("1")){
                    docSubmit();
                }else {
                    docSubmit3();
                }
            } else {
                Toast.makeText(AddressVerficationDocActivity.this, "First three images are mandatory", Toast.LENGTH_LONG).show();
            }

        } else {
            if (imageFlag == 1) {
                //delete image
                if (imgeCount.equals("1")) {
                    oneImage();
                } else if (imgeCount.equals("2")) {
                    twoImage();
                } else if (imgeCount.equals("3")) {
                    threeImage();
                } else if (imgeCount.equals("4")) {
                    fourImage();
                } else if (imgeCount.equals("5")) {
                    fiveImage();
                }

            } else {
                Toast.makeText(getApplicationContext(), "Please upload atleast one Image", Toast.LENGTH_LONG).show();
            }
        }
    }


    /*public Bitmap CreateImage(JSONArray message, String type) *//*throws WriterException*//* {

        BitMatrix bitMatrix = null;

       // BitMatrix bitMatrix = new MultiFormatWriter().encode(message, BarcodeFormat.QR_CODE, size, size);
        switch (type) {
            case "QR Code":
                bitMatrix = new MultiFormatWriter().encode(String.valueOf(message), BarcodeFormat.QR_CODE, size, size);
                break;

        }
        int width = bitMatrix.getWidth();
        int height = bitMatrix.getHeight();
        int[] pixels = new int[width * height];
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (bitMatrix.get(j, i)) {
                    pixels[i * width + j] = 0xff000000;
                } else {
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


    private void galleryIntent() {
        Intent openGalleryIntent = new Intent(Intent.ACTION_PICK);
        openGalleryIntent.setType("image/*");
        startActivityForResult(openGalleryIntent, GALLERY_REQUEST);
    }

    private void galleryIntent_2() {
        Intent openGalleryIntent = new Intent(Intent.ACTION_PICK);
        openGalleryIntent.setType("image/*");
        startActivityForResult(openGalleryIntent, GALLERY_REQUEST_2);
    }
    private void threeImage() {
        Log.d("apihit", "3");
        String canId;

        Layout_to_Image layout_to_image, layouttoimage1, layouttoimage2;

        Bitmap bitmap, bitmap1, bitmap2;

        layout_to_image = new Layout_to_Image(AddressVerficationDocActivity.this, fl1);
        layouttoimage1 = new Layout_to_Image(AddressVerficationDocActivity.this, fl2);
        layouttoimage2 = new Layout_to_Image(AddressVerficationDocActivity.this, fl3);

        bitmap = layout_to_image.convert_layout();
        bitmap1 = layouttoimage1.convert_layout();
        bitmap2 = layouttoimage2.convert_layout();

        Uri tempUri = getImageUri(getApplicationContext(), bitmap);

        Uri tempuri1 = getImageUri(getApplicationContext(), bitmap1);

        Uri tempuri2 = getImageUri(getApplicationContext(), bitmap2);

        // CALL THIS METHOD TO GET THE ACTUAL PATH
        File finalFile = new File(getRealPathFromURI(tempUri));

        File finalefile1 = new File(getRealPathFromURI(tempuri1));

        File finalefile2 = new File(getRealPathFromURI(tempuri2));


        MultipartBody.Part fileToUpload ;
        MultipartBody.Part fileToUpload1;

        String feedbackId = prefManager.getFeedBackId();
        if (prefManager.getUserRole().equals("candidate")) {
            canId = prefManager.getCandidateId();
        } else {
            canId = prefManager.getCandCandId();
        }


        RequestBody mFile = RequestBody.create(MediaType.parse(".jpg"), finalFile);
        fileToUpload = MultipartBody.Part.createFormData("file", finalFile.getName(), mFile);
        RequestBody filename = RequestBody.create(MediaType.parse("text/plain"), finalFile.getName());


        RequestBody mFile1 = RequestBody.create(MediaType.parse(".jpg"), finalefile1);
        fileToUpload1 = MultipartBody.Part.createFormData("file", finalefile1.getName(), mFile1);
        RequestBody filename1 = RequestBody.create(MediaType.parse("text/plain"), finalefile1.getName());

        RequestBody mFile2 = RequestBody.create(MediaType.parse(".jpg"), finalefile2);
        MultipartBody.Part fileToUpload2 = MultipartBody.Part.createFormData("file", finalefile2.getName(), mFile2);
        RequestBody filename2 = RequestBody.create(MediaType.parse("text/plain"), finalefile2.getName());


        progressDialog.show();
        Call<UploadObject> fileUpload = uploadService.form2WithThreeImage(fileToUpload, fileToUpload1, fileToUpload2, canId, feedbackId, currentLat, currentLong, img_1_name, img_2_name, img_3_name, img_4_name, img_5_name, img1_file_name, img2_file_name, img3_file_name, img4_file_name, img5_file_name, autoIncID, operation);

        fileUpload.enqueue(new Callback<UploadObject>() {
            @Override
            public void onResponse(Call<UploadObject> call, retrofit2.Response<UploadObject> response) {
                progressDialog.dismiss();
                UploadObject up = response.body();
                if (up.getResponseCode() == 0) {


                    successAlert();

                    if (!imageurl.equals("")) {
                        deleteOneImage();
                    }
                    if (!twoImageurl.equals("")) {
                        deleteTwoImage();
                    }

                    if (!threeImageurl.equals("")) {
                        deleteThreeImage();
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
    private void docSubmit() {
        final ProgressDialog progressDialog = new ProgressDialog(AddressVerficationDocActivity.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();
        Layout_to_Image layout_to_image, layouttoimage1, layouttoimage2, layouttoimage3;

        Bitmap bitmap, bitmap1, bitmap2, bitmap3;

        layout_to_image = new Layout_to_Image(AddressVerficationDocActivity.this, fl1);
        layouttoimage1 = new Layout_to_Image(AddressVerficationDocActivity.this, fl2);
        layouttoimage2 = new Layout_to_Image(AddressVerficationDocActivity.this, fl3);
        layouttoimage3 = new Layout_to_Image(AddressVerficationDocActivity.this, fl4);

        bitmap = layout_to_image.convert_layout();
        bitmap1 = layouttoimage1.convert_layout();
        bitmap2 = layouttoimage2.convert_layout();
        bitmap3 = layouttoimage3.convert_layout();

        Uri tempUri = getImageUri(getApplicationContext(), bitmap);

        Uri tempuri1 = getImageUri(getApplicationContext(), bitmap1);

        Uri tempuri2 = getImageUri(getApplicationContext(), bitmap2);

        Uri tempuri3 = getImageUri(getApplicationContext(), bitmap3);

        // CALL THIS METHOD TO GET THE ACTUAL PATH
        File finalFile = new File(getRealPathFromURI(tempUri));

        File finalefile1 = new File(getRealPathFromURI(tempuri1));

        File finalefile2 = new File(getRealPathFromURI(tempuri2));


        finalefile3 = new File(getRealPathFromURI(tempuri3));




        AndroidNetworking.upload("https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ResidenceFeedbackSupportingCandidate")
                .addMultipartParameter("Candidateid", prefManager.getCandidateId())
                .addMultipartParameter("ResidanceFeedbackId", prefManager.getFeedBackId())
                .addMultipartParameter("latitude", currentLat)
                .addMultipartParameter("longitude", currentLong)
                .addMultipartParameter("img_1_name", img_1_name)
                .addMultipartParameter("img_2_name", img_2_name)
                .addMultipartParameter("img_3_name", img_3_name)
                .addMultipartParameter("img_4_name", img_4_name)
                .addMultipartParameter("img_5_name", img_5_name)
                .addMultipartParameter("img_1", img1_file_name)
                .addMultipartParameter("img_2", img2_file_name)
                .addMultipartParameter("img_3", img3_file_name)
                .addMultipartParameter("img_4", img4_file_name)
                .addMultipartParameter("img_5", img5_file_name)
                .addMultipartParameter("ResidanceFeedbackAutoId", autoIncID)
                .addMultipartParameter("operation", operation)
                .addMultipartFile("image1",finalFile)
                .addMultipartFile("image2",finalefile1)
                .addMultipartFile("image3",finalefile2)
                .addMultipartFile("image4",finalefile3)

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
                if (s1.equals("0")) {

                    successAlert();
                    prefManager.saveDocSubmitFlag("1");
                    prefManager.saveAddressFormSubmitFlag("0");

                }

            }

            @Override
            public void onError(ANError anError) {
                progressDialog.dismiss();
                Log.i("onError", String.valueOf(anError));
            }
        });


    }

    private void docSubmit3() {
        final ProgressDialog progressDialog = new ProgressDialog(AddressVerficationDocActivity.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();
        Layout_to_Image layout_to_image, layouttoimage1, layouttoimage2, layouttoimage3;

        Bitmap bitmap, bitmap1, bitmap2, bitmap3;

        layout_to_image = new Layout_to_Image(AddressVerficationDocActivity.this, fl1);
        layouttoimage1 = new Layout_to_Image(AddressVerficationDocActivity.this, fl2);
        layouttoimage2 = new Layout_to_Image(AddressVerficationDocActivity.this, fl3);
        layouttoimage3 = new Layout_to_Image(AddressVerficationDocActivity.this, fl4);

        bitmap = layout_to_image.convert_layout();
        bitmap1 = layouttoimage1.convert_layout();
        bitmap2 = layouttoimage2.convert_layout();
        bitmap3 = layouttoimage3.convert_layout();

        Uri tempUri = getImageUri(getApplicationContext(), bitmap);

        Uri tempuri1 = getImageUri(getApplicationContext(), bitmap1);

        Uri tempuri2 = getImageUri(getApplicationContext(), bitmap2);

        Uri tempuri3 = getImageUri(getApplicationContext(), bitmap3);

        // CALL THIS METHOD TO GET THE ACTUAL PATH
        File finalFile = new File(getRealPathFromURI(tempUri));

        File finalefile1 = new File(getRealPathFromURI(tempuri1));

        File finalefile2 = new File(getRealPathFromURI(tempuri2));





        AndroidNetworking.upload("https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ResidenceFeedbackSupportingCandidate")
                .addMultipartParameter("Candidateid", prefManager.getCandidateId())
                .addMultipartParameter("ResidanceFeedbackId", prefManager.getFeedBackId())
                .addMultipartParameter("latitude", currentLat)
                .addMultipartParameter("longitude", currentLong)
                .addMultipartParameter("img_1_name", img_1_name)
                .addMultipartParameter("img_2_name", img_2_name)
                .addMultipartParameter("img_3_name", img_3_name)
                .addMultipartParameter("img_4_name", img_4_name)
                .addMultipartParameter("img_5_name", img_5_name)
                .addMultipartParameter("img_1", img1_file_name)
                .addMultipartParameter("img_2", img2_file_name)
                .addMultipartParameter("img_3", img3_file_name)
                .addMultipartParameter("img_4", img4_file_name)
                .addMultipartParameter("img_5", img5_file_name)
                .addMultipartParameter("ResidanceFeedbackAutoId", autoIncID)
                .addMultipartParameter("operation", operation)
                .addMultipartFile("image1",finalFile)
                .addMultipartFile("image2",finalefile1)
                .addMultipartFile("image3",finalefile2)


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
                if (s1.equals("0")) {

                    successAlert();
                    prefManager.saveDocSubmitFlag("1");
                    prefManager.saveAddressFormSubmitFlag("0");

                }

            }

            @Override
            public void onError(ANError anError) {
                progressDialog.dismiss();
                Log.i("onError", String.valueOf(anError));
            }
        });


    }



    private void selectImageForFirst() {
        final CharSequence[] items = {"Default Camera", "Custom Camera"
               };
        AlertDialog.Builder builder = new AlertDialog.Builder(AddressVerficationDocActivity.this);
        builder.setTitle("Add Photo!");
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int item) {
                boolean result = FamilyMemberDetailsActivity.Utility.checkPermission(AddressVerficationDocActivity.this);
                if (items[item].equals("Default Camera")) {
                    //cameraIntent1();
                    AndroidXCameraActivity.launch(AddressVerficationDocActivity.this,CAMERA_REQUEST);
                } else if (items[item].equals("Custom Camera")) {
                    //LongImageCameraActivity.launch(AddressVerficationDocActivity.this);
                    //cameraIntent(DEFAULT_CAMERA_REQUEST);
                    cameraIntent1();
                }
            }
        });
        builder.show();
    }
    private void selectImageFour() {
        final CharSequence[] items = {"Default Camera", "Custom Camera"};
        AlertDialog.Builder builder = new AlertDialog.Builder(AddressVerficationDocActivity.this);
        builder.setTitle("Add Photo!");
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int item) {
                boolean result = FamilyMemberDetailsActivity.Utility.checkPermission(AddressVerficationDocActivity.this);
                if (items[item].equals("Default Camera")) {
                        /*cameraIntent5();
                        Intent intent = new Intent(AddressVerficationDocActivity.this, AndroidXCameraActivity.class);
                        startActivity(intent);*/
                    AndroidXCameraActivity.launch(AddressVerficationDocActivity.this,CAMERA_REQUEST4);
                } else if (items[item].equals("Custom Camera")) {
                        //LongImageFrontCameraActivity.launch(AddressVerficationDocActivity.this);
                    //cameraIntent(DEFAULT_CAMERA_REQUEST4);
                    cameraIntent5();

                }
            }
        });
        builder.show();
    }
    private void selectImageThree() {
        final CharSequence[] items = {"Default Camera", "Custom Camera","Gallery"};
        AlertDialog.Builder builder = new AlertDialog.Builder(AddressVerficationDocActivity.this);
        builder.setTitle("Add Photo!");
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int item) {
                boolean result = FamilyMemberDetailsActivity.Utility.checkPermission(AddressVerficationDocActivity.this);
                if (items[item].equals("Default Camera")) {


                        //cameraIntent4();
                    AndroidXCameraActivity.launch(AddressVerficationDocActivity.this,CAMERA_REQUEST3);
                } else if (items[item].equals("Custom Camera")) {


                        //LongImageCameraActivity.launchThree(AddressVerficationDocActivity.this);
                    //cameraIntent(DEFAULT_CAMERA_REQUEST3);
                    cameraIntent4();
                }else if (items[item].equals("Gallery")){
                    galleryIntent_2();
                }
            }
        });
        builder.show();
    }

    private void selectImageScnd() {
        final CharSequence[] items = {"Default Camera", "Custom Camera","Gallery"};
        AlertDialog.Builder builder = new AlertDialog.Builder(AddressVerficationDocActivity.this);
        builder.setTitle("Add Photo!");
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int item) {
                boolean result = FamilyMemberDetailsActivity.Utility.checkPermission(AddressVerficationDocActivity.this);
                if (items[item].equals("Default Camera")) {


                     //   cameraIntent2();
                    AndroidXCameraActivity.launch(AddressVerficationDocActivity.this,CAMERA_REQUEST1);
                } else if (items[item].equals("Custom Camera")) {


                    //LongImageCameraActivity.launchTwo(AddressVerficationDocActivity.this);
                    cameraIntent2();
                    //cameraIntent(DEFAULT_CAMERA_REQUEST1);
                } else if (items[item].equals("Gallery")){
                    galleryIntent();
                }
            }
        });
        builder.show();
    }

    private void docHouseImageUpload() {
        //btnHouse.setEnabled(false);
        final ProgressDialog progressDialog = new ProgressDialog(AddressVerficationDocActivity.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();
        /*Layout_to_Image layout_to_image, layouttoimage1, layouttoimage2, layouttoimage3;

        Bitmap bitmap, bitmap1, bitmap2, bitmap3;

        layout_to_image = new Layout_to_Image(AddressVerficationDocActivity.this, fl1);

        bitmap = layout_to_image.convert_layout();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);

        Uri tempUri = getImageUri(getApplicationContext(), bitmap);


        // CALL THIS METHOD TO GET THE ACTUAL PATH
        File finalFile = new File(getRealPathFromURI(tempUri));*/
        AndroidNetworking.upload(Api.sSaveAddressDocs)
                .addMultipartParameter("Candidateid", prefManager.getLoginId())
                .addMultipartParameter("ResidanceFeedbackId", prefManager.getFeedBackId())
                .addMultipartParameter("img_1_name", "House Image")
                .addMultipartFile("img_1",compressHouseFile)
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
                        Log.e(TAG,"HOUSE_IMAGE: "+response);
                        JSONObject ob = response;
                        String s1 = ob.optString("responseCode");
                        boolean responseStatus=ob.optBoolean("responseStatus");
                        String responseText=ob.optString("responseText");
                        if (responseStatus) {
                            autoIncid=prefManager.getFeedBackId();
                            String responseData=ob.optString("responseData");
                            houseId=responseData;
                            //btnHouse.setEnabled(true);
                            //llImg2.setVisibility(View.VISIBLE);
                            houseImage=1;
                            //btnHouse.setVisibility(View.GONE);
                            getDoc();
                            Toast.makeText(getApplicationContext(),"House Image has been saved successfully",Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(getApplicationContext(),"Sorry! data not saved.",Toast.LENGTH_LONG).show();
                            showDialogForHouse(responseText);
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressDialog.dismiss();
                        showDialogForSelfie("OOps!Unable to save Document.Pease Check Internet Connection");
                        Log.i(TAG,"HOUSE_IMAGE_onError"+anError);
                    }
                });














        /*AndroidNetworking.upload("https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ResidentialDocs/SaveAddressDocs")
                .addMultipartParameter("Candidateid", prefManager.getCandidateId())
                .addMultipartParameter("ResidanceFeedbackId", prefManager.getFeedBackId())
                .addMultipartParameter("img_1_name", "House Image")
                .addMultipartFile("img_1",compressHouseFile)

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
                boolean responseStatus=ob.optBoolean("responseStatus");
                String responseText=ob.optString("responseText");
                if (responseStatus) {

                    autoIncid=prefManager.getFeedBackId();
                    String responseData=ob.optString("responseData");
                    houseId=responseData;

                    btnHouse.setEnabled(true);
                    llImg2.setVisibility(View.VISIBLE);
                    houseImage=1;
                    btnHouse.setVisibility(View.GONE);
                    Toast.makeText(getApplicationContext(),"House Image has been saved successfully",Toast.LENGTH_LONG).show();

                }else {
                    Toast.makeText(getApplicationContext(),"Sorry! data not saved.",Toast.LENGTH_LONG).show();
                    showDialogForHouse(responseText);
                }

            }

            @Override
            public void onError(ANError anError) {
                progressDialog.dismiss();
                showDialogForHouse("OOPS! Unable to save Document.Please check Internet connection");
                Log.i("onError", String.valueOf(anError));
            }
        });*/
    }

    private void docIdProofIamgeUpload() {
        //btnAddressproof.setEnabled(false);
        final ProgressDialog progressDialog = new ProgressDialog(AddressVerficationDocActivity.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();
       /* Layout_to_Image layout_to_image;

        Bitmap bitmap;

        layout_to_image = new Layout_to_Image(AddressVerficationDocActivity.this, fl2);

        bitmap = layout_to_image.convert_layout();

        Uri tempUri = getImageUri(getApplicationContext(), bitmap);


        // CALL THIS METHOD TO GET THE ACTUAL PATH
        File finalFile = new File(getRealPathFromURI(tempUri));*/


        AndroidNetworking.upload(Api.sSaveAddressDocs)
                .addMultipartParameter("Candidateid", prefManager.getLoginId())
                .addMultipartParameter("ResidanceFeedbackId", prefManager.getFeedBackId())
                .addMultipartParameter("img_1_name", "Addressproof Image")
                .addMultipartFile("img_1",compressIdProofFile)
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
                        Log.e(TAG,"ID_PROOF_IMAGE: "+response);
                        JSONObject ob = response;
                        boolean responseStatus=ob.optBoolean("responseStatus");
                        String responseText=ob.optString("responseText");
                        if (responseStatus) {

                            autoIncid=prefManager.getFeedBackId();
                            String responseData=ob.optString("responseData");
                            addressproofId=responseData;
                            //btnAddressproof.setEnabled(true);
                            //llImg4.setVisibility(View.VISIBLE);
                            llSubmit.setVisibility(View.VISIBLE);
                            idProofImage=1;
                            //btnAddressproof.setVisibility(View.GONE);
                            getDoc();
                            Toast.makeText(getApplicationContext(),"Address Proof Image has been saved successfully",Toast.LENGTH_LONG).show();

                        }else {
                            showDialogForAddressproof(responseText);
                            Toast.makeText(getApplicationContext(),"Sorry! data not saved.",Toast.LENGTH_LONG).show();

                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressDialog.dismiss();
                        showDialogForSelfie("OOps!Unable to save Document.Pease Check Internet Connection");
                        Log.i(TAG,"ID_PROOF_IMAGE_onError"+anError);
                    }
                });


        /*AndroidNetworking.upload("https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ResidentialDocs/SaveAddressDocs")
                .addMultipartParameter("Candidateid", prefManager.getCandidateId())
                .addMultipartParameter("ResidanceFeedbackId", prefManager.getFeedBackId())
                .addMultipartParameter("img_1_name", "Addressproof Image")
                .addMultipartFile("img_1",compressIdProofFile)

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
                boolean responseStatus=ob.optBoolean("responseStatus");
                String responseText=ob.optString("responseText");
                if (responseStatus) {

                    autoIncid=prefManager.getFeedBackId();
                    String responseData=ob.optString("responseData");
                    addressproofId=responseData;
                    btnAddressproof.setEnabled(true);
                    llImg4.setVisibility(View.VISIBLE);
                    llSubmit.setVisibility(View.VISIBLE);
                    idProofImage=1;
                    btnAddressproof.setVisibility(View.GONE);
                    Toast.makeText(getApplicationContext(),"Address Proof Image has been saved successfully",Toast.LENGTH_LONG).show();

                }else {
                    showDialogForAddressproof(responseText);
                    Toast.makeText(getApplicationContext(),"Sorry! data not saved.",Toast.LENGTH_LONG).show();

                }

            }

            @Override
            public void onError(ANError anError) {
                progressDialog.dismiss();
                showDialogForAddressproof("OOPS!Unable to save Document.Please check Internet Connection");
                Log.i("onError", String.valueOf(anError));
            }
        });*/

    }

    private void docAadharImageUpload() {
        //btnAadhar.setEnabled(false);
        final ProgressDialog progressDialog = new ProgressDialog(AddressVerficationDocActivity.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();
       /* Layout_to_Image layout_to_image;

        Bitmap bitmap;

        layout_to_image = new Layout_to_Image(AddressVerficationDocActivity.this, fl4);

        bitmap = layout_to_image.convert_layout();

        Uri tempUri = getImageUri(getApplicationContext(), bitmap);


        // CALL THIS METHOD TO GET THE ACTUAL PATH
        File finalFile = new File(getRealPathFromURI(tempUri));*/

        AndroidNetworking.upload(Api.sSaveAddressDocs)
                .addMultipartParameter("Candidateid", prefManager.getLoginId())
                .addMultipartParameter("ResidanceFeedbackId", prefManager.getFeedBackId())
                .addMultipartParameter("img_1_name", "Aadhar Image")
                .addMultipartFile("img_1",compressAadharFile)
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
                        Log.e(TAG,"AADHAAR_IMAGE: "+response);
                        JSONObject ob = response;
                        boolean responseStatus=ob.optBoolean("responseStatus");
                        String responseText=ob.optString("responseText");
                        if (responseStatus) {

                            autoIncid=prefManager.getFeedBackId();
                            String responseData=ob.optString("responseData");
                            AadharId=responseData;
                            //btnAadhar.setEnabled(true);
                            llSubmit.setVisibility(View.VISIBLE);
                            addharImage="1";
                            isUploadedFileSectionIsVisible();
                            //btnAadhar.setVisibility(View.GONE);
                            getDoc();
                            Toast.makeText(getApplicationContext(),"Additional Document Image has been saved successfully",Toast.LENGTH_LONG).show();

                        }else {
                            showDialogForAadhhar(responseText);
                            Toast.makeText(getApplicationContext(),"Sorry! data not saved.",Toast.LENGTH_LONG).show();

                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressDialog.dismiss();
                        showDialogForSelfie("OOps!Unable to save Document.Pease Check Internet Connection");
                        Log.i(TAG,"AADHAAR_IMAGE_IMAGE_onError"+anError);
                    }
                });


        /*AndroidNetworking.upload("https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ResidentialDocs/SaveAddressDocs")
                .addMultipartParameter("Candidateid", prefManager.getCandidateId())
                .addMultipartParameter("ResidanceFeedbackId", prefManager.getFeedBackId())
                .addMultipartParameter("img_1_name", "Aadhar Image")
                .addMultipartFile("img_1",compressAadharFile)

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
                boolean responseStatus=ob.optBoolean("responseStatus");
                String responseText=ob.optString("responseText");
                if (responseStatus) {

                    autoIncid=prefManager.getFeedBackId();
                    String responseData=ob.optString("responseData");
                    AadharId=responseData;
                    btnAadhar.setEnabled(true);
                    llSubmit.setVisibility(View.VISIBLE);
                    addharImage="1";
                    btnAadhar.setVisibility(View.GONE);
                    Toast.makeText(getApplicationContext(),"Aadhar card front side Image has been saved successfully",Toast.LENGTH_LONG).show();

                }else {
                    showDialogForAadhhar(responseText);
                    Toast.makeText(getApplicationContext(),"Sorry! data not saved.",Toast.LENGTH_LONG).show();

                }

            }

            @Override
            public void onError(ANError anError) {
                progressDialog.dismiss();
                showDialogForAadhhar("OOPS! Unable to save Document.Please Check Internet Connection");
                Log.i("onError", String.valueOf(anError));
            }
        });*/
    }

    private void docSelfieIamgeUpload() {
        //btnSelfie.setEnabled(false);
        final ProgressDialog progressDialog = new ProgressDialog(AddressVerficationDocActivity.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();
      /*  Layout_to_Image layout_to_image;

        Bitmap bitmap;

        layout_to_image = new Layout_to_Image(AddressVerficationDocActivity.this, fl3);

        bitmap = layout_to_image.convert_layout();

        Uri tempUri = getImageUri(getApplicationContext(), bitmap);


        // CALL THIS METHOD TO GET THE ACTUAL PATH
        File finalFile = new File(getRealPathFromURI(tempUri));*/
        //

        AndroidNetworking.upload(Api.sSaveAddressDocs)
                .addMultipartParameter("Candidateid", prefManager.getLoginId())
                .addMultipartParameter("ResidanceFeedbackId", prefManager.getFeedBackId())
                .addMultipartParameter("img_1_name", "Selfie Image")
                .addMultipartFile("img_1",compressSelfieFile)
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
                        Log.e(TAG,"SELFIE_IMAGE: "+response);
                        JSONObject ob = response;
                        boolean responseStatus=ob.optBoolean("responseStatus");
                        String responseText=ob.optString("responseText");
                        if (responseStatus) {

                            autoIncid=prefManager.getFeedBackId();
                            String responseData=ob.optString("responseData");
                            selfieId=responseData;
                            /*btnSelfie.setEnabled(true);
                            llImg1.setVisibility(View.VISIBLE);
                            btnSelfie.setVisibility(View.GONE);*/
                            selfieImage=1;
                            getDoc();
                            Toast.makeText(getApplicationContext(),"Selfie Image has been saved successfully",Toast.LENGTH_LONG).show();

                        }else {
                            showDialogForSelfie(responseText);
                            Toast.makeText(getApplicationContext(),"Sorry! data not saved.",Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressDialog.dismiss();
                        showDialogForSelfie("OOps!Unable to save Document.Please Check Internet Connection");
                        Log.i(TAG,"SELFIE_IMAGE_onError"+anError);
                    }
                });


        /*AndroidNetworking.upload("https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ResidentialDocs/SaveAddressDocs")
                .addMultipartParameter("Candidateid", prefManager.getCandidateId())
                .addMultipartParameter("ResidanceFeedbackId", prefManager.getFeedBackId())
                .addMultipartParameter("img_1_name", "Selfie Image")
                .addMultipartFile("img_1",compressSelfieFile)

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
                boolean responseStatus=ob.optBoolean("responseStatus");
                String responseText=ob.optString("responseText");
                if (responseStatus) {

                    autoIncid=prefManager.getFeedBackId();
                    String responseData=ob.optString("responseData");
                    selfieId=responseData;
                    btnSelfie.setEnabled(true);
                    llImg1.setVisibility(View.VISIBLE);
                    btnSelfie.setVisibility(View.GONE);
                    selfieImage=1;
                    Toast.makeText(getApplicationContext(),"Selfie Image has been saved successfully",Toast.LENGTH_LONG).show();

                }else {
                    showDialogForSelfie(responseText);
                    Toast.makeText(getApplicationContext(),"Sorry! data not saved.",Toast.LENGTH_LONG).show();

                }

            }

            @Override
            public void onError(ANError anError) {
                progressDialog.dismiss();
                showDialogForSelfie("OOps!Unable to save Document.Pease Check Internet Connection");
                Log.i("onError", String.valueOf(anError));
            }
        });*/
    }

    private void getDoc() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ResidentialDocs/GetAddressDocsV2?CandidateId="+prefManager.getCandidateId()+"&type="+addressTypeID;
        Log.d("residancelist", surl);
        final ProgressDialog progressBar1 = new ProgressDialog(AddressVerficationDocActivity.this);
        progressBar1.setCancelable(false);//you can cancel it by pressing back button
        progressBar1.setMessage("Loading...");
        progressBar1.show();
        Log.d("clint", "1");

        Log.e(TAG, "getDoc: addressTypeID "+addressTypeID);
        AndroidNetworking.get(Api.sGetAddressDocsV2)
                .addQueryParameter("CandidateId", prefManager.getLoginId())
                .addQueryParameter("type", String.valueOf(addressTypeID))
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.e(TAG, "GET_ADDRESS_DOCS: "+response.toString(4));
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                        progressBar1.dismiss();
                        JSONObject job1 = response;
                        //Log.e("response12", "@@@@@@" + job1);
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");

                        if (responseStatus) {

                            JSONArray responseData=job1.optJSONArray("responseData");
                            for (int i=0;i<responseData.length();i++){
                                JSONObject docObj=responseData.optJSONObject(i);
                                imageLink=docObj.optString("img_1");
                                docName=docObj.optString("img_1_name");
                                autoIncid=docObj.optString("ResidanceFeedbackAutoId");
                                String ResidanceFeedbackId=docObj.optString("ResidanceFeedbackId");
                                /*llImg3.setVisibility(View.VISIBLE);
                                llImg1.setVisibility(View.VISIBLE);
                                llImg2.setVisibility(View.VISIBLE);
                                llImg4.setVisibility(View.VISIBLE);*/
                                llSubmit.setVisibility(View.VISIBLE);
                                if (docName.equals("Selfie Image")){
                                    Picasso.get().load(imageLink).error(R.drawable.noimage).into(imgPic3);
                                    //fl3.setVisibility(View.VISIBLE);
                                   imgDelete3.setVisibility(View.VISIBLE);
                                     /*imgCamer3.setVisibility(View.GONE);
                                    btnSelfie.setVisibility(View.GONE);*/
                                    selfieId=ResidanceFeedbackId;
                                    llSelfiesImgSelected.setVisibility(View.GONE);
                                    flSelfiesImage.setVisibility(View.VISIBLE);
                                    llIndicatorSelfie.setVisibility(View.VISIBLE);
                                }else if (docName.equals("House Image")){
                                    Picasso.get().load(imageLink).error(R.drawable.noimage).into(imgPic1);
                                    //fl1.setVisibility(View.VISIBLE);
                                    imgDelete1.setVisibility(View.VISIBLE);
                                    /*imgCamera1.setVisibility(View.GONE);
                                    btnHouse.setVisibility(View.GONE);*/
                                    flHomeImage.setVisibility(View.VISIBLE);
                                    llHomeImage.setVisibility(View.GONE);
                                    houseId=ResidanceFeedbackId;
                                    llIndicatorHome.setVisibility(View.VISIBLE);
                                } else if (docName.equals("Addressproof Image")) {
                                    Picasso.get().load(imageLink).error(R.drawable.noimage).into(imgPic2);
                                    //fl2.setVisibility(View.VISIBLE);
                                    imgDelete2.setVisibility(View.VISIBLE);
                                   /* imgCamera2.setVisibility(View.GONE);
                                    btnAddressproof.setVisibility(View.GONE);*/
                                    addressproofId=ResidanceFeedbackId;
                                    llDocumentImage.setVisibility(View.GONE);
                                    flDocumentImage.setVisibility(View.VISIBLE);
                                    llIndicatorDoc.setVisibility(View.VISIBLE);
                                } else if (docName.equals("Aadhar Image")){
                                    Picasso.get().load(imageLink).error(R.drawable.noimage).into(imgPic4);
                                    //fl4.setVisibility(View.VISIBLE);
                                    imgDelete4.setVisibility(View.VISIBLE);
                                    /*imgCamera4.setVisibility(View.GONE);
                                    btnAadhar.setVisibility(View.GONE);*/
                                    AadharId=ResidanceFeedbackId;
                                    llAdditionalDoc.setVisibility(View.GONE);
                                    flAdditionalImage.setVisibility(View.VISIBLE);
                                    llIndicatorSupportingDoc.setVisibility(View.VISIBLE);
                                }
                                isUploadedFileSectionIsVisible();
                            }
                        } else {
                            isUploadedFileSectionIsVisible();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressBar1.dismiss();
                        Toast.makeText(AddressVerficationDocActivity.this, "Something went to wrong, please try again", Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "GET_ADDRESS_DOCS_onError: "+anError);
                    }
                });


        /*StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("responseLogin", response);
                        progressBar1.dismiss();

                        try {
                            JSONObject job1 = new JSONObject(response);
                            Log.e("response12", "@@@@@@" + job1);
                            String responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");

                            if (responseStatus) {

                              JSONArray responseData=job1.optJSONArray("responseData");
                              for (int i=0;i<responseData.length();i++){
                                  JSONObject docObj=responseData.optJSONObject(i);
                                  imageLink=docObj.optString("img_1");
                                  docName=docObj.optString("img_1_name");
                                  autoIncid=docObj.optString("ResidanceFeedbackAutoId");
                                  String ResidanceFeedbackId=docObj.optString("ResidanceFeedbackId");
                                  llImg3.setVisibility(View.VISIBLE);
                                  llImg1.setVisibility(View.VISIBLE);
                                  llImg2.setVisibility(View.VISIBLE);
                                  llImg4.setVisibility(View.VISIBLE);
                                  llSubmit.setVisibility(View.VISIBLE);
                                  if (docName.equals("Selfie Image")){
                                      Picasso.with(AddressVerficationDocActivity.this).load(imageLink).error(R.drawable.noimage).into(imgPic3);
                                      fl3.setVisibility(View.VISIBLE);
                                      imgDelete3.setVisibility(View.VISIBLE);
                                      imgCamer3.setVisibility(View.GONE);
                                      btnSelfie.setVisibility(View.GONE);
                                      selfieId=ResidanceFeedbackId;


                                  }else if (docName.equals("House Image")){
                                      Picasso.with(AddressVerficationDocActivity.this).load(imageLink).error(R.drawable.noimage).into(imgPic1);
                                      fl1.setVisibility(View.VISIBLE);
                                      imgDelete1.setVisibility(View.VISIBLE);
                                      imgCamera1.setVisibility(View.GONE);
                                      btnHouse.setVisibility(View.GONE);
                                      houseId=ResidanceFeedbackId;


                                  }else if (docName.equals("Addressproof Image")){
                                      Picasso.with(AddressVerficationDocActivity.this).load(imageLink).error(R.drawable.noimage).into(imgPic2);
                                      fl2.setVisibility(View.VISIBLE);
                                      imgDelete2.setVisibility(View.VISIBLE);
                                      imgCamera2.setVisibility(View.GONE);
                                      btnAddressproof.setVisibility(View.GONE);
                                      addressproofId=ResidanceFeedbackId;


                                  }else if (docName.equals("Aadhar Image")){
                                      Picasso.with(AddressVerficationDocActivity.this).load(imageLink).error(R.drawable.noimage).into(imgPic4);
                                      fl4.setVisibility(View.VISIBLE);
                                      imgDelete4.setVisibility(View.VISIBLE);
                                      imgCamera4.setVisibility(View.GONE);
                                      btnAadhar.setVisibility(View.GONE);
                                      AadharId=ResidanceFeedbackId;


                                  }

                              }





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
                progressBar1.dismiss();

                // Toast.makeText(SalaryActivity.this, "volly 2" + error.toString(), Toast.LENGTH_LONG).show();
                Log.e("ert", error.toString());

            }
        }) {

        };
        RequestQueue requestQueue = Volley.newRequestQueue(AddressVerficationDocActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
*/
    }

    private void deleteSelfie() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ResidentialDocs/DeleteAddressDocs?FeedBackDocId="+selfieId+"&VerificationTypeId="+autoIncid;
        Log.d("residancelist", surl);
        final ProgressDialog progressBar = new ProgressDialog(AddressVerficationDocActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        Log.d("clint", "1");



        AndroidNetworking.get(Api.sDeleteAddressDocs)
                .addQueryParameter("FeedBackDocId", selfieId)
                .addQueryParameter("VerificationTypeId", autoIncid)
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.e(TAG, "DELETE_SELFIE: "+response);
                        progressBar.dismiss();
                        JSONObject job1 = response;
                        //Log.e("response12", "@@@@@@" + job1);
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {

                            /*fl3.setVisibility(View.GONE);
                            imgCamer3.setVisibility(View.VISIBLE);
                            imgDelete3.setVisibility(View.GONE);
                            imgPic3.setImageBitmap(null);
                            btnSelfie.setVisibility(View.GONE);*/
                            imgPic3.setImageBitmap(null);
                            flSelfiesImage.setVisibility(View.GONE);
                            llSelfiesImgSelected.setVisibility(View.VISIBLE);
                            llIndicatorSelfie.setVisibility(View.GONE);
                            getDoc();
                        } else {
                            /*fl3.setVisibility(View.GONE);
                            imgCamer3.setVisibility(View.VISIBLE);
                            imgDelete3.setVisibility(View.GONE);
                            imgPic3.setImageBitmap(null);
                            btnSelfie.setVisibility(View.GONE);*/
                            imgPic3.setImageBitmap(null);
                            flSelfiesImage.setVisibility(View.GONE);
                            llSelfiesImgSelected.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressBar.dismiss();
                        Log.e(TAG, "DELETE_SELFIE_onError: "+anError);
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

                                fl3.setVisibility(View.GONE);
                                imgCamer3.setVisibility(View.VISIBLE);
                                imgDelete3.setVisibility(View.GONE);
                                imgPic3.setImageBitmap(null);
                                btnSelfie.setVisibility(View.GONE);


                            } else {

                                fl3.setVisibility(View.GONE);
                                imgCamer3.setVisibility(View.VISIBLE);
                                imgDelete3.setVisibility(View.GONE);
                                imgPic3.setImageBitmap(null);
                                btnSelfie.setVisibility(View.GONE);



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
        RequestQueue requestQueue = Volley.newRequestQueue(AddressVerficationDocActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));*/

    }

    private void deleteHouse() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ResidentialDocs/DeleteAddressDocs?FeedBackDocId="+houseId+"&VerificationTypeId="+autoIncid;
        Log.d("residancelist", surl);
        final ProgressDialog progressBar = new ProgressDialog(AddressVerficationDocActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        Log.d("clint", "1");

        AndroidNetworking.get(Api.sDeleteAddressDocs)
                .addQueryParameter("FeedBackDocId", houseId)
                .addQueryParameter("VerificationTypeId", autoIncid)
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.e(TAG, "DELETE_HOUSE: "+response);
                        progressBar.dismiss();
                        JSONObject job1 = response;
                        //Log.e("response12", "@@@@@@" + job1);
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {

                            /*fl1.setVisibility(View.GONE);
                            imgCamera1.setVisibility(View.VISIBLE);
                            imgDelete1.setVisibility(View.GONE);
                            imgPic1.setImageBitmap(null);
                            btnHouse.setVisibility(View.GONE);*/
                            imgPic1.setImageBitmap(null);
                            llHomeImage.setVisibility(View.VISIBLE);
                            flHomeImage.setVisibility(View.GONE);
                            llIndicatorHome.setVisibility(View.GONE);
                            getDoc();
                        } else {
                            /*fl1.setVisibility(View.GONE);
                            imgCamera1.setVisibility(View.VISIBLE);
                            imgDelete1.setVisibility(View.GONE);
                            imgPic1.setImageBitmap(null);
                            btnHouse.setVisibility(View.GONE);*/
                            imgPic1.setImageBitmap(null);
                            llHomeImage.setVisibility(View.VISIBLE);
                            flHomeImage.setVisibility(View.GONE);
                            llIndicatorHome.setVisibility(View.GONE);
                            getDoc();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressBar.dismiss();
                        Log.e(TAG, "DELETE_HOUSE_onError: "+anError);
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

                                fl1.setVisibility(View.GONE);
                                imgCamera1.setVisibility(View.VISIBLE);
                                imgDelete1.setVisibility(View.GONE);
                                imgPic1.setImageBitmap(null);
                                btnHouse.setVisibility(View.GONE);


                            } else {


                                fl1.setVisibility(View.GONE);
                                imgCamera1.setVisibility(View.VISIBLE);
                                imgDelete1.setVisibility(View.GONE);
                                imgPic1.setImageBitmap(null);
                                btnHouse.setVisibility(View.GONE);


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
        RequestQueue requestQueue = Volley.newRequestQueue(AddressVerficationDocActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));*/

    }

    private void deleteAddress() {
        //String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ResidentialDocs/DeleteAddressDocs?FeedBackDocId="+addressproofId+"&VerificationTypeId="+autoIncid;
        //Log.d("residancelist", surl);
        final ProgressDialog progressBar = new ProgressDialog(AddressVerficationDocActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        Log.d("clint", "1");


        AndroidNetworking.get(Api.sDeleteAddressDocs)
                .addQueryParameter("FeedBackDocId", addressproofId)
                .addQueryParameter("VerificationTypeId", autoIncid)
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.e(TAG, "DELETE_ADDRESS: "+response);
                        progressBar.dismiss();
                        JSONObject job1 = response;
                        //Log.e("response12", "@@@@@@" + job1);
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            /*fl2.setVisibility(View.GONE);
                            imgCamera2.setVisibility(View.VISIBLE);
                            imgDelete2.setVisibility(View.GONE);
                            imgPic2.setImageBitmap(null);
                            btnAddressproof.setVisibility(View.GONE);*/
                            imgPic2.setImageBitmap(null);
                            llDocumentImage.setVisibility(View.VISIBLE);
                            flDocumentImage.setVisibility(View.GONE);
                            llIndicatorDoc.setVisibility(View.GONE);
                            getDoc();
                        } else {
                            /*fl2.setVisibility(View.GONE);
                            imgCamera2.setVisibility(View.VISIBLE);
                            imgDelete2.setVisibility(View.GONE);
                            imgPic2.setImageBitmap(null);
                            btnAddressproof.setVisibility(View.GONE);*/
                            imgPic2.setImageBitmap(null);
                            llDocumentImage.setVisibility(View.VISIBLE);
                            flDocumentImage.setVisibility(View.GONE);
                            llIndicatorDoc.setVisibility(View.GONE);
                            getDoc();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressBar.dismiss();
                        Log.e(TAG, "DELETE_ADDRESS_onError: "+anError);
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
                                fl2.setVisibility(View.GONE);
                                imgCamera2.setVisibility(View.VISIBLE);
                                imgDelete2.setVisibility(View.GONE);
                                imgPic2.setImageBitmap(null);
                                btnAddressproof.setVisibility(View.GONE);

                            } else {


                                fl2.setVisibility(View.GONE);
                                imgCamera2.setVisibility(View.VISIBLE);
                                imgDelete2.setVisibility(View.GONE);
                                imgPic2.setImageBitmap(null);
                                btnAddressproof.setVisibility(View.GONE);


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
        RequestQueue requestQueue = Volley.newRequestQueue(AddressVerficationDocActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));*/

    }

    private void deleteAadhar() {

        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ResidentialDocs/DeleteAddressDocs?FeedBackDocId="+AadharId+"&VerificationTypeId="+autoIncid;
        Log.d("residancelist", surl);
        final ProgressDialog progressBar = new ProgressDialog(AddressVerficationDocActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        Log.d("clint", "1");


        AndroidNetworking.get(Api.sDeleteAddressDocs)
                .addQueryParameter("FeedBackDocId", AadharId)
                .addQueryParameter("VerificationTypeId", autoIncid)
                .addHeaders("Authorization", "Bearer "+prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.e(TAG, "DELETE_AADHAAR: "+response);
                        progressBar.dismiss();
                        JSONObject job1 = response;
                        //Log.e("response12", "@@@@@@" + job1);
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            /*fl4.setVisibility(View.GONE);
                            imgCamera4.setVisibility(View.VISIBLE);
                            imgDelete4.setVisibility(View.GONE);
                            imgPic4.setImageBitmap(null);
                            btnAadhar.setVisibility(View.GONE);*/
                            imgPic4.setImageBitmap(null);
                            llAdditionalDoc.setVisibility(View.VISIBLE);
                            flAdditionalImage.setVisibility(View.GONE);
                            llIndicatorSupportingDoc.setVisibility(View.GONE);
                            getDoc();
                        } else {
                            /*fl4.setVisibility(View.GONE);
                            imgCamera4.setVisibility(View.VISIBLE);
                            imgDelete4.setVisibility(View.GONE);
                            imgPic4.setImageBitmap(null);
                            btnAadhar.setVisibility(View.GONE);*/

                            imgPic4.setImageBitmap(null);
                            llAdditionalDoc.setVisibility(View.VISIBLE);
                            flAdditionalImage.setVisibility(View.GONE);
                            llIndicatorSupportingDoc.setVisibility(View.GONE);
                            getDoc();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressBar.dismiss();
                        Log.e(TAG, "DELETE_AADHAAR_onError: "+anError);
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
                                fl4.setVisibility(View.GONE);
                                imgCamera4.setVisibility(View.VISIBLE);
                                imgDelete4.setVisibility(View.GONE);
                                imgPic4.setImageBitmap(null);
                                btnAadhar.setVisibility(View.GONE);

                            } else {

                                fl4.setVisibility(View.GONE);
                                imgCamera4.setVisibility(View.VISIBLE);
                                imgDelete4.setVisibility(View.GONE);
                                imgPic4.setImageBitmap(null);
                                btnAadhar.setVisibility(View.GONE);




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
        RequestQueue requestQueue = Volley.newRequestQueue(AddressVerficationDocActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));*/

    }

    private void finalSubmit() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ResidentialDocs/CheckAddressDocs?CandidateId="+prefManager.getCandidateId();
        Log.d("residancelist", surl);
        final ProgressDialog progressBar = new ProgressDialog(AddressVerficationDocActivity.this);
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
                                finalMail();

                            } else {

                                Toast.makeText(getApplicationContext(),"It seems Mandatory Document(s) Not Uploded Yet",Toast.LENGTH_LONG).show();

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
        RequestQueue requestQueue = Volley.newRequestQueue(AddressVerficationDocActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

    }

    private void finalMail() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ResidentialDocs/FInalnMail?CandidateId="+prefManager.getCandidateId();
        Log.d("residancelist", surl);
        final ProgressDialog progressBar = new ProgressDialog(AddressVerficationDocActivity.this);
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
                                successAlert();
                                prefManager.saveDocSubmitFlag("1");
                                prefManager.saveAddressFormSubmitFlag("0");

                            } else {

                                Toast.makeText(getApplicationContext(),"It seems Three Mandatory Document(s) Not Uploded Yet",Toast.LENGTH_LONG).show();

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
        RequestQueue requestQueue = Volley.newRequestQueue(AddressVerficationDocActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

    }
    private void getAPIKey() {
        String surl = "https://cloud.geniusconsultant.com/GeniusESS/API/Utility/GetLocationKey";
        Log.d("residancelist", surl);
        final ProgressDialog progressDialog=new ProgressDialog(AddressVerficationDocActivity.this);
        progressDialog.setMessage("Loading..");
        progressDialog.setCancelable(false);
        progressDialog.show();
        Log.d("clint", "1");

        StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("responseLogin", response);
                        progressDialog.dismiss();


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
                progressDialog.dismiss();
                shoeDialog();

                // Toast.makeText(SalaryActivity.this, "volly 2" + error.toString(), Toast.LENGTH_LONG).show();
                Log.e("ert", error.toString());

            }
        }) {

        };
        RequestQueue requestQueue = Volley.newRequestQueue(AddressVerficationDocActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

    }
    private void getaddressFromAPI(String apikey) {

        String surl = "https://maps.googleapis.com/maps/api/geocode/json?latlng="+latitude+","+longitude+"&key="+apikey;
        Log.d("residancelist", surl);
        final ProgressDialog progressBar = new ProgressDialog(AddressVerficationDocActivity.this);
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
                            String status = job1.optString("status");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (status.equalsIgnoreCase("OK")) {
                                JSONArray results=job1.optJSONArray("results");
                                for (int i=0;i<results.length();i++){
                                    JSONObject object=results.optJSONObject(i);
                                    String formatted_address=object.optString("formatted_address");

                                    JSONArray types=object.optJSONArray("types");
                                    for (int j=0;j<types.length();j++){
                                        if (types.get(j).equals("postal_code")){
                                            /*tvA1.setText(formatted_address);
                                            tvA2.setText(formatted_address);
                                            tvA3.setText(formatted_address);
                                            tvA4.setText(formatted_address);
                                            tvA5.setText(formatted_address);*/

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
                progressBar.dismiss();
                shoeDialog();

                // Toast.makeText(SalaryActivity.this, "volly 2" + error.toString(), Toast.LENGTH_LONG).show();
                Log.e("ert", error.toString());

            }
        }) {

        };
        RequestQueue requestQueue = Volley.newRequestQueue(AddressVerficationDocActivity.this);
        requestQueue.add(stringRequest);
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

    }

    private void shoeDialog() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(AddressVerficationDocActivity.this, R.style.CustomDialogNew);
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
                Intent intent=new Intent(AddressVerficationDocActivity.this,ResidentialFeedbaxkActivity.class);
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

    private void showDialogForSelfie(String text) {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(AddressVerficationDocActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.credential_dialog, null);
        dialogBuilder.setView(dialogView);
        TextView tvResponse = (TextView) dialogView.findViewById(R.id.tvResponse);
        tvResponse.setText(text);
        Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);
        btnOk.setText("Try Again");
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                selfieAlert.dismiss();
                docSelfieIamgeUpload();
            }
        });
        selfieAlert = dialogBuilder.create();
        selfieAlert.setCancelable(false);
        Window window = selfieAlert.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        selfieAlert.show();
    }

    private void showDialogForHouse(String text) {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(AddressVerficationDocActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.credential_dialog, null);
        dialogBuilder.setView(dialogView);
        TextView tvResponse = (TextView) dialogView.findViewById(R.id.tvResponse);
        tvResponse.setText(text);
        Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);
        btnOk.setText("Try Again");
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                houseAlert.dismiss();
                docHouseImageUpload();
            }
        });
        houseAlert = dialogBuilder.create();
        houseAlert.setCancelable(false);
        Window window = houseAlert.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        houseAlert.show();
    }

    private void showDialogForAddressproof(String text) {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(AddressVerficationDocActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.credential_dialog, null);
        dialogBuilder.setView(dialogView);
        TextView tvResponse = (TextView) dialogView.findViewById(R.id.tvResponse);
        tvResponse.setText(text);
        Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);
        btnOk.setText("Try Again");
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addressproofAlert.dismiss();
                docIdProofIamgeUpload();
            }
        });
        addressproofAlert = dialogBuilder.create();
        addressproofAlert.setCancelable(false);
        Window window = addressproofAlert.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        addressproofAlert.show();
    }

    private void showDialogForAadhhar(String text) {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(AddressVerficationDocActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.credential_dialog, null);
        dialogBuilder.setView(dialogView);
        TextView tvResponse = (TextView) dialogView.findViewById(R.id.tvResponse);
        tvResponse.setText(text);
        Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);
        btnOk.setText("Try Again");
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                aadharAlert.dismiss();
                docAadharImageUpload();
            }
        });
        aadharAlert = dialogBuilder.create();
        aadharAlert.setCancelable(false);
        Window window = aadharAlert.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        aadharAlert.show();
    }
    private void cameraIntent(int LONG_IMAGE_CODE) {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, LONG_IMAGE_CODE);
    }

    void isUploadedFileSectionIsVisible(){
        if(llIndicatorSelfie.getVisibility() == View.VISIBLE || llIndicatorHome.getVisibility() == View.VISIBLE
                ||llIndicatorDoc.getVisibility() == View.VISIBLE || llIndicatorSupportingDoc.getVisibility() == View.VISIBLE ){
            llUploadedFileSection.setVisibility(View.VISIBLE);
        } else {
            llUploadedFileSection.setVisibility(View.GONE);
        }
    }
}
