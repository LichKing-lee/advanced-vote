package com.yong.advancedvote.domain.exception;

import org.slf4j.event.Level;

public class UnexpectedException extends VoteException {

    public UnexpectedException(String logMessage, Throwable cause) {
        super(logMessage, Level.ERROR, cause);
    }
}
