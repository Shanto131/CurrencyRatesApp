package com.example.currencyratesapp;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import org.xml.sax.SAXException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.xml.parsers.ParserConfigurationException;

public final class MainActivity extends Activity {
    private static final String TAG = "CurrencyRates";
    private static final String BASE_CURRENCY = "USD";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final List<CurrencyRate> allRates = new ArrayList<>();
    private final List<String> displayedRates = new ArrayList<>();

    private EditText searchInput;
    private Button refreshButton;
    private ProgressBar loadingIndicator;
    private TextView errorText;
    private TextView emptyText;
    private ListView ratesList;
    private ArrayAdapter<String> ratesAdapter;
    private boolean isLoading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        searchInput = findViewById(R.id.searchInput);
        refreshButton = findViewById(R.id.refreshButton);
        loadingIndicator = findViewById(R.id.loadingIndicator);
        errorText = findViewById(R.id.errorText);
        emptyText = findViewById(R.id.emptyText);
        ratesList = findViewById(R.id.ratesList);

        ratesAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayedRates);
        ratesList.setAdapter(ratesAdapter);
        searchInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                updateDisplayedRates(text.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable editable) {
            }
        });
        refreshButton.setOnClickListener(view -> loadRates());

        loadRates();
    }

    private void loadRates() {
        if (isLoading) {
            return;
        }
        isLoading = true;
        refreshButton.setEnabled(false);
        loadingIndicator.setVisibility(View.VISIBLE);
        errorText.setVisibility(View.GONE);

        executor.execute(() -> {
            try {
                List<CurrencyRate> rates = new DataLoader(BASE_CURRENCY).loadRates();
                mainHandler.post(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        allRates.clear();
                        allRates.addAll(rates);
                        errorText.setVisibility(View.GONE);
                        updateDisplayedRates(searchInput.getText().toString());
                        finishLoading();
                    }
                });
            } catch (IOException | ParserConfigurationException | SAXException exception) {
                Log.e(TAG, "Failed to load currency rates", exception);
                mainHandler.post(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        errorText.setText(R.string.load_error);
                        errorText.setVisibility(View.VISIBLE);
                        updateDisplayedRates(searchInput.getText().toString());
                        finishLoading();
                    }
                });
            }
        });
    }

    private void updateDisplayedRates(String query) {
        displayedRates.clear();
        for (CurrencyRate currencyRate : CurrencyRatePresentation.filterRates(allRates, query)) {
            displayedRates.add(CurrencyRatePresentation.formatRate(
                    currencyRate,
                    getString(R.string.rate_format)));
        }
        ratesAdapter.notifyDataSetChanged();
        boolean hasRates = !displayedRates.isEmpty();
        ratesList.setVisibility(hasRates ? View.VISIBLE : View.GONE);
        emptyText.setVisibility(!isLoading && allRates.size() > 0 && !hasRates ? View.VISIBLE : View.GONE);
    }

    private void finishLoading() {
        isLoading = false;
        refreshButton.setEnabled(true);
        loadingIndicator.setVisibility(View.GONE);
        updateDisplayedRates(searchInput.getText().toString());
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
