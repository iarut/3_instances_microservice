package com.example.demo;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import java.util.HashMap;
import java.util.Map;

public class Rates {
    private Map<String, Double> rates = new HashMap<>();

    @JsonAnySetter
    public void addRate(String currency, Double value) {
        rates.put(currency, value);
    }

    public Double getRate(String currency) {
        return rates.get(currency);
    }

    public Map<String, Double> getAllRates() {
        return rates;
    }
}