package com.roda.criflow.repository;

import com.roda.criflow.entities.ProjectMachine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectMachineRepository extends JpaRepository<ProjectMachine, Long> {
    ProjectMachine findByName(String name);
    List<ProjectMachine> findByProcedure_Id(Long procedureId);
}
