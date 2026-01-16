package com.roda.criflow.entities;

import com.roda.criflow.types.OpPriority;
import com.roda.criflow.types.OpState;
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
public class ActivityTest {

    @Autowired
    private TestEntityManager entityManager;

    private Op op;
    private Employee employee;
    private Procedure procedure;
    private ProjectMachine projectMachine;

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

        op = new Op();
        op.setOpNumber(123456L);
        op.setRouteSheet("RS123");
        op.setProductReference("PROD123");
        op.setQuantity(100);
        op.setProjectMachine(projectMachine);
        op.setPriority(OpPriority.A);
        op.setOpState(OpState.PENDING);
        entityManager.persist(op);
    }

    @Test
    public void testActivityPersistence() {
        Activity activity = new Activity();
        activity.setOp(op);
        activity.setEmployee(employee);
        activity.setProcedure(procedure);
        activity.setProjectMachine(projectMachine);
        activity.setTime(3600L);
        activity.setRealQuantity(50L);
        activity.setActivityDate(LocalDate.now());

        entityManager.persistAndFlush(activity);

        Activity foundActivity = entityManager.find(Activity.class, activity.getId());

        assertThat(foundActivity).isNotNull();
        assertThat(foundActivity.getOp()).isEqualTo(activity.getOp());
        assertThat(foundActivity.getEmployee()).isEqualTo(activity.getEmployee());
        assertThat(foundActivity.getProcedure()).isEqualTo(activity.getProcedure());
        assertThat(foundActivity.getProjectMachine()).isEqualTo(activity.getProjectMachine());
        assertThat(foundActivity.getTime()).isEqualTo(activity.getTime());
        assertThat(foundActivity.getRealQuantity()).isEqualTo(activity.getRealQuantity());
        assertThat(foundActivity.getActivityDate()).isEqualTo(activity.getActivityDate());
        assertThat(foundActivity.getCreatedAt()).isNotNull();
    }
}
