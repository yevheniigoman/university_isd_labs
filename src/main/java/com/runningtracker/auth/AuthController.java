package com.runningtracker.auth;

import com.runningtracker.auth.dto.LoginRequest;
import com.runningtracker.auth.dto.RegisterRequest;
import com.runningtracker.auth.dto.SessionResponse;
import com.runningtracker.auth.exception.InvalidCredentialsException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Authentication endpoints (see {@code docs/openapi.yml}): register an account, log in, and read
 * the current session.
 *
 * <p>Login establishes a server-side HTTP session that carries the {@link SecurityContext}
 * (REQ-F-3); later requests are authenticated from the session cookie. There is no logout endpoint,
 * so a session ends only when it expires or the client drops the cookie.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AccountService accountService;
    private final AuthenticationManager authenticationManager;

    public AuthController(
            AccountService accountService, AuthenticationManager authenticationManager) {
        this.accountService = accountService;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Registers the submitted account and answers {@code 204} with no body.
     *
     * <p>{@link AccountService#register(String, String)} never reports whether the email was
     * already taken, so the response cannot be used to enumerate accounts (REQ-F-1). An invalid
     * body is rejected with {@code 400} by bean validation before this method runs.
     *
     * @param request the submitted email and password, validated by {@link RegisterRequest}'s
     *     constraints
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void register(@Valid @RequestBody RegisterRequest request) {
        accountService.register(request.email(), request.password());
    }

    /**
     * Authenticates the submitted credentials and stores the result in an HTTP session (REQ-F-2,
     * REQ-F-3).
     *
     * <p>A missing request or a missing or blank field fails before authentication is attempted. A
     * successful authentication writes a new {@link SecurityContext} into the session and rotates
     * the session id, so an identifier issued before login cannot be reused. An unknown email and a
     * wrong password both surface as {@link InvalidCredentialsException}.
     *
     * <pre>{@code
     * POST /api/auth/login
     * {"email": "runner@example.com", "password": "correct-horse-battery"}
     * 200 {"email": "runner@example.com"}
     * }</pre>
     *
     * @param request the submitted email and password; any field may be missing or blank
     * @param httpRequest the current request, used to create the session and rotate its id
     * @return the authenticated account's lower-cased email
     * @throws InvalidCredentialsException if the request or a field is missing or blank, or the
     *     credentials are rejected
     */
    @PostMapping("/login")
    public SessionResponse login(
            @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        if (request == null
                || request.email() == null
                || request.email().isBlank()
                || request.password() == null
                || request.password().isEmpty()) {
            throw new InvalidCredentialsException();
        }

        Authentication authentication;
        try {
            authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    request.email(), request.password()));
        } catch (AuthenticationException exception) {
            throw new InvalidCredentialsException();
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        HttpSession session = httpRequest.getSession(true);
        httpRequest.changeSessionId();
        session.setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);

        return new SessionResponse(authentication.getName());
    }

    /**
     * Returns the account of the current session (REQ-F-3).
     *
     * <p>Spring Security rejects unauthenticated requests before this method runs, so the
     * authentication parameter is never null.
     *
     * <pre>{@code
     * GET /api/auth/session
     * 200 {"email": "runner@example.com"}
     * }</pre>
     *
     * @param authentication the authenticated principal supplied by Spring Security
     * @return the current account's lower-cased email
     */
    @GetMapping("/session")
    public SessionResponse session(Authentication authentication) {
        return new SessionResponse(authentication.getName());
    }
}
