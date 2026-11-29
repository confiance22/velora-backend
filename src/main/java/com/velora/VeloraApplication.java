package com.velora;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Entry point for the VELORA backend.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class VeloraApplication {

    public static void main(String[] args) {
        SpringApplication.run(VeloraApplication.class, args);
    }
}
