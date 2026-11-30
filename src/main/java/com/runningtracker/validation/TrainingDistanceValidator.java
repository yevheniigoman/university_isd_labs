package com.runningtracker.validation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

/**
 * Validates a Training's Distance and normalises it to whole metres (REQ-F-6).
 *
 * <p>Accepted input is {@code [0.01, 100]} km. The range is checked against the submitted value,
 * then any precision beyond two decimal places is truncated toward zero: {@code 5} becomes {@code
 * 5000} m, {@code 5.2} becomes {@code 5200} m, and {@code 5.239} becomes {@code 5230} m. Because
 * two decimal places of a kilometre are exact multiples of 10 m, the accepted value is stored
 * losslessly; truncation never increases the distance.
 */
@Component
public class TrainingDistanceValidator {

    private static final BigDecimal MINIMUM_KM = new BigDecimal("0.01");
    private static final BigDecimal MAXIMUM_KM = new BigDecimal("100");

    /**
     * Checks the Distance range and converts the accepted value to whole metres.
     *
     * <p>The range is compared against the submitted value before truncation, so {@code 100.009} is
     * rejected rather than truncated into the accepted range. Truncation is toward zero and can
     * only shorten the Distance.
     *
     * <pre>{@code
     * validator.validateAndNormalise(new BigDecimal("5.239")); // 5230
     * }</pre>
     *
     * @param distanceKm the submitted Distance in kilometres; may be {@code null}
     * @return the Distance in whole metres
     * @throws TrainingValidationException if the Distance is missing or outside {@code [0.01, 100]}
     *     km
     */
    public int validateAndNormalise(BigDecimal distanceKm) {
        if (distanceKm == null) {
            throw new TrainingValidationException("Distance is required.");
        }

        if (distanceKm.compareTo(MINIMUM_KM) < 0 || distanceKm.compareTo(MAXIMUM_KM) > 0) {
            throw new TrainingValidationException("Distance must be between 0.01 and 100 km.");
        }

        BigDecimal normalisedKm = distanceKm.setScale(2, RoundingMode.DOWN);
        return normalisedKm.movePointRight(3).intValueExact();
    }
}
