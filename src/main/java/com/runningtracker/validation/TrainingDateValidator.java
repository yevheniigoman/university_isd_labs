package com.runningtracker.validation;

import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

/**
 * Validates a Training's Date (REQ-F-5).
 *
 * <p>The Date is a calendar date with no time and no timezone. It is rejected only when it is later
 * than the server's current date plus one day; no earliest date is imposed. The tolerance absorbs
 * clients whose local date is ahead of the server's. The {@link Clock} is injected so the boundary
 * can be tested deterministically.
 */
@Component
public class TrainingDateValidator {

    private final Clock clock;

    /**
     * @param clock source of the server's current date, used to compute the ceiling
     */
    public TrainingDateValidator(Clock clock) {
        this.clock = clock;
    }

    /**
     * Checks that the Date is present and not beyond tomorrow.
     *
     * <p>No earliest date is imposed, so a back-dated Training is accepted.
     *
     * <pre>{@code
     * validator.validate(LocalDate.of(2026, 11, 30)); // accepted
     * validator.validate(LocalDate.now().plusDays(2)); // rejected
     * }</pre>
     *
     * @param date the submitted calendar date; may be {@code null}
     * @return the validated Date, unchanged
     * @throws TrainingValidationException if the Date is missing or later than the server's date
     *     plus one day
     */
    public LocalDate validate(LocalDate date) {
        if (date == null) {
            throw new TrainingValidationException("Date is required.");
        }

        LocalDate ceiling = LocalDate.now(clock).plusDays(1);
        if (date.isAfter(ceiling)) {
            throw new TrainingValidationException("Date must not be later than tomorrow.");
        }

        return date;
    }
}
