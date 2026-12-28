package com.example.booking.auth;

import com.example.booking.common.ApiException;
import com.example.booking.user.User;
import com.example.booking.user.UserRepository;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public ProfileService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public User get(UUID userId) {
        return find(userId);
    }

    @Transactional
    public User rename(UUID userId, String name) {
        User user = find(userId);
        user.rename(name.trim());

        return user;
    }

    @Transactional
    public void changePassword(UUID userId, String currentPassword, String newPassword) {
        User user = find(userId);
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            // 400 and not 401, because 401 tells the website that the login is over.
            throw new ApiException(HttpStatus.BAD_REQUEST, "Your current password is wrong");
        }

        PasswordRules.check(newPassword);
        user.changePasswordHash(passwordEncoder.encode(newPassword));
    }

    private User find(UUID userId) {
        return users.findById(userId).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Please log in again"));
    }
}