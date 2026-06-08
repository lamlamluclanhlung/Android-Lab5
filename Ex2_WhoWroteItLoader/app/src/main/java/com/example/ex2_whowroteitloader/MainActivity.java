package com.example.ex2_whowroteitloader;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.loader.app.LoaderManager;
import androidx.loader.content.Loader;

import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity
        implements LoaderManager.LoaderCallbacks<String> {

    private static final int BOOK_LOADER_ID = 1;

    private EditText bookInput;
    private TextView titleText;
    private TextView authorText;
    private ProgressBar loadingIndicator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bookInput = findViewById(R.id.bookInput);
        titleText = findViewById(R.id.titleText);
        authorText = findViewById(R.id.authorText);
        loadingIndicator = findViewById(R.id.loadingIndicator);

        if (getSupportLoaderManager().getLoader(BOOK_LOADER_ID) != null) {
            getSupportLoaderManager().initLoader(BOOK_LOADER_ID, null, this);
        }
    }

    public void searchBooks(View view) {
        String queryString = bookInput.getText().toString();

        if (queryString.trim().isEmpty()) {
            titleText.setText("Please enter a book title.");
            authorText.setText("");
            return;
        }

        Bundle queryBundle = new Bundle();
        queryBundle.putString("queryString", queryString);

        loadingIndicator.setVisibility(View.VISIBLE);
        titleText.setText("Loading...");
        authorText.setText("");

        getSupportLoaderManager().restartLoader(BOOK_LOADER_ID, queryBundle, this);
    }

    @NonNull
    @Override
    public Loader<String> onCreateLoader(int id, @Nullable Bundle args) {
        String queryString = "";

        if (args != null) {
            queryString = args.getString("queryString");
        }

        return new BookLoader(this, queryString);
    }

    @Override
    public void onLoadFinished(@NonNull Loader<String> loader, String data) {
        loadingIndicator.setVisibility(View.GONE);

        if (data == null) {
            titleText.setText("No result found.");
            authorText.setText("");
            return;
        }

        try {
            JSONObject jsonObject = new JSONObject(data);
            JSONArray itemsArray = jsonObject.getJSONArray("items");

            JSONObject book = itemsArray.getJSONObject(0);
            JSONObject volumeInfo = book.getJSONObject("volumeInfo");

            String title = volumeInfo.optString("title", "No title");
            JSONArray authorsArray = volumeInfo.optJSONArray("authors");

            String authors = "Unknown author";
            if (authorsArray != null && authorsArray.length() > 0) {
                authors = authorsArray.getString(0);
            }

            titleText.setText("Title: " + title);
            authorText.setText("Author: " + authors);

        } catch (Exception e) {
            titleText.setText("No result found.");
            authorText.setText("");
        }
    }

    @Override
    public void onLoaderReset(@NonNull Loader<String> loader) {
    }
}