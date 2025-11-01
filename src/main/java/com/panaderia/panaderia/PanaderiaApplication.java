package com.panaderia.panaderia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;



@SpringBootApplication(
    scanBasePackages = "com.panaderia.panaderia"
)

public class PanaderiaApplication {
    public static void main(String[] args) {
        SpringApplication.run(PanaderiaApplication.class, args);
    }
}