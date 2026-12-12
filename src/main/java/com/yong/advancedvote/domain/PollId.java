package com.yong.advancedvote.domain;

public record PollId(String value) {

    public PollId {
        RandomIds.requireValid(value, "PollId");
    }

    public static PollId generate() {
        return new PollId(RandomIds.generate());
    }
}
