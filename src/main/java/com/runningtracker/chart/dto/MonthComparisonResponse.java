package com.runningtracker.chart.dto;

import java.util.List;

/**
 * The payload of {@code GET /api/month-comparison}: exactly twelve Month totals, oldest first
 * (REQ-F-13).
 *
 * @param months twelve points, the last one being the current Month
 */
public record MonthComparisonResponse(List<MonthComparisonPoint> months) {}
