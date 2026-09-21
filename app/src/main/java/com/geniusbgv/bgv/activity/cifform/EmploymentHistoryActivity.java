package com.geniusbgv.bgv.activity.cifform;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.util.Patterns;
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
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.LinearLayoutManager;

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
import com.geniusbgv.bgv.adapter.EmployeeHistoryAdapter;
import com.geniusbgv.bgv.databinding.ActivityEmploymentHistoryBinding;
import com.geniusbgv.bgv.model.CIF_Option_Model;
import com.geniusbgv.bgv.model.EmployeeHistoryModel;
import com.geniusbgv.bgv.utility.Api;
import com.geniusbgv.bgv.utility.AppData;
import com.geniusbgv.bgv.utility.DateFormatConversion;
import com.geniusbgv.bgv.utility.FileToBase64Converter;
import com.geniusbgv.bgv.utility.FindDocumentInformation;
import com.geniusbgv.bgv.utility.PrefManager;
import com.geniusbgv.bgv.utility.RealPathUtil;
import com.squareup.picasso.Picasso;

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
import java.io.InputStream;
import java.io.OutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class EmploymentHistoryActivity extends AppCompatActivity {
    private static final String TAG = "Employment_History";
    ActivityEmploymentHistoryBinding binding;
    int mYear, mMonth, mDay;
    Bitmap bitmap;
    String userChoosenTask, userChoosenTask1, userChoosenTask2;
    JSONObject outerObject;
    String[] id_proff = {"please select", "Release Letter/Service Certificate", "Last Pay Slip", "Offer Letter", "Any other"};
    /*String[] id_proff1 = {"please select", "Release Letter/Service Certificate", "Last Pay Slip", "Offer Letter", "Any other"};
    String[] id_proff2 = {"please select", "Release Letter/Service Certificate", "Last Pay Slip", "Offer Letter", "Any other"};*/
    ArrayList<String> idlist;
    ArrayList<String> id1list;
    ArrayList<String> id2list;
    ArrayAdapter id_p;
    ArrayAdapter id_p1;
    ArrayAdapter id_p2;
    String doc1_item, doc2_item, doc3_item,doc4_item;
    String firstImage;
    //String emailPattern = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+";
    String emailPattern = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    boolean CheckResponseStatus;
    String firstimage, firstimage1, firstimage2,firstimage3, ext="", ext1="", ext2="",ext3="", image_extn = "", image_extn1 = "", image_extn2 = "",image_extn3="";
    AlertDialog alerDialog1;
    String previous1DOJ = "00-00-0000";
    String previous1DOL = "00-00-0000";
    String previous2DOJ = "00-00-0000";
    String previous2DOL = "00-00-0000";
    PrefManager prefManager;
    String dol = "";
    private Uri fileUri, fileUri1, fileUri2;
    private String filePath, filePath1, filePath2, current_position, previous_position, previous_position2;
    int fileFlag = 0;
    ArrayList<EmployeeHistoryModel> empHistoryList = new ArrayList<>();
    EmployeeHistoryAdapter employeeHistoryAdapter;
    int PDF_SELECTION_1 = 11, PDF_SELECTION_2 = 12, PDF_SELECTION_3 = 13;
    private Call downloadCall1,downloadCall2,downloadCall3,downloadCall4;
    File compressFile1,compressFile2,compressFile3;
    private static final ExecutorService executorService = Executors.newFixedThreadPool(4);  // 4 threads for concurrent downloads
    String new_file_link_1, new_file_link_2, new_file_link_3, doc_type_1,doc_type_2,doc_type_3;
    private final static int INTERVAL = 3500;
    MyCountDownTimer myCountDownTimer;
    int editableflag=0;
    String EmploymentId="0";
    String callFrom="";
    AppDatabase appDatabase;
    String DOJ="",DOL="";
    AlertDialog alertDialog;
    boolean isDocument2 = false,isDocument3 = false;
    String currentEmployerConsent = "0";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_employment_history);
        initializer();

        onclick();

    }

    private void initializer() {
        appDatabase = AppDatabase.getDatabaseInstance(this);
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("from")){
            callFrom = intent.getStringExtra("from");
        } else {
            callFrom = "";
        }
        prefManager = new PrefManager(EmploymentHistoryActivity.this);
        binding.anotherPic3Edittext.setVisibility(View.GONE);
        binding.anotherPic2Edittext.setVisibility(View.GONE);
        binding.anotherPic1Edittext.setVisibility(View.GONE);
        binding.imgTakeEmpHistory.setVisibility(View.GONE);
        binding.imgTake1EmpHistory.setVisibility(View.GONE);
        binding.imgTakeEmp2History.setVisibility(View.GONE);
        binding.rvEmpView.setLayoutManager(new LinearLayoutManager(this));
        /*id_proff.add("please select");
        id_proff.add("Release Letter/Service Certificate");
        id_proff.add("Last Pay Slip");
        id_proff.add("Any other");*/
        idlist = new ArrayList<>(Arrays.asList(id_proff));
        id_p = new ArrayAdapter(this, android.R.layout.simple_spinner_item, idlist);
        id_p.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.doc1Spinner.setAdapter(id_p);
        id1list = new ArrayList<>(Arrays.asList(id_proff));
        id_p1 = new ArrayAdapter(this, android.R.layout.simple_spinner_item, idlist);
        //id_p1 = new ArrayAdapter(this, android.R.layout.simple_spinner_item, id1list);
        id_p1.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.doc2Spinner.setAdapter(id_p1);
        id2list = new ArrayList<>(Arrays.asList(id_proff));
        id_p2 = new ArrayAdapter(this, android.R.layout.simple_spinner_item, idlist);
        //id_p2 = new ArrayAdapter(this, android.R.layout.simple_spinner_item, id2list);
        id_p2.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.doc3Spinner.setAdapter(id_p2);
        myCountDownTimer = new MyCountDownTimer(10000, 1000);
        myCountDownTimer.start();


        if (AppData.editflag==1){
            binding.llStep.setVisibility(View.GONE);
            binding.llStepProgress.setVisibility(View.GONE);
            binding.llStepEdit.setVisibility(View.VISIBLE);
            checkAvailibity();
            current_company_details();

        }else {

        }


        // binding.llCurrent.setVisibility(View.GONE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
//        bitmap = (Bitmap) data.getExtras().get("data");
//        activityEmploymentHistoryBinding.imgCaptureEmpHistory.setImageBitmap(bitmap);
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == 1) {
                onSelectFromGalleryResult(data);
                converttobase64gallary(data);
                fileFlag = 1;
            } else if (requestCode == 0) {
                onCaptureImageResult(data);
                converttobase64img(data);
                fileFlag = 1;
            } else if (requestCode == 2) {
                onSelectFromGalleryResult1(data);
                converttobase64gallary1(data);
                fileFlag = 1;
            } else if (requestCode == 3) {
                onCaptureImageResult1(data);
                converttobase64img1(data);
                fileFlag = 1;
            } else if (requestCode == 4) {
                onSelectFromGalleryResult2(data);
                converttobase64gallary2(data);
                fileFlag = 1;
            } else if (requestCode == 5) {
                onCaptureImageResult2(data);
                converttobase64img2(data);
                fileFlag = 1;
            } else if (requestCode == 11) {
                try {
                    oncapturepdf(data);
                } catch (IOException e) {
                    e.printStackTrace();
                }
                fileFlag = 1;
            } else if (requestCode == 12) {
                try {
                    oncapturepdf1(data);
                } catch (IOException e) {
                    e.printStackTrace();
                }
                fileFlag = 1;
            } else if (requestCode == 13) {
                try {
                    oncapturepdf2(data);
                } catch (IOException e) {
                    e.printStackTrace();
                }
                fileFlag = 1;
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
        if (!doc1_item.equals("please select")){
            try {
                int index = idlist.indexOf(doc1_item);
                idlist.remove(index);
            }catch (Exception e){}

            binding.doc1Spinner.setEnabled(false);
        }
    }


    private void converttobase64img1(Intent data) {
        Bitmap thumbnail = (Bitmap) data.getExtras().get("data");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        thumbnail.compress(Bitmap.CompressFormat.JPEG, 90, bytes);
        byte[] imageBytes = bytes.toByteArray();
        firstimage1 = Base64.encodeToString(imageBytes, Base64.DEFAULT);
        image_extn1 = firstimage1 + "_" + ext1 + "_" + doc2_item;
        Log.d("imageextension", image_extn1);
        if (!doc2_item.equals("please select")){
            try {
                int index = idlist.indexOf(doc2_item);
                idlist.remove(index);
            }catch (Exception e){}
            binding.doc2Spinner.setEnabled(false);
        }
    }

    private void converttobase64img2(Intent data) {
        Bitmap thumbnail = (Bitmap) data.getExtras().get("data");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        thumbnail.compress(Bitmap.CompressFormat.JPEG, 90, bytes);
        byte[] imageBytes = bytes.toByteArray();
        firstimage2 = Base64.encodeToString(imageBytes, Base64.DEFAULT);
        image_extn2 = firstimage2 + "_" + ext2 + "_" + doc3_item;
        Log.d("imageextension", image_extn2);
        if (!doc3_item.equals("please select")){
            try {
                int index = idlist.indexOf(doc3_item);
                idlist.remove(index);
            }catch (Exception e){}
            binding.doc3Spinner.setEnabled(false);
        }
    }

    private void converttobase64gallary(Intent data) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                Bitmap bm = null;
                if (data != null) {
                    try {
                        bm = MediaStore.Images.Media.getBitmap(getApplicationContext().getContentResolver(), data.getData());
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                bm.compress(Bitmap.CompressFormat.JPEG, 0, bytes);
                byte[] imageBytes = bytes.toByteArray();
                firstimage = Base64.encodeToString(imageBytes, Base64.DEFAULT);
                Log.d("firstgallary", firstimage);
                image_extn = firstimage + "_" + ext + "_" + doc1_item;
                Log.d("imageextension", image_extn);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Picasso.get()
                                .load(data.getData())        // Load the image from the URL
                                .placeholder(R.drawable.loading_image)
                                .error(R.drawable.warning)
                                .into(binding.imgCap1);
                        //binding.doc1Spinner.setEnabled(false);
                        /*binding.doc2Spinner.setSelection(0);
                        binding.imgCap1.setEnabled(false);
                        binding.doc1Spinner.setEnabled(false);*/

                        if (!doc1_item.equals("please select")){
                            try {
                                int index = idlist.indexOf(doc1_item);
                                idlist.remove(index);
                            }catch (Exception e){}

                            binding.doc1Spinner.setEnabled(false);
                        }
                    }
                });
            }
        }).start();
    }

    private void converttobase64gallary1(Intent data) {
        new Thread(new Runnable() {
            @Override
            public void run() {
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
                Log.d("imageextension", image_extn1);

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Picasso.get()
                                .load(data.getData())        // Load the image from the URL
                                .placeholder(R.drawable.loading_image)
                                .error(R.drawable.warning)
                                .into(binding.imgCap2);
                        id_p2.notifyDataSetChanged();
                        //binding.doc2Spinner.setEnabled(false);
                        /*binding.doc3Spinner.setSelection(0);
                        binding.imgCap2.setEnabled(false);
                        binding.doc2Spinner.setEnabled(false);*/
                        if (!doc2_item.equals("please select")){
                            try {
                                int index = idlist.indexOf(doc2_item);
                                idlist.remove(index);
                            }catch (Exception e){}
                            binding.doc2Spinner.setEnabled(false);
                        }
                    }
                });
            }
        }).start();
    }

    private void converttobase64gallary2(Intent data) {
        new Thread(new Runnable() {
            @Override
            public void run() {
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
                Log.d("imageextension", image_extn2);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Picasso.get()
                                .load(data.getData())        // Load the image from the URL
                                .placeholder(R.drawable.loading_image)
                                .error(R.drawable.warning)
                                .into(binding.imgCap3);
                        //binding.doc3Spinner.setEnabled(false);
                        /*binding.imgCap3.setEnabled(false);
                        binding.doc3Spinner.setEnabled(false);*/
                        if (!doc3_item.equals("please select")){
                            try {
                                int index = idlist.indexOf(doc3_item);
                                idlist.remove(index);
                            }catch (Exception e){}
                            binding.doc3Spinner.setEnabled(false);
                        }
                    }
                });
            }
        }).start();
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
                Intent intent = new Intent(EmploymentHistoryActivity.this, CandidateDashboardActivity.class);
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
        binding.llCurrentClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (binding.llCurrent.getVisibility() == View.GONE) {
                    binding.llCurrent.setVisibility(View.VISIBLE);
                } else {
                    binding.llCurrent.setVisibility(View.GONE);

                }
            }
        });
        binding.llPrevois1Click.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (binding.llPrevious1.getVisibility() == View.GONE) {
                    binding.llPrevious1.setVisibility(View.VISIBLE);
                } else {
                    binding.llPrevious1.setVisibility(View.GONE);

                }
            }
        });
        binding.llPrevois2Click.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (binding.llPrevoius2.getVisibility() == View.GONE) {
                    binding.llPrevoius2.setVisibility(View.VISIBLE);
                } else {
                    binding.llPrevoius2.setVisibility(View.GONE);
                }
            }
        });
        binding.empperiodddjimg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final Calendar c = Calendar.getInstance();
                mYear = c.get(Calendar.YEAR);
                mMonth = c.get(Calendar.MONTH);
                mDay = c.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(EmploymentHistoryActivity.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        binding.empperiodddjtext.setText(year + "-" + (month + 1) + "-" + dayOfMonth);
                        DOJ = year + "-" + (month + 1) + "-" + dayOfMonth;
                    }
                }, mYear, mMonth, mDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
                datePickerDialog.show();

            }
        });
        binding.empperioddolimg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                final Calendar today = Calendar.getInstance();
//                MonthPickerDialog.Builder builder=new MonthPickerDialog.Builder(EmploymentHistory.this, new MonthPickerDialog.OnDateSetListener() {
//                    @Override
//                    public void onDateSet(int selectedMonth, int selectedYear) {
//                        activityEmploymentHistoryBinding.empperioddoltext.setText((selectedMonth+1)+"-"+selectedYear);
//                    }
//                },today.get(Calendar.YEAR),today.get(Calendar.MONTH));
//                builder.setActivatedMonth(Calendar.JULY)
//                        .setMinYear(1970)
//                        .setActivatedYear(2021)
//                        .setMaxYear(2030)
//                        .setMinMonth(Calendar.FEBRUARY)
//                        .setTitle("Select trading month")
//                        .setMonthRange(Calendar.JANUARY, Calendar.DECEMBER).build().show();
                final Calendar c = Calendar.getInstance();
                mYear = c.get(Calendar.YEAR);
                mMonth = c.get(Calendar.MONTH);
                mDay = c.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(EmploymentHistoryActivity.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        binding.empperioddoltext.setText(year + "-" + (month + 1) + "-" + dayOfMonth);
                        DOL = year + "-" + (month + 1) + "-" + dayOfMonth;
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-M-d");
                        Date DOL_Date = null;
                        try {
                            DOL_Date = sdf.parse(DOL);
                        } catch (ParseException e) {
                            e.printStackTrace();
                        }

                        SimpleDateFormat df = new SimpleDateFormat("yyyy-M-d");
                        Date DOJ_Date = null;
                        try {
                            DOJ_Date = df.parse(DOJ);
                        } catch (ParseException e) {
                            e.printStackTrace();
                        }

                        if (DOL_Date.getTime() < DOJ_Date.getTime() || DOL_Date.getTime() == DOJ_Date.getTime()) {
                            shoeDialog("The date of joining should not be later than the date of leaving.");
                        } else {

                        }
                    }
                }, mYear, mMonth, mDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
                datePickerDialog.show();

            }
        });
        binding.empperiodddj1img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                final Calendar today = Calendar.getInstance();
//                MonthPickerDialog.Builder builder=new MonthPickerDialog.Builder(EmploymentHistory.this, new MonthPickerDialog.OnDateSetListener() {
//                    @Override
//                    public void onDateSet(int selectedMonth, int selectedYear) {
//                        activityEmploymentHistoryBinding.empperiodddj1text.setText((selectedMonth+1)+"-"+selectedYear);
//                    }
//                },today.get(Calendar.YEAR),today.get(Calendar.MONTH));
//                builder.setActivatedMonth(Calendar.JULY)
//                        .setMinYear(1970)
//                        .setActivatedYear(2021)
//                        .setMaxYear(2030)
//                        .setMinMonth(Calendar.FEBRUARY)
//                        .setTitle("Select trading month")
//                        .setMonthRange(Calendar.JANUARY, Calendar.DECEMBER).build().show();
                final Calendar c = Calendar.getInstance();
                mYear = c.get(Calendar.YEAR);
                mMonth = c.get(Calendar.MONTH);
                mDay = c.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(EmploymentHistoryActivity.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        binding.empperiodddj1text.setText(year + "-" + (month + 1) + "-" + dayOfMonth);

                    }
                }, mYear, mMonth, mDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
                datePickerDialog.show();

            }
        });
        binding.empperioddol1img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                final Calendar today = Calendar.getInstance();
//                MonthPickerDialog.Builder builder=new MonthPickerDialog.Builder(EmploymentHistory.this, new MonthPickerDialog.OnDateSetListener() {
//                    @Override
//                    public void onDateSet(int selectedMonth, int selectedYear) {
//                        activityEmploymentHistoryBinding.empperioddol1text.setText((selectedMonth+1)+"-"+selectedYear);
//                    }
//                },today.get(Calendar.YEAR),today.get(Calendar.MONTH));
//                builder.setActivatedMonth(Calendar.JULY)
//                        .setMinYear(1970)
//                        .setActivatedYear(2021)
//                        .setMaxYear(2030)
//                        .setMinMonth(Calendar.FEBRUARY)
//                        .setTitle("Select trading month")
//                        .setMonthRange(Calendar.JANUARY, Calendar.DECEMBER).build().show();
                final Calendar c = Calendar.getInstance();
                mYear = c.get(Calendar.YEAR);
                mMonth = c.get(Calendar.MONTH);
                mDay = c.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(EmploymentHistoryActivity.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        binding.empperioddol1text.setText(year + "-" + (month + 1) + "-" + dayOfMonth);

                    }
                }, mYear, mMonth, mDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
                datePickerDialog.show();
            }
        });
        binding.empperiodddj2img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                final Calendar today = Calendar.getInstance();
//                MonthPickerDialog.Builder builder=new MonthPickerDialog.Builder(EmploymentHistory.this, new MonthPickerDialog.OnDateSetListener() {
//                    @Override
//                    public void onDateSet(int selectedMonth, int selectedYear) {
//                        activityEmploymentHistoryBinding.empperiodddj2text.setText((selectedMonth+1)+"-"+selectedYear);
//                    }
//                },today.get(Calendar.YEAR),today.get(Calendar.MONTH));
//                builder.setActivatedMonth(Calendar.JULY)
//                        .setMinYear(1970)
//                        .setActivatedYear(2021)
//                        .setMaxYear(2030)
//                        .setMinMonth(Calendar.FEBRUARY)
//                        .setTitle("Select trading month")
//                        .setMonthRange(Calendar.JANUARY, Calendar.DECEMBER).build().show();
                final Calendar c = Calendar.getInstance();
                mYear = c.get(Calendar.YEAR);
                mMonth = c.get(Calendar.MONTH);
                mDay = c.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(EmploymentHistoryActivity.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        binding.empperiodddj2text.setText(year + "-" + (month + 1) + "-" + dayOfMonth);

                    }
                }, mYear, mMonth, mDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
                datePickerDialog.show();
            }
        });
        binding.empperioddol2img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                final Calendar today = Calendar.getInstance();
//                MonthPickerDialog.Builder builder=new MonthPickerDialog.Builder(EmploymentHistory.this, new MonthPickerDialog.OnDateSetListener() {
//                    @Override
//                    public void onDateSet(int selectedMonth, int selectedYear) {
//                        activityEmploymentHistoryBinding.empperioddol2text.setText((selectedMonth+1)+"-"+selectedYear);
//                    }
//                },today.get(Calendar.YEAR),today.get(Calendar.MONTH));
//                builder.setActivatedMonth(Calendar.JULY)
//                        .setMinYear(1970)
//                        .setActivatedYear(2021)
//                        .setMaxYear(2030)
//                        .setMinMonth(Calendar.FEBRUARY)
//                        .setTitle("Select trading month")
//                        .setMonthRange(Calendar.JANUARY, Calendar.DECEMBER).build().show();
                final Calendar c = Calendar.getInstance();
                mYear = c.get(Calendar.YEAR);
                mMonth = c.get(Calendar.MONTH);
                mDay = c.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(EmploymentHistoryActivity.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        binding.empperioddol2text.setText(year + "-" + (month + 1) + "-" + dayOfMonth);

                    }
                }, mYear, mMonth, mDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
                datePickerDialog.show();
            }
        });
        binding.imgTakeEmpHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                /*Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                startActivityForResult(intent, 0);*/

                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.setType("application/pdf");  // Set MIME type to PDF
                //intent.setType("text/html");  // Set MIME type to html file
                intent.addCategory(Intent.CATEGORY_OPENABLE);  // Only allow openable files
                startActivityForResult(intent, 0);  // Start the file picker activity
            }
        });
        binding.permanentRadioButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.permanentRadioButton.setChecked(true);
                binding.contractualRadioButton.setChecked(false);
            }
        });
        binding.permanent1RadioButton1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.permanent1RadioButton1.setChecked(true);
                binding.contractual1RadioButton1.setChecked(false);
            }
        });
        binding.permanent2RadioButton2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.permanent2RadioButton2.setChecked(true);
                binding.contractual2RadioButton2.setChecked(false);
            }
        });
        binding.contractual1RadioButton1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.permanent1RadioButton1.setChecked(false);
                binding.contractual1RadioButton1.setChecked(true);
            }
        });
        binding.contractual2RadioButton2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.contractual2RadioButton2.setChecked(true);
                binding.permanent2RadioButton2.setChecked(false);
            }
        });
        binding.contractualRadioButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.permanentRadioButton.setChecked(false);
                binding.contractualRadioButton.setChecked(true);
            }
        });
        binding.imgTakeEmpHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectImage();
            }
        });
        binding.imgTake1EmpHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectImage1();
            }
        });
        binding.imgTakeEmp2History.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectImage2();
            }
        });
        binding.employerhistoryEmpSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                appDatabase.CIFDao().insert(new CIF_Option_Model(4,"Edit Employment Information"));
                if (binding.employerhistoryEmpName.getText().toString().trim().equals("")) {
                    Toast.makeText(EmploymentHistoryActivity.this, "Please Enter Employer Name", Toast.LENGTH_SHORT).show();
                    return;
                }
                //binding.employmenthistoryEmpCurrentcontactnumber.getText().toString()
                if (binding.employmenthistoryEmpCurrentcontactnumber.getText().toString().trim().equals("")) {
                    Toast.makeText(EmploymentHistoryActivity.this, "Please Enter Employer Contact No.", Toast.LENGTH_SHORT).show();
                    return;
                } else if (binding.employmenthistoryEmpCurrentcontactnumber.getText().toString().trim().length() < 10){
                    Toast.makeText(EmploymentHistoryActivity.this, "Please Enter Valid Employer Contact No.", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (binding.employerhistoryEmpCode.getText().toString().trim().equals("")) {
                    Toast.makeText(EmploymentHistoryActivity.this, "Please Enter Employer code", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (binding.employerhistoryEmpDesig.getText().toString().trim().equals("")) {
                    Toast.makeText(EmploymentHistoryActivity.this, "Please Enter Employer designation", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (binding.employerhistoryEmpDept.getText().toString().trim().equals("")) {
                    Toast.makeText(EmploymentHistoryActivity.this, "Please Enter Employer Department", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (binding.empperiodddjtext.getText().toString().trim().equals("")) {
                    Toast.makeText(EmploymentHistoryActivity.this, "Please Enter Employer joining date", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (binding.employerhistoryEmpLastctc.getText().toString().trim().equals("")) {
                    Toast.makeText(EmploymentHistoryActivity.this, "Please Enter Employer Last CTC", Toast.LENGTH_SHORT).show();
                    return;
                } else if (binding.employerhistoryEmpLastctc.getText().toString().trim().length() < 5){
                    Toast.makeText(EmploymentHistoryActivity.this, "Please Enter Correct CTC Amount", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (binding.employerhistoryEmpReportingManager.getText().toString().trim().equals("")) {
                    Toast.makeText(EmploymentHistoryActivity.this, "Please Enter Employer Reporting Managers name", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (binding.employerhistoryEmpReportingManagerContactNo.getText().toString().trim().equals("")) {
                    Toast.makeText(EmploymentHistoryActivity.this, "Please Enter Employer Reporting Managers Contact No.", Toast.LENGTH_SHORT).show();
                    return;
                } else if (binding.employerhistoryEmpReportingManagerContactNo.getText().toString().trim().length() < 10){
                    Toast.makeText(EmploymentHistoryActivity.this, "Please Enter Valid Employer Reporting Managers Contact No.", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (binding.employerhistoryEmpReportingManagerEmailId.getText().toString().trim().equals("")) {
                    Toast.makeText(EmploymentHistoryActivity.this, "Please Enter Employer Reporting Managers Email Id", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!isValidEmail(binding.employerhistoryEmpReportingManagerEmailId.getText().toString().trim())) {
                //if (!binding.employerhistoryEmpReportingManagerEmailId.getText().toString().trim().matches(emailPattern)) {
                    Toast.makeText(EmploymentHistoryActivity.this, "please enter a valid Reporting managers email address", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (binding.employerhistoryEmpHrName.getText().toString().trim().equals("")) {
                    Toast.makeText(EmploymentHistoryActivity.this, "Please Enter Employer HR name", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (binding.employerhistoryEmpContactNo.getText().toString().trim().equals("")) {
                    Toast.makeText(EmploymentHistoryActivity.this, "Please Enter Employer HR Contact number", Toast.LENGTH_SHORT).show();
                    return;
                } else if (binding.employerhistoryEmpContactNo.getText().toString().trim().length() < 10){
                    Toast.makeText(EmploymentHistoryActivity.this, "Please Enter Valid Employer HR Contact number", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (binding.employerhistoryEmpEmailId.getText().toString().trim().equals("")) {
                    Toast.makeText(EmploymentHistoryActivity.this, "Please Enter Employer HR Email Id", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!isValidEmail(binding.employerhistoryEmpEmailId.getText().toString().trim())) {
                //if (!binding.employerhistoryEmpEmailId.getText().toString().trim().matches(emailPattern)) {
                    Toast.makeText(EmploymentHistoryActivity.this, "please enter a valid Hr email address", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (CheckResponseStatus) {
                    // update_emp_history_data();
                    if (fileFlag == 1) {
                        employment_details_submit(Api.sUpdateEmploymentHistory);
                    } else {
                        Toast.makeText(EmploymentHistoryActivity.this, "Please upload at least one file.", Toast.LENGTH_LONG).show();
                    }

                    //employment_details_submit(Api.sEmploymentHistory);

                } else {
                    if (fileFlag == 1) {
                        //employment_details_submit("https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIF/EmploymentHistory");
                        employment_details_submit(Api.sUpdateEmploymentHistory);
                        //employment_details_submit(Api.sEmploymentHistory);
                    } else {
                        Toast.makeText(EmploymentHistoryActivity.this, "Please upload at least one file.", Toast.LENGTH_LONG).show();
                    }
                }
//                    Intent ioa=new Intent(getApplicationContext(), DeclarationAgain.class);
//                    startActivity(ioa);
                //Toast.makeText(EmploymentHistory.this, "please select the document you want to submit", Toast.LENGTH_SHORT).show();

            }
        });

        binding.employerhistoryEmpSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (empHistoryList.size() > 0){
                    if (callFrom.equals("popup")){
                        Intent intent = new Intent(EmploymentHistoryActivity.this, CandidateDashboardActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Intent intent = new Intent(EmploymentHistoryActivity.this, RefrenceCheck.class);
                        startActivity(intent);
                        finish();
                    }
                } else {
                    Toast.makeText(EmploymentHistoryActivity.this, "Please Add Your Employment Information", Toast.LENGTH_LONG).show();
                }
            }
        });


        binding.positionRadioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (binding.positionRadioGroup.getCheckedRadioButtonId() != -1) {
                    int id = binding.positionRadioGroup.getCheckedRadioButtonId();
                    RadioButton radioButton = binding.positionRadioGroup.findViewById(id);
                    current_position = String.valueOf(radioButton.getText());

                    //Toast.makeText(MainActivity.this, radioButton.getText(), Toast.LENGTH_SHORT).show();
                }
            }
        });
        binding.positionprevious1RadioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (binding.positionprevious1RadioGroup.getCheckedRadioButtonId() != -1) {
                    int id = binding.positionprevious1RadioGroup.getCheckedRadioButtonId();
                    RadioButton radioButton = binding.positionprevious1RadioGroup.findViewById(id);
                    previous_position = String.valueOf(radioButton.getText());

                    //Toast.makeText(MainActivity.this, radioButton.getText(), Toast.LENGTH_SHORT).show();
                }
            }
        });
        binding.positionprevious2RadioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (binding.positionprevious2RadioGroup.getCheckedRadioButtonId() != -1) {
                    int id = binding.positionprevious2RadioGroup.getCheckedRadioButtonId();
                    RadioButton radioButton = binding.positionprevious2RadioGroup.findViewById(id);
                    previous_position2 = String.valueOf(radioButton.getText());

                    //Toast.makeText(MainActivity.this, radioButton.getText(), Toast.LENGTH_SHORT).show();
                }
            }
        });
        binding.doc1Spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                doc1_item = parent.getItemAtPosition(position).toString();
                if (doc1_item.equals("please select")) {
                    binding.imgTakeEmpHistory.setVisibility(View.GONE);
                    binding.anotherPic1Edittext.setVisibility(View.GONE);
                    //activityEmploymentHistoryBinding.imgTakeEmpHistory.setVisibility(View.GONE);
                } else if (doc1_item.equals("Offer Letter")) {
                    binding.imgTakeEmpHistory.setVisibility(View.VISIBLE);
                    binding.anotherPic1Edittext.setVisibility(View.GONE);
                    /*idlist.remove(position);
                    id1list.remove(position);
                    id2list.remove(position);*/
                } else if (doc1_item.equals("Release Letter/Service Certificate")) {
                    binding.imgTakeEmpHistory.setVisibility(View.VISIBLE);
                    binding.anotherPic1Edittext.setVisibility(View.GONE);
                    /*idlist.remove(position);
                    id1list.remove(position);
                    id2list.remove(position);*/
                } else if (doc1_item.equals("Last Pay Slip")) {
                    binding.imgTakeEmpHistory.setVisibility(View.VISIBLE);
                    binding.anotherPic1Edittext.setVisibility(View.GONE);
                    /*idlist.remove(position);
                    id1list.remove(position);
                    id2list.remove(position);*/
                } else if (doc1_item.equals("Any other")) {
                    binding.imgTakeEmpHistory.setVisibility(View.VISIBLE);
                    binding.anotherPic1Edittext.setVisibility(View.VISIBLE);
                    /*idlist.remove(position);
                    id1list.remove(position);
                    id2list.remove(position);*/
                } else {
                    binding.imgTakeEmpHistory.setVisibility(View.VISIBLE);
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

                if (doc2_item.equals("please select")) {
                    binding.imgTake1EmpHistory.setVisibility(View.GONE);
                    binding.anotherPic2Edittext.setVisibility(View.GONE);

                } else if (doc2_item.equals("Offer Letter")) {
                    binding.imgTake1EmpHistory.setVisibility(View.VISIBLE);
                    binding.anotherPic2Edittext.setVisibility(View.GONE);
                    /*idlist.remove(position);
                    id1list.remove(position);
                    id2list.remove(position);*/
                } else if (doc2_item.equals("Release Letter/Service Certificate")) {
                    binding.imgTake1EmpHistory.setVisibility(View.VISIBLE);
                    binding.anotherPic2Edittext.setVisibility(View.GONE);
                    /*idlist.remove(position);
                    id1list.remove(position);
                    id2list.remove(position);*/
                } else if (doc2_item.equals("Last Pay Slip")) {
                    binding.imgTake1EmpHistory.setVisibility(View.VISIBLE);
                    binding.anotherPic2Edittext.setVisibility(View.GONE);
                    /*idlist.remove(position);
                    id1list.remove(position);
                    id2list.remove(position);*/
                } else if (doc2_item.equals("Any other")) {
                    binding.imgTake1EmpHistory.setVisibility(View.VISIBLE);
                    binding.anotherPic2Edittext.setVisibility(View.VISIBLE);
                    /*idlist.remove(position);
                    id1list.remove(position);
                    id2list.remove(position);*/
                } else {
                    binding.imgTake1EmpHistory.setVisibility(View.VISIBLE);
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
                if (doc3_item.equals("please select")) {
                    binding.imgTakeEmp2History.setVisibility(View.GONE);
                    binding.anotherPic3Edittext.setVisibility(View.GONE);
                } else if (doc3_item.equals("Offer Letter")) {
                    binding.imgTakeEmp2History.setVisibility(View.VISIBLE);
                    binding.anotherPic3Edittext.setVisibility(View.GONE);
                } else if (doc3_item.equals("Release Letter/Service Certificate")) {
                    binding.imgTakeEmp2History.setVisibility(View.VISIBLE);
                    binding.anotherPic3Edittext.setVisibility(View.GONE);
                } else if (doc3_item.equals("Last Pay Slip")) {
                    binding.imgTakeEmp2History.setVisibility(View.VISIBLE);
                    binding.anotherPic3Edittext.setVisibility(View.GONE);
                } else if (doc3_item.equals("Any other")) {
                    binding.imgTakeEmp2History.setVisibility(View.VISIBLE);
                    binding.anotherPic3Edittext.setVisibility(View.VISIBLE);
                } else {
                    binding.imgTakeEmp2History.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        binding.radioGroupOption.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(@NonNull RadioGroup radioGroup, int checkedId) {
                if (checkedId == R.id.rbYes){
                    currentEmployerConsent = "1";
                } else if(checkedId == R.id.rbNo){
                    currentEmployerConsent = "0";
                }
            }
        });

    }

    private void employment_details_submit(String url)  {

        outerObject = new JSONObject();
        JSONObject current_employee_details = new JSONObject();
        JSONObject previous_employee_details1 = new JSONObject();
        JSONObject previous_employee_details2 = new JSONObject();
        String AnyOtherDocName = "";
        if(!binding.anotherPic1Edittext.getText().toString().isEmpty()){
            AnyOtherDocName = binding.anotherPic1Edittext.getText().toString().trim();
        } else if(!binding.anotherPic2Edittext.getText().toString().isEmpty()){
            AnyOtherDocName = binding.anotherPic2Edittext.getText().toString().trim();
        } else if(!binding.anotherPic3Edittext.getText().toString().isEmpty()){
            AnyOtherDocName = binding.anotherPic3Edittext.getText().toString().trim();
        }

        JSONArray jsonArray = new JSONArray();
        try {
            current_employee_details.put("EmploymentId", EmploymentId);
            current_employee_details.put("EmployerName", binding.employerhistoryEmpName.getText().toString().trim());
            current_employee_details.put("PostingLocation", binding.employerhostoryEmpLocationofposting.getText().toString().trim());
            current_employee_details.put("ContactNo", binding.employmenthistoryEmpCurrentcontactnumber.getText().toString().trim());
            current_employee_details.put("EmployeeCode", binding.employerhistoryEmpCode.getText().toString().trim());
            current_employee_details.put("Designation", binding.employerhistoryEmpDesig.getText().toString().trim());
            current_employee_details.put("Department", binding.employerhistoryEmpDept.getText().toString().trim());
            current_employee_details.put("Position", current_position);
            current_employee_details.put("DOJ", binding.empperiodddjtext.getText().toString().trim());
            current_employee_details.put("UANNumber", binding.empUanNumber.getText().toString().trim().trim());
            current_employee_details.put("AnyOtherDocName", AnyOtherDocName);
            if (binding.empperioddoltext.getText().toString().length() > 0) {
                dol = binding.empperioddoltext.getText().toString();
            } else {
                dol = "1900-01-01";
            }
            current_employee_details.put("DOL", dol);

            current_employee_details.put("LastCTC", binding.employerhistoryEmpLastctc.getText().toString().trim());
            current_employee_details.put("ManagerName", binding.employerhistoryEmpReportingManager.getText().toString().trim());
            current_employee_details.put("ManagerContact", binding.employerhistoryEmpReportingManagerContactNo.getText().toString().trim());
            current_employee_details.put("ManagerEmail", binding.employerhistoryEmpReportingManagerEmailId.getText().toString().trim());
            current_employee_details.put("HRName", binding.employerhistoryEmpHrName.getText().toString().trim());
            current_employee_details.put("HREmail", binding.employerhistoryEmpEmailId.getText().toString().trim());
            current_employee_details.put("HRContact", binding.employerhistoryEmpContactNo.getText().toString().trim());
            current_employee_details.put("CurrentEmployerConsent", currentEmployerConsent);
            jsonArray.put(current_employee_details);
            outerObject.put("EmploymentList", jsonArray);
        } catch (Exception e) {
            e.printStackTrace();
        }
        final ProgressDialog progressDialog = new ProgressDialog(EmploymentHistoryActivity.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        if (!ext.isEmpty()){
            if (!ext.equals(".pdf")){
                firstimage = FileToBase64Converter.bitmapToBase64(getBitmapFromImageView(binding.imgCap1));
                image_extn = firstimage + "_" + ext + "_" + doc1_item.replaceAll(" ","");
                Log.e(TAG, "onBitmapLoaded 1: "+image_extn);
            } else {
                image_extn = firstimage + "_" + ext + "_" + doc1_item.replaceAll(" ","");
            }
        } else {
            image_extn = "";
        }

        if (!ext1.isEmpty()){
            if (!ext1.equals(".pdf")){
                firstimage1 = FileToBase64Converter.bitmapToBase64(getBitmapFromImageView(binding.imgCap2));
                image_extn1 = firstimage1 + "_" + ext1 + "_" + doc2_item.replaceAll(" ","");
                Log.e(TAG, "onBitmapLoaded 2: "+image_extn1);
            } else {
                image_extn1 = firstimage1 + "_" + ext1 + "_" + doc2_item.replaceAll(" ","");
            }
        } else {
            image_extn1 = "";
        }

        if (!ext2.isEmpty()){
            if (!ext2.equals(".pdf")){
                firstimage2 = FileToBase64Converter.bitmapToBase64(getBitmapFromImageView(binding.imgCap3));
                image_extn2 = firstimage2 + "_" + ext2 + "_" + doc3_item.replaceAll(" ","");
                Log.e(TAG, "onBitmapLoaded 3: "+image_extn2);
            } else {
                image_extn2 = firstimage2 + "_" + ext2 + "_" + doc3_item.replaceAll(" ","");
            }
        } else {
            image_extn2 = "";
        }

        String pref = prefManager.getLoginId();
        Log.e(TAG, "employment_details_submit: "+outerObject.toString());
        AndroidNetworking.upload(url)
                .addMultipartParameter("EmploymenJSON", String.valueOf(outerObject))
                .addMultipartParameter("CandidateID", prefManager.getLoginId())
                .addMultipartParameter("File1", image_extn)
                .addMultipartParameter("File2", image_extn1)
                .addMultipartParameter("File3", image_extn2)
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
                        //Log.i("EMPLOYEE_INFORMATION: ", String.valueOf(response));
                        try {
                            Log.e(TAG, "SUBMIT_EMPLOYEE_INFORMATION: " + response.toString(4));
                            progressDialog.dismiss();
                            JSONObject ob = response;
                            String s1 = ob.optString("responseCode");
                            if (s1.equals("1")) {
                                currentEmployerConsent = "0";
                                successAlert();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressDialog.dismiss();
                        Log.i("onError", String.valueOf(anError));
                    }
                });
    }

    private void selectImage() {
        final CharSequence[] items = {"Take Photo", "Choose from Library", "PDF",
                "Cancel"};
        AlertDialog.Builder builder = new AlertDialog.Builder(EmploymentHistoryActivity.this);
        builder.setTitle("Add Photo!");
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int item) {
                boolean result = FamilyMemberDetailsActivity.Utility.checkPermission(EmploymentHistoryActivity.this);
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
                    startActivityForResult(intent, PDF_SELECTION_1);  // Start the file picker activity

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


    private void selectImage1() {
        final CharSequence[] items = {"Take Photo", "Choose from Library", "PDF",
                "Cancel"};
        AlertDialog.Builder builder = new AlertDialog.Builder(EmploymentHistoryActivity.this);
        builder.setTitle("Add Photo!");
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int item) {
                boolean result = FamilyMemberDetailsActivity.Utility.checkPermission(EmploymentHistoryActivity.this);
                if (items[item].equals("Take Photo")) {
                    userChoosenTask1 = "Take Photo";

                    cameraIntent1();
                } else if (items[item].equals("Choose from Library")) {
                    userChoosenTask1 = "Choose from Library";

                    galleryIntent1();
                } else if (items[item].equals("PDF")) {
                    userChoosenTask1 = "pdf";
                    Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                    intent.setType("application/pdf");  // Set MIME type to PDF
                    intent.addCategory(Intent.CATEGORY_OPENABLE);  // Only allow openable files
                    startActivityForResult(intent, PDF_SELECTION_2);

                    //showVaccinePDF1Pickerdialog();
                    //PDF1Pickerdialog();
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
        AlertDialog.Builder builder = new AlertDialog.Builder(EmploymentHistoryActivity.this);
        builder.setTitle("Add Photo!");
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int item) {
                boolean result = FamilyMemberDetailsActivity.Utility.checkPermission(EmploymentHistoryActivity.this);
                if (items[item].equals("Take Photo")) {
                    userChoosenTask2 = "Take Photo";
                    cameraIntent2();
                } else if (items[item].equals("Choose from Library")) {
                    userChoosenTask2 = "Choose from Library";
                    galleryIntent2();
                } else if (items[item].equals("PDF")) {
                    userChoosenTask2 = "pdf";
                    Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                    intent.setType("application/pdf");  // Set MIME type to PDF
                    intent.addCategory(Intent.CATEGORY_OPENABLE);  // Only allow openable files
                    startActivityForResult(intent, PDF_SELECTION_3);
                    //showVaccine2PDFPickerdialog();
                    //PDF2Pickerdialog();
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

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case FamilyMemberDetailsActivity.Utility.MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE:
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

    @SuppressWarnings("deprecation")
    private void onSelectFromGalleryResult(Intent data) {
        Uri uri = data.getData();
        String realpath = RealPathUtil.getFilePath(this,uri);
        ext = realpath.substring(realpath.lastIndexOf("."));
        Picasso.get()
                .load(R.drawable.loading_image)        // Load the image from the URL
                .placeholder(R.drawable.loading_image)
                .error(R.drawable.warning)
                .into(binding.imgCap1);
        if (!isDocument2){
            binding.doc2Spinner.setSelection(0);
        }
        /*Bitmap bm = null;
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
        binding.imgCap1.setImageBitmap(bm);*/
        /*id_p1.remove(doc1_item);
        id_p1.notifyDataSetChanged();
        binding.doc2Spinner.setSelection(0);
        binding.imgCap1.setEnabled(false);
        binding.doc1Spinner.setEnabled(false);*/
        // activityEmploymentHistoryBinding.pdfPic1.setText("");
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
        if (!isDocument2){
            binding.doc2Spinner.setSelection(0);
        }
        //binding.doc2Spinner.setSelection(0);
        binding.imgCap1.setEnabled(false);
        binding.doc1Spinner.setEnabled(false);
        //activityEmploymentHistoryBinding.pdfPic1.setText("");
    }

    @SuppressWarnings("deprecation")
    private void onSelectFromGalleryResult1(Intent data) {
        Uri uri = data.getData();
        String realpath = RealPathUtil.getFilePath(this,uri);
        ext1 = realpath.substring(realpath.lastIndexOf("."));

        Picasso.get()
                .load(R.drawable.loading_image)        // Load the image from the URL
                .placeholder(R.drawable.loading_image)
                .error(R.drawable.warning)
                .into(binding.imgCap2);
        if (!isDocument3){
            binding.doc3Spinner.setSelection(0);
        }
        /*Bitmap bm = null;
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
        binding.imgCap2.setEnabled(false);
        binding.doc2Spinner.setEnabled(false);*/
        //activityEmploymentHistoryBinding.pdfPic2.setText("");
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
        if (!isDocument3){
            binding.doc3Spinner.setSelection(0);
        }
        //binding.doc3Spinner.setSelection(0);
        binding.imgCap2.setEnabled(false);
        binding.doc2Spinner.setEnabled(false);
        //activityEmploymentHistoryBinding.pdfPic2.setText("");
    }

    @SuppressWarnings("deprecation")
    private void onSelectFromGalleryResult2(Intent data) {
        Uri uri = data.getData();
        String realpath = RealPathUtil.getFilePath(this,uri);
        ext2 = realpath.substring(realpath.lastIndexOf("."));
        Picasso.get()
                .load(R.drawable.loading_image)        // Load the image from the URL
                .placeholder(R.drawable.loading_image)
                .error(R.drawable.warning)
                .into(binding.imgCap3);
        /*Bitmap bm = null;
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
        binding.imgCap3.setEnabled(false);
        binding.doc3Spinner.setEnabled(false);*/
        //activityEmploymentHistoryBinding.pdfPic3.setText("");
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
        binding.imgCap3.setEnabled(false);
        binding.doc3Spinner.setEnabled(false);
        //activityEmploymentHistoryBinding.pdfPic3.setText("");
    }

    private void filetaker() {
        Intent chooseFile = new Intent(Intent.ACTION_GET_CONTENT);
        chooseFile.setType("*/*");
        chooseFile = Intent.createChooser(chooseFile, "Choose a file");
        startActivityForResult(chooseFile, 11);
    }

    private void oncapturepdf(Intent data) throws IOException {
        Uri fileUri = data.getData();
        String realPath = RealPathUtil.getRealPath(EmploymentHistoryActivity.this, fileUri);
        firstimage = FileToBase64Converter.convertToBase64(FileToBase64Converter.convertInputStreamToFile(EmploymentHistoryActivity.this, fileUri, FindDocumentInformation.FileNameFromURL(realPath))).replaceAll("\n", "");
        Log.e(TAG, "oncapturepdf: " + firstimage);
        ext = realPath.substring(realPath.lastIndexOf("."));
        image_extn = firstimage + "_" + ext + "_" + doc1_item;
        new_file_link_1 = firstimage + "_" + ext + "_" + doc1_item;
        //activityEmploymentHistoryBinding.pdfPic1.setText(filePath);
        Log.e(TAG, "oncapturepdf: " + image_extn);
        binding.imgCap1.setImageResource(R.drawable.pdf);
        if (!doc1_item.equals("please select")){
            try {
                int index = idlist.indexOf(doc1_item);
                idlist.remove(index);
            }catch (Exception e){}
            if (!isDocument2){
                binding.doc2Spinner.setSelection(0);
            }
            binding.doc1Spinner.setEnabled(false);
        }
    }

    private void filetaker1() {
        Intent chooseFile = new Intent(Intent.ACTION_GET_CONTENT);
        chooseFile.setType("*/*");
        chooseFile = Intent.createChooser(chooseFile, "Choose a file");
        startActivityForResult(chooseFile, 12);
    }

    private void oncapturepdf1(Intent data) throws IOException {
        Uri fileUri1 = data.getData();
        String realPath = RealPathUtil.getRealPath(EmploymentHistoryActivity.this, fileUri1);
        firstimage1 = FileToBase64Converter.convertToBase64(FileToBase64Converter.convertInputStreamToFile(EmploymentHistoryActivity.this,
                fileUri1, FindDocumentInformation.FileNameFromURL(realPath))).replaceAll("\n", "");
        ext1 = realPath.substring(realPath.lastIndexOf("."));
        image_extn1 = firstimage1 + "_" + ext1 + "_" + doc2_item;
        //activityEmploymentHistoryBinding.pdfPic2.setText(filePath);
        binding.imgCap2.setImageResource(R.drawable.pdf);
        if (!doc2_item.equals("please select")){
            try {
                int index = idlist.indexOf(doc2_item);
                idlist.remove(index);
            }catch (Exception e){}
            if (!isDocument3){
                binding.doc3Spinner.setSelection(0);
            }
            binding.doc2Spinner.setEnabled(false);
        }
    }

    private void filetaker2() {
        Intent chooseFile = new Intent(Intent.ACTION_GET_CONTENT);
        chooseFile.setType("*/*");
        chooseFile = Intent.createChooser(chooseFile, "Choose a file");
        startActivityForResult(chooseFile, 13);
    }

    private void oncapturepdf2(Intent data) throws IOException {
        Uri fileUri2 = data.getData();
        //filePath = fileUri.getPath();
        firstimage2 = "";
        image_extn2 = "";
        String realPath = RealPathUtil.getRealPath(EmploymentHistoryActivity.this, fileUri2);
        firstimage2 = FileToBase64Converter.convertToBase64(FileToBase64Converter.convertInputStreamToFile(EmploymentHistoryActivity.this,
                fileUri2, FindDocumentInformation.FileNameFromURL(realPath))).replaceAll("\n", "");
        ext2 = realPath.substring(realPath.lastIndexOf("."));
        image_extn2 = firstimage2 + "_" + ext2 + "_" + doc3_item;
        //activityEmploymentHistoryBinding.pdfPic3.setText(filePath);
        binding.imgCap3.setImageResource(R.drawable.pdf);
        if (!doc3_item.equals("please select")){
            try {
                int index = idlist.indexOf(doc3_item);
                idlist.remove(index);
            }catch (Exception e){}
            binding.doc3Spinner.setEnabled(false);
        }
    }

    /*private void PDFPickerdialog() {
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
                    fileFlag = 1;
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
                    Log.d("imageextension", image_extn1);
                    binding.imgCap2.setImageResource(R.drawable.pdf);
                    fileFlag = 1;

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
                    Log.d("imageextension", image_extn2);
                    binding.imgCap3.setImageResource(R.drawable.pdf);
                    fileFlag = 1;

                }
            }
        });
        dialog.show();
    }*/


    private void successAlert() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(EmploymentHistoryActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.succes_alert, null);
        dialogBuilder.setView(dialogView);
        LinearLayout llAddMore = dialogView.findViewById(R.id.llAddMore);
        TextView tvYes = dialogView.findViewById(R.id.tvYes);
        TextView tvNo = dialogView.findViewById(R.id.tvNo);
        tvNo.setVisibility(View.GONE);
        LinearLayout llContinue = dialogView.findViewById(R.id.llContinue);
        llContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alerDialog1.dismiss();
                restartActivity();

            }
        });


        TextView tvSucces = dialogView.findViewById(R.id.tvSucces);
        tvSucces.setText("Your Employment Details has been saved successfully.");


        llContinue.setVisibility(View.VISIBLE);
        llAddMore.setVisibility(View.GONE);
        TextView tvContinue = dialogView.findViewById(R.id.tvContinue);
        tvContinue.setText("Ok");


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
        final ProgressDialog progressBar = new ProgressDialog(EmploymentHistoryActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        progressBar.show();
        Log.d("clint", "1");

        AndroidNetworking.get(Api.sGetResetCIF)
                .addQueryParameter("CandidateID", prefManager.getLoginId())
                .addHeaders("Authorization", "Bearer " + prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.e(TAG, "GET_RESET_CIF: " + response.toString());
                        JSONObject job1 = response;
                        //Log.e("response12", "@@@@@@" + job1);
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            Intent intent = new Intent(EmploymentHistoryActivity.this, PersonalInformationActivity.class);
                            startActivity(intent);
                            finish();
                        } else {

                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "GET_RESET_CIF_onError: " + anError);
                        progressBar.dismiss();
                    }
                });





    }

    private void checkAvailibity() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/Case/CheckavAilable?ID=" + prefManager.getCandidateId() + "&Type=3";
        Log.e(TAG, surl);
        final ProgressDialog progressBar = new ProgressDialog(EmploymentHistoryActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        try {
            progressBar.show();
        } catch (WindowManager.BadTokenException e) {
            //use a log message
            e.printStackTrace();
        }
        Log.d("clint", "1");
        String NEW_API = Api.sCheckavAilable + "ID=" + prefManager.getLoginId() + "&Type=3";
        String token = prefManager.getAccessToken();
        Log.e(TAG, "checkAvailibity: NEW_API: " + NEW_API);
        Log.e(TAG, "checkAvailibity: TOKEN: " + token);

        AndroidNetworking.get(Api.sCheckavAilable)
                .addQueryParameter("ID", prefManager.getLoginId())
                .addQueryParameter("Type", "3")
                .addHeaders("Authorization", "Bearer " + prefManager.getAccessToken())
                .setTag("test")
                .setPriority(Priority.LOW)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        progressBar.dismiss();
                        try {
                            Log.e(TAG, "CHECK_AVAILABLE_HISTORY: " + response.toString(4));
                            JSONObject job1 = response;
                            //Log.e("response12", "@@@@@@" + job1);
                            String responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {
                                educationcheckAvailibity();

                            } else {
                                Intent intent = new Intent(EmploymentHistoryActivity.this, RefrenceCheck.class);
                                startActivity(intent);
                                finish();
                            }
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }


                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.e(TAG, "CHECK_AVAILABLE_EDUCATION_onError: " + anError);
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


                            } else {


                                Intent intent = new Intent(EmploymentHistoryActivity.this, RefrenceCheck.class);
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

    public void current_company_details() {
        ext = "";
        ext1 = "";
        ext2 = "";
        image_extn = "";
        image_extn1 = "";
        image_extn2 = "";
        firstimage="";
        firstimage1="";
        firstimage2="";
        final ProgressDialog progressDialog = new ProgressDialog(EmploymentHistoryActivity.this);
        progressDialog.setMessage("Loading..");
        progressDialog.setCancelable(false);
        try {
            progressDialog.show();
        } catch (WindowManager.BadTokenException e) {
            //use a log message
        }

        String url = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIF/GetEmploymentHistory?CandidateID=" + prefManager.getCandidateId();

        //AndroidNetworking.get(Api.sGetEmploymentHistory)
        AndroidNetworking.get(Api.sGetEmploymentHistory)
                .addQueryParameter("CandidateID", prefManager.getLoginId())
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
                            empHistoryList.clear();

                            JSONObject ob = response;
                            JSONObject responseob = ob.getJSONObject("responseData");
                            CheckResponseStatus = ob.optBoolean("responseStatus");
                            if (CheckResponseStatus) {
                                JSONArray lstEmploymentHistoryObj = responseob.optJSONArray("lstEmploymentHistory");
                                Log.e(TAG, "lstEmploymentHistoryObj: " + lstEmploymentHistoryObj.length());
                                if (lstEmploymentHistoryObj.length() > 0) {
                                    editableflag=1;
                                    for (int i = 0; i < lstEmploymentHistoryObj.length(); i++) {
                                        JSONObject obj = lstEmploymentHistoryObj.getJSONObject(i);
                                        //Log.e(TAG, "PaySlip: "+obj.getString("PaySlip") );
                                        //Log.e(TAG, "EmployerName: "+obj.optString("EmployerName") );

                                        EmployeeHistoryModel employeeHistoryModel = new EmployeeHistoryModel(
                                                obj.optString("$id"),
                                                obj.optString("EmploymentId"),
                                                obj.optString("EmployerName"),
                                                obj.optString("PostingLocation"),
                                                obj.optString("ContactNo"),
                                                obj.optString("EmployeeCode"),
                                                obj.optString("Designation"),
                                                obj.optString("Department"),
                                                obj.optString("Position"),
                                                obj.optString("DOJ"),
                                                obj.optString("DOL"),
                                                obj.optString("LastCTC"),
                                                obj.optString("ManagerName"),
                                                obj.optString("ManagerContact"),
                                                obj.optString("ManagerEmail"),
                                                obj.optString("HRName"),
                                                obj.optString("HREmail"),
                                                obj.optString("HRContact"),
                                                obj.getString("OfferLetter"),
                                                //(obj.getString("PaySlip") == null)?"":obj.getString("PaySlip"),
                                                obj.getString("PaySlip"),
                                                obj.getString("ReleaseLetter"),
                                                obj.optString("Anyother"),
                                                obj.optString("UANNumber"),
                                                obj.optString("AnyOtherDocName"),
                                                obj.optInt("CurrentEmployerConsent")
                                        );
                                        empHistoryList.add(employeeHistoryModel);
                                    }
                                    employeeHistoryAdapter = new EmployeeHistoryAdapter(EmploymentHistoryActivity.this, empHistoryList);
                                    binding.rvEmpView.setAdapter(employeeHistoryAdapter);
                                    binding.llPreviously.setVisibility(View.VISIBLE);
                                } else {
                                    editableflag=0;
                                    binding.llPreviously.setVisibility(View.GONE);
                                }
                            }
                            /*{
                                JSONArray ar = responseob.getJSONArray("lstEmploymentHistory");
                                JSONObject ob1 = ar.getJSONObject(1);
                            }*/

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
        /*StringRequest sr = new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Log.i("response", "response");
                    progressDialog.dismiss();;
                    JSONObject ob = new JSONObject(response);
                    JSONObject responseob = ob.getJSONObject("responseData");
                    CheckResponseStatus = ob.optBoolean("responseStatus");
                    {
                        JSONArray ar = responseob.getJSONArray("lstEmploymentHistory");
                        JSONObject ob1 = ar.getJSONObject(1);
                        Log.d("current", String.valueOf(ob1));
                        String current_employer_name = ob1.optString("EmployerName");
                        binding.employerhistoryEmpName.setText(current_employer_name);
                        String current_employer_posting_location = ob1.optString("PostingLocation");
                        binding.employerhostoryEmpLocationofposting.setText(current_employer_posting_location);
                        String current_employer_contact_no = ob1.optString("ContactNo");
                        binding.employmenthistoryEmpCurrentcontactnumber.setText(current_employer_contact_no);
                        String current_employer_employee_code = ob1.optString("EmployeeCode");
                        binding.employerhistoryEmpCode.setText(current_employer_employee_code);
                        String current_employer_designation = ob1.optString("Designation");
                        binding.employerhistoryEmpDesig.setText(current_employer_designation);
                        String current_employer_department = ob1.optString("Department");
                        binding.employerhistoryEmpDept.setText(current_employer_department);
                        String current_employer_position = ob1.optString("Position");
                        if (current_employer_position.equals("Permanent")) {
                            binding.permanentRadioButton.setChecked(true);
                        } else {
                            binding.contractualRadioButton.setChecked(true);
                        }

                        String current_employer_doj = ob1.optString("DOJ");
                        binding.empperiodddjtext.setText(current_employer_doj);
                        String current_employer_dol = ob1.optString("DOL");
                        binding.empperioddoltext.setText(current_employer_dol);
                        String current_employer_last_ctc = ob1.optString("LastCTC");
                        binding.employerhistoryEmpLastctc.setText(current_employer_last_ctc);
                        String current_employer_reporting_Manager = ob1.optString("ManagerName");
                        binding.employerhistoryEmpReportingManager.setText(current_employer_reporting_Manager);
                        String current_employer_reporting_Manager_contact = ob1.optString("ManagerContact");
                        binding.employerhistoryEmpReportingManagerContactNo.setText(current_employer_reporting_Manager_contact);
                        String current_employer_reporting_Manager_email = ob1.optString("ManagerEmail");
                        binding.employerhistoryEmpReportingManagerEmailId.setText(current_employer_reporting_Manager_email);
                        String current_employer_hr_name = ob1.optString("HRName");
                        binding.employerhistoryEmpHrName.setText(current_employer_hr_name);
                        String current_employer_hr_email = ob1.optString("HREmail");
                        binding.employerhistoryEmpEmailId.setText(current_employer_hr_email);
                        String current_employer_hr_contact = ob1.optString("HRContact");
                        binding.employerhistoryEmpContactNo.setText(current_employer_hr_contact);
                        //previos1
                        JSONObject ob0 = ar.getJSONObject(0);
                        String previous1_employer_name = ob0.optString("EmployerName");
                        binding.employerhistoryEmpPreviousfirstemployer.setText(previous1_employer_name);
                        String previous1_employer_posting_location = ob0.optString("PostingLocation");
                        binding.employerhistoryEmpPrevioslop1.setText(previous1_employer_posting_location);
                        String previous1_employer_contact_no = ob0.optString("ContactNo");
                        binding.employerhistoryEmpPrevioscn1.setText(previous1_employer_contact_no);
                        String Previous1_employer_employee_code = ob0.optString("EmployeeCode");
                        binding.employerhistoryEmpPreviosec1.setText(Previous1_employer_employee_code);
                        String previous1_employer_designation = ob0.optString("Designation");
                        binding.employerhistoryEmpPreviosdesig1.setText(previous1_employer_designation);
                        String previous1_employer_department = ob0.optString("Department");
                        binding.employerhistoryEmpPreviosdept1.setText(previous1_employer_department);
                        String previous1_employer_position = ob0.optString("Position");
                        if (previous1_employer_position.equals("Permanent")) {
                            binding.permanent1RadioButton1.setChecked(true);
                        } else {
                            binding.contractual1RadioButton1.setChecked(true);
                        }
                        String previous1_employer_doj = ob0.optString("DOJ");
                        binding.empperiodddj1text.setText(previous1_employer_doj);
                        String previous1_employer_dol = ob0.optString("DOL");
                        binding.empperioddol1text.setText(previous1_employer_dol);
                        String previous1_employer_last_ctc = ob0.optString("LastCTC");
                        binding.employerhistoryEmpPrevioslcd1.setText(previous1_employer_last_ctc);
                        String previous1_employer_hr_name = ob0.optString("HRName");
                        binding.employerhistoryEmpPrevioshrname1.setText(previous1_employer_hr_name);
                        String Previous1_employer_hr_email = ob0.optString("HREmail");
                        binding.employerhistoryEmpPrevioshremail1.setText(Previous1_employer_hr_email);
                        String Previous1_employer_hr_contact = ob0.optString("HRContact");
                        binding.employerhistoryEmpPrevioshrcn1.setText(Previous1_employer_hr_contact);
                        //previos2
                        JSONObject ob2 = ar.getJSONObject(2);
                        String previous2_employer_name = ob2.optString("EmployerName");
                        binding.employerhistoryEmpPreviosemployer2.setText(previous2_employer_name);
                        String previous2_employer_posting_location = ob2.optString("PostingLocation");
                        binding.employerhistoryEmpPrevioslop2.setText(previous2_employer_posting_location);
                        String previous2_employer_contact_no = ob2.optString("ContactNo");
                        binding.employerhistoryEmpPrevioscn2.setText(previous2_employer_contact_no);
                        String Previous2_employer_employee_code = ob2.optString("EmployeeCode");
                        binding.employerhistoryEmpPreviosempcode2.setText(Previous2_employer_employee_code);
                        String previous2_employer_designation = ob2.optString("Designation");
                        binding.employerhistoryEmpPreviosdesig2.setText(previous2_employer_designation);
                        String previous2_employer_department = ob2.optString("Department");
                        binding.employerhistoryEmpPreviosdept2.setText(previous2_employer_department);
                        String previous2_employer_position = ob2.optString("Position");
                        if (previous2_employer_position.equals("Permanent")) {
                            binding.permanent2RadioButton2.setChecked(true);
                        } else {
                            binding.contractual2RadioButton2.setChecked(true);
                        }
                        String previous2_employer_doj = ob2.optString("DOJ");
                        binding.empperiodddj2text.setText(previous2_employer_doj);
                        String previous2_employer_dol = ob2.optString("DOL");
                        binding.empperioddol2text.setText(previous2_employer_dol);
                        String previous2_employer_last_ctc = ob2.optString("LastCTC");
                        binding.employerhistoryEmpPrevioslcd2.setText(previous2_employer_last_ctc);
                        String previous2_employer_hr_name = ob2.optString("HRName");
                        binding.employerhistoryEmpPrevioshrname2.setText(previous2_employer_hr_name);
                        String Previous2_employer_hr_email = ob2.optString("HREmail");
                        binding.employerhistoryEmpPrevioshremail2.setText(Previous2_employer_hr_email);
                        String Previous2_employer_hr_contact = ob2.optString("HRContact");
                        binding.employerhistoryEmpPrevioshrcn2.setText(Previous2_employer_hr_contact);


                    }


                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.e("ert", error.toString());
                progressDialog.dismiss();;

            }
        });
        Volley.newRequestQueue(getApplicationContext()).add(sr);*/
    }

    public void update_emp_history_data() {
        String url = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/ManageCIF/UpdateEmploymentHistory";
        outerObject = new JSONObject();
        JSONObject current_employee_details = new JSONObject();
        JSONObject previous_employee_details1 = new JSONObject();
        JSONObject previous_employee_details2 = new JSONObject();

        JSONArray jsonArray = new JSONArray();
        try {
            current_employee_details.put("EmployerName", binding.employerhistoryEmpName.getText().toString());
            current_employee_details.put("PostingLocation", binding.employerhostoryEmpLocationofposting.getText().toString());
            current_employee_details.put("ContactNo", binding.employmenthistoryEmpCurrentcontactnumber.getText().toString());
            current_employee_details.put("EmployeeCode", binding.employerhistoryEmpCode.getText().toString());
            current_employee_details.put("Designation", binding.employerhistoryEmpDesig.getText().toString());
            current_employee_details.put("Department", binding.employerhistoryEmpDept.getText().toString());
            current_employee_details.put("Position", current_position);
            current_employee_details.put("DOJ", binding.empperiodddjtext.getText().toString());
            if (binding.empperioddoltext.getText().toString().length() > 0) {
                dol = binding.empperioddoltext.getText().toString();
            } else {
                dol = "1900-01-01";
            }
            current_employee_details.put("DOL", dol);

            current_employee_details.put("LastCTC", binding.employerhistoryEmpLastctc.getText().toString());
            current_employee_details.put("ManagerName", binding.employerhistoryEmpReportingManager.getText().toString());
            current_employee_details.put("ManagerContact", binding.employerhistoryEmpReportingManagerContactNo.getText().toString());
            current_employee_details.put("ManagerEmail", binding.employerhistoryEmpReportingManagerEmailId.getText().toString());
            current_employee_details.put("HRName", binding.employerhistoryEmpHrName.getText().toString());
            current_employee_details.put("HREmail", binding.employerhistoryEmpEmailId.getText().toString());
            current_employee_details.put("HRContact", binding.employerhistoryEmpContactNo.getText().toString());
            jsonArray.put(current_employee_details);
            outerObject.put("EmploymentList", jsonArray);

        } catch (Exception e) {
            e.printStackTrace();
        }

        final ProgressDialog progressDialog = new ProgressDialog(EmploymentHistoryActivity.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();


        AndroidNetworking.upload(Api.sUpdateEmploymentHistory)
                .addMultipartParameter("EmploymenJSON", String.valueOf(outerObject))
                .addMultipartParameter("CandidateID", prefManager.getLoginId())
                .addMultipartParameter("File1", image_extn)
                .addMultipartParameter("File2", image_extn1)
                .addMultipartParameter("File3", image_extn2)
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
                        Log.i(TAG, "UPDATE_EMPLOYMENT_HISTORY: " + String.valueOf(response));
                        progressDialog.dismiss();
                        JSONObject ob = response;
                        String s1 = ob.optString("responseCode");
                        if (s1.equals("1")) {
                            successAlert();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        progressDialog.dismiss();
                        Log.i(TAG, "UPDATE_EMPLOYMENT_HISTORY_onError: " + anError);
                    }
                });

        /*AndroidNetworking.upload(url)
                .addMultipartParameter("EmploymenJSON", String.valueOf(outerObject))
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
                Log.i("Family_details_url", String.valueOf(response));
                progressDialog.dismiss();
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

    public void setData(int position) throws IOException {
        ext = "";
        ext1 = "";
        ext2 = "";
        image_extn = "";
        image_extn1 = "";
        image_extn2 = "";
        EmploymentId = empHistoryList.get(position).getEmploymentId();
        binding.employerhistoryEmpName.setText(empHistoryList.get(position).getEmployerName());
        binding.employerhostoryEmpLocationofposting.setText(empHistoryList.get(position).getPostingLocation());
        binding.employmenthistoryEmpCurrentcontactnumber.setText(empHistoryList.get(position).getContactNo());
        binding.employerhistoryEmpCode.setText(empHistoryList.get(position).getEmployeeCode());
        binding.employerhistoryEmpDesig.setText(empHistoryList.get(position).getDesignation());
        binding.employerhistoryEmpDept.setText(empHistoryList.get(position).getDepartment());
        binding.empperiodddjtext.setText(DateFormatConversion.convert_dd_MMM_yyy_To_yyyy_MM_dd(empHistoryList.get(position).getdOJ()));
        DOJ = DateFormatConversion.convert_M_d_yyyy_Time_To_yyyy_MM_dd(empHistoryList.get(position).getdOJ());
        Log.e(TAG, "DOJ: "+DOJ);
        binding.empperioddoltext.setText(DateFormatConversion.convert_dd_MMM_yyy_To_yyyy_MM_dd(empHistoryList.get(position).getdOL()));
        DOL = DateFormatConversion.convert_M_d_yyyy_Time_To_yyyy_MM_dd(empHistoryList.get(position).getdOL());
        Log.e(TAG, "DOL: "+DOL);
        binding.employerhistoryEmpLastctc.setText(empHistoryList.get(position).getLastCTC());
        binding.employerhistoryEmpReportingManager.setText(empHistoryList.get(position).getManagerName());
        binding.employerhistoryEmpReportingManagerContactNo.setText(empHistoryList.get(position).getManagerContact());
        binding.employerhistoryEmpReportingManagerEmailId.setText(empHistoryList.get(position).getManagerEmail());
        binding.employerhistoryEmpHrName.setText(empHistoryList.get(position).gethRName());
        binding.employerhistoryEmpContactNo.setText(empHistoryList.get(position).gethRContact());
        binding.employerhistoryEmpEmailId.setText(empHistoryList.get(position).gethREmail());
        //Log.e(TAG, "setData: "+empHistoryList.get(position).getPosition());
        binding.empUanNumber.setText(empHistoryList.get(position).getUANNumber());
        if (empHistoryList.get(position).getPosition().equalsIgnoreCase("Permanent")) {
            binding.permanentRadioButton.setChecked(true);
        } else {
            binding.contractualRadioButton.setChecked(true);
        }
        binding.employerhistoryEmpSave.setText("Save");
        if (empHistoryList.get(position).getCurrentEmployerConsent() == 1){
            binding.rbYes.setChecked(true);
            binding.rbNo.setChecked(false);
        } else {
            binding.rbYes.setChecked(false);
            binding.rbNo.setChecked(true);
        }
        Log.e(TAG, "Offer Letter: "+empHistoryList.get(position).getOfferLetter());
        Log.e(TAG, "PaySlip: "+empHistoryList.get(position).paySlip);
        Log.e(TAG, "ReleaseLetter: "+empHistoryList.get(position).getReleaseLetter());
        binding.imgCap1.setImageResource(0);
        binding.imgCap2.setImageResource(0);
        binding.imgCap3.setImageResource(0);
        if (!empHistoryList.get(position).getReleaseLetter().equals("null")) {
            Log.e(TAG, "ReleaseLetter: called");
            //binding.doc1Spinner.setSelection(1);
            //binding.doc1Spinner.setEnabled(false);
            String URL = empHistoryList.get(position).getReleaseLetter();
            ext = URL.substring(URL.lastIndexOf("."));
            Log.e(TAG, "setData: ext: "+ext);

            if(ext.equals(".pdf")){
                Picasso.get()
                        .load(R.drawable.loading_image)        // Load the image from the URL
                        .placeholder(R.drawable.loading_image)
                        .error(R.drawable.warning)
                        .into(binding.imgCap1);
                final String[] base64 = {""};
                cancelDownload(downloadCall1);
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                       /* Log.e(TAG, "downloadAndSavePDF: "+ RealPathUtil.getRealPath(EmploymentHistoryActivity.this,Uri.fromFile(downloadAndSavePDF(
                                downloadCall1,
                                URL,
                                FindDocumentInformation.FileNameFromURL(URL)
                        ))));*/
                        try {
                            /*firstimage = FileToBase64Converter.convertToBase64(downloadAndSavePDF(
                                    downloadCall1,
                                    URL,
                                    FindDocumentInformation.FileNameFromURL(URL)
                            ));*/

                            firstimage = pdfUrlToBase64(URL);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                        Log.e(TAG, "firstimage: "+firstimage);
                        base64[0] = firstimage;
                        image_extn = firstimage + "_" + ext + "_" + doc1_item;
                        //Log.e(TAG, "PDF 1: "+image_extn);
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!base64[0].isEmpty()){
                                    Picasso.get()
                                            .load(R.drawable.pdf)        // Load the image from the URL
                                            .placeholder(R.drawable.loading_image)
                                            .error(R.drawable.warning)
                                            .into(binding.imgCap1);
                                    /*try {
                                        int index_1 = id1list.indexOf("Release Letter/Service Certificate");
                                        id1list.remove(index_1);
                                    } catch (Exception e){}

                                    try {
                                        int index_2 = id2list.indexOf("Release Letter/Service Certificate");
                                        id2list.remove(index_2);
                                    } catch (Exception e){}
                                    for (String i:idlist) {
                                        Log.e(TAG, "run ReleaseLetter: "+i);
                                    }
                                    int index_selection = idlist.indexOf("Release Letter/Service Certificate");
                                    binding.doc1Spinner.setSelection(index_selection);
                                    binding.doc1Spinner.setEnabled(false);*/

                                    int index_selection = idlist.indexOf("Release Letter/Service Certificate");
                                    binding.doc1Spinner.setSelection(index_selection);
                                    binding.doc1Spinner.setEnabled(false);
                                    fileFlag = 1;
                                }
                            }
                        });
                    }
                }).start();
            } else {
                Picasso.get()
                        .load(URL)        // Load the image from the URL
                        .placeholder(R.drawable.loading_image)
                        .error(R.drawable.warning)
                        .into(binding.imgCap1);
                //String offerBase64 = FileToBase64Converter.bitmapToBase64(getBitmapFromImageView(binding.imgCap1));
                //Log.e(TAG, "offerBase64: "+offerBase64);
                /*try {
                    int index_1 = id1list.indexOf("Release Letter/Service Certificate");
                    id1list.remove(index_1);
                } catch (Exception e){}

                try {
                    int index_2 = id2list.indexOf("Release Letter/Service Certificate");
                    id2list.remove(index_2);
                } catch (Exception e){}*/

                for (String i:idlist) {
                    Log.e(TAG, "run ReleaseLetter: "+i);
                }
                //int index_selection = idlist.indexOf("Release Letter/Service Certificate");
                int index_selection = idlist.indexOf("Release Letter/Service Certificate");
                binding.doc1Spinner.setSelection(index_selection);
                binding.doc1Spinner.setEnabled(false);
                fileFlag = 1;
            }
        } else {
            binding.doc1Spinner.setSelection(0);
            binding.doc1Spinner.setEnabled(true);
        }

        /**
         *  Index 1 - Release Letter/Service Certificate
         *  Index 2 - Last Pay Slip
         *  Index 3 - Offer Letter
         * */

        if (!empHistoryList.get(position).paySlip.equals("null")) {
            Log.e(TAG, "PaySlip: called");
            //binding.doc2Spinner.setSelection(2);
            //binding.doc2Spinner.setEnabled(false);
            isDocument2 = true;
            String URL = empHistoryList.get(position).getPaySlip();
            ext1 = URL.substring(URL.lastIndexOf("."));
            Log.e(TAG, "setData: URL: "+URL);

            if(ext1.equals(".pdf")){
                Picasso.get()
                        .load(R.drawable.loading_image)        // Load the image from the URL
                        .placeholder(R.drawable.loading_image)
                        .error(R.drawable.warning)
                        .into(binding.imgCap2);
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        final String[] base64 = {""};
                        //cancelDownload(downloadCall2);
                        try {
                            firstimage1 =  pdfUrlToBase64(URL);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        //Log.e(TAG, "run: "+firstimage1);
                        base64[0] = firstimage1;
                        image_extn1 = firstimage1 + "_" + ext1 + "_" + doc2_item;
                        //Log.e(TAG, "PDF 2: "+image_extn1);
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!base64[0].isEmpty()){
                                    Picasso.get()
                                            .load(R.drawable.pdf)        // Load the image from the URL
                                            .placeholder(R.drawable.loading_image)
                                            .error(R.drawable.warning)
                                            .into(binding.imgCap2);
                                    /*for (String i: idlist) {
                                        Log.e(TAG, "run 1: "+i);
                                    }
                                    try {
                                        int index_1 = idlist.indexOf("Last Pay Slip");
                                        idlist.remove(index_1);
                                    } catch (Exception e){}
                                    try {
                                        int index_2 = id2list.indexOf("Last Pay Slip");
                                        id2list.remove(index_2);
                                    } catch (Exception e){}

                                    for (String i:id1list) {
                                        Log.e(TAG, "run Last Pay Slip: "+i);
                                    }

                                    //int index_selection = id1list.indexOf("Last Pay Slip");
                                    int index_selection = id1list.indexOf("Last Pay Slip");
                                    binding.doc2Spinner.setSelection(index_selection);
                                    binding.doc2Spinner.setEnabled(false);*/

                                    int index_selection = idlist.indexOf("Last Pay Slip");
                                    binding.doc2Spinner.setSelection(index_selection);
                                    binding.doc2Spinner.setEnabled(false);
                                    fileFlag = 1;
                                }
                            }
                        });
                    }
                }).start();

            } else {
                Picasso.get()
                        .load(URL)        // Load the image from the URL
                        .placeholder(R.drawable.loading_image)
                        .error(R.drawable.warning)
                        .into(binding.imgCap2);
                //String paySlipBase64 = FileToBase64Converter.bitmapToBase64(getBitmapFromImageView(binding.imgCap2));
                //Log.e(TAG, "paySlip_Base64: "+paySlipBase64);
                /*int index_1 = idlist.indexOf("Last Pay Slip");
                idlist.remove(index_1);
                int index_2 = id2list.indexOf("Last Pay Slip");
                id2list.remove(index_2);
                binding.doc2Spinner.setEnabled(false);*/

                /*try {
                    int index_1 = idlist.indexOf("Last Pay Slip");
                    idlist.remove(index_1);
                } catch (Exception e){}
                try {
                    int index_2 = id2list.indexOf("Last Pay Slip");
                    id2list.remove(index_2);
                } catch (Exception e){}*/

                for (String i:idlist) {
                    Log.e(TAG, "run Last Pay Slip: "+i);
                }
                //int index_selection = id1list.indexOf("Last Pay Slip");
                int index_selection = idlist.indexOf("Last Pay Slip");
                binding.doc2Spinner.setSelection(index_selection);
                binding.doc2Spinner.setEnabled(false);
                fileFlag = 1;
            }

        } else {
            binding.doc2Spinner.setSelection(0);
            binding.doc2Spinner.setEnabled(true);
        }

        if (!empHistoryList.get(position).getOfferLetter().equals("null")) {
            Log.e(TAG, "Offer Letter: called");
            //binding.doc3Spinner.setSelection(3);
            //binding.doc3Spinner.setEnabled(false);
            isDocument3 = true;
            String URL = empHistoryList.get(position).getOfferLetter();
            ext2 = URL.substring(URL.lastIndexOf("."));

            if(ext2.equals(".pdf")){
                Log.e(TAG, "ext2  ======= 1: ");
                Picasso.get()
                        .load(R.drawable.loading_image)        // Load the image from the URL
                        .placeholder(R.drawable.loading_image)
                        .error(R.drawable.warning)
                        .into(binding.imgCap3);
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        Log.e(TAG, "ext2  ======= 2: ");
                        String base64[] = {""};
                        //cancelDownload(downloadCall3);
                        try {
                            Log.e(TAG, "run: called");
                            Log.e(TAG, "ext2  ======= 3: ");
                            firstimage2 =  pdfUrlToBase64(URL);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        //Log.e(TAG, "run: "+firstimage2);
                        Log.e(TAG, "ext2  ======= 4: ");
                        image_extn2 = firstimage2 + "_" + ext2 + "_" + doc3_item;
                        //Log.e(TAG, "PDF 3: "+image_extn2);
                        base64[0] = firstimage2;
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!base64[0].isEmpty()){
                                    Picasso.get()
                                            .load(R.drawable.pdf)        // Load the image from the URL
                                            .placeholder(R.drawable.loading_image)
                                            .error(R.drawable.warning)
                                            .into(binding.imgCap3);
                                  /*  try {
                                        int index_1 = idlist.indexOf("Offer Letter");
                                        idlist.remove(index_1);
                                    } catch (Exception e){}

                                    try {
                                        int index_2 = id1list.indexOf("Offer Letter");
                                        id1list.remove(index_2);
                                    } catch (Exception e){}*/
                                    /*for (String i:id2list) {
                                        Log.e(TAG, "run Offer Letter: "+i);
                                    }
                                    int index_selection = id2list.indexOf("Offer Letter");
                                    binding.doc3Spinner.setSelection(index_selection);
                                    binding.doc3Spinner.setEnabled(false);*/

                                    int index_selection = idlist.indexOf("Offer Letter");
                                    binding.doc3Spinner.setSelection(index_selection);
                                    binding.doc3Spinner.setEnabled(false);
                                    fileFlag = 1;
                                }
                            }
                        });
                    }
                }).start();
            } else {
                Picasso.get()
                        .load(URL)        // Load the image from the URL
                        .placeholder(R.drawable.loading_image)
                        .error(R.drawable.warning)
                        .into(binding.imgCap3);
                //String ReleaseLetterBase64 = FileToBase64Converter.bitmapToBase64(getBitmapFromImageView(binding.imgCap3));
                //Log.e(TAG, "ReleaseLetterBase64: "+ReleaseLetterBase64);
               /* try {
                    int index_1 = idlist.indexOf("Offer Letter");
                    idlist.remove(index_1);
                } catch (Exception e){}

                try {
                    int index_2 = id1list.indexOf("Offer Letter");
                    id1list.remove(index_2);
                } catch (Exception e){}*/
                fileFlag = 1;
                for (String i:idlist) {
                    Log.e(TAG, "run Offer Letter: "+i);
                }
                //int index_selection = id2list.indexOf("Offer Letter");
                int index_selection = idlist.indexOf("Offer Letter");
                binding.doc3Spinner.setSelection(index_selection);
                binding.doc3Spinner.setEnabled(false);

                binding.anotherPic3Edittext.setVisibility(View.GONE);

                Log.e(TAG, "idlist size: "+idlist.size());
                Log.e(TAG, "idlist size: "+id1list.size());
            }
        } else {
            binding.doc3Spinner.setSelection(0);
            binding.doc3Spinner.setEnabled(true);
        }
        if (!empHistoryList.get(position).getAnyother().equals("null")){
            if (empHistoryList.get(position).getReleaseLetter().equals("null")){
                doc4_item = doc1_item;
                binding.anotherPic1Edittext.setText(empHistoryList.get(position).getAnyOtherDocName());
                setAnyOtherData(empHistoryList.get(position).getAnyother(),binding.doc1Spinner,binding.imgCap1,binding.anotherPic1Edittext);
                return;
            }
            if(empHistoryList.get(position).paySlip.equals("null")){
                isDocument2=true;
                doc4_item = doc2_item;
                binding.anotherPic2Edittext.setText(empHistoryList.get(position).getAnyOtherDocName());
                setAnyOtherData(empHistoryList.get(position).getAnyother(),binding.doc2Spinner,binding.imgCap2,binding.anotherPic2Edittext);
                return;
            }
            if(empHistoryList.get(position).getOfferLetter().equals("null")){
                isDocument3=true;
                doc4_item = doc3_item;
                binding.anotherPic3Edittext.setText(empHistoryList.get(position).getAnyOtherDocName());
                setAnyOtherData(empHistoryList.get(position).getAnyother(),binding.doc3Spinner,binding.imgCap3,binding.anotherPic3Edittext);
            }
        }
    }

    private void setAnyOtherData(String anotherURL, Spinner docSpinner, ImageView imgAnyOther, EditText anyOtherDocInfo/*,String firstimage4,String ext4,String doc4_item, String image_extn4*/) {
        if (!anotherURL.equals("null")) {
            Log.e(TAG, "Any other: called");
            String URL = anotherURL;
            ext3 = URL.substring(URL.lastIndexOf("."));

            if(ext3.equals(".pdf")){
                Log.e(TAG, "ext2  ======= 1: ");
                Picasso.get()
                        .load(R.drawable.loading_image)        // Load the image from the URL
                        .placeholder(R.drawable.loading_image)
                        .error(R.drawable.warning)
                        .into(imgAnyOther);
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        Log.e(TAG, "ext2  ======= 2: ");
                        String base64[] = {""};
                        cancelDownload(downloadCall4);
                        try {
                            Log.e(TAG, "run: called");
                            Log.e(TAG, "ext2  ======= 3: ");
                            firstimage3 = FileToBase64Converter.convertToBase64(downloadAndSavePDF2(
                                    downloadCall4,
                                    URL,
                                    FindDocumentInformation.FileNameFromURL(URL)
                            ));
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                        Log.e(TAG, "ext2  ======= 4: ");
                        image_extn3 = firstimage3 + "_" + ext3 + "_" + doc4_item;
                        base64[0] = firstimage3;
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!base64[0].isEmpty()){
                                    Picasso.get()
                                            .load(R.drawable.pdf)        // Load the image from the URL
                                            .placeholder(R.drawable.loading_image)
                                            .error(R.drawable.warning)
                                            .into(imgAnyOther);

                                    int index_selection = idlist.indexOf("Any other");
                                    docSpinner.setSelection(index_selection);
                                    docSpinner.setEnabled(false);
                                    anyOtherDocInfo.setVisibility(View.GONE);
                                    fileFlag = 1;
                                }
                            }
                        });
                    }
                }).start();
            } else {
                anyOtherDocInfo.setVisibility(View.GONE);
                Picasso.get()
                        .load(URL)        // Load the image from the URL
                        .placeholder(R.drawable.loading_image)
                        .error(R.drawable.warning)
                        .into(imgAnyOther);
                int index_selection = idlist.indexOf("Any other");
                docSpinner.setSelection(index_selection);
                docSpinner.setEnabled(false);
                fileFlag = 1;
            }
        }
    }

    private void downLoadReleaseLetterImage() {
    }

    private void downloadPaySlipImage() {
    }

    private void downloadOfferLetterImage() {
    }

    @Override
    public void onBackPressed() {
        //super.onBackPressed();
    }

    public void restartActivity() {

        Intent intent = new Intent(this, EmploymentHistoryActivity.class);
        finish();  // Finish the current activity
        startActivity(intent);  // Start the activity again
    }

    public String convertImageViewToBase64(ImageView imageView) {
        // Step 1: Get the Bitmap from the ImageView
        /*BitmapDrawable drawable = (BitmapDrawable) imageView.getDrawable();
        Bitmap bitmap = drawable.getBitmap();

        // Step 2: Convert the Bitmap to a ByteArray
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream); // PNG format and 100% quality

        // Step 3: Convert the ByteArray to Base64
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        return Base64.encodeToString(byteArray, Base64.DEFAULT); // Return Base64 string*/

        ImageView iv = imageView;
        BitmapDrawable drawable = (BitmapDrawable) iv.getDrawable();
        Bitmap bitmap = drawable.getBitmap();
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, bos);
        byte[] bb = bos.toByteArray();
        //String image = Base64.encodeBytes(bb);
        String image = Base64.encodeToString(bb, Base64.DEFAULT);
        return image;
    }

    public void loadImageIntoBitmap(String imageUrl, ImageView imageView) {
        // Create a Target to receive the loaded image as Bitmap
        /*Target target = new Target() {
            @Override
            public void onBitmapLoaded(Bitmap bitmap, Picasso.LoadedFrom from) {
                imageView.setImageBitmap(bitmap);
                String base64 = FileToBase64Converter.bitmapToBase64(bitmap);
                Log.e(TAG, "onBitmapLoaded: " + base64);
            }

            @Override
            public void onBitmapFailed(Drawable errorDrawable) {

            }

            @Override
            public void onPrepareLoad(Drawable placeHolderDrawable) {

            }
        };*/

        // Load the image into the target, which will receive the Bitmap
        /*Picasso.get()
                .load(imageUrl)        // Load the image from the URL
                .into(target);*/         // Use the Target to get the Bitmap
    }

    /*private File downloadAndSavePDF(Call downloadCall, String url, String fileName) {

        OkHttpClient client = new OkHttpClient();

        Request request = new Request.Builder()
                .url(url)
                .build();

        downloadCall = client.newCall(request);

        // Create PDF file path
        String finalFileName = fileName;

        if (!fileName.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            finalFileName = fileName + ".pdf";
        }

        File downloadDir = Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS
        );

        // Make sure Downloads directory exists
        if (!downloadDir.exists()) {
            downloadDir.mkdirs();
        }

        File pdfFile = new File(downloadDir, finalFileName);

        // =========================================================
        // IMPORTANT: If file already exists, don't download again
        // =========================================================
        if (pdfFile.exists() && pdfFile.length() > 0) {

            Log.d(TAG, "PDF already exists: " + pdfFile.getAbsolutePath());

            return pdfFile;
        }

        // =========================================================
        // File doesn't exist -> Download it
        // =========================================================
        try (Response response = downloadCall.execute()) {

            if (!response.isSuccessful()) {
                Log.e(TAG, "Failed to download PDF. Response code: "
                        + response.code());
                return null;
            }

            if (response.body() == null) {
                Log.e(TAG, "Response body is null");
                return null;
            }

            try (InputStream inputStream = response.body().byteStream();
                 OutputStream outputStream = new FileOutputStream(pdfFile)) {

                byte[] buffer = new byte[8192];
                int bytesRead;

                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }

                outputStream.flush();

                Log.d(TAG, "PDF downloaded successfully: "
                        + pdfFile.getAbsolutePath());

                return pdfFile;

            } catch (IOException e) {

                Log.e(TAG, "Error saving PDF", e);

                // Delete incomplete file
                if (pdfFile.exists()) {
                    pdfFile.delete();
                }

                return null;
            }

        } catch (IOException e) {

            Log.e(TAG, "Error downloading PDF", e);
            return null;
        }
    }*/

    private File downloadAndSavePDF(Call downloadCall,String url,String fileName) {
        File downloadDir = Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS
        );
        File pdfFile;
        if (fileName.endsWith("pdf") || fileName.endsWith("PDF")){
            pdfFile = new File(downloadDir, fileName);
        } else {
            pdfFile = new File(downloadDir, fileName+ ".pdf");
        }

        // 1. Check if the file already exists
        if (pdfFile.exists() && pdfFile.length() > 0) {
            Log.d(TAG, "PDF already exists. No need to download.");
            return pdfFile;
        }
        // Create OkHttp client to handle the download
        OkHttpClient client = new OkHttpClient();

        // Create the request to download the PDF
        Request request = new Request.Builder().url(url).build();

        // Keep the Call object reference to be able to cancel it later
        downloadCall = client.newCall(request);

        try {
            // Execute the request
            Response response = downloadCall.execute();

            if (response.isSuccessful()) {
                // Define the file where the PDF will be saved
                /*File pdfFile;
                if (fileName.endsWith("pdf") || fileName.endsWith("PDF")){
                    pdfFile = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName);
                } else {
                    pdfFile = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName+ ".pdf");
                }*/


                // Create the output stream to save the file
                try (InputStream inputStream = response.body().byteStream();) {
                    OutputStream outputStream = new FileOutputStream(pdfFile);
                    byte[] buffer = new byte[4096];
                    int bytesRead;

                    // Read from input stream and write to output stream
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                    }

                    // Return the saved file
                    return pdfFile;
                } catch (Exception e) {
                    Log.e(TAG, "Error saving PDF", e);
                    e.printStackTrace();
                    return null;
                }
            } else {
                Log.e(TAG, "Failed to download PDF. Response code: " + response.code());
                return null;
            }
        } catch (IOException e) {
            Log.e(TAG, "Error downloading PDF", e);
            return null;
        }
    }

   /* private File downloadAndSavePDF1(Call downloadCall,String url,String fileName) {
        // Create OkHttp client to handle the download
        OkHttpClient client = new OkHttpClient();

        // Create the request to download the PDF
        Request request = new Request.Builder().url(url).build();

        // Keep the Call object reference to be able to cancel it later
        downloadCall = client.newCall(request);

        try {
            // Execute the request
            Response response = downloadCall.execute();

            if (response.isSuccessful()) {
                // Define the file where the PDF will be saved
                File pdfFile = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName);

                // Create the output stream to save the file
                try (InputStream inputStream = response.body().byteStream();
                     OutputStream outputStream = new FileOutputStream(pdfFile)) {

                    byte[] buffer = new byte[4096];
                    int bytesRead;

                    // Read from input stream and write to output stream
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                    }

                    // Return the saved file
                    return pdfFile;
                } catch (IOException e) {
                    Log.e(TAG, "Error saving PDF", e);
                    return null;
                }
            } else {
                Log.e(TAG, "Failed to download PDF. Response code: " + response.code());
                return null;
            }
        } catch (IOException e) {
            Log.e(TAG, "Error downloading PDF", e);
            return null;
        }
    }*/

    private File downloadAndSavePDF1(Call downloadCall, String url, String fileName) {

        File downloadDir = Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS
        );

        File pdfFile;
        if (fileName.endsWith("pdf") || fileName.endsWith("PDF")){
            pdfFile = new File(downloadDir, fileName);
        } else {
            pdfFile = new File(downloadDir, fileName+ ".pdf");
        }

        // 1. Check if the file already exists
        if (pdfFile.exists() && pdfFile.length() > 0) {
            Log.d(TAG, "PDF already exists. No need to download.");
            return pdfFile;
        }

        // 2. File does not exist, so download it
        OkHttpClient client = new OkHttpClient();

        Request request = new Request.Builder()
                .url(url)
                .build();

        downloadCall = client.newCall(request);

        try (Response response = downloadCall.execute()) {

            if (!response.isSuccessful()) {
                Log.e(TAG, "Failed to download PDF. Response code: " + response.code());
                return null;
            }

            if (response.body() == null) {
                Log.e(TAG, "Response body is null");
                return null;
            }

            if (!downloadDir.exists() && !downloadDir.mkdirs()) {
                Log.e(TAG, "Could not create Downloads directory");
                return null;
            }

            //pdfFile = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName);

            try (InputStream inputStream = response.body().byteStream();
                 OutputStream outputStream = new FileOutputStream(pdfFile)) {

                byte[] buffer = new byte[4096];
                int bytesRead;

                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }

                outputStream.flush();

                if (pdfFile.exists() && pdfFile.length() > 0) {
                    Log.d(TAG, "PDF downloaded successfully.");
                    return pdfFile;
                }

            } catch (IOException e) {
                Log.e(TAG, "Error saving PDF", e);
            }

        } catch (IOException e) {
            Log.e(TAG, "Error downloading PDF", e);
        }

        return null;
    }

    /*private File downloadAndSavePDF2(Call downloadCall,String url,String fileName) {
        // Create OkHttp client to handle the download
        OkHttpClient client = new OkHttpClient();

        // Create the request to download the PDF
        Request request = new Request.Builder().url(url).build();

        // Keep the Call object reference to be able to cancel it later
        downloadCall = client.newCall(request);

        try {
            // Execute the request
            Response response = downloadCall.execute();

            if (response.isSuccessful()) {
                // Define the file where the PDF will be saved
                File pdfFile = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName);

                // Create the output stream to save the file
                try (InputStream inputStream = response.body().byteStream();
                     OutputStream outputStream = new FileOutputStream(pdfFile)) {

                    byte[] buffer = new byte[4096];
                    int bytesRead;

                    // Read from input stream and write to output stream
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                    }

                    // Return the saved file
                    return pdfFile;
                } catch (IOException e) {
                    Log.e(TAG, "Error saving PDF", e);
                    return null;
                }
            } else {
                Log.e(TAG, "Failed to download PDF. Response code: " + response.code());
                return null;
            }
        } catch (IOException e) {
            Log.e(TAG, "Error downloading PDF", e);
            return null;
        }
    }*/

    private File downloadAndSavePDF2(Call downloadCall, String url, String fileName) {

        File downloadDir = Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS
        );

        File pdfFile = new File(downloadDir, fileName + ".pdf");

        // 1. Check if the file already exists
        if (pdfFile.exists() && pdfFile.length() > 0) {
            Log.d(TAG, "PDF already exists. No need to download.");
            return pdfFile;
        }

        // 2. File does not exist, so download it
        OkHttpClient client = new OkHttpClient();

        Request request = new Request.Builder()
                .url(url)
                .build();

        downloadCall = client.newCall(request);

        try (Response response = downloadCall.execute()) {

            if (!response.isSuccessful()) {
                Log.e(TAG, "Failed to download PDF. Response code: " + response.code());
                return null;
            }

            if (response.body() == null) {
                Log.e(TAG, "Response body is null");
                return null;
            }

            if (!downloadDir.exists() && !downloadDir.mkdirs()) {
                Log.e(TAG, "Could not create Downloads directory");
                return null;
            }

            //pdfFile = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName);

            try (InputStream inputStream = response.body().byteStream();
                 OutputStream outputStream = new FileOutputStream(pdfFile)) {

                byte[] buffer = new byte[4096];
                int bytesRead;

                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }

                outputStream.flush();

                if (pdfFile.exists() && pdfFile.length() > 0) {
                    Log.d(TAG, "PDF downloaded successfully.");
                    return pdfFile;
                }

            } catch (IOException e) {
                Log.e(TAG, "Error saving PDF", e);
            }

        } catch (IOException e) {
            Log.e(TAG, "Error downloading PDF", e);
        }

        return null;
    }

    private void cancelDownload(Call downloadCall) {
        if (downloadCall != null && !downloadCall.isExecuted() && !downloadCall.isCanceled()) {
            downloadCall.cancel();  // Cancel the ongoing download task
            Log.d(TAG, "Download task cancelled");
        }
    }

    public static Bitmap getBitmapFromImageView(ImageView imageView) {
        // Get the dimensions of the ImageView
        int width = imageView.getWidth();
        int height = imageView.getHeight();

        // If the ImageView has no width/height yet (e.g., not laid out), use a default size
        if (width == 0 || height == 0) {
            width = imageView.getDrawable().getIntrinsicWidth();
            height = imageView.getDrawable().getIntrinsicHeight();
        }

        // Create a Bitmap with the dimensions of the ImageView
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);

        // Create a Canvas to draw the ImageView content onto the Bitmap
        Canvas canvas = new Canvas(bitmap);
        Drawable drawable = imageView.getDrawable();

        if (drawable != null) {
            // Draw the ImageView's content onto the Bitmap using the Canvas
            drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
            drawable.draw(canvas);
        }

        return bitmap;
    }


    private void educationcheckAvailibity() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/Case/CheckavAilable?ID=" + prefManager.getUserId() + "&Type=2";
        //String surl = Api.sCheckavAilable+"?ID=" + prefManager.getLoginId() + "&Type=2";
        Log.e(TAG, "surl: "+surl);
        final ProgressDialog progressBar = new ProgressDialog(EmploymentHistoryActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        try {
            progressBar.show();
        } catch (WindowManager.BadTokenException e) {
            //use a log message
        }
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
                        referncecheckAvailibity();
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



    private void referncecheckAvailibity() {
        String surl = "https://cloud.geniusconsultant.com/GeniusBGVAPI/API/Case/CheckavAilable?ID=" + prefManager.getUserId() + "&Type=2";
        //String surl = Api.sCheckavAilable+"?ID=" + prefManager.getLoginId() + "&Type=2";
        Log.e(TAG, "surl: "+surl);
        ProgressDialog progressBar = new ProgressDialog(EmploymentHistoryActivity.this);
        progressBar.setCancelable(false);//you can cancel it by pressing back button
        progressBar.setMessage("Loading...");
        try {
            progressBar.show();
        } catch (WindowManager.BadTokenException e) {
            //use a log message
        }
        Log.d("clint", "1");
        String NEW_API = Api.sCheckavAilable+"?ID=" + prefManager.getLoginId() + "&Type=4";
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
                            binding.llRefernce.setVisibility(View.VISIBLE);
                            binding.llEditRefernce.setVisibility(View.VISIBLE);

                        } else {
                            binding.llRefernce.setVisibility(View.GONE);
                            binding.llEditRefernce.setVisibility(View.GONE);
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
            if (AppData.editflag==0){
                checkAvailibity();
                myCountDownTimer.cancel();
                current_company_details();
            }

        }
    }


    private void shoeDialog(String message) {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(EmploymentHistoryActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.credential_dialog, null);
        dialogBuilder.setView(dialogView);
        TextView tvResponse = (TextView) dialogView.findViewById(R.id.tvResponse);
        tvResponse.setText(message);
        Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alertDialog.dismiss();
                binding.empperioddoltext.setText("");
            }
        });
        alertDialog = dialogBuilder.create();
        alertDialog.setCancelable(true);
        Window window = alertDialog.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alertDialog.show();
    }
    public boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private String pdfUrlToBase64(String url) throws IOException {

        OkHttpClient client = new OkHttpClient();

        Request request = new Request.Builder()
                .url(url)
                .build();

        try (Response response = client.newCall(request).execute()) {

            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException("Download failed: " + response.code());
            }

            // Read the ACTUAL PDF file bytes
            byte[] pdfBytes = response.body().bytes();

            // Convert PDF bytes to Base64
            return android.util.Base64.encodeToString(
                    pdfBytes,
                    android.util.Base64.NO_WRAP
            );
        }
    }
}