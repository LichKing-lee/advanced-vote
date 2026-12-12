package com.yong.advancedvote.domain;

import org.jspecify.annotations.Nullable;

/**
 * {@code level}이 없으면(메모만 있으면) 그 후보는 불가이고, 메모는 불가 사유가 된다.
 */
public record Answer(PollOptionId optionId, @Nullable Level level, @Nullable String memo) {

    public boolean isVeto() {
        return level == null;
    }
}
