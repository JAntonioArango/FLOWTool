package com.roda.flowtool.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "activities")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "op_id")
    @JsonIgnore
    private Op op;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id")
    @JsonIgnore
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "procedure_id")
    @JsonIgnore
    private Procedure procedure;

    @ManyToOne
    @JoinColumn(name = "project_machine_id")
    @JsonIgnore
    private ProjectMachine projectMachine;

    private Long time;

    private Long realQuantity;

    private Long productiveMinutes;

    private LocalDate activityDate;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    /**
     * Calculates productive hours based on real quantity and quota (secondsPerUnit).
     * Formula: (realQuantity * secondsPerUnit) / 3600
     *
     * @param secondsPerUnit The quota value from the Quota entity
     * @return Productive hours as Double, or null if realQuantity is null
     */
    @Transient
    public Double getProductiveHours(Double secondsPerUnit) {
        if (realQuantity == null || secondsPerUnit == null) {
            return null;
        }
        return (realQuantity * secondsPerUnit) / 3600.0;
    }

//    /**
//     * Calculates productive hours using a Quota object.
//     *
//     * @param quota The Quota entity containing secondsPerUnit
//     * @return Productive hours as Double, or null if quota or realQuantity is null
//     */
//    @Transient
//    public Double getProductiveHours(com.roda.flowtool.entities.Quota quota) {
//        if (quota == null) {
//            return null;
//        }
//        return getProductiveHours(quota.getSecondsPerUnit());
//    }


}
