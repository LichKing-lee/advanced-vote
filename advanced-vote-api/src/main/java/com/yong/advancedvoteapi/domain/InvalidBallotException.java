package com.yong.advancedvoteapi.domain;

import com.yong.advancedvote.core.exception.AdvancedVoteClientException;
import com.yong.advancedvote.core.exception.ErrorCode;
import com.yong.advancedvote.core.exception.LogLevel;

public class InvalidBallotException extends AdvancedVoteClientException {

    private InvalidBallotException(String message) {
        super(ErrorCode.DEFAULT, message, LogLevel.WARN, message);
    }

    public static InvalidBallotException blankParticipantName() {
        return new InvalidBallotException("참여자 이름은 비어 있을 수 없습니다.");
    }

    public static InvalidBallotException participantNameTooLong(int maxLength) {
        return new InvalidBallotException("참여자 이름은 %d자를 넘을 수 없습니다.".formatted(maxLength));
    }

    public static InvalidBallotException missingChoiceDates() {
        return new InvalidBallotException("1순위와 2순위 날짜 목록이 필요합니다.");
    }

    public static InvalidBallotException nullChoiceDate() {
        return new InvalidBallotException("고른 날짜에 빈 값이 있을 수 없습니다.");
    }

    public static InvalidBallotException duplicateChoiceDate() {
        return new InvalidBallotException("같은 날짜를 1순위와 2순위로 함께 고를 수 없습니다.");
    }

    public static InvalidBallotException notCandidateDate() {
        return new InvalidBallotException("후보에 없는 날짜는 고를 수 없습니다.");
    }
}
