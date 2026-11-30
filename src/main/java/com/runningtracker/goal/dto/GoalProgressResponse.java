package com.runningtracker.goal.dto;

import java.math.BigDecimal;

/**
 * A Monthly Goal together with its derived progress (REQ-F-15).
 *
 * <p>Distances are presented in kilometres with two decimal places and Percent complete with one
 * decimal place. Completed distance is the Goal Month's Month total distance, so it follows the
 * current Trainings without any correction step.
 *
 * @param month the Goal Month as {@code YYYY-MM}
 * @param targetDistanceKm the Target distance in kilometres, with two decimal places
 * @param completedDistanceKm the Goal Month's total distance in kilometres, with two decimal places
 * @param remainingDistanceKm the distance still needed to reach the Target, never negative
 * @param percentComplete how much of the Target is completed, with one decimal place and not capped
 *     at {@code 100.0}
 */
public record GoalProgressResponse(
        String month,
        BigDecimal targetDistanceKm,
        BigDecimal completedDistanceKm,
        BigDecimal remainingDistanceKm,
        BigDecimal percentComplete) {}
