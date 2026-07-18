package com.roda.flowtool.repository;

import com.roda.flowtool.entities.Nc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NcRepository extends JpaRepository<Nc, Long> {
}
