package com.yong.advancedvote.domain;

import com.yong.advancedvote.domain.exception.InvalidIdException;
import java.security.SecureRandom;

/**
 * 추측할 수 없는 무작위 id.
 * 62^10 ≈ 8.4 × 10^17가지라 하나씩 대입해 다른 투표를 찾아내기 어렵다.
 */
final class RandomIds {

    static final int LENGTH = 10;

    private static final String ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final SecureRandom RANDOM = new SecureRandom();

    private RandomIds() {
    }

    static String generate() {
        StringBuilder id = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) {
            id.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return id.toString();
    }

    static void requireValid(String value, String type) {
        if (value == null || value.length() < LENGTH || !value.chars().allMatch(c -> ALPHABET.indexOf(c) >= 0)) {
            throw new InvalidIdException(type + "는 base62 " + LENGTH + "자 이상이어야 한다: " + value);
        }
    }
}
