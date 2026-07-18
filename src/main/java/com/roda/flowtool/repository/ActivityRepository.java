package com.roda.flowtool.repository;

import com.roda.flowtool.dto.EfficiencyData;
import com.roda.flowtool.entities.Activity;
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

    @EntityGraph(attributePaths = {"employee", "procedure", "op", "projectMachine"})
    @Query("SELECT a FROM Activity a WHERE " +
           "(:employeeId IS NULL OR a.employee.id = :employeeId) AND " +
           "(:procedureId IS NULL OR a.procedure.id = :procedureId) AND " +
           "(:date IS NULL OR a.activityDate = :date)")
    Page<Activity> findWithFilters(@Param("employeeId") Long employeeId,
                                   @Param("procedureId") Long procedureId,
                                   @Param("date") LocalDate date,
                                   Pageable pageable);

    @Query("SELECT new com.roda.flowtool.dto.EfficiencyData(" +
            "e.employeeName, " +
            "COALESCE((SELECT SUM(dr2.hoursWorked) FROM DailyReport dr2 WHERE dr2.employee.id = e.id AND dr2.date BETWEEN :startDate AND :endDate), 0.0), " +
            "COALESCE(SUM(a.productiveMinutes) / 60.0, 0.0)) " +
            "FROM Activity a " +
            "JOIN a.employee e " +
            "WHERE a.activityDate BETWEEN :startDate AND :endDate " +
            "AND (:employeeId IS NULL OR e.id = :employeeId) " +
            "GROUP BY e.id, e.employeeName")
    List<EfficiencyData> findEfficiencyData(@Param("employeeId") Long employeeId,
                                            @Param("startDate") LocalDate startDate,
                                            @Param("endDate") LocalDate endDate);

    @Query("SELECT new com.roda.flowtool.dto.EfficiencyData(" +
            "e.employeeName, " +
            "COALESCE((SELECT SUM(dr2.hoursWorked) FROM DailyReport dr2 WHERE dr2.employee.id = e.id AND dr2.date BETWEEN :startDate AND :endDate), 0.0), " +
            "COALESCE(SUM(a.productiveMinutes) / 60.0, 0.0)) " +
            "FROM Activity a " +
            "JOIN a.employee e " +
            "WHERE a.activityDate BETWEEN :startDate AND :endDate " +
            "AND e.id IN :employeeIds " +
            "GROUP BY e.id, e.employeeName")
    List<EfficiencyData> findEfficiencyDataByEmployees(@Param("employeeIds") List<Long> employeeIds,
                                                       @Param("startDate") LocalDate startDate,
                                                       @Param("endDate") LocalDate endDate);
}