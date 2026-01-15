package com.roda.criflow;

import com.roda.criflow.services.DataPopulationService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

@SpringBootApplication
@EnableCaching
public class CriFlowApplication {

    public static void main(String[] args) {
        SpringApplication.run(CriFlowApplication.class, args);
    }

    @Bean
    @Profile("!test")
    public CommandLineRunner populateDatabase(DataPopulationService dataPopulationService) {
        return args -> {
            dataPopulationService.populateDatabase();
        };
    }
}
