package com.example.currencyratesapp;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class CurrencyRatePresentation {
    private CurrencyRatePresentation() {
    }

    public static List<CurrencyRate> filterRates(List<CurrencyRate> rates, String query) {
        String normalizedQuery = query == null ? "" : query.trim().toUpperCase(Locale.ROOT);
        List<CurrencyRate> filteredRates = new ArrayList<>();
        for (CurrencyRate rate : rates) {
            if (normalizedQuery.isEmpty()
                    || rate.getCode().contains(normalizedQuery)
                    || rate.getName().toUpperCase(Locale.ROOT).contains(normalizedQuery)) {
                filteredRates.add(rate);
            }
        }
        return filteredRates;
    }

    public static String formatRate(CurrencyRate rate, String format) {
        return String.format(Locale.US, format, rate.getCode(), rate.getRate());
    }
}
