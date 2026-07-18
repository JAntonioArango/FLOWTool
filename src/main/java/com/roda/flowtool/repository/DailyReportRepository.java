package com.roda.flowtool.repository;

import com.roda.flowtool.dto.EfficiencyData;
import com.roda.flowtool.entities.DailyReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailyReportRepository extends JpaRepository<DailyReport, Integer> {

    Optional<DailyReport> findByEmployeeIdAndDate(Long employeeId, LocalDate date);

    @Query("SELECT new com.roda.flowtool.dto.EfficiencyData(" +
            "e.employeeName, " +
            "COALESCE((SELECT SUM(dr2.hoursWorked) FROM DailyReport dr2 WHERE dr2.employee.id = e.id AND dr2.date BETWEEN :startDate AND :endDate), 0.0), " +
            "COALESCE(SUM(CASE WHEN p.productive = true THEN a.time / 60.0 ELSE 0.0 END), 0.0)) " +
            "FROM Employee e " +
            "LEFT JOIN Activity a ON a.employee.id = e.id AND a.activityDate BETWEEN :startDate AND :endDate " +
            "LEFT JOIN a.procedure p " +
            "WHERE (:employeeIds IS NULL OR e.id IN :employeeIds) " +
            "GROUP BY e.id, e.employeeName " +
            "HAVING COALESCE((SELECT SUM(dr2.hoursWorked) FROM DailyReport dr2 WHERE dr2.employee.id = e.id AND dr2.date BETWEEN :startDate AND :endDate), 0.0) > 0")
    List<EfficiencyData> findEfficiencyData(
            @Param("employeeIds") List<Long> employeeIds,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}