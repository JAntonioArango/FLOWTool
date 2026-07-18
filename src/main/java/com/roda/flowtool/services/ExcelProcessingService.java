package com.roda.flowtool.services;

import com.roda.flowtool.entities.Op;
import com.roda.flowtool.entities.ProjectMachine;
import com.roda.flowtool.repository.ProjectMachineRepository;
import com.roda.flowtool.types.OpPriority;
import com.roda.flowtool.types.OpState;
import com.roda.flowtool.repository.OpRepository;
import jakarta.transaction.Transactional;
import org.apache.poi.ss.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.web.servlet.View;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Service
@Transactional
public class ExcelProcessingService {

    private static final Logger logger = LoggerFactory.getLogger(ExcelProcessingService.class);

    @Autowired
    private OpRepository opRepository;

    @Autowired
    private ProjectMachineRepository projectMachineRepository;

    @Value("${app.upload.max-rows:10000}")
    private int maxRows;
    @Autowired
    private View error;

    public ProcessingResult processExcelFile(MultipartFile file) throws IOException {
        logger.info("Processing file: {}", file.getOriginalFilename());

        validateFile(file);

        String batchId = UUID.randomUUID().toString();
        List<Op> opList = new ArrayList<>();

        try (Workbook workbook = createWorkbook(file)) {
            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);

            // Find column indices for required fields
            int opNumberIndex = -1;
            int routeSheetIndex = -1;
            int productReferenceIndex = -1;
            int opQuantityIndex = -1;
            int projectMachineIndex = -1;
            int priorityIndex = -1;
            int stateIndex = -1;

            for (int i = 0; i < headerRow.getLastCellNum(); i++) {
                Cell cell = headerRow.getCell(i);
                if (cell != null) {
                    String header = cell.getStringCellValue().trim();
                    if (header.equalsIgnoreCase("opNumber")) opNumberIndex = i;
                    else if (header.equalsIgnoreCase("routeSheet")) routeSheetIndex = i;
                    else if (header.equalsIgnoreCase("productReference")) productReferenceIndex = i;
                    else if (header.equalsIgnoreCase("opQuantity")) opQuantityIndex = i;
                    else if (header.equalsIgnoreCase("project/machine")) projectMachineIndex = i;
                    else if (header.equalsIgnoreCase("priority")) priorityIndex = i;
                    else if (header.equalsIgnoreCase("State")) stateIndex = i;
                }
            }

            if (opNumberIndex == -1 || routeSheetIndex == -1 || productReferenceIndex == -1 || opQuantityIndex == -1 || projectMachineIndex == -1 || priorityIndex == -1 || stateIndex == -1) {
                throw new IllegalArgumentException("Missing required columns in Excel file. Required columns: opNumber, routeSheet, productReference, opQuantity, project/machine, priority, State");
            }

            int rowCount = 0;
            int processedRows = 0;
            List<String> errors = new ArrayList<>();

            for (Row row : sheet) {
                rowCount++;

                if (rowCount == 1) {
                    logger.info("Skipping header row");
                    continue;
                }

                if (processedRows >= maxRows) {
                    logger.info("Reached maximum row limit of {}", maxRows);
                    break;
                }

                try {
                    Op op = processRow(row, batchId, opNumberIndex, routeSheetIndex, productReferenceIndex, opQuantityIndex, projectMachineIndex, priorityIndex, stateIndex);
                    if (op != null) {
                        opList.add(op);
                        processedRows++;
                    }
                } catch (Exception e) {
                    logger.error("Error processing row {}: {}", rowCount, e.getMessage());
                    errors.add("Row " + rowCount + ": " + e.getMessage());
                }
            }

            // Only save if there are no errors
            if (errors.isEmpty() && !opList.isEmpty()) {
                opRepository.saveAll(opList);
                logger.info("Saved {} ops", opList.size());
            } else if (!errors.isEmpty()) {
                logger.warn("File processing failed with {} errors. No data saved.", errors.size());
            }

            return new ProcessingResult(batchId, processedRows, errors);
        } catch (Exception e) {
            logger.error("Error processing file: {}", e.getMessage());
            throw new RuntimeException("Error processing file: " + e.getMessage(), e);
        }
    }


    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        String filename = file.getOriginalFilename();

        if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"))) {
            throw new IllegalArgumentException("Only Excel files (.xlsx, .xls) are allowed");
        }

        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IllegalArgumentException("File size exceeds the maximum allowed size of 10MB");
        }
    }

    private Workbook createWorkbook(MultipartFile file) throws IOException {
        String filename = file.getOriginalFilename();

        if (filename != null && filename.endsWith(".xlsx")) {
            return new XSSFWorkbook(file.getInputStream());
        } else {
            return new HSSFWorkbook(file.getInputStream());
        }
    }

    private Op processRow(Row row, String batchId, int opNumberIndex, int routeSheetIndex, int productReferenceIndex, int opQuantityIndex, int projectMachineIndex, int priorityIndex, int stateIndex) {
        try {
            Cell opNumberCell = row.getCell(opNumberIndex);
            Cell routeSheetCell = row.getCell(routeSheetIndex);
            Cell productReferenceCell = row.getCell(productReferenceIndex);
            Cell opQuantityCell = row.getCell(opQuantityIndex);
            Cell projectMachineCell = row.getCell(projectMachineIndex);
            Cell priorityCell = row.getCell(priorityIndex);
            Cell stateCell = row.getCell(stateIndex);

            Long opNumber = getCellValueAsLong(opNumberCell);
            String routeSheet = getCellValueAsString(routeSheetCell);
            String productReference = getCellValueAsString(productReferenceCell);
            Integer opQuantity = getCellValueAsInt(opQuantityCell);
            String projectMachineName = getCellValueAsString(projectMachineCell);
            OpPriority priority = OpPriority.valueOf(getCellValueAsString(priorityCell).toUpperCase());
            OpState state = OpState.valueOf(getCellValueAsString(stateCell).toUpperCase());

            if (isRowEmpty(opNumber, routeSheet, productReference, opQuantity, projectMachineName, priority, state)) {
                logger.warn("Skipping empty row");
                return null;
            }

            // Validate fields
            if (opNumber == null || opNumber == 0) {
                throw new IllegalArgumentException("Op Number cannot be empty or 0");
            }
            if (routeSheet == null || routeSheet.isEmpty() || routeSheet.equals("N/A")) {
                throw new IllegalArgumentException("Route Sheet cannot be empty");
            }
            if (productReference == null || productReference.isEmpty() || productReference.equals("N/A")) {
                throw new IllegalArgumentException("Product Reference cannot be empty");
            }
            if (opQuantity == null || opQuantity == 0) {
                throw new IllegalArgumentException("Op Quantity cannot be empty or 0");
            }
            if (projectMachineName == null || projectMachineName.isEmpty() || projectMachineName.equals("N/A")) {
                throw new IllegalArgumentException("Project/Machine cannot be empty");
            }

            Optional<ProjectMachine> existingProjectMachine = Optional.ofNullable(projectMachineRepository.findByName(projectMachineName));
            ProjectMachine projectMachine = existingProjectMachine.orElseGet(() -> {
                ProjectMachine newProjectMachine = new ProjectMachine();
                newProjectMachine.setName(projectMachineName);
                return projectMachineRepository.save(newProjectMachine);
            });

            return new Op(opNumber, routeSheet, productReference, opQuantity, projectMachine, priority, state);
        } catch (Exception e) {
            logger.error("Error processing row {}: {}", row.getRowNum() + 1, e.getMessage());
            throw e;
        }
    }


    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "N/A";

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim().isEmpty() ? "N/A" : cell.getStringCellValue();
            case NUMERIC:
                return String.valueOf((int) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return "N/A";
            default:
                return "N/A";
        }
    }

    private Long getCellValueAsLong(Cell cell) {
        if (cell == null) return 0L;

        switch (cell.getCellType()) {
            case NUMERIC:
                return (long) cell.getNumericCellValue();
            case STRING:
                try {
                    return Long.parseLong(cell.getStringCellValue());
                } catch (NumberFormatException e) {
                    return 0L;
                }
            default:
                return 0L;
        }
    }

    private Integer getCellValueAsInt(Cell cell) {
        if (cell == null) return 0;

        switch (cell.getCellType()) {
            case NUMERIC:
                return (int) cell.getNumericCellValue();
            case STRING:
                try {
                    return Integer.parseInt(cell.getStringCellValue());
                } catch (NumberFormatException e) {
                    return 0;
                }
            default:
                return 0;
        }
    }

    private boolean isRowEmpty(Long opNumber, String routeSheet, String productReference, Integer opQuantity, String projectMachine, OpPriority priority, OpState state) {
        return (opNumber == null || opNumber == 0)
                && (routeSheet == null || routeSheet.isEmpty() || routeSheet.equals("N/A"))
                && (productReference == null || productReference.isEmpty() || productReference.equals("N/A"))
                && (opQuantity == null || opQuantity == 0)
                && (projectMachine == null || projectMachine.isEmpty() || projectMachine.equals("N/A"))
                && priority == null
                && state == null;
    }

    public static class ProcessingResult {
        private final String batchId;
        private final int processedRows;
        private final List<String> errors;

        public ProcessingResult(String batchId, int processedRows, List<String> errors) {
            this.batchId = batchId;
            this.processedRows = processedRows;
            this.errors = errors;
        }

        public String getBatchId() {
            return batchId;
        }

        public int getProcessedRows() {
            return processedRows;
        }

        public List<String> getErrors() {
            return errors;
        }

        public boolean hasErrors() {
            return !errors.isEmpty();
        }
    }

}
