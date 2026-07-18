package com.roda.flowtool.dto;

import com.roda.flowtool.entities.Activity;
import com.roda.flowtool.entities.DailyReport;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class DailyReportWrapper {
    private DailyReport dailyReport;
    private List<Activity> activities = new ArrayList<>();
}
