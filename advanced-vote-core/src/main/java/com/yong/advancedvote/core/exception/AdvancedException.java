package com.yong.advancedvote.core.exception;

import lombok.Getter;

@Getter
public abstract class AdvancedException extends RuntimeException {
    private final ErrorCode errorCode;
    private final String userMessage;
    private final LogLevel logLevel;
    private final String logMessage;

    protected AdvancedException(ErrorCode errorCode, String userMessage, LogLevel logLevel, String logMessage) {
        this(errorCode, userMessage, logLevel, logMessage, null);
    }

    protected AdvancedException(ErrorCode errorCode, String userMessage, LogLevel logLevel, String logMessage, Throwable cause) {
        super(logMessage, cause);
        this.errorCode = errorCode;
        this.userMessage = userMessage;
        this.logLevel = logLevel;
        this.logMessage = logMessage;
    }
}
