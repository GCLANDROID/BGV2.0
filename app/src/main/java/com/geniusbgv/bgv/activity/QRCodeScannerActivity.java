package com.geniusbgv.bgv.activity;

import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.utility.GPSTracker;

import org.json.JSONArray;

import java.util.List;
import java.util.Locale;

public class QRCodeScannerActivity extends AppCompatActivity {
    //private CodeScanner mCodeScanner;
    JSONArray jsonArray;
    GPSTracker gps;

    double latitude, longitude;
    String cuuaddress;
    LinearLayout llGallery;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_q_r_code_scanner);
        gps = new GPSTracker(this);
        llGallery=(LinearLayout)findViewById(R.id.llGallery);
        llGallery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });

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

        cuuaddress = getCompleteAddressString(latitude, longitude);

       /* CodeScannerView scannerView = findViewById(R.id.scanner_view);
        mCodeScanner = new CodeScanner(this, scannerView);
        mCodeScanner.startPreview();
        mCodeScanner.setDecodeCallback(new DecodeCallback() {
            @Override
            public void onDecoded(@NonNull final Result result) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        *//*String reult=result.getText();
                        try {
                            jsonArray=new JSONArray(reult);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        JSONObject job= null;
                        try {

                                job = jsonArray.getJSONObject(0);
                                String canname = job.optString("canName");
                                String canID = job.optString("canID");
                                Intent intent = new Intent(QRCodeScannerActivity.this, PresentAddressActivity.class);
                                intent.putExtra("canID", canID);
                                intent.putExtra("canname", canname);
                                intent.putExtra("cuuaddress", cuuaddress);
                                startActivity(intent);
                                finish();


                        } catch (JSONException e) {
                            e.printStackTrace();
                        }*//*


                    }
                });
            }
        });*/
        /*scannerView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mCodeScanner.startPreview();
            }
        });*/


    }

    @Override
    protected void onResume() {
        super.onResume();
        //mCodeScanner.startPreview();
    }

    @Override
    protected void onPause() {
        //mCodeScanner.releaseResources();
        super.onPause();
    }

    private String getCompleteAddressString(double LATITUDE, double LONGITUDE) {
        String strAdd = "";
        Geocoder geocoder = new Geocoder(QRCodeScannerActivity.this, Locale.getDefault());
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
}