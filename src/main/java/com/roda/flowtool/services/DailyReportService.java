package com.roda.flowtool.services;

import com.roda.flowtool.entities.DailyReport;
import com.roda.flowtool.repository.DailyReportRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class DailyReportService {

    private final DailyReportRepository dailyReportRepository;

    @Cacheable("dailyReports")
    public Page<DailyReport> getAllDailyReports(Pageable pageable) {
        return dailyReportRepository.findAll(pageable);
    }

    @CacheEvict(value = "dailyReports", allEntries = true)
    public DailyReport createDailyReport(DailyReport dailyReport) {
        Optional<DailyReport> existingReport = dailyReportRepository.findByEmployeeIdAndDate(dailyReport.getEmployeeId(), dailyReport.getDate());
        if (existingReport.isPresent()) {
            throw new IllegalStateException("A daily report for this employee on this date already exists.");
        }
        return dailyReportRepository.save(dailyReport);
    }

    @CacheEvict(value = "dailyReports", allEntries = true)
    public DailyReport updateDailyReport(Integer id, DailyReport dailyReport) {
        DailyReport existingDailyReport = findDailyReportById(id);
        existingDailyReport.setDate(dailyReport.getDate());
        existingDailyReport.setEmployeeId(dailyReport.getEmployeeId());
        existingDailyReport.setHoursWorked(dailyReport.getHoursWorked());
        return dailyReportRepository.save(existingDailyReport);
    }

    @CacheEvict(value = "dailyReports", allEntries = true)
    public void deleteDailyReport(Integer id) {
        DailyReport dailyReport = findDailyReportById(id);
        dailyReportRepository.delete(dailyReport);
    }

    @Cacheable(value = "dailyReports", key = "#id")
    public DailyReport findDailyReportById(Integer id) {
        return dailyReportRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("DailyReport not found with id: " + id));
    }

    public Optional<DailyReport> findByEmployeeIdAndDate(Long employeeId, LocalDate date) {
        return dailyReportRepository.findByEmployeeIdAndDate(employeeId, date);
    }

    public boolean existsByEmployeeIdAndDate(Long employeeId, LocalDate date) {
        return dailyReportRepository.findByEmployeeIdAndDate(employeeId, date).isPresent();
    }
}
