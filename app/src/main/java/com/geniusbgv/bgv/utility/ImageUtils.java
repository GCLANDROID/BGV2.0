package com.geniusbgv.bgv.utility;

import android.content.Context;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.util.Log;

import java.io.File;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.IOException;

public class ImageUtils {
    private static final String TAG = "ImageUtils";
    public static boolean isImageGreaterThan5MB(Context context, Uri imageUri) {
        try {
            // Open a stream to read the image file
            ParcelFileDescriptor parcelFileDescriptor = context.getContentResolver().openFileDescriptor(imageUri, "r");
            if (parcelFileDescriptor == null) {
                // Failed to open file descriptor
                return false;
            }

            // Get the file descriptor
            FileDescriptor fileDescriptor = parcelFileDescriptor.getFileDescriptor();

            // Get the size of the file
            FileInputStream inputStream = new FileInputStream(fileDescriptor);
            long fileSize = inputStream.getChannel().size(); // Size in bytes

            // Convert bytes to megabytes
            double fileSizeInMB = fileSize / (1024.0 * 1024.0); // Size in MB

            // Compare with 2 MB
            return fileSizeInMB > 5.0;

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean isImageGreaterThan5MB(Context context, String  filepath) {
        File file = new File(filepath);

        // Check if the file exists
        if (!file.exists()) {
            Log.e(TAG, "File does not exist: " + filepath);
            return false;
        }

        // Get the file size
        long fileSize = file.length(); // Size in bytes

        // Convert bytes to megabytes
        double fileSizeInMB = fileSize / (1024.0 * 1024.0); // Size in MB
        Log.e(TAG, "isImageGreaterThan5MB: " + fileSizeInMB);

        // Compare with 5 MB
        return fileSizeInMB > 5.0;
    }
}
