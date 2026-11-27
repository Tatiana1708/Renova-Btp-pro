package com.renova.gestion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class RenovaGestionApplication {

    public static void main(String[] args) {
        SpringApplication.run(RenovaGestionApplication.class, args);
    }
}
