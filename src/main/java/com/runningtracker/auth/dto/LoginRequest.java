package com.runningtracker.auth.dto;

/**
 * The credentials submitted to {@code POST /api/auth/login} (REQ-F-2).
 *
 * <p>The record applies no bean validation. {@link com.runningtracker.auth.AuthController#login}
 * reports unusable input with the same generic failure as a wrong password, so the endpoint never
 * distinguishes a malformed request from a failed authentication.
 *
 * @param email the submitted email address, in any case; {@code null} or blank fails login
 * @param password the plaintext password; {@code null} or empty fails login
 */
public record LoginRequest(String email, String password) {}
