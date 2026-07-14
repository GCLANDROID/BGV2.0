package com.geniusbgv.bgv.utility;

import android.content.Context;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.util.Log;

import java.io.File;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.IOException;

public class FileUtils {
    private static final String TAG = "FileUtils";


    private static final long MAX_SIZE_MB = 5;
    private static final double MAX_SIZE_BYTES = MAX_SIZE_MB * 1024 * 1024;

    public static String checkFileSize(String filePath){
        File file = new File(filePath);
        String fileSize;
        if (file.exists()) {
            long fileSizeInBytes = file.length();
            double fileSizeInKB = fileSizeInBytes / 1024.0;
            double fileSizeInMB = fileSizeInKB / 1024.0;

            fileSize = "File size: " + fileSizeInBytes + " bytes (" +
                    String.format("%.2f", fileSizeInKB) + " KB, "+
                    String.format("%.2f", fileSizeInMB) + " MB)";
        } else {

            fileSize = "File not found or inaccessible";
        }
        return fileSize;
    }

    public static long getImageSize(File file) {
        if (file.exists() && file.isFile()) {
            return file.length(); // Size in bytes
        } else {
            throw new IllegalArgumentException("File does not exist or is not a file.");
        }
    }

    // Method to calculate the percentage of image size compared to 5 MB
    public static double calculatePercentage(long imageSize) {
        final long FIVE_MB_IN_BYTES = 5L * 1024 * 1024; // 5 MB in bytes
        return ((double) imageSize / FIVE_MB_IN_BYTES) * 100;
    }

    public static int ImageSizePercentageCalculator(String imagePath){
        //String imagePath = args[0];
        File imageFile = new File(imagePath);

        try {
            long imageSize = getImageSize(imageFile);
            double percentage = calculatePercentage(imageSize);

            String result = "The image size is %.2f%% of 5 MB.%n"+percentage;
            System.out.printf("The image size is %.2f%% of 5 MB.%n", percentage);
            Log.e(TAG, "The image size is %.2f%% of 5 MB.%n "+ percentage);
            return (int) percentage;
            //return result;
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            return 0;
        }
    }

    public static double calculateCompressionPercentage(Context context, Uri imageUri) {
        ParcelFileDescriptor parcelFileDescriptor = null;
        FileInputStream inputStream = null;
        try {
            Log.e(TAG, "calculateCompressionPercentage: imageUri: " + imageUri.getPath());

            // Open a stream to read the image file
            parcelFileDescriptor = context.getContentResolver().openFileDescriptor(imageUri, "r");
            if (parcelFileDescriptor == null) {
                Log.e(TAG, "Failed to open file descriptor.");
                return -1; // Indicate failure
            }

            // Get the file descriptor
            FileDescriptor fileDescriptor = parcelFileDescriptor.getFileDescriptor();

            // Get the size of the file
            inputStream = new FileInputStream(fileDescriptor);
            long fileSize = inputStream.getChannel().size(); // Size in bytes

            Log.e(TAG, "Current file size: " + fileSize + " bytes");

            // Calculate the required compression percentage
            if (fileSize <= MAX_SIZE_BYTES) {
                // No compression needed if file size is already less than or equal to 5 MB
                return 0.0;
            }

            // Percentage to compress
            double compressionPercentage = ((fileSize - MAX_SIZE_BYTES) / (double) fileSize) * 100;
            // Ensure the result is within the range of 0 to 100
            return Math.min(100.0, Math.max(0.0, compressionPercentage));

        } catch (IOException e) {
            Log.e(TAG, "calculateCompressionPercentage: IOException", e);
            return -1; // Indicate failure
        } finally {
            // Close the streams and file descriptor to avoid resource leaks
            try {
                if (inputStream != null) {
                    inputStream.close();
                }
                if (parcelFileDescriptor != null) {
                    parcelFileDescriptor.close();
                }
            } catch (IOException e) {
                Log.e(TAG, "calculateCompressionPercentage: Error closing resources", e);
            }
        }
    }
}
