package com.microinvest.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MicroInvestmentApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(MicroInvestmentApiApplication.class, args);
    }

}
