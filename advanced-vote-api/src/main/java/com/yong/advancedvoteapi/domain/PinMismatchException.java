package com.yong.advancedvoteapi.domain;

import com.yong.advancedvote.core.exception.AdvancedVoteClientException;
import com.yong.advancedvote.core.exception.ErrorCode;
import com.yong.advancedvote.core.exception.LogLevel;

public class PinMismatchException extends AdvancedVoteClientException {

    private PinMismatchException(String logMessage) {
        super(ErrorCode.DEFAULT, "PIN이 맞지 않습니다.", LogLevel.WARN, logMessage);
    }

    public static PinMismatchException poll(String pollId) {
        return new PinMismatchException("투표의 PIN이 맞지 않습니다. (pollId: [%s])".formatted(pollId));
    }

    public static PinMismatchException ballot(String pollId, String participantName) {
        return new PinMismatchException("응답의 PIN이 맞지 않습니다. (pollId: [%s], 이름: [%s])".formatted(pollId, participantName));
    }
}
