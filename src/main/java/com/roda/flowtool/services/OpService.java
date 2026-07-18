package com.roda.flowtool.services;

import com.roda.flowtool.entities.Activity;
import com.roda.flowtool.entities.Op;
import com.roda.flowtool.entities.ProjectMachine;
import com.roda.flowtool.entities.User;
import com.roda.flowtool.repository.ActivityRepository;
import com.roda.flowtool.repository.OpRepository;
import com.roda.flowtool.repository.ProjectMachineRepository;
import com.roda.flowtool.repository.UserRepository;
import com.roda.flowtool.types.OpPriority;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class OpService {

    private final OpRepository opRepository;
    private final ProjectMachineRepository projectMachineRepository;
    private final UserRepository userRepository;
    private final ActivityRepository activityRepository;

    @Caching(evict = {
            @CacheEvict(value = "ops", allEntries = true),
            @CacheEvict(value = "opsList", allEntries = true)
    })
    public Op createOp(Op op) {
        if (opRepository.existsByOpNumber(op.getOpNumber())) {
            throw new IllegalArgumentException("Op Number already exists: " + op.getOpNumber());
        }
        if (op.getProjectMachine() != null && op.getProjectMachine().getId() != null) {
            ProjectMachine projectMachine = projectMachineRepository.findById(op.getProjectMachine().getId())
                    .orElseThrow(() -> new EntityNotFoundException("ProjectMachine not found"));
            op.setProjectMachine(projectMachine);
        }
        return opRepository.save(op);
    }

    @Caching(evict = {
            @CacheEvict(value = "ops", allEntries = true),
            @CacheEvict(value = "opsList", allEntries = true)
    })
    public Op updateOp(Long id, Op opDetails) {
        Op existingOp = findOpById(id);
        existingOp.setOpNumber(opDetails.getOpNumber());
        existingOp.setRouteSheet(opDetails.getRouteSheet());
        existingOp.setProductReference(opDetails.getProductReference());
        existingOp.setQuantity(opDetails.getQuantity());
        existingOp.setPriority(opDetails.getPriority());
        existingOp.setOpState(opDetails.getOpState());

        if (opDetails.getProjectMachine() != null && opDetails.getProjectMachine().getId() != null) {
            ProjectMachine projectMachine = projectMachineRepository.findById(opDetails.getProjectMachine().getId())
                    .orElseThrow(() -> new EntityNotFoundException("ProjectMachine not found"));
            existingOp.setProjectMachine(projectMachine);
        }

        return opRepository.save(existingOp);
    }

    @Caching(evict = {
            @CacheEvict(value = "ops", allEntries = true),
            @CacheEvict(value = "opsList", allEntries = true)
    })
    public void deleteOp(Long id) {
        Op existingOp = findOpById(id);
        opRepository.delete(existingOp);
    }

    @Cacheable(value = "ops", key = "#id")
    public Op findOpById(Long id) {
        return opRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Op not found with id: " + id));
    }

    // Temporarily remove @Cacheable to test
    public Op findOpByOpNumber(Long opNumber) {
        if (opNumber == null) {
            throw new IllegalArgumentException("Op Number cannot be empty");
        }

        return opRepository.findByOpNumber(opNumber)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Op not found with opNumber: " + opNumber
                ));
    }

    @Cacheable("opsList")
    public Page<Op> getAllOps(Pageable pageable) {
        return opRepository.findAll(pageable);
    }

    @Cacheable("opsList")
    public Page<Op> searchOps(String searchType, String searchValue, Pageable pageable) {
        switch (searchType) {
            case "opNumber":
                try {
                    return opRepository.findByOpNumber(Long.parseLong(searchValue), pageable);
                } catch (NumberFormatException e) {
                    return opRepository.findAll(pageable);
                }
            case "reference":
                return opRepository.findByProductReferenceContainingIgnoreCase(searchValue, pageable);
            case "priority":
                try {
                    OpPriority priority = OpPriority.valueOf(searchValue.toUpperCase());
                    return opRepository.findByPriority(priority, pageable);
                } catch (IllegalArgumentException e) {
                    return opRepository.findAll(pageable);
                }
            case "projectMachineId":
                try {
                    return opRepository.findByProjectMachine_Id(Long.parseLong(searchValue), pageable);
                } catch (NumberFormatException e) {
                    return opRepository.findAll(pageable);
                }
            default:
                return opRepository.findAll(pageable);
        }
    }

    public List<Activity> getActivitiesByOpId(Long opId) {
        return activityRepository.findByOpIdOrderByCreatedAt(opId);
    }
}
