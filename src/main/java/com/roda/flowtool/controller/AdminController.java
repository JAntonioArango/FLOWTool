package com.roda.flowtool.controller;

import com.roda.flowtool.services.DataPopulationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private DataPopulationService dataPopulationService;

    @PostMapping("/populate-database")
    public ResponseEntity<String> populateDatabase() {
        try {
            dataPopulationService.populateDatabase();
            return ResponseEntity.ok("Database populated successfully!");
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error populating database: " + e.getMessage());
        }
    }
}