package com.yong.advancedvoteapi.domain;

import com.yong.advancedvote.core.exception.AdvancedVoteClientException;
import com.yong.advancedvote.core.exception.ErrorCode;
import com.yong.advancedvote.core.exception.LogLevel;

public class DuplicateParticipantNameException extends AdvancedVoteClientException {

    public DuplicateParticipantNameException(String pollId, String participantName, Throwable cause) {
        super(ErrorCode.DEFAULT, "이미 사용 중인 이름입니다. 다른 이름을 입력해 주세요.", LogLevel.WARN,
                "이미 사용 중인 이름입니다. (pollId: [%s], 이름: [%s])".formatted(pollId, participantName), cause);
    }
}
