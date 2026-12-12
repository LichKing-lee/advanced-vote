package com.yong.advancedvote.domain;

/**
 * 투표 id. {@code polls._id}와 {@code participants.pollId}에는 문자열로 저장된다 ({@code persistence.IdConverters}).
 * 문자열 id끼리(투표·참여자·후보) 섞어 넘기는 실수를 컴파일러가 잡게 하려고 타입을 나눈다.
 */
public record PollId(String value) {

    public PollId {
        RandomIds.requireValid(value, "PollId");
    }

    public static PollId generate() {
        return new PollId(RandomIds.generate());
    }
}
