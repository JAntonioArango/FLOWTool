package com.roda.flowtool.repository;

import com.roda.flowtool.entities.Op;
import com.roda.flowtool.types.OpPriority;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OpRepository extends JpaRepository<Op, Long> {
    boolean existsByOpNumber(Long opNumber);
    Optional<Op> findByOpNumber(Long opNumber);
    Page<Op> findByOpNumber(Long opNumber, Pageable pageable);
    Page<Op> findByProductReferenceContainingIgnoreCase(String productReference, Pageable pageable);
    Page<Op> findByPriority(OpPriority priority, Pageable pageable);
    Page<Op> findByProjectMachine_Id(Long projectMachineId, Pageable pageable);

    @EntityGraph(attributePaths = {"projectMachine"})
    Page<Op> findAll(Pageable pageable);
}
