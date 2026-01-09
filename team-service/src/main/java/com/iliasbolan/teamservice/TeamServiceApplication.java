package com.iliasbolan.teamservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

/**
 * Main entry point for the Team Microservice.
 */
@SpringBootApplication
public class TeamServiceApplication {

    /**
     * Main method to start the Spring Boot application.
     *
     * @param args Command line arguments.
     */
    public static void main(String[] args) {
        SpringApplication.run(TeamServiceApplication.class, args);
    }

    /**
     * Creates a RestTemplate bean.
     * RestTemplate is a synchronous client to perform HTTP requests.
     * We use this to communicate with the User Service.
     *
     * @return A new instance of RestTemplate.
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}