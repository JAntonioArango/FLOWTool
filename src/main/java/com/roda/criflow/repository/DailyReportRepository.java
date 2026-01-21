package com.roda.criflow.repository;

import com.roda.criflow.dto.EfficiencyData;
import com.roda.criflow.entities.DailyReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailyReportRepository extends JpaRepository<DailyReport, Integer> {

    @Override
    @EntityGraph(attributePaths = {"employee"})
    Page<DailyReport> findAll(Pageable pageable);

    Optional<DailyReport> findByEmployeeIdAndDate(Long employeeId, LocalDate date);

    @Query("SELECT new com.roda.criflow.dto.EfficiencyData(" +
            "e.employeeName, " +
            "COALESCE(SUM(dr.hoursWorked), 0.0), " +
            "COALESCE(SUM(CASE WHEN p.productive = true THEN a.time ELSE 0 END) / 60.0, 0.0), " +
            "CASE WHEN COALESCE(SUM(dr.hoursWorked), 0.0) > 0 THEN (COALESCE(SUM(CASE WHEN p.productive = true THEN a.time ELSE 0 END) / 60.0, 0.0) * 100.0) / COALESCE(SUM(dr.hoursWorked), 1.0) ELSE 0.0 END) " +
            "FROM Employee e " +
            "LEFT JOIN DailyReport dr ON e.id = dr.employeeId AND dr.date BETWEEN :startDate AND :endDate " +
            "LEFT JOIN Activity a ON e.id = a.employee.id AND a.activityDate BETWEEN :startDate AND :endDate " +

            "LEFT JOIN a.procedure p " +
            "WHERE (:employeeIds IS NULL OR e.id IN :employeeIds) " +
            "GROUP BY e.employeeName")
    List<EfficiencyData> findEfficiencyData(@Param("employeeIds") List<Long> employeeIds,
                                            @Param("startDate") LocalDate startDate,
                                            @Param("endDate") LocalDate endDate);

    @Query("SELECT SUM(dr.hoursWorked) FROM DailyReport dr WHERE dr.date BETWEEN :startDate AND :endDate")
    Double sumHoursWorkedByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
