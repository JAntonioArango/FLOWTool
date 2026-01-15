package com.roda.criflow.repository;

import com.roda.criflow.entities.ProjectMachine;
import com.roda.criflow.entities.Quota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface QuotaRepository extends JpaRepository<Quota, Long> {
    Optional<Quota> findByProcedureIdAndProjectMachine(Long procedureId, ProjectMachine projectMachine);

    Optional<Quota> findByProcedureIdAndProjectMachineId(Long procedureId, Long projectMachineId);
}
