package com.yong.advancedvote.domain;

public record TokenHash(String value) {

    public TokenHash {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("TokenHash는 비어 있을 수 없다");
        }
    }

    @Override
    public String toString() {
        return "TokenHash[****]";
    }
}
