package com.roda.criflow.dto;

import lombok.Data;

@Data
public class ProjectMachineDto {
    private Long id;
    private String name;
    private Long procedureId;
    private String procedureName;
}