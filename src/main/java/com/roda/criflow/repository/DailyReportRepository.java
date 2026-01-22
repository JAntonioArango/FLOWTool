package com.roda.criflow.repository;

import com.roda.criflow.dto.EfficiencyData;
import com.roda.criflow.entities.DailyReport;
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

@Query("SELECT new com.roda.criflow.dto.EfficiencyData(" +
       "e.name, " +
       "COALESCE((SELECT SUM(dr.hoursWorked) FROM DailyReport dr " +
                 "WHERE dr.employeeId = e.id AND dr.date BETWEEN :startDate AND :endDate " +
                 "AND (:employeeIds IS NULL OR dr.employeeId IN :employeeIds)), 0.0), " +
       "COALESCE(SUM(CASE WHEN p.productive = true THEN a.time / 60.0 ELSE 0 END), 0.0), " +
       "CASE WHEN COALESCE((SELECT SUM(dr2.hoursWorked) FROM DailyReport dr2 " +
                           "WHERE dr2.employeeId = e.id AND dr2.date BETWEEN :startDate AND :endDate " +
                           "AND (:employeeIds IS NULL OR dr2.employeeId IN :employeeIds)), 0.0) > 0 " +
       "THEN (COALESCE(SUM(CASE WHEN p.productive = true THEN a.time / 60.0 ELSE 0 END), 0.0) / " +
             "(SELECT SUM(dr3.hoursWorked) FROM DailyReport dr3 " +
              "WHERE dr3.employeeId = e.id AND dr3.date BETWEEN :startDate AND :endDate " +
              "AND (:employeeIds IS NULL OR dr3.employeeId IN :employeeIds))) * 100 " +
       "ELSE 0 END) " +
       "FROM Employee e " +
       "LEFT JOIN Activity a ON a.employee.id = e.id AND a.activityDate BETWEEN :startDate AND :endDate " +
       "LEFT JOIN a.procedure p " +
       "WHERE (:employeeIds IS NULL OR e.id IN :employeeIds) " +
       "AND EXISTS (SELECT 1 FROM DailyReport dr " +
                   "WHERE dr.employeeId = e.id AND dr.date BETWEEN :startDate AND :endDate) " +
       "GROUP BY e.id, e.name")

    List<EfficiencyData> findEfficiencyData(
            @Param("employeeIds") List<Long> employeeIds,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
