package com.example.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.example.order", "org.kie.kogito"})
public class SpringJbpmDroolsApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringJbpmDroolsApplication.class, args);
    }
}
