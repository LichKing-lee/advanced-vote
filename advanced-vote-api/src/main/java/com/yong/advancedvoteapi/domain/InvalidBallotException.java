package com.yong.advancedvoteapi.domain;

import com.yong.advancedvote.core.exception.AdvancedException;
import com.yong.advancedvote.core.exception.ErrorCode;
import com.yong.advancedvote.core.exception.LogLevel;

public class InvalidBallotException extends AdvancedException {

    public InvalidBallotException(String message) {
        super(ErrorCode.DEFAULT, message, LogLevel.WARN, message);
    }
}
