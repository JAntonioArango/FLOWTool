package com.roda.flowtool.services;

import com.roda.flowtool.entities.Defect;
import com.roda.flowtool.repository.DefectRepository;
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
public class DefectService {

    private final DefectRepository defectRepository;

    @Cacheable("defects")
    public List<Defect> getAllDefects() {
        return defectRepository.findAll();
    }

    @Cacheable("defects")
    public Page<Defect> getAllDefects(Pageable pageable) {
        return defectRepository.findAll(pageable);
    }

    @CacheEvict(value = "defects", allEntries = true)
    public Defect createDefect(Defect defect) {
        return defectRepository.save(defect);
    }

    @CacheEvict(value = "defects", allEntries = true)
    public Defect updateDefect(Long id, Defect defect) {
        Defect existingDefect = findDefectById(id);
        existingDefect.setDefectName(defect.getDefectName());
        existingDefect.setDefectDescription(defect.getDefectDescription());
        return defectRepository.save(existingDefect);
    }

    @CacheEvict(value = "defects", allEntries = true)
    public void deleteDefect(Long id) {
        Defect defect = findDefectById(id);
        defectRepository.delete(defect);
    }

    @Cacheable(value = "defects", key = "#id")
    public Defect findDefectById(Long id) {
        return defectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Defect not found with id: " + id));
    }
}
