package com.example.ex2_whowroteitloader;

import android.net.Uri;
import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

class NetworkUtils {

    private static final String LOG_TAG = "BookSearch";

    private static final String BOOK_BASE_URL =
            "https://www.googleapis.com/books/v1/volumes?";

    static String getBookInfo(String queryString) {
        HttpURLConnection urlConnection = null;
        BufferedReader reader = null;

        try {
            String apiKey = "AIzaSyDGINxvRFTS7Ft_-r6mQwhiVTA5kuO2Eic";

            Uri builtURI = Uri.parse(BOOK_BASE_URL).buildUpon()
                    .appendQueryParameter("q", queryString)
                    .appendQueryParameter("maxResults", "1")
                    .appendQueryParameter("printType", "books")
                    .appendQueryParameter("key", apiKey)
                    .build();

            URL requestURL = new URL(builtURI.toString());

            Log.d(LOG_TAG, "Query = " + queryString);
            Log.d(LOG_TAG, "URL = " + requestURL);

            urlConnection = (HttpURLConnection) requestURL.openConnection();
            urlConnection.setRequestMethod("GET");
            urlConnection.connect();

            int responseCode = urlConnection.getResponseCode();
            Log.d(LOG_TAG, "Response code = " + responseCode);

            InputStream inputStream;

            if (responseCode >= 200 && responseCode < 300) {
                inputStream = urlConnection.getInputStream();
            } else {
                inputStream = urlConnection.getErrorStream();
            }

            reader = new BufferedReader(new InputStreamReader(inputStream));

            StringBuilder builder = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }

            String result = builder.toString();
            Log.d(LOG_TAG, "Result = " + result);

            return result;

        } catch (Exception e) {
            Log.e(LOG_TAG, "Error getting book info", e);
            return null;

        } finally {
            if (urlConnection != null) {
                urlConnection.disconnect();
            }

            try {
                if (reader != null) {
                    reader.close();
                }
            } catch (Exception e) {
                Log.e(LOG_TAG, "Error closing reader", e);
            }
        }
    }
}