package com.runningtracker.goal.dto;

import java.util.List;

/**
 * The payload of {@code GET /api/goals}: the account's Monthly Goals inside the current Month
 * Comparison Range, oldest Month first (REQ-F-15).
 *
 * <p>Months without a goal are omitted, so the list holds at most twelve entries.
 *
 * @param goals the goals in the twelve-Month range, ordered by Month ascending
 */
public record GoalListResponse(List<GoalProgressResponse> goals) {}
