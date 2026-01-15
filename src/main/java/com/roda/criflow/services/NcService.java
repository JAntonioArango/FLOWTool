package com.roda.criflow.services;

import com.roda.criflow.entities.Nc;
import com.roda.criflow.repository.NcRepository;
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
public class NcService {

    private final NcRepository ncRepository;

    @Cacheable("ncs")
    public List<Nc> getAllNcs() {
        return ncRepository.findAll();
    }

    @Cacheable("ncs")
    public Page<Nc> getAllNcs(Pageable pageable) {
        return ncRepository.findAll(pageable);
    }

    @CacheEvict(value = "ncs", allEntries = true)
    public Nc createNc(Nc nc) {
        return ncRepository.save(nc);
    }

    @CacheEvict(value = "ncs", allEntries = true)
    public Nc updateNc(Long id, Nc nc) {
        Nc existingNc = findNcById(id);
        existingNc.setProcedureId(nc.getProcedureId());
        existingNc.setEmployeeId(nc.getEmployeeId());
        existingNc.setOpId(nc.getOpId());
        existingNc.setQuantity(nc.getQuantity());
        existingNc.setProjectMachineId(nc.getProjectMachineId());
        existingNc.setUpdatedAt(nc.getUpdatedAt());
        return ncRepository.save(existingNc);
    }

    @CacheEvict(value = "ncs", allEntries = true)
    public void deleteNc(Long id) {
        Nc nc = findNcById(id);
        ncRepository.delete(nc);
    }

    @Cacheable(value = "ncs", key = "#id")
    public Nc findNcById(Long id) {
        return ncRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Nc not found with id: " + id));
    }
}
