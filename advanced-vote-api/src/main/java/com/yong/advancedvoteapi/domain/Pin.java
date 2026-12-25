package com.yong.advancedvoteapi.domain;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class Pin {

    private static final PasswordEncoder ENCODER = new BCryptPasswordEncoder();

    private final String hash;

    private Pin(String hash) {
        this.hash = hash;
    }

    public static Pin fromPlain(String plainPin) {
        if (plainPin == null || !plainPin.matches("[0-9]{4}")) {
            throw new InvalidBallotException("PIN은 숫자 4자리여야 합니다.");
        }
        return new Pin(ENCODER.encode(plainPin));
    }

    public boolean matches(String plainPin) {
        return plainPin != null && ENCODER.matches(plainPin, hash);
    }
}
