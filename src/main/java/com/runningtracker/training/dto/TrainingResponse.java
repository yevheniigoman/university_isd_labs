package com.runningtracker.training.dto;

import com.runningtracker.domain.Training;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * A recorded Training as exposed by the API (REQ-F-4, REQ-F-9).
 *
 * <p>Distance is stored as whole metres but presented in kilometres with two decimal places,
 * matching the {@code Training} schema in {@code docs/openapi.yml}.
 *
 * @param id the Training's database identity
 * @param date the calendar date of the run
 * @param distanceKm the Distance in kilometres, with two decimal places
 * @param durationSeconds the Duration in whole seconds
 */
public record TrainingResponse(
        Long id, LocalDate date, BigDecimal distanceKm, int durationSeconds) {

    /**
     * Converts a stored Training to its API representation.
     *
     * <p>Whole metres become kilometres by scaling by three decimal places and then reducing to
     * two.
     *
     * @param training the stored entity to convert
     * @return the Training as exposed by the API
     * @throws ArithmeticException if the stored distance is not a whole number of 10 metres, which
     *     the Distance validator prevents
     */
    public static TrainingResponse from(Training training) {
        BigDecimal distanceKm =
                BigDecimal.valueOf(training.getDistanceMetres(), 3)
                        .setScale(2, RoundingMode.UNNECESSARY);
        return new TrainingResponse(
                training.getId(), training.getDate(), distanceKm, training.getDurationSeconds());
    }
}
