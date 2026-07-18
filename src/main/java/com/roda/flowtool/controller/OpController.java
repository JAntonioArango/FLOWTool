package com.roda.flowtool.controller;

import com.roda.flowtool.dto.OpDto;
import com.roda.flowtool.dto.OpSearchResponseDto;
import com.roda.flowtool.entities.Op;
import com.roda.flowtool.entities.ProjectMachine;
import com.roda.flowtool.entities.User;
import com.roda.flowtool.repository.ProjectMachineRepository;
import com.roda.flowtool.repository.UserRepository;
import com.roda.flowtool.services.OpService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ops")
@RequiredArgsConstructor
public class OpController {

    private final OpService opService;
    private final UserRepository userRepository;
    private final ProjectMachineRepository projectMachineRepository;

    @GetMapping("/search/{opNumber}")
    public ResponseEntity<OpSearchResponseDto> searchOpByNumber(@PathVariable String opNumber) {
        try {
            if (opNumber == null || opNumber.trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            Op op = opService.findOpByOpNumber(Long.valueOf(opNumber.trim()));

            // Convert to DTO to avoid circular reference
            OpSearchResponseDto dto = new OpSearchResponseDto();
            dto.setId(op.getId());
            dto.setOpNumber(String.valueOf(op.getOpNumber()));
            dto.setProductReference(op.getProductReference());
            dto.setQuantity(op.getQuantity());

            if (op.getProjectMachine() != null) {
                dto.setProjectMachineId(op.getProjectMachine().getId());
                dto.setProjectMachineName(op.getProjectMachine().getName());
            }

            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<Op>> getAllOps() {
        return ResponseEntity.ok(opService.getAllOps(Pageable.ofSize(50)).getContent());
    }

    @PostMapping
    public ResponseEntity<Op> createOp(@Valid @RequestBody OpDto opDto) {
        User user = userRepository.findById(opDto.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        ProjectMachine projectMachine = projectMachineRepository.findById(opDto.getProjectMachineId())
                .orElseThrow(() -> new EntityNotFoundException("ProjectMachine not found"));

        Op op = new Op();
        op.setOpNumber(opDto.getOpNumber());
        op.setRouteSheet(opDto.getRouteSheet());
        op.setProductReference(opDto.getProductReference());
        op.setQuantity(opDto.getQuantity());
        op.setProjectMachine(projectMachine);
        op.setPriority(opDto.getPriority());
        op.setOpState(opDto.getOpState());

        return ResponseEntity.ok(opService.createOp(op));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Op> updateOp(@PathVariable Long id, @Valid @RequestBody OpDto opDto) {
        Op op = new Op();
        if (opDto.getProjectMachineId() != null) {
            ProjectMachine projectMachine = projectMachineRepository.findById(opDto.getProjectMachineId())
                    .orElseThrow(() -> new EntityNotFoundException("ProjectMachine not found"));
            op.setProjectMachine(projectMachine);
        }
        op.setOpNumber(opDto.getOpNumber());
        op.setRouteSheet(opDto.getRouteSheet());
        op.setProductReference(opDto.getProductReference());
        op.setQuantity(opDto.getQuantity());
        op.setPriority(opDto.getPriority());
        op.setOpState(opDto.getOpState());

        return ResponseEntity.ok(opService.updateOp(id, op));
    }
}
