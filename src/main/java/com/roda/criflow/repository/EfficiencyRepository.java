package com.roda.criflow.repository;

import com.roda.criflow.dto.EfficiencyData;
import com.roda.criflow.entities.Employee;
import com.roda.criflow.entities.Efficiency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface EfficiencyRepository extends JpaRepository<Efficiency, Integer> {
    Optional<Efficiency> findByEmployeeAndDate(Employee employee, LocalDate date);

    @Query("SELECT new com.roda.criflow.dto.EfficiencyData(" +
            "e.employee.employeeName, " +
            "SUM(e.workedHours), " +
            "SUM(e.productiveHours), " +
            "CASE WHEN SUM(e.workedHours) > 0 THEN (SUM(e.productiveHours) * 100.0) / SUM(e.workedHours) ELSE 0 END) " +
            "FROM Efficiency e " +
            "WHERE (:employeeId IS NULL OR e.employee.id = :employeeId) " +
            "AND (e.date BETWEEN :startDate AND :endDate) " +
            "GROUP BY e.employee.employeeName")
    List<EfficiencyData> findEfficiencyData(@Param("employeeId") Long employeeId,
                                            @Param("startDate") LocalDate startDate,
                                            @Param("endDate") LocalDate endDate);
}
