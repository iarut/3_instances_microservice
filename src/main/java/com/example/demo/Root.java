package com.example.demo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Root {
    // Getters & setters
    private boolean success;
    private long timestamp;
    private String base;
    private String date;

    @JsonProperty("rates")
    private Rates rates;

}
