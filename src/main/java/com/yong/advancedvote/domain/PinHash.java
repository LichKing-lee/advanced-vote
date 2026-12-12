package com.yong.advancedvote.domain;

public record PinHash(String value) {

    public PinHash {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("PinHash는 비어 있을 수 없다");
        }
    }

    @Override
    public String toString() {
        return "PinHash[****]";
    }
}
