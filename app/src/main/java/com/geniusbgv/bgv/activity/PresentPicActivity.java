package com.geniusbgv.bgv.activity;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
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

public class PresentPicActivity extends AppCompatActivity implements SurfaceHolder.Callback {
    ImageView imgCamera1, imgCamera2, imgCamer3, imgCamera4, imgCamera5;
    private Uri imageUri, img1URI, img2URI, img3URI, img4URI;
    private static final int CAMERA_REQUEST = 1;
    private static final int CAMERA_REQUEST1 = 2;
    private static final int CAMERA_REQUEST2 = 3;
    private static final int CAMERA_REQUEST3 = 4;
    private static final int CAMERA_REQUEST4 = 5;
    File file, compressedImageFile, oneimageFile;
    File twoImageFile, comTwoImageFile;
    File threeImageFile, comThreeImageFile;
    File fourImageFile, comFourImageFile;
    File fiveImageFile, comFiveImageFile;

    private String encodedImage;
    LinearLayout llImg2, llImg3, llImg4, llImg5;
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
    AlertDialog alerDialog1;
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
    String operation="0";
    TextView tvImage3,tvImage2,tvImage1;
    String canID;


    String fatherName, fatherProfession, mothername, motherProfession, spousename, spouseprofession, brothername, brotherprofession, sonname, sonprofession, daughtername, daughterprofession, sistername, sisterprofession;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pic_present);
        initialize();

        onClick();
    }

    private void initialize() {
        prefManager = new PrefManager(PresentPicActivity.this);
        canID=getIntent().getStringExtra("canID");
        imgCamera1 = (ImageView) findViewById(R.id.imgCamera1);
        imgPic1 = (ImageView) findViewById(R.id.imgPic1);

        imgCamera2 = (ImageView) findViewById(R.id.imgCamera2);
        imgPic2 = (ImageView) findViewById(R.id.imgPic2);

        imgCamer3 = (ImageView) findViewById(R.id.imgCamer3);
        imgPic3 = (ImageView) findViewById(R.id.imgPic3);

        imgCamera4 = (ImageView) findViewById(R.id.imgCamera4);
        imgPic4 = (ImageView) findViewById(R.id.imgPic4);

        imgCamera5 = (ImageView) findViewById(R.id.imgCamera5);
        imgPic5 = (ImageView) findViewById(R.id.imgPic5);

        llImg2 = (LinearLayout) findViewById(R.id.llImg2);
        llImg3 = (LinearLayout) findViewById(R.id.llImg3);
        llImg4 = (LinearLayout) findViewById(R.id.llImg4);
        llImg5 = (LinearLayout) findViewById(R.id.llImg5);
        llSubmit = (LinearLayout) findViewById(R.id.llSubmit);

        imgback = (ImageView) findViewById(R.id.imgBack);
        imgHome = (ImageView) findViewById(R.id.imgHome);

        CameraView = (SurfaceView) findViewById(R.id.CameraView);
        holder = CameraView.getHolder();

        holder.addCallback((SurfaceHolder.Callback) this);

        TransparentView = (SurfaceView) findViewById(R.id.TransparentView);


        holderTransparent = TransparentView.getHolder();


        holderTransparent.addCallback((SurfaceHolder.Callback) this);

        holderTransparent.setFormat(PixelFormat.TRANSLUCENT);

        TransparentView.setZOrderMediaOverlay(true);


        //holder.setType(SurfaceHolder.SURFACE_TYPE_PUSH_BUFFERS);

        CameraView.setSecure(true);
        deviceWidth = getScreenWidth();

        deviceHeight = getScreenHeight();

        etName1 = (EditText) findViewById(R.id.etName1);
        etName2 = (EditText) findViewById(R.id.etName2);
        etName3 = (EditText) findViewById(R.id.etName3);
        etName4 = (EditText) findViewById(R.id.etName4);
        etName5 = (EditText) findViewById(R.id.etName5);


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


        progressDialog = new ProgressDialog(PresentPicActivity.this);
        progressDialog.setCancelable(false);
        progressDialog.setMessage("Loading...");
        createId = prefManager.getUserId();
        gps = new GPSTracker(getApplicationContext());

// check if GPS enabled


        fl1 = (FrameLayout) findViewById(R.id.fl1);
        tvA1 = (TextView) findViewById(R.id.tvA1);


        fl2 = (FrameLayout) findViewById(R.id.fl2);
        tvA2 = (TextView) findViewById(R.id.tvA2);


        fl3 = (FrameLayout) findViewById(R.id.fl3);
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
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        String currentDateTimeString = sdf.format(d);

        Date dof = Calendar.getInstance().getTime();


        SimpleDateFormat df = new SimpleDateFormat("dd-MMM-yyyy");
        String formattedDate = df.format(dof);

        date = formattedDate + "  " + currentDateTimeString;


        tvTime5 = (TextView) findViewById(R.id.tvTime5);
        tvTime4 = (TextView) findViewById(R.id.tvTime4);
        tvTime3 = (TextView) findViewById(R.id.tvTime3);
        tvTime2 = (TextView) findViewById(R.id.tvTime2);
        tvTime1 = (TextView) findViewById(R.id.tvTime1);

        date = formattedDate + "  " + currentDateTimeString;
        tvTime1.setText(date);
        tvTime2.setText(date);
        tvTime3.setText(date);
        tvTime4.setText(date);
        tvTime5.setText(date);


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
            Currentaddress = "Location: "+getCompleteAddressString(latitude, longitude);
            Log.d("Currentaddress",Currentaddress);
            tvA1.setText(Currentaddress);
            tvA2.setText(Currentaddress);
            tvA3.setText(Currentaddress);
            tvA4.setText(Currentaddress);
            tvA5.setText(Currentaddress);
            tvLat1.setText(currentLat);
            tvLong1.setText(currentLong);
            tvLat2.setText(currentLat);
            tvLong2.setText(currentLong);
            tvLat3.setText(currentLat);
            tvLong3.setText(currentLong);
            tvLat4.setText(currentLat);
            tvLong4.setText(currentLong);
            tvLat5.setText(currentLat);
            tvLong5.setText(currentLong);

        } else {

            gps.showSettingsAlert();
        }
        tvImage3=(TextView)findViewById(R.id.tvImage3);
        tvImage2=(TextView)findViewById(R.id.tvImage2);
        tvImage1=(TextView)findViewById(R.id.tvImage1);
        if (prefManager.getUserRole().equals("candidate")){
            tvImage1.setText("Please upload House Image:");
            tvImage2.setText("Please upload Identity card Image:");
            tvImage3.setText("Please upload Selfie Image:");
        }else {
            tvImage1.setText("Image1:");
            tvImage2.setText("Image2:");
            tvImage3.setText("Image3:");
            getResidanceList();
        }



    }

    private void onClick() {
        imgCamera1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cameraIntent1();
            }
        });

        imgCamera2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cameraIntent2();
            }
        });

        imgCamer3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cameraIntent3();
            }
        });
        imgCamera4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cameraIntent4();
            }
        });

        imgCamera5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cameraIntent5();
            }
        });

        imgback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        imgHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (prefManager.getUserRole().equals("candidate")){
                    Intent intent = new Intent(PresentPicActivity.this, CandidateDashboardActivity.class);
                    startActivity(intent);
                    finish();
                }else {
                    Intent intent = new Intent(PresentPicActivity.this, UserDashBoardActivity.class);
                    startActivity(intent);
                    finish();
                }
            }
        });

        llSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                canOrNot();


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

        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "Picture");
        values.put(MediaStore.Images.Media.DESCRIPTION, "From your Camera");
        imageUri = getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
        startActivityForResult(cameraIntent, CAMERA_REQUEST);

    }

    private void cameraIntent2() {

        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "Picture");
        values.put(MediaStore.Images.Media.DESCRIPTION, "From your Camera");
        img1URI = getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, img1URI);
        startActivityForResult(cameraIntent, CAMERA_REQUEST1);

    }

    private void cameraIntent3() {

        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "Picture");
        values.put(MediaStore.Images.Media.DESCRIPTION, "From your Camera");
        img2URI = getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, img2URI);
        startActivityForResult(cameraIntent, CAMERA_REQUEST2);

    }

    private void cameraIntent4() {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "Picture");
        values.put(MediaStore.Images.Media.DESCRIPTION, "From your Camera");
        img3URI = getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, img3URI);
        startActivityForResult(cameraIntent, CAMERA_REQUEST3);

    }

    private void cameraIntent5() {

        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "Picture");
        values.put(MediaStore.Images.Media.DESCRIPTION, "From your Camera");
        img4URI = getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, img4URI);
        startActivityForResult(cameraIntent, CAMERA_REQUEST4);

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
                            imageurl = getRealPathFromURIPath(imageUri);
                            Log.d("imageurl", imageurl);
                            oneimageFile = new File(imageurl);
                            compressedImageFile = new ImageZipper(getApplicationContext()).compressToFile(oneimageFile);
                            Log.d("imageurl234", oneimageFile.toString());
                            BitmapFactory.Options o = new BitmapFactory.Options();
                            o.inSampleSize = 6;
                            Bitmap bm = cropToSquare(BitmapFactory.decodeFile(imageurl, o));
                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                            bm.compress(Bitmap.CompressFormat.JPEG, 100, baos); //bm is the bitmap object
                            byte[] b = baos.toByteArray();
                            encodedImage = Base64.encodeToString(b, Base64.DEFAULT);
                            imgPic1.setImageBitmap(bm);

                            llImg2.setVisibility(View.VISIBLE);
                            imgeCount = "1";
                            fl1.setVisibility(View.VISIBLE);
                            imageFlag = 1;
                            img_1_name = "";
                            Log.d("imagecount", imgeCount);
                            llT1.setVisibility(View.VISIBLE);
                            llI1.setVisibility(View.VISIBLE);


                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } catch (OutOfMemoryError e) {
                        e.printStackTrace();
                    }

                }
                break;

            case CAMERA_REQUEST1:

                if (resultCode == Activity.RESULT_OK) {
                    try {
                        try {

                            //messageAlert();
                            twoImageurl = /*"file://" +*/ getRealPathFromURIPath(img1URI);
                            twoImageFile = new File(twoImageurl);
                            comTwoImageFile = new ImageZipper(getApplicationContext()).compressToFile(twoImageFile);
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
                            Log.d("imagecount", imgeCount);
                            llT2.setVisibility(View.VISIBLE);
                            llI2.setVisibility(View.VISIBLE);


                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } catch (OutOfMemoryError e) {
                        e.printStackTrace();
                    }

                }
                break;
            case CAMERA_REQUEST2:

                if (resultCode == Activity.RESULT_OK) {
                    try {
                        try {

                            //messageAlert();
                            threeImageurl = /*"file://" +*/ getRealPathFromURIPath(img2URI);
                            threeImageFile = new File(threeImageurl);
                            comThreeImageFile = new ImageZipper(getApplicationContext()).compressToFile(threeImageFile);
                            BitmapFactory.Options o = new BitmapFactory.Options();
                            o.inSampleSize = 6;
                            Bitmap bm = cropToSquare(BitmapFactory.decodeFile(threeImageurl, o));
                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                            bm.compress(Bitmap.CompressFormat.PNG, 100, baos); //bm is the bitmap object
                            byte[] b = baos.toByteArray();
                            encodedImage = Base64.encodeToString(b, Base64.DEFAULT);
                            imgPic3.setImageBitmap(bm);
                            if (prefManager.getUserRole().equals("candidate")){
                                llImg4.setVisibility(View.GONE);
                            }else {
                                llImg4.setVisibility(View.VISIBLE);
                            }

                            imgeCount = "3";
                            fl3.setVisibility(View.VISIBLE);
                            imageFlag = 1;
                            img_3_name = "";
                            Log.d("imagecount", imgeCount);

                            llT3.setVisibility(View.VISIBLE);
                            llI3.setVisibility(View.VISIBLE);


                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } catch (OutOfMemoryError e) {
                        e.printStackTrace();
                    }

                }
                break;

            case CAMERA_REQUEST3:

                if (resultCode == Activity.RESULT_OK) {
                    try {
                        try {

                            //messageAlert();
                            fourImageurl = /*"file://" +*/ getRealPathFromURIPath(img3URI);
                            fourImageFile = new File(fourImageurl);
                            comFourImageFile = new ImageZipper(getApplicationContext()).compressToFile(fourImageFile);
                            BitmapFactory.Options o = new BitmapFactory.Options();
                            o.inSampleSize = 6;
                            Bitmap bm = cropToSquare(BitmapFactory.decodeFile(fourImageurl, o));
                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                            bm.compress(Bitmap.CompressFormat.PNG, 100, baos); //bm is the bitmap object
                            byte[] b = baos.toByteArray();
                            encodedImage = Base64.encodeToString(b, Base64.DEFAULT);
                            imgPic4.setImageBitmap(bm);
                            llImg5.setVisibility(View.VISIBLE);
                            imgeCount = "4";
                            fl4.setVisibility(View.VISIBLE);
                            imageFlag = 1;
                            img_4_name = "";
                            Log.d("imagecount", imgeCount);

                            llT4.setVisibility(View.VISIBLE);
                            llI4.setVisibility(View.VISIBLE);


                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } catch (OutOfMemoryError e) {
                        e.printStackTrace();
                    }

                }
                break;

            case CAMERA_REQUEST4:

                if (resultCode == Activity.RESULT_OK) {
                    try {
                        try {

                            //messageAlert();
                            fiveImageurl = /*"file://" +*/ getRealPathFromURIPath(img4URI);
                            fiveImageFile = new File(fiveImageurl);
                            comFiveImageFile = new ImageZipper(getApplicationContext()).compressToFile(fiveImageFile);
                            BitmapFactory.Options o = new BitmapFactory.Options();
                            o.inSampleSize = 6;
                            Bitmap bm = cropToSquare(BitmapFactory.decodeFile(fiveImageurl, o));
                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                            bm.compress(Bitmap.CompressFormat.PNG, 100, baos); //bm is the bitmap object
                            byte[] b = baos.toByteArray();
                            encodedImage = Base64.encodeToString(b, Base64.DEFAULT);
                            imgPic5.setImageBitmap(bm);
                            imgeCount = "5";
                            fl5.setVisibility(View.VISIBLE);
                            imageFlag = 1;
                            img_5_name = "";
                            Log.d("imagecount", imgeCount);

                            llT5.setVisibility(View.VISIBLE);
                            llI5.setVisibility(View.VISIBLE);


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

        layout_to_image = new Layout_to_Image(PresentPicActivity.this, fl1);

        bitmap = layout_to_image.convert_layout();

        Uri tempUri = getImageUri(getApplicationContext(), bitmap);

        // CALL THIS METHOD TO GET THE ACTUAL PATH
        File finalFile = new File(getRealPathFromURI(tempUri));


        MultipartBody.Part fileToUpload = null;

        String feedbackId = prefManager.getFeedBackId();
        String canId = canID;

        if (compressedImageFile != null) {
            RequestBody mFile = RequestBody.create(MediaType.parse(".jpg"), finalFile);
            fileToUpload = MultipartBody.Part.createFormData("file", finalFile.getName(), mFile);
            RequestBody filename = RequestBody.create(MediaType.parse("text/plain"), finalFile.getName());
        } else {
            fileToUpload = null;
        }
        progressDialog.show();
        Call<UploadObject> fileUpload = uploadService.form2WithOneImage(fileToUpload, canId, feedbackId, currentLat, currentLong, img_1_name, img_2_name, img_3_name, img_4_name, img_5_name, img1_file_name, img2_file_name, img3_file_name, img4_file_name, img5_file_name, autoIncID,operation);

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

        layout_to_image = new Layout_to_Image(PresentPicActivity.this, fl1);
        layouttoimage1 = new Layout_to_Image(PresentPicActivity.this, fl2);

        bitmap = layout_to_image.convert_layout();
        bitmap1 = layouttoimage1.convert_layout();

        Uri tempUri = getImageUri(getApplicationContext(), bitmap);

        Uri tempuri1 = getImageUri(getApplicationContext(), bitmap1);

        // CALL THIS METHOD TO GET THE ACTUAL PATH
        File finalFile = new File(getRealPathFromURI(tempUri));

        File finalefile1 = new File(getRealPathFromURI(tempuri1));


        String feedbackId = prefManager.getFeedBackId();
        String canId =canID;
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
        Call<UploadObject> fileUpload = uploadService.form2WithTwoImage(fileToUpload, fileToUpload1, canId, feedbackId, currentLat, currentLong, img_1_name, img_2_name, img_3_name, img_4_name, img_5_name, img1_file_name, img2_file_name, img3_file_name, img4_file_name, img5_file_name, autoIncID,operation);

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

    private void threeImage() {
        Log.d("apihit", "3");
        String canId;

        Layout_to_Image layout_to_image, layouttoimage1, layouttoimage2;

        Bitmap bitmap, bitmap1, bitmap2;

        layout_to_image = new Layout_to_Image(PresentPicActivity.this, fl1);
        layouttoimage1 = new Layout_to_Image(PresentPicActivity.this, fl2);
        layouttoimage2 = new Layout_to_Image(PresentPicActivity.this, fl3);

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


        MultipartBody.Part fileToUpload = null;
        MultipartBody.Part fileToUpload1 = null;

        String feedbackId = prefManager.getFeedBackId();
        if (prefManager.getUserRole().equals("candidate")){
             canId = canID;
        }else {
             canId = canID;
        }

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
        RequestBody mFile2 = RequestBody.create(MediaType.parse(".jpg"), finalefile2);
        MultipartBody.Part fileToUpload2 = MultipartBody.Part.createFormData("file", finalefile2.getName(), mFile2);
        RequestBody filename2 = RequestBody.create(MediaType.parse("text/plain"), finalefile2.getName());


        progressDialog.show();
        Call<UploadObject> fileUpload = uploadService.form2WithThreeImage(fileToUpload, fileToUpload1, fileToUpload2, canId, feedbackId, currentLat, currentLong, img_1_name, img_2_name, img_3_name, img_4_name, img_5_name, img1_file_name, img2_file_name, img3_file_name, img4_file_name, img5_file_name, autoIncID,operation);

        fileUpload.enqueue(new Callback<UploadObject>() {
            @Override
            public void onResponse(Call<UploadObject> call, retrofit2.Response<UploadObject> response) {
                progressDialog.dismiss();
                UploadObject up = response.body();
                if (up.getResponseCode() == 0) {


                    successAlert();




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

        layout_to_image = new Layout_to_Image(PresentPicActivity.this, fl1);
        layouttoimage1 = new Layout_to_Image(PresentPicActivity.this, fl2);
        layouttoimage2 = new Layout_to_Image(PresentPicActivity.this, fl3);
        layouttoimage3 = new Layout_to_Image(PresentPicActivity.this, fl4);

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
        String canId =canID;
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
        Call<UploadObject> fileUpload = uploadService.form2WithFourImage(fileToUpload, fileToUpload1, fileToUpload2, fileToUpload3, canId, feedbackId, currentLat, currentLong, img_1_name, img_2_name, img_3_name, img_4_name, img_5_name, img1_file_name, img2_file_name, img3_file_name, img4_file_name, img5_file_name, autoIncID,operation);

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

        layout_to_image = new Layout_to_Image(PresentPicActivity.this, fl1);
        layouttoimage1 = new Layout_to_Image(PresentPicActivity.this, fl2);
        layouttoimage2 = new Layout_to_Image(PresentPicActivity.this, fl3);
        layouttoimage3 = new Layout_to_Image(PresentPicActivity.this, fl4);
        layouttoimage4 = new Layout_to_Image(PresentPicActivity.this, fl5);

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
        String canId = canID;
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
        Call<UploadObject> fileUpload = uploadService.form2WithFiveImage(fileToUpload, fileToUpload1, fileToUpload2, fileToUpload3, fileToUpload4, canId, feedbackId, currentLat, currentLong, img_1_name, img_2_name, img_3_name, img_4_name, img_5_name, img1_file_name, img2_file_name, img3_file_name, img4_file_name, img5_file_name, autoIncID,operation);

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


    private void successAlert() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(PresentPicActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.succes_alert, null);
        dialogBuilder.setView(dialogView);
        LinearLayout llAddMore = (LinearLayout) dialogView.findViewById(R.id.llAddMore);


        llAddMore.setVisibility(View.GONE);
        TextView tvContinue=(TextView)dialogView.findViewById(R.id.tvContinue);

        tvContinue.setText("OK");
        TextView tvSucces=(TextView)dialogView.findViewById(R.id.tvSucces);
        tvSucces.setText("Permanent Address Details Submitted Successfully ");


        LinearLayout llContinue = (LinearLayout) dialogView.findViewById(R.id.llContinue);
        llContinue.setVisibility(View.VISIBLE);
        llContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PresentPicActivity.this, LoginDashboardActivity.class);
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

    private void getResidanceList() {
        String localurl = AppData.localUrl + "ManageResidentialFeedBackGet?candidateId=" + prefManager.getCandCandId() + "&address_type=Present%20Address";
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/api/ManageResidentialFeedBackGet?candidateId=" + prefManager.getCandCandId() + "&address_type=Present%20Address";
        Log.d("residancelist", surl);
        final ProgressDialog progressBar = new ProgressDialog(PresentPicActivity.this);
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
                                    llImg4.setVisibility(View.VISIBLE);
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
                                        img_2_name = obj.optString("img_2_name");
                                        img_3_name = obj.optString("img_3_name");
                                        img_4_name = obj.optString("img_4_name");
                                        img_5_name = obj.optString("img_5_name");
                                        img1_file_name = obj.optString("img1_file_name");
                                        img2_file_name = obj.optString("img2_file_name");
                                        img3_file_name = obj.optString("img3_file_name");
                                        img4_file_name = obj.optString("img4_file_name");
                                        img5_file_name = obj.optString("img5_file_name");
                                        if (img_1_name.equals("")){
                                            operation="0";
                                        }else {
                                            operation="1";
                                        }



                                    String created_on = obj.optString("created_on");
                                    docId = obj.optString("doc_id");
                                    serverReportStatus = obj.optString("reportStatus");
                                    autoIncID=docId;


                                }


                            } else {
                                imgPic1.setImageResource(R.drawable.noimage);
                                imgPic2.setImageResource(R.drawable.noimage);
                                imgPic3.setImageResource(R.drawable.noimage);
                                imgPic4.setImageResource(R.drawable.noimage);
                                imgPic5.setImageResource(R.drawable.noimage);
                                llImg2.setVisibility(View.GONE);
                                llImg3.setVisibility(View.GONE);
                                llImg4.setVisibility(View.GONE);
                                llImg5.setVisibility(View.GONE);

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
                                    operation = "0";
                                    autoIncID=prefManager.getPresentautoIncId();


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
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

    }

    private void showInternetAlert() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(PresentPicActivity.this, R.style.CustomDialogNew);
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
        String path = MediaStore.Images.Media.insertImage(inContext.getContentResolver(), inImage, "Title", null);
        return Uri.parse(path);
    }

    public String getRealPathFromURI(Uri uri) {
        Cursor cursor = getContentResolver().query(uri, null, null, null, null);
        cursor.moveToFirst();
        int idx = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA);
        return cursor.getString(idx);
    }


    private void canOrNot(){
        if (prefManager.getUserRole().equals("candidate")){


                threeImage();





        }else {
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


}
