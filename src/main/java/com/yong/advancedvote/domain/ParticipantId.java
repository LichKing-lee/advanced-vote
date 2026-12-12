package com.yong.advancedvote.domain;

/**
 * 참여자 id. {@code participants._id}에는 문자열로 저장된다 ({@code persistence.IdConverters}).
 * {@link PollId}와 같은 이유로 타입을 나눈다.
 */
public record ParticipantId(String value) {

    public ParticipantId {
        RandomIds.requireValid(value, "ParticipantId");
    }

    public static ParticipantId generate() {
        return new ParticipantId(RandomIds.generate());
    }
}
