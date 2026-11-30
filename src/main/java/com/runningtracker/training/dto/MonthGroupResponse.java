package com.runningtracker.training.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * One Month of Training history, headed by that Month's total distance (REQ-F-8, REQ-F-12).
 *
 * @param month the Month as {@code YYYY-MM}
 * @param totalDistanceKm the sum of that Month's Trainings in kilometres, with two decimal places
 * @param trainings the Month's Trainings, newest date first
 */
public record MonthGroupResponse(
        String month, BigDecimal totalDistanceKm, List<TrainingResponse> trainings) {}
