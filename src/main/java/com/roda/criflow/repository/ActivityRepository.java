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
            "COALESCE(SUM(a.time), 0) / 60.0, " +
            "COALESCE(SUM(a.realQuantity * q.secondsPerUnit), 0) / 3600.0, " +
            "CASE WHEN COALESCE(SUM(a.time), 0) > 0 THEN (COALESCE(SUM(a.realQuantity * q.secondsPerUnit), 0) / COALESCE(SUM(a.time), 0)) * 100 ELSE 0.0 END) " +
            "FROM Activity a " +
            "JOIN a.employee e " +
            "JOIN a.procedure p " +
            "LEFT JOIN Quota q ON q.procedureId = p.id AND q.projectMachine.id = a.projectMachine.id " +
            "WHERE (:employeeId IS NULL OR e.id = :employeeId) " +
            "AND (:areaId IS NULL OR p.area.id = :areaId) " +
            "AND (a.activityDate BETWEEN :startDate AND :endDate) " +
            "GROUP BY e.employeeName")
    List<EfficiencyData> findEfficiencyData(@Param("employeeId") Long employeeId,
                                            @Param("areaId") Long areaId,
                                            @Param("startDate") LocalDate startDate,
                                            @Param("endDate") LocalDate endDate);
}
