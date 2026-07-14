package com.geniusbgv.bgv.utility;

public class ImageDownloaderExecutorService {
    /*// ExecutorService with a fixed pool of threads (e.g., 4 threads)
    private static final ExecutorService executorService = Executors.newFixedThreadPool(4);

    // Method to download an image from a URL
    public static void downloadImage(final String imageUrl, final ImageDownloadCallback callback) {
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                Bitmap bitmap = null;
                HttpURLConnection connection = null;
                InputStream inputStream = null;

                try {
                    // Create a URL object from the string URL
                    URL url = new URL(imageUrl);
                    connection = (HttpURLConnection) url.openConnection();
                    connection.setDoInput(true);
                    connection.connect();

                    // Get the input stream and decode the image into a Bitmap
                    inputStream = connection.getInputStream();
                    bitmap = BitmapFactory.decodeStream(inputStream);

                    // Call the callback on the main thread to update UI
                    final Bitmap finalBitmap = bitmap;
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            if (callback != null) {
                                callback.onImageDownloaded(finalBitmap);
                            }
                        }
                    });

                } catch (Exception e) {
                    Log.e("ImageDownloader", "Error downloading image", e);

                    // Call the callback on the main thread in case of an error
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            if (callback != null) {
                                callback.onError(e);
                            }
                        }
                    });

                } finally {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        } catch (Exception e) {
                            Log.e("ImageDownloader", "Error closing InputStream", e);
                        }
                    }
                    if (connection != null) {
                        connection.disconnect();
                    }
                }
            }
        });
    }

    // Interface for callback after image is downloaded
    public interface ImageDownloadCallback {
        void onImageDownloaded(Bitmap bitmap);
        void onError(Exception e);
    }*/
}
