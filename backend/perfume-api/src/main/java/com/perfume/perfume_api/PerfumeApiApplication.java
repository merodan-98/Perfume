package com.perfume.perfume_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class PerfumeApiApplication {

    public static void main(String[] args) {

        SpringApplication.run(
                PerfumeApiApplication.class,
                args
        );
    }
}