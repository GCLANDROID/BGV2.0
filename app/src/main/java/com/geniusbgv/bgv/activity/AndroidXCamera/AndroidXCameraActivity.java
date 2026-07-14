package com.geniusbgv.bgv.activity.AndroidXCamera;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.util.Log;
import android.util.Size;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.Camera;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LifecycleOwner;

import com.geniusbgv.bgv.R;
import com.google.common.util.concurrent.ListenableFuture;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.PermissionToken;
import com.karumi.dexter.listener.PermissionRequest;
import com.karumi.dexter.listener.multi.MultiplePermissionsListener;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AndroidXCameraActivity extends AppCompatActivity {
    private static final String TAG = "AndroidXCameraActivity";
    private ListenableFuture<ProcessCameraProvider> cameraProviderFuture;
    private ImageCapture imageCapture;
    private ImageView previewImageView;
    private PreviewView viewFinder;
    private ImageButton captureButton;
    private ImageView ivFlipCamara;
    CameraSelector cameraSelector;
    Camera camera;
    PreviewView previewFinder;
    Preview preview;
    static int FINAL_RESULT_CODE;
    ;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_android_xcamera);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        ivFlipCamara = findViewById(R.id.ivFlipCamara);
        previewFinder = findViewById(R.id.viewFinder);
        captureButton = findViewById(R.id.captureButton);
        checkLocationPermission();
        captureButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                captureImage(view);
            }
        });
        ivFlipCamara.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                switchCamera(view);
            }
        });
    }


    private void checkLocationPermission() {
        Dexter.withContext(this)
                .withPermissions(
                        Manifest.permission.CAMERA
                ).withListener(new MultiplePermissionsListener() {
                    @Override
                    public void onPermissionsChecked(MultiplePermissionsReport report) {
                        if (report.areAllPermissionsGranted()) {
                            Log.e("onPermissionsGranted", "Called");
                            cameraProviderFuture = ProcessCameraProvider.getInstance(AndroidXCameraActivity.this);
                            cameraProviderFuture.addListener(() -> {
                                try {
                                    ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                                    bindPreview(cameraProvider);
                                } catch (Exception e) {
                                    Log.e("CameraX", "Error binding camera", e);
                                }
                            }, ContextCompat.getMainExecutor(AndroidXCameraActivity .this));
                        } else {
                            /*CustomInfoDialog.showInfoDialog(CaptureImageActivity.this, new CustomInfoDialog.OnResponseListeners() {
                                @Override
                                public void onResponse() {
                                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                    Uri uri = Uri.fromParts("package", CaptureImageActivity.this.getPackageName(), null);
                                    intent.setData(uri);
                                    startActivityForResult(intent, 1);
                                }
                            });*/
                        }
                    }

                    @Override
                    public void onPermissionRationaleShouldBeShown(List<PermissionRequest> permissions, PermissionToken token) {
                        token.continuePermissionRequest();
                    }
                }).check();
    }

    private void bindPreview(ProcessCameraProvider cameraProvider) {
        preview = new Preview.Builder().build();
        cameraSelector = new CameraSelector.Builder()
                .requireLensFacing(CameraSelector.LENS_FACING_FRONT)
                .build();

        imageCapture = new ImageCapture.Builder()
                //.setTargetResolution(new Size(640, 480)) // Set a low resolution
                //.setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build();

        preview.setSurfaceProvider(previewFinder.getSurfaceProvider());

        camera = cameraProvider.bindToLifecycle((LifecycleOwner) this, cameraSelector, preview, imageCapture);
    }

    public void captureImage(View view) {
        File outputDirectory = getOutputDirectory();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US);
        String fileName = "IMG_" + sdf.format(new Date()) + ".jpg";
        File outputFile = new File(outputDirectory, fileName);

        ImageCapture.OutputFileOptions outputFileOptions =
                new ImageCapture.OutputFileOptions.Builder(outputFile).build();

        imageCapture.takePicture(outputFileOptions, ContextCompat.getMainExecutor(this),
                new ImageCapture.OnImageSavedCallback() {
                    @Override
                    public void onImageSaved(@NonNull ImageCapture.OutputFileResults outputFileResults) {
                       /* runOnUiThread(() -> {
                            Bitmap capturedBitmap = BitmapFactory.decodeFile(outputFile.getAbsolutePath());
                            previewImageView.setImageBitmap(capturedBitmap);
                        });*/
                        Log.e(TAG, "onImageSaved: " + outputFile.getAbsoluteFile());
                        String url = outputFile.getPath();
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Intent intent = new Intent();
                                intent.putExtra("image", outputFile.getPath());
                                setResult(FINAL_RESULT_CODE, intent);
                                finish();
                            }
                        });
                    }

                    @Override
                    public void onError(@NonNull ImageCaptureException exception) {
                        Log.e("CameraX", "Error capturing image", exception);
                    }
                });

    }

    private File getOutputDirectory() {
        File mediaDir = new File(getApplicationContext().getExternalCacheDir().toURI());
        if (!mediaDir.exists()) {
            if (!mediaDir.mkdirs()) {
                Log.e("CameraX", "Failed to create directory");
                return null;
            }
        }
        return mediaDir;
    }

    public void switchCamera(View view) {
        @SuppressLint("RestrictedApi") CameraSelector newCameraSelector =
                cameraSelector.getLensFacing() == CameraSelector.LENS_FACING_BACK
                        ? new CameraSelector.Builder().requireLensFacing(CameraSelector.LENS_FACING_FRONT).build()
                        : new CameraSelector.Builder().requireLensFacing(CameraSelector.LENS_FACING_BACK).build();

       /*@SuppressLint("RestrictedApi") CameraSelector newCameraSelector =
                cameraSelector.getLensFacing() == CameraSelector.DEFAULT_BACK_CAMERA.getLensFacing()
                        ? new CameraSelector.Builder().requireLensFacing(CameraSelector.DEFAULT_FRONT_CAMERA.getLensFacing()).build()
                        : new CameraSelector.Builder().requireLensFacing(CameraSelector.DEFAULT_BACK_CAMERA.getLensFacing()).build();*/

        try {
            // Unbind the current camera and bind the selected camera
            cameraProviderFuture.get().unbindAll();
            camera = cameraProviderFuture.get().bindToLifecycle((LifecycleOwner) this, newCameraSelector, preview, imageCapture);
            cameraSelector = newCameraSelector;
        } catch (Exception e) {
            Log.e("CameraX", "Error switching camera", e);
        }
    }

    public static void launch(AppCompatActivity activity,int RESULT_CODE) {
        Intent ii = new Intent(activity, AndroidXCameraActivity.class);
        activity.startActivityForResult(ii, RESULT_CODE);
        FINAL_RESULT_CODE = RESULT_CODE;
    }
}