package com.roda.criflow.services;

import com.roda.criflow.entities.*;
import com.roda.criflow.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final OpRepository opRepository;
    private final EmployeeRepository employeeRepository;
    private final ProcedureRepository procedureRepository;
    private final ProjectMachineRepository projectMachineRepository;
    private final QuotaRepository quotaRepository;


    @Cacheable("activities")
    public Page<Activity> getAllActivities(Pageable pageable) {
        return activityRepository.findAll(pageable);
    }

    public List<Activity> findByEmployeeIdAndActivityDate(Long employeeId, LocalDate date) {
        return activityRepository.findByEmployeeIdAndActivityDate(employeeId, date);
    }

    @Transactional
    @CacheEvict(value = "activities", allEntries = true)
    public void createActivity(Activity activity) {
        reassociateDetachedEntities(activity);
        activityRepository.save(activity);
    }

    @Cacheable(value = "activities", key = "#id")
    public Activity findActivityById(Long id) {
        return activityRepository.findById(id).orElse(null);
    }

    @Transactional
    @CacheEvict(value = "activities", allEntries = true)
    public void updateActivity(Activity activity) {
        reassociateDetachedEntities(activity);
        activityRepository.save(activity);
    }

    @CacheEvict(value = "activities", allEntries = true)
    public void deleteActivity(Long id) {
        activityRepository.findById(id).ifPresent(activity -> {
            activityRepository.deleteById(id);
        });
    }

    private void reassociateDetachedEntities(Activity activity) {
        if (activity.getOp() != null && activity.getOp().getId() != null) {
            Op managedOp = opRepository.findById(activity.getOp().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid Op ID: " + activity.getOp().getId()));
            activity.setOp(managedOp);
        }
        if (activity.getEmployee() != null && activity.getEmployee().getId() != null) {
            Employee managedEmployee = employeeRepository.findById(activity.getEmployee().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid Employee ID: " + activity.getEmployee().getId()));
            activity.setEmployee(managedEmployee);
        }
        if (activity.getProcedure() != null && activity.getProcedure().getId() != null) {
            Procedure managedProcedure = procedureRepository.findById(activity.getProcedure().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid Procedure ID: " + activity.getProcedure().getId()));
            activity.setProcedure(managedProcedure);
        }
        if (activity.getProjectMachine() != null && activity.getProjectMachine().getId() != null) {
            ProjectMachine managedProjectMachine = projectMachineRepository.findById(activity.getProjectMachine().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid ProjectMachine ID: " + activity.getProjectMachine().getId()));
            activity.setProjectMachine(managedProjectMachine);
        }
    }
}
