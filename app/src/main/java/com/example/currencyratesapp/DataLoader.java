package com.example.currencyratesapp;

import org.xml.sax.SAXException;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Locale;

import javax.xml.parsers.ParserConfigurationException;

public final class DataLoader {
    private static final String API_URL_FORMAT = "https://www.floatrates.com/daily/%s.xml";
    private static final int CONNECT_TIMEOUT_MILLIS = 10000;
    private static final int READ_TIMEOUT_MILLIS = 10000;

    private final String baseCurrency;

    public DataLoader(String baseCurrency) {
        if (baseCurrency == null || !baseCurrency.matches("[A-Za-z]{3}")) {
            throw new IllegalArgumentException("Base currency must be a three-letter currency code");
        }
        this.baseCurrency = baseCurrency.toLowerCase(Locale.ROOT);
    }

    public List<CurrencyRate> loadRates()
            throws IOException, ParserConfigurationException, SAXException {
        URL url = new URL(String.format(Locale.ROOT, API_URL_FORMAT, baseCurrency));
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(CONNECT_TIMEOUT_MILLIS);
        connection.setReadTimeout(READ_TIMEOUT_MILLIS);
        connection.setRequestProperty("Accept", "application/xml");

        try {
            int responseCode = connection.getResponseCode();
            if (responseCode < HttpURLConnection.HTTP_OK
                    || responseCode >= HttpURLConnection.HTTP_MULT_CHOICE) {
                throw new IOException("Currency API returned HTTP " + responseCode);
            }

            try (InputStream inputStream = connection.getInputStream()) {
                return Parser.parse(inputStream);
            }
        } finally {
            connection.disconnect();
        }
    }
}
