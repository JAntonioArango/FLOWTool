package com.roda.flowtool.services;

import com.roda.flowtool.entities.Procedure;
import com.roda.flowtool.repository.ProcedureRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ProcedureService {

    private final ProcedureRepository procedureRepository;

    @Cacheable("procedures")
    public List<Procedure> getAllProcedures() {
        return procedureRepository.findAll();
    }

    @Cacheable("procedures")
    public Page<Procedure> getAllProcedures(Pageable pageable) {
        return procedureRepository.findAll(pageable);
    }

    @CacheEvict(value = "procedures", allEntries = true)
    public Procedure createProcedure(Procedure procedure) {
        return procedureRepository.save(procedure);
    }

    @CacheEvict(value = "procedures", allEntries = true)
    public Procedure updateProcedure(Long id, Procedure procedure) {
        Procedure existingProcedure = findProcedureById(id);
        existingProcedure.setProcedureName(procedure.getProcedureName());
        existingProcedure.setArea(procedure.getArea());
        return procedureRepository.save(existingProcedure);
    }

    @CacheEvict(value = "procedures", allEntries = true)
    public void deleteProcedure(Long id) {
        Procedure procedure = findProcedureById(id);
        procedureRepository.delete(procedure);
    }

    @Cacheable(value = "procedures", key = "#id")
    public Procedure findProcedureById(Long id) {
        return procedureRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Procedure not found with id: " + id));
    }
}
