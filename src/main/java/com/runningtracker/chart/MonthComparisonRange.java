package com.runningtracker.chart;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Defines the twelve-Month window reported by the Month Comparison Chart (REQ-F-13).
 *
 * <p>The range is always twelve Months, beginning with the Month eleven Months before the current
 * Month and ending with the current Month. It is derived only from the calendar, never from the
 * user's Trainings, so it is identical for an empty history and a history spanning several years.
 */
public final class MonthComparisonRange {

    /** The number of Months in every range: the current Month and the eleven before it. */
    public static final int LENGTH = 12;

    private MonthComparisonRange() {}

    /**
     * Builds the twelve Months ending with the supplied Month.
     *
     * <pre>{@code
     * MonthComparisonRange.endingAt(YearMonth.of(2026, 11));
     * // [2025-12, 2026-01, ..., 2026-11]
     * }</pre>
     *
     * @param currentMonth the last Month of the range; must not be {@code null}
     * @return an immutable list of twelve Months, oldest first, ending with {@code currentMonth}
     * @throws NullPointerException if {@code currentMonth} is {@code null}
     */
    public static List<YearMonth> endingAt(YearMonth currentMonth) {
        Objects.requireNonNull(currentMonth, "currentMonth");

        List<YearMonth> months = new ArrayList<>(LENGTH);
        for (int offset = LENGTH - 1; offset >= 0; offset--) {
            months.add(currentMonth.minusMonths(offset));
        }
        return List.copyOf(months);
    }
}
