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
public class ProcedureTest {

    @Autowired
    private TestEntityManager entityManager;

    private Area area;

    @BeforeEach
    void setUp() {
        area = new Area();
        area.setAreaName("Test Area");
        entityManager.persist(area);
    }

    @Test
    public void testProcedurePersistence() {
        Procedure procedure = new Procedure();
        procedure.setArea(area);
        procedure.setProcedureName("Test Procedure");
        procedure.setProductive(true);

        entityManager.persistAndFlush(procedure);

        Procedure foundProcedure = entityManager.find(Procedure.class, procedure.getId());

        assertThat(foundProcedure).isNotNull();
        assertThat(foundProcedure.getArea()).isEqualTo(procedure.getArea());
        assertThat(foundProcedure.getProcedureName()).isEqualTo(procedure.getProcedureName());
        assertThat(foundProcedure.getProductive()).isEqualTo(procedure.getProductive());
    }
}
