package com.example.booking.auth;

import com.example.booking.common.ApiException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;

/** The rules for a new password. Keep them the same as passwordRules.js in the frontend. */
final class PasswordRules {
    private static final List<Pattern> RULES = List.of(
            Pattern.compile(".{8,}"),
            Pattern.compile("\\p{Lu}"),
            Pattern.compile("\\p{Ll}"),
            Pattern.compile("\\d"),
            Pattern.compile("[^\\p{L}\\p{N}\\s]"));

    private PasswordRules() { }

    static void check(String password) {
        if (!RULES.stream().allMatch(rule -> rule.matcher(password).find())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Use at least 8 characters, "
                    + "with a capital letter, a small letter, a number and a symbol");
        }
        // BCrypt can only use the first 72 bytes of a password.
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password is too long");
        }
    }
}