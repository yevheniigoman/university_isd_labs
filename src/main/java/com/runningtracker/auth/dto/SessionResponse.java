package com.runningtracker.auth.dto;

/**
 * The authenticated account returned by the auth endpoints, matching the {@code Session} schema in
 * {@code docs/openapi.yml} (REQ-F-3).
 *
 * @param email the account's lower-cased email address
 */
public record SessionResponse(String email) {}
