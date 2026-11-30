package com.runningtracker.auth;

import com.runningtracker.domain.UserAccount;
import com.runningtracker.repository.UserAccountRepository;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Creates accounts from submitted registration credentials (REQ-F-1).
 *
 * <p>The service normalises the email to lower case, hashes the password with BCrypt before
 * anything is stored (REQ-NF-1), and inserts the account only when the email is free. The hash is
 * computed before the duplicate check, so a free and a taken email take the same amount of work; a
 * duplicate is not an error and produces no different outcome for the caller.
 */
@Service
public class AccountService {

    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;

    /**
     * @param users repository used to look up and insert accounts
     * @param passwordEncoder encoder that hashes raw passwords with BCrypt
     */
    public AccountService(UserAccountRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registers an account if the email is free.
     *
     * <p>The email is lower-cased before the duplicate check and before storage. When the email is
     * already registered the method returns without writing; when a concurrent registration wins
     * the unique-constraint race the resulting {@link DataIntegrityViolationException} is swallowed
     * for the same reason. Both cases are indistinguishable from a successful registration.
     *
     * <pre>{@code
     * accountService.register("Runner@Example.com", "correct-horse-battery");
     * // stores runner@example.com with a BCrypt hash of the password
     * }</pre>
     *
     * @param email the submitted email address, stored in lower case; must not be {@code null}
     * @param rawPassword the plaintext password, hashed before storage; must not be {@code null}
     */
    public void register(String email, String rawPassword) {
        String passwordHash = passwordEncoder.encode(rawPassword);
        String normalisedEmail = email.toLowerCase(Locale.ROOT);

        if (users.existsByEmail(normalisedEmail)) {
            return;
        }

        try {
            users.save(new UserAccount(normalisedEmail, passwordHash));
        } catch (DataIntegrityViolationException raceLost) {
            // A concurrent registration inserted the same email first.
            // The observable outcome is identical, so this is not an error.
        }
    }
}
