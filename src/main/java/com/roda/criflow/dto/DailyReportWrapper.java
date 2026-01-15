package com.roda.criflow.dto;

import com.roda.criflow.entities.Activity;
import com.roda.criflow.entities.DailyReport;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class DailyReportWrapper {
    private DailyReport dailyReport;
    private List<Activity> activities = new ArrayList<>();
}
