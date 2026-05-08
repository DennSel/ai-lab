package org.example.ailab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.resilience.annotation.Retryable;

@SpringBootApplication
@EnableResilientMethods
public class AiLabApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiLabApplication.class, args);
    }

}
