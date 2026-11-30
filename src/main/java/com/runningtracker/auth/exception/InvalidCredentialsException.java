package com.runningtracker.auth.exception;

/**
 * Signals a failed login (REQ-F-2).
 *
 * <p>The message is fixed, so the response is identical whether the email is unknown or the
 * password is wrong. {@code com.runningtracker.web.ApiExceptionHandler} maps this exception to
 * {@code 401} with the same message in the response body.
 *
 * <pre>{@code
 * throw new InvalidCredentialsException();
 * // -> 401 {"message": "Invalid email or password"}
 * }</pre>
 */
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Invalid email or password");
    }
}
