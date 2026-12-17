package com.example.currencyratesapp;

import org.junit.Test;
import org.xml.sax.SAXException;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class ParserTest {
    @Test
    public void parsesFloatRatesCurrencyItemsAndSkipsInvalidItems() throws Exception {
        String response = "<channel>"
                + "<title>XML Daily Foreign Exchange Rates for U.S. Dollar (USD)</title>"
                + "<item><targetCurrency>EUR</targetCurrency>"
                + "<targetName>Euro</targetName><exchangeRate>0.93483063</exchangeRate></item>"
                + "<item><targetCurrency>BAD</targetCurrency>"
                + "<targetName>Invalid rate</targetName><exchangeRate>not-a-rate</exchangeRate></item>"
                + "</channel>";

        List<CurrencyRate> rates = Parser.parse(
                new ByteArrayInputStream(response.getBytes(StandardCharsets.UTF_8)));

        assertEquals(1, rates.size());
        assertEquals("EUR", rates.get(0).getCode());
        assertEquals("Euro", rates.get(0).getName());
        assertEquals(0.93483063, rates.get(0).getRate(), 0.00000001);
    }

    @Test(expected = SAXException.class)
    public void rejectsResponsesWithoutValidRates() throws Exception {
        String response = "<channel><item><targetCurrency>EURO</targetCurrency>"
                + "<exchangeRate>0.93</exchangeRate></item></channel>";
        Parser.parse(new ByteArrayInputStream(response.getBytes(StandardCharsets.UTF_8)));
    }
}
