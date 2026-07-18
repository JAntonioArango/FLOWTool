package com.roda.flowtool.controller;

import com.roda.flowtool.dto.OpSearchResponseDto;
import com.roda.flowtool.entities.Nc;
import com.roda.flowtool.entities.Op;
import com.roda.flowtool.services.NcService;
import com.roda.flowtool.services.OpService;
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
    public ResponseEntity<OpSearchResponseDto> searchOpByNumber(@PathVariable String opNumber) {
        try {
            if (opNumber == null || opNumber.trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            Op op = opService.findOpByOpNumber(Long.valueOf(opNumber.trim()));
            OpSearchResponseDto dto = new OpSearchResponseDto(
                    op.getId(),
                    String.valueOf(op.getOpNumber()),
                    op.getProductReference(),
                    op.getQuantity(),
                    op.getProjectMachine() != null ? op.getProjectMachine().getId() : null,
                    op.getProjectMachine() != null ? op.getProjectMachine().getName() : null
            );
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
