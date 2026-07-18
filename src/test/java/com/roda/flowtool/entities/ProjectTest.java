package com.roda.flowtool.entities;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
public class ProjectTest {

    @Autowired
    private TestEntityManager entityManager;

    @Test
    public void testProjectPersistence() {
        Project project = new Project();
        project.setProjectName("Test Project");

        entityManager.persistAndFlush(project);

        Project foundProject = entityManager.find(Project.class, project.getId());

        assertThat(foundProject).isNotNull();
        assertThat(foundProject.getProjectName()).isEqualTo(project.getProjectName());
    }
}
