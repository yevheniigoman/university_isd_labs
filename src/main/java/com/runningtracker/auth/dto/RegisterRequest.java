package com.runningtracker.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * The credentials submitted to {@code POST /api/auth/register} (REQ-F-1).
 *
 * <p>Bean validation rejects a blank or malformed email and a blank or over-long password before
 * the request reaches the service, using the messages declared on each component. The email is
 * lower-cased when the account is created, so the record itself preserves what the client sent.
 *
 * @param email the submitted email address, at most 320 characters
 * @param password the plaintext password, 1 to 72 characters
 */
public record RegisterRequest(
        @NotBlank(message = "Invalid email format.")
                @Email(message = "Invalid email format.")
                @Size(max = 320, message = "Invalid email format.")
                String email,
        @NotBlank(message = "Password must be between 1 and 72 characters.")
                @Size(max = 72, message = "Password must be between 1 and 72 characters.")
                String password) {}
