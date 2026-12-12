package com.yong.advancedvote.domain;

public record PollOptionId(long value) {

    public PollOptionId {
        if (value < 1) {
            throw new IllegalArgumentException("PollOptionId는 1 이상이어야 한다: " + value);
        }
    }
}
