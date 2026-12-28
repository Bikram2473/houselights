package com.example.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.booking.auth.AuthService;
import com.example.booking.auth.ProfileService;
import com.example.booking.common.ApiException;
import com.example.booking.user.User;
import com.example.booking.user.UserRepository;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest
class ProfileServiceTest {
    @Autowired
    AuthService auth;

    @Autowired
    ProfileService profiles;

    @Autowired
    UserRepository users;

    @Autowired
    PasswordEncoder passwordEncoder;

    String email;
    UUID userId;

    @BeforeEach
    void createUser() {
        email = "asha-" + UUID.randomUUID() + "@example.com";
        userId = users.save(new User("Asha", email, passwordEncoder.encode("Old-password-1"))).getId();
    }

    @Test
    void newNameIsSaved() {
        profiles.rename(userId, "  Asha Rao ");

        assertEquals("Asha Rao", profiles.get(userId).getName());
    }

    @Test
    void newPasswordReplacesTheOldOne() {
        profiles.changePassword(userId, "Old-password-1", "New-password-1");

        auth.login(email, "New-password-1");
        assertThrows(ApiException.class, () -> auth.login(email, "Old-password-1"));
    }

    @Test
    void passwordStaysTheSameWhenTheCurrentOneIsWrong() {
        ApiException e = assertThrows(ApiException.class,
                () -> profiles.changePassword(userId, "wrong-password", "New-password-1"));

        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
        auth.login(email, "Old-password-1");
    }
}