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
            "SUM(a.time) / 60.0, " +
            "SUM(CASE WHEN a.procedure.productive = true THEN a.time ELSE 0 END) / 60.0, " +
            "(SUM(CASE WHEN a.procedure.productive = true THEN a.time ELSE 0 END) * 100.0) / SUM(a.time)) " +
            "FROM Activity a JOIN a.employee e " +
            "WHERE (:employeeId IS NULL OR e.id = :employeeId) " +
            "AND (:areaId IS NULL OR a.procedure.area.id = :areaId) " +
            "AND (a.activityDate BETWEEN :startDate AND :endDate) " +
            "GROUP BY e.employeeName")
    List<EfficiencyData> findEfficiencyData(@Param("employeeId") Long employeeId,
                                            @Param("areaId") Long areaId,
                                            @Param("startDate") LocalDate startDate,
                                            @Param("endDate") LocalDate endDate);
}
