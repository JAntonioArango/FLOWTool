package com.roda.criflow.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "efficiencies")
@Getter
@Setter
@NoArgsConstructor
public class Efficiency {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id")
    private Employee employee;

    @Column(name = "date")
    private LocalDate date;

    @Column(name = "worked_hours")
    private Double workedHours = 0.0;

    @Column(name = "productive_hours")
    private Double productiveHours = 0.0;

    @Column(name = "efficiency")
    private Double efficiency = 0.0;
}
