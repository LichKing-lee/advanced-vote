package com.yong.advancedvote.domain;

public record ParticipantId(String value) {

    public ParticipantId {
        RandomIds.requireValid(value, "ParticipantId");
    }

    public static ParticipantId generate() {
        return new ParticipantId(RandomIds.generate());
    }
}
