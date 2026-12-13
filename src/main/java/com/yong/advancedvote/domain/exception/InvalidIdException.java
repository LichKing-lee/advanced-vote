package com.yong.advancedvote.domain.exception;

import org.slf4j.event.Level;

public class InvalidIdException extends VoteException {

    private static final ErrorCode CODE = new ErrorCode("INVALID_ID");
    private static final String DEFAULT_USER_MESSAGE = "잘못된 id입니다.";

    public InvalidIdException(String logMessage) {
        this(logMessage, DEFAULT_USER_MESSAGE);
    }

    public InvalidIdException(String logMessage, String userMessage) {
        super(CODE, logMessage, userMessage, Level.WARN);
    }
}
