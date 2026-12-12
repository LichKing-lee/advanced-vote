package com.yong.advancedvote.domain;

public record PollOptionId(String value) {

    public PollOptionId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("PollOptionId는 비어 있을 수 없다: " + value);
        }
    }
}
