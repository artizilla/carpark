package com.tds.carpark.config;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "carpark")
public record CarParkProperties(@Min(1) int capacity) {
}
