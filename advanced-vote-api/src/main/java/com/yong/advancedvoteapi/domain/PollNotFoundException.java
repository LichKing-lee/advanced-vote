package com.yong.advancedvoteapi.domain;

import com.yong.advancedvote.core.exception.AdvancedVoteClientException;
import com.yong.advancedvote.core.exception.ErrorCode;
import com.yong.advancedvote.core.exception.LogLevel;

public class PollNotFoundException extends AdvancedVoteClientException {

    public PollNotFoundException(String pollId) {
        super(ErrorCode.DEFAULT, "투표를 찾을 수 없습니다.", LogLevel.ERROR, "투표를 찾을 수 없습니다. (id: [%s])".formatted(pollId));
    }
}
