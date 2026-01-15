package com.roda.criflow.repository;

import com.roda.criflow.entities.Nc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NcRepository extends JpaRepository<Nc, Long> {
}
