package com.example.currencyratesapp;

public final class CurrencyRate {
    private final String code;
    private final String name;
    private final double rate;

    public CurrencyRate(String code, String name, double rate) {
        this.code = code;
        this.name = name;
        this.rate = rate;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public double getRate() {
        return rate;
    }
}
