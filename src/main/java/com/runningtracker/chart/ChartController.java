package com.runningtracker.chart;

import com.runningtracker.chart.dto.MonthComparisonResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Serves the Month Comparison Chart data (REQ-F-13); drawing the bars is a frontend concern and is
 * not part of this API.
 *
 * <p>{@code GET /api/month-comparison} always answers with twelve Month points for the
 * authenticated account, oldest first and ending with the current Month.
 */
@RestController
@RequestMapping("/api/month-comparison")
public class ChartController {

    private final MonthComparisonService monthComparisonService;

    /**
     * @param monthComparisonService service that assembles the twelve Month points
     */
    public ChartController(MonthComparisonService monthComparisonService) {
        this.monthComparisonService = monthComparisonService;
    }

    /**
     * Returns the twelve Month totals of the authenticated account.
     *
     * <p>The list is independent of the account's data: Months without Trainings are present with a
     * total of {@code 0}.
     *
     * <pre>{@code
     * GET /api/month-comparison
     * 200 {"months": [{"month": "2025-12", "totalDistanceKm": 0.0}, ...]}
     * }</pre>
     *
     * @param authentication the authenticated principal supplied by Spring Security
     * @return exactly twelve points, oldest first, ending with the current Month
     */
    @GetMapping
    public MonthComparisonResponse comparison(Authentication authentication) {
        return monthComparisonService.comparison(authentication.getName());
    }
}
