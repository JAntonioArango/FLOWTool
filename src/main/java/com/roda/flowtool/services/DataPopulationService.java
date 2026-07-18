package com.roda.flowtool.services;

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
        populateAreas();
        populateMachines();
        populateProcedures();
        populateProjectMachines();
        populateEmployees();
        populateDefects();
        populateQuotas();
        populateOps();
        populateNcs();

        System.out.println("Database population completed!");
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
        System.out.println("Areas populated");
    }

    private void populateMachines() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM machines", Integer.class);
        if (count != null && count > 0) {
            System.out.println("Machines already populated, skipping.");
            return;
        }
        String sql = "INSERT INTO machines (machine_name) VALUES (?)";
        jdbcTemplate.update(sql, "CNC-001");
        jdbcTemplate.update(sql, "Welder-A1");
        jdbcTemplate.update(sql, "Assembly-Line-1");
        System.out.println("Machines populated");
    }

    private void populateProcedures() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM procedures", Integer.class);
        if (count != null && count > 0) {
            System.out.println("Procedures already populated, skipping.");
            return;
        }
        String sql = "INSERT INTO procedures (area_id, procedure_name, productive) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql, 1, "Component Assembly", true);
        jdbcTemplate.update(sql, 2, "Visual Inspection", true);
        jdbcTemplate.update(sql, 3, "Product Packaging", true);
        System.out.println("Procedures populated");
    }

    private void populateProjectMachines() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM projects_machines", Integer.class);
        if (count != null && count > 0) {
            System.out.println("Project Machines already populated, skipping.");
            return;
        }
        String sql = "INSERT INTO projects_machines (name, procedure_id) VALUES (?, ?)";
        jdbcTemplate.update(sql, "Assembly Line 1", 1);
        jdbcTemplate.update(sql, "QC Visual Station", 2);
        jdbcTemplate.update(sql, "Packaging Line A", 3);
        System.out.println("Project Machines populated");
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
        System.out.println("Employees populated");
    }

    private void populateDefects() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM defects", Integer.class);
        if (count != null && count > 0) {
            System.out.println("Defects already populated, skipping.");
            return;
        }
        String sql = "INSERT INTO defects (defect_name, defect_description) VALUES (?, ?)";
        jdbcTemplate.update(sql, "Misalignment", "Component not properly aligned");
        jdbcTemplate.update(sql, "Loose Connection", "Connection not tight enough");
        jdbcTemplate.update(sql, "Surface Defect", "Visible surface imperfection");
        System.out.println("Defects populated");
    }

    private void populateQuotas() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM quotas", Integer.class);
        if (count != null && count > 0) {
            System.out.println("Quotas already populated, skipping.");
            return;
        }
        String sql = "INSERT INTO quotas (procedure_id, project_machine_id, seconds_per_unit, created_at, updated_at) VALUES (?, ?, ?, NOW(), NOW())";
        jdbcTemplate.update(sql, 1, 1, 300.5);
        jdbcTemplate.update(sql, 2, 2, 120.25);
        jdbcTemplate.update(sql, 3, 3, 90.5);
        System.out.println("Quotas populated");
    }

    private void populateOps() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM ops", Integer.class);
        if (count != null && count > 0) {
            System.out.println("Ops already populated, skipping.");
            return;
        }
        String sql = "INSERT INTO ops (op_number, route_sheet, product_reference, quantity, project_machine_id, priority, op_state, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
        jdbcTemplate.update(sql, 50001, "RS-001", "PROD-A-001", 100, 1, "A", "IN_PROGRESS");
        jdbcTemplate.update(sql, 50002, "RS-002", "PROD-B-002", 50, 2, "B", "PENDING");
        jdbcTemplate.update(sql, 50003, "RS-003", "PROD-C-003", 75, 3, "A", "COMPLETED");
        System.out.println("Ops populated");
    }

    private void populateNcs() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM ncs", Integer.class);
        if (count != null && count > 0) {
            System.out.println("NCs already populated, skipping.");
            return;
        }
        String sql = "INSERT INTO ncs (procedure_id, defect_id, employee_id, op_id, quantity, nc_quantity, product_reference, project_machine_id, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
        jdbcTemplate.update(sql, 1, 1, 1, 1, 10L, 1L, "PROD-A-001", 1);
        jdbcTemplate.update(sql, 2, 2, 2, 2, 5L, 1L, "PROD-B-002", 2);
        jdbcTemplate.update(sql, 3, 3, 3, 3, 8L, 2L, "PROD-C-003", 3);
        System.out.println("NCs populated");
    }
}
