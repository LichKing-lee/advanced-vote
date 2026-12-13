package com.yong.advancedvote.domain.exception;

import org.slf4j.event.Level;

public class InvalidInputException extends VoteException {

    private static final ErrorCode CODE = new ErrorCode("INVALID_INPUT");
    private static final String DEFAULT_USER_MESSAGE = "입력값이 올바르지 않아요.";

    public InvalidInputException(String logMessage) {
        this(logMessage, DEFAULT_USER_MESSAGE);
    }

    public InvalidInputException(String logMessage, String userMessage) {
        super(CODE, logMessage, userMessage, Level.INFO);
    }
}
