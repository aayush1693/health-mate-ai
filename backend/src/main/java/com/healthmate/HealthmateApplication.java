package com.healthmate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class HealthmateApplication {

    public static void main(String[] args) {
        SpringApplication.run(HealthmateApplication.class, args);
    }

}
