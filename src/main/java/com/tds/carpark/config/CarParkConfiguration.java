package com.tds.carpark.config;

import java.time.Clock;

import com.tds.carpark.service.CarPark;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CarParkConfiguration {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public CarPark carPark(final CarParkProperties properties) {
        return new CarPark(properties.capacity());
    }
}
