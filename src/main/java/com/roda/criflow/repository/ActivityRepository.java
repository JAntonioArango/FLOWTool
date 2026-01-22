package com.roda.criflow.repository;

import com.roda.criflow.dto.EfficiencyData;
import com.roda.criflow.entities.Activity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {
    List<Activity> findByOpId(Long opId);
    List<Activity> findByEmployeeIdAndActivityDate(Long employeeId, LocalDate date);

    List<Activity> findByOpIdOrderByCreatedAt(Long opId);

    @EntityGraph(attributePaths = {"employee", "procedure", "op", "projectMachine"})
    Page<Activity> findAll(Pageable pageable);

    @Query("SELECT new com.roda.criflow.dto.EfficiencyData(" +
            "e.employeeName, " +
            "COALESCE(SUM(dr.hoursWorked), 0.0), " + // Total worked hours from DailyReport
            "COALESCE(SUM(a.productiveMinutes) / 60.0, 0.0), " + // Productive hours from productiveMinutes field
            "CASE WHEN SUM(dr.hoursWorked) > 0 THEN (((SUM(a.productiveMinutes))/ 60.0 ) / SUM(dr.hoursWorked) * 100.0) ELSE 0.0 END) " + // Efficiency %
            "FROM Activity a " +
            "JOIN a.employee e " +
            "JOIN DailyReport dr ON dr.employee.id = e.id AND dr.date = a.activityDate " +
            "WHERE a.activityDate BETWEEN :startDate AND :endDate " +
            "AND (:employeeId IS NULL OR e.id = :employeeId) " +
            "GROUP BY e.id, e.employeeName")
    List<EfficiencyData> findEfficiencyData(@Param("employeeId") Long employeeId,
                                            @Param("startDate") LocalDate startDate,
                                            @Param("endDate") LocalDate endDate);

    @Query("SELECT new com.roda.criflow.dto.EfficiencyData(" +
            "e.employeeName, " +
            "COALESCE(SUM(dr.hoursWorked), 0.0), " + // Total worked hours from DailyReport
            "COALESCE(SUM(a.productiveMinutes) / 60.0, 0.0), " + // Productive hours from productiveMinutes field
            "CASE WHEN SUM(dr.hoursWorked) > 0 THEN (((SUM(a.productiveMinutes)) / 60.0 )  / 60.0 / SUM(dr.hoursWorked) * 100.0) ELSE 0.0 END) " + // Efficiency %
            "FROM Activity a " +
            "JOIN a.employee e " +
            "JOIN DailyReport dr ON dr.employee.id = e.id AND dr.date = a.activityDate " +
            "WHERE a.activityDate BETWEEN :startDate AND :endDate " +
            "AND e.id IN :employeeIds " +
            "GROUP BY e.id, e.employeeName")
    List<EfficiencyData> findEfficiencyDataByEmployees(@Param("employeeIds") List<Long> employeeIds,
                                                       @Param("startDate") LocalDate startDate,
                                                       @Param("endDate") LocalDate endDate);
}
