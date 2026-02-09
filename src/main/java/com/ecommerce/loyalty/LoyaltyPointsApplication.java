package com.ecommerce.loyalty;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LoyaltyPointsApplication {
    public static void main(String[] args) {
        SpringApplication.run(LoyaltyPointsApplication.class, args);
    }
}