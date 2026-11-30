package com.runningtracker.chart;

import com.runningtracker.chart.dto.MonthComparisonPoint;
import com.runningtracker.chart.dto.MonthComparisonResponse;
import com.runningtracker.domain.Training;
import com.runningtracker.history.MonthTotalAggregator;
import com.runningtracker.repository.TrainingRepository;
import java.time.Clock;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Produces the Month Comparison Chart data (REQ-F-13).
 *
 * <p>The twelve-Month range comes from {@link MonthComparisonRange}, not from the user's data. Each
 * point is that Month's total alone, computed from the account's current Trainings; a Month without
 * Trainings is present with a total of zero rather than omitted. Nothing is cumulative and no
 * target is added, so neither a running total nor a goal line can be derived from the response.
 */
@Service
public class MonthComparisonService {

    private final TrainingRepository trainings;
    private final MonthTotalAggregator aggregator;
    private final Clock clock;

    /**
     * @param trainings repository used to read the account's Trainings
     * @param aggregator component that sums distances by Month and converts metres to kilometres
     * @param clock source of the current Month that ends the range
     */
    public MonthComparisonService(
            TrainingRepository trainings, MonthTotalAggregator aggregator, Clock clock) {
        this.trainings = trainings;
        this.aggregator = aggregator;
        this.clock = clock;
    }

    /**
     * Builds the twelve Month points for one account.
     *
     * <p>Every point is that Month's own total, taken from the account's current Trainings; a Month
     * without Trainings reports {@code 0}. The range itself is fixed by the calendar, so it does
     * not depend on how much history the account has.
     *
     * <pre>{@code
     * MonthComparisonResponse chart = service.comparison("runner@example.com");
     * chart.months().get(11).totalDistanceKm(); // the current Month's total
     * }</pre>
     *
     * @param ownerEmail the email of the account whose Trainings are summed
     * @return twelve points ordered oldest first, the last being the current Month
     */
    @Transactional(readOnly = true)
    public MonthComparisonResponse comparison(String ownerEmail) {
        List<Training> owned = trainings.findAllByOwnerEmail(ownerEmail);
        Map<YearMonth, Long> totalsByMonth = aggregator.totalMetresByMonth(owned);

        List<MonthComparisonPoint> months =
                MonthComparisonRange.endingAt(YearMonth.now(clock)).stream()
                        .map(month ->
                                new MonthComparisonPoint(
                                        month.toString(),
                                        aggregator.toKilometres(
                                                totalsByMonth.getOrDefault(month, 0L))))
                        .toList();

        return new MonthComparisonResponse(months);
    }
}
