package com.yong.advancedvote.domain;

/** 투표 안에서만 쓰는 후보 id. 다른 투표의 후보 id와 겹쳐도 된다. */
public record PollOptionId(String value) {

    public PollOptionId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("PollOptionId는 비어 있을 수 없다: " + value);
        }
    }
}
