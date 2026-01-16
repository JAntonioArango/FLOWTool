package com.roda.criflow.entities;

import com.roda.criflow.types.OpPriority;
import com.roda.criflow.types.OpState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
public class OpTest {

    @Autowired
    private TestEntityManager entityManager;

    private ProjectMachine projectMachine;

    @BeforeEach
    void setUp() {
        Area area = new Area();
        area.setAreaName("Test Area");
        entityManager.persist(area);

        Procedure procedure = new Procedure();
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
    public void testOpPersistence() {
        Op op = new Op();
        op.setOpNumber(123456L);
        op.setRouteSheet("RS123");
        op.setProductReference("PROD123");
        op.setQuantity(100);
        op.setProjectMachine(projectMachine);
        op.setPriority(OpPriority.S);
        op.setOpState(OpState.PENDING);

        entityManager.persistAndFlush(op);

        Op foundOp = entityManager.find(Op.class, op.getId());

        assertThat(foundOp).isNotNull();
        assertThat(foundOp.getOpNumber()).isEqualTo(op.getOpNumber());
        assertThat(foundOp.getRouteSheet()).isEqualTo(op.getRouteSheet());
        assertThat(foundOp.getProductReference()).isEqualTo(op.getProductReference());
        assertThat(foundOp.getQuantity()).isEqualTo(op.getQuantity());
        assertThat(foundOp.getProjectMachine()).isEqualTo(op.getProjectMachine());
        assertThat(foundOp.getPriority()).isEqualTo(op.getPriority());
        assertThat(foundOp.getOpState()).isEqualTo(op.getOpState());
        assertThat(foundOp.getCreatedAt()).isNotNull();
        assertThat(foundOp.getUpdatedAt()).isNotNull();
    }
}
