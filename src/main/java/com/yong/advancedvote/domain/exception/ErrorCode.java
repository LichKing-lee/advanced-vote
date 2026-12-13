package com.yong.advancedvote.domain.exception;

import java.util.regex.Pattern;

public record ErrorCode(String value) {

    private static final Pattern FORMAT = Pattern.compile("[A-Z][A-Z0-9]*(_[A-Z0-9]+)*");

    public ErrorCode {
        if (value == null || !FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("ErrorCode는 UPPER_SNAKE_CASE여야 한다: " + value);
        }
    }
}
