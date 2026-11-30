package com.runningtracker.goal;

import com.runningtracker.goal.dto.GoalListResponse;
import com.runningtracker.goal.dto.GoalProgressResponse;
import com.runningtracker.goal.dto.GoalRequest;
import com.runningtracker.validation.GoalValidationException;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Monthly Goal endpoints (REQ-F-15): set or replace, read, delete, and list.
 *
 * <p>Goals are deliberately absent from the Month Comparison Chart, which REQ-F-13 forbids from
 * carrying a target line, so progress is exposed only here. Every endpoint acts on the
 * authenticated account, and the {@code {month}} path segment is a {@code YYYY-MM} Goal Month.
 */
@RestController
@RequestMapping("/api/goals")
public class GoalController {

    private final GoalService goalService;

    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    /**
     * Creates the Month's goal or replaces its Target distance, then returns the resulting
     * progress.
     *
     * <p>The validator runs before the stored goal is touched, so a rejected Target leaves any
     * existing goal unchanged.
     *
     * <pre>{@code
     * PUT /api/goals/2026-11
     * {"targetDistanceKm": 50.0}
     * 200 {"month": "2026-11", "targetDistanceKm": 50.0, ...}
     * }</pre>
     *
     * @param month the Goal Month as {@code YYYY-MM}
     * @param request the submitted Target distance
     * @param authentication the authenticated principal supplied by Spring Security
     * @return the stored goal with its derived progress
     * @throws GoalValidationException if the Month cannot be parsed or the Target is invalid
     */
    @PutMapping("/{month}")
    public GoalProgressResponse set(
            @PathVariable String month,
            @RequestBody GoalRequest request,
            Authentication authentication) {
        return goalService.set(authentication.getName(), parseMonth(month), request);
    }

    /**
     * Returns the Month's goal with its derived progress.
     *
     * @param month the Goal Month as {@code YYYY-MM}
     * @param authentication the authenticated principal supplied by Spring Security
     * @return the stored goal with its derived progress
     * @throws GoalValidationException if the Month cannot be parsed
     * @throws GoalNotFoundException if the account has no goal for the Month, including when the
     *     Month's goal belongs to another account
     */
    @GetMapping("/{month}")
    public GoalProgressResponse get(@PathVariable String month, Authentication authentication) {
        return goalService.get(authentication.getName(), parseMonth(month));
    }

    /**
     * Permanently removes the Month's goal. The response is {@code 204} with no body.
     *
     * @param month the Goal Month as {@code YYYY-MM}
     * @param authentication the authenticated principal supplied by Spring Security
     * @throws GoalValidationException if the Month cannot be parsed
     * @throws GoalNotFoundException if the account has no goal for the Month, including when the
     *     Month's goal belongs to another account
     */
    @DeleteMapping("/{month}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String month, Authentication authentication) {
        goalService.delete(authentication.getName(), parseMonth(month));
    }

    /**
     * Lists the goals within the current Month Comparison Range, oldest Month first. Months without
     * a goal are omitted.
     *
     * @param authentication the authenticated principal supplied by Spring Security
     * @return the account's goals in the twelve-Month range, oldest first
     */
    @GetMapping
    public GoalListResponse list(Authentication authentication) {
        return goalService.list(authentication.getName());
    }

    private static YearMonth parseMonth(String value) {
        try {
            return YearMonth.parse(value);
        } catch (DateTimeParseException exception) {
            throw new GoalValidationException("Month must be a valid year and month (YYYY-MM).");
        }
    }
}
