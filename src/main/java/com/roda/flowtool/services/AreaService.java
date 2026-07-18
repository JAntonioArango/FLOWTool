package com.roda.flowtool.services;

import com.roda.flowtool.entities.Area;
import com.roda.flowtool.repository.AreaRepository;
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
public class AreaService {

    private final AreaRepository areaRepository;

    @Cacheable("areas")
    public List<Area> getAllAreas() {
        return areaRepository.findAll();
    }

    @Cacheable("areas")
    public Page<Area> getAllAreas(Pageable pageable) {
        return areaRepository.findAll(pageable);
    }

    @CacheEvict(value = "areas", allEntries = true)
    public Area createArea(Area area) {
        return areaRepository.save(area);
    }

    @CacheEvict(value = "areas", allEntries = true)
    public Area updateArea(Long id, Area area) {
        Area existingArea = findAreaById(id);
        existingArea.setAreaName(area.getAreaName());
        return areaRepository.save(existingArea);
    }

    @CacheEvict(value = "areas", allEntries = true)
    public void deleteArea(Long id) {
        Area area = findAreaById(id);
        areaRepository.delete(area);
    }

    @Cacheable(value = "areas", key = "#id")
    public Area findAreaById(Long id) {
        return areaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Area not found with id: " + id));
    }
}
