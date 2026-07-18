package com.roda.flowtool.entities;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
public class MachineTest {

    @Autowired
    private TestEntityManager entityManager;

    @Test
    public void testMachinePersistence() {
        Machine machine = new Machine();
        machine.setMachineName("Test Machine");

        entityManager.persistAndFlush(machine);

        Machine foundMachine = entityManager.find(Machine.class, machine.getId());

        assertThat(foundMachine).isNotNull();
        assertThat(foundMachine.getMachineName()).isEqualTo(machine.getMachineName());
    }
}
