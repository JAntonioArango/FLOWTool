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
public class EfficiencyTest {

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
    public void testEfficiencyPersistence() {
        Efficiency efficiency = new Efficiency();
        efficiency.setEmployee(employee);
        efficiency.setDate(LocalDate.now());
        efficiency.setWorkedHours(8.0);
        efficiency.setProductiveHours(7.5);
        efficiency.setEfficiency(93.75);

        entityManager.persistAndFlush(efficiency);

        Efficiency foundEfficiency = entityManager.find(Efficiency.class, efficiency.getId());

        assertThat(foundEfficiency).isNotNull();
        assertThat(foundEfficiency.getEmployee()).isEqualTo(efficiency.getEmployee());
        assertThat(foundEfficiency.getDate()).isEqualTo(efficiency.getDate());
        assertThat(foundEfficiency.getWorkedHours()).isEqualTo(efficiency.getWorkedHours());
        assertThat(foundEfficiency.getProductiveHours()).isEqualTo(efficiency.getProductiveHours());
        assertThat(foundEfficiency.getEfficiency()).isEqualTo(efficiency.getEfficiency());
    }
}
