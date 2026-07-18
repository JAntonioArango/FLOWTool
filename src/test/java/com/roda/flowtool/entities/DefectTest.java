package com.roda.flowtool.entities;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
public class DefectTest {

    @Autowired
    private TestEntityManager entityManager;

    @Test
    public void testDefectPersistence() {
        Defect defect = new Defect();
        defect.setDefectName("Test Defect");
        defect.setDefectDescription("Test Defect Description");

        entityManager.persistAndFlush(defect);

        Defect foundDefect = entityManager.find(Defect.class, defect.getId());

        assertThat(foundDefect).isNotNull();
        assertThat(foundDefect.getDefectName()).isEqualTo(defect.getDefectName());
        assertThat(foundDefect.getDefectDescription()).isEqualTo(defect.getDefectDescription());
    }
}
