package com.example.booking.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    // The regexp also asks for a dot after the @, because @Email alone accepts "asha@gmail".
    public record SignupRequest(@NotBlank @Size(max = 100) String name,
                                @NotBlank @Email(regexp = ".+@.+\\..+") @Size(max = 255) String email,
                                @NotBlank String password) {
    }

    public record SignupResponse(UUID signupId) { }
    public record VerifyRequest(@NotNull UUID signupId, @NotBlank String code) { }
    public record ForgotRequest(@NotBlank String email) { }
    public record ForgotResponse(UUID resetId) { }
    public record ResetRequest(@NotNull UUID resetId, @NotBlank String code, @NotBlank String newPassword) { }
    public record LoginRequest(@NotBlank String email, @NotBlank String password) { }
    public record TokenResponse(String token) { }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public SignupResponse signup(@Valid @RequestBody SignupRequest request) {
        return new SignupResponse(service.startSignup(request.name(), request.email(), request.password()));
    }

    @PostMapping("/verify")
    @ResponseStatus(HttpStatus.CREATED)
    public TokenResponse verify(@Valid @RequestBody VerifyRequest request) {
        return new TokenResponse(service.finishSignup(request.signupId(), request.code()));
    }

    @PostMapping("/forgot")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ForgotResponse forgot(@Valid @RequestBody ForgotRequest request) {
        return new ForgotResponse(service.startReset(request.email()));
    }

    @PostMapping("/reset")
    public TokenResponse reset(@Valid @RequestBody ResetRequest request) {
        return new TokenResponse(service.finishReset(request.resetId(), request.code(), request.newPassword()));
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return new TokenResponse(service.login(request.email(), request.password()));
    }
}