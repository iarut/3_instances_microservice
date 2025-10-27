package com.example.demo;

import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/proxy")
public class ProxyController {
    
    private final ExchangeRatesProxy exchangeRatesProxy;
    private final String apiKey = "bd6728b1da8a3d97798a5dde0584c071";
    
    public ProxyController(ExchangeRatesProxy exchangeRatesProxy) {
        this.exchangeRatesProxy = exchangeRatesProxy;
    }

    @GetMapping("/historical/{date}")
    public Root getHistorical(
            @PathVariable String date,
            @RequestParam(required = false) String symbols) {

        if (symbols == null) {
            symbols = "USD,AUD,CAD,PLN,MXN";
        }

        return exchangeRatesProxy.getHistoricalData(date, apiKey, symbols, 1);
    }

    @GetMapping("/latest")
    public Root getLatest(@RequestParam(required = false) String symbols) {
        if (symbols == null) {
            symbols = "USD,AUD,CAD,PLN,MXN";
        }

        return exchangeRatesProxy.getLatestRates(apiKey, symbols, 1);
    }

    @GetMapping("/{path}")
    public Root universalProxy(
            @PathVariable String path,
            @RequestParam Map<String, String> allParams) {

        Map<String, Object> params = new HashMap<>(allParams);
        params.put("access_key", apiKey);
        params.put("format", 1);

        return exchangeRatesProxy.proxyRequest(path, params);
    }
}