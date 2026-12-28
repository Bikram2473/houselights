package com.example.booking.auth;

import com.example.booking.auth.EmailCodes.Purpose;
import com.example.booking.common.ApiException;
import com.example.booking.user.User;
import com.example.booking.user.UserRepository;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokens;
    private final EmailCodes codes;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder,
                       TokenService tokens, EmailCodes codes) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.tokens = tokens;
        this.codes = codes;
    }

    /** Emails a code. The account is created only when that code comes back. */
    public UUID startSignup(String name, String email, String password) {
        PasswordRules.check(password);
        String cleanEmail = clean(email);
        if (users.existsByEmail(cleanEmail)) {
            throw emailTaken();
        }
        Map<String, String> details = Map.of(
                "name", name.trim(),
                "passwordHash", passwordEncoder.encode(password));
        return codes.create(Purpose.SIGNUP, cleanEmail, details, true);
    }

    /** Creates the account if the code is right, and logs the person in. */
    public String finishSignup(UUID signupId, String code) {
        Map<String, String> signup = codes.use(Purpose.SIGNUP, signupId, code);
        User user;
        try {
            user = users.saveAndFlush(
                    new User(signup.get("name"), signup.get("email"), signup.get("passwordHash")));
        } catch (DataIntegrityViolationException e) {
            // This email finished another signup first. The database lets only one in.
            throw emailTaken();
        }
        return tokens.createFor(user.getId());
    }

    /** Gives the same answer whether or not the account exists, so nobody can use it to find accounts. */
    public UUID startReset(String email) {
        String cleanEmail = clean(email);
        return codes.create(Purpose.RESET, cleanEmail, Map.of(), users.existsByEmail(cleanEmail));
    }

    /** Sets the new password if the code is right, and logs the person in. */
    @Transactional
    public String finishReset(UUID resetId, String code, String newPassword) {
        // Checked first, so a weak password does not use up the code.
        PasswordRules.check(newPassword);
        String email = codes.use(Purpose.RESET, resetId, code).get("email");
        User user = users.findByEmail(email).orElseThrow(() ->
                new ApiException(HttpStatus.GONE, "This code has expired. Please ask for a new one."));
        user.changePasswordHash(passwordEncoder.encode(newPassword));
        return tokens.createFor(user.getId());
    }

    @Transactional(readOnly = true)
    public String login(String email, String password) {
        return users.findByEmail(clean(email))
                .filter(user -> passwordEncoder.matches(password, user.getPasswordHash()))
                .map(user -> tokens.createFor(user.getId()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
    }

    private static String clean(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static ApiException emailTaken() {
        return new ApiException(HttpStatus.CONFLICT, "This email is already registered");
    }
}