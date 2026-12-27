package com.yong.advancedvoteapi.domain;

import com.yong.advancedvote.core.exception.AdvancedVoteClientException;
import com.yong.advancedvote.core.exception.ErrorCode;
import com.yong.advancedvote.core.exception.LogLevel;

public class PinMismatchException extends AdvancedVoteClientException {

    public PinMismatchException(String pollId, String participantName) {
        super(ErrorCode.DEFAULT, "PIN이 맞지 않습니다.", LogLevel.WARN,
                "PIN이 맞지 않습니다. (pollId: [%s], 이름: [%s])".formatted(pollId, participantName));
    }
}
