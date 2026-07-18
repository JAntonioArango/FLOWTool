package com.roda.flowtool.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "ncs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Nc {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "procedure_id")
    private Long procedureId;

    @Column(name = "defect_id")
    private Long defectId;

    @Column(name = "employee_id")
    private Long employeeId;

    @Column(name = "op_id")
    private Long opId;

    @Column(name = "quantity")
    private Long quantity;

    @Column(name = "nc_quantity")
    private Long ncQuantity;

    @Column(name = "product_reference")
    private String productReference;

    @Column(name = "project_machine_id")
    private Long projectMachineId;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
