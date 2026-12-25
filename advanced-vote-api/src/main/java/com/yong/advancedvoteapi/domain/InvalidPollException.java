package com.yong.advancedvoteapi.domain;

import com.yong.advancedvote.core.exception.AdvancedException;
import com.yong.advancedvote.core.exception.ErrorCode;
import com.yong.advancedvote.core.exception.LogLevel;

public class InvalidPollException extends AdvancedException {

    private static final ErrorCode ERROR_CODE = new ErrorCode("INVALID_POLL");

    public InvalidPollException(String message) {
        super(ERROR_CODE, message, LogLevel.WARN, message);
    }
}
