package com.example.booking.auth;

import com.example.booking.user.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/me")
public class ProfileController {
    private final ProfileService service;

    public ProfileController(ProfileService service) {
        this.service = service;
    }

    public record RenameRequest(@NotBlank @Size(max = 100) String name) { }

    public record PasswordRequest(@NotBlank String currentPassword, @NotBlank @Size(min = 8, max = 72) String newPassword) { }

    public record ProfileResponse(String name, String email, Instant createdAt) {
        static ProfileResponse from(User user) {
            return new ProfileResponse(user.getName(), user.getEmail(), user.getCreatedAt());
        }
    }

    @GetMapping
    public ProfileResponse get(@AuthenticationPrincipal Jwt token) {
        return ProfileResponse.from(service.get(userId(token)));
    }

    @PatchMapping
    public ProfileResponse rename(@AuthenticationPrincipal Jwt token, @Valid @RequestBody RenameRequest request) {
        return ProfileResponse.from(service.rename(userId(token), request.name()));
    }

    @PostMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal Jwt token, @Valid @RequestBody PasswordRequest request) {
        service.changePassword(userId(token), request.currentPassword(), request.newPassword());
    }

    private static UUID userId(Jwt token) {
        return UUID.fromString(token.getSubject());
    }
}