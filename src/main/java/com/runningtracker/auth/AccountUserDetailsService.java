package com.runningtracker.auth;

import com.runningtracker.domain.UserAccount;
import com.runningtracker.repository.UserAccountRepository;
import java.util.Locale;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Looks up accounts for Spring Security's authentication provider (REQ-F-2).
 *
 * <p>Registration stores emails in lower case (REQ-F-1), so every lookup is lower-cased too and
 * login is case-insensitive. The returned {@link UserDetails} carries the stored email, the stored
 * BCrypt hash, and the single role {@code USER}.
 */
@Service
public class AccountUserDetailsService implements UserDetailsService {

    private final UserAccountRepository users;

    /**
     * @param users repository used to find accounts by email
     */
    public AccountUserDetailsService(UserAccountRepository users) {
        this.users = users;
    }

    /**
     * Loads the account whose email matches the submitted username.
     *
     * <p>A {@code null} or blank username is rejected before the repository is queried.
     *
     * @param username the submitted email address, in any case
     * @return the account's lower-cased email as the username, its stored BCrypt hash as the
     *     password, and the role {@code USER}
     * @throws UsernameNotFoundException if the username is {@code null}, blank, or matches no
     *     account
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (username == null || username.isBlank()) {
            throw new UsernameNotFoundException("Account not found.");
        }

        UserAccount account =
                users.findByEmail(username.toLowerCase(Locale.ROOT))
                        .orElseThrow(() -> new UsernameNotFoundException("Account not found."));

        return User.withUsername(account.getEmail())
                .password(account.getPasswordHash())
                .roles("USER")
                .build();
    }
}
