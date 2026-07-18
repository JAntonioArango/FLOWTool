package com.roda.flowtool.services;

import com.roda.flowtool.entities.ProjectMachine;
import com.roda.flowtool.repository.ProjectMachineRepository;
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
public class ProjectMachineService {

    private final ProjectMachineRepository projectMachineRepository;

    @Cacheable("projectMachines")
    public List<ProjectMachine> getAllProjectMachines() {
        return projectMachineRepository.findAll();
    }

    @Cacheable("projectMachines")
    public Page<ProjectMachine> getAllProjectMachines(Pageable pageable) {
        return projectMachineRepository.findAll(pageable);
    }

    @CacheEvict(value = "projectMachines", allEntries = true)
    public ProjectMachine createProjectMachine(ProjectMachine projectMachine) {
        return projectMachineRepository.save(projectMachine);
    }

    @CacheEvict(value = "projectMachines", allEntries = true)
    public ProjectMachine updateProjectMachine(Long id, ProjectMachine projectMachine) {
        ProjectMachine existingProjectMachine = findProjectMachineById(id);
        existingProjectMachine.setName(projectMachine.getName());
        return projectMachineRepository.save(existingProjectMachine);
    }

    @CacheEvict(value = "projectMachines", allEntries = true)
    public void deleteProjectMachine(Long id) {
        ProjectMachine projectMachine = findProjectMachineById(id);
        projectMachineRepository.delete(projectMachine);
    }

    @Cacheable(value = "projectMachines", key = "#id")
    public ProjectMachine findProjectMachineById(Long id) {
        return projectMachineRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("ProjectMachine not found with id: " + id));
    }

    @Cacheable(value = "projectMachines", key = "'procedure-' + #procedureId")
    public List<ProjectMachine> findByProcedureId(Long procedureId) {
        return projectMachineRepository.findByProcedure_Id(procedureId);
    }
}
