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
public class ProjectMachineTest {

    @Autowired
    private TestEntityManager entityManager;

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
    }

    @Test
    public void testProjectMachinePersistence() {
        ProjectMachine projectMachine = new ProjectMachine();
        projectMachine.setName("Test Project Machine");
        projectMachine.setProcedure(procedure);

        entityManager.persistAndFlush(projectMachine);

        ProjectMachine foundProjectMachine = entityManager.find(ProjectMachine.class, projectMachine.getId());

        assertThat(foundProjectMachine).isNotNull();
        assertThat(foundProjectMachine.getName()).isEqualTo(projectMachine.getName());
        assertThat(foundProjectMachine.getProcedure()).isEqualTo(projectMachine.getProcedure());
    }
}
