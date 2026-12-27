package com.yong.advancedvote.core.exception;

import org.jspecify.annotations.Nullable;

public abstract class AdvancedVoteClientException extends AdvancedVoteException {

    protected AdvancedVoteClientException(ErrorCode errorCode, @Nullable String userMessage, LogLevel logLevel, String logMessage) {
        super(errorCode, userMessage, logLevel, logMessage);
    }

    protected AdvancedVoteClientException(ErrorCode errorCode, @Nullable String userMessage, LogLevel logLevel, String logMessage, @Nullable Throwable cause) {
        super(errorCode, userMessage, logLevel, logMessage, cause);
    }
}
