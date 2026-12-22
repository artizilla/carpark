package com.tds.carpark;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CarParkApplication {

    public static void main(final String[] args) {
        SpringApplication.run(CarParkApplication.class, args);
    }
}
