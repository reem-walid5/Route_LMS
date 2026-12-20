package com.route.service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class LmsServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LmsServiceApplication.class, args);
    }

}
