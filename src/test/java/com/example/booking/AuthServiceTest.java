package com.example.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;

import com.example.booking.auth.AuthService;
import com.example.booking.auth.EmailSender;
import com.example.booking.common.ApiException;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class AuthServiceTest {
    private static final String PASSWORD = "Correct-pass-1";

    @Autowired
    AuthService auth;

    @Autowired
    JwtDecoder decoder;

    // Stands in for the real sender, so the tests send no email and can read the code.
    @MockitoBean
    EmailSender emails;

    String email = "asha-" + UUID.randomUUID() + "@example.com";
    String sentCode;

    @BeforeEach
    void catchTheCode() {
        doAnswer(call -> sentCode = call.getArgument(1)).when(emails).sendCode(anyString(), anyString());
    }

    @Test
    void rightCodeCreatesTheAccount() {
        UUID signupId = auth.startSignup("Asha", email, PASSWORD);
        String signupToken = auth.finishSignup(signupId, sentCode);
        String loginToken = auth.login(email.toUpperCase(), PASSWORD);

        assertEquals(decoder.decode(signupToken).getSubject(), decoder.decode(loginToken).getSubject());
    }

    @Test
    void thereIsNoAccountBeforeTheCodeIsEntered() {
        auth.startSignup("Asha", email, PASSWORD);

        assertStatus(HttpStatus.UNAUTHORIZED, () -> auth.login(email, PASSWORD));
    }

    @Test
    void rightCodeIsRefusedAfterFiveWrongOnes() {
        UUID signupId = auth.startSignup("Asha", email, PASSWORD);
        for (int i = 0; i < 5; i++) {
            assertStatus(HttpStatus.BAD_REQUEST, () -> auth.finishSignup(signupId, "wrong"));
        }

        assertStatus(HttpStatus.GONE, () -> auth.finishSignup(signupId, sentCode));
    }

    @Test
    void secondCodeWithinAMinuteIsRefused() {
        auth.startSignup("Asha", email, PASSWORD);

        assertStatus(HttpStatus.TOO_MANY_REQUESTS, () -> auth.startSignup("Asha", email, PASSWORD));
    }

    @Test
    void sameEmailCannotSignUpTwice() {
        auth.finishSignup(auth.startSignup("Asha", email, PASSWORD), sentCode);

        assertStatus(HttpStatus.CONFLICT, () -> auth.startSignup("Asha", email, PASSWORD));
    }

    @Test
    void weakPasswordsAreRefused() {
        for (String weak : new String[] {"Short-1", "no-capital-1", "NO-SMALL-1", "No-number", "NoSymbol1"}) {
            assertStatus(HttpStatus.BAD_REQUEST, () -> auth.startSignup("Asha", email, weak));
        }
    }

    @Test
    void resetCodeSetsANewPasswordOnlyOnce() {
        auth.finishSignup(auth.startSignup("Asha", email, PASSWORD), sentCode);
        UUID resetId = auth.startReset(email);
        auth.finishReset(resetId, sentCode, "Another-pass-2");

        auth.login(email, "Another-pass-2");
        assertStatus(HttpStatus.UNAUTHORIZED, () -> auth.login(email, PASSWORD));
        assertStatus(HttpStatus.GONE, () -> auth.finishReset(resetId, sentCode, "Third-pass-3"));
    }

    @Test
    void resetForAnUnknownEmailLooksTheSameButSendsNothing() {
        UUID resetId = auth.startReset(email);

        assertNull(sentCode);
        assertStatus(HttpStatus.BAD_REQUEST, () -> auth.finishReset(resetId, "wrong", PASSWORD));
    }

    private static void assertStatus(HttpStatus expected, Runnable action) {
        ApiException e = assertThrows(ApiException.class, action::run);
        assertEquals(expected, e.getStatus());
    }
}