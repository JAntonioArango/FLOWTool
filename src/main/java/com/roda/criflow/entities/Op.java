package com.roda.criflow.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.roda.criflow.types.OpPriority;
import com.roda.criflow.types.OpState;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "ops")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Op {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "op_number", unique = true)
    @NotNull(message = "Op Number cannot be null")
    @Min(value = 50000, message = "Op Number must be at least 50000")
    @Max(value = 200000, message = "Op Number must be at most 200000")
    private Long opNumber;

    @Column(name = "route_sheet")
    @NotBlank(message = "Route Sheet cannot be blank")
    private String routeSheet;

    @Column(name = "product_reference")
    @NotBlank(message = "Product Reference cannot be blank")
    private String productReference;

    @Column(name = "quantity")
    @NotNull(message = "Quantity cannot be null")
    @Positive(message = "Quantity must be positive")
    private Integer quantity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_machine_id")
    @JsonIgnore
    private ProjectMachine projectMachine;

    @Column(name = "priority")
    @Enumerated(EnumType.STRING)
    private OpPriority priority;

    @Column(name = "op_state")
    @Enumerated(EnumType.STRING)
    private OpState opState;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Op(Long opNumber, String routeSheet, String productReference, Long quantity, Long projectMachineId, OpPriority opPriority, OpState opState) {
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Op(Long opNumber, String routeSheet, String productReference, Integer quantity, ProjectMachine projectMachine, OpPriority priority, OpState opState) {
        this.opNumber = opNumber;
        this.routeSheet = routeSheet;
        this.productReference = productReference;
        this.quantity = quantity;
        this.projectMachine = projectMachine;
        this.priority = priority;
        this.opState = opState;
    }
}
