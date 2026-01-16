package com.roda.criflow.entities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
public class DailyReportTest {

    @Autowired
    private TestEntityManager entityManager;

    private Employee employee;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password");
        user.setRole("USER");
        entityManager.persist(user);

        employee = new Employee();
        employee.setUser(user);
        employee.setEmployeeName("Test Employee");
        employee.setActive(true);
        entityManager.persist(employee);
    }

    @Test
    public void testDailyReportPersistence() {
        DailyReport dailyReport = new DailyReport();
        dailyReport.setEmployeeId(employee.getId());
        dailyReport.setDate(LocalDate.now());
        dailyReport.setHoursWorked(8.0);

        entityManager.persistAndFlush(dailyReport);

        DailyReport foundDailyReport = entityManager.find(DailyReport.class, dailyReport.getId());

        assertThat(foundDailyReport).isNotNull();
        assertThat(foundDailyReport.getEmployeeId()).isEqualTo(dailyReport.getEmployeeId());
        assertThat(foundDailyReport.getDate()).isEqualTo(dailyReport.getDate());
        assertThat(foundDailyReport.getHoursWorked()).isEqualTo(dailyReport.getHoursWorked());
    }
}
