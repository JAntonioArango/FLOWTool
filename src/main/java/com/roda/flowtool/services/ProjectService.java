package com.roda.flowtool.services;

import com.roda.flowtool.entities.Project;
import com.roda.flowtool.repository.ProjectRepository;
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
public class ProjectService {

    private final ProjectRepository projectRepository;

    @Cacheable("projects")
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    @Cacheable("projects")
    public Page<Project> getAllProjects(Pageable pageable) {
        return projectRepository.findAll(pageable);
    }

    @CacheEvict(value = "projects", allEntries = true)
    public Project createProject(Project project) {
        return projectRepository.save(project);
    }

    @CacheEvict(value = "projects", allEntries = true)
    public Project updateProject(Long id, Project project) {
        Project existingProject = findProjectById(id);
        existingProject.setProjectName(project.getProjectName());
        return projectRepository.save(existingProject);
    }

    @CacheEvict(value = "projects", allEntries = true)
    public void deleteProject(Long id) {
        Project project = findProjectById(id);
        projectRepository.delete(project);
    }

    @Cacheable(value = "projects", key = "#id")
    public Project findProjectById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Project not found with id: " + id));
    }
}
