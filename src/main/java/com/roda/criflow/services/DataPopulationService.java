package com.roda.criflow.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class DataPopulationService {

    private final PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public DataPopulationService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void populateDatabase() {
        System.out.println("Starting database population...");

        // Clear existing data (optional - be careful in production!)
//        clearDatabase();

        // Populate in dependency order
//        populateUsers();
//        populateProjectMachines();
//        populateProjects();
//        populateAreas();
//        populateMachines();
//        populateProcedures();
//        populateEmployees();
//        populateDefects();
//        populateQuotas();
//        populateOps();
//        populateNcs();

        System.out.println("Database population completed!");
    }

    private void clearDatabase() {
        // Disable foreign key checks for truncation
        jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 0");

        // Truncate tables in reverse dependency order
        jdbcTemplate.execute("TRUNCATE TABLE ncs");
        jdbcTemplate.execute("TRUNCATE TABLE activities");
        jdbcTemplate.execute("TRUNCATE TABLE ops");
        jdbcTemplate.execute("TRUNCATE TABLE quotas");
        jdbcTemplate.execute("TRUNCATE TABLE defects");
        jdbcTemplate.execute("TRUNCATE TABLE employees");
        jdbcTemplate.execute("TRUNCATE TABLE procedures");
        jdbcTemplate.execute("TRUNCATE TABLE machines");
        jdbcTemplate.execute("TRUNCATE TABLE areas");
        jdbcTemplate.execute("TRUNCATE TABLE projects_machines");
        jdbcTemplate.execute("TRUNCATE TABLE users");
        jdbcTemplate.execute("TRUNCATE TABLE employee_daily_reports");

        // Re-enable foreign key checks
        jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 1");
    }

//    CREATE TABLE IF NOT EXISTS `projects_machines` (
//            `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
//  `name` VARCHAR(255) NOT NULL,
//  `procedure_id` BIGINT,
//    FOREIGN KEY (`procedure_id`) REFERENCES `procedures`(`id`)
//            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

    private void populateProjectMachines() {
        String sql = "INSERT INTO projects_machines (name, procedure_id) VALUES (?, ?)";

        // Assembly procedures (procedure_id = 1 and 2)
        jdbcTemplate.update(sql, "Assembly Station Alpha", 1);

        // Quality Control procedures (procedure_id = 3 and 4)
        jdbcTemplate.update(sql, "QC Visual Station", 3);
        // Packaging procedures (procedure_id = 5 and 6)
        jdbcTemplate.update(sql, "Packaging Line A", 5);
        jdbcTemplate.update(sql, "Labeling Station", 6);

        System.out.println("Project Machines populated");
    }

    private void populateUsers() {
        String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
        jdbcTemplate.update(
                sql,
                "root",
                passwordEncoder.encode("password"),
                "ROLE_ADMIN"
        );
        System.out.println("Users populated");
    }

    private void populateProjects() {
        String sql = "INSERT INTO projects_machines (name) VALUES (?)";
        jdbcTemplate.update(sql, "Project Alpha");
        jdbcTemplate.update(sql, "Project Beta");
        jdbcTemplate.update(sql, "Project Gamma");
        jdbcTemplate.update(sql, "Project Delta");
        jdbcTemplate.update(sql, "Default Project");

        System.out.println("Projects populated");
    }

    private void populateAreas() {
        String sql = "INSERT INTO areas (area_name) VALUES (?)";
        jdbcTemplate.update(sql, "Assembly");
        jdbcTemplate.update(sql, "Quality Control");
        jdbcTemplate.update(sql, "Packaging");
        jdbcTemplate.update(sql, "Machining");
        jdbcTemplate.update(sql, "Welding");
        System.out.println("Areas populated");
    }

    private void populateMachines() {
        String sql = "INSERT INTO machines (machine_name) VALUES (?)";
        jdbcTemplate.update(sql, "CNC-001");
        jdbcTemplate.update(sql, "Welder-A1");
        jdbcTemplate.update(sql, "Assembly-Line-1");
        jdbcTemplate.update(sql, "QC-Station-1");
        jdbcTemplate.update(sql, "Packaging-Unit-1");
        System.out.println("Machines populated");
    }

    private void populateProcedures() {
        String sql = "INSERT INTO procedures (area_id, procedure_name) VALUES (?, ?)";
        // Assembly procedures (area_id = 1)
        jdbcTemplate.update(sql, 1, "Component Assembly");
        jdbcTemplate.update(sql, 1, "Final Assembly");

        // Quality Control procedures (area_id = 2)
        jdbcTemplate.update(sql, 2, "Visual Inspection");
        jdbcTemplate.update(sql, 2, "Dimensional Check");

        // Packaging procedures (area_id = 3)
        jdbcTemplate.update(sql, 3, "Product Packaging");
        jdbcTemplate.update(sql, 3, "Labeling");

        // Machining procedures (area_id = 4)
        jdbcTemplate.update(sql, 4, "CNC Machining");
        jdbcTemplate.update(sql, 4, "Drilling");

        // Welding procedures (area_id = 5)
        jdbcTemplate.update(sql, 5, "Arc Welding");
        jdbcTemplate.update(sql, 5, "Spot Welding");
        System.out.println("Procedures populated");
    }

    private void populateEmployees() {
        String sql = "INSERT INTO employees (user_id, employee_name, active) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql, 1, "John Admin", true);
        jdbcTemplate.update(sql, 2, "Jane Supervisor", true);
        jdbcTemplate.update(sql, 3, "Bob Operator", true);
        jdbcTemplate.update(sql, 4, "Alice Worker", true);
        jdbcTemplate.update(sql, 5, "Mike Manager", true);
        System.out.println("Employees populated");
    }

    private void populateDefects() {
        String sql = "INSERT INTO defects (defect_name, defect_description) VALUES (?, ?)";
        jdbcTemplate.update(sql, "Misalignment", "Component not properly aligned");
        jdbcTemplate.update(sql, "Loose Connection", "Connection not tight enough");
        jdbcTemplate.update(sql, "Surface Defect", "Visible surface imperfection");
        jdbcTemplate.update(sql, "Dimension Error", "Measurement out of tolerance");
        jdbcTemplate.update(sql, "Packaging Damage", "Package is damaged");
        System.out.println("Defects populated");
    }

    private void populateQuotas() {
        String sql = "INSERT INTO quotas (procedure_id, quota_seconds) VALUES (?, ?)";
        jdbcTemplate.update(sql, 1, 300.500);  // Component Assembly: 5 minutes
        jdbcTemplate.update(sql, 2, 450.750);  // Final Assembly: 7.5 minutes
        jdbcTemplate.update(sql, 3, 120.250);  // Visual Inspection: 2 minutes
        jdbcTemplate.update(sql, 4, 180.000);  // Dimensional Check: 3 minutes
        jdbcTemplate.update(sql, 5, 90.500);   // Product Packaging: 1.5 minutes
        System.out.println("Quotas populated");
    }

    private void populateOps() {
        String sql = "INSERT INTO ops (user_id, op_number, route_sheet, product_reference, quantity, project_machine_id, priority, op_state) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql, 1, "1001", "RS-001", "PROD-A-001", 100, 1, "A", "IN_PROGRESS");
        jdbcTemplate.update(sql, 2, "1002", "RS-002", "PROD-B-002", 50, 2, "B", "PENDING");
        jdbcTemplate.update(sql, 3, "1003", "RS-003", "PROD-C-003", 75, 1, "A", "COMPLETED");
        jdbcTemplate.update(sql, 4, "1004", "RS-004", "PROD-D-004", 200, 3, "C", "IN_PROGRESS");
        jdbcTemplate.update(sql, 5, "1005", "RS-005", "PROD-E-005", 150, 4, "B", "PENDING");
        System.out.println("Ops populated");

    }

    private void populateNcs() {
        String sql = "INSERT INTO ncs (procedure_id, defect_id, employee_id, op_id, quantity) VALUES (?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql, 1, 1, 1, 1, 1);  // Misalignment in Component Assembly
        jdbcTemplate.update(sql, 3, 3, 2, 1, 1);  // Surface Defect in Visual Inspection
        jdbcTemplate.update(sql, 7, 4, 3, 2, 1);  // Dimension Error in CNC Machining
        System.out.println("NCs populated");
    }
}
