package com.roda.flowtool.controller;

import com.roda.flowtool.entities.*;
import com.roda.flowtool.repository.*;
import com.roda.flowtool.services.ExcelProcessingService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/excel")
public class ExcelController {

    @Autowired
    private ExcelProcessingService excelProcessingService;

    @Autowired
    private OpRepository opRepository;

    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private NcRepository ncRepository;

    @Autowired
    private AreaRepository areaRepository;

    @Autowired
    private DefectRepository defectRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private MachineRepository machineRepository;

    @Autowired
    private ProcedureRepository procedureRepository;

    @Autowired
    private ProjectMachineRepository projectMachineRepository;

    @Autowired
    private QuotaRepository quotaRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadExcelFile(@RequestParam("file") MultipartFile file) {
        try {
            ExcelProcessingService.ProcessingResult result = excelProcessingService.processExcelFile(file);
            if (result.hasErrors()) {
                return ResponseEntity.badRequest().body("Errors: " + String.join(", ", result.getErrors()));
            }
            return ResponseEntity.ok("Processed " + result.getProcessedRows() + " rows successfully.");
        } catch (Exception e) {
            log.error("Error processing Excel file", e);
            return ResponseEntity.status(400).body("An error occurred while processing the file.");
        }
    }

    @GetMapping("/export/ops-activities-ncs")
    public void exportOpsActivitiesNcs(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"ops_activities_ncs_backup.csv\"");

        try (PrintWriter writer = response.getWriter()) {
            writer.println("Type|ID|Data");

            List<Op> ops = opRepository.findAll();
            for (Op op : ops) {
                writer.println("OP|" + op.getId() + "|" + op.getOpNumber() + "|" + sanitizeCsv(op.getProductReference()) + "|" + op.getQuantity() + "|" + op.getOpState());
            }

            List<Activity> activities = activityRepository.findAll();
            for (Activity activity : activities) {
                writer.println("Activity|" + activity.getId() + "|" + activity.getActivityDate() + "|" + activity.getTime() + "|" + activity.getRealQuantity());
            }

            List<Nc> ncs = ncRepository.findAll();
            for (Nc nc : ncs) {
                writer.println("NC|" + nc.getId() + "|" + nc.getNcQuantity() + "|" + sanitizeCsv(nc.getProductReference()));
            }
        }
    }

    @GetMapping("/export/other-entities")
    public void exportOtherEntities(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"other_entities_backup.csv\"");

        try (PrintWriter writer = response.getWriter()) {
            writer.println("Type|ID|Data");

            List<Area> areas = areaRepository.findAll();
            for (Area area : areas) {
                writer.println("Area|" + area.getId() + "|" + sanitizeCsv(area.getAreaName()));
            }

            List<Defect> defects = defectRepository.findAll();
            for (Defect defect : defects) {
                writer.println("Defect|" + defect.getId() + "|" + sanitizeCsv(defect.getDefectName()) + "|" + sanitizeCsv(defect.getDefectDescription()));
            }

            List<Employee> employees = employeeRepository.findAll();
            for (Employee employee : employees) {
                writer.println("Employee|" + employee.getId() + "|" + sanitizeCsv(employee.getEmployeeName()));
            }

            List<Machine> machines = machineRepository.findAll();
            for (Machine machine : machines) {
                writer.println("Machine|" + machine.getId() + "|" + sanitizeCsv(machine.getMachineName()));
            }

            List<Procedure> procedures = procedureRepository.findAll();
            for (Procedure procedure : procedures) {
                writer.println("Procedure|" + procedure.getId() + "|" + sanitizeCsv(procedure.getProcedureName()));
            }

            List<ProjectMachine> projectMachines = projectMachineRepository.findAll();
            for (ProjectMachine pm : projectMachines) {
                writer.println("ProjectMachine|" + pm.getId() + "|" + sanitizeCsv(pm.getName()));
            }

            List<Quota> quotas = quotaRepository.findAll();
            for (Quota quota : quotas) {
                writer.println("Quota|" + quota.getId() + "|" + quota.getSecondsPerUnit());
            }

            List<User> users = userRepository.findAll();
            for (User user : users) {
                writer.println("User|" + user.getId() + "|" + sanitizeCsv(user.getUsername()));
            }
        }
    }

    private String sanitizeCsv(String value) {
        if (value == null) return "";
        String s = value.replace("\"", "\"\"");
        if (!s.isEmpty() && "=+-@\t\r".indexOf(s.charAt(0)) >= 0) {
            s = "'" + s;
        }
        return "\"" + s + "\"";
    }
}
