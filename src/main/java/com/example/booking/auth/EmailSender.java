package com.example.booking.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class EmailSender {
    private final JavaMailSender mail;
    private final String from;

    public EmailSender(JavaMailSender mail, @Value("${app.mail.from}") String from) {
        this.mail = mail;
        this.from = from;
    }

    // The name is left out on purpose. Otherwise, a spammer could sign up a stranger's address
    // with an advert as the name, and we would deliver it.
    public void sendCode(String email, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("Houselights <" + from + ">");
        message.setTo(email);
        message.setSubject(code + " is your Houselights code");
        message.setText("""
                Your Houselights code is %s

                Enter it on the Houselights page within 10 minutes.
                If you did not ask for it, you can ignore this email.
                """.formatted(code));
        mail.send(message);
    }
}