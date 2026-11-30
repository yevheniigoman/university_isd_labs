package com.runningtracker.chart.dto;

import java.math.BigDecimal;

/**
 * One bar of the Month Comparison Chart: a Month and that Month's total distance alone (REQ-F-13).
 *
 * <p>The total is never cumulative and no target value is present, so a goal line cannot be drawn
 * from this payload.
 *
 * @param month the Month as {@code YYYY-MM}
 * @param totalDistanceKm the Month's own total distance in kilometres, with two decimal places
 */
public record MonthComparisonPoint(String month, BigDecimal totalDistanceKm) {}
