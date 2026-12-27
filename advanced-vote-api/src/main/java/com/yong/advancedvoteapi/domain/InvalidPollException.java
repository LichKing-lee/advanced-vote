package com.yong.advancedvoteapi.domain;

import com.yong.advancedvote.core.exception.AdvancedVoteClientException;
import com.yong.advancedvote.core.exception.ErrorCode;
import com.yong.advancedvote.core.exception.LogLevel;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class InvalidPollException extends AdvancedVoteClientException {

    private InvalidPollException(String message) {
        super(ErrorCode.DEFAULT, message, LogLevel.WARN, message);
    }

    public static InvalidPollException blankTitle() {
        return new InvalidPollException("투표 제목은 비어 있을 수 없습니다.");
    }

    public static InvalidPollException titleTooLong(int maxLength) {
        return new InvalidPollException("투표 제목은 %d자를 넘을 수 없습니다.".formatted(maxLength));
    }

    public static InvalidPollException descriptionTooLong(int maxLength) {
        return new InvalidPollException("투표 설명은 %d자를 넘을 수 없습니다.".formatted(maxLength));
    }

    public static InvalidPollException noCandidateDates() {
        return new InvalidPollException("후보 날짜는 하나 이상이어야 합니다.");
    }

    public static InvalidPollException nullCandidateDate() {
        return new InvalidPollException("후보 날짜에 빈 값이 있을 수 없습니다.");
    }

    public static InvalidPollException chosenDatesRemoved(List<LocalDate> dates) {
        String joinedDates = dates.stream().map(LocalDate::toString).collect(Collectors.joining(", "));
        return new InvalidPollException("이미 응답에서 고른 날짜는 뺄 수 없습니다. (%s)".formatted(joinedDates));
    }
}
