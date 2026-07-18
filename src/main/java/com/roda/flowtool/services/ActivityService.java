package com.roda.flowtool.services;

import com.roda.flowtool.entities.Activity;
import com.roda.flowtool.entities.Employee;
import com.roda.flowtool.entities.Op;
import com.roda.flowtool.entities.Procedure;
import com.roda.flowtool.entities.ProjectMachine;
import com.roda.flowtool.entities.Quota;
import com.roda.flowtool.repository.ActivityRepository;
import com.roda.flowtool.repository.EmployeeRepository;
import com.roda.flowtool.repository.OpRepository;
import com.roda.flowtool.repository.ProcedureRepository;
import com.roda.flowtool.repository.ProjectMachineRepository;
import com.roda.flowtool.repository.QuotaRepository;
import jakarta.persistence.EntityNotFoundException;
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

    public Page<Activity> getActivitiesWithFilters(Long employeeId, Long procedureId, LocalDate date, Pageable pageable) {
        return activityRepository.findWithFilters(employeeId, procedureId, date, pageable);
    }

    public List<Activity> findByEmployeeIdAndActivityDate(Long employeeId, LocalDate date) {
        return activityRepository.findByEmployeeIdAndActivityDate(employeeId, date);
    }

    @Transactional
    @CacheEvict(value = "activities", allEntries = true)
    public void createActivity(Activity activity) {
        reassociateDetachedEntities(activity);
        calculateAndSetProductiveMinutes(activity);
        activityRepository.save(activity);
    }

    @Cacheable(value = "activities", key = "#id")
    public Activity findActivityById(Long id) {
        return activityRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Activity not found with id: " + id));
    }

    @Transactional
    @CacheEvict(value = "activities", allEntries = true)
    public void updateActivity(Activity activity) {
        reassociateDetachedEntities(activity);
        calculateAndSetProductiveMinutes(activity);
        activityRepository.save(activity);
    }

    @CacheEvict(value = "activities", allEntries = true)
    public void deleteActivity(Long id) {
        activityRepository.findById(id).ifPresent(activity -> {
            activityRepository.deleteById(id);
        });
    }


    /**
     * Calculates productive hours for a given activity.
     * Formula: (realQuantity * secondsPerUnit) / 3600
     *
     * @param activity The activity to calculate productive hours for
     * @return Productive hours as Double, or null if quota not found or realQuantity is null
     */
    public Double calculateProductiveHours(Activity activity) {
        if (activity == null || activity.getRealQuantity() == null) {
            return null;
        }

        if (activity.getProcedure() == null || activity.getProjectMachine() == null) {
            log.warn("Activity {} missing procedure or project machine", activity.getId());
            return null;
        }

        // Find the quota for this procedure and project machine
        return quotaRepository
                .findByProcedureIdAndProjectMachineId(
                        activity.getProcedure().getId(),
                        activity.getProjectMachine().getId()
                )
                .map(quota -> activity.getProductiveHours(quota.getSecondsPerUnit()))
                .orElse(null);
    }

    /**
     * Gets the quota (secondsPerUnit) for a given activity.
     *
     * @param activity The activity to get quota for
     * @return The Quota entity, or null if not found
     */
    public Quota getQuotaForActivity(Activity activity) {
        if (activity == null || activity.getProcedure() == null || activity.getProjectMachine() == null) {
            return null;
        }

        return quotaRepository
                .findByProcedureIdAndProjectMachineId(
                        activity.getProcedure().getId(),
                        activity.getProjectMachine().getId()
                )
                .orElse(null);
    }

    private void calculateAndSetProductiveMinutes(Activity activity) {
        if (activity.getRealQuantity() != null) {
            Quota quota = getQuotaForActivity(activity);
            if (quota != null && quota.getSecondsPerUnit() != null) {
                double productiveMinutes = (activity.getRealQuantity() * quota.getSecondsPerUnit()) / 60;
                activity.setProductiveMinutes(Math.round(productiveMinutes));
            }
        }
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