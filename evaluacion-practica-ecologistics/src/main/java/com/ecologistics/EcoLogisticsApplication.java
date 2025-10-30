package com.ecologistics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.ecologistics")
public class EcoLogisticsApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcoLogisticsApplication.class, args);
    }
}
