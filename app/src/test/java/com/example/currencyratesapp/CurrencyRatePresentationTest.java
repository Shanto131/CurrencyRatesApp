package com.example.currencyratesapp;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class CurrencyRatePresentationTest {
    private final List<CurrencyRate> rates = Arrays.asList(
            new CurrencyRate("EUR", "Euro", 0.93483063),
            new CurrencyRate("GBP", "U.K. Pound Sterling", 0.78276915),
            new CurrencyRate("AUD", "Australian Dollar", 1.55718422));

    @Test
    public void filtersByCurrencyCodeIgnoringCaseAndWhitespace() {
        List<CurrencyRate> filteredRates = CurrencyRatePresentation.filterRates(rates, " eur ");

        assertEquals(1, filteredRates.size());
        assertEquals("EUR", filteredRates.get(0).getCode());
    }

    @Test
    public void filtersByCurrencyName() {
        List<CurrencyRate> filteredRates = CurrencyRatePresentation.filterRates(rates, "pound");

        assertEquals(1, filteredRates.size());
        assertEquals("GBP", filteredRates.get(0).getCode());
    }

    @Test
    public void emptyQueryReturnsAllRatesAndMissingQueryReturnsNone() {
        assertEquals(rates.size(), CurrencyRatePresentation.filterRates(rates, " ").size());
        assertEquals(0, CurrencyRatePresentation.filterRates(rates, "xyz").size());
    }

    @Test
    public void formatsRateToThreeDecimalPlaces() {
        String formattedRate = CurrencyRatePresentation.formatRate(
                rates.get(0),
                "%1$s – %2$.3f");

        assertEquals("EUR – 0.935", formattedRate);
    }
}
