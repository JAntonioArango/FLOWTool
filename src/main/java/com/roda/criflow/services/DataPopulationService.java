package com.roda.criflow.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class DataPopulationService {

    private final PasswordEncoder passwordEncoder;

    @Value("${ADMIN_USERNAME:}")
    private String adminUsername;

    @Value("${ADMIN_PASSWORD:}")
    private String adminPassword;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public DataPopulationService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void populateDatabase() {
        System.out.println("Starting database population...");

        populateUsers();
//        populateProcedures();
//        populateProjectMachines();
        populateAreas();
//        populateMachines();
        populateEmployees();
//        populateDefects();
//        populateQuotas();
//        populateOps();
//        populateNcs();

        System.out.println("Database population completed!");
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
        jdbcTemplate.update(sql, "Assembly Line 1", 1);

        // Quality Control procedures (procedure_id = 3 and 4)
        jdbcTemplate.update(sql, "QC Visual Station", 3);
        // Packaging procedures (procedure_id = 5 and 6)
        jdbcTemplate.update(sql, "Packaging Line A", 5);

        System.out.println("Project Machines populated");
    }

    private void populateUsers() {
        if (adminUsername.isEmpty() || adminPassword.isEmpty()) {
            System.out.println("ADMIN_USERNAME or ADMIN_PASSWORD not set; skipping admin seeding.");
            return;
        }
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE username = ?", Integer.class, adminUsername);
        if (count != null && count > 0) {
            System.out.println("Admin user already exists, skipping seeding.");
            return;
        }
        String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql, adminUsername, passwordEncoder.encode(adminPassword), "ROLE_ADMIN");
        System.out.println("Admin user created.");
    }

    private void populateAreas() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM areas", Integer.class);
        if (count != null && count > 0) {
            System.out.println("Areas already populated, skipping.");
            return;
        }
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
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM employees", Integer.class);
        if (count != null && count > 0) {
            System.out.println("Employees already populated, skipping.");
            return;
        }
        String sql = "INSERT INTO employees (employee_name, active) VALUES (?, ?)";
        jdbcTemplate.update(sql, "John Admin", true);
        jdbcTemplate.update(sql, "Jane Supervisor", true);
        jdbcTemplate.update(sql, "Bob Operator", true);
        jdbcTemplate.update(sql, "Alice Worker", true);
        jdbcTemplate.update(sql, "Mike Manager", true);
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
        String sql = "INSERT INTO quotas (procedure_id, project_machine_id, seconds_per_unit, created_at, updated_at) VALUES (?, ?, ?, NOW(), NOW())";
        jdbcTemplate.update(sql, 1, 1, 300.500);  // Component Assembly: 5 minutes
        jdbcTemplate.update(sql, 2, 1, 450.750);  // Final Assembly: 7.5 minutes
        jdbcTemplate.update(sql, 3, 2, 120.250);  // Visual Inspection: 2 minutes
        jdbcTemplate.update(sql, 4, 2, 180.000);  // Dimensional Check: 3 minutes
        jdbcTemplate.update(sql, 5, 3, 90.500);   // Product Packaging: 1.5 minutes
        System.out.println("Quotas populated");
    }

    private void populateOps() {
        String sql = "INSERT INTO ops (op_number, route_sheet, product_reference, quantity, project_machine_id, priority, op_state, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
        jdbcTemplate.update(sql, 50001, "RS-001", "PROD-A-001", 100, 1, "A", "IN_PROGRESS");
        jdbcTemplate.update(sql, 50002, "RS-002", "PROD-B-002", 50, 2, "B", "PENDING");
        jdbcTemplate.update(sql, 50003, "RS-003", "PROD-C-003", 75, 1, "A", "COMPLETED");
        jdbcTemplate.update(sql, 50004, "RS-004", "PROD-D-004", 200, 3, "C", "IN_PROGRESS");
        jdbcTemplate.update(sql, 50005, "RS-005", "PROD-E-005", 150, 4, "B", "PENDING");
        System.out.println("Ops populated");

    }

    private void populateNcs() {
        String sql = "INSERT INTO ncs (procedure_id, defect_id, employee_id, op_id, quantity, nc_quantity, product_reference, project_machine_id, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
        jdbcTemplate.update(sql, 1, 1, 1, 1, 1, 1, "PROD-A-001", 1);  // Misalignment in Component Assembly
        jdbcTemplate.update(sql, 3, 3, 2, 1, 1, 1, "PROD-B-002", 2);  // Surface Defect in Visual Inspection
        jdbcTemplate.update(sql, 7, 4, 3, 2, 1, 1, "PROD-C-003", 1);  // Dimension Error in CNC Machining
        System.out.println("NCs populated");
    }
}
