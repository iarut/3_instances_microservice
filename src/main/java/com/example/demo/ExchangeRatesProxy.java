package com.example.demo;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = "exchange-rates-proxy", url = "https://api.exchangeratesapi.io/v1")
public interface ExchangeRatesProxy {

    @GetMapping("/{date}")
    Root getHistoricalData(
            @PathVariable("date") String date,
            @RequestParam("access_key") String accessKey,
            @RequestParam("symbols") String symbols,
            @RequestParam("format") Integer format
    );
    
    @GetMapping("/latest")
    Root getLatestRates(
            @RequestParam("access_key") String accessKey,
            @RequestParam("symbols") String symbols,
            @RequestParam("format") Integer format
    );

    @GetMapping("/{path}")
    Root proxyRequest(
            @PathVariable("path") String path,
            @SpringQueryMap Map<String, Object> params
    );
}