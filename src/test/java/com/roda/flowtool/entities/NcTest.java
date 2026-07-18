package com.roda.flowtool.entities;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
public class NcTest {

    @Autowired
    private TestEntityManager entityManager;

    @Test
    public void testNcPersistence() {
        Nc nc = new Nc();
        nc.setProcedureId(1L);
        nc.setDefectId(1L);
        nc.setEmployeeId(1L);
        nc.setOpId(1L);
        nc.setQuantity(100L);
        nc.setNcQuantity(5L);
        nc.setProductReference("REF123");
        nc.setProjectMachineId(1L);
        nc.setCreatedAt(LocalDateTime.of(2023, 1, 1, 10, 0, 0));
        nc.setUpdatedAt(LocalDateTime.of(2023, 1, 1, 10, 0, 0));

        entityManager.persistAndFlush(nc);

        Nc foundNc = entityManager.find(Nc.class, nc.getId());

        assertThat(foundNc).isNotNull();
        assertThat(foundNc.getProcedureId()).isEqualTo(nc.getProcedureId());
        assertThat(foundNc.getDefectId()).isEqualTo(nc.getDefectId());
        assertThat(foundNc.getEmployeeId()).isEqualTo(nc.getEmployeeId());
        assertThat(foundNc.getOpId()).isEqualTo(nc.getOpId());
        assertThat(foundNc.getQuantity()).isEqualTo(nc.getQuantity());
        assertThat(foundNc.getNcQuantity()).isEqualTo(nc.getNcQuantity());
        assertThat(foundNc.getProductReference()).isEqualTo(nc.getProductReference());
        assertThat(foundNc.getProjectMachineId()).isEqualTo(nc.getProjectMachineId());
        assertThat(foundNc.getCreatedAt()).isEqualTo(nc.getCreatedAt());
        assertThat(foundNc.getUpdatedAt()).isEqualTo(nc.getUpdatedAt());
    }
}
