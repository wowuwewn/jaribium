package com.jaribium;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
public class JaribiumApplication {
    public static void main(String[] args) {
        SpringApplication.run(JaribiumApplication.class, args);
    }
}
