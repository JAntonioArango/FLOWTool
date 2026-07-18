package com.roda.flowtool.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "daily_reports", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"employee_id", "date"})
})
@Getter
@Setter
@NoArgsConstructor
public class DailyReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "employee_id")
    private Long employeeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", insertable = false, updatable = false)
    private Employee employee;

    private LocalDate date;

    private Double hoursWorked;

    @Transient
    private Double minutesWorked;

    public Double getMinutesWorked() {
        if (this.hoursWorked != null) {
            return this.hoursWorked * 60;
        }
        return this.minutesWorked;
    }

    public void setMinutesWorked(Double minutesWorked) {
        this.minutesWorked = minutesWorked;
        if (minutesWorked != null) {
            this.hoursWorked = minutesWorked / 60.0;
        } else {
            this.hoursWorked = null;
        }
    }
}
