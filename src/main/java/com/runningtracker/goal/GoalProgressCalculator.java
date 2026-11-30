package com.runningtracker.goal;

import com.runningtracker.goal.dto.GoalProgressResponse;
import com.runningtracker.history.MonthTotalAggregator;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.Objects;
import org.springframework.stereotype.Component;

/**
 * Derives a Monthly Goal's progress from its Target distance and the Goal Month's Completed
 * distance (REQ-F-15).
 *
 * <p>Remaining distance is floored at zero, so an overshoot never reports a negative remainder.
 * Percent complete is rounded half-up to one decimal place and is deliberately uncapped: exceeding
 * the target yields a value above {@code 100.0}. Nothing here is stored; callers supply the current
 * Completed distance on every call.
 */
@Component
public class GoalProgressCalculator {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final MonthTotalAggregator aggregator;

    public GoalProgressCalculator(MonthTotalAggregator aggregator) {
        this.aggregator = aggregator;
    }

    /**
     * Derives the progress of one goal from its Target and the Goal Month's Completed distance.
     *
     * <p>Completed and Target are converted to kilometres, Remaining is floored at zero, and
     * Percent complete is the Completed-to-Target ratio rounded half-up to one decimal place. The
     * percentage is not capped, so an overshoot reports more than {@code 100.0}.
     *
     * <pre>{@code
     * calculator.progress(YearMonth.of(2026, 11), 50_000, 12_500);
     * // target 50.0 km, completed 12.5 km, remaining 37.5 km, 25.0 percent
     * }</pre>
     *
     * @param month the Goal Month
     * @param targetMetres the Target distance in whole metres
     * @param completedMetres the Goal Month's total distance in whole metres
     * @return the goal and its derived progress
     * @throws NullPointerException if {@code month} is {@code null}
     * @throws ArithmeticException if {@code targetMetres} is zero, because the percentage divides
     *     by the Target
     */
    public GoalProgressResponse progress(YearMonth month, int targetMetres, long completedMetres) {
        Objects.requireNonNull(month, "month");

        BigDecimal targetKm = aggregator.toKilometres(targetMetres);
        BigDecimal completedKm = aggregator.toKilometres(completedMetres);
        BigDecimal remainingKm =
                aggregator.toKilometres(Math.max(0L, targetMetres - (long) completedMetres));
        BigDecimal percentComplete =
                completedKm.multiply(HUNDRED).divide(targetKm, 1, RoundingMode.HALF_UP);

        return new GoalProgressResponse(
                month.toString(), targetKm, completedKm, remainingKm, percentComplete);
    }
}
