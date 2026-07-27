package com.geniusbgv.bgv.activity;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.text.Html;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.androidnetworking.interfaces.UploadProgressListener;
import com.geniusbgv.bgv.R;
import com.geniusbgv.bgv.signatureview.SignatureView;
import com.geniusbgv.bgv.utility.Api;
import com.geniusbgv.bgv.utility.PrefManager;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.UUID;
public class LOAActivity extends AppCompatActivity {

    RelativeLayout rlPad;
    SignatureView signature_pad;
    Button btnsave;
    PrefManager prefManager;
    String devId;
    String CIFflag;
    TextView txtConsent;
    int saveCount=0;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loa);
        prefManager=new PrefManager(LOAActivity.this);
        if (getIntent().getStringExtra("CIFflag")!=null) {
            CIFflag = getIntent().getStringExtra("CIFflag");
        }else {
            CIFflag = "0";
        }
        signature_pad = (SignatureView  ) findViewById(R.id.signature_pad);
        rlPad = (RelativeLayout) findViewById(R.id.rlPad);
        btnsave = (Button) findViewById(R.id.btnsave);
        devId = UUID.randomUUID().toString();
        txtConsent = (TextView) findViewById(R.id.txtConsent);
        txtConsent.setText(Html.fromHtml(prefManager.getConsentText()));
        btnsave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                File file = saveBitMap(LOAActivity.this, rlPad); //which view you want to pass that view as parameter
                if (file != null) {
                    Log.i("TAG", "Drawing saved to the gallery!");
                    postLOA(file);
                    //postAcceptance(file);
                } else {
                    Log.i("TAG", "Oops! Image could not be saved.");
                    Toast.makeText(LOAActivity.this, "Oops! Image could not be saved.", Toast.LENGTH_LONG).show();
                }
            }
        });
    }


    private void postLOA(File file) {
        final ProgressDialog progressDialog = new ProgressDialog(LOAActivity.this);
        progressDialog.setMessage("Loading..");
        progressDialog.setCancelable(false);
        progressDialog.show();

        AndroidNetworking.upload(Api.sCandidateConsent)
                .addMultipartParameter("CandidateID", prefManager.getLoginId())
                .addMultipartParameter("DeviceID", devId)
                .addMultipartFile("SingleFile", file)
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
                        try {
                            Log.e("MY_TAG", "CANDIDATE_CONSENT: "+response.toString(4));
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                        JSONObject job1 = response;
                        Log.e("response12", "@@@@@@" + job1);
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if (responseStatus) {
                            Intent intent = new Intent(LOAActivity.this, CandidateDashboardActivity.class);
                            intent.putExtra("CIFflag",CIFflag);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(getApplicationContext(), responseText, Toast.LENGTH_LONG).show();
                        }
                        // boolean _status = job1.getBoolean("status");
                    }

                    @Override
                    public void onError(ANError error) {
                        progressDialog.dismiss();
                        // handle error
                        Log.e("TAG", String.valueOf(error));
                        Toast.makeText(getApplicationContext(), "Something went wrong,Please try again", Toast.LENGTH_LONG).show();
                    }
                });




    }


    /*private File saveBitMap(Context context, View drawView) {
        //File pictureFileDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Handcare");
        File pictureFileDir =  new File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "Handcare");
        if (!pictureFileDir.exists()) {
            boolean isDirectoryCreated = pictureFileDir.mkdirs();
            if (!isDirectoryCreated)
                Log.i("MY_TAG", "Can't create directory to save the image");
            return null;
        }
        String filename = pictureFileDir.getPath() + File.separator + System.currentTimeMillis() + ".jpg";
        File pictureFile = new File(filename);
        Bitmap bitmap = getBitmapFromView(drawView);
        try {
            pictureFile.createNewFile();
            FileOutputStream oStream = new FileOutputStream(pictureFile);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, oStream);
            oStream.flush();
            oStream.close();
        } catch (IOException e) {
            e.printStackTrace();
            Log.i("TAG", "There was an issue saving the image.");
        }
        scanGallery(context, pictureFile.getAbsolutePath());
        return pictureFile;
    }*/

    private File saveBitMap(Context context, View drawView) {

        // Create Handcare folder inside app-specific Pictures directory
        File pictureFileDir = new File(
                context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                "Handcare");

        // Create directory if it doesn't exist
        if (!pictureFileDir.exists()) {
            if (!pictureFileDir.mkdirs()) {
                Log.e("MY_TAG", "Failed to create directory");
                return null;
            }
        }

        // Create image file
        String fileName = System.currentTimeMillis() + ".jpg";
        File pictureFile = new File(pictureFileDir, fileName);

        Bitmap bitmap = getBitmapFromView(drawView);

        FileOutputStream outputStream = null;

        try {

            outputStream = new FileOutputStream(pictureFile);

            // Save bitmap as JPEG
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream);

            outputStream.flush();

            Log.d("IMAGE_PATH", pictureFile.getAbsolutePath());
            Log.d("IMAGE_EXISTS", String.valueOf(pictureFile.exists()));
            Log.d("IMAGE_SIZE", String.valueOf(pictureFile.length()));

            return pictureFile;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            if (outputStream != null) {
                try {
                    outputStream.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    //create bitmap from view and returns it
    private Bitmap getBitmapFromView(View view) {
        //Define a bitmap with the same size as the view
        Bitmap returnedBitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        //Bind a canvas to it
        Canvas canvas = new Canvas(returnedBitmap);
        //Get the view's background
        Drawable bgDrawable = view.getBackground();
        if (bgDrawable != null) {
            //has background drawable, then draw it on the canvas
            bgDrawable.draw(canvas);
        } else {
            //does not have background drawable, then draw white background on the canvas
            canvas.drawColor(Color.WHITE);
        }
        // draw the view on the canvas
        view.draw(canvas);
        //return the bitmap
        return returnedBitmap;
    }

    // used for scanning gallery
    private void scanGallery(Context cntx, String path) {
        try {
            MediaScannerConnection.scanFile(cntx, new String[]{path}, null, new MediaScannerConnection.OnScanCompletedListener() {
                public void onScanCompleted(String path, Uri uri) {
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
