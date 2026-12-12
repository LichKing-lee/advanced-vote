package com.yong.advancedvote.domain;

/**
 * 한 참여자가 한 후보에 남긴 응답 (SPEC 3장). {@link Participant}에 임베딩된다.
 * {@code level}이 없으면(메모만 있으면) 그 후보는 불가이고, 메모는 불가 사유가 된다.
 * {@code level}과 {@code memo}는 없으면 null이며, null 필드는 저장되지 않는다 (SPEC 6장 예시와 같은 모양).
 */
public record Answer(String optionId, Level level, String memo) {

    public boolean isVeto() {
        return level == null;
    }
}
