package com.yong.advancedvote.core.exception;

import lombok.Getter;
import org.jspecify.annotations.Nullable;

@Getter
public abstract class AdvancedException extends RuntimeException {
    private final ErrorCode errorCode;
    private final String userMessage;
    private final LogLevel logLevel;
    private final String logMessage;

    protected AdvancedException(ErrorCode errorCode, @Nullable String userMessage, LogLevel logLevel, String logMessage) {
        this(errorCode, userMessage, logLevel, logMessage, null);
    }

    protected AdvancedException(ErrorCode errorCode, @Nullable String userMessage, LogLevel logLevel, String logMessage, @Nullable Throwable cause) {
        super(logMessage, cause);
        this.errorCode = errorCode;
        this.userMessage = userMessage == null ? "에러가 발생했습니다." : userMessage;
        this.logLevel = logLevel;
        this.logMessage = logMessage;
    }
}
