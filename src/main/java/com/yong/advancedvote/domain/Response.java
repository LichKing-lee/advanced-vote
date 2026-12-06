package com.yong.advancedvote.domain;

/**
 * 한 참여자가 한 후보에 남긴 응답 (SPEC 3장).
 * {@code level}이 없으면(메모만 있으면) 그 후보는 불가이고, 메모는 불가 사유가 된다.
 */
public record Response(Level level, String memo) {

    public boolean isVeto() {
        return level == null;
    }
}
