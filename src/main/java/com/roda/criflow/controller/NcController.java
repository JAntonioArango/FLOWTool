package com.roda.criflow.controller;

import com.roda.criflow.entities.Nc;
import com.roda.criflow.entities.Op;
import com.roda.criflow.services.NcService;
import com.roda.criflow.services.OpService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ncs")
@RequiredArgsConstructor
public class NcController {

    private final NcService ncService;
    private final OpService opService;

    @GetMapping
    public ResponseEntity<List<Nc>> getAllNcs() {
        return ResponseEntity.ok(ncService.getAllNcs());
    }

    @PostMapping
    public ResponseEntity<Nc> createNc(@RequestBody Nc nc) {
        return ResponseEntity.ok(ncService.createNc(nc));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Nc> updateNc(@PathVariable Long id, @RequestBody Nc nc) {
        return ResponseEntity.ok(ncService.updateNc(id, nc));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNc(@PathVariable Long id) {
        ncService.deleteNc(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/op-search/{opNumber}")
    public ResponseEntity<Op> searchOpByNumber(@PathVariable String opNumber) {
        try {
            if (opNumber == null || opNumber.trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            Op op = opService.findOpByOpNumber(Long.valueOf(opNumber.trim()));
            return ResponseEntity.ok(op);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
