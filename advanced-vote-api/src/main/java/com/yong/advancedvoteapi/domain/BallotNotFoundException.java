package com.yong.advancedvoteapi.domain;

import com.yong.advancedvote.core.exception.AdvancedVoteClientException;
import com.yong.advancedvote.core.exception.ErrorCode;
import com.yong.advancedvote.core.exception.LogLevel;

public class BallotNotFoundException extends AdvancedVoteClientException {

    public BallotNotFoundException(String pollId, String participantName) {
        super(ErrorCode.DEFAULT, "응답을 찾을 수 없습니다. 이름을 확인해 주세요.", LogLevel.WARN,
                "응답을 찾을 수 없습니다. (pollId: [%s], 이름: [%s])".formatted(pollId, participantName));
    }
}
