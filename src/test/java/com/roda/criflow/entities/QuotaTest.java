package com.roda.criflow.entities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
public class QuotaTest {

    @Autowired
    private TestEntityManager entityManager;

    private ProjectMachine projectMachine;
    private Procedure procedure;

    @BeforeEach
    void setUp() {
        Area area = new Area();
        area.setAreaName("Test Area");
        entityManager.persist(area);

        procedure = new Procedure();
        procedure.setArea(area);
        procedure.setProcedureName("Test Procedure");
        procedure.setProductive(true);
        entityManager.persist(procedure);

        projectMachine = new ProjectMachine();
        projectMachine.setName("Test Project Machine");
        projectMachine.setProcedure(procedure);
        entityManager.persist(projectMachine);
    }

    @Test
    public void testQuotaPersistence() {
        Quota quota = new Quota();
        quota.setProcedureId(procedure.getId());
        quota.setProjectMachine(projectMachine);
        quota.setSecondsPerUnit(10.5);

        entityManager.persistAndFlush(quota);

        Quota foundQuota = entityManager.find(Quota.class, quota.getId());

        assertThat(foundQuota).isNotNull();
        assertThat(foundQuota.getProcedureId()).isEqualTo(quota.getProcedureId());
        assertThat(foundQuota.getProjectMachine()).isEqualTo(quota.getProjectMachine());
        assertThat(foundQuota.getSecondsPerUnit()).isEqualTo(quota.getSecondsPerUnit());
        assertThat(foundQuota.getCreatedAt()).isNotNull();
        assertThat(foundQuota.getUpdatedAt()).isNotNull();
    }
}
