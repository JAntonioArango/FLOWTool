package com.roda.flowtool.services;

import com.roda.flowtool.entities.ProjectMachine;
import com.roda.flowtool.entities.Quota;
import com.roda.flowtool.repository.QuotaRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class QuotaService {

    private final QuotaRepository quotaRepository;

    @Cacheable("quotas")
    public List<Quota> getAllQuotas() {
        return quotaRepository.findAll();
    }

    @Cacheable("quotas")
    public Page<Quota> getAllQuotas(Pageable pageable) {
        return quotaRepository.findAll(pageable);
    }

    @CacheEvict(value = "quotas", allEntries = true)
    public Quota createQuota(Quota quota) {
        return quotaRepository.save(quota);
    }

    @CacheEvict(value = "quotas", allEntries = true)
    public Quota updateQuota(Long id, Quota quota) {
        Quota existingQuota = findQuotaById(id);
        existingQuota.setProcedureId(quota.getProcedureId());
        existingQuota.setProjectMachine(quota.getProjectMachine());
        existingQuota.setSecondsPerUnit(quota.getSecondsPerUnit());
        existingQuota.setUpdatedAt(quota.getUpdatedAt());
        return quotaRepository.save(existingQuota);
    }

    @CacheEvict(value = "quotas", allEntries = true)
    public void deleteQuota(Long id) {
        Quota quota = findQuotaById(id);
        quotaRepository.delete(quota);
    }

    @Cacheable(value = "quotas", key = "#id")
    public Quota findQuotaById(Long id) {
        return quotaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Quota not found with id: " + id));
    }

    public Optional<Quota> findByProcedureIdAndProjectMachine(Long procedureId, ProjectMachine projectMachine) {
        return quotaRepository.findByProcedureIdAndProjectMachine(procedureId, projectMachine);
    }
}
